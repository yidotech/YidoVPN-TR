package com.yidotech.yidovpntr.core

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.Color

data class AppIconOption(
    val index: Int,
    val code: String,
    val aliasClassName: String,
    val labelTr: String,
    val labelAz: String,
    val styleGroup: String,
    val bgStart: Color,
    val bgEnd: Color,
    val primaryColor: Color,
    val accentColor: Color
)

object AppIconCatalog {
    private val bgStartHex = listOf(
        0xFF09090D, 0xFF120624, 0xFF081C15, 0xFF1B102E, 0xFF0D0D14,
        0xFF240046, 0xFF05190A, 0xFF140B24, 0xFF0A0A0F, 0xFF1E1233
    )
    private val bgEndHex = listOf(
        0xFF1D0B38, 0xFF050508, 0xFF0E2D1F, 0xFF09090D, 0xFF183324,
        0xFF10002B, 0xFF0D2B1D, 0xFF000000, 0xFF2A0A4A, 0xFF072115
    )
    private val fgPrimaryHex = listOf(
        0xFF9D4EDD, 0xFF39FF14, 0xFFC77DFF, 0xFFFFFFFF, 0xFF7B2CBF,
        0xFF00FF87, 0xFFE0AAFF, 0xFFB5179E, 0xFF52FF72, 0xFFA855F7
    )
    private val fgAccentHex = listOf(
        0xFF39FF14, 0xFF9D4EDD, 0xFFFFFFFF, 0xFF39FF14, 0xFF00F5D4,
        0xFFFFFFFF, 0xFF39FF14, 0xFF39FF14, 0xFF9D4EDD, 0xFFF8FAFC
    )

    private val styleNamesTr = listOf(
        "Kalkan", "Pentagon", "Altıgen", "Daire", "Elmas",
        "Korumalı", "Sekizgen", "Zırh", "Geometrik", "Siber"
    )
    private val styleNamesAz = listOf(
        "Qalxan", "Pentaqon", "Altıbucaqlı", "Dairə", "Almaz",
        "Qoruyucu", "Səkkizbucaqlı", "Zireh", "Həndəsi", "Kiber"
    )
    private val colorNamesTr = listOf(
        "Mor Neon", "Yeşil Matrix", "Lavanta", "Saf Beyaz", "Ametist",
        "Elektrik Yeşil", "Orkide", "Fuşya", "Fıstık Neon", "Ultra Mor"
    )
    private val colorNamesAz = listOf(
        "Bənövşəyi Neon", "Yaşıl Matrix", "Lavanda", "Saf Ağ", "Ametist",
        "Elektrik Yaşıl", "Orxideya", "Fuşya", "Fıstıq Neon", "Ultra Bənövşəyi"
    )

    val allIcons: List<AppIconOption> = (1..100).map { i ->
        val p = (i - 1) % 10
        val s = (i - 1) / 10
        val code = "%03d".format(i)
        AppIconOption(
            index = i,
            code = code,
            aliasClassName = "com.yidotech.yidovpntr.IconAlias$code",
            labelTr = "${styleNamesTr[s]} · ${colorNamesTr[p]}",
            labelAz = "${styleNamesAz[s]} · ${colorNamesAz[p]}",
            styleGroup = styleNamesTr[s],
            bgStart = Color(bgStartHex[p]),
            bgEnd = Color(bgEndHex[(p + s) % 10]),
            primaryColor = Color(fgPrimaryHex[(p + s * 3) % 10]),
            accentColor = Color(fgAccentHex[(p + s * 7) % 10])
        )
    }

    fun switchAppIcon(context: Context, targetIndex: Int): Result<AppIconOption> = runCatching {
        val selected = allIcons.first { it.index == targetIndex.coerceIn(1, 100) }
        val pm = context.packageManager
        val pkg = context.packageName

        allIcons.forEach { option ->
            val state = if (option.index == selected.index) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                ComponentName(pkg, option.aliasClassName),
                state,
                PackageManager.DONT_KILL_APP
            )
        }

        AppPreferences.setIconIndex(context, selected.index)
        ConnectionLogger.info("App icon switched to #${selected.code} (${selected.labelTr})")
        selected
    }
}
