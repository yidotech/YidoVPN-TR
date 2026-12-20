package com.yidotech.yidovpntr.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class YidoThemePreset(
    val index: Int,
    val nameTr: String,
    val nameAz: String,
    val descriptionTr: String,
    val descriptionAz: String,
    val colorScheme: ColorScheme
)

object YidoThemes {
    val all: List<YidoThemePreset> = listOf(
        YidoThemePreset(
            0, "Yido Cyber", "Yido Kiber",
            "Klasik mor, neon yeşil ve derin siyah",
            "Klassik bənövşəyi, neon yaşıl və dərin qara",
            darkColorScheme(
                primary = Color(0xFF9D4EDD),
                secondary = Color(0xFF39FF14),
                tertiary = Color(0xFFFFFFFF),
                background = Color(0xFF09090D),
                surface = Color(0xFF14131D),
                surfaceVariant = Color(0xFF1F1C2E),
                onPrimary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF050A05),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFF5F3FF)
            )
        ),
        YidoThemePreset(
            1, "Neon Matrix", "Neon Matrix",
            "Ağırlıklı neon yeşil ve saf siyah OLED",
            "Ağırlıqlı neon yaşıl və saf qara OLED",
            darkColorScheme(
                primary = Color(0xFF39FF14),
                secondary = Color(0xFF9D4EDD),
                tertiary = Color(0xFF00FF87),
                background = Color(0xFF000000),
                surface = Color(0xFF0B140C),
                surfaceVariant = Color(0xFF142416),
                onPrimary = Color(0xFF000000),
                onSecondary = Color(0xFFFFFFFF),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFE8FFE8)
            )
        ),
        YidoThemePreset(
            2, "Ultra Mor", "Ultra Bənövşəyi",
            "Elektrik mor vurgulu gece teması",
            "Elektrik bənövşəyi vurğulu gecə mövzusu",
            darkColorScheme(
                primary = Color(0xFFC77DFF),
                secondary = Color(0xFF52FF72),
                tertiary = Color(0xFFE0AAFF),
                background = Color(0xFF10002B),
                surface = Color(0xFF1A073B),
                surfaceVariant = Color(0xFF281052),
                onPrimary = Color(0xFF10002B),
                onSecondary = Color(0xFF081408),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFF3E8FF)
            )
        ),
        YidoThemePreset(
            3, "Obsidyen OLED", "Obsidian OLED",
            "Maksimum pil tasarrufu için saf siyah",
            "Maksimum batareya qənaəti üçün saf qara",
            darkColorScheme(
                primary = Color(0xFFA855F7),
                secondary = Color(0xFF22FF55),
                tertiary = Color(0xFFFFFFFF),
                background = Color(0xFF000000),
                surface = Color(0xFF0D0D11),
                surfaceVariant = Color(0xFF18181F),
                onPrimary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF000000),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFECECF1)
            )
        ),
        YidoThemePreset(
            4, "Zümrüt Gölge", "Zümrüd Kölgə",
            "Koyu zümrüt yeşili ve beyaz çizgiler",
            "Tünd zümrüd yaşılı və ağ xətlər",
            darkColorScheme(
                primary = Color(0xFF00FF87),
                secondary = Color(0xFF9D4EDD),
                tertiary = Color(0xFFFFFFFF),
                background = Color(0xFF05190F),
                surface = Color(0xFF0C2618),
                surfaceVariant = Color(0xFF143825),
                onPrimary = Color(0xFF04140B),
                onSecondary = Color(0xFFFFFFFF),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFE6FFF2)
            )
        ),
        YidoThemePreset(
            5, "Beyaz Neon", "Ağ Neon",
            "Keskin beyaz kontrast ve mor-yeşil parıltı",
            "Kəskin ağ kontrast və bənövşəyi-yaşıl parıltı",
            darkColorScheme(
                primary = Color(0xFFFFFFFF),
                secondary = Color(0xFF39FF14),
                tertiary = Color(0xFF9D4EDD),
                background = Color(0xFF0C0C12),
                surface = Color(0xFF171722),
                surfaceVariant = Color(0xFF242433),
                onPrimary = Color(0xFF09090D),
                onSecondary = Color(0xFF000000),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFFFFFFF)
            )
        ),
        YidoThemePreset(
            6, "Ametist Pulse", "Ametist Pulse",
            "Derin ametist moru ve fosfor yeşil",
            "Dərin ametist bənövşəyi və fosfor yaşıl",
            darkColorScheme(
                primary = Color(0xFF7B2CBF),
                secondary = Color(0xFF70FF3A),
                tertiary = Color(0xFFE0AAFF),
                background = Color(0xFF0E0817),
                surface = Color(0xFF1A102B),
                surfaceVariant = Color(0xFF271840),
                onPrimary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF071204),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFF5ECFF)
            )
        ),
        YidoThemePreset(
            7, "Fuşya Siber", "Fuşya Kiber",
            "Parlak fuşya-mor ve neon yeşil ikilisi",
            "Parlaq fuşya-bənövşəyi və neon yaşıl cütlüyü",
            darkColorScheme(
                primary = Color(0xFFB5179E),
                secondary = Color(0xFF39FF14),
                tertiary = Color(0xFFFFFFFF),
                background = Color(0xFF120614),
                surface = Color(0xFF1F0C22),
                surfaceVariant = Color(0xFF301336),
                onPrimary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF061006),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFFCEBFF)
            )
        ),
        YidoThemePreset(
            8, "Siber Lavanta", "Kiber Lavanda",
            "Yumuşak lavanta ve canlı yeşil denge",
            "Yumşaq lavanda və canlı yaşıl tarazlıq",
            darkColorScheme(
                primary = Color(0xFFE0AAFF),
                secondary = Color(0xFF00F5A0),
                tertiary = Color(0xFF9D4EDD),
                background = Color(0xFF12101A),
                surface = Color(0xFF1E1A2B),
                surfaceVariant = Color(0xFF2C263D),
                onPrimary = Color(0xFF140D20),
                onSecondary = Color(0xFF061710),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFF5F0FF)
            )
        ),
        YidoThemePreset(
            9, "Gece Nöbeti", "Gecə Növbəsi",
            "Minimal siyah-beyaz, mor-yeşil sinyal",
            "Minimal qara-ağ, bənövşəyi-yaşıl siqnal",
            darkColorScheme(
                primary = Color(0xFF9D4EDD),
                secondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF39FF14),
                background = Color(0xFF070709),
                surface = Color(0xFF121217),
                surfaceVariant = Color(0xFF1E1E26),
                onPrimary = Color(0xFFFFFFFF),
                onSecondary = Color(0xFF070709),
                onBackground = Color(0xFFFFFFFF),
                onSurface = Color(0xFFEFEFF4)
            )
        )
    )
}

@Composable
fun YidoVpnTheme(
    themeIndex: Int,
    content: @Composable () -> Unit
) {
    val preset = YidoThemes.all.getOrElse(themeIndex) { YidoThemes.all.first() }
    MaterialTheme(
        colorScheme = preset.colorScheme,
        content = content
    )
}
