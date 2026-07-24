package com.example.agecalculator

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.UmmAlQuraCalendar
import java.util.Calendar

/**
 * Converts between Hijri (Umm al-Qura) and Gregorian dates using Android's
 * built-in ICU calendar classes — no external library needed.
 */
object HijriConverter {

    /** Hijri year/month/day -> a standard Gregorian java.util.Calendar */
    fun hijriToGregorian(year: Int, month: Int, day: Int): Calendar {
        val hijri = UmmAlQuraCalendar()
        hijri.clear()
        hijri.set(year, month - 1, day) // ICU months are 0-indexed
        val millis = hijri.timeInMillis

        val gregorian = Calendar.getInstance()
        gregorian.clear()
        gregorian.timeInMillis = millis
        return gregorian
    }

    /** Gregorian Calendar -> Hijri year/month/day (month is 1-indexed) */
    fun gregorianToHijri(gregorian: Calendar): Triple<Int, Int, Int> {
        val hijri = UmmAlQuraCalendar()
        hijri.timeInMillis = gregorian.timeInMillis
        return Triple(
            hijri.get(IcuCalendar.YEAR),
            hijri.get(IcuCalendar.MONTH) + 1,
            hijri.get(IcuCalendar.DAY_OF_MONTH)
        )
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
