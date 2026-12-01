package dev.daigno.scorched.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.daigno.scorched.data.model.Outcome
import dev.daigno.scorched.data.model.Stage
import dev.daigno.scorched.ui.theme.LocalPotteryColors

data class OutcomeCounts(val success: Int, val failure: Int, val inProgress: Int) {
    val total get() = success + failure + inProgress
}

fun List<Outcome>.toCounts(): OutcomeCounts = OutcomeCounts(
    success = count { it == Outcome.SUCCESS },
    failure = count { it == Outcome.FAILURE },
    inProgress = count { it == Outcome.IN_PROGRESS }
)

@Composable
fun outcomeLabel(outcome: Outcome): String = when (outcome) {
    Outcome.SUCCESS -> "Success"
    Outcome.FAILURE -> "Failure"
    Outcome.IN_PROGRESS -> "In progress"
}

@Composable
fun stageLabel(stage: Stage): String = when (stage) {
    Stage.FORMING -> "Forming"
    Stage.BISQUE -> "Bisque"
    Stage.GLAZING -> "Glazing"
    Stage.FINISHED -> "Finished"
}

/** A piece genuinely has one outcome - always a single chip. */
@Composable
fun OutcomeChip(outcome: Outcome, modifier: Modifier = Modifier) {
    val colors = LocalPotteryColors.current
    val (fg, bg) = when (outcome) {
        Outcome.SUCCESS -> colors.success to colors.successBg
        Outcome.FAILURE -> colors.fail to colors.failBg
        Outcome.IN_PROGRESS -> colors.pending to colors.pendingBg
    }
    Text(
        text = outcomeLabel(outcome),
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}

/** When a photo was taken - independent of the piece's outcome. */
@Composable
fun StageTag(stage: Stage, modifier: Modifier = Modifier) {
    Text(
        text = stageLabel(stage),
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    )
}

/**
 * A series is never one verdict - a proportional mix of its members'
 * outcomes, not a single chip. See Spec "Representing state: piece vs.
 * series".
 */
@Composable
fun CompositionBar(counts: OutcomeCounts, modifier: Modifier = Modifier) {
    val colors = LocalPotteryColors.current
    if (counts.total == 0) return
    Row(
        modifier = modifier
            .height(5.dp)
            .clip(RoundedCornerShape(100))
            .background(colors.border)
    ) {
        if (counts.success > 0) Segment(counts.success, colors.success)
        if (counts.failure > 0) Segment(counts.failure, colors.fail)
        if (counts.inProgress > 0) Segment(counts.inProgress, colors.pending)
    }
}

@Composable
private fun RowScope.Segment(weight: Int, color: Color) {
    Row(
        modifier = Modifier
            .weight(weight.toFloat())
            .height(5.dp)
            .background(color),
        content = {}
    )
}

@Composable
fun compositionCaption(counts: OutcomeCounts): String {
    val parts = buildList {
        if (counts.success > 0) add("${counts.success} success")
        if (counts.failure > 0) add("${counts.failure} failure")
        if (counts.inProgress > 0) add("${counts.inProgress} in progress")
    }
    return parts.joinToString(" · ")
}

@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}
