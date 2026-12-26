package com.momentum.core.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateUtils {
    private val isoDate: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val shortMonthDay: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    private val fullHeader: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US)
    private val monthYear: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)

    fun parseDate(value: String): LocalDate = LocalDate.parse(value, isoDate)
    fun formatIso(date: LocalDate): String = date.format(isoDate)
    fun todayIso(): String = formatIso(LocalDate.now())

    fun epochToIsoDate(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(epochMillis).atZone(zoneId).toLocalDate().format(isoDate)

    fun weekStart(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun weekEnd(weekStart: LocalDate): LocalDate = weekStart.plusDays(6)

    fun formatShortMonthDay(date: LocalDate): String = date.format(shortMonthDay)
    fun formatFullHeader(date: LocalDate): String = date.format(fullHeader)
    fun formatMonthYear(date: LocalDate): String = date.format(monthYear)

    fun formatOrdinalDaySummary(date: LocalDate): String {
        val dow = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.US)
        val month = date.month.getDisplayName(TextStyle.FULL, Locale.US)
        val day = date.dayOfMonth
        val suffix = ordinalSuffix(day)
        return "$dow, $month ${day}$suffix, ${date.year} summary"
    }

    fun ordinalSuffix(day: Int): String {
        if (day in 11..13) return "th"
        return when (day % 10) {
            1 -> "st"
            2 -> "nd"
            3 -> "rd"
            else -> "th"
        }
    }

    fun dayBit(dayOfWeek: DayOfWeek): Int = 1 shl (dayOfWeek.value - 1) // Mon=1 .. Sun=64

    fun greetingForHour(hour: Int): String = when (hour) {
        in 4..11 -> "Good morning."
        in 12..16 -> "Good afternoon."
        else -> "Good evening."
    }

    fun formatPct(value: Double?, decimals: Int = 0): String {
        if (value == null) return "—"
        return String.format(Locale.US, "%.${decimals}f%%", value)
    }

    fun formatSignedPp(current: Double?, previous: Double?): String? {
        if (current == null || previous == null) return null
        val diff = current - previous
        val sign = if (diff > 0.0) "+" else ""
        return String.format(Locale.US, "%s%.1f pp", sign, diff)
    }

    fun formatSignedHours(current: Double, previous: Double): String {
        val diff = current - previous
        val sign = if (diff > 0.0) "+" else ""
        return String.format(Locale.US, "%s%.1fh absolute", sign, diff)
    }

    fun formatSignedInt(current: Int, previous: Int): String {
        val diff = current - previous
        val sign = if (diff > 0) "+" else ""
        return "$sign$diff"
    }
}
