package com.project.moviemania.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Data film yang disimpan user untuk dibaca offline
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val movieId: Int,
    val title: String,
    val posterPath: String?,
    val voteAverage: Double,
    val savedAt: Long = System.currentTimeMillis()
)

// Akses database favorit — semua operasi CRUD lewat sini
@Dao
interface FavoriteDao {

    // Pantau perubahan list favorit secara real-time
    @Query("SELECT * FROM favorites ORDER BY savedAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    // Cek apakah film sudah ada di favorit
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE movieId = :movieId)")
    suspend fun isFavorite(movieId: Int): Boolean

    // Simpan atau update film favorit
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity)

    // Hapus film dari favorit
    @Query("DELETE FROM favorites WHERE movieId = :movieId")
    suspend fun delete(movieId: Int)
}
