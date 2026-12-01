package dev.daigno.scorched.ui.piece

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import dev.daigno.scorched.PotteryLogbookApp
import dev.daigno.scorched.ui.components.OutcomeChip
import dev.daigno.scorched.ui.components.stageLabel
import dev.daigno.scorched.ui.theme.LocalPotteryColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PieceDetailScreen(
    pieceId: String,
    onBack: () -> Unit,
    onEditPiece: (String) -> Unit
) {
    val app = LocalContext.current.applicationContext as PotteryLogbookApp
    val viewModel: PieceDetailViewModel = viewModel(factory = viewModelFactory {
        initializer { PieceDetailViewModel(pieceId, app.seriesRepository) }
    })
    val detail by viewModel.detail.collectAsState()
    val colors = LocalPotteryColors.current
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${detail?.seriesName ?: "LOGBOOK"} › ${detail?.label ?: ""}".uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkMuted
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { onEditPiece(pieceId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit piece")
                    }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete piece") },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                showDeleteConfirm = true
                            }
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete this piece?") },
                text = { Text("Its photos and notes will be deleted too. This can't be undone.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        viewModel.deletePiece(onBack)
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                }
            )
        }
        val current = detail ?: return@Scaffold
        val haptics = LocalHapticFeedback.current
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            val allMedia = current.mediaByStage.flatMap { it.second }
            val heroMedia = allMedia.firstOrNull { it.id == current.coverMediaId } ?: allMedia.lastOrNull()
            if (heroMedia != null) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.4f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceRaised)
                ) {
                    AsyncImage(
                        model = heroMedia.uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Row(modifier = Modifier.padding(top = 12.dp)) {
                OutcomeChip(outcome = current.outcome)
            }
            Text(
                text = "Long-press a photo to set it as the cover",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
                modifier = Modifier.padding(top = 10.dp)
            )
            Column(modifier = Modifier.padding(top = 6.dp)) {
                current.mediaByStage.forEach { (stage, items) ->
                    Text(
                        text = stageLabel(stage).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkFaint,
                        modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
                    )
                    LazyRow {
                        items(items, key = { it.id }) { media ->
                            val isCover = media.id == current.coverMediaId
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                AsyncImage(
                                    model = media.uri,
                                    contentDescription = media.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .then(
                                            if (isCover) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                            else Modifier
                                        )
                                        .combinedClickable(
                                            onClick = {},
                                            onLongClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.setCover(media.id)
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
            if (current.tags.isNotEmpty()) {
                Row(modifier = Modifier.padding(top = 14.dp)) {
                    current.tags.forEach { tag ->
                        Text(
                            text = tag.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkMuted,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clip(RoundedCornerShape(100))
                                .background(colors.surfaceRaised)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            if (current.notes.isNotBlank()) {
                Text(
                    text = current.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
    }
}
