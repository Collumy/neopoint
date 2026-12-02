package dev.neopoint

import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.neopoint.screens.*
import dev.neopoint.utils.ReviewRepository

enum class Screen {
    MAIN, USER, ADMIN_LOGIN, ADMIN_PANEL
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "НеоТочка - Система отзывов") {
        MaterialTheme {
            var currentScreen by remember { mutableStateOf(Screen.MAIN) }

            when (currentScreen) {
                Screen.MAIN -> MainScreen(
                    onUserClick = { currentScreen = Screen.USER },
                    onAdminClick = { currentScreen = Screen.ADMIN_LOGIN }
                )
                Screen.USER -> UserScreen(
                    onBack = { currentScreen = Screen.MAIN },
                    onSubmit = { ReviewRepository.add(it) }
                )
                Screen.ADMIN_LOGIN -> AdminLoginScreen(
                    onLoginSuccess = { currentScreen = Screen.ADMIN_PANEL },
                    onBack = { currentScreen = Screen.MAIN }
                )
                Screen.ADMIN_PANEL -> AdminPanelScreen(
                    onBack = { currentScreen = Screen.MAIN }
                )
            }
        }
    }
}