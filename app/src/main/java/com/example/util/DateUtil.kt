package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtil {

    private fun keyFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayDateKey(): String = keyFormatter().format(Date())

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val cal = Calendar.getInstance()
        val parsed = runCatching { keyFormatter().parse(dateKey) }.getOrNull()
        if (parsed != null) {
            cal.time = parsed
        }
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return keyFormatter().format(cal.time)
    }

    fun last7DateKeys(): List<String> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0..6).map { offset ->
            val key = keyFormatter().format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key
        }
    }

    fun shortDayLabel(dateKey: String, locale: Locale): String {
        val parsed = runCatching { keyFormatter().parse(dateKey) }.getOrNull() ?: return dateKey
        return SimpleDateFormat("EEE", locale).format(parsed)
    }

    fun fullDateDisplay(locale: Locale): String {
        return SimpleDateFormat("EEEE d MMMM yyyy", locale).format(Date())
    }

    fun formattedDateHeader(dateKey: String, todayLabel: String, yesterdayLabel: String, locale: Locale): String {
        val today = todayDateKey()
        val yesterday = shiftDateKey(today, -1)
        return when (dateKey) {
            today -> todayLabel
            yesterday -> yesterdayLabel
            else -> {
                val parsed = runCatching { keyFormatter().parse(dateKey) }.getOrNull()
                if (parsed != null) SimpleDateFormat("EEE, d MMM", locale).format(parsed) else dateKey
            }
        }
    }
}
