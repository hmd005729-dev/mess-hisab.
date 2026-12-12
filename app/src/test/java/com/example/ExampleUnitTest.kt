package com.example

import com.example.data.BazarCategory
import com.example.data.BazarStockItem
import com.example.data.DayMealRecord
import com.example.data.MealCell
import com.example.data.MemberCustomCharge
import com.example.data.MessBillHelper
import com.example.data.MonthlyRates
import com.example.data.SampleMessData
import com.example.util.BengaliFormatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun bengaliDigitsAndTakaFormatting_worksCorrectly() {
        assertEquals("২০২৬", BengaliFormatters.toBengaliNumber(2026))
        assertEquals("০১", BengaliFormatters.toBengaliDayPadded(1))
        assertEquals("৳ ৩,৫০০", BengaliFormatters.formatTaka(3500.0))
        assertEquals(3500.0, BengaliFormatters.parsePositiveDouble("৩,৫০০") ?: 0.0, 0.001)
        assertEquals(-250.0, BengaliFormatters.parseSignedDouble("-২৫০") ?: 0.0, 0.001)
    }

    @Test
    fun bilingualSearch_matchesBengaliAndEnglishQueries() {
        val sample = SampleMessData.defaultState()
        val sakibMatches = sample.members.filter { m ->
            BengaliFormatters.matchesBilingualQuery(
                bengaliFields = listOf(m.name, m.fatherName, m.personalPhone),
                englishFields = listOf(m.englishName, m.englishFatherName),
                rawQuery = "sakib"
            )
        }
        assertEquals(2, sakibMatches.size)

        val phoneticMatches = sample.members.filter { m ->
            BengaliFormatters.matchesBilingualQuery(
                bengaliFields = listOf(m.name, m.fatherName, m.personalPhone),
                englishFields = emptyList(),
                rawQuery = "tanjimul"
            )
        }
        assertEquals(1, phoneticMatches.size)
        assertEquals("তানজিমুল হক", phoneticMatches[0].name)
    }

    @Test
    fun sampleData_hasGmailAdminsBazarExpensesAndQuantityMeals() {
        val sample = SampleMessData.defaultState()
        assertEquals(2, sample.admins.size)
        assertTrue(sample.admins.all { it.email.endsWith("@gmail.com") })
        assertTrue(sample.bazarExpenses.any { it.category == BazarCategory.RICE && it.riceBags > 0 })
        assertTrue(sample.bazarExpenses.any { it.category == BazarCategory.FIREWOOD })
        assertTrue(sample.bazarExpenses.any { it.category == BazarCategory.OIL_SPICES })
        assertTrue(sample.bazarExpenses.any { it.category == BazarCategory.OTHER })
    }

    @Test
    fun mealBreakdownCustomChargesAndManualNewDue_computeAccurately() {
        val baseMember = SampleMessData.defaultState().members.first()
        val monthKey = "2026-04"
        val rates = MonthlyRates(morningRate = 30.0, lunchRate = 60.0, dinnerRate = 60.0)
        val meals = mapOf(
            "1" to DayMealRecord(
                morning = MealCell(quantity = 11, isLocked = true),
                lunch = MealCell(quantity = 28, isLocked = true),
                dinner = MealCell(quantity = 28, isLocked = true)
            )
        )
        val charges = listOf(
            MemberCustomCharge(id = "c1", name = "বাড়ি ভাড়া", amount = 2000.0, isAddition = true),
            MemberCustomCharge(id = "c2", name = "ওয়াইফাই ছাড়", amount = 200.0, isAddition = false)
        )
        val updatedMember = baseMember.copy(
            mealsByMonth = mapOf(monthKey to meals),
            customChargesByMonth = mapOf(monthKey to charges),
            depositsByMonth = mapOf(monthKey to 4000.0),
            previousDueByMonth = mapOf(monthKey to 500.0),
            manualNewDueByMonth = emptyMap()
        )

        val autoSummary = MessBillHelper.computeMonthlySummary(updatedMember, monthKey, rates)
        assertEquals(330.0, autoSummary.morningTotal, 0.001)
        assertEquals(1680.0, autoSummary.lunchTotal, 0.001)
        assertEquals(1680.0, autoSummary.dinnerTotal, 0.001)
        assertEquals(3690.0, autoSummary.mealBill, 0.001)
        assertEquals(1800.0, autoSummary.customNetTotal, 0.001)
        assertEquals(5490.0, autoSummary.totalBill, 0.001)
        assertEquals(5990.0, autoSummary.totalPayable, 0.001)
        // Deposit is NOT automatically subtracted by default
        assertFalse(autoSummary.isDepositDeducted)
        assertFalse(autoSummary.isNewDueOverridden)
        assertEquals(0.0, autoSummary.paidAmount, 0.001)
        assertEquals(5990.0, autoSummary.unpaidAmount, 0.001)
        assertEquals(5990.0, autoSummary.totalBalanceDue, 0.001)

        // When admin explicitly chooses to deduct deposit
        val deductedMember = updatedMember.copy(depositDeductedByMonth = mapOf(monthKey to true))
        val deductedSummary = MessBillHelper.computeMonthlySummary(deductedMember, monthKey, rates)
        assertTrue(deductedSummary.isDepositDeducted)
        assertEquals(4000.0, deductedSummary.paidAmount, 0.001)
        assertEquals(1990.0, deductedSummary.unpaidAmount, 0.001)
        assertEquals(1990.0, deductedSummary.totalBalanceDue, 0.001)

        // When partial cash payment is entered directly
        val partialPaidMember = updatedMember.copy(paidAmountByMonth = mapOf(monthKey to 1500.0))
        val partialSummary = MessBillHelper.computeMonthlySummary(partialPaidMember, monthKey, rates)
        assertEquals(1500.0, partialSummary.paidAmount, 0.001)
        assertEquals(4490.0, partialSummary.unpaidAmount, 0.001)

        val overriddenMember = updatedMember.copy(manualNewDueByMonth = mapOf(monthKey to 950.0))
        val manualSummary = MessBillHelper.computeMonthlySummary(overriddenMember, monthKey, rates)
        assertTrue(manualSummary.isNewDueOverridden)
        assertEquals(950.0, manualSummary.newDue, 0.001)
        assertEquals(950.0, manualSummary.totalBalanceDue, 0.001)
    }

    @Test
    fun whatsAppUrlFormatting_normalizesBengaliAndBangladeshiNumbers() {
        assertEquals(
            "https://wa.me/8801712345678",
            BengaliFormatters.formatWhatsAppUrl("০১৭১২-৩৪৫৬৭৮")
        )
        assertEquals(
            "https://wa.me/8801922456789",
            BengaliFormatters.formatWhatsAppUrl("+880 1922-456789")
        )
        assertEquals(null, BengaliFormatters.formatWhatsAppUrl("123"))

        assertEquals("8801712345678", BengaliFormatters.normalizePhoneForChat("০১৭১২-৩৪৫৬৭৮"))
        assertEquals("https://m.me/sakibul.islam", BengaliFormatters.formatMessengerUrl("sakibul.islam"))
        assertEquals("https://m.me/sakibul.islam", BengaliFormatters.formatMessengerUrl("m.me/sakibul.islam"))
        assertEquals("https://m.me/sakibul.islam", BengaliFormatters.formatMessengerUrl("https://m.me/sakibul.islam"))
        assertEquals(null, BengaliFormatters.formatMessengerUrl("   "))
    }

    @Test
    fun pastePreviousBillParser_extractsMultiMemberAndBlockFormats() {
        val members = SampleMessData.defaultState().members
        val pastedLines = """
            তানজিমুল হক - ৳ ৪৫০
            ${members[0].name} (পিতা: ${members[0].fatherName}) : 1,250
        """.trimIndent()
        val lineMatches = MessBillHelper.parsePastedPreviousBill(pastedLines, members)
        assertEquals(2, lineMatches.size)
        assertEquals(450.0, lineMatches[0].amount, 0.001)
        assertEquals(1250.0, lineMatches[1].amount, 0.001)

        val blockText = """
            মেস মিল ও হিসাব বিবরণী
            সদস্যের নাম: ${members[2].name}
            নিজস্ব মোবাইল: ${members[2].personalPhone}
            নতুন বাকি: ৳ ৭৮০
        """.trimIndent()
        val blockMatches = MessBillHelper.parsePastedPreviousBill(blockText, members)
        assertEquals(1, blockMatches.size)
        assertEquals(members[2].id, blockMatches[0].memberId)
        assertEquals(780.0, blockMatches[0].amount, 0.001)
    }

    @Test
    fun sequentialCalculationAndEntryLock_syncsCustomChargesAndDepositStatus() {
        val baseMember = SampleMessData.defaultState().members.first()
        val monthKey = "2026-04"
        assertFalse(baseMember.entryLockedByMonth[monthKey] == true)
        assertTrue(baseMember.address.isNotBlank())

        val rates = MonthlyRates(morningRate = 30.0, lunchRate = 60.0, dinnerRate = 60.0)
        val meals = mapOf(
            "1" to DayMealRecord(
                morning = MealCell(quantity = 2, isLocked = true),
                lunch = MealCell(quantity = 2, isLocked = true),
                dinner = MealCell(quantity = 1, isLocked = true)
            )
        )
        // Meals = 60 + 120 + 60 = 240
        // Custom = +500 (বাড়ি ভাড়া) + 150 (ওয়াইফাই) - 50 (পানির বিল ছাড়) = 600
        // Total Bill = 840; Prev Due = 200 -> Total Payable = 1040; Deposit = 1200
        val charges = listOf(
            MemberCustomCharge(id = "c1", name = "বাড়ি ভাড়া", amount = 500.0, isAddition = true),
            MemberCustomCharge(id = "c2", name = "ওয়াইফাই", amount = 150.0, isAddition = true),
            MemberCustomCharge(id = "c3", name = "পানির বিল ছাড়", amount = 50.0, isAddition = false)
        )
        val member = baseMember.copy(
            mealsByMonth = mapOf(monthKey to meals),
            customChargesByMonth = mapOf(monthKey to charges),
            depositsByMonth = mapOf(monthKey to 1200.0),
            previousDueByMonth = mapOf(monthKey to 200.0),
            depositDeductedByMonth = mapOf(monthKey to true),
            manualNewDueByMonth = emptyMap(),
            entryLockedByMonth = mapOf(monthKey to true)
        )

        val summary = MessBillHelper.computeMonthlySummary(member, monthKey, rates)
        assertEquals(3, summary.customCharges.size)
        val totalPayable =
            (summary.morningTotal + summary.lunchTotal + summary.dinnerTotal) +
                summary.customNetTotal +
                summary.previousDue
        assertEquals(totalPayable, summary.totalPayable, 0.001)
        assertEquals(1040.0, summary.totalPayable, 0.001)
        assertEquals(1200.0, summary.paidAmount, 0.001)
        assertEquals(0.0, summary.unpaidAmount, 0.001)

        val remainingDeposit = (summary.deposit - summary.totalPayable).coerceAtLeast(0.0)
        assertEquals(160.0, remainingDeposit, 0.001)
        assertTrue(member.entryLockedByMonth[monthKey] == true)
    }

    @Test
    fun phoneMasking_andBazarBudgetComparison_calculateCorrectly() {
        assertEquals("০১৭xxxxxx৭৮", BengaliFormatters.maskPhoneNumber("০১৭১২-৩৪৫৬৭৮"))
        assertEquals("017xxxxxx45", BengaliFormatters.maskPhoneNumber("01712345645"))
        assertEquals("012xx78", BengaliFormatters.maskPhoneNumber("0123478"))
        assertEquals("01xx78", BengaliFormatters.maskPhoneNumber("012378"))

        val surplus = MessBillHelper.computeBazarBudgetComparison(budget = 25000.0, actualExpense = 23700.0)
        assertTrue(surplus.isSurplus)
        assertEquals(1300.0, surplus.difference, 0.001)

        val shortfall = MessBillHelper.computeBazarBudgetComparison(budget = 20000.0, actualExpense = 23700.0)
        assertFalse(shortfall.isSurplus)
        assertEquals(-3700.0, shortfall.difference, 0.001)
    }

    @Test
    fun a4GrandTotal_sumsMealBillAndPreviousDueOnly() {
        val baseMember = SampleMessData.defaultState().members.first()
        val monthKey = "2026-04"
        val rates = MonthlyRates(morningRate = 30.0, lunchRate = 60.0, dinnerRate = 60.0)
        val meals = mapOf(
            "1" to DayMealRecord(
                morning = MealCell(quantity = 10, isLocked = true),
                lunch = MealCell(quantity = 20, isLocked = true),
                dinner = MealCell(quantity = 20, isLocked = true)
            )
        )
        // Meal bill = 300 + 1200 + 1200 = 2700
        // Prev Due = 350 -> Master Grand Total = 2700 + 350 = 3050
        // Paid = 1000 -> Unpaid = 2050
        val member = baseMember.copy(
            mealsByMonth = mapOf(monthKey to meals),
            customChargesByMonth = emptyMap(),
            depositsByMonth = mapOf(monthKey to 0.0),
            paidAmountByMonth = mapOf(monthKey to 1000.0),
            previousDueByMonth = mapOf(monthKey to 350.0),
            manualNewDueByMonth = emptyMap()
        )
        val summary = MessBillHelper.computeMonthlySummary(member, monthKey, rates)
        val grand = MessBillHelper.computeA4GrandTotal(summary)

        assertEquals(2700.0, grand.mealBillTotal, 0.001)
        assertEquals(350.0, grand.previousDue, 0.001)
        assertEquals(3050.0, grand.grandPayableTotal, 0.001)
        assertEquals(1000.0, summary.paidAmount, 0.001)
        assertEquals(2050.0, summary.unpaidAmount, 0.001)
    }

    @Test
    fun automatedRollover_carriesUnpaidBalanceToNextMonthPreviousDue() {
        val baseMember = SampleMessData.defaultState().members.first()
        val decKey = "2026-12"
        val janKey = "2027-01"
        val rates = MonthlyRates(morningRate = 30.0, lunchRate = 60.0, dinnerRate = 60.0)
        val decMeals = mapOf(
            "1" to DayMealRecord(
                morning = MealCell(quantity = 10, isLocked = true),
                lunch = MealCell(quantity = 20, isLocked = true),
                dinner = MealCell(quantity = 20, isLocked = true)
            )
        ) // 2700
        val janMeals = mapOf(
            "1" to DayMealRecord(
                lunch = MealCell(quantity = 10, isLocked = true)
            )
        ) // 600

        val member = baseMember.copy(
            mealsByMonth = mapOf(decKey to decMeals, janKey to janMeals),
            customChargesByMonth = emptyMap(),
            depositsByMonth = emptyMap(),
            depositDeductedByMonth = emptyMap(),
            previousDueByMonth = mapOf(decKey to 500.0), // Only Dec has explicit prev due
            paidAmountByMonth = mapOf(decKey to 2000.0), // Total payable 3200 - 2000 = 1200 unpaid
            manualNewDueByMonth = emptyMap(),
            paymentByMonth = emptyMap()
        )

        val decSummary = MessBillHelper.computeMonthlySummary(member, decKey, rates)
        assertEquals(3200.0, decSummary.totalPayable, 0.001)
        assertEquals(2000.0, decSummary.paidAmount, 0.001)
        assertEquals(1200.0, decSummary.unpaidAmount, 0.001)

        val janSummary = MessBillHelper.computeMonthlySummary(member, janKey, rates)
        assertTrue(janSummary.isPreviousDueAutoRolledOver)
        assertEquals(1200.0, janSummary.previousDue, 0.001)
        assertEquals(600.0, janSummary.totalBill, 0.001)
        assertEquals(1800.0, janSummary.totalPayable, 0.001)
        assertEquals(1800.0, janSummary.unpaidAmount, 0.001)

        // When Dec balance is paid in full via PAID lock, Jan previousDue automatically becomes 0
        val fullyPaidMember = member.copy(
            paidAmountByMonth = emptyMap(),
            paymentByMonth = mapOf(decKey to com.example.data.PaymentRecord(status = com.example.data.PaymentLockStatus.PAID))
        )
        val janAfterFullPay = MessBillHelper.computeMonthlySummary(fullyPaidMember, janKey, rates)
        assertTrue(janAfterFullPay.isPreviousDueAutoRolledOver)
        assertEquals(0.0, janAfterFullPay.previousDue, 0.001)
        assertEquals(600.0, janAfterFullPay.totalPayable, 0.001)
    }

    @Test
    fun bazarStockTracking_computesExpectedRemainingAndSurplusOrShortage() {
        val coreDefaults = MessBillHelper.defaultBazarStockItems()
        assertEquals(listOf("চাল", "আলু", "তেল", "পেঁয়াজ"), coreDefaults.map { it.name })

        val riceSurplus = BazarStockItem(
            id = "stk_rice",
            name = "চাল",
            unit = "কেজি",
            startingQuantity = 20.0,
            purchasedQuantity = 150.0,
            consumedQuantity = 118.0,
            actualRemainingQuantity = 54.0
        )
        assertEquals(170.0, riceSurplus.totalAvailable, 0.001)
        assertEquals(52.0, riceSurplus.expectedRemaining, 0.001)
        assertEquals(2.0, riceSurplus.surplusOrShortage ?: 0.0, 0.001)

        val oilShortage = BazarStockItem(
            id = "stk_oil",
            name = "তেল",
            unit = "লিটার",
            startingQuantity = 5.0,
            purchasedQuantity = 15.0,
            consumedQuantity = 13.0,
            actualRemainingQuantity = 6.0
        )
        assertEquals(7.0, oilShortage.expectedRemaining, 0.001)
        assertEquals(-1.0, oilShortage.surplusOrShortage ?: 0.0, 0.001)
    }

    @Test
    fun memberSeparation_filtersDepartedAndSortsDueMembersFirst() {
        val sample = SampleMessData.defaultState()
        val monthKey = "2026-04"
        val rates = MonthlyRates(morningRate = 30.0, lunchRate = 60.0, dinnerRate = 60.0)
        val paidMember = sample.members[0].copy(
            id = "m_paid",
            memberStatus = com.example.data.MemberStatus.ACTIVE,
            mealsByMonth = mapOf(monthKey to emptyMap()),
            previousDueByMonth = mapOf(monthKey to 0.0),
            paymentByMonth = mapOf(monthKey to com.example.data.PaymentRecord(status = com.example.data.PaymentLockStatus.PAID))
        )
        val smallDueNewMember = sample.members[1].copy(
            id = "m_small_due",
            memberStatus = com.example.data.MemberStatus.NEW,
            mealsByMonth = mapOf(monthKey to emptyMap()),
            previousDueByMonth = mapOf(monthKey to 350.0),
            paidAmountByMonth = emptyMap(),
            paymentByMonth = mapOf(monthKey to com.example.data.PaymentRecord(status = com.example.data.PaymentLockStatus.UNPAID))
        )
        val largeDueActiveMember = sample.members[2].copy(
            id = "m_large_due",
            memberStatus = com.example.data.MemberStatus.ACTIVE,
            mealsByMonth = mapOf(monthKey to emptyMap()),
            previousDueByMonth = mapOf(monthKey to 1200.0),
            paidAmountByMonth = emptyMap(),
            paymentByMonth = mapOf(monthKey to com.example.data.PaymentRecord(status = com.example.data.PaymentLockStatus.UNPAID))
        )
        val departedWithDue = sample.members[3].copy(
            id = "m_departed",
            memberStatus = com.example.data.MemberStatus.DEPARTED,
            mealsByMonth = mapOf(monthKey to emptyMap()),
            previousDueByMonth = mapOf(monthKey to 2000.0),
            paidAmountByMonth = emptyMap(),
            paymentByMonth = mapOf(monthKey to com.example.data.PaymentRecord(status = com.example.data.PaymentLockStatus.UNPAID))
        )
        val all = listOf(paidMember, smallDueNewMember, largeDueActiveMember, departedWithDue)

        // বর্তমান (ACTIVE) filter strictly excludes DEPARTED
        val currentNonDeparted = all.filter { it.memberStatus != com.example.data.MemberStatus.DEPARTED }
        assertFalse(currentNonDeparted.any { it.id == departedWithDue.id })

        // Overdue members are ALWAYS sorted to the top (highest due first), above paid members
        val sortedActive = MessBillHelper.sortMembersByDueFirst(currentNonDeparted) { m ->
            MessBillHelper.computeMonthlySummary(m, monthKey, rates)
        }
        assertEquals(listOf("m_large_due", "m_small_due", "m_paid"), sortedActive.map { it.id })
    }

    @Test
    fun dailyCookingLogs_tracksDishesAndIngredientsPerDay() {
        val sample = SampleMessData.defaultState()
        assertTrue(sample.dailyCookingLogs.isNotEmpty())
        val firstLog = sample.dailyCookingLogs.first()
        assertTrue(firstLog.dishes.isNotEmpty())
        assertTrue(firstLog.ingredients.isNotEmpty())

        val customLog = com.example.data.DailyCookingRecord(
            id = "cook_test",
            monthKey = "2026-12",
            day = 12,
            session = com.example.data.CookingSession.LUNCH,
            dishes = listOf(
                com.example.data.CookedDishEntry(id = "d1", name = "ভাত", quantity = "১৪ কেজি"),
                com.example.data.CookedDishEntry(id = "d2", name = "মাছের তরকারি", quantity = "৭ কেজি")
            ),
            ingredients = listOf(
                com.example.data.CookingIngredientEntry(id = "i1", name = "চাল", quantity = "১৪ কেজি"),
                com.example.data.CookingIngredientEntry(id = "i2", name = "সয়াবিন তেল", quantity = "১.৫ লিটার"),
                com.example.data.CookingIngredientEntry(id = "i3", name = "পেঁয়াজ", quantity = "২ কেজি")
            ),
            notes = "দুপুরের খাবার"
        )
        assertEquals(2, customLog.dishes.size)
        assertEquals(3, customLog.ingredients.size)
        assertEquals("দুপুর", customLog.session.bengaliLabel)
    }

    @Test
    fun appQrShareHelper_generatesValidQrMatrixForShareUrl() {
        val matrix = com.example.util.AppQrShareHelper.generateQrMatrix(
            com.example.data.DEFAULT_APP_SHARE_URL,
            sizePx = 256
        )
        assertEquals(256, matrix.width)
        assertEquals(256, matrix.height)
        var darkModules = 0
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y]) darkModules++
            }
        }
        assertTrue(darkModules > 100)
    }
}



