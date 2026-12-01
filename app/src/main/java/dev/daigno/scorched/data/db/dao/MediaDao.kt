package dev.daigno.scorched.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.daigno.scorched.data.db.entity.Media
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {
    @Query("SELECT * FROM media WHERE pieceId = :pieceId ORDER BY sortOrder ASC")
    fun observeForPiece(pieceId: String): Flow<List<Media>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(media: List<Media>)

    @Delete
    suspend fun delete(media: Media)
}
