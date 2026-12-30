package io.github.achmalearning.scootercompanion.ui.screens.service

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OilBarrel
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.achmalearning.scootercompanion.R
import io.github.achmalearning.scootercompanion.domain.TimelineMilestone
import io.github.achmalearning.scootercompanion.domain.TimelineState
import io.github.achmalearning.scootercompanion.domain.UsedBaselineItem
import io.github.achmalearning.scootercompanion.ui.components.NavRow
import io.github.achmalearning.scootercompanion.ui.components.Panel
import io.github.achmalearning.scootercompanion.ui.components.StatusPill
import io.github.achmalearning.scootercompanion.ui.components.VSpace
import io.github.achmalearning.scootercompanion.ui.components.formatKm
import io.github.achmalearning.scootercompanion.ui.theme.LocalStatusColors

/**
 * Post-purchase inspection & maintenance reset checklist shown in Service when the scooter
 * was marked as bought used. Marking an item done logs it directly to the service book.
 */
@Composable
fun UsedScooterBaselineCard(
    items: List<UsedBaselineItem>,
    purchaseKm: Int,
    onMarkDone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val statusColors = LocalStatusColors.current
    val doneCount = items.count { it.checked }
    val allDone = doneCount == items.size
    val accent = if (allDone) statusColors.ok else statusColors.soon

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Filled.CheckCircle else Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(if (allDone) R.string.used_check_complete else R.string.used_check_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    val meta = buildString {
                        append(stringResource(R.string.used_check_progress, doneCount, items.size))
                        if (purchaseKm > 0) {
                            append(" · ")
                            append(stringResource(R.string.used_check_bought_at, formatKm(purchaseKm)))
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (doneCount.toFloat() / items.size.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            if (!allDone) {
                Text(
                    text = stringResource(R.string.used_check_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        items.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (item.checked) statusColors.ok else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = item.task.localName(),
                                        style = MaterialTheme.typography.labelLarge,
                                        textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.task.label.isNotBlank()) {
                                        Text(
                                            text = item.task.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (!item.checked) {
                                    FilledTonalButton(
                                        onClick = { onMarkDone(item.task.id) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(stringResource(R.string.used_check_mark_done))
                                    }
                                }
                            }
                            if (idx < items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.used_check_done_body),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

/**
 * Visual vertical mileage timeline showing past, current, and upcoming maintenance milestones.
 */
@Composable
fun CareEvolutionTimelineCard(
    currentKm: Int,
    milestones: List<TimelineMilestone>,
    onOpenTask: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColors = LocalStatusColors.current
    Panel(modifier = modifier.padding(vertical = 8.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.timeline_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.timeline_current_km, formatKm(currentKm)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(formatKm(currentKm), MaterialTheme.colorScheme.primary)
            }
            VSpace(12.dp)
            if (milestones.isEmpty()) {
                Text(
                    text = stringResource(R.string.timeline_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                milestones.forEachIndexed { idx, node ->
                    val tint = when (node.state) {
                        TimelineState.DONE -> statusColors.ok
                        TimelineState.DUE_NOW -> statusColors.due
                        TimelineState.DUE_SOON -> statusColors.soon
                        TimelineState.UPCOMING -> MaterialTheme.colorScheme.outline
                    }
                    val icon = when (node.state) {
                        TimelineState.DONE -> Icons.Filled.Check
                        TimelineState.DUE_NOW -> Icons.Filled.PriorityHigh
                        TimelineState.DUE_SOON -> Icons.Filled.Schedule
                        TimelineState.UPCOMING -> Icons.Filled.Build
                    }
                    val stateLabel = when (node.state) {
                        TimelineState.DONE -> stringResource(R.string.timeline_state_done)
                        TimelineState.DUE_NOW -> stringResource(R.string.timeline_state_due)
                        TimelineState.DUE_SOON -> stringResource(R.string.timeline_state_soon)
                        TimelineState.UPCOMING -> stringResource(R.string.timeline_state_upcoming)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        // Timeline rail + node dot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(32.dp).fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(tint.copy(alpha = 0.16f))
                                    .border(1.5.dp, tint, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                            }
                            if (idx < milestones.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(MaterialTheme.colorScheme.outlineVariant)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = if (idx < milestones.lastIndex) 16.dp else 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatKm(node.km),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                StatusPill(stateLabel, tint)
                            }
                            VSpace(6.dp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                node.tasks.forEach { task ->
                                    Surface(
                                        onClick = { onOpenTask(task.id) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    ) {
                                        Text(
                                            text = task.localName(),
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Quick links to dedicated Engine Oil and Transmission (CVT & gear oil) care guides. */
@Composable
fun CareGuidesShortcuts(
    isElectric: Boolean,
    onOpenEngineOilGuide: () -> Unit,
    onOpenTransmissionGuide: () -> Unit
) {
    if (isElectric) return
    VSpace(4.dp)
    NavRow(
        icon = Icons.Filled.WaterDrop,
        title = stringResource(R.string.care_oil_guide_title),
        subtitle = stringResource(R.string.care_oil_guide_sub),
        onClick = onOpenEngineOilGuide
    )
    NavRow(
        icon = Icons.Filled.OilBarrel,
        title = stringResource(R.string.care_cvt_guide_title),
        subtitle = stringResource(R.string.care_cvt_guide_sub),
        onClick = onOpenTransmissionGuide
    )
}
