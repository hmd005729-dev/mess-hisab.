package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MessMember
import com.example.util.ContactLauncher

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberQuickChatButtons(
    member: MessMember,
    onRequestMessengerIdDialog: (MessMember) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    tagPrefix: String = "member"
) {
    val context = LocalContext.current
    val chatPhone = member.whatsappImoPhone.ifBlank { member.personalPhone }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ChatPlatformPill(
            label = "WhatsApp",
            icon = Icons.AutoMirrored.Rounded.Chat,
            containerColor = Color(0xFFDCFCE7),
            contentColor = Color(0xFF15803D),
            borderColor = Color(0xFF86EFAC),
            compact = compact,
            onClick = {
                ContactLauncher.openWhatsApp(
                    context = context,
                    rawPhone = chatPhone,
                    onMessage = onShowMessage
                )
            },
            modifier = Modifier.testTag("${tagPrefix}_whatsapp_${member.id}")
        )

        ChatPlatformPill(
            label = "Imo",
            icon = Icons.Rounded.VideoCall,
            containerColor = Color(0xFFE0F2FE),
            contentColor = Color(0xFF0369A1),
            borderColor = Color(0xFF7DD3FC),
            compact = compact,
            onClick = {
                ContactLauncher.openImo(
                    context = context,
                    rawPhone = chatPhone,
                    onMessage = onShowMessage
                )
            },
            modifier = Modifier.testTag("${tagPrefix}_imo_${member.id}")
        )

        ChatPlatformPill(
            label = "Messenger",
            icon = Icons.Rounded.Forum,
            containerColor = Color(0xFFDBEAFE),
            contentColor = Color(0xFF1D4ED8),
            borderColor = Color(0xFF93C5FD),
            compact = compact,
            onClick = {
                ContactLauncher.openMessenger(
                    context = context,
                    rawMessengerId = member.messengerId,
                    onMissingMessengerId = { onRequestMessengerIdDialog(member) },
                    onMessage = onShowMessage
                )
            },
            modifier = Modifier.testTag("${tagPrefix}_messenger_${member.id}")
        )
    }
}

@Composable
private fun ChatPlatformPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.defaultMinSize(minHeight = if (compact) 34.dp else 40.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 5.dp else 7.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$label চ্যাট খুলুন",
                tint = contentColor,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
