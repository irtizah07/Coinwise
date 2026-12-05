package com.example.domain

import com.example.data.local.BudgetEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class StatsPeriod(val label: String) {
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

data class PeriodBarPoint(
    val label: String,
    val incomeMinor: Long,
    val expenseMinor: Long
)

data class CategorySlice(
    val categoryName: String,
    val iconKey: String,
    val colorHex: Long,
    val amountMinor: Long,
    val percentage: Float
)

data class TrendPoint(
    val label: String,
    val amountMinor: Long
)

data class SmartInsight(
    val id: String,
    val title: String,
    val description: String,
    val badge: String,
    val isPositive: Boolean
)

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val spentMinor: Long,
    val remainingMinor: Long,
    val progress: Float,
    val isWarning: Boolean,
    val isExceeded: Boolean
)

data class MonthlyReport(
    val monthLabel: String,
    val monthKey: String,
    val totalIncomeMinor: Long,
    val totalExpenseMinor: Long,
    val netSavingsMinor: Long,
    val savingsRatePercent: Int,
    val transactionCount: Int,
    val highestCategoryName: String?,
    val highestCategoryMinor: Long,
    val topExpenseTitle: String?,
    val topExpenseMinor: Long,
    val budgetPerformances: List<BudgetProgressItem>
)

object AnalyticsEngine {

    fun currentMonthKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(nowMillis))

    fun monthKeyFor(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(epochMillis))

    fun filterByPeriod(
        transactions: List<TransactionEntity>,
        period: StatsPeriod,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TransactionEntity> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val startMillis = when (period) {
            StatsPeriod.WEEKLY -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.add(Calendar.DAY_OF_YEAR, -6)
                cal.timeInMillis
            }
            StatsPeriod.MONTHLY -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            StatsPeriod.YEARLY -> {
                cal.set(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
        }
        return transactions.filter { it.dateEpochMillis >= startMillis }
    }

    fun computeTotals(transactions: List<TransactionEntity>, goals: List<SavingsGoalEntity>): FinancialSummary {
        var totalIncome = 0L
        var totalExpense = 0L
        for (tx in transactions) {
            if (tx.type == TransactionType.INCOME) totalIncome += tx.amountMinor
            else totalExpense += tx.amountMinor
        }
        val netBalance = totalIncome - totalExpense
        val goalSaved = goals.sumOf { it.savedMinor }
        val netSavings = (totalIncome - totalExpense).coerceAtLeast(0L)
        return FinancialSummary(
            balanceMinor = netBalance,
            incomeMinor = totalIncome,
            expenseMinor = totalExpense,
            savingsMinor = if (goalSaved > 0L) goalSaved else netSavings
        )
    }

    data class FinancialSummary(
        val balanceMinor: Long,
        val incomeMinor: Long,
        val expenseMinor: Long,
        val savingsMinor: Long
    )

    fun buildIncomeVsExpenseSeries(
        transactions: List<TransactionEntity>,
        period: StatsPeriod,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PeriodBarPoint> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return when (period) {
            StatsPeriod.WEEKLY -> {
                val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
                val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val grouped = transactions.groupBy { keyFmt.format(Date(it.dateEpochMillis)) }
                (6 downTo 0).map { offset ->
                    val c = Calendar.getInstance().apply {
                        timeInMillis = nowMillis
                        add(Calendar.DAY_OF_YEAR, -offset)
                    }
                    val key = keyFmt.format(c.time)
                    val list = grouped[key].orEmpty()
                    PeriodBarPoint(
                        label = dayFmt.format(c.time),
                        incomeMinor = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor },
                        expenseMinor = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    )
                }
            }
            StatsPeriod.MONTHLY -> {
                // 4 week buckets within current month
                val monthKey = currentMonthKey(nowMillis)
                val monthTx = transactions.filter { monthKeyFor(it.dateEpochMillis) == monthKey }
                val buckets = Array(4) { mutableListOf<TransactionEntity>() }
                val c = Calendar.getInstance()
                for (tx in monthTx) {
                    c.timeInMillis = tx.dateEpochMillis
                    val day = c.get(Calendar.DAY_OF_MONTH)
                    val idx = ((day - 1) / 7).coerceIn(0, 3)
                    buckets[idx].add(tx)
                }
                buckets.mapIndexed { idx, list ->
                    PeriodBarPoint(
                        label = "W${idx + 1}",
                        incomeMinor = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor },
                        expenseMinor = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
                    )
                }
            }
            StatsPeriod.YEARLY -> {
                buildMonthlyComparisonSeries(transactions, monthsCount = 6, nowMillis = nowMillis)
            }
        }
    }

    fun buildMonthlyComparisonSeries(
        transactions: List<TransactionEntity>,
        monthsCount: Int = 6,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PeriodBarPoint> {
        val labelFmt = SimpleDateFormat("MMM", Locale.getDefault())
        val keyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val grouped = transactions.groupBy { keyFmt.format(Date(it.dateEpochMillis)) }
        return ((monthsCount - 1) downTo 0).map { offset ->
            val c = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -offset)
            }
            val key = keyFmt.format(c.time)
            val list = grouped[key].orEmpty()
            PeriodBarPoint(
                label = labelFmt.format(c.time),
                incomeMinor = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor },
                expenseMinor = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
            )
        }
    }

    fun buildDailySpendingSeries(
        transactions: List<TransactionEntity>,
        days: Int = 7,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TrendPoint> {
        val labelFmt = SimpleDateFormat("dd", Locale.getDefault())
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val grouped = transactions.filter { it.type == TransactionType.EXPENSE }
            .groupBy { keyFmt.format(Date(it.dateEpochMillis)) }
        return ((days - 1) downTo 0).map { offset ->
            val c = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = keyFmt.format(c.time)
            TrendPoint(
                label = labelFmt.format(c.time),
                amountMinor = grouped[key].orEmpty().sumOf { it.amountMinor }
            )
        }
    }

    fun buildExpenseDistribution(transactions: List<TransactionEntity>): List<CategorySlice> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
        val total = expenses.sumOf { it.amountMinor }
        if (total <= 0L) return emptyList()
        return expenses.groupBy { it.categoryName }
            .map { (name, items) ->
                val sum = items.sumOf { it.amountMinor }
                val sample = items.first()
                CategorySlice(
                    categoryName = name,
                    iconKey = sample.categoryIcon,
                    colorHex = sample.categoryColorHex,
                    amountMinor = sum,
                    percentage = (sum.toFloat() / total.toFloat()) * 100f
                )
            }
            .sortedByDescending { it.amountMinor }
    }

    fun buildSpendingTrend(
        transactions: List<TransactionEntity>,
        period: StatsPeriod,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TrendPoint> {
        val series = buildIncomeVsExpenseSeries(transactions, period, nowMillis)
        return series.map { TrendPoint(label = it.label, amountMinor = it.expenseMinor) }
    }

    fun buildSavingsTrend(
        transactions: List<TransactionEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TrendPoint> {
        val monthly = buildMonthlyComparisonSeries(transactions, monthsCount = 6, nowMillis = nowMillis)
        var cumulative = 0L
        return monthly.map { point ->
            cumulative += (point.incomeMinor - point.expenseMinor)
            TrendPoint(label = point.label, amountMinor = cumulative.coerceAtLeast(0L))
        }
    }

    fun averageDailyExpenseMinor(
        transactions: List<TransactionEntity>,
        period: StatsPeriod,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val filtered = filterByPeriod(transactions, period, nowMillis)
            .filter { it.type == TransactionType.EXPENSE }
        if (filtered.isEmpty()) return 0L
        val total = filtered.sumOf { it.amountMinor }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val days = when (period) {
            StatsPeriod.WEEKLY -> 7
            StatsPeriod.MONTHLY -> cal.get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
            StatsPeriod.YEARLY -> cal.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
        }
        return total / days
    }

    fun computeBudgetProgress(
        budgets: List<BudgetEntity>,
        transactions: List<TransactionEntity>,
        alertThresholdPercent: Int = 80
    ): List<BudgetProgressItem> {
        return budgets.map { budget ->
            val monthExpenses = transactions.filter {
                it.type == TransactionType.EXPENSE && monthKeyFor(it.dateEpochMillis) == budget.monthKey
            }
            val spent = if (budget.categoryId == null) {
                monthExpenses.sumOf { it.amountMinor }
            } else {
                monthExpenses.filter { it.categoryId == budget.categoryId || it.categoryName == budget.categoryName }
                    .sumOf { it.amountMinor }
            }
            val limit = budget.limitMinor.coerceAtLeast(1L)
            val progress = (spent.toFloat() / limit.toFloat()).coerceAtLeast(0f)
            val pct = (progress * 100f).toInt()
            BudgetProgressItem(
                budget = budget,
                spentMinor = spent,
                remainingMinor = budget.limitMinor - spent,
                progress = progress,
                isWarning = pct in alertThresholdPercent..99,
                isExceeded = spent > budget.limitMinor
            )
        }
    }

    fun generateLocalInsights(
        transactions: List<TransactionEntity>,
        currencyCode: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<SmartInsight> {
        if (transactions.isEmpty()) return emptyList()

        val thisMonthKey = currentMonthKey(nowMillis)
        val prevCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.MONTH, -1)
        }
        val prevMonthKey = monthKeyFor(prevCal.timeInMillis)

        val thisMonthTx = transactions.filter { monthKeyFor(it.dateEpochMillis) == thisMonthKey }
        val prevMonthTx = transactions.filter { monthKeyFor(it.dateEpochMillis) == prevMonthKey }

        val thisIncome = thisMonthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
        val thisExpense = thisMonthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
        val prevExpense = prevMonthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }

        val insights = mutableListOf<SmartInsight>()

        // 1. Highest spending category this month
        val topCategory = buildExpenseDistribution(thisMonthTx).firstOrNull()
        if (topCategory != null) {
            insights += SmartInsight(
                id = "top_cat",
                title = "Top Spending Category",
                description = "${topCategory.categoryName} accounts for ${topCategory.percentage.toInt()}% (${CurrencyFormatter.formatMinor(topCategory.amountMinor, currencyCode)}) of your spending this month.",
                badge = topCategory.categoryName,
                isPositive = false
            )
        }

        // 2. Month-over-month spending comparison
        if (prevExpense > 0L && thisExpense > 0L) {
            val diff = thisExpense - prevExpense
            val pctChange = ((kotlin.math.abs(diff).toDouble() / prevExpense.toDouble()) * 100.0).toInt()
            val lower = diff <= 0L
            insights += SmartInsight(
                id = "mom_delta",
                title = if (lower) "Spending Down vs Last Month" else "Spending Up vs Last Month",
                description = if (lower) {
                    "You spent $pctChange% less so far this month compared to last month."
                } else {
                    "Your spending is $pctChange% higher than last month's total."
                },
                badge = "${if (lower) "-" else "+"}$pctChange%",
                isPositive = lower
            )
        }

        // 3. Average daily spending
        val avgDaily = averageDailyExpenseMinor(transactions, StatsPeriod.MONTHLY, nowMillis)
        if (avgDaily > 0L) {
            insights += SmartInsight(
                id = "avg_daily",
                title = "Average Daily Expense",
                description = "You spend an average of ${CurrencyFormatter.formatMinor(avgDaily, currencyCode)} per day this month.",
                badge = "Daily Avg",
                isPositive = true
            )
        }

        // 4. Net savings this month
        val netSavings = thisIncome - thisExpense
        if (thisIncome > 0L || thisExpense > 0L) {
            insights += SmartInsight(
                id = "net_savings",
                title = if (netSavings >= 0L) "Monthly Savings Surplus" else "Monthly Deficit",
                description = if (netSavings >= 0L) {
                    "You saved ${CurrencyFormatter.formatMinor(netSavings, currencyCode)} this month."
                } else {
                    "Expenses exceed income by ${CurrencyFormatter.formatMinor(kotlin.math.abs(netSavings), currencyCode)} this month."
                },
                badge = CurrencyFormatter.formatMinorCompact(netSavings, currencyCode),
                isPositive = netSavings >= 0L
            )
        }

        // 5. Most expensive transaction
        val topTx = thisMonthTx.filter { it.type == TransactionType.EXPENSE }.maxByOrNull { it.amountMinor }
        if (topTx != null) {
            insights += SmartInsight(
                id = "top_tx",
                title = "Largest Expense",
                description = "\"${topTx.title}\" (${topTx.categoryName}) at ${CurrencyFormatter.formatMinor(topTx.amountMinor, currencyCode)}.",
                badge = CurrencyFormatter.formatMinorCompact(topTx.amountMinor, currencyCode),
                isPositive = false
            )
        }

        return insights
    }

    fun generateMonthlyReport(
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        monthKey: String = currentMonthKey(),
        alertThresholdPercent: Int = 80
    ): MonthlyReport {
        val monthTx = transactions.filter { monthKeyFor(it.dateEpochMillis) == monthKey }
        val income = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amountMinor }
        val expense = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountMinor }
        val net = income - expense
        val rate = if (income > 0L) (((income - expense).toDouble() / income.toDouble()) * 100.0).toInt() else 0
        val dist = buildExpenseDistribution(monthTx)
        val topCat = dist.firstOrNull()
        val topExpense = monthTx.filter { it.type == TransactionType.EXPENSE }.maxByOrNull { it.amountMinor }
        val monthBudgets = budgets.filter { it.monthKey == monthKey }
        val budgetPerf = computeBudgetProgress(monthBudgets, transactions, alertThresholdPercent)

        val parsed = try {
            SimpleDateFormat("yyyy-MM", Locale.US).parse(monthKey)
        } catch (_: Exception) {
            null
        }
        val label = if (parsed != null) SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(parsed) else monthKey

        return MonthlyReport(
            monthLabel = label,
            monthKey = monthKey,
            totalIncomeMinor = income,
            totalExpenseMinor = expense,
            netSavingsMinor = net,
            savingsRatePercent = rate,
            transactionCount = monthTx.size,
            highestCategoryName = topCat?.categoryName,
            highestCategoryMinor = topCat?.amountMinor ?: 0L,
            topExpenseTitle = topExpense?.title,
            topExpenseMinor = topExpense?.amountMinor ?: 0L,
            budgetPerformances = budgetPerf
        )
    }
}
