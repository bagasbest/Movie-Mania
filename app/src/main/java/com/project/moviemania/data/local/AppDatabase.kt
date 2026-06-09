package com.project.moviemania.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// Database Room untuk menyimpan film favorit secara offline
@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Akses tabel favorit lewat DAO
    abstract fun favoriteDao(): FavoriteDao
}
