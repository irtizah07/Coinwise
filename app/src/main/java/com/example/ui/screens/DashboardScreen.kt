package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.domain.StatsPeriod
import com.example.ui.components.BankingAccentGreen
import com.example.ui.components.BankingBackground
import com.example.ui.components.BankingBorderColor
import com.example.ui.components.BankingCardWhite
import com.example.ui.components.BankingMetricsSummaryRow
import com.example.ui.components.BankingPrimaryGreen
import com.example.ui.components.BankingQuickActionTile
import com.example.ui.components.DateUtils
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.IncomeVsExpenseBarChart
import com.example.ui.components.MonthlyFinancialSummaryCard
import com.example.ui.components.PeriodSegmentedSelector
import com.example.ui.components.PremiumBankingCard
import com.example.ui.components.SingleMetricBarChart
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.TrendLineChart
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.CoinwiseUiState
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: CoinwiseUiState,
    onSelectPeriod: (StatsPeriod) -> Unit,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenBudgets: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val currency = state.preferences.currencyCode
    var showRemindersSheet by remember { mutableStateOf(false) }
    var overviewTab by remember { mutableIntStateOf(0) } // 0: Cash Flow, 1: Spending, 2: Categories, 3: Savings
    var isBalanceVisible by rememberSaveable { mutableStateOf(true) }

    val dashboardBg = if (ext.isDark) MaterialTheme.colorScheme.background else BankingBackground
    val cardSurface = if (ext.isDark) MaterialTheme.colorScheme.surface else BankingCardWhite
    val cardBorder = if (ext.isDark) ext.glassBorder else BankingBorderColor
    val bankingPrimary = if (ext.isDark) Color(0xFF4ADE80) else BankingPrimaryGreen

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(dashboardBg),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val metrics = LocalCoinwiseMetrics.current
            val isWideLayout = maxWidth >= 760.dp
            val containerMaxWidth = if (isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize()
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(
                    start = metrics.horizontalPadding,
                    end = metrics.horizontalPadding,
                    top = metrics.verticalPadding,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
            ) {
                // 1. Welcome Header (with text-only centered On-Device badge — no shield icon)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cardSurface,
                            border = BorderStroke(1.dp, cardBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(if (metrics.isNarrowMobile) 38.dp else 44.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_coinwise_logo),
                                contentDescription = "Coinwise Logo",
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                        Spacer(Modifier.width(if (metrics.isNarrowMobile) 8.dp else 12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting, ${state.activeGreetingName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = DateUtils.formatHeaderDate(System.currentTimeMillis()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ext.income.copy(alpha = 0.12f),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "On-Device",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.income,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = { showRemindersSheet = true },
                            modifier = Modifier.testTag("notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (state.alertCount > 0) {
                                        Badge { Text(state.alertCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Reminders and budget alerts"
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("header_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings"
                            )
                        }
                    }
                }

                // 2. Premium Banking Card, Summary Metrics, Quick Actions & Monthly Summary
                if (isWideLayout) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.08f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                PremiumBankingCard(
                                    totalBalanceMinor = state.summary.balanceMinor,
                                    currencyCode = currency,
                                    isBalanceVisible = isBalanceVisible,
                                    onToggleBalanceVisibility = { isBalanceVisible = !isBalanceVisible }
                                )
                                BankingMetricsSummaryRow(
                                    incomeMinor = state.summary.incomeMinor,
                                    expenseMinor = state.summary.expenseMinor,
                                    savingsMinor = state.summary.savingsMinor,
                                    currencyCode = currency,
                                    isBalanceVisible = isBalanceVisible,
                                    cardSurface = cardSurface,
                                    borderColor = cardBorder
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.92f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                BankingQuickActionsSection(
                                    cardSurface = cardSurface,
                                    cardBorder = cardBorder,
                                    bankingPrimary = bankingPrimary,
                                    onAddExpense = onAddExpense,
                                    onAddIncome = onAddIncome,
                                    onOpenStatistics = onOpenStatistics,
                                    onOpenBudgets = onOpenBudgets
                                )
                                MonthlyFinancialSummaryCard(
                                    report = state.monthlyReport,
                                    currencyCode = currency,
                                    isBalanceVisible = isBalanceVisible,
                                    cardSurface = cardSurface,
                                    borderColor = cardBorder,
                                    onViewDetails = onOpenStatistics
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(modifier = Modifier.weight(1.05f)) {
                                SpendingOverviewBankingCard(
                                    state = state,
                                    overviewTab = overviewTab,
                                    onTabChange = { overviewTab = it },
                                    onSelectPeriod = onSelectPeriod,
                                    currency = currency,
                                    cardSurface = cardSurface,
                                    cardBorder = cardBorder,
                                    bankingPrimary = bankingPrimary
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RecentTransactionsHeaderRow(
                                    onViewAllTransactions = onViewAllTransactions,
                                    bankingPrimary = bankingPrimary
                                )
                                RecentTransactionsContent(
                                    transactions = state.transactions,
                                    currency = currency,
                                    cardSurface = cardSurface,
                                    cardBorder = cardBorder,
                                    bankingPrimary = bankingPrimary,
                                    onEditTransaction = onEditTransaction
                                )
                            }
                        }
                    }
                } else {
                    // Mobile single-column layout
                    item {
                        PremiumBankingCard(
                            totalBalanceMinor = state.summary.balanceMinor,
                            currencyCode = currency,
                            isBalanceVisible = isBalanceVisible,
                            onToggleBalanceVisibility = { isBalanceVisible = !isBalanceVisible }
                        )
                    }

                    item {
                        BankingMetricsSummaryRow(
                            incomeMinor = state.summary.incomeMinor,
                            expenseMinor = state.summary.expenseMinor,
                            savingsMinor = state.summary.savingsMinor,
                            currencyCode = currency,
                            isBalanceVisible = isBalanceVisible,
                            cardSurface = cardSurface,
                            borderColor = cardBorder
                        )
                    }

                    item {
                        BankingQuickActionsSection(
                            cardSurface = cardSurface,
                            cardBorder = cardBorder,
                            bankingPrimary = bankingPrimary,
                            onAddExpense = onAddExpense,
                            onAddIncome = onAddIncome,
                            onOpenStatistics = onOpenStatistics,
                            onOpenBudgets = onOpenBudgets
                        )
                    }

                    item {
                        MonthlyFinancialSummaryCard(
                            report = state.monthlyReport,
                            currencyCode = currency,
                            isBalanceVisible = isBalanceVisible,
                            cardSurface = cardSurface,
                            borderColor = cardBorder,
                            onViewDetails = onOpenStatistics
                        )
                    }

                    item {
                        SpendingOverviewBankingCard(
                            state = state,
                            overviewTab = overviewTab,
                            onTabChange = { overviewTab = it },
                            onSelectPeriod = onSelectPeriod,
                            currency = currency,
                            cardSurface = cardSurface,
                            cardBorder = cardBorder,
                            bankingPrimary = bankingPrimary
                        )
                    }

                    item {
                        RecentTransactionsHeaderRow(
                            onViewAllTransactions = onViewAllTransactions,
                            bankingPrimary = bankingPrimary
                        )
                    }

                    item {
                        RecentTransactionsContent(
                            transactions = state.transactions,
                            currency = currency,
                            cardSurface = cardSurface,
                            cardBorder = cardBorder,
                            bankingPrimary = bankingPrimary,
                            onEditTransaction = onEditTransaction
                        )
                    }
                }
            }
        }
    }

    if (showRemindersSheet) {
        ModalBottomSheet(onDismissRequest = { showRemindersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Reminders & Budget Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                val warnings = state.budgetProgress.filter { it.isWarning || it.isExceeded }
                val upcomingRecurring = state.recurringTransactions.filter { it.isActive }
                if (warnings.isEmpty() && upcomingRecurring.isEmpty()) {
                    Text(
                        text = "No active alerts. Your budgets and recurring schedules look healthy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.textSecondary
                    )
                } else {
                    warnings.forEach { bp ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = (if (bp.isExceeded) ext.expense else ext.warning).copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    text = if (bp.isExceeded) "Budget Exceeded: ${bp.budget.categoryName}"
                                    else "Budget Warning: ${bp.budget.categoryName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (bp.isExceeded) ext.expense else ext.warning
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatMinor(bp.spentMinor, currency)} of ${CurrencyFormatter.formatMinor(bp.budget.limitMinor, currency)} spent",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    upcomingRecurring.take(5).forEach { rec ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.subtleSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${rec.frequency.label} • Next: ${DateUtils.formatShortDate(rec.nextDueEpochMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                Text(
                                    text = CurrencyFormatter.formatMinor(rec.amountMinor, currency),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoFontFamily,
                                    color = if (rec.type == TransactionType.INCOME) ext.income else ext.expense
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BankingQuickActionsSection(
    cardSurface: Color,
    cardBorder: Color,
    bankingPrimary: Color,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenBudgets: () -> Unit
) {
    val ext = LocalCoinwiseColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useTwoByTwo = maxWidth < 400.dp
            if (useTwoByTwo) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BankingQuickActionTile(
                            label = "Add Income",
                            icon = Icons.Rounded.Add,
                            accent = BankingAccentGreen,
                            cardSurface = cardSurface,
                            borderColor = cardBorder,
                            onClick = onAddIncome,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_income")
                        )
                        BankingQuickActionTile(
                            label = "Add Expense",
                            icon = Icons.Rounded.Remove,
                            accent = ext.expense,
                            cardSurface = cardSurface,
                            borderColor = cardBorder,
                            onClick = onAddExpense,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_add_expense")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BankingQuickActionTile(
                            label = "Statistics",
                            icon = Icons.Rounded.Analytics,
                            accent = bankingPrimary,
                            cardSurface = cardSurface,
                            borderColor = cardBorder,
                            onClick = onOpenStatistics,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_open_stats")
                        )
                        BankingQuickActionTile(
                            label = "Budgets",
                            icon = Icons.Rounded.PieChart,
                            accent = Color(0xFF8B5CF6),
                            cardSurface = cardSurface,
                            borderColor = cardBorder,
                            onClick = onOpenBudgets,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_open_budgets")
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BankingQuickActionTile(
                        label = "Add Income",
                        icon = Icons.Rounded.Add,
                        accent = BankingAccentGreen,
                        cardSurface = cardSurface,
                        borderColor = cardBorder,
                        onClick = onAddIncome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_income")
                    )
                    BankingQuickActionTile(
                        label = "Add Expense",
                        icon = Icons.Rounded.Remove,
                        accent = ext.expense,
                        cardSurface = cardSurface,
                        borderColor = cardBorder,
                        onClick = onAddExpense,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_expense")
                    )
                    BankingQuickActionTile(
                        label = "Statistics",
                        icon = Icons.Rounded.Analytics,
                        accent = bankingPrimary,
                        cardSurface = cardSurface,
                        borderColor = cardBorder,
                        onClick = onOpenStatistics,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_open_stats")
                    )
                    BankingQuickActionTile(
                        label = "Budgets",
                        icon = Icons.Rounded.PieChart,
                        accent = Color(0xFF8B5CF6),
                        cardSurface = cardSurface,
                        borderColor = cardBorder,
                        onClick = onOpenBudgets,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_open_budgets")
                    )
                }
            }
        }
    }
}

@Composable
private fun SpendingOverviewBankingCard(
    state: CoinwiseUiState,
    overviewTab: Int,
    onTabChange: (Int) -> Unit,
    onSelectPeriod: (StatsPeriod) -> Unit,
    currency: String,
    cardSurface: Color,
    cardBorder: Color,
    bankingPrimary: Color
) {
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(metrics.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Spending Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Interactive local analytics",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = BankingAccentGreen.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = bankingPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            PeriodSegmentedSelector(
                selected = state.selectedPeriod,
                onSelect = onSelectPeriod
            )
            Spacer(Modifier.height(10.dp))

            val tabs = listOf("Cash Flow", "Spending", "Categories", "Savings")
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoByTwoTabs = maxWidth < 330.dp
                if (twoByTwoTabs) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tabs.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEachIndexed { colIdx, title ->
                                    val idx = rowIdx * 2 + colIdx
                                    val selected = overviewTab == idx
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) BankingAccentGreen.copy(alpha = 0.14f) else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onTabChange(idx) }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                        ) {
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) bankingPrimary else ext.textSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            val selected = overviewTab == idx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) BankingAccentGreen.copy(alpha = 0.14f) else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onTabChange(idx) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) bankingPrimary else ext.textSecondary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            when (overviewTab) {
                0 -> IncomeVsExpenseBarChart(
                    data = state.incomeVsExpenseSeries,
                    currencyCode = currency
                )
                1 -> SingleMetricBarChart(
                    points = if (state.selectedPeriod == StatsPeriod.WEEKLY) state.dailySpending else state.spendingTrend,
                    barColor = ext.expense,
                    currencyCode = currency
                )
                2 -> ExpenseDonutChart(
                    slices = state.expenseDistribution,
                    currencyCode = currency
                )
                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TrendLineChart(
                        points = state.savingsTrend,
                        lineColor = BankingAccentGreen,
                        currencyCode = currency,
                        emptyMessage = "Add income and expenses to visualize your savings curve."
                    )
                    if (state.savingsGoals.isNotEmpty()) {
                        val topGoal = state.savingsGoals.first()
                        val pct = (topGoal.savedMinor.toFloat() / topGoal.targetMinor.coerceAtLeast(1L)).coerceIn(0f, 1f)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ext.subtleSurface
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(topGoal.title, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        "${(pct * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = MonoFontFamily,
                                        color = BankingAccentGreen
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = BankingAccentGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsHeaderRow(
    onViewAllTransactions: () -> Unit,
    bankingPrimary: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        TextButton(
            onClick = onViewAllTransactions,
            modifier = Modifier.testTag("view_all_transactions")
        ) {
            Text("View All", color = bankingPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RecentTransactionsContent(
    transactions: List<TransactionEntity>,
    currency: String,
    cardSurface: Color,
    cardBorder: Color,
    bankingPrimary: Color,
    onEditTransaction: (TransactionEntity) -> Unit
) {
    val ext = LocalCoinwiseColors.current
    if (transactions.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = cardSurface,
            border = BorderStroke(1.dp, cardBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = BankingAccentGreen.copy(alpha = 0.12f),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = bankingPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Your private vault ledger is ready",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap + or Add Expense/Income above to log your first entry. All data stays offline on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            transactions.take(5).forEach { tx ->
                AnimatedVisibility(visible = true) {
                    TransactionRowCard(
                        transaction = tx,
                        currencyCode = currency,
                        onClick = { onEditTransaction(tx) }
                    )
                }
            }
        }
    }
}
