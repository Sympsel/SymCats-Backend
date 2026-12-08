package com.sympsel.symcats.model.response

data class Announcement(
    val id: String,
    val title: String,
    val summary: String? = null,
    val content: String,
    val coverUrl: String? = null,
    val pinned: Boolean = false,
    val status: String,
    val publishedAt: String? = null,
    val createdAt: String,
    val updatedAt: String
)
