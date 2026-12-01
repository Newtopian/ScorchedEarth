package dev.daigno.scorched.ui.piece

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daigno.scorched.data.db.entity.Media
import dev.daigno.scorched.data.db.entity.Series
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.data.repository.MediaRepository
import dev.daigno.scorched.data.repository.SeriesRepository
import dev.daigno.scorched.data.repository.TagRepository
import dev.daigno.scorched.data.repository.TagSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A photo the user just picked, awaiting confirmation in the preview step. */
data class PendingPhoto(val uri: Uri, val caption: String = "")

/** The inline preview/confirm step shown after a batch is picked for one stage. */
data class PendingPreview(val stage: Stage, val photos: List<PendingPhoto>, val currentIndex: Int = 0)

/** A photo confirmed into the draft, not yet persisted until Save. */
data class DraftPhoto(val uri: Uri, val stage: Stage, val caption: String)

data class PieceFormState(
    val isEditing: Boolean = false,
    val seriesId: String? = null,
    val seriesLocked: Boolean = false,
    val seriesName: String? = null,
    val availableSeries: List<Series> = emptyList(),
    val label: String = "",
    val outcome: Outcome = Outcome.IN_PROGRESS,
    val notes: String = "",
    val tagText: String = "",
    val tags: List<String> = emptyList(),
    val pickerStage: Stage = Stage.FORMING,
    /** Already saved to this piece - shown for context, not editable in this MVP pass. */
    val existingMedia: List<Media> = emptyList(),
    val draftPhotos: List<DraftPhoto> = emptyList(),
    val pendingPreview: PendingPreview? = null,
    val savedPieceId: String? = null
)

class AddEditPieceViewModel(
    private val pieceId: String?,
    presetSeriesId: String?,
    private val seriesRepository: SeriesRepository,
    private val mediaRepository: MediaRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        PieceFormState(
            isEditing = pieceId != null,
            seriesId = presetSeriesId,
            seriesLocked = presetSeriesId != null
        )
    )
    val state: StateFlow<PieceFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            seriesRepository.observeGallery()
                .map { list -> list.map { it.series } }
                .collect { all -> _state.update { it.copy(availableSeries = all) } }
        }
        if (pieceId != null) {
            viewModelScope.launch {
                val existing = seriesRepository.observePiece(pieceId).first() ?: return@launch
                val existingSeriesName = seriesRepository.observeSeriesName(existing.piece.seriesId).first()
                _state.update {
                    it.copy(
                        seriesId = existing.piece.seriesId,
                        seriesName = existingSeriesName,
                        label = existing.piece.label.orEmpty(),
                        outcome = existing.piece.outcome,
                        notes = existing.piece.notes,
                        tags = existing.tags.map { tag -> tag.name },
                        existingMedia = existing.media.sortedBy { media -> media.sortOrder }
                    )
                }
            }
        }
        presetSeriesId?.let { id ->
            viewModelScope.launch {
                val name = seriesRepository.observeSeriesName(id).first()
                _state.update { it.copy(seriesName = name) }
            }
        }
    }

    fun onLabelChanged(value: String) = _state.update { it.copy(label = value) }
    fun onNotesChanged(value: String) = _state.update { it.copy(notes = value) }
    fun onOutcomeChanged(value: Outcome) = _state.update { it.copy(outcome = value) }
    fun onPickerStageChanged(stage: Stage) = _state.update { it.copy(pickerStage = stage) }

    fun onTagTextChanged(value: String) = _state.update { it.copy(tagText = value) }
    fun onAddTag() = _state.update {
        val name = it.tagText.trim()
        if (name.isEmpty() || it.tags.contains(name)) it.copy(tagText = "")
        else it.copy(tags = it.tags + name, tagText = "")
    }
    fun onRemoveTag(name: String) = _state.update { it.copy(tags = it.tags - name) }

    fun onSeriesChosen(seriesId: String?, seriesName: String?) =
        _state.update { it.copy(seriesId = seriesId, seriesName = seriesName) }

    /** Photos land here first - nothing is attached to the piece until confirmed. */
    fun onPhotosPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _state.update {
            it.copy(pendingPreview = PendingPreview(stage = it.pickerStage, photos = uris.map { u -> PendingPhoto(u) }))
        }
    }

    fun onPreviewSelectIndex(index: Int) = _state.update { it.copy(pendingPreview = it.pendingPreview?.copy(currentIndex = index)) }

    fun onPreviewCaptionChanged(index: Int, caption: String) = _state.update { state ->
        val preview = state.pendingPreview ?: return@update state
        val updated = preview.photos.toMutableList().also { it[index] = it[index].copy(caption = caption) }
        state.copy(pendingPreview = preview.copy(photos = updated))
    }

    fun onPreviewRemove(index: Int) = _state.update { state ->
        val preview = state.pendingPreview ?: return@update state
        val updated = preview.photos.toMutableList().also { it.removeAt(index) }
        if (updated.isEmpty()) state.copy(pendingPreview = null)
        else state.copy(pendingPreview = preview.copy(photos = updated, currentIndex = preview.currentIndex.coerceAtMost(updated.lastIndex)))
    }

    fun onPreviewCancel() = _state.update { it.copy(pendingPreview = null) }

    fun onPreviewConfirm() = _state.update { state ->
        val preview = state.pendingPreview ?: return@update state
        val newDrafts = preview.photos.map { DraftPhoto(it.uri, preview.stage, it.caption) }
        state.copy(draftPhotos = state.draftPhotos + newDrafts, pendingPreview = null)
    }

    fun save() {
        val snapshot = _state.value
        viewModelScope.launch {
            val (savedPieceId, resolvedSeriesId) = seriesRepository.savePiece(
                pieceId = pieceId,
                seriesId = snapshot.seriesId,
                label = snapshot.label.ifBlank { null },
                outcome = snapshot.outcome,
                notes = snapshot.notes,
                existingCreatedAt = null
            )
            snapshot.draftPhotos.groupBy { it.stage }.forEach { (stage, photos) ->
                mediaRepository.addPhotos(
                    pieceId = savedPieceId,
                    stage = stage,
                    photos = photos.map { it.uri },
                    captions = photos.associate { it.uri to it.caption }
                )
            }
            tagRepository.setTagsForPiece(savedPieceId, snapshot.tags.map { TagSpec(it, "general") })
            _state.update { it.copy(seriesId = resolvedSeriesId, savedPieceId = savedPieceId) }
        }
    }
}
