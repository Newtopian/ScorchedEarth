package dev.daigno.scorched.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.daigno.scorched.data.db.entity.Series
import dev.daigno.scorched.data.db.relation.SeriesWithPieces
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesDao {
    @Transaction
    @Query("SELECT * FROM series ORDER BY createdAt DESC")
    fun observeAllWithPieces(): Flow<List<SeriesWithPieces>>

    @Transaction
    @Query("SELECT * FROM series WHERE id = :id")
    fun observeWithPieces(id: String): Flow<SeriesWithPieces?>

    @Query("SELECT name FROM series WHERE id = :id")
    fun observeName(id: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(series: Series)

    @Update
    suspend fun update(series: Series)

    @Query("UPDATE series SET name = :name, notes = :notes WHERE id = :id")
    suspend fun updateNameAndNotes(id: String, name: String?, notes: String)

    @Delete
    suspend fun delete(series: Series)

    @Query("DELETE FROM series WHERE id = :id")
    suspend fun deleteById(id: String)
}
