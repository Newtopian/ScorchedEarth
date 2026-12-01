package dev.daigno.scorched.ui.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daigno.scorched.data.db.relation.PieceWithDetails
import dev.daigno.scorched.data.db.relation.SeriesWithPieces
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.data.model.pickCoverMedia
import dev.daigno.scorched.data.repository.SeriesRepository
import dev.daigno.scorched.ui.components.OutcomeCounts
import dev.daigno.scorched.ui.components.toCounts
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SeriesMemberUi(
    val pieceId: String,
    val label: String,
    val outcome: Outcome,
    val coverUri: String?,
    val coverStage: Stage?
)

/** One photo in the series-wide browsing pager - carries enough context (piece, stage) to overlay since swiping crosses piece boundaries. */
data class SeriesPhotoUi(
    val mediaId: String,
    val uri: String,
    val caption: String?,
    val pieceId: String,
    val pieceLabel: String,
    val stage: Stage
)

data class SeriesDetailUi(
    val seriesId: String,
    val name: String?,
    val notes: String,
    val counts: OutcomeCounts,
    val members: List<SeriesMemberUi>,
    val allPhotos: List<SeriesPhotoUi>
)

class SeriesViewModel(
    seriesId: String,
    seriesRepository: SeriesRepository
) : ViewModel() {
    val detail: StateFlow<SeriesDetailUi?> = seriesRepository.observeSeries(seriesId)
        .map { it?.toDetailUi() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

private val STAGE_ORDER = listOf(Stage.FORMING, Stage.BISQUE, Stage.GLAZING, Stage.FINISHED)

fun SeriesWithPieces.toDetailUi(): SeriesDetailUi {
    val counts = pieces.map { it.piece.outcome }.toCounts()
    val members = pieces.map { it.toMemberUi() }
    val allPhotos = pieces.flatMap { piece -> piece.toSeriesPhotos() }
    return SeriesDetailUi(
        seriesId = series.id,
        name = series.name,
        notes = series.notes,
        counts = counts,
        members = members,
        allPhotos = allPhotos
    )
}

private fun PieceWithDetails.toSeriesPhotos(): List<SeriesPhotoUi> =
    media
        .sortedWith(compareBy({ STAGE_ORDER.indexOf(it.stage) }, { it.sortOrder }))
        .map { m ->
            SeriesPhotoUi(
                mediaId = m.id,
                uri = m.uri,
                caption = m.caption,
                pieceId = piece.id,
                pieceLabel = piece.label ?: "Untitled",
                stage = m.stage
            )
        }

private fun PieceWithDetails.toMemberUi(): SeriesMemberUi {
    val cover = pickCoverMedia(piece, media)
    return SeriesMemberUi(
        pieceId = piece.id,
        label = piece.label ?: "Untitled",
        outcome = piece.outcome,
        coverUri = cover?.uri,
        coverStage = cover?.stage
    )
}
