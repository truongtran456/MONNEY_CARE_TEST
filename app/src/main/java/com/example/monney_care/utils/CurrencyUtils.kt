package com.example.monney_care.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    
    private val vietnameseLocale = Locale(Constants.LOCALE_LANGUAGE, Constants.LOCALE_COUNTRY)
    private val formatter = NumberFormat.getInstance(vietnameseLocale)

    // định dạng theo tiền VN và thêm đ
    fun formatCurrency(amount: Double): String {
        return "${formatter.format(amount)} đ"
    }


    fun formatCurrencyWithSign(amount: Double, type: String): String {
        val sign = when (type) {
            Constants.TRANSACTION_TYPE_INCOME -> "+"
            Constants.TRANSACTION_TYPE_EXPENSE -> "-"
            else -> ""
        }
        return "$sign${formatter.format(amount)} đ"
    }
}
