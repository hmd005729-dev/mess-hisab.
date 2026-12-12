package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MemberStatus
import com.example.data.MessBillHelper
import com.example.data.MessMember
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.data.PaymentLockStatus
import com.example.ui.MemberDirectoryFilter
import com.example.util.BengaliFormatters

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeSearchScreen(
    searchQuery: String,
    searchMatches: List<MessMember>,
    allMembers: List<MessMember>,
    directoryFilter: MemberDirectoryFilter,
    isAdmin: Boolean,
    monthLabel: String,
    currentRates: MonthlyRates,
    computeSummary: (MessMember) -> MonthlySummary,
    onSearchQueryChange: (String) -> Unit,
    onDirectoryFilterChange: (MemberDirectoryFilter) -> Unit,
    onSelectMember: (String) -> Unit,
    onAddNewMemberClick: () -> Unit,
    onOpenMemberSeparationDialog: () -> Unit,
    onEditMemberClick: (MessMember) -> Unit,
    onDeleteMemberClick: (MessMember) -> Unit,
    onRequestMessengerIdDialog: (MessMember) -> Unit,
    onOpenAppQrShare: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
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
            item(key = "hero_banner") {
                AnimatedVisibility(
                    visible = searchQuery.isBlank() && !isAdmin,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_mess_banner),
                                contentDescription = "মেস খাবার ও হিসাবের ছবি",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.72f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "মেস মিল ও হিসাব ব্যবস্থাপনা",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "বাংলা বা ইংরেজিতে নাম লিখে আপনার মিল, আগের ও নতুন বাকি এবং A4 হিসাব দেখুন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            // Live Bilingual Search Bar
            item(key = "search_bar") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "নাম দিয়ে খুঁজুন (বাংলা / English)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text("নাম বা মোবাইল লিখুন (যেমন: সাকিবুল বা Sakib)...")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "খুঁজুন",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "পরিষ্কার করুন"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("member_search_input")
                        )

                        AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                tonalElevation = 3.dp,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (searchMatches.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "এই নামে কোনো সদস্য পাওয়া যায়নি",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    val orderedMatches = if (isAdmin) {
                                        MessBillHelper.sortMembersByDueFirst(searchMatches, computeSummary)
                                    } else {
                                        searchMatches
                                    }
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        orderedMatches.forEachIndexed { idx, member ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .clickable { onSelectMember(member.id) }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                                    .testTag("search_result_${member.id}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Person,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        if (member.memberStatus == MemberStatus.DEPARTED) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(9.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color(0xFFDC2626))
                                                                    .testTag("search_departed_red_dot_${member.id}")
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                        }
                                                        Text(
                                                            text = if (isAdmin) {
                                                                "${member.name} — পিতা: ${member.fatherName} — ${member.personalPhone}"
                                                            } else {
                                                                "${member.name} — ${BengaliFormatters.maskPhoneNumber(member.personalPhone)}"
                                                            },
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    if (isAdmin) {
                                                        MemberQuickChatButtons(
                                                            member = member,
                                                            onRequestMessengerIdDialog = onRequestMessengerIdDialog,
                                                            onShowMessage = onShowMessage,
                                                            compact = true,
                                                            tagPrefix = "search_chat"
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                                    contentDescription = "প্রোফাইল খুলুন",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            if (idx < orderedMatches.lastIndex) {
                                                HorizontalDivider(
                                                    color = MaterialTheme.colorScheme.outlineVariant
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

            item(key = "app_qr_share_banner") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAppQrShare)
                        .testTag("home_app_qr_share_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = "অ্যাপ QR কোড",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "অ্যাপের QR কোড ও শেয়ার",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "QR কোড স্ক্যান বা শেয়ার করে অন্যদের মেস হিসাব অ্যাপ দিন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenAppQrShare,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("home_open_qr_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("শেয়ার", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (!isAdmin) {
                item(key = "privacy_notice") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "তথ্য সুরক্ষা চালু আছে",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "সাধারণ ব্যবহারকারীদের জন্য অন্য সদস্যদের তালিকা ও মেস বাজারের হিসাব গোপন রাখা হয়েছে। উপরের সার্চ বক্সে বাংলা বা ইংরেজিতে আপনার নাম লিখুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                val activeMembersCount = allMembers.count { it.memberStatus != MemberStatus.DEPARTED }
                val newMembersCount = allMembers.count { it.memberStatus == MemberStatus.NEW }
                val departedMembersCount = allMembers.count { it.memberStatus == MemberStatus.DEPARTED }
                val rawFilteredMembers = when (directoryFilter) {
                    MemberDirectoryFilter.ACTIVE -> allMembers.filter { it.memberStatus != MemberStatus.DEPARTED }
                    MemberDirectoryFilter.NEW_JOINERS -> allMembers.filter { it.memberStatus == MemberStatus.NEW }
                    MemberDirectoryFilter.DEPARTED -> allMembers.filter { it.memberStatus == MemberStatus.DEPARTED }
                    MemberDirectoryFilter.ALL -> allMembers
                }
                val filteredMembers = MessBillHelper.sortMembersByDueFirst(
                    members = rawFilteredMembers,
                    computeSummary = computeSummary
                )

                item(key = "admin_directory_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "সকল সদস্যের তালিকা (${BengaliFormatters.toBengaliNumber(filteredMembers.size)}/${BengaliFormatters.toBengaliNumber(allMembers.size)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$monthLabel — সকাল ${BengaliFormatters.formatTaka(currentRates.morningRate)} • দুপুর ${BengaliFormatters.formatTaka(currentRates.lunchRate)} • রাত ${BengaliFormatters.formatTaka(currentRates.dinnerRate)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Action row: "নতুন সদস্য" right beside "সদস্য আলাদা করুন (নতুন / চলে যাওয়া)"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onAddNewMemberClick,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_member_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("নতুন সদস্য", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            FilledTonalButton(
                                onClick = onOpenMemberSeparationDialog,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("member_separation_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Group,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আলাদা করুন", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        // Separated category filter chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = directoryFilter == MemberDirectoryFilter.ACTIVE,
                                onClick = { onDirectoryFilterChange(MemberDirectoryFilter.ACTIVE) },
                                label = { Text("বর্তমান (${BengaliFormatters.toBengaliNumber(activeMembersCount)})") },
                                modifier = Modifier.testTag("filter_chip_active")
                            )
                            FilterChip(
                                selected = directoryFilter == MemberDirectoryFilter.NEW_JOINERS,
                                onClick = { onDirectoryFilterChange(MemberDirectoryFilter.NEW_JOINERS) },
                                label = { Text("নতুন যুক্ত (${BengaliFormatters.toBengaliNumber(newMembersCount)})") },
                                modifier = Modifier.testTag("filter_chip_new_joiners")
                            )
                            FilterChip(
                                selected = directoryFilter == MemberDirectoryFilter.DEPARTED,
                                onClick = { onDirectoryFilterChange(MemberDirectoryFilter.DEPARTED) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFDC2626))
                                    )
                                },
                                label = { Text("চলে গিয়েছে (${BengaliFormatters.toBengaliNumber(departedMembersCount)})") },
                                modifier = Modifier.testTag("filter_chip_departed")
                            )
                            FilterChip(
                                selected = directoryFilter == MemberDirectoryFilter.ALL,
                                onClick = { onDirectoryFilterChange(MemberDirectoryFilter.ALL) },
                                label = { Text("সবাই (${BengaliFormatters.toBengaliNumber(allMembers.size)})") },
                                modifier = Modifier.testTag("filter_chip_all")
                            )
                        }
                    }
                }

                if (filteredMembers.isEmpty()) {
                    item(key = "empty_filtered_members") {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "‘${directoryFilter.bengaliLabel}’ বিভাগে কোনো সদস্য নেই। উপরের 'আলাদা করুন' বা '+ নতুন সদস্য' বাটনে চাপ দিয়ে সদস্য যুক্ত বা স্থানান্তর করুন।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(items = filteredMembers, key = { it.id }) { member ->
                        val summary = computeSummary(member)
                        AdminMemberDirectoryCard(
                            member = member,
                            summary = summary,
                            onOpenProfile = { onSelectMember(member.id) },
                            onEdit = { onEditMemberClick(member) },
                            onDelete = { onDeleteMemberClick(member) },
                            onRequestMessengerIdDialog = onRequestMessengerIdDialog,
                            onShowMessage = onShowMessage
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminMemberDirectoryCard(
    member: MessMember,
    summary: MonthlySummary,
    onOpenProfile: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRequestMessengerIdDialog: (MessMember) -> Unit,
    onShowMessage: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProfile)
            .testTag("admin_member_card_${member.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.name.take(1),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (member.memberStatus == MemberStatus.DEPARTED) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626))
                                        .testTag("departed_red_dot_${member.id}")
                                )
                            }
                        }
                        val paid = summary.paymentStatus == PaymentLockStatus.PAID
                        Surface(
                            color = if (paid) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = if (paid) "পেইড" else "বকেয়া",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (paid) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (member.memberStatus != MemberStatus.ACTIVE) {
                            val isNew = member.memberStatus == MemberStatus.NEW
                            Surface(
                                color = if (isNew) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = member.memberStatus.bengaliLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isNew) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    MemberQuickChatButtons(
                        member = member,
                        onRequestMessengerIdDialog = onRequestMessengerIdDialog,
                        onShowMessage = onShowMessage,
                        compact = true,
                        tagPrefix = "dir_chat"
                    )
                    Text(
                        text = "পিতা: ${member.fatherName} • ${member.personalPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "সদস্য সম্পাদনা",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "সদস্য মুছুন",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MiniStatPill(
                    label = "মোট মিল",
                    value = BengaliFormatters.toBengaliNumber(summary.totalMeals),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MiniStatPill(
                    label = "জমা",
                    value = BengaliFormatters.formatTaka(summary.deposit),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                val hasDue = summary.totalBalanceDue > 0.01
                MiniStatPill(
                    label = if (hasDue) "মোট বাকি" else "অগ্রিম/শোধ",
                    value = BengaliFormatters.formatTaka(kotlin.math.abs(summary.totalBalanceDue)),
                    containerColor = if (hasDue) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (hasDue) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }
        }
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.8f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}
