package com.mahasiswa.aplikasiberita.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahasiswa.aplikasiberita.data.database.AppDatabase
import com.mahasiswa.aplikasiberita.data.entity.News
import com.mahasiswa.aplikasiberita.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NewsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NewsRepository

    val allNews: StateFlow<List<News>>
    val approvedNews: StateFlow<List<News>>
    val pendingNews: StateFlow<List<News>>

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Initial)
    val operationState: StateFlow<OperationState> = _operationState

    init {
        val newsDao = AppDatabase.getDatabase(application).newsDao()
        repository = NewsRepository(newsDao)

        allNews = repository.allNews.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        approvedNews = repository.approvedNews.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        pendingNews = repository.pendingNews.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun insertNews(news: News) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.insertNews(news)
                _operationState.value = OperationState.Success("Berita berhasil ditambahkan")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Gagal menambahkan berita")
            }
        }
    }

    fun updateNews(news: News) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.updateNews(news)
                _operationState.value = OperationState.Success("Berita berhasil diupdate")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Gagal mengupdate berita")
            }
        }
    }

    fun deleteNews(news: News) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.deleteNews(news)
                _operationState.value = OperationState.Success("Berita berhasil dihapus")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Gagal menghapus berita")
            }
        }
    }

    fun approveNews(newsId: Int) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.updateNewsStatus(newsId, "approved")
                _operationState.value = OperationState.Success("Berita berhasil disetujui")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Gagal menyetujui berita")
            }
        }
    }

    fun rejectNews(newsId: Int) {
        viewModelScope.launch {
            try {
                _operationState.value = OperationState.Loading
                repository.updateNewsStatus(newsId, "rejected")
                _operationState.value = OperationState.Success("Berita berhasil ditolak")
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Gagal menolak berita")
            }
        }
    }

    suspend fun getNewsById(newsId: Int): News? {
        return repository.getNewsById(newsId)
    }

    fun resetOperationState() {
        _operationState.value = OperationState.Initial
    }
}

sealed class OperationState {
    object Initial : OperationState()
    object Loading : OperationState()
    data class Success(val message: String) : OperationState()
    data class Error(val message: String) : OperationState()
}