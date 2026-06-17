package com.telegramvault

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.telegramvault.data.local.prefs.AppPreferences
import com.telegramvault.utils.LocaleHelper
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltAndroidApp
class TelegramVaultApp : Application() {

    @Inject lateinit var prefs: AppPreferences

    override fun onCreate() {
        super.onCreate()     // Hilt injection happens inside super.onCreate()
        instance = this

        // ── FIX: apply saved theme immediately on startup ──────────
        // runBlocking is acceptable here — DataStore read is very fast
        // and the app needs the correct night mode before any Activity starts.
        val savedTheme = runBlocking {
            try { prefs.theme.first() } catch (e: Exception) { "dark" }
        }
        applyTheme(savedTheme)
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
    }

    /**
     * Applies night-mode preference.
     * The app is designed as a "space" dark theme — "dark" = full cosmic dark,
     * "light" = system default light, "system" = follows OS.
     */
    fun applyTheme(theme: String) {
        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                "dark"   -> AppCompatDelegate.MODE_NIGHT_YES
                "light"  -> AppCompatDelegate.MODE_NIGHT_NO
                else     -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    companion object {
        lateinit var instance: TelegramVaultApp
            private set
    }
}
