package dev.daigno.scorched.ui.series

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import dev.daigno.scorched.PotteryLogbookApp
import dev.daigno.scorched.ui.components.StageTag
import dev.daigno.scorched.ui.theme.LocalPotteryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSeriesScreen(
    seriesId: String,
    onDone: () -> Unit,
    onDeleted: () -> Unit
) {
    val app = LocalContext.current.applicationContext as PotteryLogbookApp
    val viewModel: EditSeriesViewModel = viewModel(factory = viewModelFactory {
        initializer { EditSeriesViewModel(seriesId, app.seriesRepository) }
    })
    val detail by viewModel.detail.collectAsState()
    val colors = LocalPotteryColors.current
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var name by remember(detail?.name) { mutableStateOf(detail?.name.orEmpty()) }
    var notes by remember(detail?.notes) { mutableStateOf(detail?.notes.orEmpty()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit series", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.Default.Close, contentDescription = "Close") }
                },
                actions = {
                    TextButton(onClick = { viewModel.save(name, notes, onDone) }) { Text("Save") }
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete series") },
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
            val pieceCount = detail?.members?.size ?: 0
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete this series?") },
                text = { Text("$pieceCount piece(s), their photos, and notes will all be deleted too. This can't be undone.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteSeries(onDeleted)
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                }
            )
        }
        val current = detail ?: return@Scaffold
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("NAME", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. December celadon mugs") },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp)
            )
            Text("BATCH NOTES", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Clay, glaze batch, firing plan…") },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 16.dp)
            )
            Text(
                text = "${current.members.size} pieces — outcome and stage shown per piece, read-only. Managed from each piece's own screen.",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            LazyRow {
                items(current.members, key = { it.pieceId }) { member ->
                    val ringColor = when (member.outcome) {
                        dev.daigno.scorched.data.model.Outcome.SUCCESS -> colors.success
                        dev.daigno.scorched.data.model.Outcome.FAILURE -> colors.fail
                        dev.daigno.scorched.data.model.Outcome.IN_PROGRESS -> colors.pending
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceRaised)
                            .border(2.dp, ringColor, RoundedCornerShape(8.dp))
                    ) {
                        if (member.coverUri != null) {
                            AsyncImage(model = member.coverUri, contentDescription = member.label, modifier = Modifier.fillMaxSize())
                        }
                        if (member.coverStage != null) {
                            StageTag(stage = member.coverStage, modifier = Modifier.padding(2.dp))
                        }
                    }
                }
            }
        }
    }
}
