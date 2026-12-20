package com.yidotech.yidovpntr

import android.app.Application
import com.yidotech.yidovpntr.core.ConnectionLogger
import com.yidotech.yidovpntr.core.LanguageManager
import com.yidotech.yidovpntr.core.YidoVpnService

class YidoVpnApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LanguageManager.applySavedLanguage(this)
        YidoVpnService.ensureNotificationChannel(this)
        ConnectionLogger.info("YidoVPN TR initialized (YidoTech)")
    }
}
