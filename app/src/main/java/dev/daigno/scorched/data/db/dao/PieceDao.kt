package dev.daigno.scorched.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.daigno.scorched.data.db.entity.Piece
import dev.daigno.scorched.data.db.relation.PieceWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface PieceDao {
    @Transaction
    @Query("SELECT * FROM pieces WHERE id = :id")
    fun observeWithDetails(id: String): Flow<PieceWithDetails?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(piece: Piece)

    @Update
    suspend fun update(piece: Piece)

    @Delete
    suspend fun delete(piece: Piece)

    @Query("DELETE FROM pieces WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM pieces WHERE seriesId = :seriesId")
    suspend fun countForSeries(seriesId: String): Int

    @Query("UPDATE pieces SET coverMediaId = :mediaId WHERE id = :pieceId")
    suspend fun setCoverMedia(pieceId: String, mediaId: String?)
}
