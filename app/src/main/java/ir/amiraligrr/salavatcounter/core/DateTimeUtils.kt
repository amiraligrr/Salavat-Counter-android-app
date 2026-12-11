package ir.amiraligrr.salavatcounter.core

import android.content.Context
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.text.DateFormat

data class JalaliDate(val year: Int, val month: Int, val day: Int)

private val PersianLocale = Locale.forLanguageTag("fa-IR")

private val jalaliBreaks = intArrayOf(
    -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
    1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
)

private data class JalCal(val leap: Int, val gy: Int, val march: Int)

/**
 * Port of the well-tested jalaali-js calendar calculation (the algorithm accounts for the
 * astronomical break years, including the 1403 case that simpler 33-year formulas get wrong).
 */
private fun jalCal(jy: Int): JalCal {
    var leapJ = -14
    var jp = jalaliBreaks[0]
    var jump = 0
    for (index in 1 until jalaliBreaks.size) {
        val jm = jalaliBreaks[index]
        jump = jm - jp
        if (jy < jm) break
        leapJ += (jump / 33) * 8 + (jump % 33) / 4
        jp = jm
    }
    var n = jy - jp
    leapJ += (n / 33) * 8 + (n % 33 + 3) / 4
    if (jump % 33 == 4 && jump - n == 4) leapJ += 1
    val gy = jy + 621
    val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
    val march = 20 + leapJ - leapG
    if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
    var leap = ((n + 1) % 33 - 1) % 4
    if (leap == -1) leap = 4
    return JalCal(leap = leap, gy = gy, march = march)
}

fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
    val gregorian = LocalDate.of(gy, gm, gd)
    val epochDay = gregorian.toEpochDay()
    var jy = gy - 621
    val cal = jalCal(jy)
    val firstFarvardin = LocalDate.of(cal.gy, 3, cal.march).toEpochDay()
    var k = epochDay - firstFarvardin
    if (k >= 0) {
        if (k <= 185) {
            val jm = 1 + (k / 31).toInt()
            val jd = (k % 31).toInt() + 1
            return JalaliDate(jy, jm, jd)
        }
        k -= 186
    } else {
        jy -= 1
        k += 179
        if (cal.leap == 1) k += 1
    }
    val jm = 7 + (k / 30).toInt()
    val jd = (k % 30).toInt() + 1
    return JalaliDate(jy, jm, jd)
}

fun epochDayToJalali(epochDay: Long): JalaliDate {
    val date = LocalDate.ofEpochDay(epochDay)
    return gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
}

fun toPersianDigits(input: String): String {
    val builder = StringBuilder(input.length)
    for (char in input) {
        builder.append(
            when (char) {
                in '0'..'9' -> ('\u06F0'.code + (char - '0')).toChar()
                else -> char
            },
        )
    }
    return builder.toString()
}

/** Accepts Latin, Persian and Arabic-Indic digits and common grouping separators. */
fun normalizeDigits(input: String): String {
    val builder = StringBuilder(input.length)
    for (char in input.trim()) {
        when (char) {
            in '0'..'9' -> builder.append(char)
            in '\u06F0'..'\u06F9' -> builder.append('0' + (char - '\u06F0'))
            in '\u0660'..'\u0669' -> builder.append('0' + (char - '\u0660'))
            ',', '٬', '٫', ' ', '\u200C' -> Unit
            else -> builder.append(char)
        }
    }
    return builder.toString()
}

fun parseLocalizedInt(input: String): Int? =
    normalizeDigits(input).takeIf { it.isNotEmpty() && it.all(Char::isDigit) }?.toIntOrNull()

fun Context.isPersianUi(): Boolean {
    val locale = resources.configuration.locales[0]
    return locale.language == "fa"
}

fun Context.localizedNumber(value: Int): String = localizedNumber(value.toLong())

fun Context.localizedNumber(value: Long): String {
    val raw = java.text.NumberFormat.getIntegerInstance(
        if (isPersianUi()) PersianLocale else Locale.ENGLISH,
    ).format(value)
    return if (isPersianUi()) toPersianDigits(raw) else raw
}

fun Context.formatShortDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return if (isPersianUi()) {
        val jalali = gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
        val months = resources.getStringArray(ir.amiraligrr.salavatcounter.R.array.jalali_months)
        toPersianDigits("${jalali.day} ${months.getOrElse(jalali.month - 1) { "" }}")
    } else {
        date.format(DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH))
    }
}

fun Context.formatLongDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return if (isPersianUi()) {
        val jalali = gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)
        val months = resources.getStringArray(ir.amiraligrr.salavatcounter.R.array.jalali_months)
        val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, PersianLocale)
        toPersianDigits("$weekday ${jalali.day} ${months.getOrElse(jalali.month - 1) { "" }} ${jalali.year}")
    } else {
        date.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.ENGLISH))
    }
}

fun Context.formatTime(epochMillis: Long): String {
    val locale = if (isPersianUi()) PersianLocale else Locale.ENGLISH
    val text = DateFormat.getTimeInstance(DateFormat.SHORT, locale)
        .format(java.util.Date(epochMillis))
    return if (isPersianUi()) toPersianDigits(text) else text
}

fun Context.formatDateTime(epochMillis: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    return "${formatLongDate(date.toEpochDay())} · ${formatTime(epochMillis)}"
}

fun Context.formatDayHeader(epochDay: Long, todayEpochDay: Long): String = when (epochDay) {
    todayEpochDay -> getString(ir.amiraligrr.salavatcounter.R.string.date_today)
    todayEpochDay - 1 -> getString(ir.amiraligrr.salavatcounter.R.string.date_yesterday)
    else -> formatLongDate(epochDay)
}

fun Context.weekdayNarrow(epochDay: Long): String {
    val locale = if (isPersianUi()) PersianLocale else Locale.ENGLISH
    val day = LocalDate.ofEpochDay(epochDay).dayOfWeek
    return day.getDisplayName(TextStyle.NARROW, locale)
        .ifBlank { day.getDisplayName(TextStyle.SHORT, locale) }
}

fun Context.weekdayShort(epochDay: Long): String {
    val locale = if (isPersianUi()) PersianLocale else Locale.ENGLISH
    return LocalDate.ofEpochDay(epochDay).dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
}

fun todayEpochDay(zoneId: ZoneId = ZoneId.systemDefault()): Long =
    LocalDate.now(zoneId).toEpochDay()

fun startOfWeekEpochDay(epochDay: Long, persian: Boolean): Long {
    val date = LocalDate.ofEpochDay(epochDay)
    val firstDay = if (persian) DayOfWeek.SATURDAY else DayOfWeek.MONDAY
    val diff = (date.dayOfWeek.value - firstDay.value + 7) % 7
    return epochDay - diff
}

fun currentStreak(activeEpochDays: Set<Long>, today: Long): Int {
    var cursor = if (today in activeEpochDays) today else today - 1
    var streak = 0
    while (cursor in activeEpochDays) {
        streak += 1
        cursor -= 1
    }
    return streak
}

fun longestStreak(activeEpochDays: Set<Long>): Int {
    if (activeEpochDays.isEmpty()) return 0
    val sorted = activeEpochDays.sorted()
    var best = 1
    var run = 1
    for (index in 1 until sorted.size) {
        run = if (sorted[index] == sorted[index - 1] + 1) run + 1 else 1
        if (run > best) best = run
    }
    return best
}

fun formatDuration(context: Context, minutes: Int): String = when {
    minutes < 1 -> context.getString(ir.amiraligrr.salavatcounter.R.string.duration_seconds, context.localizedNumber(0))
    minutes < 60 -> context.getString(ir.amiraligrr.salavatcounter.R.string.duration_minutes, context.localizedNumber(minutes))
    else -> context.getString(
        ir.amiraligrr.salavatcounter.R.string.duration_hours_minutes,
        context.localizedNumber(minutes / 60),
        context.localizedNumber(minutes % 60),
    )
}
