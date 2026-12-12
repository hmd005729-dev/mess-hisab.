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

enum class MealSlot {
    MORNING,
    LUNCH,
    DINNER
}

@JsonClass(generateAdapter = true)
data class MealCell(
    val quantity: Int? = null, // null = unmarked (-), 0, 1, 2, 3... = recorded portions
    val isLocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DayMealRecord(
    val morning: MealCell = MealCell(),
    val lunch: MealCell = MealCell(),
    val dinner: MealCell = MealCell()
) {
    val totalPortions: Int
        get() = (morning.quantity ?: 0) + (lunch.quantity ?: 0) + (dinner.quantity ?: 0)
}

@JsonClass(generateAdapter = true)
data class MonthlyRates(
    val morningRate: Double = 30.0,
    val lunchRate: Double = 65.0,
    val dinnerRate: Double = 60.0
)

enum class PaymentLockStatus {
    UNPAID,
    PAID
}

@JsonClass(generateAdapter = true)
data class PaymentRecord(
    val status: PaymentLockStatus = PaymentLockStatus.UNPAID,
    val isLocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class MemberCustomCharge(
    val id: String,
    val name: String,
    val amount: Double,
    val isAddition: Boolean = true // true = Add (+), false = Subtract (-)
)

enum class BazarCategory(val bengaliLabel: String) {
    FIREWOOD("লাকড়ি"),
    RICE("চাউল"),
    OIL_SPICES("তেল ও মসলা"),
    OTHER("অন্যান্য")
}

@JsonClass(generateAdapter = true)
data class BazarExpenseItem(
    val id: String,
    val monthKey: String,
    val day: Int,
    val category: BazarCategory,
    val description: String,
    val riceBags: Double = 0.0,
    val amount: Double
)

@JsonClass(generateAdapter = true)
data class BazarStockItem(
    val id: String,
    val name: String,
    val unit: String = "কেজি",
    val startingQuantity: Double = 0.0,
    val purchasedQuantity: Double = 0.0,
    val consumedQuantity: Double = 0.0,
    val actualRemainingQuantity: Double? = null
) {
    val totalAvailable: Double
        get() = startingQuantity + purchasedQuantity

    val expectedRemaining: Double
        get() = totalAvailable - consumedQuantity

    // positive = surplus (উদ্বৃত্ত), negative = shortage (ঘাটতি)
    val surplusOrShortage: Double?
        get() = actualRemainingQuantity?.let { it - expectedRemaining }
}

enum class CookingSession(val bengaliLabel: String) {
    ALL_DAY("সারাদিন"),
    MORNING("সকাল"),
    LUNCH("দুপুর"),
    DINNER("রাত")
}

@JsonClass(generateAdapter = true)
data class CookedDishEntry(
    val id: String,
    val name: String,
    val quantity: String = ""
)

@JsonClass(generateAdapter = true)
data class CookingIngredientEntry(
    val id: String,
    val name: String,
    val quantity: String = ""
)

@JsonClass(generateAdapter = true)
data class DailyCookingRecord(
    val id: String,
    val monthKey: String,
    val day: Int,
    val session: CookingSession = CookingSession.ALL_DAY,
    val dishes: List<CookedDishEntry> = emptyList(),
    val ingredients: List<CookingIngredientEntry> = emptyList(),
    val notes: String = ""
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

enum class MemberStatus(val bengaliLabel: String) {
    ACTIVE("বর্তমান"),
    NEW("নতুন যুক্ত"),
    DEPARTED("চলে গিয়েছে")
}

@JsonClass(generateAdapter = true)
data class MessMember(
    val id: String,
    val name: String,
    val englishName: String = "",
    val fatherName: String,
    val englishFatherName: String = "",
    val personalPhone: String,
    val familyPhone: String,
    val whatsappImoPhone: String = "",
    val messengerId: String = "",
    val address: String = "",
    val memberStatus: MemberStatus = MemberStatus.ACTIVE,
    val depositsByMonth: Map<String, Double> = emptyMap(),
    val defaultDeposit: Double = 0.0,
    val depositDeductedByMonth: Map<String, Boolean> = emptyMap(),
    val paidAmountByMonth: Map<String, Double> = emptyMap(),
    val previousDueByMonth: Map<String, Double> = emptyMap(),
    val defaultPreviousDue: Double = 0.0,
    val manualNewDueByMonth: Map<String, Double> = emptyMap(),
    val customChargesByMonth: Map<String, List<MemberCustomCharge>> = emptyMap(),
    val paymentByMonth: Map<String, PaymentRecord> = emptyMap(),
    val mealsByMonth: Map<String, Map<String, DayMealRecord>> = emptyMap(),
    val entryLockedByMonth: Map<String, Boolean> = emptyMap(),
    val documents: List<MemberDocumentItem> = emptyList(),
    val adminNotes: String = ""
)

const val DEFAULT_APP_SHARE_URL = "https://ais-pre-bmxrqci4qsobpou4glf2ak-696058050336.asia-southeast1.run.app"

@JsonClass(generateAdapter = true)
data class MessAppStateData(
    val admins: List<AdminAccount>,
    val members: List<MessMember>,
    val monthlyRates: Map<String, MonthlyRates>,
    val bazarExpenses: List<BazarExpenseItem> = emptyList(),
    val monthlyBazarBudgets: Map<String, Double> = emptyMap(),
    val monthlyBazarStocks: Map<String, List<BazarStockItem>> = emptyMap(),
    val dailyCookingLogs: List<DailyCookingRecord> = emptyList(),
    val appShareUrl: String = DEFAULT_APP_SHARE_URL,
    val activeAdminId: String? = null,
    val isDarkTheme: Boolean = false
)

data class BazarBudgetComparison(
    val budget: Double,
    val actualExpense: Double,
    val difference: Double, // positive = surplus, negative = shortfall
    val isSurplus: Boolean
)

data class A4GrandTotalSummary(
    val mealBillTotal: Double,     // Meal Bill (including custom adjustments if any)
    val previousDue: Double,       // Previous Due (আগের বাকি)
    val grandPayableTotal: Double  // Single combined total: Meal Bill + Previous Due
)

data class MonthlySummary(
    val morningCount: Int,
    val lunchCount: Int,
    val dinnerCount: Int,
    val morningRate: Double,
    val lunchRate: Double,
    val dinnerRate: Double,
    val morningTotal: Double,
    val lunchTotal: Double,
    val dinnerTotal: Double,
    val totalMeals: Int,
    val mealBill: Double,
    val customCharges: List<MemberCustomCharge>,
    val customNetTotal: Double,
    val totalBill: Double,
    val deposit: Double,
    val isDepositDeducted: Boolean,
    val previousDue: Double,
    val isPreviousDueAutoRolledOver: Boolean,
    val totalPayable: Double, // totalBill + previousDue
    val paidAmount: Double,
    val unpaidAmount: Double,
    val newDue: Double,
    val isNewDueOverridden: Boolean,
    val totalBalanceDue: Double, // unpaidAmount (or overridden)
    val paymentStatus: PaymentLockStatus,
    val isPaymentLocked: Boolean
)
