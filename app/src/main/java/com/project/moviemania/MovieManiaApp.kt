package com.project.moviemania

import android.app.Application
import com.project.moviemania.di.appModules
import com.project.moviemania.ui.settings.ThemePrefs
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MovieManiaApp : Application() {

    // Jalankan tema tersimpan & daftarkan modul Koin saat app pertama kali dibuka
    override fun onCreate() {
        super.onCreate()
        ThemePrefs.applySaved(this)
        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@MovieManiaApp)
            modules(appModules)
        }
    }
}
