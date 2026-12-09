package dev.neopoint.model

import java.time.LocalDate

data class Review(
    val fullName: String,
    val category: String,
    val rating: Int,
    val text: String,
    val date: LocalDate = LocalDate.now()
)