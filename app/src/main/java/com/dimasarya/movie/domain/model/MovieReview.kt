package com.dimasarya.movie.domain.model

data class MovieReview(
    val id: String,
    val author: String,
    val content: String,
    val createdAt: String,
    val rating: Double?
)
