package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.SavingsGoalEntity
import com.example.data.local.TransactionType
import com.example.domain.AnalyticsEngine
import com.example.domain.BudgetProgressItem
import com.example.domain.CurrencyFormatter
import com.example.ui.components.DateUtils
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.CoinwiseUiState

@Composable
fun BudgetsAndGoalsScreen(
    state: CoinwiseUiState,
    onSaveBudget: (existingId: Long, categoryId: Long?, categoryName: String, limitMinor: Long, monthKey: String) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onSaveGoal: (existingId: Long, title: String, targetMinor: Long, savedMinor: Long, targetDateMillis: Long?, colorHex: Long) -> Unit,
    onContributeGoal: (SavingsGoalEntity, Long) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val currency = state.preferences.currencyCode
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Budgets, 1 = Savings Goals
    var showAddBudgetDialog by remember { mutableStateOf(false) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var contributingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val currentMonthKey = remember { AnalyticsEngine.currentMonthKey() }
    val currentMonthBudgets = remember(state.budgetProgress, currentMonthKey) {
        state.budgetProgress.filter { it.budget.monthKey == currentMonthKey }
    }

    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = containerMaxWidth)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeTab == 0) "Budgets" else "Savings Goals",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeTab == 0) "Monthly limits & spending alerts"
                        else "Track targets & contributions",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = { if (activeTab == 0) showAddBudgetDialog = true else showAddGoalDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(if (activeTab == 0) "add_budget_button" else "add_goal_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (activeTab == 0) "New Budget" else "New Goal",
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = {
                        Text(
                            "Budgets (${currentMonthBudgets.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("tab_budgets")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = {
                        Text(
                            "Savings Goals (${state.savingsGoals.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("tab_goals")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = metrics.horizontalPadding,
                    end = metrics.horizontalPadding,
                    top = metrics.sectionSpacing,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
            ) {
                if (activeTab == 0) {
                    if (currentMonthBudgets.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ext.subtleSurface,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PieChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("No budgets set for this month", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Set an overall monthly limit or category-specific spending cap to receive early warnings.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else if (metrics.isWideLayout) {
                        items(currentMonthBudgets.chunked(2), key = { it.first().budget.id }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { item ->
                                    BudgetProgressCard(
                                        item = item,
                                        currencyCode = currency,
                                        onDelete = { onDeleteBudget(item.budget.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(currentMonthBudgets, key = { it.budget.id }) { item ->
                            BudgetProgressCard(
                                item = item,
                                currencyCode = currency,
                                onDelete = { onDeleteBudget(item.budget.id) }
                            )
                        }
                    }
                } else {
                    if (state.savingsGoals.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ext.subtleSurface,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Savings, contentDescription = null, tint = ext.income)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("No savings goals yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Create an emergency fund, travel, or gadget goal and track every contribution locally.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else if (metrics.isWideLayout) {
                        items(state.savingsGoals.chunked(2), key = { it.first().id }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { goal ->
                                    SavingsGoalCard(
                                        goal = goal,
                                        currencyCode = currency,
                                        onContribute = { contributingGoal = goal },
                                        onDelete = { onDeleteGoal(goal.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(state.savingsGoals, key = { it.id }) { goal ->
                            SavingsGoalCard(
                                goal = goal,
                                currencyCode = currency,
                                onContribute = { contributingGoal = goal },
                                onDelete = { onDeleteGoal(goal.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddBudgetDialog) {
        AddBudgetDialog(
            expenseCategories = state.categories.filter { it.type == TransactionType.EXPENSE },
            currencyCode = currency,
            monthKey = currentMonthKey,
            onDismiss = { showAddBudgetDialog = false },
            onSave = { catId, catName, limitMinor ->
                onSaveBudget(0L, catId, catName, limitMinor, currentMonthKey)
                showAddBudgetDialog = false
            }
        )
    }

    if (showAddGoalDialog) {
        AddGoalDialog(
            currencyCode = currency,
            onDismiss = { showAddGoalDialog = false },
            onSave = { title, targetMinor, initialMinor, targetDate, colorHex ->
                onSaveGoal(0L, title, targetMinor, initialMinor, targetDate, colorHex)
                showAddGoalDialog = false
            }
        )
    }

    contributingGoal?.let { goal ->
        ContributeGoalDialog(
            goal = goal,
            currencyCode = currency,
            onDismiss = { contributingGoal = null },
            onContribute = { amount ->
                onContributeGoal(goal, amount)
                contributingGoal = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetProgressCard(
    item: BudgetProgressItem,
    currencyCode: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val animProgress by animateFloatAsState(
        targetValue = item.progress.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "budgetProg"
    )
    val statusColor = when {
        item.isExceeded -> ext.expense
        item.isWarning -> ext.warning
        else -> MaterialTheme.colorScheme.primary
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.budget.categoryName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    if (item.isExceeded || item.isWarning) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.16f),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = statusColor, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (item.isExceeded) "Exceeded" else "Near Limit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "${CurrencyFormatter.formatMinor(item.spentMinor, currencyCode)} spent of ${CurrencyFormatter.formatMinor(item.budget.limitMinor, currencyCode)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete budget", tint = ext.textSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = statusColor,
            trackColor = ext.subtleSurface
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (item.remainingMinor >= 0L) "Remaining: ${CurrencyFormatter.formatMinor(item.remainingMinor, currencyCode)}"
                else "Over by: ${CurrencyFormatter.formatMinor(-item.remainingMinor, currencyCode)}",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                color = if (item.remainingMinor >= 0L) ext.income else ext.expense,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(item.progress * 100f).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = statusColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SavingsGoalCard(
    goal: SavingsGoalEntity,
    currencyCode: String,
    onContribute: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val rawProg = (goal.savedMinor.toFloat() / goal.targetMinor.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    val animProg by animateFloatAsState(rawProg, tween(650), label = "goalProg")
    val color = Color(goal.colorHex)
    val remaining = (goal.targetMinor - goal.savedMinor).coerceAtLeast(0L)

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                CircularProgressIndicator(
                    progress = { animProg },
                    modifier = Modifier.fillMaxSize(),
                    color = color,
                    trackColor = ext.subtleSurface,
                    strokeWidth = 6.dp,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${(rawProg * 100f).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${CurrencyFormatter.formatMinor(goal.savedMinor, currencyCode)} / ${CurrencyFormatter.formatMinor(goal.targetMinor, currencyCode)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = MonoFontFamily
                )
                Text(
                    text = buildString {
                        append(if (remaining == 0L) "Goal Reached!" else "${CurrencyFormatter.formatMinor(remaining, currencyCode)} to go")
                        if (goal.targetDateMillis != null) {
                            append(" • By ${DateUtils.formatShortDate(goal.targetDateMillis)}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (remaining == 0L) ext.income else ext.textSecondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = ext.textSecondary)
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContribute,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Contribution")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBudgetDialog(
    expenseCategories: List<CategoryEntity>,
    currencyCode: String,
    monthKey: String,
    onDismiss: () -> Unit,
    onSave: (categoryId: Long?, categoryName: String, limitMinor: Long) -> Unit
) {
    val cfg = CurrencyFormatter.configFor(currencyCode)
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) } // null = Monthly Overall
    var limitInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Budget ($monthKey)") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Overall Monthly Budget",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Scope") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Overall Monthly Budget") },
                            onClick = {
                                selectedCategory = null
                                expanded = false
                            }
                        )
                        expenseCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategory = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) limitInput = it },
                    label = { Text("Spending Limit (${cfg.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val minor = CurrencyFormatter.parseInputToMinor(limitInput, currencyCode)
                if (minor != null && minor > 0L) {
                    onSave(
                        selectedCategory?.id,
                        selectedCategory?.name ?: "Monthly Overall",
                        minor
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddGoalDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (title: String, targetMinor: Long, savedMinor: Long, targetDateMillis: Long?, colorHex: Long) -> Unit
) {
    val cfg = CurrencyFormatter.configFor(currencyCode)
    var title by remember { mutableStateOf("") }
    var targetInput by remember { mutableStateOf("") }
    var initialInput by remember { mutableStateOf("") }
    var targetDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableLongStateOf(0xFF10B981) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Savings Goal") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Name") },
                    placeholder = { Text("e.g. Emergency Fund, Trip") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) targetInput = it },
                    label = { Text("Target Amount (${cfg.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = initialInput,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) initialInput = it },
                    label = { Text("Already Saved (${cfg.symbol}, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(targetDateMillis?.let { "Target: ${DateUtils.formatShortDate(it)}" } ?: "Set Target Date (Optional)")
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChartPalette.take(6).forEach { col ->
                        val hex = col.toArgb().toLong() and 0xFFFFFFFFL
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(col)
                                .then(if (selectedColor == hex) Modifier.border(2.dp, Color.White, CircleShape) else Modifier)
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val target = CurrencyFormatter.parseInputToMinor(targetInput, currencyCode)
                val initial = CurrencyFormatter.parseInputToMinor(initialInput, currencyCode) ?: 0L
                if (title.isNotBlank() && target != null && target > 0L) {
                    onSave(title, target, initial, targetDateMillis, selectedColor)
                }
            }) { Text("Create Goal") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = targetDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    targetDateMillis = pickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun ContributeGoalDialog(
    goal: SavingsGoalEntity,
    currencyCode: String,
    onDismiss: () -> Unit,
    onContribute: (Long) -> Unit
) {
    val cfg = CurrencyFormatter.configFor(currencyCode)
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Contribute to ${goal.title}") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding()
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) input = it },
                    label = { Text("Amount (${cfg.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = CurrencyFormatter.parseInputToMinor(input, currencyCode)
                if (amt != null && amt > 0L) onContribute(amt)
            }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
