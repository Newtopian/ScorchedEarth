package dev.daigno.scorched.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.daigno.scorched.data.model.Outcome

@Entity(
    tableName = "pieces",
    foreignKeys = [
        ForeignKey(
            entity = Series::class,
            parentColumns = ["id"],
            childColumns = ["seriesId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("seriesId")]
)
data class Piece(
    @PrimaryKey val id: String,
    val seriesId: String,
    val label: String?,
    val outcome: Outcome,
    val notes: String,
    val createdAt: Long,
    /** Manual override for the "facing picture" (gallery/browse cover) - null falls back to automatic selection, see [dev.daigno.scorched.data.model.pickCoverMedia]. */
    val coverMediaId: String? = null
)
