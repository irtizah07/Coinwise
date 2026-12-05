package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense")
}

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    DEBIT_CARD("Debit Card"),
    CREDIT_CARD("Credit Card"),
    BANK_TRANSFER("Bank Transfer"),
    OTHER("Other")
}

enum class RecurrenceFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: TransactionType,
    val iconKey: String,
    val colorHex: Long,
    val isCustom: Boolean = false
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amountMinor: Long,
    val type: TransactionType,
    val categoryId: Long,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColorHex: Long,
    val dateEpochMillis: Long,
    val paymentMethod: PaymentMethod,
    val notes: String = "",
    val recurringId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: Long? = null, // null = overall monthly budget
    val categoryName: String,
    val monthKey: String, // YYYY-MM
    val limitMinor: Long,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val targetMinor: Long,
    val savedMinor: Long = 0L,
    val targetDateMillis: Long? = null,
    val iconKey: String = "savings",
    val colorHex: Long = 0xFF2563EB,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val amountMinor: Long,
    val type: TransactionType,
    val categoryId: Long,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColorHex: Long,
    val paymentMethod: PaymentMethod,
    val frequency: RecurrenceFrequency,
    val nextDueEpochMillis: Long,
    val isActive: Boolean = true,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "backup_metadata")
data class BackupMetadataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fileName: String,
    val filePath: String,
    val createdAtMillis: Long,
    val transactionCount: Int,
    val budgetCount: Int,
    val goalCount: Int,
    val sizeBytes: Long,
    val isAutoSnapshot: Boolean,
    val checksumSha256: String
)
