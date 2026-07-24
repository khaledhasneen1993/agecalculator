package com.example.agecalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button

class LanguageActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        findViewById<Button>(R.id.arabicButton).setOnClickListener {
            selectLanguage("ar")
        }
        findViewById<Button>(R.id.englishButton).setOnClickListener {
            selectLanguage("en")
        }
    }

    private fun selectLanguage(code: String) {
        LocaleHelper.setLanguage(this, code)
        startActivity(Intent(this, InputActivity::class.java))
        finish()
    }
}
