package dev.neopoint.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFFF3F1EC)
private val CardColor = Color.White
private val Border = Color(0xFFDDD9D0)
private val TextPrimary = Color(0xFF23262B)
private val TextSecondary = Color(0xFF6B7078)
private val Accent = Color(0xFF2E5E4E)
private val ErrorColor = Color(0xFFB3412F)

// Учётные данные админа. Для практики достаточно констант,
// в реальной системе хранят хеш пароля, а не сам пароль.
private const val ADMIN_LOGIN = "admin"
private const val ADMIN_PASSWORD = "admin123"

// Вынесено в функцию, чтобы проверку было легко тестировать и менять
fun checkAdminCredentials(login: String, password: String): Boolean =
    login == ADMIN_LOGIN && password == ADMIN_PASSWORD

@Composable
fun AdminLoginScreen(
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var attempted by remember { mutableStateOf(false) }
    var wrongCredentials by remember { mutableStateOf(false) }

    val loginError = if (login.isBlank()) "Введите логин" else null
    val passwordError = if (password.isBlank()) "Введите пароль" else null

    val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
        textColor = TextPrimary,
        focusedBorderColor = Accent,
        unfocusedBorderColor = Border,
        cursorColor = Accent,
        focusedLabelColor = Accent,
        unfocusedLabelColor = TextSecondary,
        errorBorderColor = ErrorColor
    )

    fun tryLogin() {
        attempted = true
        if (loginError != null || passwordError != null) return
        if (checkAdminCredentials(login.trim(), password)) {
            onLoginSuccess()
        } else {
            wrongCredentials = true
            password = ""
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(420.dp).padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            color = CardColor,
            border = BorderStroke(1.dp, Border),
            elevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 32.dp)
            ) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                    Text("← Назад", color = TextSecondary, fontSize = 14.sp)
                }

                Spacer(Modifier.height(8.dp))
                Text("Вход для администратора", fontSize = 24.sp, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Доступ к просмотру и анализу отзывов",
                    fontSize = 14.sp,
                    color = TextSecondary
                )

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
                FieldError(if (attempted) loginError else null)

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
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    },
                    isError = attempted && passwordError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                FieldError(if (attempted) passwordError else null)

                if (wrongCredentials) {
                    Spacer(Modifier.height(12.dp))
                    Text("Неверный логин или пароль", fontSize = 13.sp, color = ErrorColor)
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { tryLogin() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.elevation(0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Accent,
                        contentColor = Color.White
                    )
                ) {
                    Text("Войти", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun FieldError(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = ErrorColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
        )
    }
}