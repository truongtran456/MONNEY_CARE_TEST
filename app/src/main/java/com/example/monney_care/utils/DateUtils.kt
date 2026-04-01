package com.example.monney_care.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
    
    private val vietnameseLocale = Locale(Constants.LOCALE_LANGUAGE, Constants.LOCALE_COUNTRY)

    // Trả về cặp (day,month) nếu là hôm nay hoặc hôm qua
    fun formatDate(timestamp: Long): Pair<String, String> {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp

        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        return when {
            isSameDay(calendar, today) -> Pair("Hôm nay", "")
            isSameDay(calendar, yesterday) -> Pair("Hôm qua", "")
            else -> {
                val dayOfWeekFormat = SimpleDateFormat(Constants.DATE_PATTERN_DAY_OF_WEEK, vietnameseLocale)
                val dateFormat = SimpleDateFormat(Constants.DATE_PATTERN_FULL, vietnameseLocale)
                val dayOfWeek = dayOfWeekFormat.format(timestamp)
                val date = dateFormat.format(timestamp)
                Pair(dayOfWeek, date)
            }
        }
    }

    fun formatDateSimple(timestamp: Long): String {
        val dateFormat = SimpleDateFormat(Constants.DATE_PATTERN_FULL, vietnameseLocale)
        return dateFormat.format(timestamp)
    }
    
    /**
     * Kiểm tra 2 Calendar có cùng ngày không
     */
    fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun getStartOfMonth(month: Int, year: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun getEndOfMonth(month: Int, year: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun getMonthName(month: Int): String {
        return "Tháng ${month + 1}"
    }
}
