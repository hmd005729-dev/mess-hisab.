package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

private val Context.messDataStore: DataStore<Preferences> by preferencesDataStore(name = "mess_hisab_store")

class MessRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(MessAppStateData::class.java)
    private val stateKey = stringPreferencesKey("mess_app_state_json_v2")

    val stateFlow: Flow<MessAppStateData> = context.messDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            SampleMessData.defaultState()
        } else {
            runCatching { stateAdapter.fromJson(raw) }.getOrNull() ?: SampleMessData.defaultState()
        }
    }

    suspend fun saveState(state: MessAppStateData) {
        val json = withContext(Dispatchers.Default) {
            stateAdapter.toJson(state)
        }
        context.messDataStore.edit { prefs ->
            prefs[stateKey] = json
        }
    }

    suspend fun importDocumentToPrivateStorage(
        memberId: String,
        category: String,
        title: String,
        uri: Uri,
        isImageHint: Boolean
    ): MemberDocumentItem? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var displayName = "document"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        displayName = cursor.getString(idx) ?: "document"
                    }
                }
            }
            val mimeType = resolver.getType(uri).orEmpty()
            val isImage = isImageHint || mimeType.startsWith("image/") ||
                displayName.endsWith(".jpg", ignoreCase = true) ||
                displayName.endsWith(".jpeg", ignoreCase = true) ||
                displayName.endsWith(".png", ignoreCase = true) ||
                displayName.endsWith(".webp", ignoreCase = true)

            val docsDir = File(context.filesDir, "member_docs/$memberId")
            if (!docsDir.exists()) {
                docsDir.mkdirs()
            }
            val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(docsDir, "${UUID.randomUUID().toString().take(8)}_$safeName")

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            MemberDocumentItem(
                id = UUID.randomUUID().toString(),
                title = title.ifBlank { displayName },
                category = category,
                fileName = displayName,
                localPath = destFile.absolutePath,
                isImage = isImage,
                addedAt = System.currentTimeMillis()
            )
        }.getOrNull()
    }

    suspend fun deleteLocalDocumentFile(localPath: String) = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(localPath)
            if (file.exists()) file.delete()
        }
    }
}
