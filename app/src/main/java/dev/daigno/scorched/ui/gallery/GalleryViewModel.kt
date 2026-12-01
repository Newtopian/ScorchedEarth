package dev.daigno.scorched.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.relation.SeriesWithPieces
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.data.repository.SeriesRepository
import dev.daigno.scorched.ui.components.OutcomeCounts
import dev.daigno.scorched.ui.components.toCounts
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GalleryItem(
    val seriesId: String,
    val title: String,
    val isMultiPiece: Boolean,
    val pieceCount: Int,
    val counts: OutcomeCounts,
    val coverUri: String?,
    val coverStage: Stage?
)

class GalleryViewModel(seriesRepository: SeriesRepository) : ViewModel() {
    val items: StateFlow<List<GalleryItem>> = seriesRepository.observeGallery()
        .map { list -> list.map { it.toGalleryItem() } }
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
    val cover = pickCover(pieces.flatMap { it.media })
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

/** Prefers a finished-stage photo; falls back to any photo - see spec "Photos across a piece's lifecycle". */
private fun pickCover(media: List<Media>): Media? =
    media.firstOrNull { it.stage == Stage.FINISHED } ?: media.firstOrNull()
