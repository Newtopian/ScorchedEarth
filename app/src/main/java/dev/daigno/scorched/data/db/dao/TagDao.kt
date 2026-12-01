package dev.daigno.scorched.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.daigno.scorched.data.db.entity.PieceTagCrossRef
import dev.daigno.scorched.data.db.entity.Tag
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAll(): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE name = :name AND category = :category LIMIT 1")
    suspend fun findByNameAndCategory(name: String, category: String): Tag?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: Tag)

    @Query("DELETE FROM piece_tag WHERE pieceId = :pieceId")
    suspend fun clearTagsForPiece(pieceId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRefs(refs: List<PieceTagCrossRef>)
}
