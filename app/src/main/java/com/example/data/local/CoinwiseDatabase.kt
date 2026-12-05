package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        RecurringTransactionEntity::class,
        BackupMetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CoinwiseDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun recurringDao(): RecurringTransactionDao
    abstract fun backupMetadataDao(): BackupMetadataDao

    companion object {
        @Volatile
        private var INSTANCE: CoinwiseDatabase? = null

        fun getInstance(context: Context): CoinwiseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CoinwiseDatabase::class.java,
                    "coinwise_local.db"
                ).build().also { INSTANCE = it }
            }
        }

        fun defaultCategories(): List<CategoryEntity> = listOf(
            // Income
            CategoryEntity(name = "Salary", type = TransactionType.INCOME, iconKey = "work", colorHex = 0xFF10B981, isCustom = false),
            CategoryEntity(name = "Business", type = TransactionType.INCOME, iconKey = "store", colorHex = 0xFF2563EB, isCustom = false),
            CategoryEntity(name = "Freelance", type = TransactionType.INCOME, iconKey = "laptop", colorHex = 0xFF06B6D4, isCustom = false),
            CategoryEntity(name = "Gift", type = TransactionType.INCOME, iconKey = "gift", colorHex = 0xFF8B5CF6, isCustom = false),
            CategoryEntity(name = "Other", type = TransactionType.INCOME, iconKey = "category", colorHex = 0xFF64748B, isCustom = false),
            // Expenses
            CategoryEntity(name = "Food", type = TransactionType.EXPENSE, iconKey = "restaurant", colorHex = 0xFFF59E0B, isCustom = false),
            CategoryEntity(name = "Shopping", type = TransactionType.EXPENSE, iconKey = "shopping", colorHex = 0xFFEC4899, isCustom = false),
            CategoryEntity(name = "Transport", type = TransactionType.EXPENSE, iconKey = "car", colorHex = 0xFF3B82F6, isCustom = false),
            CategoryEntity(name = "Education", type = TransactionType.EXPENSE, iconKey = "school", colorHex = 0xFF6366F1, isCustom = false),
            CategoryEntity(name = "Entertainment", type = TransactionType.EXPENSE, iconKey = "movie", colorHex = 0xFF8B5CF6, isCustom = false),
            CategoryEntity(name = "Bills", type = TransactionType.EXPENSE, iconKey = "receipt", colorHex = 0xFFEF4444, isCustom = false),
            CategoryEntity(name = "Health", type = TransactionType.EXPENSE, iconKey = "health", colorHex = 0xFF14B8A6, isCustom = false),
            CategoryEntity(name = "Travel", type = TransactionType.EXPENSE, iconKey = "flight", colorHex = 0xFF0EA5E9, isCustom = false),
            CategoryEntity(name = "Other", type = TransactionType.EXPENSE, iconKey = "category", colorHex = 0xFF64748B, isCustom = false)
        )
    }
}
