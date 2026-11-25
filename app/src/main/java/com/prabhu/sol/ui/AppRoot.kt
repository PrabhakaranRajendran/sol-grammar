package com.prabhu.sol.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp

private fun Tab.icon(): ImageVector = when (this) {
    Tab.CHECK -> Icons.Rounded.Spellcheck
    Tab.WRITE -> Icons.Rounded.AutoAwesome
    Tab.WORDS -> Icons.Rounded.MenuBook
    Tab.TRANSLATE -> Icons.Rounded.Translate
    Tab.LEARN -> Icons.Rounded.School
}

@Composable
fun AppRoot() {
    SolTheme {
        AutoUpdateCheck()
        UpdateDialog()
        val overlay = AppState.overlay
        BackHandler(enabled = overlay == null && AppState.tab != Tab.CHECK) { AppState.tab = Tab.CHECK }
        Scaffold(
            containerColor = S.Bg,
            bottomBar = {
                if (overlay == null) {
                    NavigationBar(containerColor = S.Card) {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = AppState.tab == t,
                                onClick = { AppState.tab = t },
                                icon = { Icon(t.icon(), t.label) },
                                label = { Text(t.label, fontSize = 11.sp, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = S.GreenDark,
                                    selectedTextColor = S.GreenDark,
                                    indicatorColor = S.GreenLight,
                                    unselectedIconColor = S.Muted,
                                    unselectedTextColor = S.Muted,
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
                when (overlay) {
                    Overlay.SETTINGS -> SettingsScreen()
                    Overlay.HISTORY -> HistoryScreen()
                    null -> when (AppState.tab) {
                        Tab.CHECK -> CheckScreen()
                        Tab.WRITE -> WriteScreen()
                        Tab.WORDS -> WordsScreen()
                        Tab.TRANSLATE -> TranslateScreen()
                        Tab.LEARN -> LearnScreen()
                    }
                }
            }
        }
    }
}
