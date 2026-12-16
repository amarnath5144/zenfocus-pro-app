package com.zenfocus.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.ForestSurfaceHigh
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanctuaryAppearanceSheet(
    selectedTheme: SanataniThemeMode,
    dimness: Float,
    hasCustomImage: Boolean,
    onSelectTheme: (SanataniThemeMode) -> Unit,
    onPickCustomImage: () -> Unit,
    onDimnessChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ForestSurfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Sanctuary Atmosphere",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Choose a Sanatani theme or personal gallery backdrop with lightweight dimness control.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            SanataniThemeMode.entries.forEach { mode ->
                val isSelected = selectedTheme == mode
                val icon = when (mode) {
                    SanataniThemeMode.SACRED_OM -> Icons.Outlined.AutoAwesome
                    SanataniThemeMode.BAJRANGBALI -> Icons.Outlined.Landscape
                    SanataniThemeMode.CUSTOM_GALLERY -> Icons.Outlined.PhotoLibrary
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_option_${mode.id}")
                        .clickable {
                            if (mode == SanataniThemeMode.CUSTOM_GALLERY && !hasCustomImage) {
                                onPickCustomImage()
                            } else {
                                onSelectTheme(mode)
                            }
                        },
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) ForestSurfaceHigh else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) SaffronGold else OutlineForest
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = mode.title,
                            tint = if (isSelected) SaffronGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (mode == SanataniThemeMode.CUSTOM_GALLERY && !hasCustomImage) {
                                    "Tap to pick an image from your gallery"
                                } else {
                                    mode.subtitle
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Selected",
                                tint = SaffronGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onPickCustomImage,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_gallery_image_button"),
                border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = "Choose from Gallery",
                    tint = SaffronGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasCustomImage) "Change Gallery Image" else "Choose Image from Gallery",
                    color = SaffronGold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Background Dimness",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${(dimness * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = SaffronGold
                )
            }

            Slider(
                value = dimness,
                onValueChange = onDimnessChange,
                valueRange = 0.15f..0.88f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("background_dimness_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = SaffronGold,
                    activeTrackColor = SaffronGold,
                    inactiveTrackColor = OutlineForest
                )
            )
        }
    }
}
