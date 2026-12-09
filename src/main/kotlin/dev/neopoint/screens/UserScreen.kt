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
import dev.neopoint.theme.AppCard
import dev.neopoint.theme.AppTheme
import dev.neopoint.theme.ErrorText
import dev.neopoint.theme.appFieldColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

val REVIEW_CATEGORIES = listOf("Сервис", "Качество товара", "Скорость работы", "ИТ-поддержка")

private val FULL_NAME_REGEX = Regex("^[A-Za-zА-Яа-яЁё\\- ]+$")
private const val MIN_TEXT_LENGTH = 10
private const val MAX_TEXT_LENGTH = 500

@Composable
fun UserScreen(
    onBack: () -> Unit,
    onSubmit: (Review) -> Unit = {}
) {
    val c = AppTheme.colors

    var fullName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var rating by remember { mutableStateOf(0) }
    var text by remember { mutableStateOf("") }

    var menuOpen by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val fullNameError = when {
        fullName.isBlank() ->                                     "Введите ФИО"
        !FULL_NAME_REGEX.matches(fullName.trim()) ->       "Только буквы, пробелы и дефис"
        fullName.trim().split(Regex("\\s+")).size < 2 -> "Введите фамилию и имя"
        else -> null
    }
    val categoryError = if (category == null) "Выберите категорию" else null
    val ratingError = if (rating == 0) "Поставьте оценку" else null
    val textError = when {
        text.isBlank() -> "Напишите текст отзыва"
        text.trim().length < MIN_TEXT_LENGTH -> "Минимум $MIN_TEXT_LENGTH символов"
        text.length > MAX_TEXT_LENGTH -> "Максимум $MAX_TEXT_LENGTH символов"
        else -> null
    }

    val fieldColors = appFieldColors()

    fun send() {
        submitted = true
        val valid = fullNameError == null && categoryError == null && ratingError == null && textError == null
        if (!valid || sending) return

        val review = Review(fullName.trim(), category!!, rating, text.trim())
        sending = true
        success = false
        scope.launch {
            withContext(Dispatchers.IO) {
                onSubmit(review)
                delay(700.milliseconds)
            }
            fullName = ""; category = null; rating = 0; text = ""
            submitted = false
            sending = false
            success = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(c.background),
        contentAlignment = Alignment.Center
    ) {
        AppCard(
            modifier = Modifier.width(520.dp).padding(16.dp),
            cornerRadius = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 32.dp)
            ) {
                TextButton(onClick = onBack, enabled = !sending, contentPadding = PaddingValues(0.dp)) {
                    Text("← Назад", color = c.textSecondary, fontSize = 14.sp)
                }

                Spacer(Modifier.height(8.dp))
                Text("Новый отзыв", fontSize = 26.sp, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Дата: ${LocalDate.now()}", fontSize = 13.sp, color = c.textSecondary)

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; success = false },
                    label = { Text("ФИО") },
                    singleLine = true,
                    enabled = !sending,
                    isError = submitted && fullNameError != null,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                ErrorText(if (submitted) fullNameError else null)

                Spacer(Modifier.height(16.dp))

                Box {
                    OutlinedTextField(
                        value = category ?: "",
                        onValueChange = {},
                        readOnly = true,
                        enabled = !sending,
                        label = { Text("Категория") },
                        trailingIcon = { Text("▾", color = c.textSecondary, fontSize = 18.sp) },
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
                                Text(item, color = c.textPrimary)
                            }
                        }
                    }
                }
                ErrorText(if (submitted) categoryError else null)

                Spacer(Modifier.height(20.dp))

                Text("Оценка", fontSize = 14.sp, color = c.textSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        Text(
                            text = "★",
                            fontSize = 32.sp,
                            color = if (i <= rating) c.accent else c.starOff,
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
                        color = if (rating in 1..2) c.error else c.textSecondary
                    )
                }
                ErrorText(if (submitted) ratingError else null)

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; success = false },
                    label = { Text("Текст отзыва") },
                    enabled = !sending,
                    isError = (submitted && textError != null) || text.length > MAX_TEXT_LENGTH,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                )
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) {
                        ErrorText(if (submitted) textError else null)
                    }
                    Text(
                        text = "${text.length} / $MAX_TEXT_LENGTH",
                        fontSize = 12.sp,
                        color = if (text.length > MAX_TEXT_LENGTH) c.error else c.textSecondary,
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
                        backgroundColor = c.accent,
                        contentColor = c.onAccent,
                        disabledBackgroundColor = c.accent.copy(alpha = 0.7f),
                        disabledContentColor = c.onAccent
                    )
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = c.onAccent,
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
                    Text("Отзыв отправлен, спасибо!", fontSize = 14.sp, color = c.accent)
                }
            }
        }
    }
}