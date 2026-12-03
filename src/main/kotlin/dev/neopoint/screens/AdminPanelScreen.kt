package dev.neopoint.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neopoint.model.Review
import dev.neopoint.utils.*

private val Background = Color(0xFFF3F1EC)
private val CardColor = Color.White
private val Border = Color(0xFFDDD9D0)
private val TextPrimary = Color(0xFF23262B)
private val TextSecondary = Color(0xFF6B7078)
private val Accent = Color(0xFF2E5E4E)
private val ErrorColor = Color(0xFFB3412F)

private const val ALL = "Все"

@Composable
fun AdminPanelScreen(onBack: () -> Unit) {
    val reviews = remember { ReviewRepository.getAll() }

    var categoryFilter by remember { mutableStateOf(ALL) }
    var ratingFilter by remember { mutableStateOf(ALL) }
    var onlyCritical by remember { mutableStateOf(false) }

    // Статистика считается по всем отзывам, фильтры влияют только на список
    val overall = averageRating(reviews)
    val byCategory = averageByCategory(reviews)
    val criticalCount = criticalReviews(reviews).size

    val filtered = filterReviews(
        reviews = reviews,
        category = categoryFilter.takeIf { it != ALL },
        rating = ratingFilter.toIntOrNull(),
        onlyCritical = onlyCritical
    )

    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text("← Назад", color = TextSecondary, fontSize = 14.sp)
            }

            Text("Отзывы", fontSize = 26.sp, color = TextPrimary)
            Spacer(Modifier.height(16.dp))

            // Сводка
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    "Средняя оценка",
                    if (reviews.isEmpty()) "—" else "%.2f".format(overall),
                    Modifier.weight(1f)
                )
                StatCard("Всего отзывов", reviews.size.toString(), Modifier.weight(1f))
                StatCard(
                    "Критичных",
                    criticalCount.toString(),
                    Modifier.weight(1f),
                    valueColor = if (criticalCount > 0) ErrorColor else TextPrimary
                )
            }

            Spacer(Modifier.height(12.dp))

            // Средняя оценка по категориям
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = CardColor,
                border = BorderStroke(1.dp, Border),
                elevation = 0.dp
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Средняя оценка по категориям", fontSize = 13.sp, color = TextSecondary)
                    REVIEW_CATEGORIES.forEach { cat ->
                        val count = reviews.count { it.category == cat }
                        Row(Modifier.fillMaxWidth()) {
                            Text(cat, fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text("отзывов: $count", fontSize = 13.sp, color = TextSecondary)
                            Spacer(Modifier.width(16.dp))
                            Text(
                                byCategory[cat]?.let { "%.2f".format(it) } ?: "—",
                                fontSize = 14.sp,
                                color = TextPrimary,
                                modifier = Modifier.width(40.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Фильтры
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterDropdown(
                    label = "Категория",
                    selected = categoryFilter,
                    options = listOf(ALL) + REVIEW_CATEGORIES,
                    onSelect = { categoryFilter = it },
                    modifier = Modifier.weight(1f)
                )
                FilterDropdown(
                    label = "Оценка",
                    selected = ratingFilter,
                    options = listOf(ALL, "1", "2", "3", "4", "5"),
                    onSelect = { ratingFilter = it },
                    modifier = Modifier.width(140.dp)
                )
                Row(
                    modifier = Modifier.clickable { onlyCritical = !onlyCritical },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = onlyCritical,
                        onCheckedChange = { onlyCritical = it },
                        colors = CheckboxDefaults.colors(checkedColor = ErrorColor)
                    )
                    Text("Только критичные", fontSize = 14.sp, color = TextPrimary)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (filtered.isEmpty()) {
                Text(
                    if (reviews.isEmpty()) "Отзывов пока нет" else "Нет отзывов по выбранным фильтрам",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { ReviewCard(it) }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CardColor,
        border = BorderStroke(1.dp, Border),
        elevation = 0.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, fontSize = 13.sp, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 28.sp, color = valueColor)
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    val critical = review.rating <= 2
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CardColor,
        border = BorderStroke(1.dp, if (critical) ErrorColor else Border),
        elevation = 0.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    review.title,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "★".repeat(review.rating) + "☆".repeat(5 - review.rating),
                    fontSize = 16.sp,
                    color = if (critical) ErrorColor else Accent
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "${review.category} · ${review.date}" + if (critical) " · критичный" else "",
                fontSize = 12.sp,
                color = if (critical) ErrorColor else TextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(review.text, fontSize = 14.sp, color = TextPrimary)
        }
    }
}

@Composable
private fun FilterDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Text("▾", color = TextSecondary, fontSize = 18.sp) },
            colors = TextFieldDefaults.outlinedTextFieldColors(
                textColor = TextPrimary,
                focusedBorderColor = Accent,
                unfocusedBorderColor = Border,
                focusedLabelColor = Accent,
                unfocusedLabelColor = TextSecondary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(onClick = { onSelect(option); open = false }) {
                    Text(option, color = TextPrimary)
                }
            }
        }
    }
}