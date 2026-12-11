package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAccount
import com.example.data.DayMealRecord
import com.example.data.MealCell
import com.example.data.MealSlot
import com.example.data.MealStatus
import com.example.data.MessAppStateData
import com.example.data.MessMember
import com.example.data.MessRepository
import com.example.data.MonthlyRates
import com.example.data.MonthlySummary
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

data class MessUiState(
    val isLoading: Boolean = true,
    val appData: MessAppStateData = SampleMessData.defaultState(),
    val searchQuery: String = "",
    val selectedMemberId: String? = null,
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

    val searchMatches: List<MessMember>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return emptyList()
            return appData.members.filter { member ->
                member.name.contains(q, ignoreCase = true) ||
                    member.fatherName.contains(q, ignoreCase = true) ||
                    member.personalPhone.contains(q, ignoreCase = true)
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

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectMember(memberId: String?) {
        _uiState.update {
            it.copy(
                selectedMemberId = memberId,
                searchQuery = "",
                isSheetMasterUnlocked = false,
                unlockedRowDays = emptySet(),
                isPrivateDocsExpanded = false
            )
        }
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

    fun loginAdminByPinOrEmail(emailOrBlank: String, pin: String): Boolean {
        val cleanPin = BengaliFormatters.toEnglishDigits(pin).trim()
        val cleanEmail = emailOrBlank.trim()
        val matched = _uiState.value.appData.admins.firstOrNull { admin ->
            val pinMatch = admin.pin == cleanPin
            if (cleanEmail.isBlank()) pinMatch else (pinMatch && admin.email.equals(cleanEmail, ignoreCase = true))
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
        if (name.isBlank() || email.isBlank() || cleanPin.length < 4) return false
        updateAndPersist { state ->
            state.copy(
                admins = state.admins.map { admin ->
                    if (admin.id == adminId) {
                        admin.copy(name = name.trim(), email = email.trim(), pin = cleanPin)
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
                    "শিট আনলক করা হয়েছে — যেকোনো মিল পরিবর্তন করা যাবে"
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

    fun setMealCellStatus(memberId: String, day: Int, slot: MealSlot, newStatus: MealStatus) {
        val state = _uiState.value
        if (!state.isAdmin) {
            showMessage("মিল পরিবর্তন করতে অ্যাডমিন হিসেবে লগইন করুন")
            return
        }
        val monthKey = state.currentMonthKey
        val shouldLock = newStatus != MealStatus.UNMARKED

        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) return@map member
                    val monthMap = member.mealsByMonth[monthKey].orEmpty().toMutableMap()
                    val existingDay = monthMap[day.toString()] ?: DayMealRecord()
                    val updatedCell = MealCell(status = newStatus, isLocked = shouldLock)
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
        // Automatically lock row-level unlock for that day once marked so accidental double-taps cannot alter it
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

    fun updateMemberDeposit(memberId: String, newDeposit: Double) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        updateAndPersist { appData ->
            appData.copy(
                members = appData.members.map { member ->
                    if (member.id != memberId) member
                    else {
                        val updatedDeposits = member.depositsByMonth.toMutableMap()
                        updatedDeposits[monthKey] = newDeposit.coerceAtLeast(0.0)
                        member.copy(depositsByMonth = updatedDeposits)
                    }
                }
            )
        }
        showMessage("জমার পরিমাণ হালনাগাদ হয়েছে")
    }

    fun addOrUpdateMember(
        existingId: String?,
        name: String,
        fatherName: String,
        personalPhone: String,
        familyPhone: String,
        initialDeposit: Double
    ) {
        if (!_uiState.value.isAdmin) return
        val monthKey = _uiState.value.currentMonthKey
        if (existingId == null) {
            val newId = "m_${UUID.randomUUID().toString().take(8)}"
            val newMember = MessMember(
                id = newId,
                name = name.trim(),
                fatherName = fatherName.trim(),
                personalPhone = BengaliFormatters.toBengaliDigits(personalPhone.trim()),
                familyPhone = BengaliFormatters.toBengaliDigits(familyPhone.trim()),
                depositsByMonth = mapOf(monthKey to initialDeposit.coerceAtLeast(0.0)),
                defaultDeposit = initialDeposit.coerceAtLeast(0.0)
            )
            updateAndPersist { appData ->
                appData.copy(members = appData.members + newMember)
            }
            _uiState.update { it.copy(selectedMemberId = newId, snackbarMessage = "নতুন সদস্য যোগ করা হয়েছে") }
        } else {
            updateAndPersist { appData ->
                appData.copy(
                    members = appData.members.map { member ->
                        if (member.id != existingId) member
                        else member.copy(
                            name = name.trim(),
                            fatherName = fatherName.trim(),
                            personalPhone = BengaliFormatters.toBengaliDigits(personalPhone.trim()),
                            familyPhone = BengaliFormatters.toBengaliDigits(familyPhone.trim())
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

    fun computeMonthlySummary(member: MessMember, monthKey: String, rates: MonthlyRates): MonthlySummary {
        val monthMeals = member.mealsByMonth[monthKey].orEmpty()
        var morningCount = 0
        var lunchCount = 0
        var dinnerCount = 0
        monthMeals.values.forEach { day ->
            if (day.morning.status == MealStatus.PRESENT) morningCount++
            if (day.lunch.status == MealStatus.PRESENT) lunchCount++
            if (day.dinner.status == MealStatus.PRESENT) dinnerCount++
        }
        val totalMeals = morningCount + lunchCount + dinnerCount
        val totalBill = (morningCount * rates.morningRate) +
            (lunchCount * rates.lunchRate) +
            (dinnerCount * rates.dinnerRate)
        val deposit = member.depositsByMonth[monthKey] ?: member.defaultDeposit
        val due = totalBill - deposit
        return MonthlySummary(
            morningCount = morningCount,
            lunchCount = lunchCount,
            dinnerCount = dinnerCount,
            totalMeals = totalMeals,
            totalBill = totalBill,
            deposit = deposit,
            dueAmount = due
        )
    }
}
