package com.walletapp.finance.core.money

import java.util.Locale

/** All amounts are stored as Long minor units (e.g. paisa/cents). No floating point in storage or math. */
object Money {
    fun fromDecimalString(input: String): Long? {
        val s = input.trim().replace(",", "")
        if (s.isEmpty()) return null
        return runCatching { java.math.BigDecimal(s).movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP).longValueExact() }.getOrNull()
    }

    fun format(minor: Long, symbol: String = "৳"): String {
        val neg = minor < 0
        val abs = kotlin.math.abs(minor)
        val whole = String.format(Locale.US, "%,d", abs / 100)
        val frac = String.format(Locale.US, "%02d", abs % 100)
        return (if (neg) "-" else "") + symbol + whole + "." + frac
    }
}
