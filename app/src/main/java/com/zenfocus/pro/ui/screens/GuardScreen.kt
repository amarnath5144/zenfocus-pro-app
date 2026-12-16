package com.zenfocus.pro.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.zenfocus.pro.data.model.GuardStatus
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.service.GuardStatusHelper
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.ForestSurfaceHigh
import com.zenfocus.pro.ui.theme.LeafEmerald
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.SoftTerracotta

@Composable
fun GuardScreen(
    guardStatus: GuardStatus,
    selectedTheme: SanataniThemeMode,
    dimness: Float,
    onRefreshGuardStatus: () -> Unit,
    onOpenAppearanceSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        onRefreshGuardStatus()
    }

    val deviceAdminLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onRefreshGuardStatus()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onRefreshGuardStatus()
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
                        text = "Guard & Setup",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SacredCream
                    )
                    Text(
                        text = "Live status and direct shortcuts for Android 13–16, MIUI 14 & HyperOS",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage
                    )
                }
            }

            item {
                GuardItemCard(
                    icon = Icons.Outlined.AccessibilityNew,
                    title = "Accessibility Service",
                    description = "Detects window switches during focus to block selected apps without inspecting screen text.",
                    isEnabled = guardStatus.accessibilityEnabled,
                    enabledLabel = "Active",
                    disabledLabel = "Setup Needed",
                    actionLabel = if (guardStatus.accessibilityEnabled) "Manage" else "Enable",
                    testTag = "guard_accessibility_button",
                    onAction = { GuardStatusHelper.openAccessibilitySettings(context) }
                )
            }

            item {
                GuardItemCard(
                    icon = Icons.Outlined.Layers,
                    title = "Display Over Other Apps",
                    description = "Ensures instant focus shield display on MIUI 14 and HyperOS when redirecting from blocked apps.",
                    isEnabled = guardStatus.overlayEnabled,
                    enabledLabel = "Allowed",
                    disabledLabel = "Optional / Recommended",
                    actionLabel = if (guardStatus.overlayEnabled) "Review" else "Allow",
                    testTag = "guard_overlay_button",
                    onAction = { GuardStatusHelper.openOverlaySettings(context) }
                )
            }

            item {
                GuardItemCard(
                    icon = Icons.Outlined.BatterySaver,
                    title = "Battery & Background Guard",
                    description = "Prevents aggressive system cleanup from stopping your countdown timer or Om chanting.",
                    isEnabled = guardStatus.batteryOptimizationIgnored,
                    enabledLabel = "Unrestricted",
                    disabledLabel = "Restricted",
                    actionLabel = if (guardStatus.batteryOptimizationIgnored) "App Info" else "Unrestrict",
                    testTag = "guard_battery_button",
                    onAction = {
                        if (guardStatus.batteryOptimizationIgnored) {
                            GuardStatusHelper.openAppDetailsSettings(context)
                        } else {
                            GuardStatusHelper.openBatteryOptimizationSettings(context)
                        }
                    }
                )
            }

            item {
                GuardItemCard(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Session Notifications",
                    description = "Keeps the active focus countdown and ambient sound service visible and protected.",
                    isEnabled = guardStatus.notificationsGranted,
                    enabledLabel = "Enabled",
                    disabledLabel = "Off",
                    actionLabel = if (guardStatus.notificationsGranted) "Settings" else "Grant",
                    testTag = "guard_notifications_button",
                    onAction = {
                        if (!guardStatus.notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            GuardStatusHelper.openNotificationSettings(context)
                        }
                    }
                )
            }

            // Optional Device Admin Toggle (Disabled by default)
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ForestSurfaceContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineForest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (guardStatus.deviceAdminEnabled) SaffronGold else MutedSage,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Device Admin (Optional)",
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredCream
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Disabled by default so uninstalling remains easy. Enable only for strict commitment.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSage
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Switch(
                            checked = guardStatus.deviceAdminEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    deviceAdminLauncher.launch(
                                        GuardStatusHelper.buildEnableDeviceAdminIntent(context)
                                    )
                                } else {
                                    GuardStatusHelper.disableDeviceAdmin(context)
                                    onRefreshGuardStatus()
                                }
                            },
                            modifier = Modifier.testTag("guard_device_admin_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = SaffronGold
                            )
                        )
                    }
                }
            }

            // Sanctuary Appearance Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ForestSurfaceHigh.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, OutlineForest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Sanctuary Theme & Backdrop",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SacredCream
                                )
                                Text(
                                    text = "${selectedTheme.title} • ${(dimness * 100).toInt()}% dimness",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSage
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAppearanceSheet,
                            border = BorderStroke(1.dp, SaffronGold),
                            modifier = Modifier.testTag("guard_customize_theme_button")
                        ) {
                            Text("Customize", color = SaffronGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuardItemCard(
    icon: ImageVector,
    title: String,
    description: String,
    isEnabled: Boolean,
    enabledLabel: String,
    disabledLabel: String,
    actionLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = ForestSurfaceContainer.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isEnabled) LeafEmerald.copy(alpha = 0.55f) else OutlineForest
        ),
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isEnabled) LeafEmerald else SaffronGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredCream
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isEnabled) {
                        LeafEmerald.copy(alpha = 0.2f)
                    } else {
                        SoftTerracotta.copy(alpha = 0.18f)
                    }
                ) {
                    Text(
                        text = if (isEnabled) enabledLabel else disabledLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isEnabled) LeafEmerald else SaffronGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSage
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onAction,
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronGold),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
