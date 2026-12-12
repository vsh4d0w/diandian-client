package com.diandian.bookkeeping.core.common

import java.math.BigDecimal
import java.math.RoundingMode

object AmountUtils {

    /**
     * Converts a yuan string (e.g. "12.50") to cents as Long (e.g. 1250L).
     * Handles edge cases: empty/blank strings, missing decimal part, extra decimals.
     */
    fun toLong(yuan: String): Long {
        val trimmed = yuan.trim()
        if (trimmed.isEmpty()) return 0L
        return try {
            BigDecimal(trimmed)
                .setScale(2, RoundingMode.HALF_UP)
                .multiply(BigDecimal(100))
                .toLong()
        } catch (e: NumberFormatException) {
            0L
        }
    }

    /**
     * Converts cents (e.g. 1250L) to a yuan string (e.g. "12.50").
     */
    fun toYuanString(cents: Long): String {
        return BigDecimal(cents)
            .divide(BigDecimal(100), 2, RoundingMode.HALF_UP)
            .toPlainString()
    }

    /**
     * Converts cents (e.g. 1250L) to a display string with currency symbol (e.g. "¥12.50").
     * Negative amounts are formatted as "-¥12.50".
     */
    fun toDisplayString(cents: Long): String {
        return if (cents < 0) {
            "-¥${toYuanString(-cents)}"
        } else {
            "¥${toYuanString(cents)}"
        }
    }

    /**
     * Converts cents to a compact string for tight spaces (e.g. calendar cells).
     * No currency symbol. Examples: "12", "1.5", "1.2k", "15k".
     */
    fun toCompactString(cents: Long): String {
        val absCents = if (cents < 0) -cents else cents
        val yuan = absCents / 100.0
        val result = when {
            yuan >= 10_000 -> "${(yuan / 1000).toInt()}k"
            yuan >= 1_000 -> {
                val k = yuan / 1000
                if (k == k.toLong().toDouble()) "${k.toLong()}k"
                else "${"%.1f".format(k)}k"
            }
            yuan >= 100 -> "${yuan.toInt()}"
            yuan >= 10 -> "${yuan.toInt()}"
            yuan > 0 -> {
                val intPart = yuan.toInt()
                val decPart = ((yuan - intPart) * 10).toInt()
                if (decPart == 0) "$intPart" else "$intPart.$decPart"
            }
            else -> "0"
        }
        return if (cents < 0) "-$result" else result
    }
}
