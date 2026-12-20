package academy.rayan.app.ui

import java.time.Instant
import java.time.ZoneId

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun String.toPersianDigits(): String = map { if (it in '0'..'9') persianDigits[it - '0'] else it }.joinToString("")

fun Number.fa(): String = toString().toPersianDigits()

private val jalaliMonths = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)

fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
        ((gy2 + 399) / 400) + gd + gdm[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + days / 31
        jd = 1 + days % 31
    } else {
        jm = 7 + (days - 186) / 30
        jd = 1 + (days - 186) % 30
    }
    return Triple(jy, jm, jd)
}

fun jalaliDate(millis: Long): String {
    val d = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
    val (y, m, day) = gregorianToJalali(d.year, d.monthValue, d.dayOfMonth)
    return "${day.fa()} ${jalaliMonths[m - 1]} ${y.fa()}"
}

/** «۳ ساعت پیش»، «دیروز» … و برای قدیمی‌ترها تاریخ شمسی. */
fun timeAgoFa(millis: Long, now: Long = System.currentTimeMillis()): String {
    if (millis <= 0L) return ""
    val diff = (now - millis).coerceAtLeast(0L)
    val minutes = diff / 60_000
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 1 -> "همین الان"
        minutes < 60 -> "${minutes.fa()} دقیقه پیش"
        hours < 24 -> "${hours.fa()} ساعت پیش"
        days == 1L -> "دیروز"
        days < 7 -> "${days.fa()} روز پیش"
        else -> jalaliDate(millis)
    }
}

fun viewsFa(views: Long): String = when {
    views >= 1_000_000 -> compact(views / 1_000_000.0) + " میلیون"
    views >= 1_000 -> compact(views / 1_000.0) + " هزار"
    else -> views.fa()
}

private fun compact(v: Double): String {
    val rounded = Math.round(v * 10) / 10.0
    val text = if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
    return text.replace('.', '٫').toPersianDigits()
}
