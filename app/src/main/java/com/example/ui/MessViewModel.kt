package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAccount
import com.example.data.BazarCategory
import com.example.data.BazarExpenseItem
import com.example.data.BazarStockItem
import com.example.data.CookedDishEntry
import com.example.data.CookingIngredientEntry
import com.example.data.CookingSession
import com.example.data.DailyCookingRecord
import com.example.data.DayMealRecord
import com.example.data.MealCell
import com.example.data.MealSlot
import com.example.data.MemberCustomCharge
import com.example.data.MessAppStateData
import com.example.data.MessBillHelper
import com.example.data.MessMember
import com.example.data.MessRepository
import com.example.data.MemberStatus
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
import com.example.data.PaymentLockStatus
import com.example.data.PaymentRecord
import com.example.data.SampleMessData
import com.example.util.BengaliFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

enum class MainAreaTab {
    MEMBERS,
    BAZAR_LEDGER
}

enum class MemberDirectoryFilter(val bengaliLabel: String) {
    ACTIVE("বর্তমান"),
    NEW_JOINERS("নতুন যুক্ত"),
    DEPARTED("চলে গিয়েছে"),
    ALL("সবাই")
}

data class CarryForwardMatch(
    val memberId: String,
    val memberDisplayName: String,
    val amount: Double
)

data class MessUiState(
    val isLoading: Boolean = true,
    val appData: MessAppStateData = SampleMessData.defaultState(),
    val searchQuery: String = "",
    val selectedMemberId: String? = null,
    val activeAdminTab: MainAreaTab = MainAreaTab.MEMBERS,
    val memberDirectoryFilter: MemberDirectoryFilter = MemberDirectoryFilter.ACTIVE,
    val isA4PrintPreviewOpen: Boolean = false,
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR).coerceIn(2024, 2028),
    val selectedMonthZeroBased: Int = Calendar.getInstance().get(Calendar.MONTH),
    val isSheetMasterUnlocked: Boolean = false,
    val unlockedRowDays: Set<Int> = emptySet(),
    val isPrivateDocsExpanded: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeAdmin: AdminAccount?
        get() = appData.admins.firstOrNull { it.id == appData.activeAdminId }

    val isAdmin: Boolean
        get() = activeAdmin != null

    val selectedMember: MessMember?
        get() = appData.members.firstOrNull { it.id == selectedMemberId }

    val currentMonthKey: String
        get() = BengaliFormatters.monthYearKey(selectedYear, selectedMonthZeroBased)

    val currentRates: MonthlyRates
        get() = appData.monthlyRates[currentMonthKey] ?: MonthlyRates()

    val daysInSelectedMonth: Int
        get() = BengaliFormatters.daysInMonth(selectedYear, selectedMonthZeroBased)

    val currentMonthBazarExpenses: List<BazarExpenseItem>
        get() = appData.bazarExpenses
            .filter { it.monthKey == currentMonthKey }
            .sortedBy { it.day }

    val currentMonthBazarBudget: Double
        get() = appData.monthlyBazarBudgets[currentMonthKey] ?: 0.0

    val currentMonthBazarStocks: List<BazarStockItem>
        get() = appData.monthlyBazarStocks[currentMonthKey] ?: MessBillHelper.defaultBazarStockItems()

    val currentMonthCookingLogs: List<DailyCookingRecord>
        get() = appData.dailyCookingLogs
            .filter { it.monthKey == currentMonthKey }
            .sortedWith(compareBy<DailyCookingRecord> { it.day }.thenBy { it.session.ordinal })

    val searchMatches: List<MessMember>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return emptyList()
            return appData.members.filter { member ->
                val bnFields = if (isAdmin) {
                    listOf(member.name, member.fatherName, member.personalPhone)
                } else {
                    listOf(member.name, member.personalPhone)
                }
                val enFields = if (isAdmin) {
                    listOf(member.englishName, member.englishFatherName)
                } else {
                    listOf(member.englishName)
                }
                BengaliFormatters.matchesBilingualQuery(
                    bengaliFields = bnFields,
                    englishFields = enFields,
                    rawQuery = q
                )
            }
        }
}

class MessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MessRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(MessUiState())
    val uiState: StateFlow<MessUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.stateFlow.first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    appData = loaded
                )
            }
        }
    }

    private fun updateAndPersist(transform: (MessAppStateData) -> MessAppStateData) {
        var updatedData: MessAppStateData? = null
        _uiState.update { current ->
            val next = transform(current.appData)
            updatedData = next
            current.copy(appData = next)
        }
        updatedData?.let { data ->
            viewModelScope.launch {
                repository.saveState(data)
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun toggleDarkTheme() {
        updateAndPersist { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun updateAppShareUrl(rawUrl: String) {
        if (!_uiState.value.isAdmin) return
        val cleanUrl = rawUrl.trim().ifBlank { com.example.data.DEFAULT_APP_SHARE_URL }
        val normalizedUrl = if (
            cleanUrl.startsWith("http://", ignoreCase = true) ||
            cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            cleanUrl
        } else {
            "https://$cleanUrl"
        }
        updateAndPersist { it.copy(appShareUrl = normalizedUrl) }
        showMessage("অ্যাপ শেয়ার লিংক ও QR কোড আপডেট করা হয়েছে")
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectAdminTab(tab: MainAreaTab) {
        if (tab == MainAreaTab.BAZAR_LEDGER && !_uiState.value.isAdmin) {
            showMessage("মাসিক বাজারের হিসাব দেখতে অ্যাডমিন লগইন প্রয়োজন")
            return
        }
        _uiState.update { it.copy(activeAdminTab = tab) }
    }

    fun setMemberDirectoryFilter(filter: MemberDirectoryFilter) {
        _uiState.update { it.copy(memberDirectoryFilter = filter) }
    }

    fun setMemberStatus(memberId: String, status: MemberStatus) {
        if (!_uiState.value.isAdmin) return
        var targetName = ""
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        targetName = member.name
                        member.copy(memberStatus = status)
                    }
                }
            )
        }
        if (targetName.isNotBlank()) {
            showMessage("$targetName-কে '${status.bengaliLabel}' তালিকায় রাখা হয়েছে")
        }
    }

    fun selectMember(memberId: String?) {
        _uiState.update {
            it.copy(
                selectedMemberId = memberId,
                searchQuery = "",
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet(),
                isPrivateDocsExpanded = false,
                isA4PrintPreviewOpen = false
            )
        }
    }

    fun setA4PrintPreviewOpen(open: Boolean) {
        _uiState.update { it.copy(isA4PrintPreviewOpen = open) }
    }

    fun selectYear(year: Int) {
        _uiState.update {
            it.copy(
                selectedYear = year,
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet()
            )
        }
    }

    fun selectMonth(monthZeroBased: Int) {
        _uiState.update {
            it.copy(
                selectedMonthZeroBased = monthZeroBased.coerceIn(0, 11),
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet()
            )
        }
    }

    fun loginAdminWithGmailAndPin(gmail: String, pin: String): Boolean {
        val cleanGmail = gmail.trim()
        val cleanPin = BengaliFormatters.toEnglishDigits(pin).trim()
        if (!cleanGmail.endsWith("@gmail.com", ignoreCase = true)) {
            return false
        }
        val matched = _uiState.value.appData.admins.firstOrNull { admin ->
            admin.email.equals(cleanGmail, ignoreCase = true) && admin.pin == cleanPin
        }
        return if (matched != null) {
            updateAndPersist { it.copy(activeAdminId = matched.id) }
            showMessage("স্বাগতম, ${matched.name} (${matched.roleLabel})")
            true
        } else {
            false
        }
    }

    fun switchAdminAccount(adminId: String) {
        val target = _uiState.value.appData.admins.firstOrNull { it.id == adminId } ?: return
        updateAndPersist { it.copy(activeAdminId = target.id) }
        showMessage("অ্যাডমিন পরিবর্তন: ${target.name}")
    }

    fun updateAdminAccount(adminId: String, name: String, email: String, newPin: String): Boolean {
        if (!_uiState.value.isAdmin) return false
        val cleanPin = BengaliFormatters.toEnglishDigits(newPin).trim()
        val cleanEmail = email.trim()
        if (name.isBlank() || !cleanEmail.endsWith("@gmail.com", ignoreCase = true) || cleanPin.length < 4) {
            return false
        }
        updateAndPersist { state ->
            state.copy(
                admins = state.admins.map { admin ->
                    if (admin.id == adminId) {
                        admin.copy(name = name.trim(), email = cleanEmail, pin = cleanPin)
                    } else admin
                }
            )
        }
        showMessage("অ্যাডমিনের তথ্য হালনাগাদ হয়েছে")
        return true
    }

    fun logoutAdmin() {
        updateAndPersist { it.copy(activeAdminId = null) }
        _uiState.update {
            it.copy(
                activeAdminTab = MainAreaTab.MEMBERS,
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet(),
                isPrivateDocsExpanded = false,
                snackbarMessage = "অ্যাডমিন লগআউট সম্পন্ন হয়েছে"
            )
        }
    }

    fun toggleMasterSheetUnlock() {
        if (!_uiState.value.isAdmin) {
            showMessage("শুধুমাত্র অ্যাডমিনরা লক খুলতে পারবেন")
            return
        }
        _uiState.update { state ->
            val next = !state.isSheetMasterUnlocked
            state.copy(
                isSheetMasterUnlocked = next,
                unlockedRowDays = if (!next) emptySet() else state.unlockedRowDays,
                snackbarMessage = if (next) {
                    "শিট আনলক করা হয়েছে — পরিমাণ পরিবর্তন করলে আবার স্বয়ংক্রিয়ভাবে লক হবে"
                } else {
                    "শিট পুনরায় লক করা হয়েছে"
                }
            )
        }
    }

    fun toggleRowUnlock(day: Int) {
        if (!_uiState.value.isAdmin) {
            showMessage("শুধুমাত্র অ্যাডমিনরা লক খুলতে পারবেন")
            return
        }
        _uiState.update { state ->
            val updated = state.unlockedRowDays.toMutableSet()
            if (updated.contains(day)) updated.remove(day) else updated.add(day)
            state.copy(unlockedRowDays = updated)
        }
    }

    fun setMealCellQuantity(memberId: String, day: Int, slot: MealSlot, quantity: Int?) {
        val state = _uiState.value
        if (!state.isAdmin) {
            showMessage("মিল পরিবর্তন করতে অ্যাডমিন হিসেবে লগইন করুন")
            return
        }
        val monthKey = state.currentMonthKey
        val sanitizedQty = quantity?.coerceIn(0, 20)
        val shouldLock = sanitizedQty != null

        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) return@map member
                    val monthMap = member.mealsByMonth[monthKey].orEmpty().toMutableMap()
                    val existingDay = monthMap[day.toString()] ?: DayMealRecord()
                    val updatedCell = MealCell(quantity = sanitizedQty, isLocked = shouldLock)
                    val updatedDay = when (slot) {
                        MealSlot.MORNING -> existingDay.copy(morning = updatedCell)
                        MealSlot.LUNCH -> existingDay.copy(lunch = updatedCell)
                        MealSlot.DINNER -> existingDay.copy(dinner = updatedCell)
                    }
                    monthMap[day.toString()] = updatedDay
                    val allMonths = member.mealsByMonth.toMutableMap()
                    allMonths[monthKey] = monthMap
                    member.copy(mealsByMonth = allMonths)
                }
            )
        }
        if (shouldLock) {
            _uiState.update { current ->
                current.copy(unlockedRowDays = current.unlockedRowDays - day)
            }
        }
    }

    fun updateMonthlyRates(morningRate: Double, lunchRate: Double, dinnerRate: Double) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            val updatedRates = appData.monthlyRates.toMutableMap()
            updatedRates[monthKey] = MonthlyRates(
                morningRate = morningRate.coerceAtLeast(0.0),
                lunchRate = lunchRate.coerceAtLeast(0.0),
                dinnerRate = dinnerRate.coerceAtLeast(0.0)
            )
            appData.copy(monthlyRates = updatedRates)
        }
        showMessage("মিল রেট সংরক্ষণ করা হয়েছে")
    }

    fun updateFinancialFields(
        memberId: String,
        newDeposit: Double,
        newPreviousDue: Double?,
        manualNewDue: Double?
    ) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedDeposits = member.depositsByMonth.toMutableMap()
                        updatedDeposits[monthKey] = newDeposit.coerceAtLeast(0.0)

                        val updatedPrevDue = member.previousDueByMonth.toMutableMap()
                        if (newPreviousDue != null) {
                            updatedPrevDue[monthKey] = newPreviousDue.coerceAtLeast(0.0)
                        } else {
                            updatedPrevDue.remove(monthKey)
                        }

                        val updatedManualNewDue = member.manualNewDueByMonth.toMutableMap()
                        if (manualNewDue != null) {
                            updatedManualNewDue[monthKey] = manualNewDue
                        } else {
                            updatedManualNewDue.remove(monthKey)
                        }
                        member.copy(
                            depositsByMonth = updatedDeposits,
                            previousDueByMonth = updatedPrevDue,
                            manualNewDueByMonth = updatedManualNewDue
                        )
                    }
                }
            )
        }
        showMessage("জমা ও আগের বাকি হালনাগাদ হয়েছে")
    }

    fun setDepositDeducted(memberId: String, deducted: Boolean) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedDeductMap = member.depositDeductedByMonth.toMutableMap()
                        updatedDeductMap[monthKey] = deducted
                        val updatedManual = member.manualNewDueByMonth.toMutableMap()
                        updatedManual.remove(monthKey)
                        member.copy(
                            depositDeductedByMonth = updatedDeductMap,
                            manualNewDueByMonth = updatedManual
                        )
                    }
                }
            )
        }
        showMessage(
            if (deducted) "জমা বিল থেকে বিয়োগ করা হয়েছে"
            else "জমা পুনরায় আলাদা রাখা হয়েছে"
        )
    }

    fun updateMemberWhatsAppImoPhone(memberId: String, whatsappImoPhone: String) {
        if (!_uiState.value.isAdmin) return
        val formatted = BengaliFormatters.toBengaliDigits(whatsappImoPhone.trim())
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else member.copy(whatsappImoPhone = formatted)
                }
            )
        }
        showMessage("WhatsApp / Imo নম্বর সংরক্ষণ করা হয়েছে")
    }

    fun updateMemberMessengerId(memberId: String, messengerId: String) {
        if (!_uiState.value.isAdmin) return
        val cleanId = messengerId.trim()
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else member.copy(messengerId = cleanId)
                }
            )
        }
        showMessage("Messenger আইডি সংরক্ষণ করা হয়েছে")
    }

    fun lockEntryPageAfterSave(memberId: String) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedLocks = member.entryLockedByMonth.toMutableMap()
                        updatedLocks[monthKey] = true
                        member.copy(entryLockedByMonth = updatedLocks)
                    }
                }
            )
        }
        _uiState.update {
            it.copy(
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet(),
                snackbarMessage = "OK — সকল তথ্য সংরক্ষণ ও পেজটি লক (🔒) করা হয়েছে"
            )
        }
    }

    fun unlockEntryPageWithPin(memberId: String, enteredPin: String): Boolean {
        val state = _uiState.value
        val activeAdmin = state.activeAdmin ?: return false
        val cleanPin = BengaliFormatters.toEnglishDigits(enteredPin).trim()
        val pinMatches = state.appData.admins.any { it.pin == cleanPin } || activeAdmin.pin == cleanPin
        if (!pinMatches) return false

        val monthKey = state.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedLocks = member.entryLockedByMonth.toMutableMap()
                        updatedLocks[monthKey] = false
                        member.copy(entryLockedByMonth = updatedLocks)
                    }
                }
            )
        }
        showMessage("পেজ আনলক করা হয়েছে — এখন সকল তথ্য সম্পাদনা করতে পারবেন")
        return true
    }

    fun addCustomCharge(
        memberId: String,
        name: String,
        amount: Double,
        isAddition: Boolean
    ) {
        if (!_uiState.value.isAdmin) return
        val cleanName = name.trim()
        if (cleanName.isEmpty() || amount <= 0.0) return
        val monthKey = _uiState.value.currentMonthKey
        val newCharge = MemberCustomCharge(
            id = "cc_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            amount = amount,
            isAddition = isAddition
        )
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedMap = member.customChargesByMonth.toMutableMap()
                        val existingList = updatedMap[monthKey].orEmpty()
                        updatedMap[monthKey] = existingList + newCharge
                        member.copy(customChargesByMonth = updatedMap)
                    }
                }
            )
        }
        showMessage("অন্যান্য খরচ যোগ করা হয়েছে")
    }

    fun setCustomChargeSign(memberId: String, chargeId: String, isAddition: Boolean) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedMap = member.customChargesByMonth.toMutableMap()
                        val list = updatedMap[monthKey].orEmpty().map { item ->
                            if (item.id == chargeId) item.copy(isAddition = isAddition) else item
                        }
                        updatedMap[monthKey] = list
                        member.copy(customChargesByMonth = updatedMap)
                    }
                }
            )
        }
    }

    fun deleteCustomCharge(memberId: String, chargeId: String) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedMap = member.customChargesByMonth.toMutableMap()
                        updatedMap[monthKey] = updatedMap[monthKey].orEmpty().filterNot { it.id == chargeId }
                        member.copy(customChargesByMonth = updatedMap)
                    }
                }
            )
        }
        showMessage("অন্যান্য খরচ মুছে ফেলা হয়েছে")
    }

    fun carryForwardFromPreviousMonth(): Int {
        val state = _uiState.value
        if (!state.isAdmin) return 0
        val currentKey = state.currentMonthKey
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, state.selectedYear)
            set(Calendar.MONTH, state.selectedMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        val prevKey = BengaliFormatters.monthYearKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH)
        )
        val prevRates = state.appData.monthlyRates[prevKey] ?: MonthlyRates()

        var updatedCount = 0
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    val prevSummary = computeMonthlySummary(member, prevKey, prevRates)
                    val carriedDue = prevSummary.totalBalanceDue.coerceAtLeast(0.0)
                    val updatedPrevDue = member.previousDueByMonth.toMutableMap()
                    updatedPrevDue[currentKey] = carriedDue
                    updatedCount++
                    member.copy(previousDueByMonth = updatedPrevDue)
                }
            )
        }
        val prevMonthName = BengaliFormatters.bengaliMonths[cal.get(Calendar.MONTH)]
        showMessage("$prevMonthName মাস থেকে ${BengaliFormatters.toBengaliNumber(updatedCount)} জন সদস্যের আগের বাকি আনা হয়েছে")
        return updatedCount
    }

    fun previewPastedPreviousBill(pastedText: String): List<CarryForwardMatch> =
        MessBillHelper.parsePastedPreviousBill(pastedText, _uiState.value.appData.members)

    fun applyPastedPreviousBill(pastedText: String): Int {
        if (!_uiState.value.isAdmin) return 0
        val matches = previewPastedPreviousBill(pastedText)
        if (matches.isEmpty()) return 0
        val monthKey = _uiState.value.currentMonthKey
        val byMemberId = matches.associateBy { it.memberId }

        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    val found = byMemberId[member.id] ?: return@map member
                    val updatedPrevDue = member.previousDueByMonth.toMutableMap()
                    updatedPrevDue[monthKey] = found.amount
                    member.copy(previousDueByMonth = updatedPrevDue)
                }
            )
        }
        showMessage("${BengaliFormatters.toBengaliNumber(matches.size)} জন সদস্যের আগের বাকি পেস্ট থেকে আপডেট হয়েছে")
        return matches.size
    }

    fun recordPaymentAmount(
        memberId: String,
        totalCashPaid: Double,
        lockAfterSave: Boolean
    ) {
        if (!_uiState.value.isAdmin) {
            showMessage("পেমেন্ট স্ট্যাটাস পরিবর্তন করতে অ্যাডমিন লগইন প্রয়োজন")
            return
        }
        val state = _uiState.value
        val monthKey = state.currentMonthKey
        val rates = state.currentRates
        val allRates = state.appData.monthlyRates
        val cleanCashPaid = totalCashPaid.coerceAtLeast(0.0)
        var statusLabel = "বকেয়া"

        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val summary = MessBillHelper.computeMonthlySummary(member, monthKey, rates, allRates)
                        val deductedDeposit = if (summary.isDepositDeducted) summary.deposit else 0.0
                        val totalEffectivePaid = cleanCashPaid + deductedDeposit
                        val isFullyCovered = if (summary.totalPayable <= 0.01) {
                            cleanCashPaid >= 0.0
                        } else {
                            totalEffectivePaid >= summary.totalPayable - 0.01
                        }
                        val status = if (isFullyCovered) PaymentLockStatus.PAID else PaymentLockStatus.UNPAID
                        statusLabel = if (status == PaymentLockStatus.PAID) "পেইড" else "আংশিক পেইড"

                        val updatedPaid = member.paidAmountByMonth.toMutableMap()
                        updatedPaid[monthKey] = cleanCashPaid

                        val updatedPayments = member.paymentByMonth.toMutableMap()
                        updatedPayments[monthKey] = PaymentRecord(
                            status = status,
                            isLocked = lockAfterSave
                        )

                        member.copy(
                            paidAmountByMonth = updatedPaid,
                            paymentByMonth = updatedPayments
                        )
                    }
                }
            )
        }
        val lockSuffix = if (lockAfterSave) " ও লক (🔒) করা হয়েছে" else " সংরক্ষণ করা হয়েছে"
        showMessage("পেইড টাকা ${BengaliFormatters.formatTaka(cleanCashPaid)} ($statusLabel)$lockSuffix")
    }

    fun setPaymentStatusAndLock(memberId: String, status: PaymentLockStatus) {
        if (!_uiState.value.isAdmin) {
            showMessage("পেমেন্ট স্ট্যাটাস পরিবর্তন করতে অ্যাডমিন লগইন প্রয়োজন")
            return
        }
        val state = _uiState.value
        val monthKey = state.currentMonthKey
        val rates = state.currentRates
        val allRates = state.appData.monthlyRates
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val summary = MessBillHelper.computeMonthlySummary(member, monthKey, rates, allRates)
                        val updatedPayments = member.paymentByMonth.toMutableMap()
                        updatedPayments[monthKey] = PaymentRecord(status = status, isLocked = true)

                        val updatedPaid = member.paidAmountByMonth.toMutableMap()
                        if (status == PaymentLockStatus.PAID) {
                            val deducted = if (summary.isDepositDeducted) summary.deposit else 0.0
                            updatedPaid[monthKey] = (summary.totalPayable - deducted).coerceAtLeast(0.0)
                        } else {
                            val currentExplicit = updatedPaid[monthKey]
                            if (currentExplicit != null && currentExplicit + (if (summary.isDepositDeducted) summary.deposit else 0.0) >= summary.totalPayable - 0.01) {
                                updatedPaid.remove(monthKey)
                            }
                        }

                        member.copy(
                            paymentByMonth = updatedPayments,
                            paidAmountByMonth = updatedPaid
                        )
                    }
                }
            )
        }
        val label = if (status == PaymentLockStatus.PAID) "পেইড" else "বকেয়া / পেইড হয়নি"
        showMessage("পেমেন্ট স্ট্যাটাস '$label' হিসেবে লক (🔒) করা হয়েছে")
    }

    fun unlockPaymentStatusWithPin(memberId: String, enteredPin: String): Boolean {
        val state = _uiState.value
        val activeAdmin = state.activeAdmin ?: return false
        val cleanPin = BengaliFormatters.toEnglishDigits(enteredPin).trim()
        val pinMatches = state.appData.admins.any { it.pin == cleanPin } || activeAdmin.pin == cleanPin
        if (!pinMatches) return false

        val monthKey = state.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val existing = member.paymentByMonth[monthKey] ?: PaymentRecord()
                        val updatedPayments = member.paymentByMonth.toMutableMap()
                        updatedPayments[monthKey] = existing.copy(isLocked = false)
                        member.copy(paymentByMonth = updatedPayments)
                    }
                }
            )
        }
        showMessage("পেমেন্ট লক খোলা হয়েছে — এখন স্ট্যাটাস পরিবর্তন করতে পারবেন")
        return true
    }

    fun addOrUpdateMember(
        existingId: String?,
        name: String,
        englishName: String,
        fatherName: String,
        englishFatherName: String,
        personalPhone: String,
        familyPhone: String,
        whatsappImoPhone: String,
        messengerId: String,
        address: String,
        memberStatus: MemberStatus,
        initialDeposit: Double,
        initialPreviousDue: Double
    ) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        val formattedWhatsApp = BengaliFormatters.toBengaliDigits(whatsappImoPhone.trim())
        val cleanMessengerId = messengerId.trim()
        val cleanAddress = address.trim()
        if (existingId == null) {
            val newId = "m_${UUID.randomUUID().toString().take(8)}"
            val newMember = MessMember(
                id = newId,
                name = name.trim(),
                englishName = englishName.trim(),
                fatherName = fatherName.trim(),
                englishFatherName = englishFatherName.trim(),
                personalPhone = BengaliFormatters.toBengaliDigits(personalPhone.trim()),
                familyPhone = BengaliFormatters.toBengaliDigits(familyPhone.trim()),
                whatsappImoPhone = formattedWhatsApp,
                messengerId = cleanMessengerId,
                address = cleanAddress,
                memberStatus = memberStatus,
                depositsByMonth = mapOf(monthKey to initialDeposit.coerceAtLeast(0.0)),
                defaultDeposit = initialDeposit.coerceAtLeast(0.0),
                previousDueByMonth = mapOf(monthKey to initialPreviousDue.coerceAtLeast(0.0)),
                defaultPreviousDue = initialPreviousDue.coerceAtLeast(0.0)
            )
            updateAndPersist { appData ->
                appData.copy(members = appData.members + newMember)
            }
            _uiState.update { it.copy(selectedMemberId = newId, snackbarMessage = "নতুন সদস্য যোগ করা হয়েছে (${memberStatus.bengaliLabel})") }
        } else {
            updateAndPersist { appData ->
                appData.copy(
                    members = appData.members.map { member ->
                        if (member.id != existingId) member
                        else member.copy(
                            name = name.trim(),
                            englishName = englishName.trim(),
                            fatherName = fatherName.trim(),
                            englishFatherName = englishFatherName.trim(),
                            personalPhone = BengaliFormatters.toBengaliDigits(personalPhone.trim()),
                            familyPhone = BengaliFormatters.toBengaliDigits(familyPhone.trim()),
                            whatsappImoPhone = formattedWhatsApp,
                            messengerId = cleanMessengerId,
                            address = cleanAddress,
                            memberStatus = memberStatus
                        )
                    }
                )
            }
            showMessage("সদস্যের তথ্য সংশোধন করা হয়েছে")
        }
    }

    fun deleteMember(memberId: String) {
        if (!_uiState.value.isAdmin) return
        val docs = _uiState.value.appData.members.firstOrNull { it.id == memberId }?.documents.orEmpty()
        updateAndPersist { appData ->
            appData.copy(members = appData.members.filterNot { it.id == memberId })
        }
        _uiState.update {
            it.copy(
                selectedMemberId = if (it.selectedMemberId == memberId) null else it.selectedMemberId,
                snackbarMessage = "সদস্য মুছে ফেলা হয়েছে"
            )
        }
        viewModelScope.launch {
            docs.forEach { repository.deleteLocalDocumentFile(it.localPath) }
        }
    }

    fun addBazarExpense(
        day: Int,
        category: BazarCategory,
        description: String,
        riceBags: Double,
        amount: Double
    ) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        val item = BazarExpenseItem(
            id = "bz_${UUID.randomUUID().toString().take(8)}",
            monthKey = monthKey,
            day = day.coerceIn(1, _uiState.value.daysInSelectedMonth),
            category = category,
            description = description.trim().ifBlank { category.bengaliLabel },
            riceBags = if (category == BazarCategory.RICE) riceBags.coerceAtLeast(0.0) else 0.0,
            amount = amount.coerceAtLeast(0.0)
        )
        updateAndPersist { appData ->
            appData.copy(bazarExpenses = appData.bazarExpenses + item)
        }
        showMessage("বাজারের খরচ যোগ করা হয়েছে")
    }

    fun updateBazarExpense(
        expenseId: String,
        day: Int,
        category: BazarCategory,
        description: String,
        riceBags: Double,
        amount: Double
    ) {
        if (!_uiState.value.isAdmin) return
        updateAndPersist { appData ->
            appData.copy(
                bazarExpenses = appData.bazarExpenses.map { item ->
                    if (item.id != expenseId) item
                    else item.copy(
                        day = day.coerceIn(1, _uiState.value.daysInSelectedMonth),
                        category = category,
                        description = description.trim().ifBlank { category.bengaliLabel },
                        riceBags = if (category == BazarCategory.RICE) riceBags.coerceAtLeast(0.0) else 0.0,
                        amount = amount.coerceAtLeast(0.0)
                    )
                }
            )
        }
        showMessage("বাজারের তথ্য হালনাগাদ হয়েছে")
    }

    fun deleteBazarExpense(expenseId: String) {
        if (!_uiState.value.isAdmin) return
        updateAndPersist { appData ->
            appData.copy(bazarExpenses = appData.bazarExpenses.filterNot { it.id == expenseId })
        }
        showMessage("বাজার এন্ট্রি মুছে ফেলা হয়েছে")
    }

    fun updateMonthlyBazarBudget(budget: Double) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            val updated = appData.monthlyBazarBudgets.toMutableMap()
            updated[monthKey] = budget.coerceAtLeast(0.0)
            appData.copy(monthlyBazarBudgets = updated)
        }
        showMessage("মাসিক বাজার বাজেট সংরক্ষণ করা হয়েছে")
    }

    fun upsertBazarStockItem(
        existingId: String?,
        name: String,
        unit: String,
        startingQuantity: Double,
        purchasedQuantity: Double,
        consumedQuantity: Double,
        actualRemainingQuantity: Double?
    ) {
        if (!_uiState.value.isAdmin) return
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val cleanUnit = unit.trim().ifBlank { "কেজি" }
        val monthKey = _uiState.value.currentMonthKey

        updateAndPersist { appData ->
            val updatedMap = appData.monthlyBazarStocks.toMutableMap()
            val currentList = updatedMap[monthKey] ?: MessBillHelper.defaultBazarStockItems()
            val newList = if (existingId == null) {
                currentList + BazarStockItem(
                    id = "stk_${UUID.randomUUID().toString().take(8)}",
                    name = cleanName,
                    unit = cleanUnit,
                    startingQuantity = startingQuantity.coerceAtLeast(0.0),
                    purchasedQuantity = purchasedQuantity.coerceAtLeast(0.0),
                    consumedQuantity = consumedQuantity.coerceAtLeast(0.0),
                    actualRemainingQuantity = actualRemainingQuantity?.coerceAtLeast(0.0)
                )
            } else {
                currentList.map { item ->
                    if (item.id != existingId) item
                    else item.copy(
                        name = cleanName,
                        unit = cleanUnit,
                        startingQuantity = startingQuantity.coerceAtLeast(0.0),
                        purchasedQuantity = purchasedQuantity.coerceAtLeast(0.0),
                        consumedQuantity = consumedQuantity.coerceAtLeast(0.0),
                        actualRemainingQuantity = actualRemainingQuantity?.coerceAtLeast(0.0)
                    )
                }
            }
            updatedMap[monthKey] = newList
            appData.copy(monthlyBazarStocks = updatedMap)
        }
        showMessage(if (existingId == null) "নতুন বাজার স্টক আইটেম যোগ হয়েছে" else "বাজার স্টকের হিসাব সংরক্ষণ হয়েছে")
    }

    fun deleteBazarStockItem(stockId: String) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            val updatedMap = appData.monthlyBazarStocks.toMutableMap()
            val currentList = updatedMap[monthKey] ?: MessBillHelper.defaultBazarStockItems()
            updatedMap[monthKey] = currentList.filterNot { it.id == stockId }
            appData.copy(monthlyBazarStocks = updatedMap)
        }
        showMessage("স্টক আইটেম মুছে ফেলা হয়েছে")
    }

    fun upsertDailyCookingRecord(
        existingId: String?,
        day: Int,
        session: CookingSession,
        dishes: List<CookedDishEntry>,
        ingredients: List<CookingIngredientEntry>,
        notes: String
    ) {
        if (!_uiState.value.isAdmin) return
        val cleanDishes = dishes
            .mapNotNull { entry ->
                val cleanName = entry.name.trim()
                if (cleanName.isEmpty()) null
                else entry.copy(
                    id = entry.id.ifBlank { "cd_${UUID.randomUUID().toString().take(8)}" },
                    name = cleanName,
                    quantity = entry.quantity.trim()
                )
            }
        val cleanIngredients = ingredients
            .mapNotNull { entry ->
                val cleanName = entry.name.trim()
                if (cleanName.isEmpty()) null
                else entry.copy(
                    id = entry.id.ifBlank { "ci_${UUID.randomUUID().toString().take(8)}" },
                    name = cleanName,
                    quantity = entry.quantity.trim()
                )
            }
        val cleanNotes = notes.trim()
        if (cleanDishes.isEmpty() && cleanIngredients.isEmpty() && cleanNotes.isEmpty()) {
            return
        }

        val monthKey = _uiState.value.currentMonthKey
        val sanitizedDay = day.coerceIn(1, _uiState.value.daysInSelectedMonth)

        updateAndPersist { appData ->
            val updatedLogs = if (existingId == null) {
                appData.dailyCookingLogs + DailyCookingRecord(
                    id = "cook_${UUID.randomUUID().toString().take(8)}",
                    monthKey = monthKey,
                    day = sanitizedDay,
                    session = session,
                    dishes = cleanDishes,
                    ingredients = cleanIngredients,
                    notes = cleanNotes
                )
            } else {
                appData.dailyCookingLogs.map { record ->
                    if (record.id != existingId) record
                    else record.copy(
                        day = sanitizedDay,
                        session = session,
                        dishes = cleanDishes,
                        ingredients = cleanIngredients,
                        notes = cleanNotes
                    )
                }
            }
            appData.copy(dailyCookingLogs = updatedLogs)
        }
        showMessage(
            if (existingId == null) "দৈনিক রান্নার হিসাব সংরক্ষণ করা হয়েছে"
            else "রান্নার হিসাব হালনাগাদ করা হয়েছে"
        )
    }

    fun deleteDailyCookingRecord(recordId: String) {
        if (!_uiState.value.isAdmin) return
        updateAndPersist { appData ->
            appData.copy(dailyCookingLogs = appData.dailyCookingLogs.filterNot { it.id == recordId })
        }
        showMessage("রান্নার হিসাব মুছে ফেলা হয়েছে")
    }

    fun togglePrivateDocsExpanded() {
        if (!_uiState.value.isAdmin) {
            showMessage("শুধুমাত্র লগইন করা অ্যাডমিনরা গোপন ডকুমেন্ট দেখতে পারবেন")
            return
        }
        _uiState.update { it.copy(isPrivateDocsExpanded = !it.isPrivateDocsExpanded) }
    }

    fun attachDocument(memberId: String, category: String, title: String, uri: Uri, isImageHint: Boolean) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            val saved = repository.importDocumentToPrivateStorage(memberId, category, title, uri, isImageHint)
            if (saved == null) {
                showMessage("ফাইল সংরক্ষণ করা যায়নি")
                return@launch
            }
            updateAndPersist { appData ->
                appData.copy(
                    members = appData.members.map { member ->
                        if (member.id != memberId) member
                        else member.copy(documents = member.documents + saved)
                    }
                )
            }
            showMessage("ডকুমেন্ট সফলভাবে সংযুক্ত হয়েছে")
        }
    }

    fun removeDocument(memberId: String, documentId: String) {
        if (!_uiState.value.isAdmin) return
        val doc = _uiState.value.appData.members
            .firstOrNull { it.id == memberId }
            ?.documents
            ?.firstOrNull { it.id == documentId }
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else member.copy(documents = member.documents.filterNot { it.id == documentId })
                }
            )
        }
        if (doc != null) {
            viewModelScope.launch { repository.deleteLocalDocumentFile(doc.localPath) }
        }
        showMessage("ডকুমেন্ট মুছে ফেলা হয়েছে")
    }

    fun updateAdminNotes(memberId: String, notes: String) {
        if (!_uiState.value.isAdmin) return
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member else member.copy(adminNotes = notes)
                }
            )
        }
        showMessage("অ্যাডমিন নোট সংরক্ষণ করা হয়েছে")
    }

    fun computeMonthlySummary(member: MessMember, monthKey: String, rates: MonthlyRates): MonthlySummary =
        MessBillHelper.computeMonthlySummary(
            member = member,
            monthKey = monthKey,
            rates = rates,
            allMonthlyRates = _uiState.value.appData.monthlyRates
        )
}
