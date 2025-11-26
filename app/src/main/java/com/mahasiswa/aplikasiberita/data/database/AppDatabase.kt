package com.mahasiswa.aplikasiberita.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mahasiswa.aplikasiberita.data.dao.NewsDao
import com.mahasiswa.aplikasiberita.data.dao.UserDao
import com.mahasiswa.aplikasiberita.data.entity.News
import com.mahasiswa.aplikasiberita.data.entity.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [User::class, News::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun newsDao(): NewsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aplikasi_berita_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.userDao(), database.newsDao())
                }
            }
        }

        suspend fun populateDatabase(userDao: UserDao, newsDao: NewsDao) {
            // Insert admin default
            val admin = User(
                id = 1,
                name = "Admin",
                email = "admin@berita.com",
                password = "admin123",
                role = "admin"
            )
            userDao.insertUser(admin)

            // Insert user default untuk testing
            val user = User(
                id = 2,
                name = "User Demo",
                email = "user@berita.com",
                password = "user123",
                role = "user"
            )
            userDao.insertUser(user)

            // Insert berita dummy yang sudah approved
            val news1 = News(
                userId = 1,
                title = "Teknologi AI Berkembang Pesat di 2025",
                content = "Perkembangan teknologi Artificial Intelligence (AI) di tahun 2025 menunjukkan kemajuan yang sangat signifikan. Berbagai industri mulai mengadopsi AI untuk meningkatkan efisiensi dan produktivitas.",
                category = "Teknologi",
                status = "approved",
                createdAt = System.currentTimeMillis() - 86400000
            )

            val news2 = News(
                userId = 2,
                title = "Olahraga: Tim Nasional Raih Prestasi Gemilang",
                content = "Tim nasional Indonesia berhasil meraih medali emas di kejuaraan internasional. Prestasi ini menjadi bukti kerja keras atlet Indonesia di kancah dunia.",
                category = "Olahraga",
                status = "approved",
                createdAt = System.currentTimeMillis() - 172800000
            )

            val news3 = News(
                userId = 2,
                title = "Ekonomi Digital Indonesia Tumbuh 15%",
                content = "Pertumbuhan ekonomi digital Indonesia mencapai 15% di kuartal pertama 2025. E-commerce dan fintech menjadi sektor yang paling berkembang pesat.",
                category = "Ekonomi",
                status = "approved",
                createdAt = System.currentTimeMillis() - 259200000
            )

            // Berita pending untuk demo verifikasi
            val news4 = News(
                userId = 2,
                title = "Pendidikan: Kurikulum Baru Diluncurkan",
                content = "Kementerian Pendidikan meluncurkan kurikulum baru yang lebih adaptif terhadap perkembangan zaman dan kebutuhan industri.",
                category = "Pendidikan",
                status = "pending",
                createdAt = System.currentTimeMillis() - 43200000
            )

            newsDao.insertNews(news1)
            newsDao.insertNews(news2)
            newsDao.insertNews(news3)
            newsDao.insertNews(news4)
        }
    }
}