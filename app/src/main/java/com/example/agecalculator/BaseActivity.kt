package com.example.agecalculator

import android.content.Context
import androidx.appcompat.app.AppCompatActivity

/**
 * Every activity in this app extends this instead of AppCompatActivity
 * directly, so the user's chosen language (set once on the language screen)
 * is applied consistently everywhere without repeating the locale-wrapping
 * code on every screen.
 */
open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }
}
