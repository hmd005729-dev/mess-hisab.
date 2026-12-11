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
                email = "rafi.admin@mess.bd",
                pin = "1234",
                roleLabel = "প্রধান ম্যানেজার"
            ),
            AdminAccount(
                id = "admin_2",
                name = "তানভীর হাসান",
                email = "tanvir.admin@mess.bd",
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
                val m = if ((day + patternSeed) % 5 == 0) MealStatus.ABSENT else MealStatus.PRESENT
                val l = if ((day + patternSeed) % 7 == 0) MealStatus.ABSENT else MealStatus.PRESENT
                val d = if ((day + patternSeed) % 4 == 0) MealStatus.ABSENT else MealStatus.PRESENT
                map[day.toString()] = DayMealRecord(
                    morning = MealCell(status = m, isLocked = true),
                    lunch = MealCell(status = l, isLocked = true),
                    dinner = MealCell(status = d, isLocked = true)
                )
            }
            return map
        }

        val members = listOf(
            MessMember(
                id = "m_1",
                name = "মোঃ সাকিবুল ইসলাম",
                fatherName = "মোঃ রফিকুল ইসলাম",
                personalPhone = "০১৭১২-৩৪৫৬৭৮",
                familyPhone = "০১৮১১-৯৮৭৬৫৪",
                depositsByMonth = mapOf(currentKey to 2500.0, prevKey to 4100.0),
                defaultDeposit = 2500.0,
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 1, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 2, daysFilled = 28)
                ),
                adminNotes = "রুম নং: ৩০২ (উত্তর ব্লক)। চাকরির পাশাপাশি সন্ধ্যাকালীন কোর্স করেন।"
            ),
            MessMember(
                id = "m_2",
                name = "মোঃ সাকিবুল ইসলাম",
                fatherName = "মোঃ আবদুল করিম",
                personalPhone = "০১৯২২-৪৫৬৭৮৯",
                familyPhone = "০১৭১৫-১১২২৩৩",
                depositsByMonth = mapOf(currentKey to 1800.0, prevKey to 3900.0),
                defaultDeposit = 1800.0,
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 3, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 1, daysFilled = 27)
                ),
                adminNotes = "রুম নং: ১০৫। সকালের নাশতা মাঝে মাঝে অফ থাকে।"
            ),
            MessMember(
                id = "m_3",
                name = "তানজিমুল হক",
                fatherName = "মোঃ শামসুল হক",
                personalPhone = "০১৬৭৭-৮৮৯৯০০",
                familyPhone = "০১৭১৮-৩৩৪৪৫৫",
                depositsByMonth = mapOf(currentKey to 3200.0, prevKey to 4500.0),
                defaultDeposit = 3200.0,
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 0, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 4, daysFilled = 29)
                ),
                adminNotes = "রুম নং: ২০১। অগ্রিম জমা রাখা থাকে প্রতি মাসের শুরুতে।"
            ),
            MessMember(
                id = "m_4",
                name = "নাহিদুল ইসলাম",
                fatherName = "মোঃ জহিরুল ইসলাম",
                personalPhone = "০১৫৫৫-৬৬৭৭৮৮",
                familyPhone = "০১৮১২-৪৪৫৫৬৬",
                depositsByMonth = mapOf(currentKey to 1200.0, prevKey to 3800.0),
                defaultDeposit = 1200.0,
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 2, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 3, daysFilled = 26)
                ),
                adminNotes = "রুম নং: ৪০১। বাড়িতে গেলে আগেই মিল অফ জানান।"
            ),
            MessMember(
                id = "m_5",
                name = "মেহেদী হাসান",
                fatherName = "আবুল কালাম আজাদ",
                personalPhone = "০১৭৯৯-১১২০২২",
                familyPhone = "০১৯১১-৯৯৮৮৭৭",
                depositsByMonth = mapOf(currentKey to 3000.0, prevKey to 4300.0),
                defaultDeposit = 3000.0,
                mealsByMonth = mapOf(
                    currentKey to buildMeals(patternSeed = 4, daysFilled = 10),
                    prevKey to buildMeals(patternSeed = 0, daysFilled = 30)
                ),
                adminNotes = "রুম নং: ২০৪। মেসের বাজার তদারকিতে সহায়তা করেন।"
            )
        )

        return MessAppStateData(
            admins = admins,
            members = members,
            monthlyRates = sampleRates,
            activeAdminId = null,
            isDarkTheme = false
        )
    }
}
