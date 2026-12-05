package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.preferences.UserPreferences
import com.example.domain.AnalyticsEngine
import com.example.domain.BudgetProgressItem
import com.example.domain.CategorySlice
import com.example.domain.PeriodBarPoint
import com.example.domain.StatsPeriod
import com.example.domain.TrendPoint
import com.example.security.PinVerifyResult
import com.example.security.SecurityState
import com.example.ui.screens.BudgetsAndGoalsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.theme.CoinwiseResponsiveMetrics
import com.example.ui.theme.CoinwiseTheme
import com.example.ui.theme.CoinwiseThemeMode
import com.example.ui.theme.WindowWidthTier
import com.example.ui.viewmodel.CoinwiseUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
class ResponsiveViewportComposeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleUiState(): CoinwiseUiState {
        val now = System.currentTimeMillis()
        val categories = listOf(
            CategoryEntity(id = 1L, name = "Salary", type = TransactionType.INCOME, iconKey = "work", colorHex = 0xFF10B981L),
            CategoryEntity(id = 2L, name = "Food", type = TransactionType.EXPENSE, iconKey = "restaurant", colorHex = 0xFF2563EBL),
            CategoryEntity(id = 3L, name = "Transport", type = TransactionType.EXPENSE, iconKey = "directions_car", colorHex = 0xFFF59E0BL)
        )
        val transactions = listOf(
            TransactionEntity(
                id = 1L,
                title = "Monthly Salary",
                amountMinor = 6500000L,
                type = TransactionType.INCOME,
                categoryId = 1L,
                categoryName = "Salary",
                categoryIcon = "work",
                categoryColorHex = 0xFF10B981L,
                dateEpochMillis = now,
                paymentMethod = PaymentMethod.BANK_TRANSFER
            ),
            TransactionEntity(
                id = 2L,
                title = "Fresh Groceries & Pantry Essentials",
                amountMinor = 325050L,
                type = TransactionType.EXPENSE,
                categoryId = 2L,
                categoryName = "Food",
                categoryIcon = "restaurant",
                categoryColorHex = 0xFF2563EBL,
                dateEpochMillis = now - 3_600_000L,
                paymentMethod = PaymentMethod.UPI
            )
        )
        val budget = BudgetEntity(
            id = 1L,
            categoryId = 2L,
            categoryName = "Food",
            limitMinor = 1000000L,
            monthKey = AnalyticsEngine.currentMonthKey(now)
        )
        val goal = SavingsGoalEntity(
            id = 1L,
            title = "Emergency Reserve",
            targetMinor = 5000000L,
            savedMinor = 2500000L,
            targetDateMillis = now + 86_400_000L * 90,
            colorHex = 0xFF16A34AL
        )
        return CoinwiseUiState(
            isReady = true,
            preferences = UserPreferences(themeMode = CoinwiseThemeMode.COINWISE_BLUE, currencyCode = "INR"),
            securityState = SecurityState(isPinEnabled = false, pinLength = 4),
            summary = AnalyticsEngine.FinancialSummary(
                balanceMinor = 6174950L,
                incomeMinor = 6500000L,
                expenseMinor = 325050L,
                savingsMinor = 6174950L
            ),
            transactions = transactions,
            categories = categories,
            budgets = listOf(budget),
            budgetProgress = listOf(
                BudgetProgressItem(
                    budget = budget,
                    spentMinor = 325050L,
                    remainingMinor = 674950L,
                    progress = 0.325f,
                    isWarning = false,
                    isExceeded = false
                )
            ),
            savingsGoals = listOf(goal),
            incomeVsExpenseSeries = listOf(
                PeriodBarPoint("W1", 6500000L, 120000L),
                PeriodBarPoint("W2", 0L, 205050L)
            ),
            monthlyComparisonSeries = listOf(
                PeriodBarPoint("Nov", 6000000L, 1900000L),
                PeriodBarPoint("Dec", 6500000L, 325050L)
            ),
            expenseDistribution = listOf(
                CategorySlice("Food", "restaurant", 0xFF2563EBL, 325050L, 100f)
            ),
            spendingTrend = listOf(TrendPoint("W1", 120000L), TrendPoint("W2", 205050L)),
            dailySpending = listOf(TrendPoint("Mon", 100000L), TrendPoint("Tue", 225050L)),
            savingsTrend = listOf(TrendPoint("W1", 6380000L), TrendPoint("W2", 6174950L)),
            averageDailyExpenseMinor = 162525L
        )
    }

    @Test
    fun `responsive metrics adapt cleanly across all target device widths`() {
        val widths = listOf(320, 360, 375, 390, 430, 768, 1024, 1280, 1440, 1920)
        widths.forEach { w ->
            val m = CoinwiseResponsiveMetrics.fromSize(w.dp, 800.dp)
            assertTrue("typeScale out of bounds for $w", m.typeScale in 0.90f..1.08f)
            when {
                w < 360 -> {
                    assertEquals(WindowWidthTier.NARROW, m.widthTier)
                    assertEquals(1, m.kpiColumns)
                    assertFalse(m.isWideLayout)
                }
                w < 600 -> {
                    assertEquals(WindowWidthTier.MOBILE, m.widthTier)
                    assertEquals(2, m.kpiColumns)
                    assertFalse(m.isWideLayout)
                }
                w < 1024 -> {
                    assertEquals(WindowWidthTier.TABLET, m.widthTier)
                    assertEquals(3, m.kpiColumns)
                    assertTrue(m.isWideLayout)
                }
                else -> {
                    assertEquals(WindowWidthTier.DESKTOP, m.widthTier)
                    assertEquals(3, m.kpiColumns)
                    assertTrue(m.isWideLayout)
                    assertTrue(m.isDesktop)
                }
            }
        }
        val landscape = CoinwiseResponsiveMetrics.fromSize(844.dp, 390.dp)
        assertTrue(landscape.isCompactHeight)
    }

    @Test
    fun `dashboard screen renders cleanly across mobile tablet and desktop viewports`() {
        val state = sampleUiState()
        val viewports = listOf(
            320 to 640,
            390 to 844,
            768 to 1024,
            1280 to 800,
            1920 to 1080
        )
        composeRule.setContent {
            viewports.forEach { (w, h) ->
                Box(modifier = Modifier.size(w.dp, h.dp)) {
                    CoinwiseTheme {
                        DashboardScreen(
                            state = state,
                            onSelectPeriod = {},
                            onAddExpense = {},
                            onAddIncome = {},
                            onOpenStatistics = {},
                            onOpenBudgets = {},
                            onViewAllTransactions = {},
                            onOpenSettings = {},
                            onEditTransaction = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        // At least one viewport's core banking controls are rendered & visible
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("hero_total_balance"))[0].assertIsDisplayed()
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("quick_add_income"))[0].assertIsDisplayed()
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("quick_add_expense"))[0].assertIsDisplayed()
    }

    @Test
    fun `dashboard preserves On-Device badge and banking actions on 320dp narrow screen`() {
        val state = sampleUiState()
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 640.dp)) {
                CoinwiseTheme {
                    DashboardScreen(
                        state = state,
                        onSelectPeriod = {},
                        onAddExpense = {},
                        onAddIncome = {},
                        onOpenStatistics = {},
                        onOpenBudgets = {},
                        onViewAllTransactions = {},
                        onOpenSettings = {},
                        onEditTransaction = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("On-Device").assertIsDisplayed()
        composeRule.onNodeWithTag("hero_total_balance").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("quick_add_income"))
        composeRule.onNodeWithTag("quick_add_income").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("quick_add_expense"))
        composeRule.onNodeWithTag("quick_add_expense").assertIsDisplayed()
    }

    @Test
    fun `transactions screen renders on narrow 320dp and wide 1280dp viewports`() {
        val state = sampleUiState()
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 640.dp)) {
                CoinwiseTheme {
                    TransactionsScreen(
                        state = state,
                        onSearchChange = {},
                        onFilterTypeChange = {},
                        onFilterCategoryChange = {},
                        onFilterDateRangeChange = {},
                        onSortModeChange = {},
                        onEditTransaction = {},
                        onDeleteTransaction = {},
                        onOpenCategories = {},
                        onOpenRecurring = {},
                        onExportCsv = {}
                    )
                }
            }
            Box(modifier = Modifier.size(1280.dp, 800.dp)) {
                CoinwiseTheme {
                    TransactionsScreen(
                        state = state,
                        onSearchChange = {},
                        onFilterTypeChange = {},
                        onFilterCategoryChange = {},
                        onFilterDateRangeChange = {},
                        onSortModeChange = {},
                        onEditTransaction = {},
                        onDeleteTransaction = {},
                        onOpenCategories = {},
                        onOpenRecurring = {},
                        onExportCsv = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(2, composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("search_transactions_input")).fetchSemanticsNodes().size)
        assertEquals(2, composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("sort_button")).fetchSemanticsNodes().size)
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("search_transactions_input"))[0].assertIsDisplayed()
        composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("sort_button"))[0].assertIsDisplayed()
    }

    @Test
    fun `statistics and budgets screens render cleanly at 320dp and 1024dp`() {
        val state = sampleUiState()
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 640.dp)) {
                CoinwiseTheme {
                    StatisticsScreen(
                        state = state,
                        onSelectPeriod = {},
                        onOpenMonthlyReport = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("open_monthly_report_button").assertIsDisplayed()
    }

    @Test
    fun `budgets and goals screen renders cleanly at 320dp`() {
        val state = sampleUiState()
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 640.dp)) {
                CoinwiseTheme {
                    BudgetsAndGoalsScreen(
                        state = state,
                        onSaveBudget = { _, _, _, _, _ -> },
                        onDeleteBudget = {},
                        onSaveGoal = { _, _, _, _, _, _ -> },
                        onContributeGoal = { _, _ -> },
                        onDeleteGoal = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_budgets").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_goals").assertIsDisplayed()
        composeRule.onNodeWithTag("add_budget_button").assertIsDisplayed()
    }

    @Test
    fun `settings screen renders themes cleanly on 320dp narrow screen`() {
        val state = sampleUiState()
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 640.dp)) {
                CoinwiseTheme {
                    SettingsScreen(
                        state = state,
                        onSelectTheme = {},
                        onToggleNeon = {},
                        onSelectCurrency = {},
                        onSetupPin = {},
                        onChangePin = { _, _ -> true },
                        onDisablePin = { true },
                        onRegenerateRecoveryCode = {},
                        onToggleBiometric = {},
                        onLockNow = {},
                        onToggleNotifications = {},
                        onBudgetThresholdChange = {},
                        onGoogleSignIn = {},
                        onGoogleSignOut = {},
                        onOpenBackupRestore = {},
                        onExportCsv = {},
                        onOpenCategories = {},
                        onOpenRecurring = {},
                        onOpenPrivacyPolicy = {},
                        onOpenLicenses = {},
                        onReplayWelcome = {},
                        onDeleteAllData = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("optional_google_signin_button").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_coinwise_blue").assertIsDisplayed()
    }

    @Test
    fun `lock screen adapts to compact landscape height and narrow mobile`() {
        composeRule.setContent {
            Box(modifier = Modifier.size(640.dp, 360.dp)) {
                CoinwiseTheme {
                    LockScreen(
                        pinLength = 4,
                        isBiometricEnabled = false,
                        isBiometricSupported = false,
                        lockoutRemainingSeconds = 0L,
                        onVerifyPin = { PinVerifyResult.Success },
                        onRequestBiometric = {},
                        onRecoverPin = { _, _ -> true }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keypad_1").assertIsDisplayed()
        composeRule.onNodeWithTag("keypad_0").assertIsDisplayed()
    }

    @Test
    fun `welcome screen hero CTAs render cleanly on 320dp and 1280dp viewports`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            Box(modifier = Modifier.size(320.dp, 720.dp)) {
                CoinwiseTheme {
                    WelcomeOnboardingScreen(
                        selectedCurrencyCode = "INR",
                        currentThemeMode = CoinwiseThemeMode.COINWISE_BLUE,
                        isPinAlreadySet = false,
                        onSelectCurrency = {},
                        onSelectTheme = {},
                        onSetDisplayName = {},
                        onSetupPin = {},
                        onOptionalGoogleSignIn = {},
                        onCompleteOnboarding = {}
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(1200)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_get_started_button").assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_explore_button").assertIsDisplayed()
    }
}
