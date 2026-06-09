package com.project.moviemania.ui.settings

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class ThemePrefs(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentMode(): Int {
        return prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO)
    }

    fun saveMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME, mode).apply()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    companion object {
        private const val PREFS_NAME = "app_settings"
        private const val KEY_THEME = "theme_mode"

        fun applySaved(context: Context) {
            val mode = context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO)
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }
}
