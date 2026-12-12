package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CookedDishEntry
import com.example.data.CookingIngredientEntry
import com.example.data.CookingSession
import com.example.data.DailyCookingRecord
import com.example.util.BengaliFormatters
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BazarDailyCookingSection(
    monthName: String,
    todayDay: Int,
    selectedDayFilter: Int?,
    cookingLogs: List<DailyCookingRecord>,
    onAddCookingClick: (initialDay: Int) -> Unit,
    onEditCookingClick: (DailyCookingRecord) -> Unit,
    onDeleteCookingClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bazar_daily_cooking_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SoupKitchen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "দৈনিক রান্না ও উপকরণের হিসাব ($monthName)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "কী কী রান্না হয়েছে ও কতটুকু কী লেগেছে — ${
                                BengaliFormatters.toBengaliNumber(cookingLogs.size)
                            } টি রেকর্ড",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onAddCookingClick(selectedDayFilter ?: todayDay) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_daily_cooking_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("রান্না লিখুন", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (cookingLogs.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (selectedDayFilter != null) {
                                "${BengaliFormatters.toBengaliDayPadded(selectedDayFilter)} $monthName তারিখে কোনো রান্নার হিসাব লেখা হয়নি।"
                            } else {
                                "এই মাসে এখনো প্রতিদিনের রান্না ও উপকরণের হিসাব লেখা হয়নি।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { onAddCookingClick(selectedDayFilter ?: todayDay) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("empty_add_daily_cooking_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("আজকের রান্না লিখুন")
                        }
                    }
                }
            } else {
                cookingLogs.forEachIndexed { idx, record ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cooking_record_card_${record.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Today,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${BengaliFormatters.toBengaliDayPadded(record.day)} $monthName",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = record.session.bengaliLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onEditCookingClick(record) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("edit_cooking_${record.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "রান্নার হিসাব সম্পাদনা",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteCookingClick(record.id) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("delete_cooking_${record.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "রান্নার হিসাব মুছুন",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (record.dishes.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "কী কী রান্না হয়েছে ও পরিমাণ:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        record.dishes.forEach { dish ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                val label = if (dish.quantity.isNotBlank()) {
                                                    "${dish.name} — ${dish.quantity}"
                                                } else {
                                                    dish.name
                                                }
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (record.ingredients.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = MaterialTheme.colorScheme.surface,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "রান্না করতে যা যা লেগেছে:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    record.ingredients.forEachIndexed { ingIdx, ing ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "• ${ing.name}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (ing.quantity.isNotBlank()) {
                                                Text(
                                                    text = ing.quantity,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        if (ingIdx < record.ingredients.lastIndex) {
                                            HorizontalDivider(
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                            )
                                        }
                                    }
                                }
                            }

                            if (record.notes.isNotBlank()) {
                                Text(
                                    text = "মন্তব্য: ${record.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (idx < cookingLogs.lastIndex) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

private data class MutableCookingRow(
    val id: String,
    val name: String,
    val quantity: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyCookingEditorDialog(
    existingRecord: DailyCookingRecord?,
    initialDay: Int,
    monthName: String,
    maxDay: Int,
    stockItemNames: List<String>,
    onSave: (
        day: Int,
        session: CookingSession,
        dishes: List<CookedDishEntry>,
        ingredients: List<CookingIngredientEntry>,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDay by remember(existingRecord, initialDay) {
        mutableIntStateOf((existingRecord?.day ?: initialDay).coerceIn(1, maxDay))
    }
    var selectedSession by remember(existingRecord) {
        mutableStateOf(existingRecord?.session ?: CookingSession.ALL_DAY)
    }

    val dishRows = remember(existingRecord) {
        mutableStateListOf<MutableCookingRow>().apply {
            if (existingRecord != null && existingRecord.dishes.isNotEmpty()) {
                addAll(existingRecord.dishes.map { MutableCookingRow(it.id, it.name, it.quantity) })
            } else {
                add(MutableCookingRow(id = "cd_${UUID.randomUUID().toString().take(8)}", name = "", quantity = ""))
            }
        }
    }

    val ingredientRows = remember(existingRecord) {
        mutableStateListOf<MutableCookingRow>().apply {
            if (existingRecord != null && existingRecord.ingredients.isNotEmpty()) {
                addAll(existingRecord.ingredients.map { MutableCookingRow(it.id, it.name, it.quantity) })
            } else {
                add(MutableCookingRow(id = "ci_${UUID.randomUUID().toString().take(8)}", name = "", quantity = ""))
            }
        }
    }

    var notesText by remember(existingRecord) { mutableStateOf(existingRecord?.notes.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickDishSuggestions = remember {
        listOf("ভাত", "ডাল", "মাছ", "মুরগির মাংস", "গরুর মাংস", "ডিম", "সবজি", "ভর্তা", "খিচুড়ি", "রুটি")
    }
    val quickIngredientSuggestions = remember(stockItemNames) {
        (stockItemNames + listOf("ডাল", "হলুদ-মরিচ", "আদা-রসুন", "লবণ", "লাকড়ি / গ্যাস", "কাঁচা মরিচ"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    fun applyQuickSuggestion(
        targetList: MutableList<MutableCookingRow>,
        idPrefix: String,
        suggestedName: String
    ) {
        val emptyIdx = targetList.indexOfFirst { it.name.isBlank() }
        if (emptyIdx >= 0) {
            targetList[emptyIdx] = targetList[emptyIdx].copy(name = suggestedName)
        } else {
            targetList.add(
                MutableCookingRow(
                    id = "${idPrefix}_${UUID.randomUUID().toString().take(8)}",
                    name = suggestedName,
                    quantity = ""
                )
            )
        }
        errorMsg = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingRecord == null) "দৈনিক রান্না ও উপকরণ লিখুন"
                else "রান্নার হিসাব সম্পাদনা"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "তারিখ নির্বাচন ($monthName):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(count = maxDay) { idx ->
                        val d = idx + 1
                        FilterChip(
                            selected = selectedDay == d,
                            onClick = { selectedDay = d },
                            label = { Text(BengaliFormatters.toBengaliDayPadded(d)) }
                        )
                    }
                }

                Text(
                    text = "রান্নার সময় / বেলা:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CookingSession.entries.forEach { session ->
                        FilterChip(
                            selected = selectedSession == session,
                            onClick = { selectedSession = session },
                            label = { Text(session.bengaliLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Section 1: What was cooked & how much
                Text(
                    text = "১. কী কী জিনিস রান্না করেছি ও কতটুকু:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickDishSuggestions.size) { idx ->
                        val dishLabel = quickDishSuggestions[idx]
                        AssistChip(
                            onClick = { applyQuickSuggestion(dishRows, "cd", dishLabel) },
                            label = { Text("+ $dishLabel", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                dishRows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = row.name,
                            onValueChange = {
                                dishRows[idx] = row.copy(name = it)
                                errorMsg = null
                            },
                            label = { Text("খাবারের নাম") },
                            placeholder = { Text("যেমন: ভাত / মাছ") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("cooking_dish_name_$idx")
                        )
                        OutlinedTextField(
                            value = row.quantity,
                            onValueChange = { dishRows[idx] = row.copy(quantity = it) },
                            label = { Text("কতটুকু") },
                            placeholder = { Text("১০ কেজি") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("cooking_dish_qty_$idx")
                        )
                        if (dishRows.size > 1) {
                            IconButton(
                                onClick = { dishRows.removeAt(idx) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "পদ সরান",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        dishRows.add(
                            MutableCookingRow(
                                id = "cd_${UUID.randomUUID().toString().take(8)}",
                                name = "",
                                quantity = ""
                            )
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_dish_row_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("আরও পদ যোগ করুন", style = MaterialTheme.typography.labelMedium)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Section 2: Ingredients used to cook
                Text(
                    text = "২. রান্না করতে কী কী লেগেছে ও কতটুকু:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickIngredientSuggestions.size) { idx ->
                        val ingLabel = quickIngredientSuggestions[idx]
                        AssistChip(
                            onClick = { applyQuickSuggestion(ingredientRows, "ci", ingLabel) },
                            label = { Text("+ $ingLabel", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                ingredientRows.forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = row.name,
                            onValueChange = {
                                ingredientRows[idx] = row.copy(name = it)
                                errorMsg = null
                            },
                            label = { Text("উপকরণ / জিনিস") },
                            placeholder = { Text("যেমন: চাল / তেল") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("cooking_ingredient_name_$idx")
                        )
                        OutlinedTextField(
                            value = row.quantity,
                            onValueChange = { ingredientRows[idx] = row.copy(quantity = it) },
                            label = { Text("পরিমাণ") },
                            placeholder = { Text("২ লিটার") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("cooking_ingredient_qty_$idx")
                        )
                        if (ingredientRows.size > 1) {
                            IconButton(
                                onClick = { ingredientRows.removeAt(idx) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "উপকরণ সরান",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        ingredientRows.add(
                            MutableCookingRow(
                                id = "ci_${UUID.randomUUID().toString().take(8)}",
                                name = "",
                                quantity = ""
                            )
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_ingredient_row_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("আরও উপকরণ যোগ করুন", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        errorMsg = null
                    },
                    label = { Text("অতিরিক্ত নোট (ঐচ্ছিক)") },
                    placeholder = { Text("যেমন: কয়জনের জন্য রান্না বা বিশেষ বিবরণ") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cooking_notes_input")
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanDishes = dishRows
                        .filter { it.name.trim().isNotEmpty() }
                        .map { CookedDishEntry(id = it.id, name = it.name.trim(), quantity = it.quantity.trim()) }
                    val cleanIngredients = ingredientRows
                        .filter { it.name.trim().isNotEmpty() }
                        .map { CookingIngredientEntry(id = it.id, name = it.name.trim(), quantity = it.quantity.trim()) }
                    val cleanNotes = notesText.trim()

                    if (cleanDishes.isEmpty() && cleanIngredients.isEmpty() && cleanNotes.isEmpty()) {
                        errorMsg = "কমপক্ষে একটি রান্নার পদ অথবা উপকরণ লিখুন।"
                    } else {
                        onSave(selectedDay, selectedSession, cleanDishes, cleanIngredients, cleanNotes)
                    }
                },
                modifier = Modifier.testTag("save_daily_cooking_button")
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
