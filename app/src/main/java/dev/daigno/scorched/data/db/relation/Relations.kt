package dev.daigno.scorched.data.db.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.entity.Piece
import dev.daigno.scorched.data.db.entity.PieceTagCrossRef
import dev.daigno.scorched.data.db.entity.Series
import dev.daigno.scorched.data.db.entity.Tag

data class PieceWithDetails(
    @Embedded val piece: Piece,
    @Relation(parentColumn = "id", entityColumn = "pieceId")
    val media: List<Media>,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(PieceTagCrossRef::class, parentColumn = "pieceId", entityColumn = "tagId")
    )
    val tags: List<Tag>
)

data class SeriesWithPieces(
    @Embedded val series: Series,
    @Relation(parentColumn = "id", entityColumn = "seriesId", entity = Piece::class)
    val pieces: List<PieceWithDetails>
)
