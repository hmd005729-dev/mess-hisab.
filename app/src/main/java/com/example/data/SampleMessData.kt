package com.example.data

import com.example.util.BengaliFormatters
import java.util.Calendar

object SampleMessData {

    fun defaultState(): MessAppStateData {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR).coerceIn(2024, 2028)
        val currentMonthZero = cal.get(Calendar.MONTH)
        val currentKey = BengaliFormatters.monthYearKey(currentYear, currentMonthZero)

        val prevCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val prevYear = prevCal.get(Calendar.YEAR).coerceIn(2024, 2028)
        val prevKey = BengaliFormatters.monthYearKey(prevYear, prevCal.get(Calendar.MONTH))

        val admins = listOf(
            AdminAccount(
                id = "admin_1",
                name = "রাফি আহমেদ",
                email = "rafi.mess.admin@gmail.com",
                pin = "1234",
                roleLabel = "প্রধান ম্যানেজার"
            ),
            AdminAccount(
                id = "admin_2",
                name = "তানভীর হাসান",
                email = "tanvir.mess.admin@gmail.com",
                pin = "5678",
                roleLabel = "সহকারী ম্যানেজার"
            )
        )

        val sampleRates = mapOf(
            currentKey to MonthlyRates(morningRate = 30.0, lunchRate = 65.0, dinnerRate = 60.0),
            prevKey to MonthlyRates(morningRate = 28.0, lunchRate = 60.0, dinnerRate = 55.0)
        )

        fun buildMeals(patternSeed: Int, daysFilled: Int): Map<String, DayMealRecord> {
            val map = linkedMapOf<String, DayMealRecord>()
            for (day in 1..daysFilled) {
                val m = when {
                    (day + patternSeed) % 5 == 0 -> 0
                    (day + patternSeed) % 9 == 0 -> 2
                    else -> 1
                }
                val l = when {
                    (day + patternSeed) % 7 == 0 -> 0
                    (day + patternSeed) % 6 == 0 -> 2
                    else -> 1
                }
                val d = when {
                    (day + patternSeed) % 4 == 0 -> 0
                    else -> 1
                }
                map[day.toString()] = DayMealRecord(
                    morning = MealCell(quantity = m, isLocked = true),
                    lunch = MealCell(quantity = l, isLocked = true),
                    dinner = MealCell(quantity = d, isLocked = true)
                )
            }
            return map
        }

        val members = listOf(
            MessMember(
                id = "m_1",
                name = "মোঃ সাকিবুল ইসলাম",
                englishName = "Md Sakibul Islam",
                fatherName = "মোঃ রফিকুল ইসলাম",
                englishFatherName = "Md Rafiqul Islam",
                personalPhone = "০১৭১২-৩৪৫৬৭৮",
                familyPhone = "০১৮১১-৯৮৭৬৫৪",
                messengerId = "sakibul.islam",
                address = "রুম নং ৩০২, উত্তর ব্লক, গ্রীন মেস",
                depositsByMonth = mapOf(currentKey to 2500.0, prevKey to 4200.0),
                defaultDeposit = 2500.0,
                paidAmountByMonth = mapOf(currentKey to 500.0),
                previousDueByMonth = mapOf(currentKey to 350.0, prevKey to 0.0),
                defaultPreviousDue = 350.0,
                paymentByMonth = mapOf(
                    currentKey to PaymentRecord(status = PaymentLockStatus.UNPAID, isLocked = true),
                    prevKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true)
                ),
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 1, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 2, daysFilled = 28)
                ),
                adminNotes = "রুম নং: ৩০২ (উত্তর ব্লক)। চাকরির পাশাপাশি সন্ধ্যাকালীন কোর্স করেন।"
            ),
            MessMember(
                id = "m_2",
                name = "মোঃ সাকিবুল ইসলাম",
                englishName = "Md Sakibul Islam",
                fatherName = "মোঃ আবদুল করিম",
                englishFatherName = "Md Abdul Karim",
                personalPhone = "০১৯২২-৪৫৬৭৮৯",
                familyPhone = "০১৭১৫-১১২২৩৩",
                address = "রুম নং ১০৫, দক্ষিণ ব্লক, গ্রীন মেস",
                depositsByMonth = mapOf(currentKey to 1800.0, prevKey to 3900.0),
                defaultDeposit = 1800.0,
                paidAmountByMonth = mapOf(currentKey to 400.0),
                previousDueByMonth = mapOf(currentKey to 120.0, prevKey to 0.0),
                defaultPreviousDue = 120.0,
                paymentByMonth = mapOf(
                    currentKey to PaymentRecord(status = PaymentLockStatus.UNPAID, isLocked = false),
                    prevKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true)
                ),
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 3, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 1, daysFilled = 27)
                ),
                adminNotes = "রুম নং: ১০৫। সকালের নাশতা মাঝে মাঝে অফ থাকে।"
            ),
            MessMember(
                id = "m_3",
                name = "তানজিমুল হক",
                englishName = "Tanjimul Haque",
                fatherName = "মোঃ শামসুল হক",
                englishFatherName = "Md Shamsul Haque",
                personalPhone = "০১৬৭৭-৮৮৯৯০০",
                familyPhone = "০১৭১৮-৩৩৪৪৫৫",
                messengerId = "tanjimul.haque",
                address = "রুম নং ২০১, পূর্ব ব্লক, গ্রীন মেস",
                depositsByMonth = mapOf(currentKey to 3200.0, prevKey to 4500.0),
                defaultDeposit = 3200.0,
                previousDueByMonth = mapOf(currentKey to 0.0, prevKey to 0.0),
                defaultPreviousDue = 0.0,
                paymentByMonth = mapOf(
                    currentKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true),
                    prevKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true)
                ),
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 0, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 4, daysFilled = 29)
                ),
                adminNotes = "রুম নং: ২০১। অগ্রিম জমা রাখা থাকে প্রতি মাসের শুরুতে।"
            ),
            MessMember(
                id = "m_4",
                name = "নাহিদুল ইসলাম",
                englishName = "Nahidul Islam",
                fatherName = "মোঃ জহিরুল ইসলাম",
                englishFatherName = "Md Jahirul Islam",
                personalPhone = "০১৫৫৫-৬৬৭৭৮৮",
                familyPhone = "০১৮১২-৪৪৫৫৬৬",
                address = "রুম নং ৪০১, পশ্চিম ব্লক, গ্রীন মেস",
                depositsByMonth = mapOf(currentKey to 1200.0, prevKey to 3800.0),
                defaultDeposit = 1200.0,
                paidAmountByMonth = mapOf(currentKey to 0.0),
                previousDueByMonth = mapOf(currentKey to 450.0, prevKey to 200.0),
                defaultPreviousDue = 450.0,
                paymentByMonth = mapOf(
                    currentKey to PaymentRecord(status = PaymentLockStatus.UNPAID, isLocked = true),
                    prevKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true)
                ),
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 2, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 3, daysFilled = 26)
                ),
                adminNotes = "রুম নং: ৪০১। বাড়িতে গেলে আগেই মিল অফ জানান।"
            ),
            MessMember(
                id = "m_5",
                name = "মেহেদী হাসান",
                englishName = "Mehedi Hasan",
                fatherName = "আবুল কালাম আজাদ",
                englishFatherName = "Abul Kalam Azad",
                personalPhone = "০১৭৯৯-১১২০২২",
                familyPhone = "০১৯১১-৯৯৮৮৭৭",
                messengerId = "mehedi.hasan",
                address = "রুম নং ২০৪, পূর্ব ব্লক, গ্রীন মেস",
                depositsByMonth = mapOf(currentKey to 3000.0, prevKey to 4300.0),
                defaultDeposit = 3000.0,
                previousDueByMonth = mapOf(currentKey to 0.0, prevKey to 0.0),
                defaultPreviousDue = 0.0,
                paymentByMonth = mapOf(
                    currentKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true),
                    prevKey to PaymentRecord(status = PaymentLockStatus.PAID, isLocked = true)
                ),
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 4, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 0, daysFilled = 30)
                ),
                adminNotes = "রুম নং: ২০৪। মেসের বাজার তদারকিতে সহায়তা করেন।"
            )
        )

        val sampleBazar = listOf(
            BazarExpenseItem(
                id = "bz_1",
                monthKey = currentKey,
                day = 1,
                category = BazarCategory.RICE,
                description = "মিনিকেট চাউল (প্রতি বস্তা ৫০ কেজি)",
                riceBags = 3.0,
                amount = 10800.0
            ),
            BazarExpenseItem(
                id = "bz_2",
                monthKey = currentKey,
                day = 2,
                category = BazarCategory.FIREWOOD,
                description = "শুকনো লাকড়ি ও গ্যাস সিলিন্ডার",
                amount = 2600.0
            ),
            BazarExpenseItem(
                id = "bz_3",
                monthKey = currentKey,
                day = 4,
                category = BazarCategory.OIL_SPICES,
                description = "সয়াবিন তেল, পেঁয়াজ, রসুন, হলুদ ও মসলা",
                amount = 3450.0
            ),
            BazarExpenseItem(
                id = "bz_4",
                monthKey = currentKey,
                day = 7,
                category = BazarCategory.OTHER,
                description = "কাঁচাবাজার, মাছ, মাংস ও পরিষ্কার-পরিচ্ছন্নতা সামগ্রী",
                amount = 6850.0
            )
        )

        val sampleStocks = listOf(
            BazarStockItem(
                id = "stk_rice",
                name = "চাল",
                unit = "কেজি",
                startingQuantity = 20.0,
                purchasedQuantity = 150.0,
                consumedQuantity = 118.0,
                actualRemainingQuantity = 54.0 // +২ কেজি উদ্বৃত্ত
            ),
            BazarStockItem(
                id = "stk_potato",
                name = "আলু",
                unit = "কেজি",
                startingQuantity = 8.0,
                purchasedQuantity = 30.0,
                consumedQuantity = 26.0,
                actualRemainingQuantity = 12.0 // সঠিক মিল
            ),
            BazarStockItem(
                id = "stk_oil",
                name = "তেল",
                unit = "লিটার",
                startingQuantity = 5.0,
                purchasedQuantity = 15.0,
                consumedQuantity = 13.0,
                actualRemainingQuantity = 6.0 // -১ লিটার ঘাটতি
            ),
            BazarStockItem(
                id = "stk_onion",
                name = "পেঁয়াজ",
                unit = "কেজি",
                startingQuantity = 4.0,
                purchasedQuantity = 20.0,
                consumedQuantity = 16.0,
                actualRemainingQuantity = 8.0 // সঠিক মিল
            )
        )

        val sampleCookingLogs = listOf(
            DailyCookingRecord(
                id = "cook_1",
                monthKey = currentKey,
                day = 4,
                session = CookingSession.LUNCH,
                dishes = listOf(
                    CookedDishEntry(id = "cd_1", name = "ভাত", quantity = "১২ কেজি চালের"),
                    CookedDishEntry(id = "cd_2", name = "মুরগির মাংস", quantity = "৬ কেজি"),
                    CookedDishEntry(id = "cd_3", name = "মসুর ডাল", quantity = "২ কেজি")
                ),
                ingredients = listOf(
                    CookingIngredientEntry(id = "ci_1", name = "চাল", quantity = "১২ কেজি"),
                    CookingIngredientEntry(id = "ci_2", name = "সয়াবিন তেল", quantity = "১.৫ লিটার"),
                    CookingIngredientEntry(id = "ci_3", name = "পেঁয়াজ ও রসুন", quantity = "২ কেজি"),
                    CookingIngredientEntry(id = "ci_4", name = "হলুদ, মরিচ ও মসলা", quantity = "২৫০ গ্রাম")
                ),
                notes = "দুপুরের মিলে ৪২ জন সদস্যের জন্য রান্না"
            ),
            DailyCookingRecord(
                id = "cook_2",
                monthKey = currentKey,
                day = 7,
                session = CookingSession.DINNER,
                dishes = listOf(
                    CookedDishEntry(id = "cd_4", name = "ভাত", quantity = "১০ কেজি চালের"),
                    CookedDishEntry(id = "cd_5", name = "রুই মাছের তরকারি", quantity = "৫.৫ কেজি"),
                    CookedDishEntry(id = "cd_6", name = "আলু ভর্তা", quantity = "৩ কেজি")
                ),
                ingredients = listOf(
                    CookingIngredientEntry(id = "ci_5", name = "চাল", quantity = "১০ কেজি"),
                    CookingIngredientEntry(id = "ci_6", name = "আলু", quantity = "৪.৫ কেজি"),
                    CookingIngredientEntry(id = "ci_7", name = "তেল", quantity = "১.২ লিটার"),
                    CookingIngredientEntry(id = "ci_8", name = "পেঁয়াজ ও কাঁচা মরিচ", quantity = "১.৫ কেজি")
                ),
                notes = "রাতের খাবার"
            )
        )

        return MessAppStateData(
            admins = admins,
            members = members,
            monthlyRates = sampleRates,
            bazarExpenses = sampleBazar,
            monthlyBazarBudgets = mapOf(currentKey to 25000.0),
            monthlyBazarStocks = mapOf(currentKey to sampleStocks),
            dailyCookingLogs = sampleCookingLogs,
            activeAdminId = null,
            isDarkTheme = false
        )
    }
}
