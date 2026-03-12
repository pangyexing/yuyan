package com.yuyan.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yuyan.core.data.repository.BookRepository
import com.yuyan.core.model.Book
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository,
) : ViewModel() {

    val books: Flow<List<Book>> = bookRepository.getAllBooks()

    fun addBook(title: String, author: String) {
        viewModelScope.launch {
            bookRepository.addBook(
                Book(title = title, author = author.ifBlank { null })
            )
        }
    }

    fun deleteBook(id: Long) {
        viewModelScope.launch {
            bookRepository.deleteBook(id)
        }
    }
}
