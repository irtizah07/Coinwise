package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

data class CurrencyConfig(
    val code: String,
    val symbol: String,
    val name: String,
    val minorDigits: Int = 2
)

object CurrencyFormatter {
    val supportedCurrencies = listOf(
        CurrencyConfig("INR", "₹", "Indian Rupee", 2),
        CurrencyConfig("USD", "$", "US Dollar", 2),
        CurrencyConfig("EUR", "€", "Euro", 2),
        CurrencyConfig("GBP", "£", "British Pound", 2),
        CurrencyConfig("JPY", "¥", "Japanese Yen", 0),
        CurrencyConfig("AUD", "A$", "Australian Dollar", 2),
        CurrencyConfig("CAD", "C$", "Canadian Dollar", 2),
        CurrencyConfig("SGD", "S$", "Singapore Dollar", 2)
    )

    fun configFor(code: String): CurrencyConfig =
        supportedCurrencies.firstOrNull { it.code == code } ?: supportedCurrencies.first()

    fun formatMinor(amountMinor: Long, currencyCode: String, showPlus: Boolean = false): String {
        val cfg = configFor(currencyCode)
        val sign = when {
            amountMinor < 0 -> "-"
            showPlus && amountMinor > 0 -> "+"
            else -> ""
        }
        val absMinor = abs(amountMinor)
        if (cfg.minorDigits == 0) {
            val formatted = formatIntegerPart(absMinor, currencyCode == "INR")
            return "$sign${cfg.symbol}$formatted"
        }
        val divisor = 100L
        val whole = absMinor / divisor
        val frac = (absMinor % divisor).toInt()
        val wholeStr = formatIntegerPart(whole, currencyCode == "INR")
        return if (frac == 0) {
            "$sign${cfg.symbol}$wholeStr"
        } else {
            "$sign${cfg.symbol}$wholeStr.${frac.toString().padStart(2, '0')}"
        }
    }

    fun formatMinorCompact(amountMinor: Long, currencyCode: String): String {
        val cfg = configFor(currencyCode)
        val sign = if (amountMinor < 0) "-" else ""
        val absVal = abs(amountMinor) / if (cfg.minorDigits == 0) 1.0 else 100.0
        return when {
            currencyCode == "INR" && absVal >= 10_000_000 -> "$sign${cfg.symbol}${"%.1f".format(absVal / 10_000_000)}Cr"
            currencyCode == "INR" && absVal >= 100_000 -> "$sign${cfg.symbol}${"%.1f".format(absVal / 100_000)}L"
            absVal >= 1_000_000 -> "$sign${cfg.symbol}${"%.1f".format(absVal / 1_000_000)}M"
            absVal >= 1_000 -> "$sign${cfg.symbol}${"%.1f".format(absVal / 1_000)}k"
            else -> formatMinor(amountMinor, currencyCode)
        }
    }

    fun parseInputToMinor(input: String, currencyCode: String): Long? {
        val clean = input.trim().replace(",", "")
        if (clean.isEmpty()) return null
        val cfg = configFor(currencyCode)
        return try {
            if (cfg.minorDigits == 0) {
                clean.toDouble().toLong().coerceAtLeast(0L)
            } else {
                val parts = clean.split(".")
                if (parts.size > 2) return null
                val whole = if (parts[0].isEmpty()) 0L else parts[0].toLong()
                val fracRaw = parts.getOrNull(1) ?: ""
                if (fracRaw.length > 2) return null
                val fracPadded = fracRaw.padEnd(2, '0')
                val frac = if (fracPadded.isEmpty()) 0L else fracPadded.toLong()
                (whole * 100L) + frac
            }
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun minorToEditString(amountMinor: Long, currencyCode: String): String {
        val cfg = configFor(currencyCode)
        if (cfg.minorDigits == 0) return amountMinor.toString()
        val whole = amountMinor / 100L
        val frac = (amountMinor % 100L).toInt()
        return if (frac == 0) whole.toString() else "$whole.${frac.toString().padStart(2, '0')}"
    }

    private fun formatIntegerPart(value: Long, indianGrouping: Boolean): String {
        if (!indianGrouping) {
            val symbols = DecimalFormatSymbols(Locale.US)
            return DecimalFormat("#,##0", symbols).format(value)
        }
        val str = value.toString()
        if (str.length <= 3) return str
        val lastThree = str.takeLast(3)
        val rest = str.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRest,$lastThree"
    }
}
