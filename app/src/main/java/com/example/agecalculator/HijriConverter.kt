package com.example.agecalculator

import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.floor

object HijriConverter {

    fun hijriToGregorian(year: Int, month: Int, day: Int): Calendar {
        val jd = islamicToJulianDay(year, month, day)
        val (gy, gm, gd) = julianDayToGregorian(jd)

        val gregorian = Calendar.getInstance()
        gregorian.clear()
        gregorian.set(gy, gm - 1, gd)
        return gregorian
    }

    fun gregorianToHijri(gregorian: Calendar): Triple<Int, Int, Int> {
        val jd = gregorianToJulianDay(
            gregorian.get(Calendar.YEAR),
            gregorian.get(Calendar.MONTH) + 1,
            gregorian.get(Calendar.DAY_OF_MONTH)
        )
        return julianDayToIslamic(jd)
    }

    private fun gregorianToJulianDay(y: Int, m: Int, d: Int): Long {
        val a = (14 - m) / 12
        val y2 = y + 4800L - a
        val m2 = m + 12 * a - 3
        return d + (153L * m2 + 2) / 5 + 365L * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045
    }

    private fun julianDayToGregorian(jd: Long): Triple<Int, Int, Int> {
        val a = jd + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + m / 10).toInt()
        return Triple(year, month, day)
    }

    private fun islamicToJulianDay(y: Int, m: Int, d: Int): Long {
        return d + ceil(29.5 * (m - 1)).toLong() + (y - 1).toLong() * 354L +
            floor((3 + 11.0 * y) / 30.0).toLong() + 1948440 - 1
    }

    private fun julianDayToIslamic(jd: Long): Triple<Int, Int, Int> {
        val jdMod = jd - 1948440 + 10632
        val n = (jdMod - 1) / 10631
        val jdMod2 = jdMod - 10631 * n + 354
        val j = ((10985 - jdMod2) / 5316) * ((50 * jdMod2) / 17719) +
            (jdMod2 / 5670) * ((43 * jdMod2) / 15238)
        val jdMod3 = jdMod2 - ((30 - j) / 15) * ((17719 * j) / 50) -
            (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * jdMod3) / 709
        val day = jdMod3 - (709 * month) / 24
        val year = 30 * n + j - 30
        return Triple(year.toInt(), month.toInt(), day.toInt())
    }

    val hijriMonthNamesAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val hijriMonthNamesEn = arrayOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Awwal", "Jumada al-Thani",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
}
