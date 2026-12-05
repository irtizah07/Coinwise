package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.RecurringTransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.domain.MonthlyReport
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.DateUtils
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportScreen(
    report: MonthlyReport?,
    currencyCode: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Financial Report", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            if (report == null) {
                Text("No data available", modifier = Modifier.padding(24.dp))
            } else {
                val summaryCard: @Composable (Modifier) -> Unit = { cardMod ->
                    GlassCard(modifier = cardMod.fillMaxWidth(), highlightNeon = true) {
                        Text(
                            text = report.monthLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${report.transactionCount} local transactions analyzed",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        ReportRow("Total Income", CurrencyFormatter.formatMinor(report.totalIncomeMinor, currencyCode), ext.income)
                        ReportRow("Total Expenses", CurrencyFormatter.formatMinor(report.totalExpenseMinor, currencyCode), ext.expense)
                        ReportRow(
                            "Net Savings",
                            CurrencyFormatter.formatMinor(report.netSavingsMinor, currencyCode),
                            if (report.netSavingsMinor >= 0L) ext.income else ext.expense
                        )
                        ReportRow("Savings Rate", "${report.savingsRatePercent}%", MaterialTheme.colorScheme.primary)
                    }
                }

                val highlightsCard: @Composable (Modifier) -> Unit = { cardMod ->
                    GlassCard(modifier = cardMod.fillMaxWidth()) {
                        Text("Spending Highlights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        ReportRow(
                            "Highest Category",
                            report.highestCategoryName?.let {
                                "$it (${CurrencyFormatter.formatMinor(report.highestCategoryMinor, currencyCode)})"
                            } ?: "None",
                            ext.warning
                        )
                        ReportRow(
                            "Top Single Expense",
                            report.topExpenseTitle?.let {
                                "$it (${CurrencyFormatter.formatMinor(report.topExpenseMinor, currencyCode)})"
                            } ?: "None",
                            ext.expense
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = containerMaxWidth)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = metrics.horizontalPadding,
                        vertical = metrics.verticalPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing + 4.dp)
                ) {
                    if (metrics.isWideLayout) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(metrics.sectionSpacing)
                            ) {
                                summaryCard(Modifier.weight(1f).fillMaxHeight())
                                highlightsCard(Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    } else {
                        item { summaryCard(Modifier) }
                        item { highlightsCard(Modifier) }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Budget Performance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            if (report.budgetPerformances.isEmpty()) {
                                Text(
                                    text = "No budgets configured for ${report.monthLabel}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary
                                )
                            } else {
                                report.budgetPerformances.forEach { bp ->
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                bp.budget.categoryName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "${CurrencyFormatter.formatMinorCompact(bp.spentMinor, currencyCode)} / ${CurrencyFormatter.formatMinorCompact(bp.budget.limitMinor, currencyCode)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontFamily = MonoFontFamily,
                                                softWrap = false
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { bp.progress.coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(CircleShape),
                                            color = if (bp.isExceeded) ext.expense else if (bp.isWarning) ext.warning else ext.income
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
}

@Composable
private fun ReportRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    categories: List<CategoryEntity>,
    onAddCategory: (String, TransactionType, String, Long) -> Unit,
    onRenameCategory: (CategoryEntity, String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    val catCols = if (metrics.isWideLayout) 2 else 1
    var showCreateType by remember { mutableStateOf<TransactionType?>(null) }
    var renamingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (metrics.isNarrowMobile) "Categories" else "Manage Categories",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { showCreateType = TransactionType.EXPENSE },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Expense")
                    }
                    TextButton(
                        onClick = { showCreateType = TransactionType.INCOME },
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Income")
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = metrics.horizontalPadding,
                    vertical = metrics.verticalPadding
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
            ) {
                items(categories.chunked(catCols)) { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
                    ) {
                        rowCats.forEach { cat ->
                            val col = Color(cat.colorHex)
                            GlassCard(modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = col.copy(alpha = 0.16f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(CategoryIconMapper.iconFor(cat.iconKey), contentDescription = null, tint = col)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            cat.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${cat.type.label} • ${if (cat.isCustom) "Custom" else "Default"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.textSecondary
                                        )
                                    }
                                    IconButton(onClick = { renamingCategory = cat }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Rename", tint = ext.textSecondary)
                                    }
                                    if (cat.isCustom) {
                                        IconButton(onClick = { onDeleteCategory(cat) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ext.expense)
                                        }
                                    }
                                }
                            }
                        }
                        repeat(catCols - rowCats.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    showCreateType?.let { type ->
        CreateCategoryDialog(
            initialType = type,
            onDismiss = { showCreateType = null },
            onCreate = { name, t, icon, color ->
                onAddCategory(name, t, icon, color)
                showCreateType = null
            }
        )
    }

    renamingCategory?.let { cat ->
        var newName by remember(cat) { mutableStateOf(cat.name) }
        AlertDialog(
            onDismissRequest = { renamingCategory = null },
            title = { Text("Rename Category") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        onRenameCategory(cat, newName)
                        renamingCategory = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingCategory = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringTransactionsScreen(
    items: List<RecurringTransactionEntity>,
    currencyCode: String,
    onToggleActive: (RecurringTransactionEntity, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onProcessNow: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalCoinwiseColors.current
    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth
    val recCols = if (metrics.isWideLayout) 2 else 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (metrics.isNarrowMobile) "Recurring" else "Recurring Transactions",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = onProcessNow,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .heightIn(min = 44.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Run Due", style = MaterialTheme.typography.labelMedium)
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = containerMaxWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = metrics.horizontalPadding,
                    vertical = metrics.verticalPadding
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing + 2.dp)
            ) {
                if (items.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No recurring schedules yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Toggle \"Recurring Transaction\" when adding salary, rent, subscriptions, or bills.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(items.chunked(recCols)) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
                        ) {
                            rowItems.forEach { rec ->
                                GlassCard(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                rec.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${rec.frequency.label} • ${rec.categoryName} • Next: ${DateUtils.formatShortDate(rec.nextDueEpochMillis)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textSecondary
                                            )
                                            Text(
                                                CurrencyFormatter.formatMinor(rec.amountMinor, currencyCode),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = MonoFontFamily,
                                                color = if (rec.type == TransactionType.INCOME) ext.income else ext.expense
                                            )
                                        }
                                        Switch(
                                            checked = rec.isActive,
                                            onCheckedChange = { onToggleActive(rec, it) }
                                        )
                                        IconButton(onClick = { onDelete(rec.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete recurring", tint = ext.textSecondary)
                                        }
                                    }
                                }
                            }
                            repeat(recCols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
