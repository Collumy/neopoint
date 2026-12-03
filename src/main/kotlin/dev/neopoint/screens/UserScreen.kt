package dev.neopoint.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neopoint.model.Review
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

private val Background = Color(0xFFF3F1EC)
private val CardColor = Color.White
private val Border = Color(0xFFDDD9D0)
private val TextPrimary = Color(0xFF23262B)
private val TextSecondary = Color(0xFF6B7078)
private val Accent = Color(0xFF2E5E4E)
private val ErrorColor = Color(0xFFB3412F)
private val StarOff = Color(0xFFD0CCC2)

val REVIEW_CATEGORIES = listOf("Сервис", "Качество товара", "Скорость работы", "ИТ-поддержка")

private const val MIN_TEXT_LENGTH = 10
private const val MAX_TEXT_LENGTH = 500

@Composable
fun UserScreen(
    onBack: () -> Unit,
    onSubmit: (Review) -> Unit = {}
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var rating by remember { mutableStateOf(0) }
    var text by remember { mutableStateOf("") }

    var menuOpen by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val titleError = if (title.isBlank()) "Введите название" else null
    val categoryError = if (category == null) "Выберите категорию" else null
    val ratingError = if (rating == 0) "Поставьте оценку" else null
    val textError = when {
        text.isBlank() -> "Напишите текст отзыва"
        text.trim().length < MIN_TEXT_LENGTH -> "Минимум $MIN_TEXT_LENGTH символов"
        text.length > MAX_TEXT_LENGTH -> "Максимум $MAX_TEXT_LENGTH символов"
        else -> null
    }

    val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
        textColor = TextPrimary,
        focusedBorderColor = Accent,
        unfocusedBorderColor = Border,
        cursorColor = Accent,
        focusedLabelColor = Accent,
        unfocusedLabelColor = TextSecondary,
        errorBorderColor = ErrorColor
    )

    fun send() {
        submitted = true
        val valid = titleError == null && categoryError == null &&
                ratingError == null && textError == null
        if (!valid || sending) return

        val review = Review(title.trim(), category!!, rating, text.trim())
        sending = true
        success = false
        scope.launch {
            // Запись в базу выполняется вне UI-потока
            withContext(Dispatchers.IO) {
                onSubmit(review)
                delay(700.milliseconds) // небольшая пауза, чтобы индикатор был заметен
            }
            title = ""; category = null; rating = 0; text = ""
            submitted = false
            sending = false
            success = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(520.dp).padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            color = CardColor,
            border = BorderStroke(1.dp, Border),
            elevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 32.dp)
            ) {
                TextButton(onClick = onBack, enabled = !sending, contentPadding = PaddingValues(0.dp)) {
                    Text("← Назад", color = TextSecondary, fontSize = 14.sp)
                }

                Spacer(Modifier.height(8.dp))
                Text("Новый отзыв", fontSize = 26.sp, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Дата: ${LocalDate.now()}", fontSize = 13.sp, color = TextSecondary)

                Spacer(Modifier.height(24.dp))

                // Название
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; success = false },
                    label = { Text("Название") },
                    singleLine = true,
                    enabled = !sending,
                    isError = submitted && titleError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                ErrorText(if (submitted) titleError else null)

                Spacer(Modifier.height(16.dp))

                // Категория
                Box {
                    OutlinedTextField(
                        value = category ?: "",
                        onValueChange = {},
                        readOnly = true,
                        enabled = !sending,
                        label = { Text("Категория") },
                        trailingIcon = { Text("▾", color = TextSecondary, fontSize = 18.sp) },
                        isError = submitted && categoryError != null,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(Modifier.matchParentSize().clickable(enabled = !sending) { menuOpen = true })
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        REVIEW_CATEGORIES.forEach { item ->
                            DropdownMenuItem(onClick = {
                                category = item
                                menuOpen = false
                                success = false
                            }) {
                                Text(item, color = TextPrimary)
                            }
                        }
                    }
                }
                ErrorText(if (submitted) categoryError else null)

                Spacer(Modifier.height(20.dp))

                // Оценка / критичность
                Text("Оценка", fontSize = 14.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        Text(
                            text = "★",
                            fontSize = 32.sp,
                            color = if (i <= rating) Accent else StarOff,
                            modifier = Modifier
                                .clickable(enabled = !sending) { rating = i; success = false }
                                .padding(horizontal = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = when (rating) {
                            1 -> "Критично"
                            2 -> "Плохо"
                            3 -> "Нормально"
                            4 -> "Хорошо"
                            5 -> "Отлично"
                            else -> ""
                        },
                        fontSize = 14.sp,
                        color = if (rating in 1..2) ErrorColor else TextSecondary
                    )
                }
                ErrorText(if (submitted) ratingError else null)

                Spacer(Modifier.height(16.dp))

                // Текст отзыва
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; success = false },
                    label = { Text("Текст отзыва") },
                    enabled = !sending,
                    isError = (submitted && textError != null) || text.length > MAX_TEXT_LENGTH,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
                // Ошибка слева, счётчик символов справа
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) {
                        ErrorText(if (submitted) textError else null)
                    }
                    Text(
                        text = "${text.length} / $MAX_TEXT_LENGTH",
                        fontSize = 12.sp,
                        color = if (text.length > MAX_TEXT_LENGTH) ErrorColor else TextSecondary,
                        modifier = Modifier.padding(end = 4.dp, top = 2.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { send() },
                    enabled = !sending,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.elevation(0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = Accent,
                        contentColor = Color.White,
                        disabledBackgroundColor = Accent.copy(alpha = 0.7f),
                        disabledContentColor = Color.White
                    )
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Отправка...", fontSize = 16.sp)
                    } else {
                        Text("Отправить", fontSize = 16.sp)
                    }
                }

                if (success) {
                    Spacer(Modifier.height(12.dp))
                    Text("Отзыв отправлен, спасибо!", fontSize = 14.sp, color = Accent)
                }
            }
        }
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = ErrorColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
        )
    }
}