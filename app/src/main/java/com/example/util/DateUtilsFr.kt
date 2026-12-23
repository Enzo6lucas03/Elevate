package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtilsFr {
    private val frenchLocale = Locale.FRENCH

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis))
    }

    fun epochDayToDate(epochDay: Long): Date {
        val cal = Calendar.getInstance()
        cal.clear()
        val approxMillis = TimeUnit.DAYS.toMillis(epochDay)
        val offset = cal.timeZone.getOffset(approxMillis)
        cal.timeInMillis = approxMillis - offset
        cal.set(Calendar.HOUR_OF_DAY, 12)
        return cal.time
    }

    fun formatFullDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("EEEE d MMMM yyyy", frenchLocale)
        return sdf.format(epochDayToDate(epochDay)).replaceFirstChar { it.uppercase(frenchLocale) }
    }

    fun formatShortDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("d MMM", frenchLocale)
        return sdf.format(epochDayToDate(epochDay))
    }

    fun formatDayInitial(epochDay: Long): String {
        val cal = Calendar.getInstance().apply { time = epochDayToDate(epochDay) }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "L"
            Calendar.TUESDAY -> "M"
            Calendar.WEDNESDAY -> "M"
            Calendar.THURSDAY -> "J"
            Calendar.FRIDAY -> "V"
            Calendar.SATURDAY -> "S"
            else -> "D"
        }
    }

    fun formatDayNumber(epochDay: Long): String {
        val cal = Calendar.getInstance().apply { time = epochDayToDate(epochDay) }
        return cal.get(Calendar.DAY_OF_MONTH).toString()
    }

    fun formatMinutesAsTime(minutes: Int): String {
        val clamped = minutes.coerceIn(0, 1439)
        val h = clamped / 60
        val m = clamped % 60
        return String.format(Locale.FRANCE, "%02d:%02d", h, m)
    }

    fun parseTimeToMinutes(text: String): Int? {
        val parts = text.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun lastDays(count: Int, endEpochDay: Long = todayEpochDay()): List<Long> {
        return ((count - 1) downTo 0).map { endEpochDay - it }
    }

    fun greetingByHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Bonjour"
            hour < 18 -> "Bon après-midi"
            else -> "Bonsoir"
        }
    }

    fun monthYearKey(epochDay: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM", frenchLocale)
        return sdf.format(epochDayToDate(epochDay))
    }

    fun formatCurrency(amount: Double): String {
        return String.format(frenchLocale, "%.2f €", amount)
    }
}
