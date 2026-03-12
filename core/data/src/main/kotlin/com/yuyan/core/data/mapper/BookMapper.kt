package com.yuyan.core.data.mapper

import com.yuyan.core.database.entity.BookEntity
import com.yuyan.core.model.Book

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    isbn = isbn,
    coverImageUri = coverImageUri,
    totalPages = totalPages,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    isbn = isbn,
    coverImageUri = coverImageUri,
    totalPages = totalPages,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
