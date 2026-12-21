package com.yidotech.yidovpntr.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.yidotech.yidovpntr.MainActivity
import com.yidotech.yidovpntr.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class YidoVpnService : VpnService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tunInterface: ParcelFileDescriptor? = null
    private var uptimeJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopVpn()
            ACTION_TOGGLE -> {
                if (_runtimeState.value.status == VpnStatus.CONNECTED ||
                    _runtimeState.value.status == VpnStatus.CONNECTING
                ) {
                    stopVpn()
                } else {
                    startVpn()
                }
            }
            ACTION_START, null -> startVpn()
        }
        return START_STICKY
    }

    private fun startVpn() {
        if (_runtimeState.value.status == VpnStatus.CONNECTED ||
            _runtimeState.value.status == VpnStatus.CONNECTING
        ) {
            return
        }

        val dns = AppPreferences.resolveActiveDns(this)
        val blockedCount = DomainBlocklist.activeBlockedCount(
            blockAds = AppPreferences.isBlockAdsEnabled(this),
            blockTrackers = AppPreferences.isBlockTrackersEnabled(this),
            customDomains = AppPreferences.getCustomDomains(this)
        )

        _runtimeState.value = VpnRuntimeState(
            status = VpnStatus.CONNECTING,
            activeDns = dns,
            uptimeSeconds = 0L,
            blockedCount = blockedCount,
            lastError = null
        )

        ConnectionLogger.info("VPN connecting (DNS=$dns, blockedDomains=$blockedCount)")
        startForeground(
            NOTIFICATION_ID,
            buildNotification(
                title = getString(R.string.notif_title_connecting),
                text = getString(R.string.notif_text_connecting)
            )
        )

        try {
            val builder = Builder()
                .setSession(getString(R.string.app_name))
                .setMtu(1500)
                .addAddress("10.111.0.2", 32)
                .addDnsServer(dns)
                .addRoute(dns, 32)
                .setBlocking(false)

            // Prevent the VPN app itself from looping back into its own TUN interface
            runCatching { builder.addDisallowedApplication(packageName) }

            val pfd = builder.establish()
                ?: throw IllegalStateException("VpnService.Builder.establish() returned null")

            tunInterface = pfd
            val nativeAttached = ShroudlyEngineBridge.startEngine(
                tunFd = pfd.fd,
                dnsServer = dns,
                nativeLibraryDir = applicationInfo.nativeLibraryDir
            )

            if (!nativeAttached) {
                throw IllegalStateException(
                    "VPN motoru entegre edilmemiş veya başlatılamadı."
                )
            }

            _runtimeState.value = _runtimeState.value.copy(
                status = VpnStatus.CONNECTED,
                nativeEngineAttached = nativeAttached,
                lastError = null
            )

            ConnectionLogger.info("VPN connected (TUN fd=${pfd.fd}, nativeEngine=$nativeAttached)")
            startUptimeTicker(dns)
        } catch (t: Throwable) {
            val message = t.message ?: t.javaClass.simpleName
            ConnectionLogger.error("VPN establish failed: $message")
            _runtimeState.value = VpnRuntimeState(
                status = VpnStatus.ERROR,
                activeDns = dns,
                blockedCount = blockedCount,
                lastError = getString(R.string.error_vpn_establish_failed, message)
            )
            cleanupTunnel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun startUptimeTicker(dns: String) {
        uptimeJob?.cancel()
        uptimeJob = serviceScope.launch {
            var seconds = 0L
            while (isActive && _runtimeState.value.status == VpnStatus.CONNECTED) {
                val formatted = formatUptime(seconds)
                _runtimeState.value = _runtimeState.value.copy(uptimeSeconds = seconds)
                val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.notify(
                    NOTIFICATION_ID,
                    buildNotification(
                        title = getString(R.string.notif_title_connected),
                        text = getString(R.string.notif_text_connected, dns, formatted)
                    )
                )
                delay(1000L)
                seconds++
            }
        }
    }

    private fun stopVpn() {
        _runtimeState.value = _runtimeState.value.copy(status = VpnStatus.DISCONNECTING)
        ConnectionLogger.info("VPN disconnecting…")
        cleanupTunnel()
        _runtimeState.value = VpnRuntimeState(
            status = VpnStatus.DISCONNECTED,
            activeDns = AppPreferences.resolveActiveDns(this),
            blockedCount = DomainBlocklist.activeBlockedCount(
                blockAds = AppPreferences.isBlockAdsEnabled(this),
                blockTrackers = AppPreferences.isBlockTrackersEnabled(this),
                customDomains = AppPreferences.getCustomDomains(this)
            )
        )
        ConnectionLogger.info("VPN disconnected")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun cleanupTunnel() {
        uptimeJob?.cancel()
        uptimeJob = null
        ShroudlyEngineBridge.stopEngine()
        runCatching { tunInterface?.close() }
        tunInterface = null
    }

    private fun buildNotification(title: String, text: String): Notification {
        ensureNotificationChannel(this)

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, YidoVpnService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_001)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onRevoke() {
        ConnectionLogger.warn("VPN permission revoked by system")
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        cleanupTunnel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "yidovpn_tr_status"
        const val NOTIFICATION_ID = 2026
        const val ACTION_START = "com.yidotech.yidovpntr.action.START"
        const val ACTION_STOP = "com.yidotech.yidovpntr.action.STOP"
        const val ACTION_TOGGLE = "com.yidotech.yidovpntr.action.TOGGLE"

        private val _runtimeState = MutableStateFlow(VpnRuntimeState())
        val runtimeState: StateFlow<VpnRuntimeState> = _runtimeState.asStateFlow()

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notif_channel_name),
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = context.getString(R.string.notif_channel_desc)
                        setShowBadge(false)
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }

        fun formatUptime(seconds: Long): String {
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        }
    }
}
