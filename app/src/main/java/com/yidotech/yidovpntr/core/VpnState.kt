package com.yidotech.yidovpntr.core

enum class VpnStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
    ERROR
}

data class VpnRuntimeState(
    val status: VpnStatus = VpnStatus.DISCONNECTED,
    val activeDns: String = "94.140.14.14",
    val uptimeSeconds: Long = 0L,
    val blockedCount: Int = 0,
    val lastError: String? = null,
    val nativeEngineAttached: Boolean = false
)
