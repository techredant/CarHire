package com.carhire.app.ui.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val numberFormat = NumberFormat.getNumberInstance(Locale("en", "KE"))

    fun format(amount: Double, includeDecimals: Boolean = false): String {
        val value = if (includeDecimals) amount else amount.toLong().toDouble()
        return "KSh ${numberFormat.format(if (includeDecimals) value else value.toLong())}"
    }

    fun formatPerDay(amount: Double): String = "${format(amount)}/day"
}
