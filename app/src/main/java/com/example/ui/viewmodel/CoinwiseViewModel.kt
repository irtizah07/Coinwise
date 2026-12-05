package com.example.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.backup.BackupManager
import com.example.backup.BackupPreview
import com.example.data.local.BackupMetadataEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.CoinwiseDatabase
import com.example.data.local.CoinwiseRepository
import com.example.data.local.PaymentMethod
import com.example.data.local.RecurrenceFrequency
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.domain.AnalyticsEngine
import com.example.domain.BudgetProgressItem
import com.example.domain.CategorySlice
import com.example.domain.MonthlyReport
import com.example.domain.PeriodBarPoint
import com.example.domain.SmartInsight
import com.example.domain.StatsPeriod
import com.example.domain.TrendPoint
import com.example.security.BiometricHelper
import com.example.security.GoogleAuthManager
import com.example.security.PinSecurityManager
import com.example.security.PinVerifyResult
import com.example.security.SecurityState
import com.example.ui.theme.CoinwiseThemeMode
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class TransactionSort(val label: String) {
    DATE_DESC("Newest First"),
    DATE_ASC("Oldest First"),
    AMOUNT_DESC("Highest Amount"),
    AMOUNT_ASC("Lowest Amount")
}

enum class DateRangeFilter(val label: String) {
    ALL("All Time"),
    THIS_WEEK("Last 7 Days"),
    THIS_MONTH("This Month"),
    THIS_YEAR("This Year")
}

data class GoogleUserSummary(
    val uid: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?
)

data class CoinwiseUiState(
    val isReady: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val securityState: SecurityState = SecurityState(),
    val isAppLocked: Boolean = false,
    val lockoutRemainingSeconds: Long = 0L,
    val isBiometricSupported: Boolean = false,
    val googleUser: GoogleUserSummary? = null,
    val isAuthLoading: Boolean = false,
    val selectedPeriod: StatsPeriod = StatsPeriod.MONTHLY,
    val summary: AnalyticsEngine.FinancialSummary = AnalyticsEngine.FinancialSummary(0L, 0L, 0L, 0L),
    val transactions: List<TransactionEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val budgetProgress: List<BudgetProgressItem> = emptyList(),
    val savingsGoals: List<SavingsGoalEntity> = emptyList(),
    val recurringTransactions: List<RecurringTransactionEntity> = emptyList(),
    val backupHistory: List<BackupMetadataEntity> = emptyList(),
    val incomeVsExpenseSeries: List<PeriodBarPoint> = emptyList(),
    val monthlyComparisonSeries: List<PeriodBarPoint> = emptyList(),
    val expenseDistribution: List<CategorySlice> = emptyList(),
    val spendingTrend: List<TrendPoint> = emptyList(),
    val dailySpending: List<TrendPoint> = emptyList(),
    val savingsTrend: List<TrendPoint> = emptyList(),
    val averageDailyExpenseMinor: Long = 0L,
    val smartInsights: List<SmartInsight> = emptyList(),
    val monthlyReport: MonthlyReport? = null,
    val pendingRestorePreview: BackupPreview? = null,
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val filterCategoryName: String? = null,
    val filterDateRange: DateRangeFilter = DateRangeFilter.ALL,
    val sortMode: TransactionSort = TransactionSort.DATE_DESC
) {
    val activeGreetingName: String
        get() = preferences.customDisplayName.takeIf { it.isNotBlank() }
            ?: googleUser?.displayName?.split(" ")?.firstOrNull()
            ?: "Friend"

    val alertCount: Int
        get() {
            val budgetWarnings = budgetProgress.count { it.isWarning || it.isExceeded }
            val dueRecurring = recurringTransactions.count { it.isActive && it.nextDueEpochMillis <= System.currentTimeMillis() + 86_400_000L }
            return budgetWarnings + dueRecurring
        }
}

class CoinwiseViewModel @JvmOverloads constructor(
    application: Application,
    private val db: CoinwiseDatabase = CoinwiseDatabase.getInstance(application)
) : AndroidViewModel(application) {

    private val repository = CoinwiseRepository(db)
    private val prefsRepo = PreferencesRepository(application)
    private val pinManager = PinSecurityManager(application)
    private val backupManager = BackupManager(application, repository, prefsRepo)

    private val _securityState = MutableStateFlow(pinManager.getSecurityState())
    private val _isAppLocked = MutableStateFlow(pinManager.isPinConfigured())
    private val _lockoutSeconds = MutableStateFlow(pinManager.getLockoutRemainingSeconds())
    private val _selectedPeriod = MutableStateFlow(StatsPeriod.MONTHLY)
    private val _googleUser = MutableStateFlow(GoogleAuthManager.currentUser()?.toSummary())
    private val _isAuthLoading = MutableStateFlow(false)
    private val _pendingRestorePreview = MutableStateFlow<BackupPreview?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _filterType = MutableStateFlow<TransactionType?>(null)
    private val _filterCategory = MutableStateFlow<String?>(null)
    private val _filterDateRange = MutableStateFlow(DateRangeFilter.ALL)
    private val _sortMode = MutableStateFlow(TransactionSort.DATE_DESC)
    private val _isReady = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    private val _generatedRecoveryCode = MutableStateFlow<String?>(null)
    val generatedRecoveryCode = _generatedRecoveryCode.asStateFlow()

    private val _pendingPassphraseUri = MutableStateFlow<Uri?>(null)
    val pendingPassphraseUri = _pendingPassphraseUri.asStateFlow()

    private val filterFlow = combine(
        _searchQuery,
        _filterType,
        _filterCategory,
        _filterDateRange,
        _sortMode
    ) { q, t, c, d, s -> FilterBundle(q, t, c, d, s) }

    private val securityBundleFlow = combine(
        _securityState,
        _isAppLocked,
        _lockoutSeconds,
        _googleUser,
        _isAuthLoading
    ) { sec, locked, lockSec, gUser, authLoad -> SecurityBundle(sec, locked, lockSec, gUser, authLoad) }

    private val dbFlow = combine(
        repository.transactions,
        repository.categories,
        repository.budgets,
        repository.savingsGoals,
        repository.recurringTransactions
    ) { txs, cats, budgets, goals, rec -> DbBundle(txs, cats, budgets, goals, rec) }

    private val metaBundleFlow = combine(
        prefsRepo.preferences,
        repository.backupMetadata,
        _selectedPeriod,
        _pendingRestorePreview,
        _isReady
    ) { prefs, backups, period, preview, ready -> MetaBundle(prefs, backups, period, preview, ready) }

    val uiState: StateFlow<CoinwiseUiState> = combine(
        dbFlow,
        metaBundleFlow,
        securityBundleFlow,
        filterFlow
    ) { dbData, meta, sec, filters ->
        val periodTx = AnalyticsEngine.filterByPeriod(dbData.transactions, meta.period)
        val summary = AnalyticsEngine.computeTotals(dbData.transactions, dbData.goals)
        val budgetProgress = AnalyticsEngine.computeBudgetProgress(
            dbData.budgets,
            dbData.transactions,
            meta.prefs.budgetAlertThresholdPercent
        )
        val incomeVsExpense = AnalyticsEngine.buildIncomeVsExpenseSeries(dbData.transactions, meta.period)
        val monthlyComparison = AnalyticsEngine.buildMonthlyComparisonSeries(dbData.transactions)
        val distribution = AnalyticsEngine.buildExpenseDistribution(periodTx)
        val spendingTrend = AnalyticsEngine.buildSpendingTrend(dbData.transactions, meta.period)
        val dailySpending = AnalyticsEngine.buildDailySpendingSeries(dbData.transactions)
        val savingsTrend = AnalyticsEngine.buildSavingsTrend(dbData.transactions)
        val avgDaily = AnalyticsEngine.averageDailyExpenseMinor(dbData.transactions, meta.period)
        val insights = AnalyticsEngine.generateLocalInsights(dbData.transactions, meta.prefs.currencyCode)
        val report = AnalyticsEngine.generateMonthlyReport(
            transactions = dbData.transactions,
            budgets = dbData.budgets,
            alertThresholdPercent = meta.prefs.budgetAlertThresholdPercent
        )

        CoinwiseUiState(
            isReady = meta.ready,
            preferences = meta.prefs,
            securityState = sec.security,
            isAppLocked = sec.isLocked,
            lockoutRemainingSeconds = sec.lockoutSeconds,
            isBiometricSupported = BiometricHelper.isBiometricAvailable(getApplication()),
            googleUser = sec.googleUser,
            isAuthLoading = sec.isAuthLoading,
            selectedPeriod = meta.period,
            summary = summary,
            transactions = dbData.transactions,
            categories = dbData.categories,
            budgets = dbData.budgets,
            budgetProgress = budgetProgress,
            savingsGoals = dbData.goals,
            recurringTransactions = dbData.recurring,
            backupHistory = meta.backups,
            incomeVsExpenseSeries = incomeVsExpense,
            monthlyComparisonSeries = monthlyComparison,
            expenseDistribution = distribution,
            spendingTrend = spendingTrend,
            dailySpending = dailySpending,
            savingsTrend = savingsTrend,
            averageDailyExpenseMinor = avgDaily,
            smartInsights = insights,
            monthlyReport = report,
            pendingRestorePreview = meta.preview,
            searchQuery = filters.searchQuery,
            filterType = filters.filterType,
            filterCategoryName = filters.filterCategory,
            filterDateRange = filters.dateRange,
            sortMode = filters.sortMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CoinwiseUiState()
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureDefaultCategoriesSeeded()
            val generated = repository.processDueRecurringTransactions()
            if (generated > 0) {
                _messages.tryEmit("Recorded $generated recurring transaction(s)")
            }
            val prefs = prefsRepo.getSnapshot()
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            if (prefs.autoBackupEnabled && prefs.lastAutoBackupDayKey != todayKey) {
                val txCount = repository.getAllTransactionsOnce().size
                if (txCount > 0) {
                    backupManager.createLocalAutoSnapshot().onSuccess {
                        prefsRepo.setLastAutoBackupDay(todayKey)
                    }
                }
            }
            _isReady.value = true
        }
        startLockoutTicker()
    }

    private fun startLockoutTicker() {
        viewModelScope.launch {
            while (true) {
                val rem = pinManager.getLockoutRemainingSeconds()
                _lockoutSeconds.value = rem
                delay(1000L)
            }
        }
    }

    // --- Security & Biometrics ---
    fun verifyPin(pin: String): PinVerifyResult {
        val result = pinManager.verifyPin(pin)
        _securityState.value = pinManager.getSecurityState()
        _lockoutSeconds.value = pinManager.getLockoutRemainingSeconds()
        if (result == PinVerifyResult.Success) {
            _isAppLocked.value = false
        }
        return result
    }

    fun unlockWithBiometric(activity: FragmentActivity) {
        BiometricHelper.authenticate(
            activity = activity,
            onSuccess = { _isAppLocked.value = false },
            onFallbackToPin = { _messages.tryEmit("Enter your PIN to unlock") },
            onError = { msg -> _messages.tryEmit(msg) }
        )
    }

    fun lockNow() {
        if (pinManager.isPinConfigured()) {
            _isAppLocked.value = true
        }
    }

    fun setupPin(pin: String) {
        try {
            val recovery = pinManager.setupPin(pin)
            _securityState.value = pinManager.getSecurityState()
            _generatedRecoveryCode.value = recovery
            _messages.tryEmit("PIN protection enabled")
        } catch (e: Exception) {
            _messages.tryEmit(e.message ?: "Invalid PIN")
        }
    }

    fun changePin(currentPin: String, newPin: String): Boolean {
        val ok = try {
            pinManager.changePin(currentPin, newPin)
        } catch (e: Exception) {
            _messages.tryEmit(e.message ?: "Could not change PIN")
            return false
        }
        _securityState.value = pinManager.getSecurityState()
        if (ok) _messages.tryEmit("PIN updated") else _messages.tryEmit("Current PIN is incorrect")
        return ok
    }

    fun disablePin(currentPin: String): Boolean {
        val ok = pinManager.disablePin(currentPin)
        _securityState.value = pinManager.getSecurityState()
        if (ok) {
            _isAppLocked.value = false
            _messages.tryEmit("PIN lock disabled")
        } else {
            _messages.tryEmit("Incorrect PIN")
        }
        return ok
    }

    fun recoverPinWithCode(code: String, newPin: String): Boolean {
        val ok = try {
            pinManager.recoverWithCode(code, newPin)
        } catch (e: Exception) {
            _messages.tryEmit(e.message ?: "Recovery failed")
            return false
        }
        _securityState.value = pinManager.getSecurityState()
        if (ok) {
            _isAppLocked.value = false
            _messages.tryEmit("PIN reset successfully")
        } else {
            _messages.tryEmit("Invalid recovery code")
        }
        return ok
    }

    fun regenerateRecoveryCode() {
        try {
            _generatedRecoveryCode.value = pinManager.regenerateRecoveryCode()
        } catch (e: Exception) {
            _messages.tryEmit(e.message ?: "Enable a PIN first")
        }
    }

    fun dismissRecoveryCodeDialog() {
        _generatedRecoveryCode.value = null
    }

    fun setBiometricEnabled(enabled: Boolean) {
        if (enabled && !BiometricHelper.isBiometricAvailable(getApplication())) {
            _messages.tryEmit("No fingerprint or face biometric enrolled on this device")
            return
        }
        pinManager.setBiometricEnabled(enabled)
        _securityState.value = pinManager.getSecurityState()
        _messages.tryEmit(if (enabled) "Biometric unlock enabled" else "Biometric unlock disabled")
    }

    // --- Optional Google Sign-In (Identity only; financial data stays local) ---
    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            when (val res = GoogleAuthManager.signInInteractive(activity)) {
                is GoogleAuthManager.SignInResult.Success -> {
                    _googleUser.value = res.user?.toSummary()
                    _messages.tryEmit("Signed in as ${res.user?.email ?: "Google User"} (data stays local)")
                }
                GoogleAuthManager.SignInResult.Cancelled -> Unit
                is GoogleAuthManager.SignInResult.Error -> _messages.tryEmit(res.message)
            }
            _isAuthLoading.value = false
        }
    }

    fun signOutGoogle() {
        viewModelScope.launch {
            GoogleAuthManager.signOut(getApplication())
            _googleUser.value = null
            _messages.tryEmit("Switched to Offline Mode")
        }
    }

    // --- Transactions & Categories ---
    fun saveTransaction(
        existingId: Long = 0L,
        title: String,
        amountMinor: Long,
        type: TransactionType,
        category: CategoryEntity,
        dateEpochMillis: Long,
        paymentMethod: PaymentMethod,
        notes: String,
        makeRecurring: Boolean = false,
        recurrenceFrequency: RecurrenceFrequency = RecurrenceFrequency.MONTHLY
    ) {
        if (title.isBlank() || amountMinor <= 0L) {
            _messages.tryEmit("Please enter a valid title and amount")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val entity = TransactionEntity(
                id = existingId,
                title = title.trim(),
                amountMinor = amountMinor,
                type = type,
                categoryId = category.id,
                categoryName = category.name,
                categoryIcon = category.iconKey,
                categoryColorHex = category.colorHex,
                dateEpochMillis = dateEpochMillis,
                paymentMethod = paymentMethod,
                notes = notes.trim(),
                createdAtMillis = System.currentTimeMillis()
            )
            if (existingId == 0L) {
                repository.addTransaction(entity)
                if (makeRecurring) {
                    val cal = java.util.Calendar.getInstance().apply { timeInMillis = dateEpochMillis }
                    when (recurrenceFrequency) {
                        RecurrenceFrequency.DAILY -> cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
                        RecurrenceFrequency.WEEKLY -> cal.add(java.util.Calendar.WEEK_OF_YEAR, 1)
                        RecurrenceFrequency.MONTHLY -> cal.add(java.util.Calendar.MONTH, 1)
                        RecurrenceFrequency.YEARLY -> cal.add(java.util.Calendar.YEAR, 1)
                    }
                    repository.upsertRecurring(
                        RecurringTransactionEntity(
                            title = title.trim(),
                            amountMinor = amountMinor,
                            type = type,
                            categoryId = category.id,
                            categoryName = category.name,
                            categoryIcon = category.iconKey,
                            categoryColorHex = category.colorHex,
                            paymentMethod = paymentMethod,
                            frequency = recurrenceFrequency,
                            nextDueEpochMillis = cal.timeInMillis,
                            isActive = true,
                            notes = notes.trim()
                        )
                    )
                }
                _messages.tryEmit("Transaction saved")
            } else {
                repository.updateTransaction(entity)
                _messages.tryEmit("Transaction updated")
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(id)
            _messages.tryEmit("Transaction deleted")
        }
    }

    fun addCategory(name: String, type: TransactionType, iconKey: String, colorHex: Long) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.addCategory(
                CategoryEntity(
                    name = clean,
                    type = type,
                    iconKey = iconKey,
                    colorHex = colorHex,
                    isCustom = true
                )
            )
            _messages.tryEmit("Category \"$clean\" added")
        }
    }

    fun renameCategory(category: CategoryEntity, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.renameCategory(category, clean)
            _messages.tryEmit("Category renamed to \"$clean\"")
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        if (!category.isCustom) {
            _messages.tryEmit("Default categories cannot be deleted")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCategory(category)
            _messages.tryEmit("Category deleted")
        }
    }

    // --- Budgets & Goals ---
    fun saveBudget(
        existingId: Long = 0L,
        categoryId: Long?,
        categoryName: String,
        limitMinor: Long,
        monthKey: String = AnalyticsEngine.currentMonthKey()
    ) {
        if (limitMinor <= 0L) {
            _messages.tryEmit("Budget limit must be greater than zero")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertBudget(
                BudgetEntity(
                    id = existingId,
                    categoryId = categoryId,
                    categoryName = categoryName,
                    monthKey = monthKey,
                    limitMinor = limitMinor
                )
            )
            _messages.tryEmit("Budget saved")
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBudget(id)
            _messages.tryEmit("Budget removed")
        }
    }

    fun saveSavingsGoal(
        existingId: Long = 0L,
        title: String,
        targetMinor: Long,
        savedMinor: Long,
        targetDateMillis: Long?,
        colorHex: Long
    ) {
        if (title.isBlank() || targetMinor <= 0L) {
            _messages.tryEmit("Enter a valid goal title and target")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertSavingsGoal(
                SavingsGoalEntity(
                    id = existingId,
                    title = title.trim(),
                    targetMinor = targetMinor,
                    savedMinor = savedMinor.coerceAtLeast(0L),
                    targetDateMillis = targetDateMillis,
                    colorHex = colorHex
                )
            )
            _messages.tryEmit("Savings goal saved")
        }
    }

    fun contributeToGoal(goal: SavingsGoalEntity, contributionMinor: Long) {
        if (contributionMinor <= 0L) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.contributeToGoal(goal, contributionMinor)
            _messages.tryEmit("Added contribution to ${goal.title}")
        }
    }

    fun deleteSavingsGoal(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSavingsGoal(id)
            _messages.tryEmit("Savings goal deleted")
        }
    }

    // --- Recurring Transactions ---
    fun saveRecurring(item: RecurringTransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertRecurring(item)
            _messages.tryEmit("Recurring item saved")
        }
    }

    fun toggleRecurring(item: RecurringTransactionEntity, active: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleRecurringActive(item, active)
        }
    }

    fun deleteRecurring(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRecurring(id)
            _messages.tryEmit("Recurring item deleted")
        }
    }

    fun processDueRecurringNow() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = repository.processDueRecurringTransactions()
            _messages.tryEmit(
                if (count > 0) "Processed $count due recurring transaction(s)"
                else "All recurring transactions are up to date"
            )
        }
    }

    // --- Filters & Period ---
    fun setSelectedPeriod(period: StatsPeriod) { _selectedPeriod.value = period }
    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setFilterType(type: TransactionType?) { _filterType.value = type }
    fun setFilterCategory(name: String?) { _filterCategory.value = name }
    fun setFilterDateRange(range: DateRangeFilter) { _filterDateRange.value = range }
    fun setSortMode(sort: TransactionSort) { _sortMode.value = sort }

    // --- Preferences ---
    fun setThemeMode(mode: CoinwiseThemeMode) { viewModelScope.launch { prefsRepo.setThemeMode(mode) } }
    fun setNeonState(enabled: Boolean) { viewModelScope.launch { prefsRepo.setNeonStateEnabled(enabled) } }
    fun setCurrency(code: String) { viewModelScope.launch { prefsRepo.setCurrencyCode(code) } }
    fun setNotificationsEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) } }
    fun setBudgetAlertThreshold(percent: Int) { viewModelScope.launch { prefsRepo.setBudgetAlertThreshold(percent) } }
    fun setAutoBackupEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAutoBackupEnabled(enabled) } }
    fun setCustomDisplayName(name: String) { viewModelScope.launch { prefsRepo.setCustomDisplayName(name) } }
    fun completeOnboarding() { viewModelScope.launch { prefsRepo.setHasCompletedOnboarding(true) } }
    fun replayOnboarding() { viewModelScope.launch { prefsRepo.setHasCompletedOnboarding(false) } }

    // --- Backup, Restore & CSV Export ---
    fun createSnapshotNow() {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.createLocalAutoSnapshot()
                .onSuccess { _messages.tryEmit("Encrypted snapshot saved locally") }
                .onFailure { _messages.tryEmit(it.message ?: "Snapshot failed") }
        }
    }

    fun exportEncryptedBackup(uri: Uri, passphrase: String) {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.exportEncryptedBackupToUri(uri, passphrase)
                .onSuccess { count -> _messages.tryEmit("Encrypted backup exported ($count transactions)") }
                .onFailure { _messages.tryEmit(it.message ?: "Export failed") }
        }
    }

    fun inspectBackupFile(uri: Uri, passphrase: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.inspectBackupUri(uri, passphrase)
                .onSuccess { preview ->
                    _pendingPassphraseUri.value = null
                    _pendingRestorePreview.value = preview
                }
                .onFailure { err ->
                    if (err.message == "PASSPHRASE_REQUIRED") {
                        _pendingPassphraseUri.value = uri
                    } else {
                        _pendingPassphraseUri.value = null
                        _messages.tryEmit(err.message ?: "Could not open backup (check passphrase)")
                    }
                }
        }
    }

    fun inspectSnapshotForRestore(meta: BackupMetadataEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.inspectSnapshot(meta)
                .onSuccess { _pendingRestorePreview.value = it }
                .onFailure { _messages.tryEmit(it.message ?: "Could not load snapshot") }
        }
    }

    fun dismissPassphrasePrompt() { _pendingPassphraseUri.value = null }
    fun dismissRestorePreview() { _pendingRestorePreview.value = null }

    fun confirmRestoreFromPreview() {
        val preview = _pendingRestorePreview.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.restoreFromPreview(preview)
                .onSuccess {
                    _pendingRestorePreview.value = null
                    _messages.tryEmit("Restored ${preview.transactionCount} transactions cleanly")
                }
                .onFailure {
                    _messages.tryEmit(it.message ?: "Restore failed")
                }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val code = uiState.value.preferences.currencyCode
            backupManager.exportCsvToUri(uri, code)
                .onSuccess { count -> _messages.tryEmit("Exported $count transactions to CSV") }
                .onFailure { _messages.tryEmit(it.message ?: "CSV export failed") }
        }
    }

    fun deleteAllApplicationData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllData()
            prefsRepo.resetAll()
            pinManager.clearSecurity()
            withContext(Dispatchers.Main) {
                _securityState.value = pinManager.getSecurityState()
                _isAppLocked.value = false
            }
            _messages.tryEmit("All local Coinwise data erased")
        }
    }

    private fun FirebaseUser.toSummary() = GoogleUserSummary(
        uid = uid,
        displayName = displayName,
        email = email,
        photoUrl = photoUrl?.toString()
    )

    private data class FilterBundle(
        val searchQuery: String,
        val filterType: TransactionType?,
        val filterCategory: String?,
        val dateRange: DateRangeFilter,
        val sortMode: TransactionSort
    )

    private data class SecurityBundle(
        val security: SecurityState,
        val isLocked: Boolean,
        val lockoutSeconds: Long,
        val googleUser: GoogleUserSummary?,
        val isAuthLoading: Boolean
    )

    private data class DbBundle(
        val transactions: List<TransactionEntity>,
        val categories: List<CategoryEntity>,
        val budgets: List<BudgetEntity>,
        val goals: List<SavingsGoalEntity>,
        val recurring: List<RecurringTransactionEntity>
    )

    private data class MetaBundle(
        val prefs: UserPreferences,
        val backups: List<BackupMetadataEntity>,
        val period: StatsPeriod,
        val preview: BackupPreview?,
        val ready: Boolean
    )
}
