package com.yidotech.yidovpntr.core

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LanguageManager {
    const val MODE_AUTO = "auto"
    const val MODE_TR = "tr"
    const val MODE_AZ = "az"

    /**
     * Resolves system language:
     * - Turkish (tr) -> "tr"
     * - Azerbaijani (az) -> "az"
     * - Any other language -> "tr" (default)
     */
    fun resolveLanguageTag(mode: String): String {
        return when (mode) {
            MODE_TR -> MODE_TR
            MODE_AZ -> MODE_AZ
            else -> {
                val systemLang = Locale.getDefault().language.lowercase(Locale.ROOT)
                when (systemLang) {
                    "az" -> MODE_AZ
                    "tr" -> MODE_TR
                    else -> MODE_TR
                }
            }
        }
    }

    fun applySavedLanguage(context: Context) {
        val mode = AppPreferences.getLanguageMode(context)
        val tag = resolveLanguageTag(mode)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    fun setLanguage(context: Context, mode: String) {
        AppPreferences.setLanguageMode(context, mode)
        val tag = resolveLanguageTag(mode)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        ConnectionLogger.info("Language updated -> mode=$mode, active=$tag")
    }
}
