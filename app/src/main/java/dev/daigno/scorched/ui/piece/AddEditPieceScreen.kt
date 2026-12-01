package dev.daigno.scorched.ui.piece

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import dev.daigno.scorched.PotteryLogbookApp
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.ui.components.StageTag
import dev.daigno.scorched.ui.components.outcomeLabel
import dev.daigno.scorched.ui.components.stageLabel
import dev.daigno.scorched.ui.theme.LocalPotteryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPieceScreen(
    pieceId: String?,
    presetSeriesId: String?,
    onDone: (pieceId: String) -> Unit,
    onCancel: () -> Unit
) {
    val app = LocalContext.current.applicationContext as PotteryLogbookApp
    val viewModel: AddEditPieceViewModel = viewModel(factory = viewModelFactory {
        initializer {
            AddEditPieceViewModel(pieceId, presetSeriesId, app.seriesRepository, app.mediaRepository, app.tagRepository)
        }
    })
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.savedPieceId) {
        state.savedPieceId?.let(onDone)
    }

    if (state.pendingPreview != null) {
        PhotoPreviewContent(viewModel = viewModel, preview = state.pendingPreview!!)
    } else {
        PieceFormContent(viewModel = viewModel, state = state, onCancel = onCancel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PieceFormContent(viewModel: AddEditPieceViewModel, state: PieceFormState, onCancel: () -> Unit) {
    val colors = LocalPotteryColors.current
    var showSeriesPicker by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
        viewModel.onPhotosPicked(uris)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit piece" else "New piece", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.save() }) { Text("Save") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("TAG NEW PHOTOS AS", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp)) {
                Stage.entries.forEach { stage ->
                    val selected = state.pickerStage == stage
                    Text(
                        text = stageLabel(stage),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.success else colors.inkMuted,
                        modifier = Modifier
                            .clickable { viewModel.onPickerStageChanged(stage) }
                            .padding(vertical = 8.dp, horizontal = 6.dp)
                    )
                }
            }

            Text("PHOTOS", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            LazyRow(modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)) {
                items(state.existingMedia, key = { "existing-${it.id}" }) { media ->
                    Box(modifier = Modifier.padding(end = 6.dp)) {
                        AsyncImage(
                            model = media.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
                        )
                        StageTag(stage = media.stage, modifier = Modifier.padding(2.dp))
                    }
                }
                items(state.draftPhotos) { photo ->
                    Box(modifier = Modifier.padding(end = 6.dp)) {
                        AsyncImage(
                            model = photo.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
                        )
                        StageTag(stage = photo.stage, modifier = Modifier.padding(2.dp))
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceRaised)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add photos", tint = colors.inkFaint)
                    }
                }
            }

            OutlinedTextField(
                value = state.label,
                onValueChange = viewModel::onLabelChanged,
                label = { Text("Label (optional)") },
                placeholder = { Text("e.g. Tea bowl 2 of 3") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceRaised)
                    .padding(12.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (state.seriesLocked) "Series: ${state.seriesName ?: "this series"}"
                    else state.seriesName?.let { "Series: $it" } ?: "New series — stays standalone until a second piece joins it",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkMuted
                )
                if (!state.seriesLocked) {
                    Text(
                        "Change",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { showSeriesPicker = true }
                    )
                }
            }

            Text("OUTCOME", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp)) {
                Outcome.entries.forEach { outcome ->
                    val selected = state.outcome == outcome
                    Text(
                        text = outcomeLabel(outcome),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onSurface else colors.inkMuted,
                        modifier = Modifier
                            .clickable { viewModel.onOutcomeChanged(outcome) }
                            .padding(vertical = 8.dp, horizontal = 10.dp)
                    )
                }
            }

            Text("TAGS", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            Row(modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)) {
                state.tags.forEach { tag ->
                    Text(
                        text = "$tag ×",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkMuted,
                        modifier = Modifier
                            .clickable { viewModel.onRemoveTag(tag) }
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(100))
                            .background(colors.surfaceRaised)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            OutlinedTextField(
                value = state.tagText,
                onValueChange = viewModel::onTagTextChanged,
                placeholder = { Text("Add a tag, e.g. celadon") },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                trailingIcon = { TextButton(onClick = viewModel::onAddTag) { Text("Add") } }
            )

            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChanged,
                label = { Text("Notes") },
                placeholder = { Text("Clay, process, anything you want to remember…") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSeriesPicker) {
        AlertDialog(
            onDismissRequest = { showSeriesPicker = false },
            confirmButton = { TextButton(onClick = { showSeriesPicker = false }) { Text("Close") } },
            title = { Text("Choose a series") },
            text = {
                Column {
                    Text(
                        text = "New series (standalone)",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.onSeriesChosen(null, null)
                                showSeriesPicker = false
                            }
                            .padding(vertical = 10.dp)
                    )
                    state.availableSeries.filter { it.name != null }.forEach { series ->
                        Text(
                            text = series.name.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onSeriesChosen(series.id, series.name)
                                    showSeriesPicker = false
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotoPreviewContent(viewModel: AddEditPieceViewModel, preview: PendingPreview) {
    val colors = LocalPotteryColors.current
    val photo = preview.photos.getOrNull(preview.currentIndex) ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${preview.photos.size} photos selected") },
                navigationIcon = {
                    IconButton(onClick = viewModel::onPreviewCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(onClick = viewModel::onPreviewConfirm) { Text("Add") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            StageTag(stage = preview.stage, modifier = Modifier.padding(bottom = 10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceRaised)
            ) {
                AsyncImage(
                    model = photo.uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "${preview.currentIndex + 1} / ${preview.photos.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier
                        .padding(8.dp)
                )
            }
            OutlinedTextField(
                value = photo.caption,
                onValueChange = { viewModel.onPreviewCaptionChanged(preview.currentIndex, it) },
                label = { Text("Caption (optional)") },
                placeholder = { Text("e.g. just trimmed the foot") },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp)
            )
            LazyRow {
                items(preview.photos.size) { index ->
                    val isCurrent = index == preview.currentIndex
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.onPreviewSelectIndex(index) }
                    ) {
                        AsyncImage(
                            model = preview.photos[index].uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "×",
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier
                                .clickable { viewModel.onPreviewRemove(index) }
                                .padding(2.dp)
                        )
                    }
                }
            }
        }
    }
}
