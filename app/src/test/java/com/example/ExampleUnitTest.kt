package com.example

import com.example.data.local.BudgetEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.domain.AnalyticsEngine
import com.example.domain.CurrencyFormatter
import com.example.security.CryptoManager
import com.example.ui.components.calculateSimpleSavings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `currency formatter formats INR and parses minor units accurately`() {
        assertEquals("₹1,25,000", CurrencyFormatter.formatMinor(12_500_000L, "INR"))
        assertEquals("₹450.75", CurrencyFormatter.formatMinor(45_075L, "INR"))
        assertEquals("$1,234.50", CurrencyFormatter.formatMinor(123_450L, "USD"))
        assertEquals(45_075L, CurrencyFormatter.parseInputToMinor("450.75", "INR"))
        assertEquals(10_000L, CurrencyFormatter.parseInputToMinor("100", "INR"))
    }

    @Test
    fun `passphrase backup encryption round trip succeeds and rejects wrong passphrase`() {
        val sample = "{\"app\":\"Coinwise\",\"amount\":12345}".toByteArray(Charsets.UTF_8)
        val encrypted = CryptoManager.encryptWithPassphrase(sample, "StrongPass#2026")
        val decrypted = CryptoManager.decryptWithPassphrase(encrypted, "StrongPass#2026")
        assertEquals(String(sample, Charsets.UTF_8), String(decrypted, Charsets.UTF_8))

        var failed = false
        try {
            CryptoManager.decryptWithPassphrase(encrypted, "WrongPass")
        } catch (_: Exception) {
            failed = true
        }
        assertTrue(failed)
    }

    @Test
    fun `analytics engine computes totals distribution and budget alerts accurately`() {
        val now = System.currentTimeMillis()
        val monthKey = AnalyticsEngine.currentMonthKey(now)
        val txs = listOf(
            TransactionEntity(
                id = 1, title = "Salary", amountMinor = 100_000_00L, type = TransactionType.INCOME,
                categoryId = 1, categoryName = "Salary", categoryIcon = "work", categoryColorHex = 0xFF10B981,
                dateEpochMillis = now, paymentMethod = PaymentMethod.BANK_TRANSFER
            ),
            TransactionEntity(
                id = 2, title = "Groceries", amountMinor = 9_000_00L, type = TransactionType.EXPENSE,
                categoryId = 6, categoryName = "Food", categoryIcon = "restaurant", categoryColorHex = 0xFFF59E0B,
                dateEpochMillis = now, paymentMethod = PaymentMethod.UPI
            ),
            TransactionEntity(
                id = 3, title = "Cab", amountMinor = 1_000_00L, type = TransactionType.EXPENSE,
                categoryId = 8, categoryName = "Transport", categoryIcon = "car", categoryColorHex = 0xFF3B82F6,
                dateEpochMillis = now, paymentMethod = PaymentMethod.CASH
            )
        )
        val summary = AnalyticsEngine.computeTotals(txs, emptyList())
        assertEquals(90_000_00L, summary.balanceMinor)
        assertEquals(100_000_00L, summary.incomeMinor)
        assertEquals(10_000_00L, summary.expenseMinor)

        val dist = AnalyticsEngine.buildExpenseDistribution(txs)
        assertEquals(2, dist.size)
        assertEquals("Food", dist.first().categoryName)
        assertEquals(90, dist.first().percentage.toInt())

        val budgets = listOf(
            BudgetEntity(id = 1, categoryId = 6, categoryName = "Food", monthKey = monthKey, limitMinor = 10_000_00L),
            BudgetEntity(id = 2, categoryId = 8, categoryName = "Transport", monthKey = monthKey, limitMinor = 500_00L)
        )
        val progress = AnalyticsEngine.computeBudgetProgress(budgets, txs, alertThresholdPercent = 80)
        assertTrue(progress[0].isWarning)
        assertFalse(progress[0].isExceeded)
        assertTrue(progress[1].isExceeded)
    }

    @Test
    fun `savings calculator computes simple deposit math accurately`() {
        val yearly = calculateSimpleSavings(weeklyAmount = 500L, months = 12)
        assertEquals(26_000L, yearly.totalSavings)
        assertEquals(26_000L, yearly.yearlySavings)
        assertEquals(2_167L, yearly.monthlySavings)

        val halfYear = calculateSimpleSavings(weeklyAmount = 1_000L, months = 6)
        assertEquals(26_000L, halfYear.totalSavings)
        assertEquals(52_000L, halfYear.yearlySavings)

        val zeroInput = calculateSimpleSavings(weeklyAmount = 0L, months = 12)
        assertEquals(0L, zeroInput.totalSavings)
    }
}
