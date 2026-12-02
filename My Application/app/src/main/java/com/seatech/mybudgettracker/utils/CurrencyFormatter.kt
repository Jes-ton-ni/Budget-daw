package com.seatech.mybudgettracker.utils

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/**
 * All money in the app is stored as integer centavos. This util never uses floating point
 * for stored values; it only formats integers for display.
 */
object CurrencyFormatter {

    private val symbols = mapOf(
        "PHP" to "₱", "USD" to "$", "EUR" to "€", "JPY" to "¥", "GBP" to "£"
    )

    fun symbol(code: String): String = symbols[code] ?: "₱"

    fun format(cents: Long, code: String = "PHP"): String {
        val sign = if (cents < 0) "-" else ""
        val value = abs(cents)
        val whole = value / 100
        val fraction = value % 100
        val grouped = NumberFormat.getNumberInstance(Locale.US).format(whole)
        return "$sign${symbol(code)}$grouped.%02d".format(fraction)
    }

    /** Short form used on chart axes, e.g. ₱12.5k. */
    fun compact(cents: Long, code: String = "PHP"): String {
        val sign = if (cents < 0) "-" else ""
        val value = abs(cents) / 100
        val text = when {
            value >= 1_000_000 -> "%.1fM".format(Locale.US, value / 1_000_000.0)
            value >= 1_000 -> "%.1fk".format(Locale.US, value / 1_000.0)
            else -> NumberFormat.getNumberInstance(Locale.US).format(value)
        }
        return "$sign${symbol(code)}$text"
    }

    /** Converts a user-entered peso amount ("1,234.56") into integer centavos. */
    fun parseToCents(input: String): Long? {
        val cleaned = input.trim().replace(",", "").replace(symbol("PHP"), "")
        if (cleaned.isEmpty()) return null
        val regex = Regex("^\\d{1,12}(\\.\\d{1,2})?$")
        if (!cleaned.matches(regex)) return null
        val parts = cleaned.split(".")
        val pesos = parts[0].toLongOrNull() ?: return null
        val centavos = if (parts.size > 1) parts[1].padEnd(2, '0').toLong() else 0L
        val result = pesos * 100 + centavos
        return if (result in 0..Long.MAX_VALUE / 2) result else null
    }
}
