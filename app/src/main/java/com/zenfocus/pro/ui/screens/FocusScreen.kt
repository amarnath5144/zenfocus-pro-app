package com.zenfocus.pro.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.service.LiveFocusState
import com.zenfocus.pro.ui.components.BonsaiCanvas
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.ForestSurfaceHigh
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.WarmAmber

private val FocusDurations = listOf(15, 25, 45, 60)

@Composable
fun FocusScreen(
    liveState: LiveFocusState,
    selectedDurationMinutes: Int,
    selectedSound: AmbientSound,
    isSoundEnabled: Boolean,
    selectedTheme: SanataniThemeMode,
    blockedAppsCount: Int,
    onSelectDuration: (Int) -> Unit,
    onStartSession: () -> Unit,
    onToggleSoundEnabled: (Boolean) -> Unit,
    onOpenAppearanceSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = liveState.isActive
    val totalSeconds = (if (isActive) liveState.durationMinutes else selectedDurationMinutes) * 60
    val displaySeconds = if (isActive) liveState.remainingSeconds else selectedDurationMinutes * 60
    val progress = if (isActive && totalSeconds > 0) {
        (displaySeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Bar: Brand + Quick Theme Trigger (hidden during active session for pure focus)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ZenFocus Pro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SacredCream
                )
                Text(
                    text = if (isActive) "Sankalpa in Progress" else "Stillness & Sacred Focus",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSage
                )
            }

            if (!isActive) {
                Surface(
                    onClick = onOpenAppearanceSheet,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_appearance_button"),
                    shape = CircleShape,
                    color = ForestSurfaceContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineForest)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "Customize Sanctuary Theme",
                            tint = SaffronGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedTheme.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = SacredCream
                        )
                    }
                }
            }
        }

        // Main Stage: Central Focus Ring + Sliding Bonsai Animation
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            contentAlignment = Alignment.Center
        ) {
            val compactHeight = maxHeight < 460.dp
            val ringSize = if (compactHeight) 204.dp else 238.dp
            val ringTopBias = if (compactHeight) (-36).dp else (-52).dp
            val bonsaiSettledOffset = if (compactHeight) 118.dp else 148.dp
            val bonsaiIdleOffset = ringTopBias - 14.dp

            val bonsaiOffsetY by animateDpAsState(
                targetValue = if (isActive) bonsaiSettledOffset else bonsaiIdleOffset,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                label = "bonsai_slide_y"
            )
            val bonsaiScale by animateFloatAsState(
                targetValue = if (isActive) 1.04f else 0.86f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                label = "bonsai_scale"
            )

            // Central Focus Ring
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .offset(y = ringTopBias)
                    .size(ringSize)
                    .clip(CircleShape)
                    .testTag("focus_circle_button")
                    .clickable(
                        enabled = !isActive,
                        interactionSource = interactionSource,
                        indication = ripple(color = SaffronGold),
                        onClick = onStartSession
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.dp.toPx()
                    val diameter = size.minDimension - strokePx * 2f
                    val topLeft = Offset(strokePx, strokePx)
                    val arcSize = Size(diameter, diameter)

                    // Subtle dark backing circle for crisp contrast
                    drawCircle(
                        color = ForestSurfaceContainer.copy(alpha = 0.52f),
                        radius = diameter / 2f
                    )

                    // Track ring
                    drawArc(
                        color = OutlineForest.copy(alpha = 0.7f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )

                    // Golden progress arc
                    drawArc(
                        color = SaffronGold,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                // Active Countdown Timer inside circle (fades in as Bonsai slides downward)
                androidx.compose.animation.AnimatedVisibility(
                    visible = isActive,
                    enter = fadeIn(animationSpec = tween(550, delayMillis = 200)),
                    exit = fadeOut(animationSpec = tween(250))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = formatTimer(displaySeconds),
                            style = MaterialTheme.typography.displayLarge,
                            color = SacredCream,
                            modifier = Modifier.testTag("active_countdown_text")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "STAY ANCHORED",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                            color = WarmAmber
                        )
                    }
                }

                // Idle duration cue tucked near the lower arc inside the circle below the Bonsai
                androidx.compose.animation.AnimatedVisibility(
                    visible = !isActive,
                    enter = fadeIn(animationSpec = tween(350)),
                    exit = fadeOut(animationSpec = tween(220))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "${selectedDurationMinutes}:00",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MaterialTheme.typography.displayLarge.fontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = WarmAmber
                        )
                        Text(
                            text = "TAP TO BEGIN",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                            color = MutedSage
                        )
                    }
                }
            }

            // Bonsai Tree: Starts inside the circle and slides smoothly downward when session starts
            BonsaiCanvas(
                accentGlow = isActive,
                modifier = Modifier
                    .offset(y = bonsaiOffsetY)
                    .scale(bonsaiScale)
                    .size(if (compactHeight) 118.dp else 138.dp)
                    .testTag("bonsai_tree_view")
            )
        }

        // Bottom Area: Duration Selector Chips before start, or calm non-interactive status during session
        if (!isActive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    FocusDurations.forEach { minutes ->
                        val selected = selectedDurationMinutes == minutes
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectDuration(minutes) },
                            label = {
                                Text(
                                    text = "${minutes}m",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("duration_chip_$minutes"),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ForestSurfaceContainer.copy(alpha = 0.85f),
                                labelColor = MutedSage,
                                selectedContainerColor = SaffronGold,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = OutlineForest,
                                selectedBorderColor = SaffronGold
                            )
                        )
                    }
                }

                // Subtle summary bar showing selected sound & shielded apps
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ForestSurfaceContainer.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, OutlineForest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSoundEnabled) {
                                    Icons.AutoMirrored.Outlined.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Outlined.VolumeOff
                                },
                                contentDescription = "Sound Status",
                                tint = SaffronGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSoundEnabled) selectedSound.title else "Silent Session",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SacredCream
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = "Shielded Apps",
                                tint = MutedSage,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$blockedAppsCount shielded",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                    }
                }
            }
        } else {
            // Active Session: NO Off, Stop, or Cancel button — strictly calm ambient & shield status
            Surface(
                shape = MaterialTheme.shapes.large,
                color = ForestSurfaceHigh.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, OutlineForest),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSoundEnabled) selectedSound.title else "Silent Focus",
                            style = MaterialTheme.typography.labelLarge,
                            color = SacredCream
                        )
                        Text(
                            text = "${liveState.blockedPackages.size} apps guarded • ${liveState.blocksTriggered} redirected",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                    }
                    IconButton(
                        onClick = { onToggleSoundEnabled(!isSoundEnabled) },
                        modifier = Modifier.testTag("active_sound_mute_toggle")
                    ) {
                        Icon(
                            imageVector = if (isSoundEnabled) {
                                Icons.AutoMirrored.Outlined.VolumeUp
                            } else {
                                Icons.AutoMirrored.Outlined.VolumeOff
                            },
                            contentDescription = if (isSoundEnabled) "Mute ambient sound" else "Unmute ambient sound",
                            tint = SaffronGold
                        )
                    }
                }
            }
        }
    }
}

fun formatTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format("%02d:%02d", mins, secs)
}
