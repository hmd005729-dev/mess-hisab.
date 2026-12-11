package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DayMealRecord
import com.example.data.MealCell
import com.example.data.MealSlot
import com.example.data.MealStatus
import com.example.data.MessMember
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.util.BengaliFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberProfileScreen(
    member: MessMember,
    isAdmin: Boolean,
    selectedYear: Int,
    selectedMonthZeroBased: Int,
    monthKey: String,
    daysInMonth: Int,
    currentRates: MonthlyRates,
    summary: MonthlySummary,
    isSheetMasterUnlocked: Boolean,
    unlockedRowDays: Set<Int>,
    isPrivateDocsExpanded: Boolean,
    onBack: () -> Unit,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onEditMember: () -> Unit,
    onDeleteMember: () -> Unit,
    onEditDepositClick: () -> Unit,
    onTogglePrivateDocs: () -> Unit,
    onAttachDocument: (category: String, title: String, uri: Uri, isImageHint: Boolean) -> Unit,
    onRemoveDocument: (documentId: String) -> Unit,
    onSaveAdminNotes: (notes: String) -> Unit,
    onUpdateRates: (morning: Double, lunch: Double, dinner: Double) -> Unit,
    onToggleMasterUnlock: () -> Unit,
    onToggleRowUnlock: (day: Int) -> Unit,
    onSetMealCellStatus: (day: Int, slot: MealSlot, status: MealStatus) -> Unit,
    onLockedCellTapped: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val monthName = BengaliFormatters.bengaliMonths[selectedMonthZeroBased]
    val yearBengali = BengaliFormatters.toBengaliNumber(selectedYear)
    val monthMealsMap = member.mealsByMonth[monthKey].orEmpty()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Back navigation & Admin quick actions
            item(key = "top_action_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("back_to_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ফিরে যান")
                    }
                    if (isAdmin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onEditMember,
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "তথ্য সম্পাদনা",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onDeleteMember,
                                modifier = Modifier.testTag("delete_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "সদস্য মুছুন",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // 1. Top Identity Header (Member Name + Father's Name beside it, Personal & Family phones below)
            item(key = "identity_header") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = member.name.take(1),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = "পিতা: ${member.fatherName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = "নিজস্ব মোবাইল নম্বর",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "নিজস্ব: ${member.personalPhone}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FamilyRestroom,
                                        contentDescription = "পরিবারের মোবাইল নম্বর",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "পরিবার: ${member.familyPhone}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Financial Status Row (জমা ও বাকির খাতা) — Two clean side-by-side summary cards
            item(key = "financial_status_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: জমা (Deposit)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .let {
                                if (isAdmin) it.clickable(onClick = onEditDepositClick) else it
                            }
                            .testTag("deposit_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "জমা",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (isAdmin) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "জমা সম্পাদনা",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = BengaliFormatters.formatTaka(summary.deposit),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (isAdmin) "সম্পাদনা করতে ট্যাপ করুন" else "$monthName মাসের জমা",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Card 2: বাকির খাতা (Due Ledger)
                    val isDue = summary.dueAmount > 0.01
                    val containerColor = if (isDue) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    }
                    val contentColor = if (isDue) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("due_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "বাকির খাতা",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor
                                )
                            }
                            Text(
                                text = BengaliFormatters.formatTaka(kotlin.math.abs(summary.dueAmount)),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = contentColor
                            )
                            Text(
                                text = if (isDue) "মোট বাকি রয়েছে" else if (summary.dueAmount < -0.01) "অগ্রিম জমা রয়েছে" else "সম্পূর্ণ পরিশোধিত",
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // 3. Admin-Only Private Document Section
            item(key = "private_documents_section") {
                PrivateDocumentsSection(
                    member = member,
                    isAdmin = isAdmin,
                    isExpanded = isPrivateDocsExpanded,
                    onToggleExpand = onTogglePrivateDocs,
                    onAttachDocument = onAttachDocument,
                    onRemoveDocument = onRemoveDocument,
                    onSaveAdminNotes = onSaveAdminNotes
                )
            }

            // 4. Month & Year Selector
            item(key = "month_year_selector") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "মাস ও সাল নির্বাচন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            YearDropdownButton(
                                selectedYear = selectedYear,
                                onSelectYear = onSelectYear
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(BengaliFormatters.bengaliMonths) { idx, label ->
                                val selected = idx == selectedMonthZeroBased
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectMonth(idx) },
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("month_chip_$idx")
                                )
                            }
                        }
                    }
                }
            }

            // 5. Meal Rates Card (Directly above the Daily Attendance Table)
            item(key = "meal_rates_section") {
                MealRatesCard(
                    monthLabel = "$monthName $yearBengali",
                    rates = currentRates,
                    isAdmin = isAdmin,
                    onUpdateRates = onUpdateRates
                )
            }

            // 6. Sequential Daily Meal Table Header & Master Unlock Toggle
            item(key = "daily_table_header") {
                Card(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "দৈনিক মিল শিট ($monthName)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAdmin) {
                                        "টিক (✓) বা ক্রস (✕) দিলে ঘরটি স্বয়ংক্রিয়ভাবে লক (🔒) হবে"
                                    } else {
                                        "শুধুমাত্র দেখার মোড — পরিবর্তনের জন্য অ্যাডমিন লগইন প্রয়োজন"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isAdmin) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onToggleMasterUnlock,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSheetMasterUnlocked) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("master_unlock_button")
                                ) {
                                    Icon(
                                        imageVector = if (isSheetMasterUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isSheetMasterUnlocked) "লক করুন" else "লক খুলুন",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Column headers
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "তারিখ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(0.95f)
                                )
                                Text(
                                    text = "সকাল",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "দুপুর",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "রাত",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "মোট",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(0.75f)
                                )
                                if (isAdmin) {
                                    Text(
                                        text = "লক",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(40.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sequential Daily Rows (1 to 30/31)
            items(count = daysInMonth, key = { idx -> "day_${monthKey}_${idx + 1}" }) { idx ->
                val day = idx + 1
                val record = monthMealsMap[day.toString()] ?: DayMealRecord()
                val isRowUnlocked = isSheetMasterUnlocked || unlockedRowDays.contains(day)

                DailyMealRowItem(
                    day = day,
                    record = record,
                    isAdmin = isAdmin,
                    isRowUnlocked = isRowUnlocked,
                    onToggleRowUnlock = { onToggleRowUnlock(day) },
                    onSelectStatus = { slot, status -> onSetMealCellStatus(day, slot, status) },
                    onLockedTap = onLockedCellTapped
                )
            }

            // 7. Monthly Summary Card at the bottom
            item(key = "monthly_summary_footer") {
                MonthlySummaryCard(
                    monthLabel = "$monthName $yearBengali",
                    summary = summary
                )
            }
        }
    }
}

@Composable
private fun YearDropdownButton(
    selectedYear: Int,
    onSelectYear: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("year_selector_button")
        ) {
            Text(
                text = "সাল: ${BengaliFormatters.toBengaliNumber(selectedYear)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            BengaliFormatters.availableYears.forEach { year ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = BengaliFormatters.toBengaliNumber(year),
                            fontWeight = if (year == selectedYear) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelectYear(year)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun MealRatesCard(
    monthLabel: String,
    rates: MonthlyRates,
    isAdmin: Boolean,
    onUpdateRates: (morning: Double, lunch: Double, dinner: Double) -> Unit
) {
    var morningText by remember(monthLabel, rates.morningRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(rates.morningRate))
    }
    var lunchText by remember(monthLabel, rates.lunchRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(rates.lunchRate))
    }
    var dinnerText by remember(monthLabel, rates.dinnerRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(rates.dinnerRate))
    }

    val parsedMorning = BengaliFormatters.parsePositiveDouble(morningText) ?: rates.morningRate
    val parsedLunch = BengaliFormatters.parsePositiveDouble(lunchText) ?: rates.lunchRate
    val parsedDinner = BengaliFormatters.parsePositiveDouble(dinnerText) ?: rates.dinnerRate
    val hasPendingChanges = kotlin.math.abs(parsedMorning - rates.morningRate) > 0.001 ||
        kotlin.math.abs(parsedLunch - rates.lunchRate) > 0.001 ||
        kotlin.math.abs(parsedDinner - rates.dinnerRate) > 0.001

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "মিল রেট ($monthLabel)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isAdmin && hasPendingChanges) {
                    Button(
                        onClick = { onUpdateRates(parsedMorning, parsedLunch, parsedDinner) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("save_rates_button")
                    ) {
                        Text("রেট সংরক্ষণ", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RateInputBox(
                    label = "সকালের রেট (৳)",
                    value = morningText,
                    enabled = isAdmin,
                    onValueChange = { morningText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("morning_rate_input")
                )
                RateInputBox(
                    label = "দুপুরের রেট (৳)",
                    value = lunchText,
                    enabled = isAdmin,
                    onValueChange = { lunchText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lunch_rate_input")
                )
                RateInputBox(
                    label = "রাতের রেট (৳)",
                    value = dinnerText,
                    enabled = isAdmin,
                    onValueChange = { dinnerText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dinner_rate_input")
                )
            }
        }
    }
}

@Composable
private fun RateInputBox(
    label: String,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun DailyMealRowItem(
    day: Int,
    record: DayMealRecord,
    isAdmin: Boolean,
    isRowUnlocked: Boolean,
    onToggleRowUnlock: () -> Unit,
    onSelectStatus: (MealSlot, MealStatus) -> Unit,
    onLockedTap: () -> Unit
) {
    val hasAnyLockedCell = record.morning.isLocked || record.lunch.isLocked || record.dinner.isLocked

    Surface(
        color = if (day % 2 == 0) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date column
            Text(
                text = BengaliFormatters.toBengaliDayPadded(day),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.95f)
            )

            // Morning cell
            MealCellButton(
                cell = record.morning,
                isAdmin = isAdmin,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_morning",
                onSelectStatus = { onSelectStatus(MealSlot.MORNING, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            // Lunch cell
            MealCellButton(
                cell = record.lunch,
                isAdmin = isAdmin,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_lunch",
                onSelectStatus = { onSelectStatus(MealSlot.LUNCH, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            // Dinner cell
            MealCellButton(
                cell = record.dinner,
                isAdmin = isAdmin,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_dinner",
                onSelectStatus = { onSelectStatus(MealSlot.DINNER, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            // Daily total
            Box(
                modifier = Modifier.weight(0.75f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = if (record.totalPresentCount > 0) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = BengaliFormatters.toBengaliNumber(record.totalPresentCount),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (record.totalPresentCount > 0) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Per-row unlock toggle for Admins
            if (isAdmin) {
                Box(
                    modifier = Modifier.width(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasAnyLockedCell) {
                        IconButton(
                            onClick = onToggleRowUnlock,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("row_unlock_$day")
                        ) {
                            Icon(
                                imageVector = if (isRowUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                contentDescription = if (isRowUnlocked) "সারি লক করুন" else "সারি আনলক করুন",
                                tint = if (isRowUnlocked) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealCellButton(
    cell: MealCell,
    isAdmin: Boolean,
    isRowUnlocked: Boolean,
    testTag: String,
    onSelectStatus: (MealStatus) -> Unit,
    onLockedTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val canEditCell = isAdmin && (!cell.isLocked || isRowUnlocked)

    val bgColor: Color
    val contentColor: Color
    val borderColor: Color

    when (cell.status) {
        MealStatus.PRESENT -> {
            bgColor = MaterialTheme.colorScheme.primaryContainer
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        }
        MealStatus.ABSENT -> {
            bgColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.onErrorContainer
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        }
        MealStatus.UNMARKED -> {
            bgColor = MaterialTheme.colorScheme.surface
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            borderColor = MaterialTheme.colorScheme.outlineVariant
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(bgColor)
                .border(
                    width = if (isRowUnlocked && cell.isLocked) 1.5.dp else 1.dp,
                    color = if (isRowUnlocked && cell.isLocked) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        borderColor
                    },
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(enabled = isAdmin) {
                    if (canEditCell) {
                        menuExpanded = true
                    } else {
                        onLockedTap()
                    }
                }
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                when (cell.status) {
                    MealStatus.PRESENT -> {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "মিল চালু",
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    MealStatus.ABSENT -> {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "মিল বন্ধ",
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    MealStatus.UNMARKED -> {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "ফাঁকা",
                            tint = contentColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (cell.isLocked) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (isRowUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = if (isRowUnlocked) "আনলক করা" else "লক করা",
                        tint = if (isRowUnlocked) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            contentColor.copy(alpha = 0.7f)
                        },
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("✓  টিক (মিল চালু ও লক)") },
                onClick = {
                    menuExpanded = false
                    onSelectStatus(MealStatus.PRESENT)
                }
            )
            DropdownMenuItem(
                text = { Text("✕  ক্রস (মিল বন্ধ ও লক)") },
                onClick = {
                    menuExpanded = false
                    onSelectStatus(MealStatus.ABSENT)
                }
            )
            if (cell.status != MealStatus.UNMARKED) {
                DropdownMenuItem(
                    text = { Text("—  ফাঁকা করুন (আনলক)") },
                    onClick = {
                        menuExpanded = false
                        onSelectStatus(MealStatus.UNMARKED)
                    }
                )
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    monthLabel: String,
    summary: MonthlySummary
) {
    val isDue = summary.dueAmount > 0.01

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
            .testTag("monthly_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "মাসিক হিসাবের সারসংক্ষেপ ($monthLabel)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SummaryRowItem("মোট সকালের মিল", BengaliFormatters.toBengaliNumber(summary.morningCount))
            SummaryRowItem("মোট দুপুরের মিল", BengaliFormatters.toBengaliNumber(summary.lunchCount))
            SummaryRowItem("মোট রাতের মিল", BengaliFormatters.toBengaliNumber(summary.dinnerCount))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SummaryRowItem(
                label = "সর্বমোট মিল",
                value = BengaliFormatters.toBengaliNumber(summary.totalMeals),
                isHighlighted = true
            )
            SummaryRowItem(
                label = "মোট বিল (৳)",
                value = BengaliFormatters.formatTaka(summary.totalBill),
                isHighlighted = true
            )
            SummaryRowItem(
                label = "জমা (৳)",
                value = BengaliFormatters.formatTaka(summary.deposit),
                valueColor = MaterialTheme.colorScheme.primary
            )

            Surface(
                color = if (isDue) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDue) "বাকির খাতা (৳)" else "বাকির খাতা (অগ্রিম/পরিশোধিত)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDue) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                    Text(
                        text = BengaliFormatters.formatTaka(kotlin.math.abs(summary.dueAmount)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDue) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRowItem(
    label: String,
    value: String,
    isHighlighted: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isHighlighted) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (isHighlighted) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
