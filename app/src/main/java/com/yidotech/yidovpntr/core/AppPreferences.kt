package com.yidotech.yidovpntr.core

import android.content.Context
import android.content.SharedPreferences

data class DnsPreset(
    val id: String,
    val label: String,
    val primaryIp: String,
    val secondaryIp: String
)

object AppPreferences {
    private const val PREF_NAME = "yidovpn_tr_prefs"
    private const val KEY_THEME_INDEX = "theme_index"
    private const val KEY_ICON_INDEX = "icon_index"
    private const val KEY_LANGUAGE_MODE = "language_mode"
    private const val KEY_DNS_PRESET = "dns_preset"
    private const val KEY_CUSTOM_DNS = "custom_dns"
    private const val KEY_BLOCK_ADS = "block_ads"
    private const val KEY_BLOCK_TRACKERS = "block_trackers"
    private const val KEY_CUSTOM_DOMAINS = "custom_domains"

    val dnsPresets: List<DnsPreset> = listOf(
        DnsPreset("cloudflare", "Cloudflare", "1.1.1.1", "1.0.0.1"),
        DnsPreset("quad9", "Quad9", "9.9.9.9", "149.112.112.112"),
        DnsPreset("adguard", "AdGuard DNS", "94.140.14.14", "94.140.15.15"),
        DnsPreset("google", "Google DNS", "8.8.8.8", "8.8.4.4"),
        DnsPreset("custom", "Özel / Xüsusi", "", "")
    )

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getThemeIndex(context: Context): Int = prefs(context).getInt(KEY_THEME_INDEX, 0).coerceIn(0, 9)
    fun setThemeIndex(context: Context, index: Int) {
        prefs(context).edit().putInt(KEY_THEME_INDEX, index.coerceIn(0, 9)).apply()
    }

    fun getIconIndex(context: Context): Int = prefs(context).getInt(KEY_ICON_INDEX, 1).coerceIn(1, 100)
    fun setIconIndex(context: Context, index: Int) {
        prefs(context).edit().putInt(KEY_ICON_INDEX, index.coerceIn(1, 100)).apply()
    }

    fun getLanguageMode(context: Context): String = prefs(context).getString(KEY_LANGUAGE_MODE, LanguageManager.MODE_AUTO)
        ?: LanguageManager.MODE_AUTO

    fun setLanguageMode(context: Context, mode: String) {
        prefs(context).edit().putString(KEY_LANGUAGE_MODE, mode).apply()
    }

    fun getDnsPresetId(context: Context): String = prefs(context).getString(KEY_DNS_PRESET, "adguard") ?: "adguard"
    fun setDnsPresetId(context: Context, presetId: String) {
        prefs(context).edit().putString(KEY_DNS_PRESET, presetId).apply()
    }

    fun getCustomDns(context: Context): String = prefs(context).getString(KEY_CUSTOM_DNS, "") ?: ""
    fun setCustomDns(context: Context, ip: String) {
        prefs(context).edit().putString(KEY_CUSTOM_DNS, ip.trim()).apply()
    }

    fun resolveActiveDns(context: Context): String {
        val presetId = getDnsPresetId(context)
        if (presetId == "custom") {
            val custom = getCustomDns(context)
            return if (isValidIpv4(custom)) custom else "94.140.14.14"
        }
        return dnsPresets.firstOrNull { it.id == presetId }?.primaryIp ?: "94.140.14.14"
    }

    fun isBlockAdsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_BLOCK_ADS, true)
    fun setBlockAdsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_BLOCK_ADS, enabled).apply()
    }

    fun isBlockTrackersEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_BLOCK_TRACKERS, true)
    fun setBlockTrackersEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_BLOCK_TRACKERS, enabled).apply()
    }

    fun getCustomDomains(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_CUSTOM_DOMAINS, emptySet())?.toSet() ?: emptySet()

    fun addCustomDomain(context: Context, raw: String): Boolean {
        val normalized = DomainBlocklist.normalize(raw)
        if (!DomainBlocklist.isValidDomain(normalized)) return false
        val current = getCustomDomains(context).toMutableSet()
        current.add(normalized)
        prefs(context).edit().putStringSet(KEY_CUSTOM_DOMAINS, current).apply()
        return true
    }

    fun removeCustomDomain(context: Context, domain: String) {
        val current = getCustomDomains(context).toMutableSet()
        current.remove(domain)
        prefs(context).edit().putStringSet(KEY_CUSTOM_DOMAINS, current).apply()
    }

    fun isValidIpv4(value: String): Boolean {
        val parts = value.trim().split(".")
        if (parts.size != 4) return false
        return parts.all { part ->
            val num = part.toIntOrNull() ?: return@all false
            num in 0..255 && part == num.toString()
        }
    }
}
