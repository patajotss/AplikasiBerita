package com.mahasiswa.aplikasiberita.data.dao

import androidx.room.*
import com.mahasiswa.aplikasiberita.data.entity.News
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM news ORDER BY createdAt DESC")
    fun getAllNews(): Flow<List<News>>

    @Query("SELECT * FROM news WHERE status = 'approved' ORDER BY createdAt DESC")
    fun getApprovedNews(): Flow<List<News>>

    @Query("SELECT * FROM news WHERE status = 'pending' ORDER BY createdAt DESC")
    fun getPendingNews(): Flow<List<News>>

    @Query("SELECT * FROM news WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNewsByUser(userId: Int): Flow<List<News>>

    @Query("SELECT * FROM news WHERE id = :newsId")
    suspend fun getNewsById(newsId: Int): News?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: News): Long

    @Update
    suspend fun updateNews(news: News)

    @Delete
    suspend fun deleteNews(news: News)

    @Query("UPDATE news SET status = :status WHERE id = :newsId")
    suspend fun updateNewsStatus(newsId: Int, status: String)
}