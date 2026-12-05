package com.example.data.local

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class CoinwiseRepository(private val db: CoinwiseDatabase) {
    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val budgetDao = db.budgetDao()
    private val goalDao = db.savingsGoalDao()
    private val recurringDao = db.recurringDao()
    private val backupDao = db.backupMetadataDao()

    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.observeAll()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = goalDao.observeAll()
    val recurringTransactions: Flow<List<RecurringTransactionEntity>> = recurringDao.observeAll()
    val backupMetadata: Flow<List<BackupMetadataEntity>> = backupDao.observeAll()

    suspend fun ensureDefaultCategoriesSeeded() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(CoinwiseDatabase.defaultCategories())
        }
    }

    suspend fun addTransaction(tx: TransactionEntity): Long = transactionDao.insert(tx)

    suspend fun updateTransaction(tx: TransactionEntity) = transactionDao.update(tx)

    suspend fun deleteTransaction(id: Long) = transactionDao.deleteById(id)

    suspend fun addCategory(category: CategoryEntity): Long = categoryDao.insert(category)

    suspend fun renameCategory(category: CategoryEntity, newName: String) {
        db.withTransaction {
            categoryDao.update(category.copy(name = newName.trim()))
            transactionDao.updateCategoryNameForTransactions(category.id, newName.trim())
        }
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        if (category.isCustom) {
            categoryDao.delete(category)
        }
    }

    suspend fun upsertBudget(budget: BudgetEntity): Long = budgetDao.insert(budget)

    suspend fun deleteBudget(id: Long) = budgetDao.deleteById(id)

    suspend fun upsertSavingsGoal(goal: SavingsGoalEntity): Long = goalDao.insert(goal)

    suspend fun contributeToGoal(goal: SavingsGoalEntity, contributionMinor: Long) {
        if (contributionMinor <= 0L) return
        val updated = goal.copy(savedMinor = (goal.savedMinor + contributionMinor).coerceAtLeast(0L))
        goalDao.update(updated)
    }

    suspend fun deleteSavingsGoal(id: Long) = goalDao.deleteById(id)

    suspend fun upsertRecurring(item: RecurringTransactionEntity): Long = recurringDao.insert(item)

    suspend fun toggleRecurringActive(item: RecurringTransactionEntity, active: Boolean) {
        recurringDao.update(item.copy(isActive = active))
    }

    suspend fun deleteRecurring(id: Long) = recurringDao.deleteById(id)

    /**
     * Materializes any due recurring transactions up to [nowMillis] locally on-device.
     * Returns the number of transactions generated.
     */
    suspend fun processDueRecurringTransactions(nowMillis: Long = System.currentTimeMillis()): Int {
        val dueItems = recurringDao.getDueRecurring(nowMillis)
        if (dueItems.isEmpty()) return 0
        var generatedCount = 0
        db.withTransaction {
            for (item in dueItems) {
                var cursor = item.nextDueEpochMillis
                var guard = 0
                while (cursor <= nowMillis && guard < 24) {
                    transactionDao.insert(
                        TransactionEntity(
                            title = item.title,
                            amountMinor = item.amountMinor,
                            type = item.type,
                            categoryId = item.categoryId,
                            categoryName = item.categoryName,
                            categoryIcon = item.categoryIcon,
                            categoryColorHex = item.categoryColorHex,
                            dateEpochMillis = cursor,
                            paymentMethod = item.paymentMethod,
                            notes = if (item.notes.isBlank()) "Recurring (${item.frequency.label})" else item.notes,
                            recurringId = item.id,
                            createdAtMillis = nowMillis
                        )
                    )
                    generatedCount++
                    cursor = advanceByFrequency(cursor, item.frequency)
                    guard++
                }
                recurringDao.update(item.copy(nextDueEpochMillis = cursor))
            }
        }
        return generatedCount
    }

    private fun advanceByFrequency(epochMillis: Long, frequency: RecurrenceFrequency): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        when (frequency) {
            RecurrenceFrequency.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            RecurrenceFrequency.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            RecurrenceFrequency.MONTHLY -> cal.add(Calendar.MONTH, 1)
            RecurrenceFrequency.YEARLY -> cal.add(Calendar.YEAR, 1)
        }
        return cal.timeInMillis
    }

    suspend fun getAllTransactionsOnce(): List<TransactionEntity> = transactionDao.getAllOnce()
    suspend fun getAllCategoriesOnce(): List<CategoryEntity> = categoryDao.getAllOnce()
    suspend fun getAllBudgetsOnce(): List<BudgetEntity> = budgetDao.getAllOnce()
    suspend fun getAllGoalsOnce(): List<SavingsGoalEntity> = goalDao.getAllOnce()
    suspend fun getAllRecurringOnce(): List<RecurringTransactionEntity> = recurringDao.getAllOnce()

    suspend fun replaceAllFinancialData(
        categories: List<CategoryEntity>,
        transactions: List<TransactionEntity>,
        budgets: List<BudgetEntity>,
        goals: List<SavingsGoalEntity>,
        recurring: List<RecurringTransactionEntity>
    ) {
        db.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            goalDao.deleteAll()
            recurringDao.deleteAll()
            categoryDao.deleteAll()

            if (categories.isNotEmpty()) categoryDao.insertAll(categories)
            else categoryDao.insertAll(CoinwiseDatabase.defaultCategories())

            if (transactions.isNotEmpty()) transactionDao.insertAll(transactions)
            if (budgets.isNotEmpty()) budgetDao.insertAll(budgets)
            if (goals.isNotEmpty()) goalDao.insertAll(goals)
            if (recurring.isNotEmpty()) recurringDao.insertAll(recurring)
        }
    }

    suspend fun clearAllData() {
        db.withTransaction {
            transactionDao.deleteAll()
            budgetDao.deleteAll()
            goalDao.deleteAll()
            recurringDao.deleteAll()
            backupDao.deleteAll()
            categoryDao.deleteAll()
            categoryDao.insertAll(CoinwiseDatabase.defaultCategories())
        }
    }

    suspend fun recordBackupMetadata(meta: BackupMetadataEntity): Long = backupDao.insert(meta)
    suspend fun getAutoSnapshotsDesc(): List<BackupMetadataEntity> = backupDao.getAutoSnapshotsDesc()
    suspend fun deleteBackupMetadata(id: Long) = backupDao.deleteById(id)
}
