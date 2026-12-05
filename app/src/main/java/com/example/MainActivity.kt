package com.example

import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.ui.screens.AddEditTransactionSheet
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.BudgetsAndGoalsScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.OpenSourceLicensesScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.RecurringTransactionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WelcomeOnboardingScreen
import com.example.ui.theme.CoinwiseTheme
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.CoinwiseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private object CoinwiseRoutes {
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val STATISTICS = "statistics"
    const val BUDGETS = "budgets"
    const val SETTINGS = "settings"
    const val BACKUP_RESTORE = "backup_restore"
    const val PRIVACY_POLICY = "privacy_policy"
    const val LICENSES = "licenses"
    const val MONTHLY_REPORT = "monthly_report"
    const val CATEGORIES = "categories"
    const val RECURRING = "recurring"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopTabs = listOf(
    BottomTab(CoinwiseRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomTab(CoinwiseRoutes.TRANSACTIONS, "Activity", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
    BottomTab(CoinwiseRoutes.STATISTICS, "Stats", Icons.Rounded.Analytics, Icons.Outlined.Analytics),
    BottomTab(CoinwiseRoutes.BUDGETS, "Budgets", Icons.Rounded.PieChart, Icons.Outlined.PieChart),
    BottomTab(CoinwiseRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CoinwiseViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val recoveryCode by viewModel.generatedRecoveryCode.collectAsStateWithLifecycle()
            val pendingPassphraseUri by viewModel.pendingPassphraseUri.collectAsStateWithLifecycle()

            CoinwiseTheme(
                themeMode = state.preferences.themeMode,
                neonEnabled = state.preferences.neonStateEnabled
            ) {
                CoinwiseRoot(
                    activity = this,
                    viewModel = viewModel,
                    recoveryCode = recoveryCode,
                    pendingPassphraseNeeded = pendingPassphraseUri != null
                )
            }
        }
    }
}

@Composable
private fun CoinwiseRoot(
    activity: FragmentActivity,
    viewModel: CoinwiseViewModel,
    recoveryCode: String?,
    pendingPassphraseNeeded: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: CoinwiseRoutes.HOME

    var showTxSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var pendingExportPassphrase by remember { mutableStateOf<String?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val pwd = pendingExportPassphrase
        pendingExportPassphrase = null
        if (uri != null && pwd != null) {
            viewModel.exportEncryptedBackup(uri, pwd)
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.inspectBackupFile(uri, null)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    fun launchCsvExport() {
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        exportCsvLauncher.launch("coinwise_transactions_$stamp.csv")
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(CoinwiseRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val rootStage = when {
        !state.isReady -> 0
        state.isAppLocked -> 1
        !state.preferences.hasCompletedOnboarding -> 2
        else -> 3
    }

    AnimatedContent(
        targetState = rootStage,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "rootTransition"
    ) { stage ->
        when (stage) {
            0 -> {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "COINWISE",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            1 -> {
                LockScreen(
                    pinLength = state.securityState.pinLength,
                    isBiometricEnabled = state.securityState.isBiometricEnabled,
                    isBiometricSupported = state.isBiometricSupported,
                    lockoutRemainingSeconds = state.lockoutRemainingSeconds,
                    onVerifyPin = viewModel::verifyPin,
                    onRequestBiometric = { viewModel.unlockWithBiometric(activity) },
                    onRecoverPin = viewModel::recoverPinWithCode
                )
            }
            2 -> {
                WelcomeOnboardingScreen(
                    selectedCurrencyCode = state.preferences.currencyCode,
                    currentThemeMode = state.preferences.themeMode,
                    isPinAlreadySet = state.securityState.isPinEnabled,
                    onSelectCurrency = viewModel::setCurrency,
                    onSelectTheme = viewModel::setThemeMode,
                    onSetDisplayName = viewModel::setCustomDisplayName,
                    onSetupPin = viewModel::setupPin,
                    onOptionalGoogleSignIn = { viewModel.signInWithGoogle(activity) },
                    onCompleteOnboarding = viewModel::completeOnboarding
                )
            }
            else -> {
            val isTopLevel = TopTabs.any { it.route == currentRoute }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 840.dp
                val metrics = LocalCoinwiseMetrics.current

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail && isTopLevel) {
                        NavigationRail(
                            header = {
                                FloatingActionButton(
                                    onClick = {
                                        editingTransaction = null
                                        sheetInitialType = TransactionType.EXPENSE
                                        showTxSheet = true
                                    },
                                    modifier = Modifier.testTag("fab_add_transaction")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add Transaction")
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                TopTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_${tab.route}")
                                    )
                                }
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        floatingActionButton = {
                            if (isTopLevel && !useNavRail) {
                                FloatingActionButton(
                                    onClick = {
                                        editingTransaction = null
                                        sheetInitialType = TransactionType.EXPENSE
                                        showTxSheet = true
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("fab_add_transaction")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add Transaction")
                                }
                            }
                        },
                        bottomBar = {
                            if (isTopLevel && !useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    tonalElevation = 6.dp
                                ) {
                                    TopTabs.forEach { tab ->
                                        val selected = currentRoute == tab.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTopTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontSize = if (metrics.isNarrowMobile) 10.sp else 11.sp
                                                )
                                            },
                                            alwaysShowLabel = true,
                                            modifier = Modifier.testTag("nav_${tab.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = CoinwiseRoutes.HOME,
                                enterTransition = { fadeIn() },
                                exitTransition = { fadeOut() }
                            ) {
                                composable(CoinwiseRoutes.HOME) {
                                    DashboardScreen(
                                        state = state,
                                        onSelectPeriod = viewModel::setSelectedPeriod,
                                        onAddExpense = {
                                            editingTransaction = null
                                            sheetInitialType = TransactionType.EXPENSE
                                            showTxSheet = true
                                        },
                                        onAddIncome = {
                                            editingTransaction = null
                                            sheetInitialType = TransactionType.INCOME
                                            showTxSheet = true
                                        },
                                        onOpenStatistics = { navigateTopTab(CoinwiseRoutes.STATISTICS) },
                                        onOpenBudgets = { navigateTopTab(CoinwiseRoutes.BUDGETS) },
                                        onViewAllTransactions = { navigateTopTab(CoinwiseRoutes.TRANSACTIONS) },
                                        onOpenSettings = { navigateTopTab(CoinwiseRoutes.SETTINGS) },
                                        onEditTransaction = { tx ->
                                            editingTransaction = tx
                                            sheetInitialType = tx.type
                                            showTxSheet = true
                                        }
                                    )
                                }

                                composable(CoinwiseRoutes.TRANSACTIONS) {
                                    TransactionsScreen(
                                        state = state,
                                        onSearchChange = viewModel::setSearchQuery,
                                        onFilterTypeChange = viewModel::setFilterType,
                                        onFilterCategoryChange = viewModel::setFilterCategory,
                                        onFilterDateRangeChange = viewModel::setFilterDateRange,
                                        onSortModeChange = viewModel::setSortMode,
                                        onEditTransaction = { tx ->
                                            editingTransaction = tx
                                            sheetInitialType = tx.type
                                            showTxSheet = true
                                        },
                                        onDeleteTransaction = viewModel::deleteTransaction,
                                        onOpenCategories = { navController.navigate(CoinwiseRoutes.CATEGORIES) },
                                        onOpenRecurring = { navController.navigate(CoinwiseRoutes.RECURRING) },
                                        onExportCsv = ::launchCsvExport
                                    )
                                }

                                composable(CoinwiseRoutes.STATISTICS) {
                                    StatisticsScreen(
                                        state = state,
                                        onSelectPeriod = viewModel::setSelectedPeriod,
                                        onOpenMonthlyReport = { navController.navigate(CoinwiseRoutes.MONTHLY_REPORT) }
                                    )
                                }

                                composable(CoinwiseRoutes.BUDGETS) {
                                    BudgetsAndGoalsScreen(
                                        state = state,
                                        onSaveBudget = viewModel::saveBudget,
                                        onDeleteBudget = viewModel::deleteBudget,
                                        onSaveGoal = viewModel::saveSavingsGoal,
                                        onContributeGoal = viewModel::contributeToGoal,
                                        onDeleteGoal = viewModel::deleteSavingsGoal
                                    )
                                }

                                composable(CoinwiseRoutes.SETTINGS) {
                                    SettingsScreen(
                                        state = state,
                                        onSelectTheme = viewModel::setThemeMode,
                                        onToggleNeon = viewModel::setNeonState,
                                        onSelectCurrency = viewModel::setCurrency,
                                        onSetupPin = viewModel::setupPin,
                                        onChangePin = viewModel::changePin,
                                        onDisablePin = viewModel::disablePin,
                                        onRegenerateRecoveryCode = viewModel::regenerateRecoveryCode,
                                        onToggleBiometric = viewModel::setBiometricEnabled,
                                        onLockNow = viewModel::lockNow,
                                        onToggleNotifications = viewModel::setNotificationsEnabled,
                                        onBudgetThresholdChange = viewModel::setBudgetAlertThreshold,
                                        onGoogleSignIn = { viewModel.signInWithGoogle(activity) },
                                        onGoogleSignOut = viewModel::signOutGoogle,
                                        onOpenBackupRestore = { navController.navigate(CoinwiseRoutes.BACKUP_RESTORE) },
                                        onExportCsv = ::launchCsvExport,
                                        onOpenCategories = { navController.navigate(CoinwiseRoutes.CATEGORIES) },
                                        onOpenRecurring = { navController.navigate(CoinwiseRoutes.RECURRING) },
                                        onOpenPrivacyPolicy = { navController.navigate(CoinwiseRoutes.PRIVACY_POLICY) },
                                        onOpenLicenses = { navController.navigate(CoinwiseRoutes.LICENSES) },
                                        onReplayWelcome = viewModel::replayOnboarding,
                                        onDeleteAllData = viewModel::deleteAllApplicationData
                                    )
                                }

                                composable(CoinwiseRoutes.BACKUP_RESTORE) {
                                    BackupRestoreScreen(
                                        state = state,
                                        pendingPassphraseNeeded = pendingPassphraseNeeded,
                                        onToggleAutoBackup = viewModel::setAutoBackupEnabled,
                                        onCreateSnapshotNow = viewModel::createSnapshotNow,
                                        onRequestManualExportWithPassphrase = { pwd ->
                                            pendingExportPassphrase = pwd
                                            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                            exportBackupLauncher.launch("coinwise_backup_$stamp.cwbackup")
                                        },
                                        onSelectBackupFileToRestore = {
                                            openBackupLauncher.launch(arrayOf("*/*"))
                                        },
                                        onSubmitRestorePassphrase = { pwd ->
                                            viewModel.pendingPassphraseUri.value?.let { uri ->
                                                viewModel.inspectBackupFile(uri, pwd)
                                            }
                                        },
                                        onDismissPassphrasePrompt = viewModel::dismissPassphrasePrompt,
                                        onInspectSnapshot = viewModel::inspectSnapshotForRestore,
                                        onConfirmRestorePreview = viewModel::confirmRestoreFromPreview,
                                        onDismissRestorePreview = viewModel::dismissRestorePreview,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(CoinwiseRoutes.PRIVACY_POLICY) {
                                    PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                                }

                                composable(CoinwiseRoutes.LICENSES) {
                                    OpenSourceLicensesScreen(onBack = { navController.popBackStack() })
                                }

                                composable(CoinwiseRoutes.MONTHLY_REPORT) {
                                    MonthlyReportScreen(
                                        report = state.monthlyReport,
                                        currencyCode = state.preferences.currencyCode,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(CoinwiseRoutes.CATEGORIES) {
                                    CategoriesScreen(
                                        categories = state.categories,
                                        onAddCategory = viewModel::addCategory,
                                        onRenameCategory = viewModel::renameCategory,
                                        onDeleteCategory = viewModel::deleteCategory,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(CoinwiseRoutes.RECURRING) {
                                    RecurringTransactionsScreen(
                                        items = state.recurringTransactions,
                                        currencyCode = state.preferences.currencyCode,
                                        onToggleActive = viewModel::toggleRecurring,
                                        onDelete = viewModel::deleteRecurring,
                                        onProcessNow = viewModel::processDueRecurringNow,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

    if (showTxSheet) {
        AddEditTransactionSheet(
            initialType = sheetInitialType,
            existingTransaction = editingTransaction,
            categories = state.categories,
            currencyCode = state.preferences.currencyCode,
            onDismiss = {
                showTxSheet = false
                editingTransaction = null
            },
            onSave = viewModel::saveTransaction,
            onDelete = viewModel::deleteTransaction,
            onCreateCategory = viewModel::addCategory
        )
    }

    if (recoveryCode != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissRecoveryCodeDialog,
            title = { Text("Save Your Recovery Code") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Store this one-time recovery code somewhere safe. It is the only way to reset your PIN offline if you forget it.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = recoveryCode,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::dismissRecoveryCodeDialog) {
                    Text("I Saved It")
                }
            }
        )
    }
}
