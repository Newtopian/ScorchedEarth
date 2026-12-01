package dev.daigno.scorched.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.ui.components.CompositionBar
import dev.daigno.scorched.ui.components.OutcomeChip
import dev.daigno.scorched.ui.components.StageTag
import dev.daigno.scorched.ui.components.compositionCaption
import dev.daigno.scorched.ui.theme.LocalPotteryColors
import dev.daigno.scorched.ui.util.potteryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    onOpenSeries: (String) -> Unit,
    onAddPiece: () -> Unit
) {
    val viewModel = potteryViewModel { GalleryViewModel(it.seriesRepository) }
    val items by viewModel.items.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Logbook", style = MaterialTheme.typography.titleMedium) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPiece) {
                Icon(Icons.Default.Add, contentDescription = "Log a piece")
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            GalleryEmptyState(modifier = Modifier.padding(padding))
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items, key = { it.seriesId }) { item ->
                    GalleryTile(item = item, onClick = { onOpenSeries(item.seriesId) })
                }
            }
        }
    }
}

@Composable
private fun GalleryTile(item: GalleryItem, onClick: () -> Unit) {
    val colors = LocalPotteryColors.current
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.4f)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceRaised)
        ) {
            if (item.coverUri != null) {
                AsyncImage(
                    model = item.coverUri,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (item.coverStage != null && item.coverStage != Stage.FINISHED) {
                StageTag(stage = item.coverStage, modifier = Modifier.align(Alignment.TopStart).padding(7.dp))
            }
            if (item.isMultiPiece) {
                Text(
                    text = "×${item.pieceCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(100))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
        Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.isMultiPiece) {
                CompositionBar(counts = item.counts, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                Text(
                    text = compositionCaption(item.counts),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkFaint,
                    modifier = Modifier.padding(top = 3.dp)
                )
            } else {
                val counts = item.counts
                val only = when {
                    counts.success > 0 -> Outcome.SUCCESS
                    counts.failure > 0 -> Outcome.FAILURE
                    else -> Outcome.IN_PROGRESS
                }
                OutcomeChip(outcome = only, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun GalleryEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nothing logged yet", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Start with your most recent piece — even one photo and a line of notes is enough.",
            style = MaterialTheme.typography.bodyMedium,
            color = LocalPotteryColors.current.inkMuted,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
