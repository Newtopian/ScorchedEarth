package dev.daigno.scorched.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.daigno.scorched.data.model.MediaType
import dev.daigno.scorched.data.model.Stage

/**
 * `stage` is when in the piece's life this was taken (forming/bisque/glazing/
 * finished) - independent of the piece's own outcome. See spec: "Photos
 * across a piece's lifecycle".
 */
@Entity(
    tableName = "media",
    foreignKeys = [
        ForeignKey(
            entity = Piece::class,
            parentColumns = ["id"],
            childColumns = ["pieceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pieceId")]
)
data class Media(
    @PrimaryKey val id: String,
    val pieceId: String,
    val uri: String,
    val type: MediaType,
    val stage: Stage,
    val caption: String?,
    val sortOrder: Int
)
