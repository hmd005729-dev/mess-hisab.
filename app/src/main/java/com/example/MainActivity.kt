package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MessMember
import com.example.ui.MessViewModel
import com.example.ui.components.AdminAccessDialog
import com.example.ui.components.DepositEditorDialog
import com.example.ui.components.HomeSearchScreen
import com.example.ui.components.MemberEditorDialog
import com.example.ui.components.MemberProfileScreen
import com.example.ui.theme.MessHisabTheme
import com.example.util.BengaliFormatters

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

    var showAdminDialog by remember { mutableStateOf(false) }
    var editingMemberDialogTarget by remember { mutableStateOf<MessMember?>(null) }
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showDepositDialogForMember by remember { mutableStateOf<MessMember?>(null) }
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
            if (selectedMember == null) {
                HomeSearchScreen(
                    searchQuery = uiState.searchQuery,
                    searchMatches = uiState.searchMatches,
                    allMembers = uiState.appData.members,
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
                    onSelectMember = { viewModel.selectMember(it) },
                    onAddNewMemberClick = { showAddMemberDialog = true },
                    onEditMemberClick = { editingMemberDialogTarget = it },
                    onDeleteMemberClick = { pendingDeleteMember = it },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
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
                    onSelectYear = { viewModel.selectYear(it) },
                    onSelectMonth = { viewModel.selectMonth(it) },
                    onEditMember = { editingMemberDialogTarget = selectedMember },
                    onDeleteMember = { pendingDeleteMember = selectedMember },
                    onEditDepositClick = { showDepositDialogForMember = selectedMember },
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
                    onSetMealCellStatus = { day, slot, status ->
                        viewModel.setMealCellStatus(selectedMember.id, day, slot, status)
                    },
                    onLockedCellTapped = {
                        viewModel.showMessage("পরিবর্তন করতে 'লক খুলুন' বাটন অথবা সারির তালা আইকনে চাপ দিন")
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showAdminDialog) {
        AdminAccessDialog(
            admins = uiState.appData.admins,
            activeAdmin = uiState.activeAdmin,
            onLogin = { email, pin -> viewModel.loginAdminByPinOrEmail(email, pin) },
            onSwitchAdmin = { adminId -> viewModel.switchAdminAccount(adminId) },
            onUpdateAdmin = { adminId, name, email, newPin ->
                viewModel.updateAdminAccount(adminId, name, email, newPin)
            },
            onLogout = { viewModel.logoutAdmin() },
            onDismiss = { showAdminDialog = false }
        )
    }

    if (showAddMemberDialog || editingMemberDialogTarget != null) {
        val target = editingMemberDialogTarget
        val currentDeposit = target?.let {
            it.depositsByMonth[uiState.currentMonthKey] ?: it.defaultDeposit
        } ?: 0.0
        MemberEditorDialog(
            existingMember = target,
            currentMonthDeposit = currentDeposit,
            onSave = { existingId, name, fatherName, personalPhone, familyPhone, initialDeposit ->
                viewModel.addOrUpdateMember(
                    existingId = existingId,
                    name = name,
                    fatherName = fatherName,
                    personalPhone = personalPhone,
                    familyPhone = familyPhone,
                    initialDeposit = initialDeposit
                )
            },
            onDismiss = {
                showAddMemberDialog = false
                editingMemberDialogTarget = null
            }
        )
    }

    if (showDepositDialogForMember != null) {
        val target = showDepositDialogForMember!!
        val currentDeposit = target.depositsByMonth[uiState.currentMonthKey] ?: target.defaultDeposit
        DepositEditorDialog(
            memberName = target.name,
            monthLabel = monthLabel,
            currentDeposit = currentDeposit,
            onSave = { newDeposit ->
                viewModel.updateMemberDeposit(target.id, newDeposit)
            },
            onDismiss = { showDepositDialogForMember = null }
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
}
