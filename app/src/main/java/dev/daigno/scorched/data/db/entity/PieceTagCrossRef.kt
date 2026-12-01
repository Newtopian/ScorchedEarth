package dev.daigno.scorched.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "piece_tag",
    primaryKeys = ["pieceId", "tagId"],
    foreignKeys = [
        ForeignKey(entity = Piece::class, parentColumns = ["id"], childColumns = ["pieceId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Tag::class, parentColumns = ["id"], childColumns = ["tagId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("pieceId"), Index("tagId")]
)
data class PieceTagCrossRef(
    val pieceId: String,
    val tagId: String
)
