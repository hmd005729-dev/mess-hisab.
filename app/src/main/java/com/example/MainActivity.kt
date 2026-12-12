package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MessMember
import com.example.ui.MainAreaTab
import com.example.ui.MessViewModel
import com.example.ui.components.AdminAccessDialog
import com.example.ui.components.AppQrShareDialog
import com.example.ui.components.BazarExpenseLedgerScreen
import com.example.ui.components.DepositAndPreviousDueEditorDialog
import com.example.ui.components.EntryPageUnlockDialog
import com.example.ui.components.HomeSearchScreen
import com.example.ui.components.MemberEditorDialog
import com.example.ui.components.MemberProfileScreen
import com.example.ui.components.PaymentUnlockPinDialog
import com.example.ui.components.PrintableA4SummarySheet
import com.example.ui.components.QuickMessengerIdDialog
import com.example.ui.theme.MessHisabTheme
import com.example.util.BengaliFormatters
import com.example.util.ContactLauncher

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MessViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MessHisabTheme(darkTheme = uiState.appData.isDarkTheme) {
                MessHisabRootScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessHisabRootScreen(viewModel: MessViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var showAdminDialog by remember { mutableStateOf(false) }
    var editingMemberDialogTarget by remember { mutableStateOf<MessMember?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showDepositPrevDueDialogForMember by remember { mutableStateOf<MessMember?>(null) }
    var showPaymentUnlockDialogForMember by remember { mutableStateOf<MessMember?>(null) }
    var showPayEntryDialogForMember by remember { mutableStateOf<MessMember?>(null) }
    var showMemberSeparationDialog by remember { mutableStateOf(false) }
    var showEntryUnlockDialogForMember by remember { mutableStateOf<MessMember?>(null) }
    var messengerQuickTargetMember by remember { mutableStateOf<MessMember?>(null) }
    var showAppQrShareDialog by remember { mutableStateOf(false) }
    var pendingDeleteMember by remember { mutableStateOf<MessMember?>(null) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val monthLabel = "${BengaliFormatters.bengaliMonths[uiState.selectedMonthZeroBased]} ${
        BengaliFormatters.toBengaliNumber(uiState.selectedYear)
    }"

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!uiState.isA4PrintPreviewOpen) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestaurantMenu,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "মেস হিসাব",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = uiState.activeAdmin?.let { "অ্যাডমিন: ${it.name}" } ?: "সাধারণ মোড",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.isAdmin) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showAppQrShareDialog = true },
                            modifier = Modifier.testTag("app_qr_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "অ্যাপ QR কোড ও শেয়ার",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleDarkTheme() },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.appData.isDarkTheme) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = if (uiState.appData.isDarkTheme) {
                                    "লাইট মোড চালু করুন"
                                } else {
                                    "ডার্ক মোড চালু করুন"
                                }
                            )
                        }

                        FilledTonalButton(
                            onClick = { showAdminDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("admin_access_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isAdmin) {
                                    Icons.Rounded.AdminPanelSettings
                                } else {
                                    Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.isAdmin) "অ্যাডমিন" else "লগইন",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (uiState.isAdmin && uiState.selectedMember == null && !uiState.isA4PrintPreviewOpen) {
                NavigationBar {
                    NavigationBarItem(
                        selected = uiState.activeAdminTab == MainAreaTab.MEMBERS,
                        onClick = { viewModel.selectAdminTab(MainAreaTab.MEMBERS) },
                        icon = { Icon(Icons.Rounded.Groups, contentDescription = null) },
                        label = { Text("সদস্য ও মিল") },
                        modifier = Modifier.testTag("tab_members")
                    )
                    NavigationBarItem(
                        selected = uiState.activeAdminTab == MainAreaTab.BAZAR_LEDGER,
                        onClick = { viewModel.selectAdminTab(MainAreaTab.BAZAR_LEDGER) },
                        icon = { Icon(Icons.Rounded.ShoppingCart, contentDescription = null) },
                        label = { Text("বাজারের হিসাব") },
                        modifier = Modifier.testTag("tab_bazar_ledger")
                    )
                }
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val selectedMember = uiState.selectedMember
            when {
                selectedMember != null && uiState.isA4PrintPreviewOpen -> {
                    val summary = viewModel.computeMonthlySummary(
                        member = selectedMember,
                        monthKey = uiState.currentMonthKey,
                        rates = uiState.currentRates
                    )
                    PrintableA4SummarySheet(
                        member = selectedMember,
                        isAdmin = uiState.isAdmin,
                        monthLabel = monthLabel,
                        monthKey = uiState.currentMonthKey,
                        daysInMonth = uiState.daysInSelectedMonth,
                        rates = uiState.currentRates,
                        summary = summary,
                        onShowMessage = { viewModel.showMessage(it) },
                        onClose = { viewModel.setA4PrintPreviewOpen(false) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                selectedMember != null -> {
                    val summary = viewModel.computeMonthlySummary(
                        member = selectedMember,
                        monthKey = uiState.currentMonthKey,
                        rates = uiState.currentRates
                    )
                    MemberProfileScreen(
                        member = selectedMember,
                        isAdmin = uiState.isAdmin,
                        selectedYear = uiState.selectedYear,
                        selectedMonthZeroBased = uiState.selectedMonthZeroBased,
                        monthKey = uiState.currentMonthKey,
                        daysInMonth = uiState.daysInSelectedMonth,
                        currentRates = uiState.currentRates,
                        summary = summary,
                        isSheetMasterUnlocked = uiState.isSheetMasterUnlocked,
                        unlockedRowDays = uiState.unlockedRowDays,
                        isPrivateDocsExpanded = uiState.isPrivateDocsExpanded,
                        onBack = { viewModel.selectMember(null) },
                        onOpenA4PrintPreview = { viewModel.setA4PrintPreviewOpen(true) },
                        onSelectYear = { viewModel.selectYear(it) },
                        onSelectMonth = { viewModel.selectMonth(it) },
                        onEditMember = { editingMemberDialogTarget = selectedMember },
                        onDeleteMember = { pendingDeleteMember = selectedMember },
                        onEditDepositAndPrevDueClick = { showDepositPrevDueDialogForMember = selectedMember },
                        onSetDepositDeducted = { deducted ->
                            viewModel.setDepositDeducted(selectedMember.id, deducted)
                        },
                        onSaveWhatsAppImoPhone = { phone ->
                            viewModel.updateMemberWhatsAppImoPhone(selectedMember.id, phone)
                        },
                        onSaveMessengerId = { messengerId ->
                            viewModel.updateMemberMessengerId(selectedMember.id, messengerId)
                        },
                        onRequestMessengerIdDialog = { targetMember ->
                            messengerQuickTargetMember = targetMember
                        },
                        onShowMessage = { msg -> viewModel.showMessage(msg) },
                        onSetPaymentStatus = { status ->
                            viewModel.setPaymentStatusAndLock(selectedMember.id, status)
                        },
                        onOpenPayAmountDialog = { showPayEntryDialogForMember = selectedMember },
                        onRequestPaymentPinUnlock = { showPaymentUnlockDialogForMember = selectedMember },
                        onTogglePrivateDocs = { viewModel.togglePrivateDocsExpanded() },
                        onAttachDocument = { category, title, uri, isImage ->
                            viewModel.attachDocument(selectedMember.id, category, title, uri, isImage)
                        },
                        onRemoveDocument = { docId ->
                            viewModel.removeDocument(selectedMember.id, docId)
                        },
                        onSaveAdminNotes = { notes ->
                            viewModel.updateAdminNotes(selectedMember.id, notes)
                        },
                        onUpdateRates = { morning, lunch, dinner ->
                            viewModel.updateMonthlyRates(morning, lunch, dinner)
                        },
                        onToggleMasterUnlock = { viewModel.toggleMasterSheetUnlock() },
                        onToggleRowUnlock = { day -> viewModel.toggleRowUnlock(day) },
                        onSetMealCellQuantity = { day, slot, qty ->
                            viewModel.setMealCellQuantity(selectedMember.id, day, slot, qty)
                        },
                        onLockedCellTapped = {
                            viewModel.showMessage("পরিবর্তন করতে 'লক খুলুন' বাটন অথবা সারির তালা আইকনে চাপ দিন")
                        },
                        onAddCustomCharge = { name, amount, isAddition ->
                            viewModel.addCustomCharge(selectedMember.id, name, amount, isAddition)
                        },
                        onSetCustomChargeSign = { chargeId, isAddition ->
                            viewModel.setCustomChargeSign(selectedMember.id, chargeId, isAddition)
                        },
                        onDeleteCustomCharge = { chargeId ->
                            viewModel.deleteCustomCharge(selectedMember.id, chargeId)
                        },
                        onRequestEntryPageUnlock = { showEntryUnlockDialogForMember = selectedMember },
                        onFinalOkSaveAndLock = { viewModel.lockEntryPageAfterSave(selectedMember.id) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                uiState.isAdmin && uiState.activeAdminTab == MainAreaTab.BAZAR_LEDGER -> {
                    val memberSummaries = uiState.appData.members.map { member ->
                        viewModel.computeMonthlySummary(member, uiState.currentMonthKey, uiState.currentRates)
                    }
                    BazarExpenseLedgerScreen(
                        selectedYear = uiState.selectedYear,
                        selectedMonthZeroBased = uiState.selectedMonthZeroBased,
                        daysInMonth = uiState.daysInSelectedMonth,
                        expenses = uiState.currentMonthBazarExpenses,
                        stockItems = uiState.currentMonthBazarStocks,
                        cookingLogs = uiState.currentMonthCookingLogs,
                        monthlyBudget = uiState.currentMonthBazarBudget,
                        totalMemberDeposits = memberSummaries.sumOf { it.deposit },
                        totalMemberBills = memberSummaries.sumOf { it.totalBill },
                        onSelectYear = { viewModel.selectYear(it) },
                        onSelectMonth = { viewModel.selectMonth(it) },
                        onUpdateMonthlyBudget = { viewModel.updateMonthlyBazarBudget(it) },
                        onUpsertStockItem = { existingId, name, unit, startingQty, purchasedQty, consumedQty, actualRemainingQty ->
                            viewModel.upsertBazarStockItem(
                                existingId = existingId,
                                name = name,
                                unit = unit,
                                startingQuantity = startingQty,
                                purchasedQuantity = purchasedQty,
                                consumedQuantity = consumedQty,
                                actualRemainingQuantity = actualRemainingQty
                            )
                        },
                        onDeleteStockItem = { viewModel.deleteBazarStockItem(it) },
                        onUpsertCookingRecord = { existingId, day, session, dishes, ingredients, notes ->
                            viewModel.upsertDailyCookingRecord(
                                existingId = existingId,
                                day = day,
                                session = session,
                                dishes = dishes,
                                ingredients = ingredients,
                                notes = notes
                            )
                        },
                        onDeleteCookingRecord = { viewModel.deleteDailyCookingRecord(it) },
                        onAddExpense = { day, category, desc, bags, amt ->
                            viewModel.addBazarExpense(day, category, desc, bags, amt)
                        },
                        onUpdateExpense = { expenseId, day, category, desc, bags, amt ->
                            viewModel.updateBazarExpense(expenseId, day, category, desc, bags, amt)
                        },
                        onDeleteExpense = { viewModel.deleteBazarExpense(it) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                else -> {
                    HomeSearchScreen(
                        searchQuery = uiState.searchQuery,
                        searchMatches = uiState.searchMatches,
                        allMembers = uiState.appData.members,
                        directoryFilter = uiState.memberDirectoryFilter,
                        isAdmin = uiState.isAdmin,
                        monthLabel = monthLabel,
                        currentRates = uiState.currentRates,
                        computeSummary = { member ->
                            viewModel.computeMonthlySummary(
                                member = member,
                                monthKey = uiState.currentMonthKey,
                                rates = uiState.currentRates
                            )
                        },
                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                        onDirectoryFilterChange = { viewModel.setMemberDirectoryFilter(it) },
                        onSelectMember = { viewModel.selectMember(it) },
                        onAddNewMemberClick = { showAddMemberDialog = true },
                        onOpenMemberSeparationDialog = { showMemberSeparationDialog = true },
                        onEditMemberClick = { editingMemberDialogTarget = it },
                        onDeleteMemberClick = { pendingDeleteMember = it },
                        onRequestMessengerIdDialog = { messengerQuickTargetMember = it },
                        onOpenAppQrShare = { showAppQrShareDialog = true },
                        onShowMessage = { viewModel.showMessage(it) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    if (showAdminDialog) {
        AdminAccessDialog(
            admins = uiState.appData.admins,
            activeAdmin = uiState.activeAdmin,
            monthLabel = monthLabel,
            onLogin = { gmail, pin -> viewModel.loginAdminWithGmailAndPin(gmail, pin) },
            onSwitchAdmin = { adminId -> viewModel.switchAdminAccount(adminId) },
            onUpdateAdmin = { adminId, name, email, newPin ->
                viewModel.updateAdminAccount(adminId, name, email, newPin)
            },
            onCarryForwardFromPreviousMonth = { viewModel.carryForwardFromPreviousMonth() },
            previewPastedPreviousBill = { pasted -> viewModel.previewPastedPreviousBill(pasted) },
            onApplyPastedPreviousBill = { pasted -> viewModel.applyPastedPreviousBill(pasted) },
            onLogout = { viewModel.logoutAdmin() },
            onDismiss = { showAdminDialog = false }
        )
    }

    if (showAddMemberDialog || editingMemberDialogTarget != null) {
        val target = editingMemberDialogTarget
        val currentDeposit = target?.let {
            it.depositsByMonth[uiState.currentMonthKey] ?: it.defaultDeposit
        } ?: 0.0
        val currentPrevDue = target?.let {
            it.previousDueByMonth[uiState.currentMonthKey] ?: it.defaultPreviousDue
        } ?: 0.0
        MemberEditorDialog(
            existingMember = target,
            currentMonthDeposit = currentDeposit,
            currentMonthPreviousDue = currentPrevDue,
            onSave = { existingId, name, enName, fatherName, enFatherName, personalPhone, familyPhone, whatsappImoPhone, messengerId, address, memberStatus, initialDeposit, initialPrevDue ->
                viewModel.addOrUpdateMember(
                    existingId = existingId,
                    name = name,
                    englishName = enName,
                    fatherName = fatherName,
                    englishFatherName = enFatherName,
                    personalPhone = personalPhone,
                    familyPhone = familyPhone,
                    whatsappImoPhone = whatsappImoPhone,
                    messengerId = messengerId,
                    address = address,
                    memberStatus = memberStatus,
                    initialDeposit = initialDeposit,
                    initialPreviousDue = initialPrevDue
                )
            },
            onDismiss = {
                showAddMemberDialog = false
                editingMemberDialogTarget = null
            }
        )
    }

    if (showMemberSeparationDialog) {
        com.example.ui.components.MemberSeparationDialog(
            members = uiState.appData.members,
            currentFilter = uiState.memberDirectoryFilter,
            computeSummary = { member ->
                viewModel.computeMonthlySummary(
                    member = member,
                    monthKey = uiState.currentMonthKey,
                    rates = uiState.currentRates
                )
            },
            onChangeMemberStatus = { memberId, status ->
                viewModel.setMemberStatus(memberId, status)
            },
            onSelectDirectoryFilter = { filter ->
                viewModel.setMemberDirectoryFilter(filter)
            },
            onDismiss = { showMemberSeparationDialog = false }
        )
    }

    if (showDepositPrevDueDialogForMember != null) {
        val target = showDepositPrevDueDialogForMember!!
        val summary = viewModel.computeMonthlySummary(
            member = target,
            monthKey = uiState.currentMonthKey,
            rates = uiState.currentRates
        )
        DepositAndPreviousDueEditorDialog(
            memberName = target.name,
            monthLabel = monthLabel,
            currentDeposit = summary.deposit,
            currentPreviousDue = summary.previousDue,
            isPreviousDueAutoRolledOver = summary.isPreviousDueAutoRolledOver,
            currentNewDue = summary.newDue,
            isNewDueOverridden = summary.isNewDueOverridden,
            isDepositDeducted = summary.isDepositDeducted,
            totalBillForMonth = summary.totalBill,
            onSave = { newDeposit, newPrevDue, manualNewDue ->
                viewModel.updateFinancialFields(target.id, newDeposit, newPrevDue, manualNewDue)
            },
            onDismiss = { showDepositPrevDueDialogForMember = null }
        )
    }

    if (showPayEntryDialogForMember != null) {
        val target = showPayEntryDialogForMember!!
        val summary = viewModel.computeMonthlySummary(
            member = target,
            monthKey = uiState.currentMonthKey,
            rates = uiState.currentRates
        )
        val deductedDeposit = if (summary.isDepositDeducted) summary.deposit else 0.0
        val currentCashPaid = (summary.paidAmount - deductedDeposit).coerceAtLeast(0.0)
        com.example.ui.components.PaymentEntryDialog(
            memberName = target.name,
            monthLabel = monthLabel,
            totalPayable = summary.totalPayable,
            currentCashPaid = currentCashPaid,
            deductedDeposit = deductedDeposit,
            onSavePayment = { newTotalCashPaid, lockAfterSave ->
                viewModel.recordPaymentAmount(target.id, newTotalCashPaid, lockAfterSave)
            },
            onDismiss = { showPayEntryDialogForMember = null }
        )
    }

    if (showPaymentUnlockDialogForMember != null) {
        val target = showPaymentUnlockDialogForMember!!
        PaymentUnlockPinDialog(
            memberName = target.name,
            onUnlockWithPin = { pin -> viewModel.unlockPaymentStatusWithPin(target.id, pin) },
            onDismiss = { showPaymentUnlockDialogForMember = null }
        )
    }

    if (showEntryUnlockDialogForMember != null) {
        val target = showEntryUnlockDialogForMember!!
        EntryPageUnlockDialog(
            memberName = target.name,
            monthLabel = monthLabel,
            onUnlockWithPin = { pin -> viewModel.unlockEntryPageWithPin(target.id, pin) },
            onDismiss = { showEntryUnlockDialogForMember = null }
        )
    }

    if (pendingDeleteMember != null) {
        val target = pendingDeleteMember!!
        AlertDialog(
            onDismissRequest = { pendingDeleteMember = null },
            title = { Text("সদস্য মুছে ফেলবেন?") },
            text = {
                Text("${target.name} (পিতা: ${target.fatherName})-এর সকল মিল ও হিসাব স্থায়ীভাবে মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMember(target.id)
                        pendingDeleteMember = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteMember = null }) {
                    Text("বাতিল")
                }
            }
        )
    }

    if (messengerQuickTargetMember != null) {
        val target = messengerQuickTargetMember!!
        QuickMessengerIdDialog(
            memberName = target.name,
            initialMessengerId = target.messengerId,
            onSaveAndOpen = { newId ->
                viewModel.updateMemberMessengerId(target.id, newId)
                ContactLauncher.openMessenger(
                    context = context,
                    rawMessengerId = newId,
                    onMissingMessengerId = {},
                    onMessage = { viewModel.showMessage(it) }
                )
            },
            onOpenMessengerAppOnly = {
                ContactLauncher.launchMessengerAppOnly(
                    context = context,
                    onMessage = { viewModel.showMessage(it) }
                )
            },
            onDismiss = { messengerQuickTargetMember = null }
        )
    }

    if (showAppQrShareDialog) {
        AppQrShareDialog(
            shareUrl = uiState.appData.appShareUrl,
            isAdmin = uiState.isAdmin,
            onUpdateShareUrl = { newUrl -> viewModel.updateAppShareUrl(newUrl) },
            onShowMessage = { msg -> viewModel.showMessage(msg) },
            onDismiss = { showAppQrShareDialog = false }
        )
    }
}
