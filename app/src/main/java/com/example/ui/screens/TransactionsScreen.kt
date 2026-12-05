package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.ui.components.DateUtils
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.GlassCard
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics
import com.example.ui.viewmodel.CoinwiseUiState
import com.example.ui.viewmodel.DateRangeFilter
import com.example.ui.viewmodel.TransactionSort
import java.util.Calendar

@Composable
fun TransactionsScreen(
    state: CoinwiseUiState,
    onSearchChange: (String) -> Unit,
    onFilterTypeChange: (TransactionType?) -> Unit,
    onFilterCategoryChange: (String?) -> Unit,
    onFilterDateRangeChange: (DateRangeFilter) -> Unit,
    onSortModeChange: (TransactionSort) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenRecurring: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalCoinwiseColors.current
    val currency = state.preferences.currencyCode
    var showSortMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val filtered = remember(
        state.transactions,
        state.searchQuery,
        state.filterType,
        state.filterCategoryName,
        state.filterDateRange,
        state.sortMode
    ) {
        val q = state.searchQuery.trim().lowercase()
        val now = System.currentTimeMillis()
        val minDateMillis = when (state.filterDateRange) {
            DateRangeFilter.ALL -> 0L
            DateRangeFilter.THIS_WEEK -> now - 7L * 86_400_000L
            DateRangeFilter.THIS_MONTH -> Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
            DateRangeFilter.THIS_YEAR -> Calendar.getInstance().apply {
                set(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
        }

        val list = state.transactions.filter { tx ->
            val matchesType = state.filterType == null || tx.type == state.filterType
            val matchesCategory = state.filterCategoryName == null || tx.categoryName == state.filterCategoryName
            val matchesDate = tx.dateEpochMillis >= minDateMillis
            val matchesQuery = if (q.isEmpty()) true else {
                val formattedAmount = CurrencyFormatter.formatMinor(tx.amountMinor, currency).lowercase()
                val rawAmount = CurrencyFormatter.minorToEditString(tx.amountMinor, currency).lowercase()
                val dateText = DateUtils.formatShortDate(tx.dateEpochMillis).lowercase()
                tx.title.lowercase().contains(q) ||
                    tx.categoryName.lowercase().contains(q) ||
                    tx.notes.lowercase().contains(q) ||
                    formattedAmount.contains(q) ||
                    rawAmount.contains(q) ||
                    dateText.contains(q)
            }
            matchesType && matchesCategory && matchesDate && matchesQuery
        }

        when (state.sortMode) {
            TransactionSort.DATE_DESC -> list.sortedWith(compareByDescending<TransactionEntity> { it.dateEpochMillis }.thenByDescending { it.createdAtMillis })
            TransactionSort.DATE_ASC -> list.sortedBy { it.dateEpochMillis }
            TransactionSort.AMOUNT_DESC -> list.sortedByDescending { it.amountMinor }
            TransactionSort.AMOUNT_ASC -> list.sortedBy { it.amountMinor }
        }
    }

    val metrics = LocalCoinwiseMetrics.current
    val containerMaxWidth = if (metrics.isWideLayout) metrics.multiColumnMaxWidth else metrics.singleColumnMaxWidth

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
            verticalArrangement = Arrangement.spacedBy(metrics.itemSpacing)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Transactions",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${filtered.size} record(s) stored locally",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box {
                        OutlinedButton(
                            onClick = { showSortMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sort_button")
                        ) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sort", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            TransactionSort.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text(mode.label) },
                                    onClick = {
                                        onSortModeChange(mode)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Smart Search Bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search title, amount, category, or date...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_transactions_input")
                )
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.filterType == null,
                        onClick = { onFilterTypeChange(null) },
                        label = { Text("All") }
                    )
                    FilterChip(
                        selected = state.filterType == TransactionType.EXPENSE,
                        onClick = {
                            onFilterTypeChange(
                                if (state.filterType == TransactionType.EXPENSE) null else TransactionType.EXPENSE
                            )
                        },
                        label = { Text("Expenses") }
                    )
                    FilterChip(
                        selected = state.filterType == TransactionType.INCOME,
                        onClick = {
                            onFilterTypeChange(
                                if (state.filterType == TransactionType.INCOME) null else TransactionType.INCOME
                            )
                        },
                        label = { Text("Income") }
                    )

                    Box {
                        FilterChip(
                            selected = state.filterCategoryName != null,
                            onClick = { showCategoryMenu = true },
                            label = { Text(state.filterCategoryName ?: "Category") }
                        )
                        DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("All Categories") },
                                onClick = {
                                    onFilterCategoryChange(null)
                                    showCategoryMenu = false
                                }
                            )
                            state.categories.distinctBy { it.name }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        onFilterCategoryChange(cat.name)
                                        showCategoryMenu = false
                                    }
                                )
                            }
                        }
                    }

                    DateRangeFilter.entries.forEach { range ->
                        if (range != DateRangeFilter.ALL || state.filterDateRange != DateRangeFilter.ALL) {
                            FilterChip(
                                selected = state.filterDateRange == range,
                                onClick = {
                                    onFilterDateRangeChange(
                                        if (state.filterDateRange == range) DateRangeFilter.ALL else range
                                    )
                                },
                                label = { Text(range.label) }
                            )
                        }
                    }
                }
            }

            // Utility strip: Categories, Recurring, CSV Export
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < 340.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UtilityChipButton(
                                    label = "Categories",
                                    icon = Icons.Rounded.Category,
                                    onClick = onOpenCategories,
                                    modifier = Modifier.weight(1f)
                                )
                                UtilityChipButton(
                                    label = "Recurring",
                                    icon = Icons.Rounded.Repeat,
                                    onClick = onOpenRecurring,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            UtilityChipButton(
                                label = "Export CSV",
                                icon = Icons.Rounded.FileDownload,
                                onClick = onExportCsv,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UtilityChipButton(
                                label = "Categories",
                                icon = Icons.Rounded.Category,
                                onClick = onOpenCategories,
                                modifier = Modifier.weight(1f)
                            )
                            UtilityChipButton(
                                label = "Recurring",
                                icon = Icons.Rounded.Repeat,
                                onClick = onOpenRecurring,
                                modifier = Modifier.weight(1f)
                            )
                            UtilityChipButton(
                                label = "CSV",
                                icon = Icons.Rounded.FileDownload,
                                onClick = onExportCsv,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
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
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (state.transactions.isEmpty()) "No transactions yet"
                                else "No matching transactions",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (state.transactions.isEmpty())
                                    "Use the + button to log an income or expense entry."
                                else "Try clearing search terms or adjusting filters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (metrics.isWideLayout) {
                items(filtered.chunked(2), key = { pair -> pair.first().id }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { tx ->
                            TransactionRowCard(
                                transaction = tx,
                                currencyCode = currency,
                                onClick = { onEditTransaction(tx) },
                                onDelete = { onDeleteTransaction(tx.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    TransactionRowCard(
                        transaction = tx,
                        currencyCode = currency,
                        onClick = { onEditTransaction(tx) },
                        onDelete = { onDeleteTransaction(tx.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UtilityChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        onClick = onClick,
        contentPadding = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 28.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
