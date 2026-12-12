package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class QrExportResult(
    val savedToGallery: Boolean,
    val shareUri: Uri?,
    val fileName: String
)

object AppQrShareHelper {

    fun generateQrMatrix(content: String, sizePx: Int = 512): BitMatrix {
        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2
        )
        return QRCodeWriter().encode(
            content.ifBlank { "https://aistudio.google.com" },
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            hints
        )
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
        val matrix = generateQrMatrix(content, sizePx)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }

    fun renderBrandedQrPosterBitmap(context: Context, shareUrl: String): Bitmap {
        val width = 1080
        val height = 1360
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#F0FDF4"))

        val baseTypeface = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#A7F3D0")
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
        }

        val outerRect = RectF(56f, 56f, width - 56f, height - 56f)
        canvas.drawRoundRect(outerRect, 40f, 40f, cardPaint)
        canvas.drawRoundRect(outerRect, 40f, 40f, borderPaint)

        val headerRect = RectF(56f, 56f, width - 56f, 250f)
        canvas.drawRoundRect(headerRect, 40f, 40f, headerBgPaint)
        canvas.drawRect(56f, 200f, width - 56f, 250f, headerBgPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 54f
            color = Color.WHITE
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 28f
            color = Color.parseColor("#D1FAE5")
            typeface = baseTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("মেস হিসাব", width / 2f, 146f, titlePaint)
        canvas.drawText("মেস মিল ও হিসাব ব্যবস্থাপনা অ্যাপ", width / 2f, 202f, subtitlePaint)

        val qrSize = 680
        val qrBitmap = generateQrBitmap(shareUrl, qrSize)
        val qrFrame = RectF(
            (width - qrSize) / 2f - 28f,
            310f,
            (width + qrSize) / 2f + 28f,
            310f + qrSize + 56f
        )
        canvas.drawRoundRect(qrFrame, 28f, 28f, cardPaint)
        canvas.drawRoundRect(qrFrame, 28f, 28f, borderPaint)

        val dstRect = Rect(
            (width - qrSize) / 2,
            338,
            (width + qrSize) / 2,
            338 + qrSize
        )
        canvas.drawBitmap(qrBitmap, null, dstRect, null)
        qrBitmap.recycle()

        val scanLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 32f
            color = Color.parseColor("#065F46")
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("অ্যাপটি খুলতে বা শেয়ার করতে QR কোড স্ক্যান করুন", width / 2f, 1110f, scanLabelPaint)

        val urlPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 23f
            color = Color.parseColor("#4B5563")
            typeface = baseTypeface
            textAlign = Paint.Align.CENTER
        }
        val displayUrl = if (shareUrl.length > 64) {
            shareUrl.take(61) + "..."
        } else {
            shareUrl
        }
        canvas.drawText(displayUrl, width / 2f, 1170f, urlPaint)

        return bitmap
    }

    fun exportQrPosterPng(context: Context, shareUrl: String): QrExportResult {
        val bitmap = renderBrandedQrPosterBitmap(context, shareUrl)
        val fileName = "MessHisab_QR_${System.currentTimeMillis() % 100000}.png"
        val cacheDir = File(context.cacheDir, "a4_exports").apply { mkdirs() }
        val cacheFile = File(cacheDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val shareUri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
        }.getOrNull()

        var savedToGallery = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MessHisab")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    savedToGallery = true
                }
            }
        }
        bitmap.recycle()
        return QrExportResult(
            savedToGallery = savedToGallery,
            shareUri = shareUri,
            fileName = fileName
        )
    }

    fun shareQrPoster(
        context: Context,
        shareUrl: String,
        onMessage: (String) -> Unit
    ) {
        val result = runCatching { exportQrPosterPng(context, shareUrl) }.getOrNull()
        val uri = result?.shareUri
        if (uri == null) {
            onMessage("QR কোড ছবি তৈরি করা যায়নি")
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "মেস হিসাব অ্যাপ — মেস মিল ও হিসাব ব্যবস্থাপনা:\n$shareUrl"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "অ্যাপ QR কোড শেয়ার করুন"))
        }.onFailure {
            onMessage("শেয়ার করার অ্যাপ পাওয়া যায়নি")
        }
    }

    fun shareAppLink(
        context: Context,
        shareUrl: String,
        onMessage: (String) -> Unit
    ) {
        val message = "মেস হিসাব অ্যাপটি ব্যবহার করে প্রতিদিনের মিল, বাজার ও হিসাব সহজেই দেখুন:\n$shareUrl"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "মেস হিসাব অ্যাপ")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "মেস হিসাব অ্যাপ শেয়ার করুন"))
        }.onFailure {
            onMessage("শেয়ার মেনু খোলা যায়নি")
        }
    }

    fun shareInstalledApk(
        context: Context,
        onMessage: (String) -> Unit
    ) {
        runCatching {
            val sourceApk = File(context.applicationInfo.sourceDir)
            if (!sourceApk.exists()) {
                onMessage("এই ডিভাইস থেকে APK ফাইল পাওয়া যায়নি")
                return
            }
            val exportDir = File(context.cacheDir, "a4_exports").apply { mkdirs() }
            val destApk = File(exportDir, "MessHisab.apk")
            FileInputStream(sourceApk).use { input ->
                FileOutputStream(destApk).use { output ->
                    input.copyTo(output)
                }
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destApk)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "মেস হিসাব APK")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "APK ফাইল শেয়ার করুন"))
        }.onFailure {
            onMessage("APK ফাইল শেয়ার করা যায়নি")
        }
    }

    fun copyShareUrl(
        context: Context,
        shareUrl: String,
        onMessage: (String) -> Unit
    ) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("মেস হিসাব লিংক", shareUrl))
            onMessage("অ্যাপ লিংক কপি করা হয়েছে")
        }.onFailure {
            onMessage("লিংক কপি করা যায়নি")
        }
    }
}
