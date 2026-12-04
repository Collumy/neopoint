package dev.neopoint.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AppColors(
    val background: Color,
    val card: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val error: Color,
    val starOff: Color,
    val isDark: Boolean
)

val LightColors = AppColors(
    background = Color(0xFFF3F1EC),
    card = Color.White,
    border = Color(0xFFDDD9D0),
    textPrimary = Color(0xFF23262B),
    textSecondary = Color(0xFF6B7078),
    accent = Color(0xFF2E5E4E),
    onAccent = Color.White,
    error = Color(0xFFB3412F),
    starOff = Color(0xFFD0CCC2),
    isDark = false
)

val DarkColors = AppColors(
    background = Color(0xFF1C1E22),
    card = Color(0xFF26292E),
    border = Color(0xFF3A3E45),
    textPrimary = Color(0xFFE6E6E3),
    textSecondary = Color(0xFF9A9EA5),
    accent = Color(0xFF6FA58F),
    onAccent = Color(0xFF10201A),
    error = Color(0xFFE0705C),
    starOff = Color(0xFF4A4E56),
    isDark = true
)

private val LocalAppColors = staticCompositionLocalOf { LightColors }

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}

@Composable
fun NeoPointTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val c = if (darkTheme) DarkColors else LightColors
    val base = if (darkTheme) darkColors() else lightColors()
    CompositionLocalProvider(LocalAppColors provides c) {
        MaterialTheme(
            colors = base.copy(
                primary = c.accent,
                background = c.background,
                surface = c.card,
                onSurface = c.textPrimary,
                onBackground = c.textPrimary,
                error = c.error
            ),
            content = content
        )
    }
}

// Карточка с тонкой рамкой, используется на всех экранах
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    borderColor: Color = AppTheme.colors.border,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = AppTheme.colors.card,
        border = BorderStroke(1.dp, borderColor),
        elevation = 0.dp,
        content = content
    )
}

// Цвета полей ввода
@Composable
fun appFieldColors(): TextFieldColors {
    val c = AppTheme.colors
    return TextFieldDefaults.outlinedTextFieldColors(
        textColor = c.textPrimary,
        focusedBorderColor = c.accent,
        unfocusedBorderColor = c.border,
        cursorColor = c.accent,
        focusedLabelColor = c.accent,
        unfocusedLabelColor = c.textSecondary,
        errorBorderColor = c.error
    )
}

// Текст ошибки под полем
@Composable
fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = AppTheme.colors.error,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
        )
    }
}