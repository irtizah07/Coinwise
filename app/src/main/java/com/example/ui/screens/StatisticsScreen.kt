package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionType
import com.example.domain.AnalyticsEngine
import com.example.domain.CurrencyFormatter
import com.example.domain.StatsPeriod
import com.example.ui.components.ExpenseDonutChart
import com.example.ui.components.IncomeVsExpenseBarChart
import com.example.ui.components.PeriodSegmentedSelector
import com.example.ui.components.SingleMetricBarChart
import com.example.ui.components.TrendLineChart
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.CoinwiseUiState

@Composable
fun StatisticsScreen(
    state: CoinwiseUiState,
    onSelectPeriod: (StatsPeriod) -> Unit,
    onOpenMonthlyReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val currency = state.preferences.currencyCode
    var trendAsBar by remember { mutableStateOf(false) }

    val periodTransactions = remember(state.transactions, state.selectedPeriod) {
        AnalyticsEngine.filterByPeriod(state.transactions, state.selectedPeriod)
    }
    val periodIncome = remember(periodTransactions) {
        periodTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
    }
    val periodExpense = remember(periodTransactions) {
        periodTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
    }
    val netSavings = periodIncome - periodExpense
    val highestExpense = remember(periodTransactions) {
        periodTransactions.filter { it.type == TransactionType.EXPENSE }.maxByOrNull { it.amountMinor }
    }
    val mostUsedCategory = remember(periodTransactions) {
        periodTransactions.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryName }
            .maxByOrNull { it.value.size }?.key
    }

    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth

    val kpiItems = listOf(
        Triple("Total Income", CurrencyFormatter.formatMinorCompact(periodIncome, currency), ext.income) to null,
        Triple("Total Expenses", CurrencyFormatter.formatMinorCompact(periodExpense, currency), ext.expense) to null,
        Triple("Net Savings", CurrencyFormatter.formatMinorCompact(netSavings, currency), if (netSavings >= 0L) ext.income else ext.expense) to null,
        Triple("Avg Daily Spend", CurrencyFormatter.formatMinorCompact(state.averageDailyExpenseMinor, currency), MaterialTheme.colorScheme.primary) to null,
        Triple(
            "Highest Expense",
            highestExpense?.let { CurrencyFormatter.formatMinorCompact(it.amountMinor, currency) } ?: "—",
            ext.warning
        ) to highestExpense?.title,
        Triple("Top Category", mostUsedCategory ?: "—", Color(0xFF8B5CF6)) to null
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = containerMaxWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = metrics.horizontalPadding,
                end = metrics.horizontalPadding,
                top = metrics.verticalPadding,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Statistics",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "100% on-device analytics & insights",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenMonthlyReport,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("open_monthly_report_button")
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Report", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }

            item {
                PeriodSegmentedSelector(
                    selected = state.selectedPeriod,
                    onSelect = onSelectPeriod
                )
            }

            // A. Financial Summary Grid (6 KPIs, 1 col <340dp, 2 col mobile, 3 col wide)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    kpiItems.chunked(metrics.kpiColumns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (triple, subtitle) ->
                                SummaryStatTile(
                                    label = triple.first,
                                    value = triple.second,
                                    accent = triple.third,
                                    subtitle = subtitle,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(metrics.kpiColumns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (metrics.isWideLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        IncomeVsExpenseStatCard(state, currency, Modifier.weight(1f))
                        ExpenseDistributionStatCard(state, currency, Modifier.weight(1f))
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        SpendingTrendsStatCard(state, currency, trendAsBar, { trendAsBar = !trendAsBar }, Modifier.weight(1f))
                        DailySpendingStatCard(state, currency, Modifier.weight(1f))
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        MonthlyComparisonStatCard(state, currency, Modifier.weight(1f))
                        SavingsProgressStatCard(state, currency, Modifier.weight(1f))
                    }
                }
            } else {
                item { IncomeVsExpenseStatCard(state, currency, Modifier.fillMaxWidth()) }
                item { ExpenseDistributionStatCard(state, currency, Modifier.fillMaxWidth()) }
                item { SpendingTrendsStatCard(state, currency, trendAsBar, { trendAsBar = !trendAsBar }, Modifier.fillMaxWidth()) }
                item { DailySpendingStatCard(state, currency, Modifier.fillMaxWidth()) }
                item { MonthlyComparisonStatCard(state, currency, Modifier.fillMaxWidth()) }
                item { SavingsProgressStatCard(state, currency, Modifier.fillMaxWidth()) }
            }

            // D. Smart Financial Insights (100% locally computed)
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Smart Financial Insights",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Calculated locally — zero data leaves your device",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (state.smartInsights.isEmpty()) {
                        Text(
                            text = "Add a few transactions to unlock local spending insights and month-over-month comparisons.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            state.smartInsights.forEach { insight ->
                                val badgeColor = if (insight.isPositive) ext.income else ext.warning
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ext.subtleSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = insight.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = badgeColor.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = insight.badge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = badgeColor,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = insight.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onOpenMonthlyReport,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open Full Monthly Financial Report")
                }
            }
        }
    }
}

@Composable
private fun IncomeVsExpenseStatCard(
    state: CoinwiseUiState,
    currency: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    GlassCard(modifier = modifier, highlightNeon = true) {
        Text(
            text = "Income vs Expense",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap any bar group to inspect exact values",
            style = MaterialTheme.typography.bodySmall,
            color = ext.textSecondary
        )
        Spacer(Modifier.height(12.dp))
        IncomeVsExpenseBarChart(
            data = state.incomeVsExpenseSeries,
            currencyCode = currency
        )
    }
}

@Composable
private fun ExpenseDistributionStatCard(
    state: CoinwiseUiState,
    currency: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    GlassCard(modifier = modifier) {
        Text(
            text = "Expense Distribution",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tap a slice or category row for exact breakdown",
            style = MaterialTheme.typography.bodySmall,
            color = ext.textSecondary
        )
        Spacer(Modifier.height(14.dp))
        ExpenseDonutChart(
            slices = state.expenseDistribution,
            currencyCode = currency
        )
    }
}

@Composable
private fun SpendingTrendsStatCard(
    state: CoinwiseUiState,
    currency: String,
    trendAsBar: Boolean,
    onToggleTrend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Spending Trends",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track how spending changes over time",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
            TextButton(
                onClick = onToggleTrend,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (trendAsBar) "Line" else "Bar", maxLines = 1)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (trendAsBar) {
            SingleMetricBarChart(
                points = state.spendingTrend,
                barColor = ext.expense,
                currencyCode = currency
            )
        } else {
            TrendLineChart(
                points = state.spendingTrend,
                lineColor = ext.expense,
                currencyCode = currency
            )
        }
    }
}

@Composable
private fun DailySpendingStatCard(
    state: CoinwiseUiState,
    currency: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Text(
            text = "Daily Spending (Last 7 Days)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        SingleMetricBarChart(
            points = state.dailySpending,
            barColor = MaterialTheme.colorScheme.primary,
            currencyCode = currency,
            emptyMessage = "No daily expenses logged in the past 7 days."
        )
    }
}

@Composable
private fun MonthlyComparisonStatCard(
    state: CoinwiseUiState,
    currency: String,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier) {
        Text(
            text = "Monthly Comparison (6 Months)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        IncomeVsExpenseBarChart(
            data = state.monthlyComparisonSeries,
            currencyCode = currency
        )
    }
}

@Composable
private fun SavingsProgressStatCard(
    state: CoinwiseUiState,
    currency: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Savings Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Cumulative net savings & goal milestones",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
            Icon(Icons.Rounded.ShowChart, contentDescription = null, tint = ext.income)
        }
        Spacer(Modifier.height(12.dp))
        TrendLineChart(
            points = state.savingsTrend,
            lineColor = ext.income,
            currencyCode = currency,
            emptyMessage = "Record income and expenses to see your cumulative savings trajectory."
        )
        if (state.savingsGoals.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            state.savingsGoals.forEach { goal ->
                val pct = (goal.savedMinor.toFloat() / goal.targetMinor.coerceAtLeast(1L)).coerceIn(0f, 1f)
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${CurrencyFormatter.formatMinorCompact(goal.savedMinor, currency)} / ${CurrencyFormatter.formatMinorCompact(goal.targetMinor, currency)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = Color(goal.colorHex)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatTile(
    label: String,
    value: String,
    accent: Color,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        contentPadding = 14.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
