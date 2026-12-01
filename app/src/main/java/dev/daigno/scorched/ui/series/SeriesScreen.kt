package dev.daigno.scorched.ui.series

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import dev.daigno.scorched.PotteryLogbookApp
import dev.daigno.scorched.ui.components.CompositionBar
import dev.daigno.scorched.ui.components.StageTag
import dev.daigno.scorched.ui.components.compositionCaption
import dev.daigno.scorched.ui.theme.LocalPotteryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesScreen(
    seriesId: String,
    onBack: () -> Unit,
    onOpenPiece: (String) -> Unit,
    onAddPieceToSeries: (String) -> Unit,
    onEditSeries: (String) -> Unit
) {
    val app = LocalContext.current.applicationContext as PotteryLogbookApp
    val viewModel: SeriesViewModel = viewModel(factory = viewModelFactory {
        initializer { SeriesViewModel(seriesId, app.seriesRepository) }
    })
    val detail by viewModel.detail.collectAsState()
    val colors = LocalPotteryColors.current

    var everLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(detail) {
        if (detail != null) everLoaded = true
        else if (everLoaded) onBack() // the series (e.g. its last piece) was deleted out from under us
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.name ?: "Series", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { onEditSeries(seriesId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit series")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onAddPieceToSeries(seriesId) }) {
                Icon(Icons.Default.Add, contentDescription = "Add piece to series")
            }
        }
    ) { padding ->
        val current = detail ?: return@Scaffold
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            SeriesPhotoPager(
                photos = current.allPhotos,
                onOpenPiece = onOpenPiece,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.25f)
            )
            Text(
                text = "${current.members.size} pieces",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkMuted,
                modifier = Modifier.padding(top = 14.dp)
            )
            CompositionBar(counts = current.counts, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
            Text(
                text = compositionCaption(current.counts),
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkFaint,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            if (current.notes.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceRaised)
                        .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text("BATCH NOTES", style = MaterialTheme.typography.labelSmall, color = colors.inkFaint)
                    Text(current.notes, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(current.members, key = { it.pieceId }) { member ->
                    MemberTile(member = member, onClick = { onOpenPiece(member.pieceId) })
                }
            }
        }
    }
}

/** Swipe through every photo in the series, flattened across pieces - see spec "Photos across a piece's lifecycle" and Decisions (series browsing). */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SeriesPhotoPager(
    photos: List<SeriesPhotoUi>,
    onOpenPiece: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPotteryColors.current

    if (photos.isEmpty()) {
        Box(
            modifier = modifier.clip(RoundedCornerShape(12.dp)).background(colors.surfaceRaised),
            contentAlignment = Alignment.Center
        ) {
            Text("No photos yet", style = MaterialTheme.typography.bodyMedium, color = colors.inkFaint)
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { photos.size })
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp))) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val photo = photos[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.surfaceRaised)
                    .clickable { onOpenPiece(photo.pieceId) }
            ) {
                AsyncImage(
                    model = photo.uri,
                    contentDescription = photo.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                StageTag(stage = photo.stage, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
                Text(
                    text = photo.pieceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(100))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
        Text(
            text = "${pagerState.currentPage + 1} / ${photos.size}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(100))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        )
        if (photos.size in 2..12) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(photos.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .size(if (selected) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberTile(member: SeriesMemberUi, onClick: () -> Unit) {
    val colors = LocalPotteryColors.current
    val ringColor = when (member.outcome) {
        dev.daigno.scorched.data.model.Outcome.SUCCESS -> colors.success
        dev.daigno.scorched.data.model.Outcome.FAILURE -> colors.fail
        dev.daigno.scorched.data.model.Outcome.IN_PROGRESS -> colors.pending
    }
    Column(modifier = Modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceRaised)
                .border(2.dp, ringColor, RoundedCornerShape(8.dp))
        ) {
            if (member.coverUri != null) {
                AsyncImage(model = member.coverUri, contentDescription = member.label, modifier = Modifier.fillMaxSize())
            }
            if (member.coverStage != null) {
                StageTag(stage = member.coverStage, modifier = Modifier.align(Alignment.TopStart).padding(4.dp))
            }
        }
        Text(
            text = member.label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkMuted,
            modifier = Modifier.padding(top = 3.dp)
        )
    }
}
