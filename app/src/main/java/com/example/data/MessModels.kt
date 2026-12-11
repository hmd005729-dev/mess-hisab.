package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AdminAccount(
    val id: String,
    val name: String,
    val email: String,
    val pin: String,
    val roleLabel: String
)

enum class MealStatus {
    UNMARKED,
    PRESENT,
    ABSENT
}

enum class MealSlot {
    MORNING,
    LUNCH,
    DINNER
}

@JsonClass(generateAdapter = true)
data class MealCell(
    val status: MealStatus = MealStatus.UNMARKED,
    val isLocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DayMealRecord(
    val morning: MealCell = MealCell(),
    val lunch: MealCell = MealCell(),
    val dinner: MealCell = MealCell()
) {
    val totalPresentCount: Int
        get() = listOf(morning, lunch, dinner).count { it.status == MealStatus.PRESENT }
}

@JsonClass(generateAdapter = true)
data class MonthlyRates(
    val morningRate: Double = 30.0,
    val lunchRate: Double = 65.0,
    val dinnerRate: Double = 60.0
)

@JsonClass(generateAdapter = true)
data class MemberDocumentItem(
    val id: String,
    val title: String,
    val category: String, // "NID", "CV", "OTHER"
    val fileName: String,
    val localPath: String,
    val isImage: Boolean,
    val addedAt: Long
)

@JsonClass(generateAdapter = true)
data class MessMember(
    val id: String,
    val name: String,
    val fatherName: String,
    val personalPhone: String,
    val familyPhone: String,
    val depositsByMonth: Map<String, Double> = emptyMap(),
    val defaultDeposit: Double = 0.0,
    val mealsByMonth: Map<String, Map<String, DayMealRecord>> = emptyMap(),
    val documents: List<MemberDocumentItem> = emptyList(),
    val adminNotes: String = ""
)

@JsonClass(generateAdapter = true)
data class MessAppStateData(
    val admins: List<AdminAccount>,
    val members: List<MessMember>,
    val monthlyRates: Map<String, MonthlyRates>,
    val activeAdminId: String? = null,
    val isDarkTheme: Boolean = false
)

data class MonthlySummary(
    val morningCount: Int,
    val lunchCount: Int,
    val dinnerCount: Int,
    val totalMeals: Int,
    val totalBill: Double,
    val deposit: Double,
    val dueAmount: Double // positive = due (বাকি), negative = advance (অগ্রিম)
)
