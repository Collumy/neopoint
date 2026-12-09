package dev.neopoint.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import dev.neopoint.theme.appFieldColors
import dev.neopoint.utils.*

private const val ALL = "Все"

@Composable
fun AdminPanelScreen(login: String, onBack: () -> Unit) {
    val c = AppTheme.colors
    val reviews = remember { ReviewRepository.getAll() }

    var categoryFilter by remember { mutableStateOf(ALL) }
    var ratingFilter by remember { mutableStateOf(ALL) }
    var onlyCritical by remember { mutableStateOf(false) }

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
        modifier = Modifier.fillMaxSize().background(c.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Шапка: назад слева, аватар и логин справа
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                    Text("← Назад", color = c.textSecondary, fontSize = 14.sp)
                }
                Spacer(Modifier.weight(1f))
                Text(login, fontSize = 14.sp, color = c.textSecondary)
                Spacer(Modifier.width(10.dp))
                Avatar(login)
            }

            Text("Отзывы", fontSize = 26.sp, color = c.textPrimary)
            Spacer(Modifier.height(16.dp))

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
                    valueColor = if (criticalCount > 0) c.error else c.textPrimary
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RatingPieCard(reviews, Modifier.weight(1f))
                CategoryBarsCard(byCategory, Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))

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
                        colors = CheckboxDefaults.colors(
                            checkedColor = c.error,
                            uncheckedColor = c.textSecondary,
                            checkmarkColor = c.card
                        )
                    )
                    Text("Только критичные", fontSize = 14.sp, color = c.textPrimary)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (filtered.isEmpty()) {
                Text(
                    if (reviews.isEmpty()) "Отзывов пока нет" else "Нет отзывов по выбранным фильтрам",
                    fontSize = 14.sp,
                    color = c.textSecondary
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

// Круг с первой буквой логина
@Composable
private fun Avatar(login: String) {
    val c = AppTheme.colors
    val letter = login.firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = Modifier.size(36.dp).background(c.accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(letter, fontSize = 16.sp, color = c.onAccent)
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = AppTheme.colors.textPrimary
) {
    val c = AppTheme.colors
    AppCard(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(label, fontSize = 13.sp, color = c.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 28.sp, color = valueColor)
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    val c = AppTheme.colors
    val critical = review.rating <= 2
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (critical) c.error else c.border
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    review.fullName,
                    fontSize = 16.sp,
                    color = c.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "★".repeat(review.rating) + "☆".repeat(5 - review.rating),
                    fontSize = 16.sp,
                    color = if (critical) c.error else c.accent
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "${review.category} · ${review.date}" + if (critical) " · критичный" else "",
                fontSize = 12.sp,
                color = if (critical) c.error else c.textSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(review.text, fontSize = 14.sp, color = c.textPrimary)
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
    val c = AppTheme.colors
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Text("▾", color = c.textSecondary, fontSize = 18.sp) },
            colors = appFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(onClick = { onSelect(option); open = false }) {
                    Text(option, color = c.textPrimary)
                }
            }
        }
    }
}