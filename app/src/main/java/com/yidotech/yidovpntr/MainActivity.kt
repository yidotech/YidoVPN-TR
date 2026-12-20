package com.yidotech.yidovpntr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.yidotech.yidovpntr.core.AppPreferences
import com.yidotech.yidovpntr.core.ConnectionLogger
import com.yidotech.yidovpntr.core.YidoVpnService
import com.yidotech.yidovpntr.ui.YidoVpnApp
import com.yidotech.yidovpntr.ui.theme.YidoVpnTheme

class MainActivity : AppCompatActivity() {

    private var themeIndexState by mutableIntStateOf(0)
    private var iconIndexState by mutableIntStateOf(1)
    private var languageModeState by mutableStateOf("auto")

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            dispatchVpnAction(YidoVpnService.ACTION_START)
        } else {
            val msg = getString(R.string.error_vpn_permission_denied)
            ConnectionLogger.warn(msg)
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* optional permission */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        themeIndexState = AppPreferences.getThemeIndex(this)
        iconIndexState = AppPreferences.getIconIndex(this)
        languageModeState = AppPreferences.getLanguageMode(this)

        requestNotificationPermissionIfNeeded()

        setContent {
            YidoVpnTheme(themeIndex = themeIndexState) {
                YidoVpnApp(
                    themeIndex = themeIndexState,
                    onSelectTheme = { idx ->
                        AppPreferences.setThemeIndex(this, idx)
                        themeIndexState = idx
                    },
                    iconIndex = iconIndexState,
                    onIconChanged = { idx ->
                        iconIndexState = idx
                    },
                    languageMode = languageModeState,
                    onLanguageModeChanged = { mode ->
                        languageModeState = mode
                    },
                    onStartVpn = { requestStartVpn() },
                    onStopVpn = { dispatchVpnAction(YidoVpnService.ACTION_STOP) }
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun requestStartVpn() {
        val prepareIntent = VpnService.prepare(this)
        if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            dispatchVpnAction(YidoVpnService.ACTION_START)
        }
    }

    private fun dispatchVpnAction(action: String) {
        try {
            val intent = Intent(this, YidoVpnService::class.java).apply {
                this.action = action
            }
            if (action == YidoVpnService.ACTION_START && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ContextCompat.startForegroundService(this, intent)
            } else {
                startService(intent)
            }
        } catch (t: Throwable) {
            val msg = getString(R.string.error_service_start_failed, t.message ?: t.javaClass.simpleName)
            ConnectionLogger.error(msg)
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
        }
    }
}
