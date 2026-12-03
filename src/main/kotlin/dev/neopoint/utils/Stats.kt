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

// Фильтрация списка отзывов. null означает "без ограничения" по этому полю.
fun filterReviews(
    reviews: List<Review>,
    category: String?,
    rating: Int?,
    onlyCritical: Boolean
): List<Review> = reviews.filter { r ->
    (category == null || r.category == category) &&
            (rating == null || r.rating == rating) &&
            (!onlyCritical || r.rating <= 2)
}

// Количество отзывов для каждой оценки от 1 до 5 (для диаграммы)
fun ratingDistribution(reviews: List<Review>): Map<Int, Int> =
    (1..5).associateWith { star -> reviews.count { it.rating == star } }