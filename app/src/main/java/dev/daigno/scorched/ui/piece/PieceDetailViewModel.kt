package dev.daigno.scorched.ui.piece

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.entity.Tag
import dev.daigno.scorched.data.db.relation.PieceWithDetails
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.data.model.pickCoverMedia
import dev.daigno.scorched.data.repository.SeriesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PieceDetailUi(
    val pieceId: String,
    val seriesId: String,
    val seriesName: String?,
    val label: String,
    val outcome: Outcome,
    val notes: String,
    val tags: List<Tag>,
    val mediaByStage: List<Pair<Stage, List<Media>>>,
    /** The currently effective "facing picture" - manual override if set, else automatic. */
    val coverMediaId: String?
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PieceDetailViewModel(
    private val pieceId: String,
    private val seriesRepository: SeriesRepository
) : ViewModel() {
    val detail: StateFlow<PieceDetailUi?> = seriesRepository.observePiece(pieceId)
        .flatMapLatest { piece ->
            if (piece == null) {
                flowOf(null)
            } else {
                seriesRepository.observeSeriesName(piece.piece.seriesId).map { seriesName ->
                    piece.toDetailUi(seriesName)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun deletePiece(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val seriesId = seriesRepository.observePiece(pieceId).first()?.piece?.seriesId ?: return@launch
            seriesRepository.deletePiece(pieceId, seriesId)
            onDeleted()
        }
    }

    /** Long-pressing a thumbnail sets it as this piece's facing picture. */
    fun setCover(mediaId: String) {
        viewModelScope.launch {
            seriesRepository.setCoverMedia(pieceId, mediaId)
        }
    }
}

private fun PieceWithDetails.toDetailUi(seriesName: String?): PieceDetailUi {
    val grouped = media.groupBy { it.stage }
    val orderedStages = listOf(Stage.FORMING, Stage.BISQUE, Stage.GLAZING, Stage.FINISHED)
    val mediaByStage = orderedStages.mapNotNull { stage ->
        grouped[stage]?.let { stage to it.sortedBy { m -> m.sortOrder } }
    }
    return PieceDetailUi(
        pieceId = piece.id,
        seriesId = piece.seriesId,
        seriesName = seriesName,
        label = piece.label ?: "Untitled",
        outcome = piece.outcome,
        notes = piece.notes,
        tags = tags,
        mediaByStage = mediaByStage,
        coverMediaId = pickCoverMedia(piece, media)?.id
    )
}
