package dev.neopoint.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neopoint.theme.AppCard
import dev.neopoint.theme.AppTheme
import dev.neopoint.theme.ErrorText
import dev.neopoint.theme.appFieldColors

private const val ADMIN_LOGIN = "admin"
private const val ADMIN_PASSWORD = "admin123"

fun checkAdminCredentials(login: String, password: String): Boolean =
    login == ADMIN_LOGIN && password == ADMIN_PASSWORD

@Composable
fun AdminLoginScreen(
    onLoginSuccess: (String) -> Unit,
    onBack: () -> Unit
) {
    val c = AppTheme.colors

    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var wrongCredentials by remember { mutableStateOf(false) }

    val loginError = if (login.isBlank()) "Введите логин" else null
    val passwordError = if (password.isBlank()) "Введите пароль" else null
    val fieldColors = appFieldColors()

    fun tryLogin() {
        attempted = true
        if (loginError != null || passwordError != null) return
        if (checkAdminCredentials(login.trim(), password)) {
            onLoginSuccess(login.trim())
        } else {
            wrongCredentials = true
            password = ""
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(c.background),
        contentAlignment = Alignment.Center
    ) {
        AppCard(
            modifier = Modifier.width(420.dp).padding(16.dp),
            cornerRadius = 12.dp
        ) {
            Column(Modifier.padding(horizontal = 32.dp, vertical = 32.dp)) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                    Text("← Назад", color = c.textSecondary, fontSize = 14.sp)
                }

                Spacer(Modifier.height(8.dp))
                Text("Вход для администратора", fontSize = 24.sp, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Доступ к просмотру и анализу отзывов", fontSize = 14.sp, color = c.textSecondary)

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = login,
                    onValueChange = { login = it; wrongCredentials = false },
                    label = { Text("Логин") },
                    singleLine = true,
                    isError = attempted && loginError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                ErrorText(if (attempted) loginError else null)

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; wrongCredentials = false },
                    label = { Text("Пароль") },
                    singleLine = true,
                    visualTransformation =
                        if (showPassword) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(
                                if (showPassword) "Скрыть" else "Показать",
                                color = c.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    },
                    isError = attempted && passwordError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                ErrorText(if (attempted) passwordError else null)

                if (wrongCredentials) {
                    Spacer(Modifier.height(12.dp))
                    Text("Неверный логин или пароль", fontSize = 13.sp, color = c.error)
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { tryLogin() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.elevation(0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = c.accent,
                        contentColor = c.onAccent
                    )
                ) {
                    Text("Войти", fontSize = 16.sp)
                }
            }
        }
    }
}