package com.example.agecalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.NumberPicker
import android.widget.Toast
import java.util.Calendar

class InputActivity : BaseActivity() {

    private lateinit var dayPicker: NumberPicker
    private lateinit var monthPicker: NumberPicker
    private lateinit var yearPicker: NumberPicker
    private lateinit var gregorianToggle: Button
    private lateinit var hijriToggle: Button

    private var isHijri = false

    private val gregorianMonthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_input)

        dayPicker = findViewById(R.id.dayPicker)
        monthPicker = findViewById(R.id.monthPicker)
        yearPicker = findViewById(R.id.yearPicker)
        gregorianToggle = findViewById(R.id.gregorianToggle)
        hijriToggle = findViewById(R.id.hijriToggle)

        dayPicker.minValue = 1
        dayPicker.maxValue = 31

        setupGregorianMode()

        gregorianToggle.setOnClickListener {
            isHijri = false
            setupGregorianMode()
            highlightToggle()
        }
        hijriToggle.setOnClickListener {
            isHijri = true
            setupHijriMode()
            highlightToggle()
        }
        highlightToggle()

        findViewById<Button>(R.id.calculateButton).setOnClickListener { onCalculateClicked() }
    }

    private fun setupGregorianMode() {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        yearPicker.minValue = currentYear - 120
        yearPicker.maxValue = currentYear
        yearPicker.value = currentYear - 25

        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        monthPicker.displayedValues = gregorianMonthNames
    }

    private fun setupHijriMode() {
        val currentHijriYear = HijriConverter.gregorianToHijri(Calendar.getInstance()).first
        yearPicker.minValue = currentHijriYear - 125
        yearPicker.maxValue = currentHijriYear
        yearPicker.value = currentHijriYear - 26

        monthPicker.minValue = 1
        monthPicker.maxValue = 12
        val names = if (LocaleHelper.getLanguage(this) == "en")
            HijriConverter.hijriMonthNamesEn else HijriConverter.hijriMonthNamesAr
        monthPicker.displayedValues = names
    }

    private fun highlightToggle() {
        gregorianToggle.setBackgroundResource(if (!isHijri) R.drawable.bg_button else R.drawable.bg_card)
        gregorianToggle.setTextColor(if (!isHijri) 0xFF1A1A40.toInt() else 0xFFFFFFFF.toInt())
        hijriToggle.setBackgroundResource(if (isHijri) R.drawable.bg_button else R.drawable.bg_card)
        hijriToggle.setTextColor(if (isHijri) 0xFF1A1A40.toInt() else 0xFFFFFFFF.toInt())
    }

    private fun onCalculateClicked() {
        val day = dayPicker.value
        val month = monthPicker.value
        val year = yearPicker.value

        val birthCalendar: Calendar = try {
            if (isHijri) {
                HijriConverter.hijriToGregorian(year, month, day)
            } else {
                val cal = Calendar.getInstance()
                cal.clear()
                cal.set(year, month - 1, day)
                cal
            }
        } catch (e: Exception) {
            Toast.makeText(this, R.string.invalid_date, Toast.LENGTH_SHORT).show()
            return
        }

        // Reject future birth dates or nonsensical results
        if (birthCalendar.after(Calendar.getInstance())) {
            Toast.makeText(this, R.string.invalid_date, Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, ResultsActivity::class.java)
        intent.putExtra("birthMillis", birthCalendar.timeInMillis)
        startActivity(intent)
    }
}
