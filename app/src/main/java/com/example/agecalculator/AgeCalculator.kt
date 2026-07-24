package com.example.agecalculator

import java.util.Calendar

data class AgeBreakdown(val years: Int, val months: Int, val days: Int)

data class ZodiacSign(
    val nameRes: Int,
    val descRes: Int
)

object AgeCalculator {

    // ---------------- Basic age breakdown (years / months / days) ----------------

    fun calculateAgeBreakdown(birth: Calendar, now: Calendar): AgeBreakdown {
        var years = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        var months = now.get(Calendar.MONTH) - birth.get(Calendar.MONTH)
        var days = now.get(Calendar.DAY_OF_MONTH) - birth.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months -= 1
            val prevMonth = Calendar.getInstance()
            prevMonth.time = now.time
            prevMonth.add(Calendar.MONTH, -1)
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        return AgeBreakdown(years, months, days)
    }

    // ---------------- Raw elapsed time ----------------

    fun totalMillisLived(birth: Calendar, now: Calendar): Long =
        now.timeInMillis - birth.timeInMillis

    fun totalDaysLived(birth: Calendar, now: Calendar): Long =
        totalMillisLived(birth, now) / (1000L * 60 * 60 * 24)

    fun totalMonthsLived(birth: Calendar, now: Calendar): Long {
        val breakdown = calculateAgeBreakdown(birth, now)
        return breakdown.years * 12L + breakdown.months
    }

    fun totalWeeksLived(birth: Calendar, now: Calendar): Long =
        totalDaysLived(birth, now) / 7

    fun totalHoursLived(birth: Calendar, now: Calendar): Long =
        totalMillisLived(birth, now) / (1000L * 60 * 60)

    fun totalMinutesLived(birth: Calendar, now: Calendar): Long =
        totalMillisLived(birth, now) / (1000L * 60)

    // ---------------- Next birthday countdown ----------------

    fun nextBirthday(birth: Calendar, now: Calendar): Calendar {
        val next = Calendar.getInstance()
        next.clear()
        next.set(now.get(Calendar.YEAR), birth.get(Calendar.MONTH), birth.get(Calendar.DAY_OF_MONTH))
        if (next.before(now)) {
            next.set(Calendar.YEAR, now.get(Calendar.YEAR) + 1)
        }
        return next
    }

    // ---------------- Season & day of week ----------------

    /** Returns a string resource id for the season name (Northern Hemisphere). */
    fun seasonResFor(birth: Calendar): Int {
        return when (birth.get(Calendar.MONTH)) {
            Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> R.string.season_spring
            Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> R.string.season_summer
            Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER -> R.string.season_autumn
            else -> R.string.season_winter
        }
    }

    fun dayOfWeekResFor(cal: Calendar): Int {
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> R.string.day_sunday
            Calendar.MONDAY -> R.string.day_monday
            Calendar.TUESDAY -> R.string.day_tuesday
            Calendar.WEDNESDAY -> R.string.day_wednesday
            Calendar.THURSDAY -> R.string.day_thursday
            Calendar.FRIDAY -> R.string.day_friday
            else -> R.string.day_saturday
        }
    }

    // ---------------- Fun facts ----------------

    /** Average adult resting breathing rate: ~16 breaths/minute. */
    fun estimatedBreaths(birth: Calendar, now: Calendar): Long =
        totalMinutesLived(birth, now) * 16

    /** Average resting heart rate: ~75 beats/minute. */
    fun estimatedHeartbeats(birth: Calendar, now: Calendar): Long =
        totalMinutesLived(birth, now) * 75

    /** Average person laughs roughly 15 times a day. */
    fun estimatedLaughs(birth: Calendar, now: Calendar): Long =
        totalDaysLived(birth, now) * 15

    /**
     * Estimated total years spent asleep, using realistic average sleep
     * hours-per-day for each stage of life rather than one flat rate —
     * a newborn sleeps far more than an adult, so the estimate walks
     * through each age-year of the person's life and applies the
     * appropriate average for that stage.
     */
    fun estimatedSleepYears(birth: Calendar, now: Calendar): Double {
        val breakdown = calculateAgeBreakdown(birth, now)
        var totalHours = 0.0

        for (ageYear in 0..breakdown.years) {
            val hoursPerDayAtThisAge = averageSleepHoursForAge(ageYear)
            val daysInThisAgeYear = if (ageYear == breakdown.years) {
                breakdown.months * 30.44 + breakdown.days // partial final year
            } else {
                365.25
            }
            totalHours += daysInThisAgeYear * hoursPerDayAtThisAge
        }
        return totalHours / (24 * 365.25)
    }

    private fun averageSleepHoursForAge(ageYears: Int): Double = when {
        ageYears < 1 -> 14.5
        ageYears < 3 -> 12.5
        ageYears < 6 -> 11.0
        ageYears < 13 -> 10.0
        ageYears < 18 -> 9.0
        ageYears < 65 -> 7.5
        else -> 7.0
    }

    // ---------------- Zodiac ----------------

    fun zodiacFor(birth: Calendar): ZodiacSign {
        val month = birth.get(Calendar.MONTH) + 1 // 1-indexed
        val day = birth.get(Calendar.DAY_OF_MONTH)

        return when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) ->
                ZodiacSign(R.string.zodiac_aries, R.string.zodiac_aries_desc)
            (month == 4 && day >= 20) || (month == 5 && day <= 20) ->
                ZodiacSign(R.string.zodiac_taurus, R.string.zodiac_taurus_desc)
            (month == 5 && day >= 21) || (month == 6 && day <= 20) ->
                ZodiacSign(R.string.zodiac_gemini, R.string.zodiac_gemini_desc)
            (month == 6 && day >= 21) || (month == 7 && day <= 22) ->
                ZodiacSign(R.string.zodiac_cancer, R.string.zodiac_cancer_desc)
            (month == 7 && day >= 23) || (month == 8 && day <= 22) ->
                ZodiacSign(R.string.zodiac_leo, R.string.zodiac_leo_desc)
            (month == 8 && day >= 23) || (month == 9 && day <= 22) ->
                ZodiacSign(R.string.zodiac_virgo, R.string.zodiac_virgo_desc)
            (month == 9 && day >= 23) || (month == 10 && day <= 22) ->
                ZodiacSign(R.string.zodiac_libra, R.string.zodiac_libra_desc)
            (month == 10 && day >= 23) || (month == 11 && day <= 21) ->
                ZodiacSign(R.string.zodiac_scorpio, R.string.zodiac_scorpio_desc)
            (month == 11 && day >= 22) || (month == 12 && day <= 21) ->
                ZodiacSign(R.string.zodiac_sagittarius, R.string.zodiac_sagittarius_desc)
            (month == 12 && day >= 22) || (month == 1 && day <= 19) ->
                ZodiacSign(R.string.zodiac_capricorn, R.string.zodiac_capricorn_desc)
            (month == 1 && day >= 20) || (month == 2 && day <= 18) ->
                ZodiacSign(R.string.zodiac_aquarius, R.string.zodiac_aquarius_desc)
            else ->
                ZodiacSign(R.string.zodiac_pisces, R.string.zodiac_pisces_desc)
        }
    }
}
