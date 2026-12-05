package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CoinwiseDatabase
import com.example.data.local.CoinwiseRepository
import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.security.PinSecurityManager
import com.example.security.PinVerifyResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name is Coinwise`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Coinwise", appName)
    }

    @Test
    fun `pin setup verify lockout and recovery work securely`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pinManager = PinSecurityManager(context)
        pinManager.clearSecurity()

        val recoveryCode = pinManager.setupPin("4829")
        assertTrue(pinManager.isPinConfigured())
        assertEquals(PinVerifyResult.Success, pinManager.verifyPin("4829"))

        // 5 failed attempts trigger 30s lockout
        repeat(4) { idx ->
            val res = pinManager.verifyPin("0000", nowMillis = 1_000_000L)
            assertTrue(res is PinVerifyResult.Invalid)
        }
        val locked = pinManager.verifyPin("0000", nowMillis = 1_000_000L)
        assertTrue(locked is PinVerifyResult.LockedOut)

        // Recovery code resets PIN and clears lockout
        assertTrue(pinManager.recoverWithCode(recoveryCode, "1357"))
        assertEquals(PinVerifyResult.Success, pinManager.verifyPin("1357", nowMillis = 1_001_000L))
    }

    @Test
    fun `room repository stores default categories and transactions locally`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CoinwiseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = CoinwiseRepository(db)
            repo.ensureDefaultCategoriesSeeded()
            val cats = repo.getAllCategoriesOnce()
            assertEquals(14, cats.size)

            val food = cats.first { it.name == "Food" }
            repo.addTransaction(
                TransactionEntity(
                    title = "Lunch",
                    amountMinor = 25050L,
                    type = TransactionType.EXPENSE,
                    categoryId = food.id,
                    categoryName = food.name,
                    categoryIcon = food.iconKey,
                    categoryColorHex = food.colorHex,
                    dateEpochMillis = System.currentTimeMillis(),
                    paymentMethod = PaymentMethod.UPI
                )
            )
            val txs = repo.getAllTransactionsOnce()
            assertEquals(1, txs.size)
            assertEquals(25050L, txs.first().amountMinor)
        } finally {
            db.close()
        }
    }

    @Test
    fun `onboarding preference defaults to false and persists completion`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.preferences.PreferencesRepository(context)
        prefs.resetAll()
        assertEquals(false, prefs.getSnapshot().hasCompletedOnboarding)
        prefs.setHasCompletedOnboarding(true)
        assertEquals(true, prefs.getSnapshot().hasCompletedOnboarding)
    }
}
