package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.RecurrenceFrequency
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.ui.components.CategoryIconMapper
import com.example.ui.components.DateUtils
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.LocalCoinwiseColors
import com.example.ui.theme.LocalCoinwiseMetrics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    initialType: TransactionType,
    existingTransaction: TransactionEntity?,
    categories: List<CategoryEntity>,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        amountMinor: Long,
        type: TransactionType,
        category: CategoryEntity,
        dateMillis: Long,
        paymentMethod: PaymentMethod,
        notes: String,
        makeRecurring: Boolean,
        frequency: RecurrenceFrequency
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onCreateCategory: (name: String, type: TransactionType, iconKey: String, colorHex: Long) -> Unit
) {
    val ext = LocalCoinwiseColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currencyConfig = CurrencyFormatter.configFor(currencyCode)

    var selectedType by remember(existingTransaction, initialType) {
        mutableStateOf(existingTransaction?.type ?: initialType)
    }
    var title by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.title ?: "")
    }
    var amountText by remember(existingTransaction) {
        mutableStateOf(
            if (existingTransaction != null) {
                CurrencyFormatter.minorToEditString(existingTransaction.amountMinor, currencyCode)
            } else ""
        )
    }
    val typeCategories = remember(categories, selectedType) {
        categories.filter { it.type == selectedType }
    }
    var selectedCategoryId by remember(existingTransaction, selectedType, typeCategories) {
        mutableLongStateOf(
            existingTransaction?.takeIf { it.type == selectedType }?.categoryId
                ?: typeCategories.firstOrNull()?.id
                ?: 0L
        )
    }
    var selectedDateMillis by remember(existingTransaction) {
        mutableLongStateOf(existingTransaction?.dateEpochMillis ?: System.currentTimeMillis())
    }
    var selectedPayment by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.paymentMethod ?: PaymentMethod.UPI)
    }
    var notes by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.notes ?: "")
    }
    var makeRecurring by remember { mutableStateOf(false) }
    var recurrenceFreq by remember { mutableStateOf(RecurrenceFrequency.MONTHLY) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val activeCategory = typeCategories.firstOrNull { it.id == selectedCategoryId }
        ?: typeCategories.firstOrNull()

    val metrics = LocalCoinwiseMetrics.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = metrics.horizontalPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingTransaction == null) "New Transaction" else "Edit Transaction",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (existingTransaction != null && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete(existingTransaction.id)
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = ext.expense)
                    ) {
                        Text("Delete")
                    }
                }
            }

            // Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TransactionType.entries.forEach { t ->
                    val isSel = selectedType == t
                    val accent = if (t == TransactionType.INCOME) ext.income else ext.expense
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) accent.copy(alpha = 0.16f) else ext.subtleSurface,
                        border = if (isSel) androidx.compose.foundation.BorderStroke(1.5.dp, accent) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                selectedType = t
                                selectedCategoryId = categories.firstOrNull { it.type == t }?.id ?: 0L
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) accent else ext.textSecondary
                            )
                        }
                    }
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.isEmpty() || input.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) {
                        amountText = input
                        errorMsg = null
                    }
                },
                label = { Text("Amount (${currencyConfig.symbol})") },
                prefix = { Text("${currencyConfig.symbol} ", fontWeight = FontWeight.Bold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_amount_input")
            )

            // Title Input
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text("Title / Description") },
                placeholder = { Text(if (selectedType == TransactionType.EXPENSE) "e.g. Groceries, Metro, Rent" else "e.g. Monthly Salary, Freelance") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_title_input")
            )

            // Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showNewCategoryDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Custom")
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    typeCategories.forEach { cat ->
                        val isSel = cat.id == activeCategory?.id
                        val catColor = Color(cat.colorHex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) catColor.copy(alpha = 0.18f) else ext.subtleSurface,
                            border = if (isSel) androidx.compose.foundation.BorderStroke(1.5.dp, catColor) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedCategoryId = cat.id }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = CategoryIconMapper.iconFor(cat.iconKey),
                                    contentDescription = cat.name,
                                    tint = catColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Date & Payment Method
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Date: ${DateUtils.formatShortDate(selectedDateMillis)}")
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Payment Method", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = selectedPayment == method,
                            onClick = { selectedPayment = method },
                            label = { Text(method.label) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (existingTransaction == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recurring Transaction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Auto-schedule future entries", style = MaterialTheme.typography.bodySmall, color = ext.textSecondary)
                    }
                    Switch(checked = makeRecurring, onCheckedChange = { makeRecurring = it })
                }
                if (makeRecurring) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RecurrenceFrequency.entries.forEach { freq ->
                            FilterChip(
                                selected = recurrenceFreq == freq,
                                onClick = { recurrenceFreq = freq },
                                label = { Text(freq.label) }
                            )
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = ext.expense,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val minor = CurrencyFormatter.parseInputToMinor(amountText, currencyCode)
                    if (title.isBlank()) {
                        errorMsg = "Please enter a title"
                        return@Button
                    }
                    if (minor == null || minor <= 0L) {
                        errorMsg = "Please enter a valid positive amount"
                        return@Button
                    }
                    val cat = activeCategory ?: CategoryEntity(
                        id = 0L,
                        name = "Other",
                        type = selectedType,
                        iconKey = "category",
                        colorHex = 0xFF64748B
                    )
                    onSave(
                        existingTransaction?.id ?: 0L,
                        title,
                        minor,
                        selectedType,
                        cat,
                        selectedDateMillis,
                        selectedPayment,
                        notes,
                        makeRecurring,
                        recurrenceFreq
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_transaction_button")
            ) {
                Text(if (existingTransaction == null) "Save Transaction" else "Update Transaction")
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { selectedDateMillis = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showNewCategoryDialog) {
        CreateCategoryDialog(
            initialType = selectedType,
            onDismiss = { showNewCategoryDialog = false },
            onCreate = { name, type, icon, color ->
                onCreateCategory(name, type, icon, color)
                showNewCategoryDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCategoryDialog(
    initialType: TransactionType,
    onDismiss: () -> Unit,
    onCreate: (name: String, type: TransactionType, iconKey: String, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("category") }
    var selectedColor by remember { mutableLongStateOf(0xFF2563EB) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New ${initialType.label} Category") },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Icon", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconMapper.selectableIcons.take(12).forEach { (key, icon) ->
                        val isSel = selectedIcon == key
                        Surface(
                            shape = CircleShape,
                            color = if (isSel) Color(selectedColor).copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable { selectedIcon = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = key,
                                    tint = if (isSel) Color(selectedColor) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Text("Color", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChartPalette.take(7).forEach { col ->
                        val hex = (col.value shr 32).toLong() and 0xFFFFFFFFL
                        val isSel = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(col)
                                .then(if (isSel) Modifier.border(2.5.dp, Color.White, CircleShape) else Modifier)
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onCreate(name, initialType, selectedIcon, selectedColor)
                }
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
