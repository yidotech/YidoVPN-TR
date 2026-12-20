package com.yidotech.yidovpntr.core

object DomainBlocklist {
    val builtInAdDomains: Set<String> = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "ads.youtube.com",
        "adnxs.com",
        "adsrvr.org",
        "rubiconproject.com",
        "pubmatic.com",
        "taboola.com",
        "outbrain.com",
        "popads.net",
        "unityads.unity3d.com",
        "applovin.com"
    )

    val builtInTrackerDomains: Set<String> = setOf(
        "google-analytics.com",
        "analytics.google.com",
        "app-measurement.com",
        "crashlytics.com",
        "mixpanel.com",
        "amplitude.com",
        "segment.io",
        "hotjar.com",
        "branch.io",
        "adjust.com",
        "appsflyer.com",
        "scorecardresearch.com"
    )

    private val domainRegex = Regex(
        pattern = "^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?)+$"
    )

    fun normalize(raw: String): String = raw.trim().lowercase()
        .removePrefix("https://")
        .removePrefix("http://")
        .substringBefore("/")
        .substringBefore(":")

    fun isValidDomain(raw: String): Boolean {
        val normalized = normalize(raw)
        return normalized.length <= 253 && domainRegex.matches(normalized)
    }

    fun activeBlockedCount(
        blockAds: Boolean,
        blockTrackers: Boolean,
        customDomains: Set<String>
    ): Int {
        var total = customDomains.size
        if (blockAds) total += builtInAdDomains.size
        if (blockTrackers) total += builtInTrackerDomains.size
        return total
    }

    fun shouldBlock(
        host: String,
        blockAds: Boolean,
        blockTrackers: Boolean,
        customDomains: Set<String>
    ): Boolean {
        val target = normalize(host)
        fun matchesAny(list: Set<String>): Boolean =
            list.any { blocked -> target == blocked || target.endsWith(".$blocked") }

        if (matchesAny(customDomains)) return true
        if (blockAds && matchesAny(builtInAdDomains)) return true
        if (blockTrackers && matchesAny(builtInTrackerDomains)) return true
        return false
    }
}
