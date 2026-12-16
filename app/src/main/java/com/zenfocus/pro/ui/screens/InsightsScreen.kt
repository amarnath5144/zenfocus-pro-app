package com.zenfocus.pro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.ui.DailyFocusPoint
import com.zenfocus.pro.ui.InsightsUiState
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.LeafEmerald
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.WarmAmber
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun InsightsScreen(
    insights: InsightsUiState,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d • h:mm a")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Focus Insights",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SacredCream
                    )
                    Text(
                        text = "Your discipline & stillness milestones stored privately on-device",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        icon = Icons.Outlined.Timer,
                        value = "${insights.totalMinutes}m",
                        label = "Total Focus",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Outlined.SelfImprovement,
                        value = "${insights.totalSessions}",
                        label = "Sessions",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        icon = Icons.Outlined.LocalFireDepartment,
                        value = "${insights.currentStreakDays}d",
                        label = "Daily Streak",
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Outlined.Shield,
                        value = "${insights.totalBlocksPrevented}",
                        label = "Shielded",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                WeeklyFocusChartCard(points = insights.last7Days)
            }

            item {
                Text(
                    text = "Recent Sessions",
                    style = MaterialTheme.typography.titleLarge,
                    color = SacredCream,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (insights.recentSessions.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = ForestSurfaceContainer.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, OutlineForest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoGraph,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Begin your first Sankalpa",
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredCream
                            )
                            Text(
                                text = "Tap the central Bonsai ring on the Focus tab to start building your calm focus record.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                    }
                }
            } else {
                items(insights.recentSessions, key = { it.id }) { session ->
                    val timeLabel = Instant.ofEpochMilli(session.completedAtMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(dateFormatter)
                    val soundTitle = AmbientSound.fromId(session.soundId).title

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = ForestSurfaceContainer.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, OutlineForest),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${session.durationMinutes} min Deep Focus",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SacredCream
                                )
                                Text(
                                    text = "$timeLabel • $soundTitle",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage
                                )
                            }
                            if (session.blocksTriggered > 0) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = LeafEmerald.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "${session.blocksTriggered} blocked",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = LeafEmerald,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = ForestSurfaceContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, OutlineForest),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SaffronGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmAmber
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSage
                )
            }
        }
    }
}

@Composable
private fun WeeklyFocusChartCard(
    points: List<DailyFocusPoint>
) {
    val maxMinutes = (points.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = ForestSurfaceContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, OutlineForest),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last 7 Days",
                    style = MaterialTheme.typography.titleMedium,
                    color = SacredCream
                )
                Text(
                    text = "${points.sumOf { it.minutes }} min",
                    style = MaterialTheme.typography.labelLarge,
                    color = SaffronGold
                )
            }

            if (points.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val slotWidth = size.width / points.size
                    val barWidth = (slotWidth * 0.42f).coerceAtMost(24.dp.toPx())
                    val maxBarH = size.height - 8.dp.toPx()

                    points.forEachIndexed { index, point ->
                        val fraction = (point.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                        val barHeight = (maxBarH * fraction).coerceAtLeast(6.dp.toPx())
                        val x = slotWidth * index + (slotWidth - barWidth) / 2f
                        val y = size.height - barHeight

                        drawRoundRect(
                            color = if (point.minutes > 0) SaffronGold else OutlineForest.copy(alpha = 0.7f),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    points.forEach { point ->
                        Text(
                            text = point.dayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSage
                        )
                    }
                }
            }
        }
    }
}
