package com.example.agecalculator

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ResultsActivity : BaseActivity() {

    private lateinit var birth: Calendar
    private lateinit var countdownText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var countdownRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        val birthMillis = intent.getLongExtra("birthMillis", -1L)
        birth = Calendar.getInstance()
        birth.timeInMillis = birthMillis

        val locale = if (LocaleHelper.getLanguage(this) == "en") Locale.US else Locale("ar")

        populateAgeSection(locale)
        populateUnitsSection(locale)
        setupCountdownSection(locale)
        populateFactsSection(locale)
        populateZodiacSection()
    }

    private fun populateAgeSection(locale: Locale) {
        val now = Calendar.getInstance()
        val breakdown = AgeCalculator.calculateAgeBreakdown(birth, now)
        findViewById<TextView>(R.id.ageSummaryText).text =
            getString(R.string.age_summary, breakdown.years, breakdown.months, breakdown.days)
    }

    private fun populateUnitsSection(locale: Locale) {
        val now = Calendar.getInstance()
        findViewById<TextView>(R.id.unitMonthsValue).text =
            formatNumber(AgeCalculator.totalMonthsLived(birth, now), locale)
        findViewById<TextView>(R.id.unitWeeksValue).text =
            formatNumber(AgeCalculator.totalWeeksLived(birth, now), locale)
        findViewById<TextView>(R.id.unitHoursValue).text =
            formatNumber(AgeCalculator.totalHoursLived(birth, now), locale)
        findViewById<TextView>(R.id.unitMinutesValue).text =
            formatNumber(AgeCalculator.totalMinutesLived(birth, now), locale)
    }

    private fun setupCountdownSection(locale: Locale) {
        val next = AgeCalculator.nextBirthday(birth, Calendar.getInstance())
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", locale)

        findViewById<TextView>(R.id.nextBirthdayDateText).text =
            getString(R.string.next_birthday_date, dateFormat.format(next.time))
        findViewById<TextView>(R.id.nextBirthdayDayText).text =
            getString(R.string.next_birthday_day, getString(AgeCalculator.dayOfWeekResFor(next)))

        countdownText = findViewById(R.id.countdownText)

        countdownRunnable = object : Runnable {
            override fun run() {
                val now = Calendar.getInstance()
                var diff = next.timeInMillis - now.timeInMillis
                if (diff < 0) diff = 0

                val days = diff / (1000 * 60 * 60 * 24)
                val hours = (diff / (1000 * 60 * 60)) % 24
                val minutes = (diff / (1000 * 60)) % 60
                val seconds = (diff / 1000) % 60

                countdownText.text = getString(
                    R.string.countdown_format, days.toInt(), hours.toInt(), minutes.toInt(), seconds.toInt()
                )
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(countdownRunnable!!)
    }

    private fun populateFactsSection(locale: Locale) {
        val now = Calendar.getInstance()

        val dayName = getString(AgeCalculator.dayOfWeekResFor(birth))
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", locale)
        findViewById<TextView>(R.id.factBirthDay).text =
            "${getString(R.string.fact_birth_day)}: $dayName (${dateFormat.format(birth.time)})"

        findViewById<TextView>(R.id.factSeason).text =
            "${getString(R.string.fact_season)}: ${getString(AgeCalculator.seasonResFor(birth))}"

        findViewById<TextView>(R.id.factBreaths).text =
            "${getString(R.string.fact_breaths)}: ${formatNumber(AgeCalculator.estimatedBreaths(birth, now), locale)}"

        findViewById<TextView>(R.id.factHeartbeats).text =
            "${getString(R.string.fact_heartbeats)}: ${formatNumber(AgeCalculator.estimatedHeartbeats(birth, now), locale)}"

        findViewById<TextView>(R.id.factLaughs).text =
            "${getString(R.string.fact_laughs)}: ${formatNumber(AgeCalculator.estimatedLaughs(birth, now), locale)}"

        val sleepYears = AgeCalculator.estimatedSleepYears(birth, now)
        findViewById<TextView>(R.id.factSleep).text =
            "${getString(R.string.fact_sleep)}: ${String.format(locale, "%.1f", sleepYears)}"
    }

    private fun populateZodiacSection() {
        val zodiac = AgeCalculator.zodiacFor(birth)
        findViewById<TextView>(R.id.zodiacNameText).text = getString(zodiac.nameRes)
        findViewById<TextView>(R.id.zodiacDescText).text = getString(zodiac.descRes)
    }

    private fun formatNumber(value: Long, locale: Locale): String =
        String.format(locale, "%,d", value)

    override fun onDestroy() {
        super.onDestroy()
        countdownRunnable?.let { handler.removeCallbacks(it) }
    }
}
