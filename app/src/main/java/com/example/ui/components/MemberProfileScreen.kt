package com.example.ui.components

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PendingActions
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
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DayMealRecord
import com.example.data.MealCell
import com.example.data.MealSlot
import com.example.data.MemberStatus
import com.example.data.MessMember
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.data.PaymentLockStatus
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
    onOpenA4PrintPreview: () -> Unit,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    onEditMember: () -> Unit,
    onDeleteMember: () -> Unit,
    onEditDepositAndPrevDueClick: () -> Unit,
    onSetDepositDeducted: (Boolean) -> Unit,
    onSaveWhatsAppImoPhone: (String) -> Unit,
    onSaveMessengerId: (String) -> Unit,
    onRequestMessengerIdDialog: (MessMember) -> Unit,
    onShowMessage: (String) -> Unit,
    onSetPaymentStatus: (PaymentLockStatus) -> Unit,
    onOpenPayAmountDialog: () -> Unit,
    onRequestPaymentPinUnlock: () -> Unit,
    onTogglePrivateDocs: () -> Unit,
    onAttachDocument: (category: String, title: String, uri: Uri, isImageHint: Boolean) -> Unit,
    onRemoveDocument: (documentId: String) -> Unit,
    onSaveAdminNotes: (notes: String) -> Unit,
    onUpdateRates: (morning: Double, lunch: Double, dinner: Double) -> Unit,
    onToggleMasterUnlock: () -> Unit,
    onToggleRowUnlock: (day: Int) -> Unit,
    onSetMealCellQuantity: (day: Int, slot: MealSlot, quantity: Int?) -> Unit,
    onLockedCellTapped: () -> Unit,
    onAddCustomCharge: (name: String, amount: Double, isAddition: Boolean) -> Unit,
    onSetCustomChargeSign: (chargeId: String, isAddition: Boolean) -> Unit,
    onDeleteCustomCharge: (chargeId: String) -> Unit,
    onRequestEntryPageUnlock: () -> Unit,
    onFinalOkSaveAndLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val monthName = BengaliFormatters.bengaliMonths[selectedMonthZeroBased]
    val yearBengali = BengaliFormatters.toBengaliNumber(selectedYear)
    val monthLabel = "$monthName $yearBengali"
    val monthMealsMap = member.mealsByMonth[monthKey].orEmpty()

    val isEntryPageLocked = member.entryLockedByMonth[monthKey] == true
    val canEditEntries = isAdmin && !isEntryPageLocked

    var whatsAppDraft by remember(member.id, member.whatsappImoPhone) {
        mutableStateOf(member.whatsappImoPhone)
    }
    var messengerDraft by remember(member.id, member.messengerId) {
        mutableStateOf(member.messengerId)
    }
    var morningRateDraft by remember(monthLabel, currentRates.morningRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(currentRates.morningRate))
    }
    var lunchRateDraft by remember(monthLabel, currentRates.lunchRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(currentRates.lunchRate))
    }
    var dinnerRateDraft by remember(monthLabel, currentRates.dinnerRate) {
        mutableStateOf(BengaliFormatters.formatEditableNumber(currentRates.dinnerRate))
    }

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
            // Back navigation, A4 Print/PDF button & Admin actions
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenA4PrintPreview,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("open_a4_summary_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = "A4 শিট / ছবি",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("A4 শিট / ছবি", style = MaterialTheme.typography.labelMedium)
                        }

                        if (isAdmin) {
                            IconButton(
                                onClick = {
                                    val targetPhone = member.whatsappImoPhone.ifBlank { member.personalPhone }
                                    val waUrl = BengaliFormatters.formatWhatsAppUrl(targetPhone)
                                    if (waUrl == null) {
                                        onShowMessage("বৈধ WhatsApp / মোবাইল নম্বর পাওয়া যায়নি")
                                    } else {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                        }.onFailure {
                                            onShowMessage("WhatsApp বা ব্রাউজার খোলা যায়নি")
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("open_whatsapp_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = "WhatsApp চ্যাট খুলুন",
                                    tint = Color(0xFF16A34A)
                                )
                            }
                        }

                        if (isAdmin) {
                            IconButton(
                                onClick = {
                                    if (canEditEntries) onEditMember() else onRequestEntryPageUnlock()
                                },
                                enabled = canEditEntries,
                                modifier = Modifier.testTag("edit_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "তথ্য সম্পাদনা",
                                    tint = if (canEditEntries) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    }
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (canEditEntries) onDeleteMember() else onRequestEntryPageUnlock()
                                },
                                enabled = canEditEntries,
                                modifier = Modifier.testTag("delete_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "সদস্য মুছুন",
                                    tint = if (canEditEntries) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (isAdmin && isEntryPageLocked) {
                item(key = "entry_page_lock_banner") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("entry_page_lock_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "এন্ট্রি পেজ লক (🔒) করা আছে",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "ভুলবশত টাচে কোনো হিসাব বা সংখ্যা পরিবর্তন হবে না।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Button(
                                onClick = onRequestEntryPageUnlock,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("unlock_entry_page_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আনলক করুন", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // 1. Top Identity Header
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
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = member.name,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (member.memberStatus == MemberStatus.DEPARTED) {
                                            Box(
                                                modifier = Modifier
                                                    .size(11.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFDC2626))
                                                    .testTag("profile_departed_red_dot")
                                            )
                                        }
                                    }
                                    if (isAdmin) {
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
                                if (isAdmin) {
                                    MemberQuickChatButtons(
                                        member = member,
                                        onRequestMessengerIdDialog = onRequestMessengerIdDialog,
                                        onShowMessage = onShowMessage,
                                        compact = false,
                                        tagPrefix = "profile_chat"
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.testTag("profile_member_address")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "ঠিকানা",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "ঠিকানা: ${member.address.ifBlank { "দেওয়া হয়নি" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        contentDescription = "মোবাইল নম্বর",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isAdmin) {
                                            "নিজস্ব: ${member.personalPhone}"
                                        } else {
                                            "মোবাইল: ${BengaliFormatters.maskPhoneNumber(member.personalPhone)}"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            if (isAdmin) {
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

                            if (isAdmin && member.whatsappImoPhone.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = "WhatsApp / Imo নম্বর",
                                            tint = Color(0xFF166534),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "WhatsApp/Imo: ${member.whatsappImoPhone}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF166534)
                                        )
                                    }
                                }
                            }

                            if (isAdmin && member.messengerId.isNotBlank()) {
                                Surface(
                                    color = Color(0xFFDBEAFE),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Forum,
                                            contentDescription = "Messenger আইডি",
                                            tint = Color(0xFF1E40AF),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Messenger: ${member.messengerId}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF1E40AF)
                                        )
                                    }
                                }
                            }
                        }

                        if (isAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = whatsAppDraft,
                                    onValueChange = { whatsAppDraft = it },
                                    enabled = canEditEntries,
                                    label = { Text("WhatsApp / Imo নম্বর") },
                                    placeholder = { Text("০১৭০০-০০০০০০") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_whatsapp_imo_input")
                                )
                                FilledTonalButton(
                                    onClick = { onSaveWhatsAppImoPhone(whatsAppDraft) },
                                    enabled = canEditEntries,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("save_whatsapp_imo_button")
                                ) {
                                    Text("সেভ")
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = messengerDraft,
                                    onValueChange = { messengerDraft = it },
                                    enabled = canEditEntries,
                                    label = { Text("Messenger আইডি / লিংক") },
                                    placeholder = { Text("sakib.islam বা m.me/sakib.islam") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_messenger_id_input")
                                )
                                FilledTonalButton(
                                    onClick = { onSaveMessengerId(messengerDraft) },
                                    enabled = canEditEntries,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    modifier = Modifier.testTag("save_messenger_id_button")
                                ) {
                                    Text("সেভ")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Financial Status Grid: জমা, আগের বাকি, নতুন বাকি, মোট বিল
            item(key = "financial_status_row") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // জমা (Deposit)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .let {
                                    if (canEditEntries) it.clickable(onClick = onEditDepositAndPrevDueClick) else it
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
                                            contentDescription = "সম্পাদনা",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = BengaliFormatters.formatTaka(summary.deposit),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (isAdmin) "ট্যাপ করে জমা পরিবর্তন করুন" else "$monthName মাসের জমা",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // আগের বাকি (Previous Due)
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .let {
                                    if (canEditEntries) it.clickable(onClick = onEditDepositAndPrevDueClick) else it
                                }
                                .testTag("previous_due_card")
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
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "আগের বাকি",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    if (isAdmin) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "সম্পাদনা",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = BengaliFormatters.formatTaka(summary.previousDue),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (summary.isPreviousDueAutoRolledOver) {
                                        "পূর্ববর্তী মাসের বকেয়া (স্বয়ংক্রিয়)"
                                    } else {
                                        "পূর্ববর্তী মাসের বকেয়া"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. One-Tap 30-Day Payment Lock Card (পেইড / বকেয়া / পেইড হয়নি)
            item(key = "payment_lock_card") {
                val isPaid = summary.paymentStatus == PaymentLockStatus.PAID
                val isLocked = summary.isPaymentLocked
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isPaid) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                    ),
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
                                    imageVector = if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.PendingActions,
                                    contentDescription = null,
                                    tint = if (isPaid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "৩০ দিনের পেমেন্ট অবস্থা ($monthName)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isLocked) {
                                            "স্ট্যাটাস লক করা আছে (পরিবর্তনের জন্য অ্যাডমিন পিন প্রয়োজন)"
                                        } else {
                                            "ট্যাপ করলে স্ট্যাটাস স্বয়ংক্রিয়ভাবে লক হবে"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (canEditEntries && isLocked) {
                                OutlinedButton(
                                    onClick = onRequestPaymentPinUnlock,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("unlock_payment_pin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("পিন দিয়ে আনলক", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        // Shows how much paid & remaining right inside the Pay card
                        val cashPaid = if (summary.isDepositDeducted) {
                            (summary.paidAmount - summary.deposit).coerceAtLeast(0.0)
                        } else {
                            summary.paidAmount
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .let {
                                    if (canEditEntries && !isLocked) it.clickable(onClick = onOpenPayAmountDialog) else it
                                }
                                .testTag("payment_paid_amount_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "পেইড করেছে: ${BengaliFormatters.formatTaka(cashPaid)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF047857)
                                    )
                                    if (summary.unpaidAmount > 0.01) {
                                        Text(
                                            text = "বাকি রয়েছে: ${BengaliFormatters.formatTaka(summary.unpaidAmount)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                if (canEditEntries && !isLocked) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "পেইড টাকা লিখুন",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "লিখুন",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val canTapPayment = canEditEntries && !isLocked
                            Button(
                                onClick = {
                                    if (canTapPayment) onOpenPayAmountDialog()
                                    else if (canEditEntries && isLocked) onRequestPaymentPinUnlock()
                                },
                                enabled = canEditEntries,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPaid) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (isPaid) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("payment_paid_button")
                            ) {
                                if (isPaid && isLocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text("পেইড (Paid)")
                            }

                            Button(
                                onClick = {
                                    if (canTapPayment) onSetPaymentStatus(PaymentLockStatus.UNPAID)
                                    else if (canEditEntries && isLocked) onRequestPaymentPinUnlock()
                                },
                                enabled = canEditEntries,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isPaid) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (!isPaid) {
                                        MaterialTheme.colorScheme.onError
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("payment_unpaid_button")
                            ) {
                                if (!isPaid && isLocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text("বকেয়া / পেইড হয়নি")
                            }
                        }
                    }
                }
            }

            // 4. Admin-Only Private Document Section
            item(key = "private_documents_section") {
                PrivateDocumentsSection(
                    member = member,
                    isAdmin = isAdmin,
                    canEdit = canEditEntries,
                    isExpanded = isPrivateDocsExpanded,
                    onToggleExpand = onTogglePrivateDocs,
                    onAttachDocument = onAttachDocument,
                    onRemoveDocument = onRemoveDocument,
                    onSaveAdminNotes = onSaveAdminNotes
                )
            }

            // 5. Month & Year Selector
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

            // 6. Meal Rates Card
            item(key = "meal_rates_section") {
                MealRatesCard(
                    monthLabel = monthLabel,
                    rates = currentRates,
                    morningText = morningRateDraft,
                    onMorningTextChange = { morningRateDraft = it },
                    lunchText = lunchRateDraft,
                    onLunchTextChange = { lunchRateDraft = it },
                    dinnerText = dinnerRateDraft,
                    onDinnerTextChange = { dinnerRateDraft = it },
                    canEdit = canEditEntries,
                    onUpdateRates = onUpdateRates
                )
            }

            // 7. Sequential Daily Meal Table Header & Master Unlock Toggle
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
                                    text = "দৈনিক মিল সংখ্যা শিট ($monthName)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAdmin) {
                                        "১ বেলা খেলে টিক (✓), না খেলে ক্রস (✕), একাধিক হলে ✓২/✓৩ — লিখলেই লক (🔒) হবে"
                                    } else {
                                        "শুধুমাত্র দেখার মোড — ১ বেলা = ✓, না খেলে = ✕"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isAdmin) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onToggleMasterUnlock,
                                    enabled = canEditEntries,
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

            // Sequential Daily Rows
            items(count = daysInMonth, key = { idx -> "day_${monthKey}_${idx + 1}" }) { idx ->
                val day = idx + 1
                val record = monthMealsMap[day.toString()] ?: DayMealRecord()
                val isRowUnlocked = isSheetMasterUnlocked || unlockedRowDays.contains(day)

                DailyMealRowItem(
                    day = day,
                    record = record,
                    showLockColumn = isAdmin,
                    canEdit = canEditEntries,
                    isRowUnlocked = isRowUnlocked,
                    onToggleRowUnlock = { onToggleRowUnlock(day) },
                    onSetQuantity = { slot, qty -> onSetMealCellQuantity(day, slot, qty) },
                    onLockedTap = onLockedCellTapped
                )
            }

            // 8. Monthly Summary Footer
            item(key = "monthly_summary_footer") {
                MonthlySummaryCard(
                    monthLabel = monthLabel,
                    summary = summary,
                    isAdmin = isAdmin,
                    canEdit = canEditEntries,
                    onEditFinancialFields = onEditDepositAndPrevDueClick,
                    onSetDepositDeducted = onSetDepositDeducted,
                    onAddCustomCharge = onAddCustomCharge,
                    onSetCustomChargeSign = onSetCustomChargeSign,
                    onDeleteCustomCharge = onDeleteCustomCharge
                )
            }

            // 9. Final OK / Save & Accidental-Touch Lock Footer (Admin Only)
            if (isAdmin) {
                item(key = "final_ok_save_footer") {
                    if (!isEntryPageLocked) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 18.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "সকল এন্ট্রি সংরক্ষণ ও পেজ লক",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "সব তথ্য ও হিসাব দেওয়ার পর নিচের বাটনে চাপ দিলে সব পরিবর্তন সংরক্ষিত হয়ে পুরো পেজটি লক (🔒) হয়ে যাবে, ফলে ভুলবশত টাচে কোনো তথ্য বদলাবে না।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                                Button(
                                    onClick = {
                                        if (whatsAppDraft.trim() != member.whatsappImoPhone.trim()) {
                                            onSaveWhatsAppImoPhone(whatsAppDraft)
                                        }
                                        if (messengerDraft.trim() != member.messengerId.trim()) {
                                            onSaveMessengerId(messengerDraft)
                                        }
                                        val parsedM = BengaliFormatters.parsePositiveDouble(morningRateDraft) ?: currentRates.morningRate
                                        val parsedL = BengaliFormatters.parsePositiveDouble(lunchRateDraft) ?: currentRates.lunchRate
                                        val parsedD = BengaliFormatters.parsePositiveDouble(dinnerRateDraft) ?: currentRates.dinnerRate
                                        if (kotlin.math.abs(parsedM - currentRates.morningRate) > 0.001 ||
                                            kotlin.math.abs(parsedL - currentRates.lunchRate) > 0.001 ||
                                            kotlin.math.abs(parsedD - currentRates.dinnerRate) > 0.001
                                        ) {
                                            onUpdateRates(parsedM, parsedL, parsedD)
                                        }
                                        onFinalOkSaveAndLock()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("final_ok_save_lock_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OK / সংরক্ষণ করুন",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 18.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "সকল তথ্য সংরক্ষিত ও লক করা আছে",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                OutlinedButton(
                                    onClick = onRequestEntryPageUnlock,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bottom_unlock_entry_page_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("অ্যাডমিন পিন দিয়ে আনলক করুন")
                                }
                            }
                        }
                    }
                }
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
    morningText: String,
    onMorningTextChange: (String) -> Unit,
    lunchText: String,
    onLunchTextChange: (String) -> Unit,
    dinnerText: String,
    onDinnerTextChange: (String) -> Unit,
    canEdit: Boolean,
    onUpdateRates: (morning: Double, lunch: Double, dinner: Double) -> Unit
) {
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
                if (canEdit && hasPendingChanges) {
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
                    enabled = canEdit,
                    onValueChange = onMorningTextChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("morning_rate_input")
                )
                RateInputBox(
                    label = "দুপুরের রেট (৳)",
                    value = lunchText,
                    enabled = canEdit,
                    onValueChange = onLunchTextChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lunch_rate_input")
                )
                RateInputBox(
                    label = "রাতের রেট (৳)",
                    value = dinnerText,
                    enabled = canEdit,
                    onValueChange = onDinnerTextChange,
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
    showLockColumn: Boolean,
    canEdit: Boolean,
    isRowUnlocked: Boolean,
    onToggleRowUnlock: () -> Unit,
    onSetQuantity: (MealSlot, Int?) -> Unit,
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
            Text(
                text = BengaliFormatters.toBengaliDayPadded(day),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.95f)
            )

            MealQuantityCellButton(
                cell = record.morning,
                canEdit = canEdit,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_morning",
                onSetQuantity = { onSetQuantity(MealSlot.MORNING, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            MealQuantityCellButton(
                cell = record.lunch,
                canEdit = canEdit,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_lunch",
                onSetQuantity = { onSetQuantity(MealSlot.LUNCH, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            MealQuantityCellButton(
                cell = record.dinner,
                canEdit = canEdit,
                isRowUnlocked = isRowUnlocked,
                testTag = "meal_cell_${day}_dinner",
                onSetQuantity = { onSetQuantity(MealSlot.DINNER, it) },
                onLockedTap = onLockedTap,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 3.dp)
            )

            Box(
                modifier = Modifier.weight(0.75f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = if (record.totalPortions > 0) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = BengaliFormatters.toBengaliNumber(record.totalPortions),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (record.totalPortions > 0) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (showLockColumn) {
                Box(
                    modifier = Modifier.width(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasAnyLockedCell) {
                        IconButton(
                            onClick = onToggleRowUnlock,
                            enabled = canEdit,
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
private fun MealQuantityCellButton(
    cell: MealCell,
    canEdit: Boolean,
    isRowUnlocked: Boolean,
    testTag: String,
    onSetQuantity: (Int?) -> Unit,
    onLockedTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var draftQuantity by remember(cell.quantity, menuExpanded) {
        mutableIntStateOf(cell.quantity ?: 1)
    }

    val canEditCell = canEdit && (!cell.isLocked || isRowUnlocked)
    val qty = cell.quantity

    val bgColor: Color
    val contentColor: Color
    val borderColor: Color

    when {
        qty == null -> {
            bgColor = MaterialTheme.colorScheme.surface
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            borderColor = MaterialTheme.colorScheme.outlineVariant
        }
        qty == 0 -> {
            bgColor = MaterialTheme.colorScheme.errorContainer
            contentColor = MaterialTheme.colorScheme.onErrorContainer
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
        }
        else -> {
            bgColor = MaterialTheme.colorScheme.primaryContainer
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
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
                .clickable(enabled = canEdit) {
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
                when {
                    qty == null -> {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                    qty == 0 -> {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "খায়নি (✕)",
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    qty == 1 -> {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "১ বেলা খেয়েছে (✓)",
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "একাধিক মিল",
                            tint = contentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = BengaliFormatters.toBengaliNumber(qty),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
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
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }

        // Quick Tick (1 meal) / Cross (0 meals) + Multi-portion Stepper Dropdown Menu
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("✓  খেয়েছে (১ মিল ও লক)") },
                onClick = {
                    menuExpanded = false
                    onSetQuantity(1)
                }
            )
            DropdownMenuItem(
                text = { Text("✕  খায়নি (০ মিল ও লক)") },
                onClick = {
                    menuExpanded = false
                    onSetQuantity(0)
                }
            )
            HorizontalDivider()
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "একাধিক মিল হলে সংখ্যা দিন:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (draftQuantity > 0) draftQuantity-- },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "কমান")
                    }
                    Text(
                        text = BengaliFormatters.toBengaliNumber(draftQuantity),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(36.dp)
                    )
                    OutlinedButton(
                        onClick = { if (draftQuantity < 20) draftQuantity++ },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "বাড়ান")
                    }
                    Button(
                        onClick = {
                            menuExpanded = false
                            onSetQuantity(draftQuantity)
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("সেভ (🔒)")
                    }
                }
            }
            if (cell.quantity != null) {
                DropdownMenuItem(
                    text = { Text("—  ফাঁকা করুন (আনলক)") },
                    onClick = {
                        menuExpanded = false
                        onSetQuantity(null)
                    }
                )
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    monthLabel: String,
    summary: MonthlySummary,
    isAdmin: Boolean,
    canEdit: Boolean,
    onEditFinancialFields: () -> Unit,
    onSetDepositDeducted: (Boolean) -> Unit,
    onAddCustomCharge: (name: String, amount: Double, isAddition: Boolean) -> Unit,
    onSetCustomChargeSign: (chargeId: String, isAddition: Boolean) -> Unit,
    onDeleteCustomCharge: (chargeId: String) -> Unit
) {
    val isDue = summary.totalBalanceDue > 0.01
    var customNameInput by remember { mutableStateOf("") }
    var customAmountInput by remember { mutableStateOf("") }
    var customInputError by remember { mutableStateOf<String?>(null) }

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

            // Feature 1: Detailed Meal Breakdown (Count × Rate = Total)
            SummaryRowItem(
                label = "মোট সকালের মিল",
                value = "${BengaliFormatters.toBengaliNumber(summary.morningCount)} × ${BengaliFormatters.formatTaka(summary.morningRate)} = ${BengaliFormatters.formatTaka(summary.morningTotal)}"
            )
            SummaryRowItem(
                label = "মোট দুপুরের মিল",
                value = "${BengaliFormatters.toBengaliNumber(summary.lunchCount)} × ${BengaliFormatters.formatTaka(summary.lunchRate)} = ${BengaliFormatters.formatTaka(summary.lunchTotal)}"
            )
            SummaryRowItem(
                label = "মোট রাতের মিল",
                value = "${BengaliFormatters.toBengaliNumber(summary.dinnerCount)} × ${BengaliFormatters.formatTaka(summary.dinnerRate)} = ${BengaliFormatters.formatTaka(summary.dinnerTotal)}"
            )

            // Feature 2: Custom Editable "অন্যান্য খরচ" (Other Expenses) with Add (+) and Subtract (-)
            if (isAdmin || summary.customCharges.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_expenses_section")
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
                            Text(
                                text = "অন্যান্য খরচ (বাড়ি ভাড়া, ওয়াইফাই ইত্যাদি)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (summary.customCharges.isNotEmpty()) {
                                val netPrefix = if (summary.customNetTotal >= 0) "+" else ""
                                Text(
                                    text = "$netPrefix${BengaliFormatters.formatTaka(summary.customNetTotal)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (summary.customNetTotal >= 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }

                        if (summary.customCharges.isEmpty()) {
                            Text(
                                text = "কোনো অতিরিক্ত খরচ বা কর্তন যোগ করা হয়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            summary.customCharges.forEach { charge ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = charge.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (charge.isAddition) {
                                                    "+ ${BengaliFormatters.formatTaka(charge.amount)} (যোগ)"
                                                } else {
                                                    "− ${BengaliFormatters.formatTaka(charge.amount)} (বিয়োগ)"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (charge.isAddition) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.error
                                                }
                                            )
                                        }

                                        if (canEdit) {
                                            OutlinedButton(
                                                onClick = { onSetCustomChargeSign(charge.id, true) },
                                                contentPadding = PaddingValues(0.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (charge.isAddition) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        Color.Transparent
                                                    },
                                                    contentColor = if (charge.isAddition) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("custom_charge_plus_${charge.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = "বিলের সাথে যোগ (+)",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { onSetCustomChargeSign(charge.id, false) },
                                                contentPadding = PaddingValues(0.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = if (!charge.isAddition) {
                                                        MaterialTheme.colorScheme.errorContainer
                                                    } else {
                                                        Color.Transparent
                                                    },
                                                    contentColor = if (!charge.isAddition) {
                                                        MaterialTheme.colorScheme.onErrorContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("custom_charge_minus_${charge.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Remove,
                                                    contentDescription = "বিল থেকে বিয়োগ (-)",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onDeleteCustomCharge(charge.id) },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("custom_charge_delete_${charge.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "মুছে ফেলুন",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isAdmin) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customNameInput,
                                    onValueChange = {
                                        customNameInput = it
                                        customInputError = null
                                    },
                                    enabled = canEdit,
                                    label = { Text("খরচের নাম") },
                                    placeholder = { Text("বাড়ি ভাড়া, ওয়াইফাই...") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .testTag("custom_charge_name_input")
                                )
                                OutlinedTextField(
                                    value = customAmountInput,
                                    onValueChange = {
                                        customAmountInput = it
                                        customInputError = null
                                    },
                                    enabled = canEdit,
                                    label = { Text("টাকা (৳)") },
                                    placeholder = { Text("৫০০") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .testTag("custom_charge_amount_input")
                                )
                            }
                            if (customInputError != null) {
                                Text(
                                    text = customInputError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val amt = BengaliFormatters.parsePositiveDouble(customAmountInput)
                                        if (customNameInput.isBlank() || amt == null || amt <= 0.0) {
                                            customInputError = "খরচের নাম ও সঠিক টাকা লিখুন।"
                                        } else {
                                            onAddCustomCharge(customNameInput, amt, true)
                                            customNameInput = ""
                                            customAmountInput = ""
                                        }
                                    },
                                    enabled = canEdit,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("custom_charge_add_plus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("যোগ করুন (+)", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val amt = BengaliFormatters.parsePositiveDouble(customAmountInput)
                                        if (customNameInput.isBlank() || amt == null || amt <= 0.0) {
                                            customInputError = "খরচের নাম ও সঠিক টাকা লিখুন।"
                                        } else {
                                            onAddCustomCharge(customNameInput, amt, false)
                                            customNameInput = ""
                                            customAmountInput = ""
                                        }
                                    },
                                    enabled = canEdit,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("custom_charge_add_minus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("বিয়োগ করুন (−)", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            EditableSummaryRowItem(
                label = if (summary.isPreviousDueAutoRolledOver) "আগের বাকি (স্বয়ংক্রিয় রোলওভার)" else "আগের বাকি (৳)",
                value = BengaliFormatters.formatTaka(summary.previousDue),
                valueColor = MaterialTheme.colorScheme.secondary,
                isEditable = canEdit,
                onEditClick = onEditFinancialFields,
                modifier = Modifier.testTag("summary_edit_prev_due_row")
            )
            SummaryRowItem(
                label = "সর্বমোট প্রদেয় (মিল বিল + আগের বাকি)",
                value = "${BengaliFormatters.formatTaka(summary.totalBill)} + ${BengaliFormatters.formatTaka(summary.previousDue)} = ${BengaliFormatters.formatTaka(summary.totalPayable)}",
                isHighlighted = true,
                valueColor = MaterialTheme.colorScheme.primary
            )
            val cashPaidInSummary = if (summary.isDepositDeducted) {
                (summary.paidAmount - summary.deposit).coerceAtLeast(0.0)
            } else {
                summary.paidAmount
            }
            if (cashPaidInSummary > 0.01) {
                SummaryRowItem(
                    label = "পেইড করেছে (−)",
                    value = "− ${BengaliFormatters.formatTaka(cashPaidInSummary)}",
                    valueColor = Color(0xFF047857)
                )
            }
            if (summary.isDepositDeducted) {
                SummaryRowItem(
                    label = "জমা থেকে বিয়োগ (−)",
                    value = "− ${BengaliFormatters.formatTaka(summary.deposit)}",
                    valueColor = Color(0xFF047857)
                )
            }
            if (cashPaidInSummary > 0.01 || summary.isDepositDeducted || summary.isNewDueOverridden) {
                EditableSummaryRowItem(
                    label = if (summary.isNewDueOverridden) "মোট বাকি (ম্যানুয়াল)" else "মোট বাকি (৳)",
                    value = BengaliFormatters.formatTaka(summary.totalBalanceDue),
                    valueColor = if (summary.totalBalanceDue > 0.01) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    isEditable = canEdit,
                    onEditClick = onEditFinancialFields,
                    modifier = Modifier.testTag("summary_edit_new_due_row")
                )
            }

            // Separate "জমা আছে" section displayed below
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_available_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditableSummaryRowItem(
                        label = "জমা আছে",
                        value = BengaliFormatters.formatTaka(summary.deposit),
                        valueColor = MaterialTheme.colorScheme.primary,
                        isEditable = canEdit,
                        onEditClick = onEditFinancialFields,
                        modifier = Modifier.testTag("summary_edit_deposit_row")
                    )

                    if (isAdmin) {
                        if (!summary.isDepositDeducted) {
                            OutlinedButton(
                                onClick = { onSetDepositDeducted(true) },
                                enabled = canEdit,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("deduct_deposit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "বিল থেকে জমা বিয়োগ করুন (− ${BengaliFormatters.formatTaka(summary.deposit)})",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "জমা বিয়োগ করা হয়েছে (− ${BengaliFormatters.formatTaka(summary.deposit)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { onSetDepositDeducted(false) },
                                    enabled = canEdit,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("undo_deduct_deposit_button")
                                ) {
                                    Text("আলাদা রাখুন", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            style = if (isHighlighted) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun EditableSummaryRowItem(
    label: String,
    value: String,
    valueColor: Color,
    isEditable: Boolean,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .let { if (isEditable) it.clickable(onClick = onEditClick) else it },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isEditable) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "$label সম্পাদনা",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
