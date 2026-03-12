package com.yuyan.core.data.repository

import com.yuyan.core.data.mapper.toDomain
import com.yuyan.core.data.mapper.toEntity
import com.yuyan.core.database.dao.BookDao
import com.yuyan.core.model.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
) {
    fun getAllBooks(): Flow<List<Book>> =
        bookDao.getAllBooks().map { entities -> entities.map { it.toDomain() } }

    fun getBookById(id: Long): Flow<Book?> =
        bookDao.getBookById(id).map { it?.toDomain() }

    suspend fun addBook(book: Book): Long =
        bookDao.insertBook(book.toEntity())

    suspend fun updateBook(book: Book) =
        bookDao.updateBook(book.toEntity())

    suspend fun deleteBook(id: Long) =
        bookDao.deleteBook(id)

    fun searchBooks(query: String): Flow<List<Book>> =
        bookDao.searchBooks(query).map { entities -> entities.map { it.toDomain() } }
}
