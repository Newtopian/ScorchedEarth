package dev.daigno.scorched.ui.gallery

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

enum class GalleryMode { GRID, BROWSE }

data class GalleryItem(
    val seriesId: String,
    val title: String,
    val isMultiPiece: Boolean,
    val pieceCount: Int,
    val counts: OutcomeCounts,
    val coverUri: String?,
    val coverStage: Stage?
)

/** One stop in the piece-by-piece Browse mode pager - flattened across all series. */
data class BrowsePieceUi(
    val pieceId: String,
    val seriesId: String,
    val label: String,
    val outcome: Outcome,
    val coverUri: String?,
    val coverStage: Stage?
)

class GalleryViewModel(seriesRepository: SeriesRepository) : ViewModel() {
    val items: StateFlow<List<GalleryItem>> = seriesRepository.observeGallery()
        .map { list -> list.map { it.toGalleryItem() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val browsePieces: StateFlow<List<BrowsePieceUi>> = seriesRepository.observeGallery()
        .map { list -> list.flatMap { it.toBrowsePieces() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

/**
 * Visible-as-a-series = named, or more than one member - matches "Implicit
 * series" in the spec: an unnamed single-piece series renders flat.
 */
private fun SeriesWithPieces.toGalleryItem(): GalleryItem {
    val isMultiPiece = series.name != null || pieces.size > 1
    val title = series.name
        ?: pieces.firstOrNull()?.piece?.label
        ?: "Untitled piece"
    val counts = pieces.map { it.piece.outcome }.toCounts()
    val pieceCovers = pieces.mapNotNull { pickCoverMedia(it.piece, it.media) }
    val cover = pieceCovers.firstOrNull { it.stage == Stage.FINISHED } ?: pieceCovers.firstOrNull()
    return GalleryItem(
        seriesId = series.id,
        title = title,
        isMultiPiece = isMultiPiece,
        pieceCount = pieces.size,
        counts = counts,
        coverUri = cover?.uri,
        coverStage = cover?.stage
    )
}

private fun SeriesWithPieces.toBrowsePieces(): List<BrowsePieceUi> = pieces.map { it.toBrowsePiece(series.id) }

private fun PieceWithDetails.toBrowsePiece(seriesId: String): BrowsePieceUi {
    val cover = pickCoverMedia(piece, media)
    return BrowsePieceUi(
        pieceId = piece.id,
        seriesId = seriesId,
        label = piece.label ?: "Untitled",
        outcome = piece.outcome,
        coverUri = cover?.uri,
        coverStage = cover?.stage
    )
}
