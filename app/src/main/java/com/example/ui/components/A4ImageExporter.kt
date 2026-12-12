package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.DayMealRecord
import com.example.data.MessBillHelper
import com.example.data.MessMember
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.data.PaymentLockStatus
import com.example.util.BengaliFormatters
import java.io.File
import java.io.FileOutputStream

data class A4ExportResult(
    val savedToGallery: Boolean,
    val shareUri: Uri?,
    val fileName: String
)

object A4ImageExporter {

    private const val PAGE_WIDTH = 1240
    private const val PAGE_HEIGHT = 1754
    private const val MARGIN_X = 56f

    fun exportHighResA4Png(
        context: Context,
        member: MessMember,
        monthLabel: String,
        daysInMonth: Int,
        monthMeals: Map<String, DayMealRecord>,
        rates: MonthlyRates,
        summary: MonthlySummary,
        maskPhone: Boolean = false
    ): A4ExportResult {
        val bitmap = renderA4Bitmap(
            context = context,
            member = member,
            monthLabel = monthLabel,
            daysInMonth = daysInMonth,
            monthMeals = monthMeals,
            rates = rates,
            summary = summary,
            maskPhone = maskPhone
        )

        val safeMember = member.name
            .replace(Regex("[^\\p{L}\\p{N}_-]"), "_")
            .ifBlank { "member" }
            .take(24)
        val safeMonth = monthLabel
            .replace(Regex("[^\\p{L}\\p{N}_-]"), "_")
            .take(20)
        val fileName = "MessHisab_${safeMember}_${safeMonth}_${System.currentTimeMillis() % 10000}.png"

        val cacheDir = File(context.cacheDir, "a4_exports").apply { mkdirs() }
        val cacheFile = File(cacheDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val shareUri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
        }.getOrNull()

        var savedToGallery = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MessHisab")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (itemUri != null) {
                    resolver.openOutputStream(itemUri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(itemUri, values, null, null)
                    savedToGallery = true
                }
            }
        }

        bitmap.recycle()
        return A4ExportResult(
            savedToGallery = savedToGallery,
            shareUri = shareUri,
            fileName = fileName
        )
    }

    fun launchShareImageIntent(context: Context, uri: Uri, memberName: String, monthLabel: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$memberName - $monthLabel মাসিক মেস হিসাব বিবরণী")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "মেস হিসাব ছবি শেয়ার করুন"))
    }

    private fun renderA4Bitmap(
        context: Context,
        member: MessMember,
        monthLabel: String,
        daysInMonth: Int,
        monthMeals: Map<String, DayMealRecord>,
        rates: MonthlyRates,
        summary: MonthlySummary,
        maskPhone: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val baseTypeface = ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#D1D5DB")
        }

        fun makeTextPaint(size: Float, colorHex: String, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size
                color = Color.parseColor(colorHex)
                typeface = if (bold) boldTypeface else baseTypeface
                textAlign = align
            }

        val contentWidth = PAGE_WIDTH - MARGIN_X * 2
        var y = 64f

        // 1. Header
        val titlePaint = makeTextPaint(34f, "#0B5D46", bold = true)
        val subtitlePaint = makeTextPaint(23f, "#374151")
        canvas.drawText("মেস মিল ও হিসাব বিবরণী (A4)", MARGIN_X, y + 32f, titlePaint)
        canvas.drawText("মাস: $monthLabel", MARGIN_X, y + 66f, subtitlePaint)

        val isPaid = summary.paymentStatus == PaymentLockStatus.PAID
        val badgeText = if (isPaid) "অবস্থা: পেইড" else "অবস্থা: বকেয়া / পেইড হয়নি"
        val badgeTextPaint = makeTextPaint(22f, if (isPaid) "#065F46" else "#991B1B", bold = true, align = Paint.Align.CENTER)
        val badgeWidth = badgeTextPaint.measureText(badgeText) + 44f
        val badgeRect = RectF(PAGE_WIDTH - MARGIN_X - badgeWidth, y + 6f, PAGE_WIDTH - MARGIN_X, y + 60f)
        fillPaint.color = Color.parseColor(if (isPaid) "#D1FAE5" else "#FEE2E2")
        canvas.drawRoundRect(badgeRect, 14f, 14f, fillPaint)
        canvas.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 8f, badgeTextPaint)

        y += 88f
        strokePaint.color = Color.parseColor("#0B5D46")
        strokePaint.strokeWidth = 3f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, strokePaint)
        strokePaint.strokeWidth = 1.8f
        strokePaint.color = Color.parseColor("#D1D5DB")

        y += 30f

        // 2. Member identity (Name, Address right beneath, and Mobile Number)
        val infoBold = makeTextPaint(24f, "#111827", bold = true)
        val infoRight = makeTextPaint(22f, "#111827", bold = true, align = Paint.Align.RIGHT)
        val addressPaint = makeTextPaint(19f, "#374151")

        val displayedPhone = if (maskPhone) {
            BengaliFormatters.maskPhoneNumber(member.personalPhone)
        } else {
            member.personalPhone
        }
        canvas.drawText("নাম: ${member.name}", MARGIN_X, y + 26f, infoBold)
        canvas.drawText("মোবাইল নম্বর: $displayedPhone", PAGE_WIDTH - MARGIN_X, y + 26f, infoRight)
        canvas.drawText("ঠিকানা: ${member.address.ifBlank { "—" }}", MARGIN_X, y + 54f, addressPaint)

        y += 76f

        // 3. Two-Column Summary Layout:
        // Left Side: Simplified Addition (Previous Due + Total Meal Bill)
        // Right Side: Payment Status (Paid, Unpaid, Deposit), dropping Total Meals & Total Bill
        val colGap = 16f
        val leftColW = contentWidth * 0.60f
        val rightColW = contentWidth - leftColW - colGap
        val rightColX = MARGIN_X + leftColW + colGap

        val customItems = summary.customCharges
        val customLineCount = customItems.size.coerceAtMost(6)
        val seqBoxHeight = (255f + customLineCount * 28f).coerceAtLeast(290f)

        // Draw Left Card (Simplified Addition)
        val leftRect = RectF(MARGIN_X, y, MARGIN_X + leftColW, y + seqBoxHeight)
        fillPaint.color = Color.parseColor("#F8FAFC")
        canvas.drawRoundRect(leftRect, 14f, 14f, fillPaint)
        canvas.drawRoundRect(leftRect, 14f, 14f, strokePaint)

        val sectionTitlePaint = makeTextPaint(21f, "#0B5D46", bold = true)
        val rowLabelPaint = makeTextPaint(18f, "#1F2937")
        val rowValuePaint = makeTextPaint(18f, "#111827", bold = true, align = Paint.Align.RIGHT)
        val plusValPaint = makeTextPaint(18f, "#065F46", bold = true, align = Paint.Align.RIGHT)
        val minusValPaint = makeTextPaint(18f, "#991B1B", bold = true, align = Paint.Align.RIGHT)

        var ly = y + 32f
        canvas.drawText("মাসিক হিসাব (মিল বিল + আগের বাকি)", MARGIN_X + 16f, ly, sectionTitlePaint)
        ly += 14f
        canvas.drawLine(MARGIN_X + 14f, ly, leftRect.right - 14f, ly, strokePaint)
        ly += 26f

        fun drawSeqRow(label: String, value: String, valuePaint: Paint = rowValuePaint) {
            canvas.drawText(label, MARGIN_X + 16f, ly, rowLabelPaint)
            canvas.drawText(value, leftRect.right - 16f, ly, valuePaint)
            ly += 28f
        }

        drawSeqRow(
            "সকাল (${BengaliFormatters.toBengaliNumber(summary.morningCount)} × ${BengaliFormatters.formatTaka(summary.morningRate)})",
            BengaliFormatters.formatTaka(summary.morningTotal)
        )
        drawSeqRow(
            "+ দুপুর (${BengaliFormatters.toBengaliNumber(summary.lunchCount)} × ${BengaliFormatters.formatTaka(summary.lunchRate)})",
            BengaliFormatters.formatTaka(summary.lunchTotal)
        )
        drawSeqRow(
            "+ রাত (${BengaliFormatters.toBengaliNumber(summary.dinnerCount)} × ${BengaliFormatters.formatTaka(summary.dinnerRate)})",
            BengaliFormatters.formatTaka(summary.dinnerTotal)
        )

        customItems.take(6).forEach { charge ->
            val sign = if (charge.isAddition) "+" else "−"
            drawSeqRow(
                "$sign ${charge.name}",
                "$sign ${BengaliFormatters.formatTaka(charge.amount)}",
                if (charge.isAddition) plusValPaint else minusValPaint
            )
        }

        ly -= 6f
        canvas.drawLine(MARGIN_X + 14f, ly, leftRect.right - 14f, ly, strokePaint)
        ly += 24f

        drawSeqRow("মোট মিল বিল (Meal Bill)", BengaliFormatters.formatTaka(summary.totalBill))
        drawSeqRow("+ আগের বাকি (Previous Due)", BengaliFormatters.formatTaka(summary.previousDue))

        ly -= 10f
        strokePaint.color = Color.parseColor("#0B5D46")
        canvas.drawLine(MARGIN_X + 14f, ly, leftRect.right - 14f, ly, strokePaint)
        strokePaint.color = Color.parseColor("#D1D5DB")
        ly += 28f

        val finalLabelPaint = makeTextPaint(20f, "#0B5D46", bold = true)
        val finalValuePaint = makeTextPaint(21f, "#0B5D46", bold = true, align = Paint.Align.RIGHT)
        canvas.drawText("= মোট (মিল বিল + আগের বাকি)", MARGIN_X + 16f, ly, finalLabelPaint)
        canvas.drawText(BengaliFormatters.formatTaka(summary.totalPayable), leftRect.right - 16f, ly, finalValuePaint)

        // Draw Right Card (Deposit Status — জমা থাকবে ও মোট জমা)
        val rightRect = RectF(rightColX, y, rightColX + rightColW, y + seqBoxHeight)
        fillPaint.color = Color.parseColor("#ECFDF5")
        canvas.drawRoundRect(rightRect, 14f, 14f, fillPaint)
        strokePaint.color = Color.parseColor("#10B981")
        canvas.drawRoundRect(rightRect, 14f, 14f, strokePaint)
        strokePaint.color = Color.parseColor("#D1D5DB")

        val remainingDeposit = if (summary.isDepositDeducted) {
            (summary.deposit - summary.totalPayable).coerceAtLeast(0.0)
        } else {
            summary.deposit
        }

        val depHeaderPaint = makeTextPaint(21f, "#065F46", bold = true, align = Paint.Align.CENTER)
        val depMainPaint = makeTextPaint(23f, "#047857", bold = true, align = Paint.Align.CENTER)
        val depSubPaint = makeTextPaint(16f, "#374151", align = Paint.Align.CENTER)
        val depSubBoldPaint = makeTextPaint(19f, "#1F2937", bold = true, align = Paint.Align.CENTER)

        canvas.drawText("জমা অবস্থা", rightRect.centerX(), y + 40f, depHeaderPaint)
        canvas.drawLine(rightColX + 18f, y + 60f, rightRect.right - 18f, y + 60f, strokePaint)
        canvas.drawText(
            "জমা থাকবে: ${BengaliFormatters.formatTaka(remainingDeposit)}",
            rightRect.centerX(),
            y + 108f,
            depMainPaint
        )
        canvas.drawLine(rightColX + 18f, y + 136f, rightRect.right - 18f, y + 136f, strokePaint)
        canvas.drawText(
            "মোট জমা: ${BengaliFormatters.formatTaka(summary.deposit)}",
            rightRect.centerX(),
            y + 178f,
            depSubBoldPaint
        )
        canvas.drawText(
            if (summary.isDepositDeducted) "(মোট প্রদেয় থেকে জমা সমন্বিত)" else "(জমা আলাদাভাবে সংরক্ষিত)",
            rightRect.centerX(),
            y + 210f,
            depSubPaint
        )

        y += seqBoxHeight + 18f

        // 4. Two-column Daily Meal Tables (reserve bottom space for Single-Line Grand Total footer box)
        val half = (daysInMonth + 1) / 2
        val maxRows = maxOf(half, daysInMonth - half)
        val grandCardHeight = 76f
        val availableTableHeight = (PAGE_HEIGHT - 146f - y).coerceAtLeast(360f)
        val headerRowH = 40f
        val rowH = ((availableTableHeight - headerRowH) / maxRows.coerceAtLeast(1)).coerceIn(26f, 52f)
        val tableGap = 20f
        val tableWidth = (contentWidth - tableGap) / 2f

        drawMealHalfTable(
            canvas = canvas,
            left = MARGIN_X,
            top = y,
            width = tableWidth,
            headerHeight = headerRowH,
            rowHeight = rowH,
            days = (1..half).toList(),
            monthMeals = monthMeals,
            fillPaint = fillPaint,
            strokePaint = strokePaint,
            headerPaint = makeTextPaint(19f, "#FFFFFF", bold = true, align = Paint.Align.CENTER),
            cellPaint = makeTextPaint(19f, "#111827", bold = false, align = Paint.Align.CENTER),
            cellBoldPaint = makeTextPaint(19f, "#0B5D46", bold = true, align = Paint.Align.CENTER)
        )

        drawMealHalfTable(
            canvas = canvas,
            left = MARGIN_X + tableWidth + tableGap,
            top = y,
            width = tableWidth,
            headerHeight = headerRowH,
            rowHeight = rowH,
            days = ((half + 1)..daysInMonth).toList(),
            monthMeals = monthMeals,
            fillPaint = fillPaint,
            strokePaint = strokePaint,
            headerPaint = makeTextPaint(19f, "#FFFFFF", bold = true, align = Paint.Align.CENTER),
            cellPaint = makeTextPaint(19f, "#111827", bold = false, align = Paint.Align.CENTER),
            cellBoldPaint = makeTextPaint(19f, "#0B5D46", bold = true, align = Paint.Align.CENTER)
        )

        // 5. Master Grand Total Single-Line Footer Box
        val tableBottom = y + headerRowH + maxRows * rowH
        val grandTop = (tableBottom + 18f).coerceAtMost(PAGE_HEIGHT - 44f - grandCardHeight)
        val grandRect = RectF(MARGIN_X, grandTop, PAGE_WIDTH - MARGIN_X, grandTop + grandCardHeight)
        fillPaint.color = Color.parseColor("#F0FDF4")
        canvas.drawRoundRect(grandRect, 14f, 14f, fillPaint)
        strokePaint.color = Color.parseColor("#0B5D46")
        strokePaint.strokeWidth = 2.5f
        canvas.drawRoundRect(grandRect, 14f, 14f, strokePaint)
        strokePaint.strokeWidth = 1.8f
        strokePaint.color = Color.parseColor("#D1D5DB")

        val grandTotal = MessBillHelper.computeA4GrandTotal(summary)
        val grandColor = if (grandTotal.grandPayableTotal > 0.01) "#991B1B" else "#065F46"
        val grandLabelPaint = makeTextPaint(24f, "#0B5D46", bold = true)
        val grandValuePaint = makeTextPaint(26f, grandColor, bold = true, align = Paint.Align.RIGHT)
        val textBaselineY = grandRect.centerY() + 9f
        canvas.drawText("সর্বমোট পরিশোধযোগ্য টাকা", MARGIN_X + 20f, textBaselineY, grandLabelPaint)
        canvas.drawText(BengaliFormatters.formatTaka(grandTotal.grandPayableTotal), grandRect.right - 20f, textBaselineY, grandValuePaint)

        // 6. Footer
        val footerPaint = makeTextPaint(17f, "#6B7280", align = Paint.Align.CENTER)
        canvas.drawText("মেস হিসাব • ডিজিটাল মিল ও বকেয়া ব্যবস্থাপনা বিবরণী", PAGE_WIDTH / 2f, PAGE_HEIGHT - 20f, footerPaint)

        return bitmap
    }

    private fun drawMealHalfTable(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        headerHeight: Float,
        rowHeight: Float,
        days: List<Int>,
        monthMeals: Map<String, DayMealRecord>,
        fillPaint: Paint,
        strokePaint: Paint,
        headerPaint: TextPaint,
        cellPaint: TextPaint,
        cellBoldPaint: TextPaint
    ) {
        val colWidth = width / 5f
        val headers = listOf("তাং", "সকাল", "দুপুর", "রাত", "মোট")

        // Header row
        fillPaint.color = Color.parseColor("#0B5D46")
        canvas.drawRect(left, top, left + width, top + headerHeight, fillPaint)
        headers.forEachIndexed { idx, text ->
            val cx = left + colWidth * idx + colWidth / 2f
            canvas.drawText(text, cx, top + headerHeight * 0.68f, headerPaint)
        }

        days.forEachIndexed { rIdx, day ->
            val rowTop = top + headerHeight + rIdx * rowHeight
            val rowBottom = rowTop + rowHeight
            fillPaint.color = if (day % 2 == 0) Color.parseColor("#F9FAFB") else Color.WHITE
            canvas.drawRect(left, rowTop, left + width, rowBottom, fillPaint)
            canvas.drawRect(left, rowTop, left + width, rowBottom, strokePaint)

            val rec = monthMeals[day.toString()] ?: DayMealRecord()
            val vals = listOf(
                BengaliFormatters.toBengaliDayPadded(day),
                formatSymbol(rec.morning.quantity),
                formatSymbol(rec.lunch.quantity),
                formatSymbol(rec.dinner.quantity),
                BengaliFormatters.toBengaliNumber(rec.totalPortions)
            )
            vals.forEachIndexed { cIdx, v ->
                val cx = left + colWidth * cIdx + colWidth / 2f
                val p = if (cIdx == 4) cellBoldPaint else cellPaint
                canvas.drawText(v, cx, rowTop + rowHeight * 0.68f, p)
            }
        }
    }

    private fun formatSymbol(quantity: Int?): String = when {
        quantity == null -> "-"
        quantity == 0 -> "✕"
        quantity == 1 -> "✓"
        else -> "✓${BengaliFormatters.toBengaliNumber(quantity)}"
    }
}
