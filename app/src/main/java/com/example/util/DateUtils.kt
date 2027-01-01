package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Device-local calendar and ISO-week utilities.
 * Never converts dates through UTC so midnight transitions always match the user's device clock.
 */
object DateUtils {
    val TR_LOCALE: Locale = Locale("tr", "TR")

    val TURKISH_MONTHS = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )

    val TURKISH_MONTHS_SHORT = listOf(
        "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )

    // Indexed 0 = Monday .. 6 = Sunday
    val TURKISH_WEEKDAYS_SHORT = listOf(
        "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"
    )

    private fun localCalendar(): Calendar = Calendar.getInstance(TimeZone.getDefault(), TR_LOCALE).apply {
        firstDayOfWeek = Calendar.MONDAY
        minimalDaysInFirstWeek = 4
    }

    fun getLocalDateKey(calendar: Calendar = localCalendar()): String {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun getLocalDateKey(year: Int, month1Based: Int, day: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day)
    }

    fun todayKey(): String = getLocalDateKey(localCalendar())

    fun parseDateKey(dateKey: String): Calendar? {
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return localCalendar().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, d)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun addDays(dateKey: String, deltaDays: Int): String {
        val cal = parseDateKey(dateKey) ?: localCalendar()
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return getLocalDateKey(cal)
    }

    fun yesterdayKey(todayKey: String = todayKey()): String = addDays(todayKey, -1)

    fun isEditableDate(dateKey: String, todayKey: String = todayKey()): Boolean {
        return dateKey == todayKey || dateKey == yesterdayKey(todayKey)
    }

    fun isEditableWeek(weekKey: String, todayKey: String = todayKey()): Boolean {
        val todayWeek = getIsoWeekKey(todayKey)
        val yesterdayWeek = getIsoWeekKey(yesterdayKey(todayKey))
        return weekKey == todayWeek || weekKey == yesterdayWeek
    }

    /**
     * Returns ISO week key in format YYYY-Www (Monday to Sunday).
     */
    fun getIsoWeekKey(dateKey: String): String {
        val cal = parseDateKey(dateKey) ?: localCalendar()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        val weekYear = cal.weekYear
        val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", weekYear, weekOfYear)
    }

    fun parseIsoWeekMonday(weekKey: String): Calendar? {
        val regex = Regex("^(\\d{4})-W(\\d{2})$")
        val match = regex.matchEntire(weekKey) ?: return null
        val weekYear = match.groupValues[1].toIntOrNull() ?: return null
        val weekNum = match.groupValues[2].toIntOrNull() ?: return null
        return localCalendar().apply {
            clear()
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            setWeekDate(weekYear, weekNum, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 12)
        }
    }

    fun addIsoWeeks(weekKey: String, deltaWeeks: Int): String {
        val monday = parseIsoWeekMonday(weekKey) ?: parseDateKey(todayKey()) ?: localCalendar()
        monday.add(Calendar.DAY_OF_MONTH, deltaWeeks * 7)
        return getIsoWeekKey(getLocalDateKey(monday))
    }

    fun getDateKeysInIsoWeek(weekKey: String): List<String> {
        val monday = parseIsoWeekMonday(weekKey) ?: return emptyList()
        val mondayKey = getLocalDateKey(monday)
        return (0..6).map { offset -> addDays(mondayKey, offset) }
    }

    fun getIsoWeekRangeLabel(weekKey: String): String {
        val monday = parseIsoWeekMonday(weekKey) ?: return weekKey
        val sunday = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }
        val startDay = monday.get(Calendar.DAY_OF_MONTH)
        val startMonth = TURKISH_MONTHS_SHORT[monday.get(Calendar.MONTH)]
        val endDay = sunday.get(Calendar.DAY_OF_MONTH)
        val endMonth = TURKISH_MONTHS_SHORT[sunday.get(Calendar.MONTH)]
        val endYear = sunday.get(Calendar.YEAR)
        return if (startMonth == endMonth) {
            "$startDay - $endDay $endMonth $endYear"
        } else {
            "$startDay $startMonth - $endDay $endMonth $endYear"
        }
    }

    fun getIsoWeekNumber(weekKey: String): Int {
        return weekKey.substringAfter("-W").toIntOrNull() ?: 1
    }

    fun getIsoWeekYear(weekKey: String): Int {
        return weekKey.substringBefore("-W").toIntOrNull() ?: currentYear()
    }

    /**
     * 0 = Monday .. 6 = Sunday
     */
    fun getMondayBasedDayOfWeek(dateKey: String): Int {
        val cal = parseDateKey(dateKey) ?: return 0
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun getWeekdayShortTr(dateKey: String): String {
        return TURKISH_WEEKDAYS_SHORT[getMondayBasedDayOfWeek(dateKey)]
    }

    fun formatShortDateTr(dateKey: String): String {
        val cal = parseDateKey(dateKey) ?: return dateKey
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = TURKISH_MONTHS_SHORT[cal.get(Calendar.MONTH)]
        return "$d $m"
    }

    fun formatFullDateTr(dateKey: String): String {
        val cal = parseDateKey(dateKey) ?: return dateKey
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = TURKISH_MONTHS[cal.get(Calendar.MONTH)]
        val y = cal.get(Calendar.YEAR)
        val dow = getWeekdayShortTr(dateKey)
        return "$d $m $y ($dow)"
    }

    fun formatDateChipLabel(dateKey: String, todayKey: String): String {
        val short = formatShortDateTr(dateKey)
        return when (dateKey) {
            todayKey -> "$short (Bugün)"
            yesterdayKey(todayKey) -> "$short (Dün)"
            else -> short
        }
    }

    fun formatTimestampTr(epochMillis: Long): String {
        val cal = localCalendar().apply { timeInMillis = epochMillis }
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val m = TURKISH_MONTHS_SHORT[cal.get(Calendar.MONTH)]
        val y = cal.get(Calendar.YEAR)
        val hh = cal.get(Calendar.HOUR_OF_DAY)
        val mm = cal.get(Calendar.MINUTE)
        return String.format(Locale.US, "%d %s %d, %02d:%02d", d, m, y, hh, mm)
    }

    fun currentYear(todayKey: String = todayKey()): Int {
        return todayKey.take(4).toIntOrNull() ?: localCalendar().get(Calendar.YEAR)
    }

    fun currentMonth1Based(todayKey: String = todayKey()): Int {
        return todayKey.substring(5, 7).toIntOrNull() ?: (localCalendar().get(Calendar.MONTH) + 1)
    }

    fun daysInMonth(year: Int, month1Based: Int): Int {
        val cal = localCalendar().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getAllDateKeysInMonth(year: Int, month1Based: Int): List<String> {
        val count = daysInMonth(year, month1Based)
        return (1..count).map { day -> getLocalDateKey(year, month1Based, day) }
    }

    fun getAllDateKeysInYear(year: Int): List<String> {
        val result = ArrayList<String>(366)
        val cal = localCalendar().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
        }
        while (cal.get(Calendar.YEAR) == year) {
            result.add(getLocalDateKey(cal))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }

    fun getAllIsoWeeksInYear(year: Int): List<String> {
        val seen = LinkedHashSet<String>()
        for (dateKey in getAllDateKeysInYear(year)) {
            seen.add(getIsoWeekKey(dateKey))
        }
        return seen.toList()
    }

    /**
     * Returns true if any day (Monday..Sunday) of the ISO week falls within the given calendar year.
     * Ensures year-boundary weeks such as 2026-W53 (containing 2027-01-01..2027-01-03) count in 2027.
     */
    fun isoWeekOverlapsYear(weekKey: String, year: Int): Boolean {
        val prefix = "$year-"
        return getDateKeysInIsoWeek(weekKey).any { it.startsWith(prefix) }
    }

    fun dayOfYear(dateKey: String): Int {
        val cal = parseDateKey(dateKey) ?: localCalendar()
        return cal.get(Calendar.DAY_OF_YEAR)
    }

    fun daysBetween(fromDateKey: String, toDateKey: String): Int {
        val fromCal = parseDateKey(fromDateKey) ?: return 0
        val toCal = parseDateKey(toDateKey) ?: return 0
        val diffMillis = toCal.timeInMillis - fromCal.timeInMillis
        return kotlin.math.round(diffMillis.toDouble() / 86_400_000.0).toInt()
    }

    fun addMonths(dateKey: String, months: Int): String {
        val cal = parseDateKey(dateKey) ?: localCalendar()
        cal.add(Calendar.MONTH, months)
        return getLocalDateKey(cal)
    }

    fun last7DateKeys(todayKey: String = todayKey()): List<String> {
        return (-6..0).map { offset -> addDays(todayKey, offset) }
    }
}

fun String.toTurkishUpper(): String = this.uppercase(DateUtils.TR_LOCALE)
