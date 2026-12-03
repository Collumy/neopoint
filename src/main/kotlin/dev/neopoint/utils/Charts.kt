package dev.neopoint.utils

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neopoint.model.Review
import dev.neopoint.screens.REVIEW_CATEGORIES

private val CardColor = Color.White
private val Border = Color(0xFFDDD9D0)
private val TextPrimary = Color(0xFF23262B)
private val TextSecondary = Color(0xFF6B7078)
private val Accent = Color(0xFF2E5E4E)

// Цвет сегмента для каждой оценки: от красного (1) к зелёному (5)
private val RatingColors = mapOf(
    1 to Color(0xFFB3412F),
    2 to Color(0xFFD98A6C),
    3 to Color(0xFFC9C4B8),
    4 to Color(0xFF7FA896),
    5 to Color(0xFF2E5E4E)
)

// Кольцевая диаграмма: сколько отзывов с каждой оценкой
@Composable
fun RatingPieCard(reviews: List<Review>, modifier: Modifier = Modifier) {
    val distribution = ratingDistribution(reviews)
    val total = reviews.size

    Surface(
        modifier = modifier.height(200.dp),
        shape = RoundedCornerShape(10.dp),
        color = CardColor,
        border = BorderStroke(1.dp, Border),
        elevation = 0.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Распределение оценок", fontSize = 13.sp, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val strokeWidth = 22.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                        if (total == 0) {
                            // Нет данных: серое кольцо
                            drawArc(
                                color = Border,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokeWidth)
                            )
                        } else {
                            var startAngle = -90f
                            for (star in 1..5) {
                                val count = distribution[star] ?: 0
                                if (count == 0) continue
                                val sweep = 360f * count / total
                                drawArc(
                                    color = RatingColors.getValue(star),
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(strokeWidth)
                                )
                                startAngle += sweep
                            }
                        }
                    }
                    Text(total.toString(), fontSize = 22.sp, color = TextPrimary)
                }

                Spacer(Modifier.width(20.dp))

                // Легенда
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (star in 5 downTo 1) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(RatingColors.getValue(star), RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$star ★ — ${distribution[star] ?: 0}",
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// Столбики: средняя оценка по каждой категории (шкала от 0 до 5)
@Composable
fun CategoryBarsCard(byCategory: Map<String, Double>, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(200.dp),
        shape = RoundedCornerShape(10.dp),
        color = CardColor,
        border = BorderStroke(1.dp, Border),
        elevation = 0.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Средняя оценка по категориям", fontSize = 13.sp, color = TextSecondary)
            REVIEW_CATEGORIES.forEach { cat ->
                val avg = byCategory[cat]
                Column {
                    Row(Modifier.fillMaxWidth()) {
                        Text(cat, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(
                            avg?.let { "%.2f".format(it) } ?: "—",
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    // Фон полосы и заполненная часть
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Border, RoundedCornerShape(4.dp))
                    ) {
                        if (avg != null) {
                            Box(
                                Modifier
                                    .fillMaxWidth((avg / 5.0).toFloat())
                                    .height(8.dp)
                                    .background(Accent, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}