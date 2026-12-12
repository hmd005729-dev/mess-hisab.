package com.example.data

import com.example.ui.CarryForwardMatch
import com.example.util.BengaliFormatters

object MessBillHelper {

    fun previousMonthKey(monthKey: String): String? {
        val parts = monthKey.split("-")
        if (parts.size != 2) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        return if (month <= 1) {
            "${year - 1}-12"
        } else {
            "$year-${(month - 1).toString().padStart(2, '0')}"
        }
    }

    private fun earliestActiveMonthKey(member: MessMember): String? {
        val allKeys = buildSet {
            addAll(member.mealsByMonth.keys)
            addAll(member.depositsByMonth.keys)
            addAll(member.paidAmountByMonth.keys)
            addAll(member.previousDueByMonth.keys)
            addAll(member.customChargesByMonth.keys)
            addAll(member.paymentByMonth.keys)
            addAll(member.depositDeductedByMonth.keys)
            addAll(member.manualNewDueByMonth.keys)
        }
        return allKeys.minOrNull()
    }

    fun computeMonthlySummary(
        member: MessMember,
        monthKey: String,
        rates: MonthlyRates,
        allMonthlyRates: Map<String, MonthlyRates> = emptyMap()
    ): MonthlySummary = computeMonthlySummaryInternal(
        member = member,
        monthKey = monthKey,
        fallbackRates = rates,
        allMonthlyRates = allMonthlyRates,
        depth = 0
    )

    private fun computeMonthlySummaryInternal(
        member: MessMember,
        monthKey: String,
        fallbackRates: MonthlyRates,
        allMonthlyRates: Map<String, MonthlyRates>,
        depth: Int
    ): MonthlySummary {
        val effectiveRates = allMonthlyRates[monthKey] ?: fallbackRates
        val monthMeals = member.mealsByMonth[monthKey].orEmpty()
        var morningCount = 0
        var lunchCount = 0
        var dinnerCount = 0
        monthMeals.values.forEach { day ->
            morningCount += day.morning.quantity ?: 0
            lunchCount += day.lunch.quantity ?: 0
            dinnerCount += day.dinner.quantity ?: 0
        }
        val totalMeals = morningCount + lunchCount + dinnerCount
        val morningTotal = morningCount * effectiveRates.morningRate
        val lunchTotal = lunchCount * effectiveRates.lunchRate
        val dinnerTotal = dinnerCount * effectiveRates.dinnerRate
        val mealBill = morningTotal + lunchTotal + dinnerTotal

        val customCharges = member.customChargesByMonth[monthKey].orEmpty()
        val customNetTotal = customCharges.sumOf { if (it.isAddition) it.amount else -it.amount }
        val totalBill = (mealBill + customNetTotal).coerceAtLeast(0.0)

        val deposit = member.depositsByMonth[monthKey] ?: member.defaultDeposit
        val isDepositDeducted = member.depositDeductedByMonth[monthKey] == true

        // Automated Rollover: if no manual previousDue is set for this month and a prior active month exists,
        // automatically carry over the previous month's unpaid balance.
        val manualPreviousDue = member.previousDueByMonth[monthKey]
        val earliestKey = earliestActiveMonthKey(member)
        val prevKey = previousMonthKey(monthKey)
        val canRollOverFromPrev = manualPreviousDue == null &&
            prevKey != null &&
            earliestKey != null &&
            monthKey > earliestKey &&
            depth < 24

        val isPreviousDueAutoRolledOver: Boolean
        val previousDue: Double
        if (manualPreviousDue != null) {
            isPreviousDueAutoRolledOver = false
            previousDue = manualPreviousDue
        } else if (canRollOverFromPrev && prevKey != null) {
            isPreviousDueAutoRolledOver = true
            val prevSummary = computeMonthlySummaryInternal(
                member = member,
                monthKey = prevKey,
                fallbackRates = fallbackRates,
                allMonthlyRates = allMonthlyRates,
                depth = depth + 1
            )
            previousDue = prevSummary.totalBalanceDue.coerceAtLeast(0.0)
        } else {
            isPreviousDueAutoRolledOver = false
            previousDue = if (earliestKey == null || monthKey == earliestKey) member.defaultPreviousDue else 0.0
        }

        val totalPayable = (totalBill + previousDue).coerceAtLeast(0.0)
        val paymentRecord = member.paymentByMonth[monthKey] ?: PaymentRecord()
        val explicitPaid = member.paidAmountByMonth[monthKey]
        val deductedDeposit = if (isDepositDeducted) deposit else 0.0
        val paidAmount = when {
            explicitPaid != null -> (explicitPaid + deductedDeposit).coerceAtLeast(0.0)
            isDepositDeducted -> deductedDeposit.coerceAtLeast(0.0)
            paymentRecord.status == PaymentLockStatus.PAID -> totalPayable
            else -> 0.0
        }
        val unpaidAmount = (totalPayable - paidAmount).coerceAtLeast(0.0)

        val manualNewDue = member.manualNewDueByMonth[monthKey]
        val isNewDueOverridden = manualNewDue != null
        val newDue = manualNewDue ?: unpaidAmount
        val totalBalanceDue = manualNewDue ?: unpaidAmount

        return MonthlySummary(
            morningCount = morningCount,
            lunchCount = lunchCount,
            dinnerCount = dinnerCount,
            morningRate = effectiveRates.morningRate,
            lunchRate = effectiveRates.lunchRate,
            dinnerRate = effectiveRates.dinnerRate,
            morningTotal = morningTotal,
            lunchTotal = lunchTotal,
            dinnerTotal = dinnerTotal,
            totalMeals = totalMeals,
            mealBill = mealBill,
            customCharges = customCharges,
            customNetTotal = customNetTotal,
            totalBill = totalBill,
            deposit = deposit,
            isDepositDeducted = isDepositDeducted,
            previousDue = previousDue,
            isPreviousDueAutoRolledOver = isPreviousDueAutoRolledOver,
            totalPayable = totalPayable,
            paidAmount = paidAmount,
            unpaidAmount = unpaidAmount,
            newDue = newDue,
            isNewDueOverridden = isNewDueOverridden,
            totalBalanceDue = totalBalanceDue,
            paymentStatus = paymentRecord.status,
            isPaymentLocked = paymentRecord.isLocked
        )
    }

    fun parsePastedPreviousBill(
        pastedText: String,
        members: List<MessMember>
    ): List<CarryForwardMatch> {
        if (pastedText.isBlank()) return emptyList()
        val matches = mutableListOf<CarryForwardMatch>()
        val seenMemberIds = mutableSetOf<String>()

        // Pass 1: Line-by-line format e.g. "মোঃ সাকিব হোসেন - ৳ ৪৫০" or "sakib: 350"
        val phonePattern = Regex("01\\d{3}[-\\s]?\\d{6}")
        pastedText.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach
            val engLine = BengaliFormatters.toEnglishDigits(line)
            val amountMatch = Regex("(\\d[\\d,]*(?:\\.\\d+)?)\\s*(?:৳|টাকা|tk|taka)?\\s*$", RegexOption.IGNORE_CASE)
                .find(engLine)
                ?: Regex("[:=\\-,]\\s*(?:৳|tk|taka)?\\s*(\\d[\\d,]*(?:\\.\\d+)?)", RegexOption.IGNORE_CASE).find(engLine)
                ?: return@forEach

            // Skip if the matched trailing digits are part of a mobile phone number (e.g. "নিজস্ব মোবাইল: 01733-111111")
            val overlapsPhone = phonePattern.findAll(engLine).any { phoneMatch ->
                amountMatch.range.first >= phoneMatch.range.first && amountMatch.range.first <= phoneMatch.range.last
            }
            if (overlapsPhone) return@forEach

            val cleanNumber = amountMatch.groupValues[1].replace(",", "").toDoubleOrNull() ?: return@forEach
            val queryPart = line.substring(0, amountMatch.range.first)
                .replace("পিতা:", " ")
                .replace("৳", " ")
                .replace(Regex("[:=,\\-—]+"), " ")
                .trim()
            if (queryPart.length < 2) return@forEach
            if (queryPart.contains("নতুন বাকি") || queryPart.contains("আগের বাকি") || queryPart.contains("সর্বমোট")) {
                return@forEach
            }

            val matchedMember = members.firstOrNull { member ->
                if (seenMemberIds.contains(member.id)) return@firstOrNull false
                val fatherMatches = member.fatherName.isNotBlank() && line.contains(member.fatherName, ignoreCase = true)
                val phoneDigits = BengaliFormatters.toEnglishDigits(member.personalPhone).replace("-", "")
                val lineDigits = engLine.replace("-", "")
                val phoneMatches = phoneDigits.length >= 6 && lineDigits.contains(phoneDigits)
                val nameMatches = BengaliFormatters.matchesBilingualQuery(
                    bengaliFields = listOf(member.name, member.fatherName),
                    englishFields = listOf(member.englishName, member.englishFatherName),
                    rawQuery = queryPart
                ) || queryPart.contains(member.name, ignoreCase = true)
                phoneMatches || fatherMatches || nameMatches
            }
            if (matchedMember != null) {
                seenMemberIds.add(matchedMember.id)
                matches.add(
                    CarryForwardMatch(
                        memberId = matchedMember.id,
                        memberDisplayName = "${matchedMember.name} (পিতা: ${matchedMember.fatherName})",
                        amount = cleanNumber.coerceAtLeast(0.0)
                    )
                )
            }
        }

        // Pass 2: Multi-line single-member summary block fallback (e.g. copied from A4/Messenger text)
        if (matches.isEmpty()) {
            val engText = BengaliFormatters.toEnglishDigits(pastedText)
            val cleanDigitsText = engText.replace("-", "")
            val matchedMember = members.firstOrNull { member ->
                val phoneDigits = BengaliFormatters.toEnglishDigits(member.personalPhone).replace("-", "")
                val phoneMatch = phoneDigits.length >= 6 && cleanDigitsText.contains(phoneDigits)
                val nameMatch = pastedText.contains(member.name, ignoreCase = true) ||
                    (member.englishName.isNotBlank() && pastedText.contains(member.englishName, ignoreCase = true))
                val fatherMatch = member.fatherName.isNotBlank() && pastedText.contains(member.fatherName, ignoreCase = true)
                phoneMatch || (nameMatch && (fatherMatch || members.count { it.name == member.name } == 1))
            }
            if (matchedMember != null) {
                val dueLineRegex = Regex("(?:নতুন বাকি|সর্বমোট.*?বাকি|মোট বাকি|বাকি|previous\\s*due|new\\s*due|total\\s*due)[^\\d]*(\\d[\\d,]*(?:\\.\\d+)?)", RegexOption.IGNORE_CASE)
                val dueMatch = dueLineRegex.findAll(engText).lastOrNull()
                    ?: Regex("(?:৳|টাকা|tk|taka)\\s*(\\d[\\d,]*(?:\\.\\d+)?)", RegexOption.IGNORE_CASE).findAll(engText).lastOrNull()
                val amount = dueMatch?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()
                if (amount != null) {
                    matches.add(
                        CarryForwardMatch(
                            memberId = matchedMember.id,
                            memberDisplayName = "${matchedMember.name} (পিতা: ${matchedMember.fatherName})",
                            amount = amount.coerceAtLeast(0.0)
                        )
                    )
                }
            }
        }

        return matches
    }

    fun computeBazarBudgetComparison(
        budget: Double,
        actualExpense: Double
    ): BazarBudgetComparison {
        val cleanBudget = budget.coerceAtLeast(0.0)
        val cleanActual = actualExpense.coerceAtLeast(0.0)
        val diff = cleanBudget - cleanActual
        return BazarBudgetComparison(
            budget = cleanBudget,
            actualExpense = cleanActual,
            difference = diff,
            isSurplus = diff >= -0.005
        )
    }

    fun computeA4GrandTotal(summary: MonthlySummary): A4GrandTotalSummary {
        val mealBillTotal = summary.totalBill
        val previousDue = summary.previousDue
        return A4GrandTotalSummary(
            mealBillTotal = mealBillTotal,
            previousDue = previousDue,
            grandPayableTotal = (mealBillTotal + previousDue).coerceAtLeast(0.0)
        )
    }

    fun defaultBazarStockItems(): List<BazarStockItem> = listOf(
        BazarStockItem(id = "stk_rice", name = "চাল", unit = "কেজি"),
        BazarStockItem(id = "stk_potato", name = "আলু", unit = "কেজি"),
        BazarStockItem(id = "stk_oil", name = "তেল", unit = "লিটার"),
        BazarStockItem(id = "stk_onion", name = "পেঁয়াজ", unit = "কেজি")
    )

    fun sortMembersByDueFirst(
        members: List<MessMember>,
        computeSummary: (MessMember) -> MonthlySummary
    ): List<MessMember> {
        return members
            .mapIndexed { index, member -> Triple(index, member, computeSummary(member)) }
            .sortedWith(
                compareBy<Triple<Int, MessMember, MonthlySummary>>(
                    { (_, _, summary) ->
                        when {
                            summary.totalBalanceDue > 0.01 -> 0
                            summary.paymentStatus != PaymentLockStatus.PAID -> 1
                            else -> 2
                        }
                    },
                    { (_, _, summary) -> -summary.totalBalanceDue },
                    { (_, member, _) -> if (member.memberStatus == MemberStatus.DEPARTED) 1 else 0 },
                    { (index, _, _) -> index }
                )
            )
            .map { it.second }
    }
}
