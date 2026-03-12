package com.yuyan.core.model

data class Book(
    val id: Long = 0,
    val title: String,
    val author: String? = null,
    val isbn: String? = null,
    val coverImageUri: String? = null,
    val totalPages: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
