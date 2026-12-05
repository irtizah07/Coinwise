package com.example.security

import android.content.Context
import android.content.SharedPreferences

sealed interface PinVerifyResult {
    data object Success : PinVerifyResult
    data class Invalid(val remainingBeforeLockout: Int) : PinVerifyResult
    data class LockedOut(val secondsRemaining: Long) : PinVerifyResult
}

data class SecurityState(
    val isPinEnabled: Boolean = false,
    val pinLength: Int = 4,
    val isBiometricEnabled: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L
)

class PinSecurityManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("coinwise_security_store", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_LEN = "pin_len"
        private const val KEY_RECOVERY_HASH = "recovery_hash"
        private const val KEY_RECOVERY_SALT = "recovery_salt"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "lockout_until"
        private const val MAX_ATTEMPTS_TIER_1 = 5
    }

    fun getSecurityState(): SecurityState {
        val hasPin = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()
        return SecurityState(
            isPinEnabled = hasPin,
            pinLength = prefs.getInt(KEY_PIN_LEN, 4).coerceIn(4, 6),
            isBiometricEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false) && hasPin,
            failedAttempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0),
            lockoutUntilMillis = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        )
    }

    fun isPinConfigured(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()

    fun getLockoutRemainingSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        val until = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        return if (until > nowMillis) ((until - nowMillis) + 999L) / 1000L else 0L
    }

    /**
     * Sets up a new 4-6 digit PIN and returns a freshly generated one-time recovery code.
     */
    fun setupPin(pin: String): String {
        require(pin.length in 4..6 && pin.all { it.isDigit() }) {
            "PIN must be 4 to 6 digits"
        }
        val pinSalt = CryptoManager.generateSalt()
        val pinHash = CryptoManager.hashSecret(pin, pinSalt)

        val recoveryCode = CryptoManager.generateRecoveryCode()
        val normalizedRecovery = recoveryCode.replace("-", "").uppercase()
        val recSalt = CryptoManager.generateSalt()
        val recHash = CryptoManager.hashSecret(normalizedRecovery, recSalt)

        prefs.edit()
            .putString(KEY_PIN_HASH, CryptoManager.toBase64(pinHash))
            .putString(KEY_PIN_SALT, CryptoManager.toBase64(pinSalt))
            .putInt(KEY_PIN_LEN, pin.length)
            .putString(KEY_RECOVERY_HASH, CryptoManager.toBase64(recHash))
            .putString(KEY_RECOVERY_SALT, CryptoManager.toBase64(recSalt))
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()

        return recoveryCode
    }

    fun regenerateRecoveryCode(): String {
        require(isPinConfigured()) { "Set up a PIN first" }
        val recoveryCode = CryptoManager.generateRecoveryCode()
        val normalized = recoveryCode.replace("-", "").uppercase()
        val recSalt = CryptoManager.generateSalt()
        val recHash = CryptoManager.hashSecret(normalized, recSalt)
        prefs.edit()
            .putString(KEY_RECOVERY_HASH, CryptoManager.toBase64(recHash))
            .putString(KEY_RECOVERY_SALT, CryptoManager.toBase64(recSalt))
            .apply()
        return recoveryCode
    }

    fun verifyPin(pin: String, nowMillis: Long = System.currentTimeMillis()): PinVerifyResult {
        val lockoutRem = getLockoutRemainingSeconds(nowMillis)
        if (lockoutRem > 0L) {
            return PinVerifyResult.LockedOut(lockoutRem)
        }

        val storedHashB64 = prefs.getString(KEY_PIN_HASH, null) ?: return PinVerifyResult.Success
        val storedSaltB64 = prefs.getString(KEY_PIN_SALT, null) ?: return PinVerifyResult.Invalid(MAX_ATTEMPTS_TIER_1)

        val expectedHash = CryptoManager.fromBase64(storedHashB64)
        val salt = CryptoManager.fromBase64(storedSaltB64)
        val candidateHash = CryptoManager.hashSecret(pin, salt)

        return if (CryptoManager.constantTimeEquals(expectedHash, candidateHash)) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_UNTIL, 0L)
                .apply()
            PinVerifyResult.Success
        } else {
            val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            val lockoutDurationSec = when {
                attempts >= 10 -> 300L
                attempts >= 8 -> 120L
                attempts >= MAX_ATTEMPTS_TIER_1 -> 30L
                else -> 0L
            }
            val lockoutUntil = if (lockoutDurationSec > 0L) nowMillis + lockoutDurationSec * 1000L else 0L
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, attempts)
                .putLong(KEY_LOCKOUT_UNTIL, lockoutUntil)
                .apply()

            if (lockoutDurationSec > 0L) {
                PinVerifyResult.LockedOut(lockoutDurationSec)
            } else {
                PinVerifyResult.Invalid((MAX_ATTEMPTS_TIER_1 - attempts).coerceAtLeast(0))
            }
        }
    }

    fun changePin(currentPin: String, newPin: String): Boolean {
        if (verifyPin(currentPin) != PinVerifyResult.Success) return false
        require(newPin.length in 4..6 && newPin.all { it.isDigit() }) {
            "New PIN must be 4 to 6 digits"
        }
        val pinSalt = CryptoManager.generateSalt()
        val pinHash = CryptoManager.hashSecret(newPin, pinSalt)
        prefs.edit()
            .putString(KEY_PIN_HASH, CryptoManager.toBase64(pinHash))
            .putString(KEY_PIN_SALT, CryptoManager.toBase64(pinSalt))
            .putInt(KEY_PIN_LEN, newPin.length)
            .apply()
        return true
    }

    fun recoverWithCode(recoveryCode: String, newPin: String): Boolean {
        val storedHashB64 = prefs.getString(KEY_RECOVERY_HASH, null) ?: return false
        val storedSaltB64 = prefs.getString(KEY_RECOVERY_SALT, null) ?: return false
        val normalized = recoveryCode.replace("-", "").replace(" ", "").uppercase()
        val expected = CryptoManager.fromBase64(storedHashB64)
        val salt = CryptoManager.fromBase64(storedSaltB64)
        val candidate = CryptoManager.hashSecret(normalized, salt)
        if (!CryptoManager.constantTimeEquals(expected, candidate)) return false

        require(newPin.length in 4..6 && newPin.all { it.isDigit() }) {
            "PIN must be 4 to 6 digits"
        }
        val pinSalt = CryptoManager.generateSalt()
        val pinHash = CryptoManager.hashSecret(newPin, pinSalt)
        prefs.edit()
            .putString(KEY_PIN_HASH, CryptoManager.toBase64(pinHash))
            .putString(KEY_PIN_SALT, CryptoManager.toBase64(pinSalt))
            .putInt(KEY_PIN_LEN, newPin.length)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
        return true
    }

    fun disablePin(currentPin: String): Boolean {
        if (verifyPin(currentPin) != PinVerifyResult.Success) return false
        clearSecurity()
        return true
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun clearSecurity() {
        prefs.edit().clear().apply()
    }
}
