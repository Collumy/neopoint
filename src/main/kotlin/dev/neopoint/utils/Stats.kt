package dev.neopoint.utils

import dev.neopoint.model.Review

// Средняя оценка по списку отзывов.
fun averageRating(reviews: List<Review>): Double =
    if (reviews.isEmpty()) 0.0 else reviews.sumOf { it.rating }.toDouble() / reviews.size

// Средняя оценка по каждой категории, у которой есть хотя бы один отзыв
fun averageByCategory(reviews: List<Review>): Map<String, Double> =
    reviews.groupBy { it.category }.mapValues { averageRating(it.value) }

// Критичные отзывы: оценка 1 или 2
fun criticalReviews(reviews: List<Review>): List<Review> =
    reviews.filter { it.rating <= 2 }