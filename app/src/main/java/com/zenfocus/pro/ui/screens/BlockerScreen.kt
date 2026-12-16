package com.zenfocus.pro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenfocus.pro.data.model.InstalledAppInfo
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.ForestSurfaceHigh
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.OutlineForest
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream

@Composable
fun BlockerScreen(
    installedApps: List<InstalledAppInfo>,
    blockedPackages: Set<String>,
    isLoadingApps: Boolean,
    accessibilityEnabled: Boolean,
    isSessionActive: Boolean,
    onToggleAppBlocked: (String, Boolean) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenGuardTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, searchQuery, blockedPackages) {
        val query = searchQuery.trim()
        val base = if (query.isEmpty()) {
            installedApps
        } else {
            installedApps.filter {
                it.appName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
        base.sortedWith(
            compareByDescending<InstalledAppInfo> { blockedPackages.contains(it.packageName) }
                .thenBy { it.appName.lowercase() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "App Blocker",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SacredCream
                    )
                    Text(
                        text = "${blockedPackages.size} distracting apps guarded",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSage
                    )
                }
                IconButton(
                    onClick = onRefreshApps,
                    modifier = Modifier.testTag("refresh_apps_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh installed apps",
                        tint = SaffronGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!accessibilityEnabled) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ForestSurfaceHigh.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Enable Accessibility Service in Guard so selected apps redirect during focus.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SacredCream
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onOpenGuardTab,
                            border = BorderStroke(1.dp, SaffronGold),
                            modifier = Modifier.testTag("blocker_open_guard_button")
                        ) {
                            Text("Guard", color = SaffronGold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (isSessionActive) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ForestSurfaceContainer.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, OutlineForest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = SaffronGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Unblocking is locked while your focus session is active.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSage
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search installed apps...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search apps",
                        tint = MutedSage
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronGold,
                    unfocusedBorderColor = OutlineForest,
                    focusedContainerColor = ForestSurfaceContainer.copy(alpha = 0.85f),
                    unfocusedContainerColor = ForestSurfaceContainer.copy(alpha = 0.72f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("blocker_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoadingApps) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SaffronGold)
                }
            } else if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "No launchable third-party apps found."
                        } else {
                            "No apps match \"$searchQuery\""
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedSage
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isBlocked = blockedPackages.contains(app.packageName)
                        val canChange = !(isSessionActive && isBlocked)
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (isBlocked) {
                                ForestSurfaceHigh.copy(alpha = 0.88f)
                            } else {
                                ForestSurfaceContainer.copy(alpha = 0.78f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isBlocked) SaffronGold.copy(alpha = 0.55f) else OutlineForest
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SacredCream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSage,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = isBlocked,
                                    enabled = canChange,
                                    onCheckedChange = { checked ->
                                        onToggleAppBlocked(app.packageName, checked)
                                    },
                                    modifier = Modifier.testTag("blocker_switch_${app.packageName}"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                        checkedTrackColor = SaffronGold,
                                        uncheckedThumbColor = MutedSage,
                                        uncheckedTrackColor = ForestSurfaceContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
