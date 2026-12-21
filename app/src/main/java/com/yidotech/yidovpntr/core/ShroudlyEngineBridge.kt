package com.yidotech.yidovpntr.core

import java.io.File

/**
 * Clean adapter boundary for the upstream Shroudly native core engine
 * (https://github.com/umutxyp/Shroudly — MIT License, Copyright (c) 2026 CODESHARE TECHNOLOGY LTD).
 *
 * NOTE: Because the upstream native binaries (`shroudly-core` / `hev-socks5-tunnel` .so files)
 * cannot be fetched in an offline build environment, this bridge checks for their presence at
 * runtime and exposes clear hook points for local integration.
 */
object ShroudlyEngineBridge {
    private val expectedLibraries = listOf("hev-socks5-tunnel", "shroudly_core")

    fun isNativeCoreAvailable(nativeLibraryDir: String): Boolean {
        val dir = File(nativeLibraryDir)
        if (!dir.exists() || !dir.isDirectory) return false
        return expectedLibraries.all { libName ->
            File(dir, "lib${libName}.so").exists()
        }
    }

    fun startEngine(
        tunFd: Int,
        dnsServer: String,
        nativeLibraryDir: String
    ): Boolean {
        if (!isNativeCoreAvailable(nativeLibraryDir)) {
            ConnectionLogger.warn(
                "Shroudly native core (.so) bulunamadı. TUN arayüzü (fd=$tunFd, DNS=$dnsServer) " +
                    "yerel modda açıldı; DPI-bypass tüneli için README entegrasyon adımlarını uygulayın."
            )
            return false
        }

        // TODO(Shroudly-Native): Yerel depodan kopyalanan libshroudly_core.so ve
        // libhev-socks5-tunnel.so JNI giriş noktalarını burada çağırın.
        ConnectionLogger.error(
            "Native kütüphaneler bulunsa bile motor başlatma entegrasyonu eksik."
        )
        return false
    }

    fun stopEngine() {
        // TODO(Shroudly-Native): Aktif yerel engine / hev-socks5-tunnel oturumunu sonlandırın.
        ConnectionLogger.info("Shroudly engine bridge stopped")
    }
}
