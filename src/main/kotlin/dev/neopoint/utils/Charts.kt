package dev.neopoint.utils

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import dev.neopoint.theme.AppCard
import dev.neopoint.theme.AppColors
import dev.neopoint.theme.AppTheme

// Цвет сегмента для каждой оценки: от красного (1) к акцентному (5)
private fun ratingColor(star: Int, c: AppColors): Color = when (star) {
    1 -> c.error
    2 -> Color(0xFFD98A6C)
    3 -> Color(0xFF9A9EA5)
    4 -> c.accent.copy(alpha = 0.6f)
    else -> c.accent
}

@Composable
fun RatingPieCard(reviews: List<Review>, modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    val distribution = ratingDistribution(reviews)
    val total = reviews.size

    AppCard(modifier.height(200.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Распределение оценок", fontSize = 13.sp, color = c.textSecondary)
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
                            drawArc(
                                color = c.border,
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
                                    color = ratingColor(star, c),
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
                    Text(total.toString(), fontSize = 22.sp, color = c.textPrimary)
                }

                Spacer(Modifier.width(20.dp))

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (star in 5 downTo 1) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(ratingColor(star, c), RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$star ★ — ${distribution[star] ?: 0}",
                                fontSize = 13.sp,
                                color = c.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBarsCard(byCategory: Map<String, Double>, modifier: Modifier = Modifier) {
    val c = AppTheme.colors

    AppCard(modifier.height(200.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Средняя оценка по категориям", fontSize = 13.sp, color = c.textSecondary)
            REVIEW_CATEGORIES.forEach { cat ->
                val avg = byCategory[cat]
                Column {
                    Row(Modifier.fillMaxWidth()) {
                        Text(cat, fontSize = 13.sp, color = c.textPrimary, modifier = Modifier.weight(1f))
                        Text(
                            avg?.let { "%.2f".format(it) } ?: "—",
                            fontSize = 13.sp,
                            color = c.textPrimary
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(c.border, RoundedCornerShape(4.dp))
                    ) {
                        if (avg != null) {
                            Box(
                                Modifier
                                    .fillMaxWidth((avg / 5.0).toFloat())
                                    .height(8.dp)
                                    .background(c.accent, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}