package dev.neopoint

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.neopoint.screens.*
import dev.neopoint.theme.AppTheme
import dev.neopoint.theme.NeoPointTheme
import dev.neopoint.utils.ReviewRepository

enum class Screen {
    MAIN, USER, ADMIN_LOGIN, ADMIN_PANEL
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "НеоТочка - Система отзывов",
        state = rememberWindowState(width = 1100.dp, height = 850.dp)
    ) {
        var darkTheme by remember { mutableStateOf(false) }
        var currentScreen by remember { mutableStateOf(Screen.MAIN) }
        var adminLogin by remember { mutableStateOf("") }

        NeoPointTheme(darkTheme) {
            Box(Modifier.fillMaxSize()) {
                when (currentScreen) {
                    Screen.MAIN -> MainScreen(
                        onUserClick = { currentScreen = Screen.USER },
                        onAdminClick = { currentScreen = Screen.ADMIN_LOGIN }
                    )
                    Screen.USER -> UserScreen(
                        onBack = { currentScreen = Screen.MAIN },
                        onSubmit = { review -> ReviewRepository.add(review) }
                    )
                    Screen.ADMIN_LOGIN -> AdminLoginScreen(
                        onLoginSuccess = { login ->
                            adminLogin = login
                            currentScreen = Screen.ADMIN_PANEL
                        },
                        onBack = { currentScreen = Screen.MAIN }
                    )
                    Screen.ADMIN_PANEL -> AdminPanelScreen(
                        login = adminLogin,
                        onBack = { currentScreen = Screen.MAIN }
                    )
                }

                // Переключатель темы
                TextButton(
                    onClick = { darkTheme = !darkTheme },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                ) {
                    Text(
                        if (darkTheme) "Светлая тема" else "Тёмная тема",
                        color = AppTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}