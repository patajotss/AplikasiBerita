package com.mahasiswa.aplikasiberita.data.repository

import com.mahasiswa.aplikasiberita.data.dao.NewsDao
import com.mahasiswa.aplikasiberita.data.entity.News
import kotlinx.coroutines.flow.Flow

class NewsRepository(private val newsDao: NewsDao) {

    val allNews: Flow<List<News>> = newsDao.getAllNews()
    val approvedNews: Flow<List<News>> = newsDao.getApprovedNews()
    val pendingNews: Flow<List<News>> = newsDao.getPendingNews()

    fun getNewsByUser(userId: Int): Flow<List<News>> {
        return newsDao.getNewsByUser(userId)
    }

    suspend fun getNewsById(newsId: Int): News? {
        return newsDao.getNewsById(newsId)
    }

    suspend fun insertNews(news: News): Long {
        return newsDao.insertNews(news)
    }

    suspend fun updateNews(news: News) {
        newsDao.updateNews(news)
    }

    suspend fun deleteNews(news: News) {
        newsDao.deleteNews(news)
    }

    suspend fun updateNewsStatus(newsId: Int, status: String) {
        newsDao.updateNewsStatus(newsId, status)
    }
}