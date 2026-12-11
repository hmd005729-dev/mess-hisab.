package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminAccount
import com.example.data.MessMember
import com.example.util.BengaliFormatters

@Composable
fun AdminAccessDialog(
    admins: List<AdminAccount>,
    activeAdmin: AdminAccount?,
    onLogin: (emailOrBlank: String, pin: String) -> Boolean,
    onSwitchAdmin: (String) -> Unit,
    onUpdateAdmin: (adminId: String, name: String, email: String, newPin: String) -> Boolean,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTabAdmin by remember(activeAdmin, admins) {
        mutableStateOf(activeAdmin ?: admins.firstOrNull())
    }
    var emailInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isEditingSelectedAdmin by remember { mutableStateOf(false) }

    var editName by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.name.orEmpty()) }
    var editEmail by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.email.orEmpty()) }
    var editPin by remember(selectedTabAdmin) { mutableStateOf(selectedTabAdmin?.pin.orEmpty()) }
    var editError by remember { mutableStateOf<String?>(null) }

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
                text = if (activeAdmin == null) "অ্যাডমিন লগইন" else "মাল্টি-অ্যাডমিন ব্যবস্থাপনা",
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
                        text = "মিল সম্পাদনা, লক খোলা ও গোপন ডকুমেন্ট দেখতে ২ জন অ্যাডমিনের যেকোনো একজন লগইন করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Quick-select which admin email to pre-fill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        admins.forEachIndexed { idx, admin ->
                            val selected = emailInput.equals(admin.email, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    emailInput = admin.email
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
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            loginError = null
                        },
                        label = { Text("অ্যাডমিন ইমেইল (ঐচ্ছিক)") },
                        placeholder = { Text("rafi.admin@mess.bd") },
                        singleLine = true,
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
                        label = { Text("অ্যাডমিন পিন (PIN)") },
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
                                text = "পরীক্ষামূলক ডিফল্ট অ্যাডমিন পিন:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            admins.forEachIndexed { index, account ->
                                Text(
                                    text = "${BengaliFormatters.toBengaliNumber(index + 1)}. ${account.name} (${account.email}) — পিন: ${BengaliFormatters.toBengaliDigits(account.pin)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                } else {
                    // Logged-in multi-admin switcher & configurator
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
                            label = { Text("ইমেইল") },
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
                                        editError = "সঠিক নাম, ইমেইল ও কমপক্ষে ৪ সংখ্যার পিন দিন।"
                                    }
                                }
                            ) {
                                Text("সংরক্ষণ")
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
                        val success = onLogin(emailInput, pinInput)
                        if (success) {
                            onDismiss()
                        } else {
                            loginError = "সঠিক ইমেইল বা পিন মেলেনি। নমুনা পিন: ১২৩৪ বা ৫৬৭৮"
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

@Composable
fun MemberEditorDialog(
    existingMember: MessMember?,
    currentMonthDeposit: Double,
    onSave: (
        existingId: String?,
        name: String,
        fatherName: String,
        personalPhone: String,
        familyPhone: String,
        initialDeposit: Double
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(existingMember?.name.orEmpty()) }
    var fatherName by remember { mutableStateOf(existingMember?.fatherName.orEmpty()) }
    var personalPhone by remember { mutableStateOf(existingMember?.personalPhone.orEmpty()) }
    var familyPhone by remember { mutableStateOf(existingMember?.familyPhone.orEmpty()) }
    var depositText by remember {
        mutableStateOf(
            if (existingMember == null) "০" else BengaliFormatters.formatEditableNumber(currentMonthDeposit)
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
                    label = { Text("সদস্যের নাম *") },
                    placeholder = { Text("যেমন: মোঃ রাকিবুল হাসান") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input")
                )
                OutlinedTextField(
                    value = fatherName,
                    onValueChange = {
                        fatherName = it
                        errorMsg = null
                    },
                    label = { Text("পিতার নাম *") },
                    placeholder = { Text("যেমন: মোঃ কামাল উদ্দিন") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_father_input")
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
                if (existingMember == null) {
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it },
                        label = { Text("প্রাথমিক জমা (৳)") },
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
                    if (name.isBlank() || fatherName.isBlank() || personalPhone.isBlank() || familyPhone.isBlank()) {
                        errorMsg = "অনুগ্রহ করে নাম, পিতার নাম এবং মোবাইল নম্বরগুলো পূরণ করুন।"
                    } else {
                        onSave(existingMember?.id, name, fatherName, personalPhone, familyPhone, depositVal)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DepositEditorDialog(
    memberName: String,
    monthLabel: String,
    currentDeposit: Double,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var amountText by remember { mutableStateOf(BengaliFormatters.formatEditableNumber(currentDeposit)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                text = "জমা হালনাগাদ ($monthLabel)",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "সদস্য: $memberName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMsg = null
                    },
                    label = { Text("মোট জমা (৳)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_amount_input")
                )
                Text(
                    text = "দ্রুত যোগ করুন:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(500.0, 1000.0, 2000.0).forEach { addVal ->
                        OutlinedButton(
                            onClick = {
                                val curr = BengaliFormatters.parsePositiveDouble(amountText) ?: 0.0
                                amountText = BengaliFormatters.formatEditableNumber(curr + addVal)
                            }
                        ) {
                            Text("+${BengaliFormatters.formatTaka(addVal)}")
                        }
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
                    val parsed = BengaliFormatters.parsePositiveDouble(amountText)
                    if (parsed == null) {
                        errorMsg = "সঠিক টাকার পরিমাণ লিখুন।"
                    } else {
                        onSave(parsed)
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
