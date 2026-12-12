package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BazarCategory
import com.example.data.BazarExpenseItem
import com.example.data.BazarStockItem
import com.example.data.CookedDishEntry
import com.example.data.CookingIngredientEntry
import com.example.data.CookingSession
import com.example.data.DailyCookingRecord
import com.example.data.MessBillHelper
import com.example.util.BengaliFormatters
import java.util.Calendar

private enum class BazarSectionFilter(val bengaliLabel: String) {
    ALL("সব হিসাব"),
    DAILY_COOKING("দৈনিক রান্না"),
    BAZAR("বাজারের খরচ"),
    STOCK_BUDGET("মজুত ও বাজেট")
}

@Composable
fun BazarExpenseLedgerScreen(
    selectedYear: Int,
    selectedMonthZeroBased: Int,
    daysInMonth: Int,
    expenses: List<BazarExpenseItem>,
    stockItems: List<BazarStockItem>,
    cookingLogs: List<DailyCookingRecord>,
    monthlyBudget: Double,
    totalMemberDeposits: Double,
    totalMemberBills: Double,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onUpdateMonthlyBudget: (Double) -> Unit,
    onUpsertStockItem: (
        existingId: String?,
        name: String,
        unit: String,
        startingQuantity: Double,
        purchasedQuantity: Double,
        consumedQuantity: Double,
        actualRemainingQuantity: Double?
    ) -> Unit,
    onDeleteStockItem: (String) -> Unit,
    onUpsertCookingRecord: (
        existingId: String?,
        day: Int,
        session: CookingSession,
        dishes: List<CookedDishEntry>,
        ingredients: List<CookingIngredientEntry>,
        notes: String
    ) -> Unit,
    onDeleteCookingRecord: (String) -> Unit,
    onAddExpense: (day: Int, category: BazarCategory, description: String, riceBags: Double, amount: Double) -> Unit,
    onUpdateExpense: (expenseId: String, day: Int, category: BazarCategory, description: String, riceBags: Double, amount: Double) -> Unit,
    onDeleteExpense: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableStateOf(BazarSectionFilter.ALL) }
    var selectedDayFilter by remember(selectedYear, selectedMonthZeroBased) { mutableStateOf<Int?>(null) }
    var dialogInitialDay by remember { mutableIntStateOf(1) }
    var editingExpense by remember { mutableStateOf<BazarExpenseItem?>(null) }
    var showBazarDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingStockItem by remember { mutableStateOf<BazarStockItem?>(null) }
    var showStockDialog by remember { mutableStateOf(false) }
    var editingCookingRecord by remember { mutableStateOf<DailyCookingRecord?>(null) }
    var showCookingDialog by remember { mutableStateOf(false) }
    var cookingDialogInitialDay by remember { mutableIntStateOf(1) }

    val todayDay = remember(daysInMonth) {
        Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceIn(1, daysInMonth)
    }

    val monthName = BengaliFormatters.bengaliMonths[selectedMonthZeroBased]
    val yearBengali = BengaliFormatters.toBengaliNumber(selectedYear)

    val firewoodTotal = expenses.filter { it.category == BazarCategory.FIREWOOD }.sumOf { it.amount }
    val riceExpenses = expenses.filter { it.category == BazarCategory.RICE }
    val riceTotal = riceExpenses.sumOf { it.amount }
    val totalRiceBags = riceExpenses.sumOf { it.riceBags }
    val oilSpicesTotal = expenses.filter { it.category == BazarCategory.OIL_SPICES }.sumOf { it.amount }
    val otherTotal = expenses.filter { it.category == BazarCategory.OTHER }.sumOf { it.amount }
    val grandTotal = firewoodTotal + riceTotal + oilSpicesTotal + otherTotal
    val cashBalance = totalMemberDeposits - grandTotal

    val filteredExpenses = remember(expenses, selectedDayFilter) {
        if (selectedDayFilter == null) expenses else expenses.filter { it.day == selectedDayFilter }
    }
    val filteredCookingLogs = remember(cookingLogs, selectedDayFilter) {
        if (selectedDayFilter == null) cookingLogs else cookingLogs.filter { it.day == selectedDayFilter }
    }
    val groupedByDay = remember(filteredExpenses) {
        filteredExpenses.groupBy { it.day }.toSortedMap()
    }
    val daysWithEntries = remember(expenses, cookingLogs) {
        expenses.map { it.day }.toSet() + cookingLogs.map { it.day }.toSet()
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Month & Year Selector
            item(key = "bazar_month_selector") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "মাসিক বাজারের হিসাব ($monthName $yearBengali)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextIdx = (BengaliFormatters.availableYears.indexOf(selectedYear) + 1) %
                                        BengaliFormatters.availableYears.size
                                    onSelectYear(BengaliFormatters.availableYears[nextIdx])
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(yearBengali)
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(BengaliFormatters.bengaliMonths) { idx, label ->
                                FilterChip(
                                    selected = idx == selectedMonthZeroBased,
                                    onClick = { onSelectMonth(idx) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Quick Section Switcher
            item(key = "bazar_section_switcher") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BazarSectionFilter.entries.size) { idx ->
                        val section = BazarSectionFilter.entries[idx]
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = {
                                Text(
                                    text = section.bengaliLabel,
                                    fontWeight = if (selectedSection == section) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("bazar_section_chip_${section.name.lowercase()}")
                        )
                    }
                }
            }

            if (selectedSection == BazarSectionFilter.ALL || selectedSection == BazarSectionFilter.BAZAR) {
            // 4 Category Totals Grid
            item(key = "bazar_category_totals") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BazarCategoryCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            title = "লাকড়ি",
                            subtitle = "জ্বালানি খরচ",
                            amount = firewoodTotal,
                            modifier = Modifier.weight(1f)
                        )
                        BazarCategoryCard(
                            icon = Icons.Rounded.RiceBowl,
                            title = "চাউল",
                            subtitle = "মোট ${BengaliFormatters.formatEditableNumber(totalRiceBags)} বস্তা",
                            amount = riceTotal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BazarCategoryCard(
                            icon = Icons.Rounded.OilBarrel,
                            title = "তেল ও মসলা",
                            subtitle = "রান্নার উপকরণ",
                            amount = oilSpicesTotal,
                            modifier = Modifier.weight(1f)
                        )
                        BazarCategoryCard(
                            icon = Icons.Rounded.ShoppingBasket,
                            title = "অন্যান্য",
                            subtitle = "কাঁচাবাজার ও বিবিধ",
                            amount = otherTotal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Total Reconciliation Card
            item(key = "bazar_reconciliation") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "মোট মাসিক বাজার খরচ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(grandTotal),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "সদস্যদের মোট জমা: ${BengaliFormatters.formatTaka(totalMemberDeposits)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "সদস্যদের মোট বিল: ${BengaliFormatters.formatTaka(totalMemberBills)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = if (cashBalance >= 0) {
                                "হাতে ক্যাশ অবশিষ্ট: ${BengaliFormatters.formatTaka(cashBalance)}"
                            } else {
                                "ম্যানেজার ভর্তুকি / ঘাটতি: ${BengaliFormatters.formatTaka(kotlin.math.abs(cashBalance))}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            }

            if (selectedSection == BazarSectionFilter.ALL || selectedSection == BazarSectionFilter.STOCK_BUDGET) {
            // Bazar Budget vs. Actual Expenditure Section
            item(key = "bazar_budget_vs_actual") {
                val budgetComparison = MessBillHelper.computeBazarBudgetComparison(
                    budget = monthlyBudget,
                    actualExpense = grandTotal
                )
                val hasBudget = budgetComparison.budget > 0.0
                val isSurplus = budgetComparison.isSurplus
                val absDiff = kotlin.math.abs(budgetComparison.difference)

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        when {
                            !hasBudget -> MaterialTheme.colorScheme.outlineVariant
                            isSurplus -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else -> MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bazar_budget_vs_actual_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "বাজার বাজেট ও প্রকৃত খরচ ($monthName)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { showBudgetDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("edit_bazar_budget_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (hasBudget) "বাজেট পরিবর্তন" else "বাজেট সেট করুন",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "নির্ধারিত বাজার বাজেট",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (hasBudget) BengaliFormatters.formatTaka(budgetComparison.budget) else "নির্ধারিত নয় (৳ ০)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "প্রকৃত বাজার খরচ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(budgetComparison.actualExpense),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = when {
                                !hasBudget -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                isSurplus -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        !hasBudget -> "উদ্বৃত্ত / ঘাটতি জানতে বাজেট সেট করুন"
                                        isSurplus -> "বাজেট উদ্বৃত্ত (সাশ্রয়)"
                                        else -> "বাজেট ঘাটতি (অতিরিক্ত খরচ)"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        !hasBudget -> MaterialTheme.colorScheme.onSurfaceVariant
                                        isSurplus -> MaterialTheme.colorScheme.onTertiaryContainer
                                        else -> MaterialTheme.colorScheme.onErrorContainer
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (hasBudget) {
                                    Text(
                                        text = if (isSurplus) {
                                            "+ ${BengaliFormatters.formatTaka(absDiff)}"
                                        } else {
                                            "− ${BengaliFormatters.formatTaka(absDiff)}"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSurplus) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bazar Stock Tracking Table (চাল, আলু, তেল, পেঁয়াজ ও অন্যান্য মজুত)
            item(key = "bazar_stock_tracking") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bazar_stock_tracking_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = Icons.Rounded.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "বাজারের মজুত ও হিসাব ($monthName)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "চাল, আলু, তেল, পেঁয়াজ সহ নিত্যপণ্যের স্টক",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    editingStockItem = null
                                    showStockDialog = true
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("add_stock_item_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আইটেম যোগ", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "পণ্য",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.95f)
                            )
                            Text(
                                text = "শুরু + কেনা",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1.05f)
                            )
                            Text(
                                text = "খরচ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.75f)
                            )
                            Text(
                                text = "অবশিষ্ট / উদ্বৃত্ত-ঘাটতি",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1.25f)
                            )
                            Spacer(modifier = Modifier.width(64.dp))
                        }

                        if (stockItems.isEmpty()) {
                            Text(
                                text = "কোনো স্টক আইটেম নেই। 'আইটেম যোগ' বাটনে চাপ দিয়ে যোগ করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            stockItems.forEachIndexed { idx, stock ->
                                val diff = stock.surplusOrShortage
                                val expected = stock.expectedRemaining
                                val displayRemaining = stock.actualRemainingQuantity ?: expected

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            editingStockItem = stock
                                            showStockDialog = true
                                        }
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                        .testTag("stock_row_${stock.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(0.95f)) {
                                        Text(
                                            text = stock.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "(${stock.unit})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1.05f)) {
                                        Text(
                                            text = "${BengaliFormatters.formatEditableNumber(stock.startingQuantity)} + ${BengaliFormatters.formatEditableNumber(stock.purchasedQuantity)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "মোট ${BengaliFormatters.formatEditableNumber(stock.totalAvailable)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Text(
                                        text = BengaliFormatters.formatEditableNumber(stock.consumedQuantity),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(0.75f)
                                    )

                                    Column(
                                        modifier = Modifier.weight(1.25f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${BengaliFormatters.formatEditableNumber(displayRemaining)} ${stock.unit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val (badgeText, badgeContainer, badgeContent) = when {
                                            diff != null && kotlin.math.abs(diff) < 0.005 -> Triple(
                                                "সঠিক মিল",
                                                MaterialTheme.colorScheme.primaryContainer,
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            diff != null && diff > 0 -> Triple(
                                                "উদ্বৃত্ত +${BengaliFormatters.formatEditableNumber(diff)}",
                                                MaterialTheme.colorScheme.tertiaryContainer,
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                            diff != null && diff < 0 -> Triple(
                                                "ঘাটতি −${BengaliFormatters.formatEditableNumber(kotlin.math.abs(diff))}",
                                                MaterialTheme.colorScheme.errorContainer,
                                                MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            expected < -0.005 -> Triple(
                                                "ঘাটতি −${BengaliFormatters.formatEditableNumber(kotlin.math.abs(expected))}",
                                                MaterialTheme.colorScheme.errorContainer,
                                                MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            else -> Triple(
                                                "হিসাবকৃত অবশিষ্ট",
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            color = badgeContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = badgeContent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                editingStockItem = stock
                                                showStockDialog = true
                                            },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("edit_stock_${stock.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "${stock.name} সম্পাদনা",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteStockItem(stock.id) },
                                            modifier = Modifier
                                                .size(32.dp)
                                                .testTag("delete_stock_${stock.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "${stock.name} মুছুন",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                if (idx < stockItems.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Shared Date-wise Filter Strip (for Daily Cooking & Bazar Expenses)
            if (selectedSection == BazarSectionFilter.ALL ||
                selectedSection == BazarSectionFilter.DAILY_COOKING ||
                selectedSection == BazarSectionFilter.BAZAR
            ) {
                item(key = "bazar_shared_day_filter") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedDayFilter == null,
                                onClick = { selectedDayFilter = null },
                                label = { Text("সব তারিখ") }
                            )
                        }
                        items(count = daysInMonth) { idx ->
                            val day = idx + 1
                            val hasEntry = daysWithEntries.contains(day)
                            FilterChip(
                                selected = selectedDayFilter == day,
                                onClick = {
                                    selectedDayFilter = if (selectedDayFilter == day) null else day
                                },
                                label = {
                                    Text(
                                        text = if (hasEntry) {
                                            "${BengaliFormatters.toBengaliDayPadded(day)} •"
                                        } else {
                                            BengaliFormatters.toBengaliDayPadded(day)
                                        },
                                        fontWeight = if (hasEntry) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Daily Cooking & Ingredients Section
            if (selectedSection == BazarSectionFilter.ALL || selectedSection == BazarSectionFilter.DAILY_COOKING) {
                item(key = "bazar_daily_cooking_section") {
                    BazarDailyCookingSection(
                        monthName = monthName,
                        todayDay = todayDay,
                        selectedDayFilter = selectedDayFilter,
                        cookingLogs = filteredCookingLogs,
                        onAddCookingClick = { initialDay ->
                            editingCookingRecord = null
                            cookingDialogInitialDay = initialDay
                            showCookingDialog = true
                        },
                        onEditCookingClick = { record ->
                            editingCookingRecord = record
                            cookingDialogInitialDay = record.day
                            showCookingDialog = true
                        },
                        onDeleteCookingClick = onDeleteCookingRecord
                    )
                }
            }

            if (selectedSection == BazarSectionFilter.ALL || selectedSection == BazarSectionFilter.BAZAR) {
            // Bazar Expense Header
            item(key = "bazar_date_filter_and_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "তারিখ অনুযায়ী বাজারের তালিকা",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "মোট এন্ট্রি: ${BengaliFormatters.toBengaliNumber(filteredExpenses.size)} টি",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingExpense = null
                            dialogInitialDay = selectedDayFilter ?: todayDay
                            showBazarDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_bazar_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("বাজার যোগ করুন")
                    }
                }
            }

            if (groupedByDay.isEmpty()) {
                item(key = "empty_bazar") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Receipt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = if (selectedDayFilter != null) {
                                    "${BengaliFormatters.toBengaliDayPadded(selectedDayFilter!!)} $monthName তারিখে এখনো কোনো বাজার লেখা হয়নি।"
                                } else {
                                    "এই মাসে এখনো কোনো বাজারের খরচ লেখা হয়নি।"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    editingExpense = null
                                    dialogInitialDay = selectedDayFilter ?: todayDay
                                    showBazarDialog = true
                                }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("এই তারিখে বাজার লিখুন")
                            }
                        }
                    }
                }
            } else {
                groupedByDay.forEach { (day, dayItems) ->
                    val dayTotal = dayItems.sumOf { it.amount }
                    item(key = "bazar_day_group_$day") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Date Group Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Today,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${BengaliFormatters.toBengaliDayPadded(day)} $monthName",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "মোট: ${BengaliFormatters.formatTaka(dayTotal)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            editingExpense = null
                                            dialogInitialDay = day
                                            showBazarDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("যোগ")
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                dayItems.forEachIndexed { idx, item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = item.category.bengaliLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (item.category == BazarCategory.RICE && item.riceBags > 0) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "${BengaliFormatters.formatEditableNumber(item.riceBags)} বস্তা",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.description,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        Text(
                                            text = BengaliFormatters.formatTaka(item.amount),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = {
                                                editingExpense = item
                                                dialogInitialDay = item.day
                                                showBazarDialog = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "বাজার সম্পাদনা",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteExpense(item.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "মুছুন",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (idx < dayItems.lastIndex) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showBazarDialog) {
        BazarExpenseEditorDialog(
            existingExpense = editingExpense,
            initialDay = dialogInitialDay,
            monthName = monthName,
            maxDay = daysInMonth,
            onSave = { day, category, desc, bags, amt ->
                val target = editingExpense
                if (target == null) {
                    onAddExpense(day, category, desc, bags, amt)
                } else {
                    onUpdateExpense(target.id, day, category, desc, bags, amt)
                }
                showBazarDialog = false
                editingExpense = null
            },
            onDismiss = {
                showBazarDialog = false
                editingExpense = null
            }
        )
    }

    if (showBudgetDialog) {
        BazarBudgetEditorDialog(
            monthLabel = "$monthName $yearBengali",
            currentBudget = monthlyBudget,
            onSave = { newBudget ->
                onUpdateMonthlyBudget(newBudget)
                showBudgetDialog = false
            },
            onDismiss = { showBudgetDialog = false }
        )
    }

    if (showStockDialog) {
        BazarStockEditorDialog(
            existingItem = editingStockItem,
            monthLabel = "$monthName $yearBengali",
            onSave = { name, unit, startingQty, purchasedQty, consumedQty, actualRemainingQty ->
                onUpsertStockItem(
                    editingStockItem?.id,
                    name,
                    unit,
                    startingQty,
                    purchasedQty,
                    consumedQty,
                    actualRemainingQty
                )
                showStockDialog = false
                editingStockItem = null
            },
            onDismiss = {
                showStockDialog = false
                editingStockItem = null
            }
        )
    }

    if (showCookingDialog) {
        DailyCookingEditorDialog(
            existingRecord = editingCookingRecord,
            initialDay = cookingDialogInitialDay,
            monthName = monthName,
            maxDay = daysInMonth,
            stockItemNames = stockItems.map { it.name },
            onSave = { day, session, dishes, ingredients, notes ->
                onUpsertCookingRecord(
                    editingCookingRecord?.id,
                    day,
                    session,
                    dishes,
                    ingredients,
                    notes
                )
                showCookingDialog = false
                editingCookingRecord = null
            },
            onDismiss = {
                showCookingDialog = false
                editingCookingRecord = null
            }
        )
    }
}

@Composable
private fun BazarStockEditorDialog(
    existingItem: BazarStockItem?,
    monthLabel: String,
    onSave: (
        name: String,
        unit: String,
        startingQuantity: Double,
        purchasedQuantity: Double,
        consumedQuantity: Double,
        actualRemainingQuantity: Double?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var nameText by remember(existingItem) { mutableStateOf(existingItem?.name.orEmpty()) }
    var unitText by remember(existingItem) { mutableStateOf(existingItem?.unit ?: "কেজি") }
    var startingText by remember(existingItem) {
        mutableStateOf(
            if (existingItem != null && existingItem.startingQuantity > 0.0) {
                BengaliFormatters.formatEditableNumber(existingItem.startingQuantity)
            } else {
                ""
            }
        )
    }
    var purchasedText by remember(existingItem) {
        mutableStateOf(
            if (existingItem != null && existingItem.purchasedQuantity > 0.0) {
                BengaliFormatters.formatEditableNumber(existingItem.purchasedQuantity)
            } else {
                ""
            }
        )
    }
    var consumedText by remember(existingItem) {
        mutableStateOf(
            if (existingItem != null && existingItem.consumedQuantity > 0.0) {
                BengaliFormatters.formatEditableNumber(existingItem.consumedQuantity)
            } else {
                ""
            }
        )
    }
    var actualRemainingText by remember(existingItem) {
        mutableStateOf(
            existingItem?.actualRemainingQuantity?.let { BengaliFormatters.formatEditableNumber(it) }.orEmpty()
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val previewStarting = BengaliFormatters.parsePositiveDouble(startingText) ?: 0.0
    val previewPurchased = BengaliFormatters.parsePositiveDouble(purchasedText) ?: 0.0
    val previewConsumed = BengaliFormatters.parsePositiveDouble(consumedText) ?: 0.0
    val previewExpected = (previewStarting + previewPurchased) - previewConsumed
    val previewActual = if (actualRemainingText.isBlank()) null else BengaliFormatters.parsePositiveDouble(actualRemainingText)
    val previewDiff = previewActual?.let { it - previewExpected }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingItem == null) "নতুন স্টক আইটেম ($monthLabel)"
                else "${existingItem.name} — মজুত ও হিসাব ($monthLabel)"
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = {
                            nameText = it
                            errorMsg = null
                        },
                        label = { Text("পণ্যের নাম *") },
                        placeholder = { Text("চাল / আলু / তেল") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("stock_name_input")
                    )
                    OutlinedTextField(
                        value = unitText,
                        onValueChange = { unitText = it },
                        label = { Text("একক") },
                        placeholder = { Text("কেজি / লিটার") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stock_unit_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startingText,
                        onValueChange = {
                            startingText = it
                            errorMsg = null
                        },
                        label = { Text("শুরুর মজুত") },
                        placeholder = { Text("০") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stock_starting_input")
                    )
                    OutlinedTextField(
                        value = purchasedText,
                        onValueChange = {
                            purchasedText = it
                            errorMsg = null
                        },
                        label = { Text("নতুন কেনা") },
                        placeholder = { Text("০") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stock_purchased_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = consumedText,
                        onValueChange = {
                            consumedText = it
                            errorMsg = null
                        },
                        label = { Text("ব্যবহৃত / খরচ") },
                        placeholder = { Text("০") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stock_consumed_input")
                    )
                    OutlinedTextField(
                        value = actualRemainingText,
                        onValueChange = {
                            actualRemainingText = it
                            errorMsg = null
                        },
                        label = { Text("হাতে অবশিষ্ট (ঐচ্ছিক)") },
                        placeholder = { Text("হিসাব: ${BengaliFormatters.formatEditableNumber(previewExpected)}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stock_actual_remaining_input")
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val cleanUnit = unitText.trim().ifBlank { "কেজি" }
                        Text(
                            text = "হিসাবকৃত অবশিষ্ট: ${BengaliFormatters.formatEditableNumber(previewExpected)} $cleanUnit",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (previewDiff != null) {
                            val statusText = when {
                                kotlin.math.abs(previewDiff) < 0.005 -> "উদ্বৃত্ত/ঘাটতি: সঠিক মিল (০ $cleanUnit)"
                                previewDiff > 0 -> "উদ্বৃত্ত: +${BengaliFormatters.formatEditableNumber(previewDiff)} $cleanUnit"
                                else -> "ঘাটতি: −${BengaliFormatters.formatEditableNumber(kotlin.math.abs(previewDiff))} $cleanUnit"
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (previewDiff < -0.005) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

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
                    val cleanName = nameText.trim()
                    val starting = BengaliFormatters.parsePositiveDouble(startingText)
                    val purchased = BengaliFormatters.parsePositiveDouble(purchasedText)
                    val consumed = BengaliFormatters.parsePositiveDouble(consumedText)
                    val actualRemaining = if (actualRemainingText.isBlank()) {
                        null
                    } else {
                        BengaliFormatters.parsePositiveDouble(actualRemainingText)
                    }
                    when {
                        cleanName.isEmpty() -> errorMsg = "পণ্যের নাম লিখুন।"
                        starting == null || purchased == null || consumed == null ||
                            (actualRemainingText.isNotBlank() && actualRemaining == null) ->
                            errorMsg = "সঠিক ধনাত্মক সংখ্যা লিখুন।"
                        else -> onSave(cleanName, unitText, starting, purchased, consumed, actualRemaining)
                    }
                },
                modifier = Modifier.testTag("save_stock_item_button")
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

@Composable
private fun BazarBudgetEditorDialog(
    monthLabel: String,
    currentBudget: Double,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var budgetText by remember(currentBudget) {
        mutableStateOf(
            if (currentBudget > 0.0) BengaliFormatters.formatEditableNumber(currentBudget) else ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("মাসিক বাজার বাজেট ($monthLabel)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "এই মাসের জন্য নির্ধারিত বাজারের বাজেট লিখুন। প্রকৃত বাজার খরচের সাথে তুলনা করে উদ্বৃত্ত বা ঘাটতি স্বয়ংক্রিয়ভাবে হিসাব হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = {
                        budgetText = it
                        errorMsg = null
                    },
                    label = { Text("মাসিক বাজেট (৳)") },
                    placeholder = { Text("যেমন: ২৫০০০") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bazar_budget_input")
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
                    val parsed = BengaliFormatters.parsePositiveDouble(budgetText)
                    if (parsed == null) {
                        errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                    } else {
                        onSave(parsed)
                    }
                },
                modifier = Modifier.testTag("save_bazar_budget_button")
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

@Composable
private fun BazarCategoryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    amount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = BengaliFormatters.formatTaka(amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BazarExpenseEditorDialog(
    existingExpense: BazarExpenseItem?,
    initialDay: Int,
    monthName: String,
    maxDay: Int,
    onSave: (day: Int, category: BazarCategory, description: String, riceBags: Double, amount: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember(existingExpense) {
        mutableStateOf(existingExpense?.category ?: BazarCategory.OTHER)
    }
    var selectedDay by remember(existingExpense, initialDay) {
        mutableIntStateOf((existingExpense?.day ?: initialDay).coerceIn(1, maxDay))
    }
    var descText by remember(existingExpense) { mutableStateOf(existingExpense?.description.orEmpty()) }
    var riceBagsText by remember(existingExpense) {
        mutableStateOf(
            if (existingExpense != null && existingExpense.riceBags > 0) {
                BengaliFormatters.formatEditableNumber(existingExpense.riceBags)
            } else {
                "১"
            }
        )
    }
    var amountText by remember(existingExpense) {
        mutableStateOf(
            if (existingExpense != null) BengaliFormatters.formatEditableNumber(existingExpense.amount) else ""
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingExpense == null) "তারিখ অনুযায়ী বাজার লিখুন" else "বাজারের তথ্য সম্পাদনা"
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
                    text = "খরচের ধরন:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BazarCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.bengaliLabel) }
                        )
                    }
                }

                if (selectedCategory == BazarCategory.RICE) {
                    OutlinedTextField(
                        value = riceBagsText,
                        onValueChange = { riceBagsText = it },
                        label = { Text("চাউলের পরিমাণ (বস্তা)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = descText,
                    onValueChange = { descText = it },
                    label = { Text("কী কী বাজার করা হয়েছে") },
                    placeholder = { Text("যেমন: আলু ২ কেজি, মাছ ১.৫ কেজি, ডাল, কাঁচা মরিচ") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bazar_description_input")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("মোট খরচ (৳) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bazar_amount_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bags = BengaliFormatters.parsePositiveDouble(riceBagsText) ?: 0.0
                    val amt = BengaliFormatters.parsePositiveDouble(amountText)
                    if (amt == null || amt <= 0.0) {
                        errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                    } else {
                        onSave(selectedDay, selectedCategory, descText, bags, amt)
                    }
                },
                modifier = Modifier.testTag("save_bazar_button")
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
