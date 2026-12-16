package com.zenfocus.pro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.model.AmbientSound
import com.zenfocus.pro.service.LiveFocusState
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.ForestSurfaceHigh
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.WarmAmber
import kotlin.math.roundToInt

@Composable
fun SoundsScreen(
    selectedSound: AmbientSound,
    isSoundEnabled: Boolean,
    soundVolume: Float,
    liveState: LiveFocusState,
    onSelectSound: (AmbientSound) -> Unit,
    onToggleSoundEnabled: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTogglePreview: (AmbientSound) -> Unit,
    modifier: Modifier = Modifier
) {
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
                        text = "Sacred Soundscapes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SacredCream
                    )
                    Text(
                        text = "Offline synthesized resonance played reliably in foreground service",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage
                    )
                }
            }

            item {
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                                    contentDescription = null,
                                    tint = SaffronGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Play Sound During Focus",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SacredCream
                                    )
                                    Text(
                                        text = "Keeps chanting steady even when screen is off",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSage
                                    )
                                }
                            }
                            Switch(
                                checked = isSoundEnabled,
                                onCheckedChange = onToggleSoundEnabled,
                                modifier = Modifier.testTag("sound_enabled_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = SaffronGold
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Master Volume",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedSage
                            )
                            Text(
                                text = "${(soundVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronGold
                            )
                        }

                        Slider(
                            value = soundVolume,
                            onValueChange = onVolumeChange,
                            valueRange = 0.05f..1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sound_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = SaffronGold,
                                activeTrackColor = SaffronGold,
                                inactiveTrackColor = OutlineForest
                            )
                        )
                    }
                }
            }

            items(AmbientSound.entries, key = { it.id }) { sound ->
                val isSelected = selectedSound == sound
                val isPreviewingThis = liveState.isPreviewPlaying && liveState.activeSound == sound
                val isPlayingInSession = liveState.isActive && liveState.isSoundPlaying && liveState.activeSound == sound

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) {
                        ForestSurfaceHigh.copy(alpha = 0.92f)
                    } else {
                        ForestSurfaceContainer.copy(alpha = 0.78f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) SaffronGold else OutlineForest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sound_card_${sound.id}")
                        .clickable { onSelectSound(sound) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GraphicEq,
                            contentDescription = null,
                            tint = if (isSelected) SaffronGold else MutedSage,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = sound.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SacredCream
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (sound == AmbientSound.OM_CHANTING) {
                                        SaffronGold.copy(alpha = 0.2f)
                                    } else {
                                        OutlineForest.copy(alpha = 0.55f)
                                    }
                                ) {
                                    Text(
                                        text = sound.badge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (sound == AmbientSound.OM_CHANTING) WarmAmber else MutedSage,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = sound.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }

                        if (!liveState.isActive) {
                            IconButton(
                                onClick = { onTogglePreview(sound) },
                                modifier = Modifier.testTag("preview_sound_${sound.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPreviewingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPreviewingThis) "Pause preview" else "Preview ${sound.title}",
                                    tint = SaffronGold
                                )
                            }
                        } else if (isPlayingInSession) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Currently Playing",
                                tint = SaffronGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
