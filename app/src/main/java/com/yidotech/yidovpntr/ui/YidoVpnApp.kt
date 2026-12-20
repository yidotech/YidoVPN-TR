package com.yidotech.yidovpntr.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.yidotech.yidovpntr.R
import com.yidotech.yidovpntr.core.YidoVpnService
import com.yidotech.yidovpntr.ui.screens.AboutScreen
import com.yidotech.yidovpntr.ui.screens.HomeScreen
import com.yidotech.yidovpntr.ui.screens.IconsScreen
import com.yidotech.yidovpntr.ui.screens.LogsScreen
import com.yidotech.yidovpntr.ui.screens.SettingsScreen
import com.yidotech.yidovpntr.ui.screens.ThemesScreen

private enum class AppTab { HOME, THEMES, ICONS, LOGS, SETTINGS }

@Composable
fun YidoVpnApp(
    themeIndex: Int,
    onSelectTheme: (Int) -> Unit,
    iconIndex: Int,
    onIconChanged: (Int) -> Unit,
    languageMode: String,
    onLanguageModeChanged: (String) -> Unit,
    onStartVpn: () -> Unit,
    onStopVpn: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var showAbout by remember { mutableStateOf(false) }
    val runtimeState by YidoVpnService.runtimeState.collectAsState()

    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        containerColor = colors.background,
        bottomBar = {
            if (!showAbout) {
                NavigationBar(
                    containerColor = colors.surface,
                    contentColor = colors.onSurface
                ) {
                    val navItems = listOf(
                        Triple(AppTab.HOME, Icons.Rounded.Shield, R.string.nav_home),
                        Triple(AppTab.THEMES, Icons.Rounded.Palette, R.string.nav_themes),
                        Triple(AppTab.ICONS, Icons.Rounded.Apps, R.string.nav_icons),
                        Triple(AppTab.LOGS, Icons.Rounded.Description, R.string.nav_logs),
                        Triple(AppTab.SETTINGS, Icons.Rounded.Settings, R.string.nav_settings)
                    )
                    navItems.forEach { (tab, icon, labelRes) ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = { Icon(icon, contentDescription = stringResource(labelRes)) },
                            label = {
                                Text(
                                    text = stringResource(labelRes),
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.secondary,
                                selectedTextColor = colors.secondary,
                                indicatorColor = colors.primary.copy(alpha = 0.24f),
                                unselectedIconColor = colors.onSurface.copy(alpha = 0.65f),
                                unselectedTextColor = colors.onSurface.copy(alpha = 0.65f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showAbout) {
                AboutScreen(onBack = { showAbout = false })
            } else {
                when (activeTab) {
                    AppTab.HOME -> HomeScreen(
                        runtimeState = runtimeState,
                        onStartVpn = onStartVpn,
                        onStopVpn = onStopVpn
                    )
                    AppTab.THEMES -> ThemesScreen(
                        activeThemeIndex = themeIndex,
                        onSelectTheme = onSelectTheme
                    )
                    AppTab.ICONS -> IconsScreen(
                        activeIconIndex = iconIndex,
                        onIconChanged = onIconChanged
                    )
                    AppTab.LOGS -> LogsScreen()
                    AppTab.SETTINGS -> SettingsScreen(
                        languageMode = languageMode,
                        onLanguageModeChanged = onLanguageModeChanged,
                        onOpenAbout = { showAbout = true }
                    )
                }
            }
        }
    }
}
