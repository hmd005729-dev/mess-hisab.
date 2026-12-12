package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminAccount
import com.example.data.MemberStatus
import com.example.data.MessBillHelper
import com.example.data.MessMember
import com.example.data.MonthlySummary
import com.example.ui.CarryForwardMatch
import com.example.ui.MemberDirectoryFilter
import com.example.util.BengaliFormatters

@Composable
fun AdminAccessDialog(
    admins: List<AdminAccount>,
    activeAdmin: AdminAccount?,
    monthLabel: String,
    onLogin: (gmail: String, pin: String) -> Boolean,
    onSwitchAdmin: (String) -> Unit,
    onUpdateAdmin: (adminId: String, name: String, email: String, newPin: String) -> Boolean,
    onCarryForwardFromPreviousMonth: () -> Int,
    previewPastedPreviousBill: (String) -> List<CarryForwardMatch>,
    onApplyPastedPreviousBill: (String) -> Int,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTabAdmin by remember(activeAdmin, admins) {
        mutableStateOf(activeAdmin ?: admins.firstOrNull())
    }
    var gmailInput by remember { mutableStateOf(admins.firstOrNull()?.email.orEmpty()) }
    var pinInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isEditingSelectedAdmin by remember { mutableStateOf(false) }

    var editName by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.name.orEmpty()) }
    var editEmail by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.email.orEmpty()) }
    var editPin by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.pin.orEmpty()) }
    var editError by remember { mutableStateOf<String?>(null) }
    var pastedBillText by remember { mutableStateOf("") }
    var carryForwardStatus by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = "অ্যাডমিন প্যানেল",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (activeAdmin == null) "অ্যাডমিন লগইন (Gmail ও PIN)" else "মাল্টি-অ্যাডমিন ব্যবস্থাপনা",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeAdmin == null) {
                    Text(
                        text = "মিল সংখ্যা, পেমেন্ট লক ও মাসিক বাজারের হিসাব পরিচালনা করতে অ্যাডমিন Gmail এবং পিন দিয়ে লগইন করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        admins.forEachIndexed { idx, admin ->
                            val selected = gmailInput.equals(admin.email, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    gmailInput = admin.email
                                    loginError = null
                                },
                                label = {
                                    Text(
                                        text = "অ্যাডমিন ${BengaliFormatters.toBengaliNumber(idx + 1)}",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_preset_chip_${idx + 1}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = gmailInput,
                        onValueChange = {
                            gmailInput = it
                            loginError = null
                        },
                        label = { Text("অ্যাডমিন Gmail *") },
                        placeholder = { Text("example@gmail.com") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_email_input")
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            loginError = null
                        },
                        label = { Text("অ্যাডমিন পিন (PIN) *") },
                        placeholder = { Text("পিন লিখুন...") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )

                    if (loginError != null) {
                        Text(
                            text = loginError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "পরীক্ষামূলক অ্যাডমিন Gmail ও পিন:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            admins.forEachIndexed { index, account ->
                                Text(
                                    text = "${BengaliFormatters.toBengaliNumber(index + 1)}. ${account.email} — পিন: ${BengaliFormatters.toBengaliDigits(account.pin)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "বর্তমান অ্যাডমিন: ${activeAdmin.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${activeAdmin.roleLabel} • ${activeAdmin.email}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Text(
                        text = "অ্যাডমিন অ্যাকাউন্ট পরিবর্তন বা কনফিগার করুন",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    admins.forEachIndexed { idx, admin ->
                        val isCurrent = admin.id == activeAdmin.id
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${BengaliFormatters.toBengaliNumber(idx + 1)}. ${admin.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${admin.email} • পিন: ${BengaliFormatters.toBengaliDigits(admin.pin)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!isCurrent) {
                                    TextButton(
                                        onClick = { onSwitchAdmin(admin.id) },
                                        modifier = Modifier.testTag("switch_admin_${idx + 1}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapHoriz,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("সুইচ")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        selectedTabAdmin = admin
                                        editName = admin.name
                                        editEmail = admin.email
                                        editPin = admin.pin
                                        editError = null
                                        isEditingSelectedAdmin = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "সম্পাদনা",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (isEditingSelectedAdmin && selectedTabAdmin != null) {
                        HorizontalDivider()
                        Text(
                            text = "অ্যাডমিন তথ্য হালনাগাদ (${selectedTabAdmin!!.roleLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("নাম") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text("Gmail ঠিকানা (@gmail.com)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editPin,
                            onValueChange = { editPin = it },
                            label = { Text("নতুন পিন (কমপক্ষে ৪ সংখ্যা)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (editError != null) {
                            Text(
                                text = editError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { isEditingSelectedAdmin = false }) {
                                Text("বাতিল")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val ok = onUpdateAdmin(selectedTabAdmin!!.id, editName, editEmail, editPin)
                                    if (ok) {
                                        isEditingSelectedAdmin = false
                                    } else {
                                        editError = "সঠিক নাম, বৈধ @gmail.com ঠিকানা ও ৪+ সংখ্যার পিন দিন।"
                                    }
                                }
                            ) {
                                Text("সংরক্ষণ")
                            }
                        }
                    }

                    HorizontalDivider()

                    // Feature 5: ডাটা ক্যারি ফরওয়ার্ড / আগের বিল পেস্ট করুন
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ডাটা ক্যারি ফরওয়ার্ড / আগের বিল পেস্ট করুন",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "নতুন করে সদস্য না লিখেই $monthLabel মাসের 'আগের বাকি' আপডেট করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    val count = onCarryForwardFromPreviousMonth()
                                    carryForwardStatus = "${BengaliFormatters.toBengaliNumber(count)} জন সদস্যের আগের মাসের বাকি আনা হয়েছে।"
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("carry_forward_prev_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("পূর্ববর্তী মাস থেকে আগের বাকি আনুন")
                            }

                            OutlinedTextField(
                                value = pastedBillText,
                                onValueChange = {
                                    pastedBillText = it
                                    carryForwardStatus = null
                                },
                                label = { Text("আগের বিল পেস্ট করুন") },
                                placeholder = { Text("যেমন:\nমোঃ সাকিব হোসেন - ৳ ৪৫০\nতানজিমুল হক : ৩২০") },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paste_previous_bill_input")
                            )

                            val previewMatches = remember(pastedBillText) {
                                previewPastedPreviousBill(pastedBillText)
                            }

                            if (pastedBillText.isNotBlank()) {
                                if (previewMatches.isNotEmpty()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "পাওয়া গেছে (${BengaliFormatters.toBengaliNumber(previewMatches.size)} জন):",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            previewMatches.forEach { m ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = m.memberDisplayName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Text(
                                                        text = BengaliFormatters.formatTaka(m.amount),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "সদস্যের নাম/ফোন ও টাকার পরিমাণসহ লাইন পেস্ট করুন।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val updated = onApplyPastedPreviousBill(pastedBillText)
                                    if (updated > 0) {
                                        carryForwardStatus = "${BengaliFormatters.toBengaliNumber(updated)} জন সদস্যের আগের বাকি আপডেট হয়েছে।"
                                        pastedBillText = ""
                                    }
                                },
                                enabled = previewMatches.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("apply_pasted_bill_button")
                            ) {
                                Text("আগের বাকি আপডেট করুন")
                            }

                            if (carryForwardStatus != null) {
                                Text(
                                    text = carryForwardStatus!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (activeAdmin == null) {
                Button(
                    onClick = {
                        val success = onLogin(gmailInput, pinInput)
                        if (success) {
                            onDismiss()
                        } else {
                            loginError = "সঠিক অ্যাডমিন @gmail.com ও পিন দিন (যেমন: ১২৩৪ বা ৫৬৭৮)।"
                        }
                    },
                    modifier = Modifier.testTag("admin_login_confirm_button")
                ) {
                    Text("লগইন করুন")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        onLogout()
                        onDismiss()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("লগআউট")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberEditorDialog(
    existingMember: MessMember?,
    currentMonthDeposit: Double,
    currentMonthPreviousDue: Double,
    onSave: (
        existingId: String?,
        name: String,
        englishName: String,
        fatherName: String,
        englishFatherName: String,
        personalPhone: String,
        familyPhone: String,
        whatsappImoPhone: String,
        messengerId: String,
        address: String,
        memberStatus: MemberStatus,
        initialDeposit: Double,
        initialPreviousDue: Double
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existingMember?.name.orEmpty()) }
    var englishName by remember { mutableStateOf(existingMember?.englishName.orEmpty()) }
    var fatherName by remember { mutableStateOf(existingMember?.fatherName.orEmpty()) }
    var englishFatherName by remember { mutableStateOf(existingMember?.englishFatherName.orEmpty()) }
    var personalPhone by remember { mutableStateOf(existingMember?.personalPhone.orEmpty()) }
    var familyPhone by remember { mutableStateOf(existingMember?.familyPhone.orEmpty()) }
    var whatsappImoPhone by remember { mutableStateOf(existingMember?.whatsappImoPhone.orEmpty()) }
    var messengerId by remember { mutableStateOf(existingMember?.messengerId.orEmpty()) }
    var address by remember { mutableStateOf(existingMember?.address.orEmpty()) }
    var memberStatus by remember {
        mutableStateOf(existingMember?.memberStatus ?: MemberStatus.NEW)
    }
    var depositText by remember {
        mutableStateOf(
            if (existingMember == null) "০" else BengaliFormatters.formatEditableNumber(currentMonthDeposit)
        )
    }
    var prevDueText by remember {
        mutableStateOf(
            if (existingMember == null) "০" else BengaliFormatters.formatEditableNumber(currentMonthPreviousDue)
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = if (existingMember == null) "নতুন সদস্য যোগ করুন" else "সদস্যের তথ্য সম্পাদনা",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text("সদস্যের নাম (বাংলা) *") },
                    placeholder = { Text("যেমন: মোঃ রাকিবুল হাসান") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )
                OutlinedTextField(
                    value = englishName,
                    onValueChange = { englishName = it },
                    label = { Text("ইংরেজি নাম (সার্চের জন্য)") },
                    placeholder = { Text("e.g. Md Rakibul Hasan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fatherName,
                    onValueChange = {
                        fatherName = it
                        errorMsg = null
                    },
                    label = { Text("পিতার নাম (বাংলা) *") },
                    placeholder = { Text("যেমন: মোঃ কামাল উদ্দিন") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_father_input")
                )
                OutlinedTextField(
                    value = englishFatherName,
                    onValueChange = { englishFatherName = it },
                    label = { Text("পিতার নাম (ইংরেজি)") },
                    placeholder = { Text("e.g. Md Kamal Uddin") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = personalPhone,
                    onValueChange = { personalPhone = it },
                    label = { Text("নিজস্ব মোবাইল নম্বর *") },
                    placeholder = { Text("০১৭০০-০০০০০০") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_personal_phone_input")
                )
                OutlinedTextField(
                    value = familyPhone,
                    onValueChange = { familyPhone = it },
                    label = { Text("পরিবারের মোবাইল নম্বর *") },
                    placeholder = { Text("০১৮০০-০০০০০০") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_family_phone_input")
                )
                OutlinedTextField(
                    value = whatsappImoPhone,
                    onValueChange = { whatsappImoPhone = it },
                    label = { Text("WhatsApp / Imo নম্বর") },
                    placeholder = { Text("০১৭০০-০০০০০০ বা +88017...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_whatsapp_imo_input")
                )
                OutlinedTextField(
                    value = messengerId,
                    onValueChange = { messengerId = it },
                    label = { Text("Messenger আইডি / লিংক") },
                    placeholder = { Text("যেমন: rakib.hasan বা m.me/rakib.hasan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_messenger_id_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ঠিকানা (Address)") },
                    placeholder = { Text("যেমন: রুম নং ৩০২, উত্তর ব্লক, গ্রীন মেস") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_address_input")
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "সদস্যের বিভাগ",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MemberStatus.entries.forEach { statusOption ->
                            FilterChip(
                                selected = memberStatus == statusOption,
                                onClick = { memberStatus = statusOption },
                                label = { Text(statusOption.bengaliLabel) }
                            )
                        }
                    }
                }
                if (existingMember == null) {
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it },
                        label = { Text("প্রাথমিক জমা (৳)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prevDueText,
                        onValueChange = { prevDueText = it },
                        label = { Text("আগের বাকি (৳)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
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
                    val depositVal = BengaliFormatters.parsePositiveDouble(depositText) ?: 0.0
                    val prevDueVal = BengaliFormatters.parsePositiveDouble(prevDueText) ?: 0.0
                    if (name.isBlank() || fatherName.isBlank() || personalPhone.isBlank() || familyPhone.isBlank()) {
                        errorMsg = "অনুগ্রহ করে নাম, পিতার নাম এবং মোবাইল নম্বরগুলো পূরণ করুন।"
                    } else {
                        onSave(
                            existingMember?.id,
                            name,
                            englishName,
                            fatherName,
                            englishFatherName,
                            personalPhone,
                            familyPhone,
                            whatsappImoPhone,
                            messengerId,
                            address,
                            memberStatus,
                            depositVal,
                            prevDueVal
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_member_button")
            ) {
                Text("সংরক্ষণ করুন")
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
fun QuickMessengerIdDialog(
    memberName: String,
    initialMessengerId: String,
    onSaveAndOpen: (String) -> Unit,
    onOpenMessengerAppOnly: () -> Unit,
    onDismiss: () -> Unit
) {
    var messengerText by remember(initialMessengerId) { mutableStateOf(initialMessengerId) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$memberName — Messenger") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "সরাসরি চ্যাট খুলতে সদস্যের Messenger ইউজারনেম বা m.me লিংক লিখুন (একবার সেভ করলে পরবর্তীতে ১ ক্লিকেই চ্যাট খুলবে)।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = messengerText,
                    onValueChange = {
                        messengerText = it
                        errorMsg = null
                    },
                    label = { Text("Messenger আইডি / লিংক") },
                    placeholder = { Text("যেমন: sakib.islam বা m.me/sakib.islam") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_messenger_id_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                TextButton(
                    onClick = {
                        onOpenMessengerAppOnly()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("open_messenger_app_only_button")
                ) {
                    Text("আইডি ছাড়াই Messenger অ্যাপ খুলুন")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val url = BengaliFormatters.formatMessengerUrl(messengerText)
                    if (url == null) {
                        errorMsg = "অনুগ্রহ করে Messenger আইডি বা লিংক লিখুন।"
                    } else {
                        onSaveAndOpen(messengerText.trim())
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_and_open_messenger_button")
            ) {
                Text("সেভ ও চ্যাট")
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
fun DepositAndPreviousDueEditorDialog(
    memberName: String,
    monthLabel: String,
    currentDeposit: Double,
    currentPreviousDue: Double,
    isPreviousDueAutoRolledOver: Boolean,
    currentNewDue: Double,
    isNewDueOverridden: Boolean,
    isDepositDeducted: Boolean,
    totalBillForMonth: Double,
    onSave: (deposit: Double, previousDue: Double?, manualNewDue: Double?) -> Unit,
    onDismiss: () -> Unit
) {
    var depositText by remember { mutableStateOf(BengaliFormatters.formatEditableNumber(currentDeposit)) }
    var prevDueText by remember { mutableStateOf(BengaliFormatters.formatEditableNumber(currentPreviousDue)) }
    var isPrevDueManual by remember { mutableStateOf(!isPreviousDueAutoRolledOver) }
    var newDueText by remember { mutableStateOf(BengaliFormatters.formatEditableNumber(currentNewDue)) }
    var useManualNewDue by remember { mutableStateOf(isNewDueOverridden) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val draftDeposit = BengaliFormatters.parsePositiveDouble(depositText) ?: currentDeposit
    val draftPrevDue = BengaliFormatters.parsePositiveDouble(prevDueText) ?: currentPreviousDue
    val totalPayablePreview = (totalBillForMonth + draftPrevDue).coerceAtLeast(0.0)
    val previewAutoDue = (totalPayablePreview - if (isDepositDeducted) draftDeposit else 0.0).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Savings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "আর্থিক তথ্য সম্পাদনা ($monthLabel)",
                style = MaterialTheme.typography.titleLarge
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
                    text = "সদস্য: $memberName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = depositText,
                    onValueChange = {
                        depositText = it
                        if (!useManualNewDue) {
                            val updatedDeposit = BengaliFormatters.parsePositiveDouble(it) ?: currentDeposit
                            val updatedAuto = (totalBillForMonth + draftPrevDue - if (isDepositDeducted) updatedDeposit else 0.0).coerceAtLeast(0.0)
                            newDueText = BengaliFormatters.formatEditableNumber(updatedAuto)
                        }
                        errorMsg = null
                    },
                    label = { Text("জমা (৳)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_input")
                )
                OutlinedTextField(
                    value = prevDueText,
                    onValueChange = {
                        prevDueText = it
                        isPrevDueManual = true
                        if (!useManualNewDue) {
                            val updatedPrev = BengaliFormatters.parsePositiveDouble(it) ?: currentPreviousDue
                            val updatedAuto = (totalBillForMonth + updatedPrev - if (isDepositDeducted) draftDeposit else 0.0).coerceAtLeast(0.0)
                            newDueText = BengaliFormatters.formatEditableNumber(updatedAuto)
                        }
                        errorMsg = null
                    },
                    label = {
                        Text(
                            if (isPreviousDueAutoRolledOver && !isPrevDueManual) {
                                "আগের বাকি (৳) [স্বয়ংক্রিয় রোলওভার]"
                            } else {
                                "আগের বাকি (৳)"
                            }
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("previous_due_input")
                )
                if (isPrevDueManual) {
                    TextButton(
                        onClick = {
                            onSave(draftDeposit, null, if (useManualNewDue) BengaliFormatters.parseSignedDouble(newDueText) else null)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("reset_auto_prev_due_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("পূর্ববর্তী মাস থেকে স্বয়ংক্রিয় রোলওভার চালু করুন")
                    }
                }
                OutlinedTextField(
                    value = newDueText,
                    onValueChange = {
                        newDueText = it
                        useManualNewDue = true
                        errorMsg = null
                    },
                    label = {
                        Text(if (useManualNewDue) "নতুন বাকি (৳) [ম্যানুয়াল]" else "নতুন বাকি (৳) [স্বয়ংক্রিয়]")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text("স্বয়ংক্রিয় হিসাব: ${BengaliFormatters.formatTaka(previewAutoDue)}")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_due_input")
                )
                if (useManualNewDue) {
                    TextButton(
                        onClick = {
                            useManualNewDue = false
                            newDueText = BengaliFormatters.formatEditableNumber(previewAutoDue)
                        },
                        modifier = Modifier.testTag("reset_auto_new_due_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("স্বয়ংক্রিয় হিসাবে ফিরুন (${BengaliFormatters.formatTaka(previewAutoDue)})")
                    }
                }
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
                    val parsedDeposit = BengaliFormatters.parsePositiveDouble(depositText)
                    val parsedPrevDue = BengaliFormatters.parsePositiveDouble(prevDueText)
                    val parsedNewDue = BengaliFormatters.parseSignedDouble(newDueText)
                    if (parsedDeposit == null || parsedPrevDue == null || (useManualNewDue && parsedNewDue == null)) {
                        errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                    } else {
                        onSave(
                            parsedDeposit,
                            if (isPrevDueManual) parsedPrevDue else null,
                            if (useManualNewDue) parsedNewDue else null
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_deposit_button")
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
fun PaymentUnlockPinDialog(
    memberName: String,
    onUnlockWithPin: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        },
        title = { Text("পেমেন্ট লক খুলুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$memberName-এর ৩০ দিনের পেমেন্ট স্ট্যাটাস পরিবর্তন করতে অ্যাডমিন পিন (PIN) দিন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorMsg = null
                    },
                    label = { Text("অ্যাডমিন পিন") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_unlock_pin_input")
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
                    if (onUnlockWithPin(pinInput)) {
                        onDismiss()
                    } else {
                        errorMsg = "অ্যাডমিন পিন সঠিক নয়।"
                    }
                },
                modifier = Modifier.testTag("confirm_payment_unlock_button")
            ) {
                Text("আনলক করুন")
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
fun EntryPageUnlockDialog(
    memberName: String,
    monthLabel: String,
    onUnlockWithPin: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        },
        title = { Text("এন্ট্রি পেজ আনলক করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "$memberName ($monthLabel)-এর লক করা হিসাব ও তথ্য পুনরায় সম্পাদনা করতে অ্যাডমিন পিন (PIN) দিন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorMsg = null
                    },
                    label = { Text("অ্যাডমিন পিন") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_unlock_pin_input")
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
                    if (onUnlockWithPin(pinInput)) {
                        onDismiss()
                    } else {
                        errorMsg = "অ্যাডমিন পিন সঠিক নয়।"
                    }
                },
                modifier = Modifier.testTag("confirm_entry_unlock_button")
            ) {
                Text("আনলক করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentEntryDialog(
    memberName: String,
    monthLabel: String,
    totalPayable: Double,
    currentCashPaid: Double,
    deductedDeposit: Double,
    onSavePayment: (newTotalCashPaid: Double, lockAfterSave: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val currentRemaining = (totalPayable - deductedDeposit - currentCashPaid).coerceAtLeast(0.0)
    var addToExisting by remember { mutableStateOf(currentCashPaid > 0.01 && currentRemaining > 0.01) }
    val initialFieldAmount = if (addToExisting) {
        currentRemaining
    } else if (currentCashPaid > 0.01) {
        currentCashPaid
    } else {
        (totalPayable - deductedDeposit).coerceAtLeast(0.0)
    }
    var amountText by remember {
        mutableStateOf(BengaliFormatters.formatEditableNumber(initialFieldAmount))
    }
    val parsedInput = BengaliFormatters.parsePositiveDouble(amountText)
    val previewTotalCashPaid = when {
        parsedInput == null -> currentCashPaid
        addToExisting -> (currentCashPaid + parsedInput).coerceAtLeast(0.0)
        else -> parsedInput.coerceAtLeast(0.0)
    }
    val previewRemaining = (totalPayable - deductedDeposit - previewTotalCashPaid).coerceAtLeast(0.0)
    var lockAfterSave by remember { mutableStateOf(previewRemaining <= 0.01) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Payments,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("পেইড টাকা লিখুন ($monthLabel)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "সদস্য: $memberName",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "মোট হিসাব (মিল বিল + আগের বাকি): ${BengaliFormatters.formatTaka(totalPayable)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (deductedDeposit > 0.01) {
                            Text(
                                text = "জমা থেকে সমন্বয়: ${BengaliFormatters.formatTaka(deductedDeposit)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "আগে পেইড করেছে: ${BengaliFormatters.formatTaka(currentCashPaid)} • বর্তমান বাকি: ${BengaliFormatters.formatTaka(currentRemaining)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = !addToExisting,
                        onClick = {
                            addToExisting = false
                            val fullVal = if (currentCashPaid > 0.01) currentCashPaid else (totalPayable - deductedDeposit).coerceAtLeast(0.0)
                            amountText = BengaliFormatters.formatEditableNumber(fullVal)
                            errorMsg = null
                        },
                        label = { Text("মোট পেইড লিখুন (=)") }
                    )
                    FilterChip(
                        selected = addToExisting,
                        onClick = {
                            addToExisting = true
                            amountText = BengaliFormatters.formatEditableNumber(currentRemaining)
                            errorMsg = null
                        },
                        label = { Text("নতুন পেইড যোগ (+)") }
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        val nextParsed = BengaliFormatters.parsePositiveDouble(it)
                        if (nextParsed != null) {
                            val nextTotal = if (addToExisting) currentCashPaid + nextParsed else nextParsed
                            val nextRem = (totalPayable - deductedDeposit - nextTotal).coerceAtLeast(0.0)
                            lockAfterSave = nextRem <= 0.01
                        }
                        errorMsg = null
                    },
                    label = {
                        Text(
                            if (addToExisting) "এখন কত টাকা পেইড করেছে (৳)" else "কত টাকা পেইড করেছে (৳)"
                        )
                    },
                    supportingText = {
                        Text(
                            "মোট পেইড হবে: ${BengaliFormatters.formatTaka(previewTotalCashPaid)} • বাকি থাকবে: ${BengaliFormatters.formatTaka(previewRemaining)}"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("payment_entry_amount_input")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickFillTarget = if (addToExisting) currentRemaining else (totalPayable - deductedDeposit).coerceAtLeast(0.0)
                    OutlinedButton(
                        onClick = {
                            amountText = BengaliFormatters.formatEditableNumber(quickFillTarget)
                            lockAfterSave = true
                            errorMsg = null
                        }
                    ) {
                        Text("পূর্ণ বাকি (${BengaliFormatters.formatTaka(quickFillTarget)})")
                    }
                    listOf(500.0, 1000.0).forEach { step ->
                        OutlinedButton(
                            onClick = {
                                val curr = BengaliFormatters.parsePositiveDouble(amountText) ?: 0.0
                                amountText = BengaliFormatters.formatEditableNumber(curr + step)
                                errorMsg = null
                            }
                        ) {
                            Text("+${BengaliFormatters.formatTaka(step)}")
                        }
                    }
                    if (!addToExisting) {
                        OutlinedButton(
                            onClick = {
                                amountText = "০"
                                lockAfterSave = false
                                errorMsg = null
                            }
                        ) {
                            Text("৳ ০")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = lockAfterSave,
                        onCheckedChange = { lockAfterSave = it },
                        modifier = Modifier.testTag("payment_entry_lock_checkbox")
                    )
                    Text(
                        text = "সংরক্ষণের পর পেমেন্ট স্ট্যাটাস লক (🔒) করুন",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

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
                    val parsed = BengaliFormatters.parsePositiveDouble(amountText)
                    if (parsed == null) {
                        errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                    } else {
                        val finalTotal = if (addToExisting) {
                            (currentCashPaid + parsed).coerceAtLeast(0.0)
                        } else {
                            parsed.coerceAtLeast(0.0)
                        }
                        onSavePayment(finalTotal, lockAfterSave)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("confirm_payment_entry_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberSeparationDialog(
    members: List<MessMember>,
    currentFilter: MemberDirectoryFilter,
    computeSummary: (MessMember) -> MonthlySummary,
    onChangeMemberStatus: (memberId: String, status: MemberStatus) -> Unit,
    onSelectDirectoryFilter: (MemberDirectoryFilter) -> Unit,
    onDismiss: () -> Unit
) {
    val activeCount = members.count { it.memberStatus != MemberStatus.DEPARTED }
    val newCount = members.count { it.memberStatus == MemberStatus.NEW }
    val departedCount = members.count { it.memberStatus == MemberStatus.DEPARTED }
    val orderedMembers = MessBillHelper.sortMembersByDueFirst(members, computeSummary)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Group,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("সদস্য আলাদা করুন (নতুন / চলে যাওয়া)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "একেবারে চলে যাওয়া সদস্যদের আলাদা করুন এবং নতুন যুক্ত সদস্যদের আলাদা তালিকায় রাখুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "তালিকা দেখুন (ফিল্টার)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = currentFilter == MemberDirectoryFilter.ACTIVE,
                                onClick = {
                                    onSelectDirectoryFilter(MemberDirectoryFilter.ACTIVE)
                                    onDismiss()
                                },
                                label = { Text("বর্তমান (${BengaliFormatters.toBengaliNumber(activeCount)})") }
                            )
                            FilterChip(
                                selected = currentFilter == MemberDirectoryFilter.NEW_JOINERS,
                                onClick = {
                                    onSelectDirectoryFilter(MemberDirectoryFilter.NEW_JOINERS)
                                    onDismiss()
                                },
                                label = { Text("নতুন যুক্ত (${BengaliFormatters.toBengaliNumber(newCount)})") }
                            )
                            FilterChip(
                                selected = currentFilter == MemberDirectoryFilter.DEPARTED,
                                onClick = {
                                    onSelectDirectoryFilter(MemberDirectoryFilter.DEPARTED)
                                    onDismiss()
                                },
                                label = { Text("চলে গিয়েছে (${BengaliFormatters.toBengaliNumber(departedCount)})") }
                            )
                            FilterChip(
                                selected = currentFilter == MemberDirectoryFilter.ALL,
                                onClick = {
                                    onSelectDirectoryFilter(MemberDirectoryFilter.ALL)
                                    onDismiss()
                                },
                                label = { Text("সবাই (${BengaliFormatters.toBengaliNumber(members.size)})") }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "প্রতিটি সদস্যের বিভাগ পরিবর্তন করুন:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                orderedMembers.forEach { member ->
                    val summary = computeSummary(member)
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when (member.memberStatus) {
                                MemberStatus.NEW -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                MemberStatus.DEPARTED -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                MemberStatus.ACTIVE -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (member.memberStatus == MemberStatus.DEPARTED) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFDC2626))
                                                .testTag("dialog_departed_red_dot_${member.id}")
                                        )
                                    }
                                }
                                if (summary.totalBalanceDue > 0.01) {
                                    Text(
                                        text = "বকেয়া: ${BengaliFormatters.formatTaka(summary.totalBalanceDue)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (member.address.isNotBlank()) {
                                Text(
                                    text = member.address,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MemberStatus.entries.forEach { option ->
                                    FilterChip(
                                        selected = member.memberStatus == option,
                                        onClick = { onChangeMemberStatus(member.id, option) },
                                        label = { Text(option.bengaliLabel, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("সম্পন্ন")
            }
        }
    )
}



