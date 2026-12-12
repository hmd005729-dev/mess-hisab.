package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DayMealRecord
import com.example.data.MessBillHelper
import com.example.data.MessMember
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.data.PaymentLockStatus
import com.example.util.BengaliFormatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrintableA4SummarySheet(
    member: MessMember,
    isAdmin: Boolean,
    monthLabel: String,
    monthKey: String,
    daysInMonth: Int,
    rates: MonthlyRates,
    summary: MonthlySummary,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var isExporting by remember { mutableStateOf(false) }
    val monthMeals = member.mealsByMonth[monthKey].orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        // Top Toolbar for Zoom, WhatsApp Direct Chat & One-Click A4 PNG Download
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_a4_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ফিরে যান")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoomScale = (zoomScale - 0.15f).coerceAtLeast(0.7f) }
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "জুম আউট")
                        }
                        Text(
                            text = "${BengaliFormatters.toBengaliNumber((zoomScale * 100).toInt())}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { zoomScale = (zoomScale + 0.15f).coerceAtMost(2.0f) }
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "জুম ইন")
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isAdmin) {
                        FilledTonalButton(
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
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFDCFCE7),
                                contentColor = Color(0xFF166534)
                            ),
                            modifier = Modifier.testTag("open_whatsapp_a4_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                contentDescription = "WhatsApp চ্যাট খুলুন",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    IconButton(
                        enabled = !isExporting,
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    A4ImageExporter.exportHighResA4Png(
                                        context = context,
                                        member = member,
                                        monthLabel = monthLabel,
                                        daysInMonth = daysInMonth,
                                        monthMeals = monthMeals,
                                        rates = rates,
                                        summary = summary,
                                        maskPhone = !isAdmin
                                    )
                                }
                                isExporting = false
                                if (result.shareUri != null) {
                                    A4ImageExporter.launchShareImageIntent(
                                        context = context,
                                        uri = result.shareUri,
                                        memberName = member.name,
                                        monthLabel = monthLabel
                                    )
                                } else {
                                    onShowMessage("ছবি তৈরি করা যায়নি")
                                }
                            }
                        },
                        modifier = Modifier.testTag("share_a4_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "মেসেঞ্জার বা হোয়াটসঅ্যাপে শেয়ার"
                        )
                    }

                    Button(
                        enabled = !isExporting,
                        onClick = {
                            isExporting = true
                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    A4ImageExporter.exportHighResA4Png(
                                        context = context,
                                        member = member,
                                        monthLabel = monthLabel,
                                        daysInMonth = daysInMonth,
                                        monthMeals = monthMeals,
                                        rates = rates,
                                        summary = summary,
                                        maskPhone = !isAdmin
                                    )
                                }
                                isExporting = false
                                if (result.savedToGallery) {
                                    onShowMessage("ছবি ডাউনলোড সম্পন্ন হয়েছে (Pictures/MessHisab)")
                                } else if (result.shareUri != null) {
                                    A4ImageExporter.launchShareImageIntent(
                                        context = context,
                                        uri = result.shareUri,
                                        memberName = member.name,
                                        monthLabel = monthLabel
                                    )
                                    onShowMessage("ছবি সংরক্ষণ বা শেয়ার অপশন খোলা হয়েছে")
                                } else {
                                    onShowMessage("ছবি ডাউনলোড করা যায়নি")
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("download_a4_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "ছবি ডাউনলোড",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isExporting) "তৈরি হচ্ছে..." else "ছবি ডাউনলোড",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // Scrollable & Pinch-Zoomable A4 Paper Preview
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        zoomScale = (zoomScale * zoom).coerceIn(0.7f, 2.0f)
                    }
                }
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState())
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                color = Color.White,
                contentColor = Color(0xFF111827),
                border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width((560 * zoomScale).dp)
                    .graphicsLayer { }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "মেস মিল ও হিসাব বিবরণী (A4)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B5D46)
                            )
                            Text(
                                text = "মাস: $monthLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF374151)
                            )
                        }
                        val isPaid = summary.paymentStatus == PaymentLockStatus.PAID
                        Surface(
                            color = if (isPaid) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isPaid) "অবস্থা: পেইড" else "অবস্থা: বকেয়া / পেইড হয়নি",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaid) Color(0xFF065F46) else Color(0xFF991B1B),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE5E7EB))

                    // Identity Header (Name, Address right beneath/beside, and Mobile Number)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "নাম: ${member.name}",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            val displayedPhone = if (isAdmin) {
                                member.personalPhone
                            } else {
                                BengaliFormatters.maskPhoneNumber(member.personalPhone)
                            }
                            Text(
                                text = "মোবাইল নম্বর: $displayedPhone",
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End
                            )
                        }
                        Text(
                            text = "ঠিকানা: ${member.address.ifBlank { "—" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF374151),
                            modifier = Modifier.testTag("a4_member_address")
                        )
                    }

                    // Two-Column A4 Summary Layout:
                    // Left Side: Simplified addition (Previous Due + Total Meal Bill) with meal breakdown
                    // Right Side: Payment Status (Paid & Unpaid with rollover info + Deposit status), dropping Total Meals & Total Bill
                    val remainingDeposit = if (summary.isDepositDeducted) {
                        (summary.deposit - summary.totalPayable).coerceAtLeast(0.0)
                    } else {
                        summary.deposit
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left Column: Simplified Addition (আগের বাকি + মোট মিল বিল)
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier.weight(1.45f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "মাসিক হিসাব (মিল বিল + আগের বাকি)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B5D46)
                                )
                                HorizontalDivider(color = Color(0xFFE5E7EB))
                                A4SequentialRow(
                                    label = "সকাল (${BengaliFormatters.toBengaliNumber(summary.morningCount)} × ${BengaliFormatters.formatTaka(summary.morningRate)})",
                                    value = BengaliFormatters.formatTaka(summary.morningTotal)
                                )
                                A4SequentialRow(
                                    label = "+ দুপুর (${BengaliFormatters.toBengaliNumber(summary.lunchCount)} × ${BengaliFormatters.formatTaka(summary.lunchRate)})",
                                    value = BengaliFormatters.formatTaka(summary.lunchTotal)
                                )
                                A4SequentialRow(
                                    label = "+ রাত (${BengaliFormatters.toBengaliNumber(summary.dinnerCount)} × ${BengaliFormatters.formatTaka(summary.dinnerRate)})",
                                    value = BengaliFormatters.formatTaka(summary.dinnerTotal)
                                )
                                summary.customCharges.forEach { ch ->
                                    val sign = if (ch.isAddition) "+" else "−"
                                    A4SequentialRow(
                                        label = "$sign ${ch.name}",
                                        value = "$sign ${BengaliFormatters.formatTaka(ch.amount)}",
                                        valueColor = if (ch.isAddition) Color(0xFF065F46) else Color(0xFF991B1B)
                                    )
                                }
                                HorizontalDivider(color = Color(0xFFE5E7EB))
                                A4SequentialRow(
                                    label = "মোট মিল বিল (Meal Bill)",
                                    value = BengaliFormatters.formatTaka(summary.totalBill)
                                )
                                A4SequentialRow(
                                    label = "+ আগের বাকি (Previous Due)",
                                    value = BengaliFormatters.formatTaka(summary.previousDue)
                                )
                                HorizontalDivider(color = Color(0xFF0B5D46))
                                A4SequentialRow(
                                    label = "= মোট (মিল বিল + আগের বাকি)",
                                    value = BengaliFormatters.formatTaka(summary.totalPayable),
                                    isBold = true,
                                    valueColor = Color(0xFF0B5D46)
                                )
                            }
                        }

                        // Right Column: Deposit Status (জমা থাকবে ও মোট জমা)
                        Surface(
                            color = Color(0xFFECFDF5),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "জমা অবস্থা",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46),
                                    textAlign = TextAlign.Center
                                )
                                HorizontalDivider(color = Color(0xFFA7F3D0))
                                Text(
                                    text = "জমা থাকবে: ${BengaliFormatters.formatTaka(remainingDeposit)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857),
                                    textAlign = TextAlign.Center
                                )
                                HorizontalDivider(color = Color(0xFFA7F3D0))
                                Text(
                                    text = "মোট জমা: ${BengaliFormatters.formatTaka(summary.deposit)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1F2937),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (summary.isDepositDeducted) {
                                        "(মোট প্রদেয় থেকে জমা সমন্বিত)"
                                    } else {
                                        "(জমা আলাদাভাবে সংরক্ষিত)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4B5563),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Compact 2-column split of days 1..31 so entire A4 fits cleanly on ONE page
                    val half = (daysInMonth + 1) / 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        A4MealHalfTable(
                            days = (1..half).toList(),
                            monthMeals = monthMeals,
                            modifier = Modifier.weight(1f)
                        )
                        A4MealHalfTable(
                            days = ((half + 1)..daysInMonth).toList(),
                            monthMeals = monthMeals,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Bottom Footer: Single Final Master Grand Total Line
                    val grandTotal = MessBillHelper.computeA4GrandTotal(summary)
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF0B5D46)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("a4_grand_total_footer")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "সর্বমোট পরিশোধযোগ্য টাকা",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B5D46)
                            )
                            Text(
                                text = BengaliFormatters.formatTaka(grandTotal.grandPayableTotal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (grandTotal.grandPayableTotal > 0.01) Color(0xFF991B1B) else Color(0xFF065F46)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun A4SequentialRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: Color = Color(0xFF111827)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) valueColor else Color(0xFF374151),
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

private fun formatA4CellSymbol(quantity: Int?): String = when {
    quantity == null -> "-"
    quantity == 0 -> "✕"
    quantity == 1 -> "✓"
    else -> "✓${BengaliFormatters.toBengaliNumber(quantity)}"
}

@Composable
private fun A4MealHalfTable(
    days: List<Int>,
    monthMeals: Map<String, DayMealRecord>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B5D46))
                .padding(vertical = 4.dp, horizontal = 4.dp)
        ) {
            Text("তাং", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("সকাল", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("দুপুর", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("রাত", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("মোট", color = Color.White, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        }
        days.forEach { day ->
            val rec = monthMeals[day.toString()] ?: DayMealRecord()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (day % 2 == 0) Color(0xFFF9FAFB) else Color.White)
                    .padding(vertical = 3.dp, horizontal = 4.dp)
            ) {
                Text(BengaliFormatters.toBengaliDayPadded(day), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text(formatA4CellSymbol(rec.morning.quantity), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text(formatA4CellSymbol(rec.lunch.quantity), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text(formatA4CellSymbol(rec.dinner.quantity), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                Text(BengaliFormatters.toBengaliNumber(rec.totalPortions), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}
