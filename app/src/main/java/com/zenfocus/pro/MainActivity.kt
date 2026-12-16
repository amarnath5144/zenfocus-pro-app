package com.zenfocus.pro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenfocus.pro.ui.ZenFocusViewModel
import com.zenfocus.pro.ui.components.SanataniBackground
import com.zenfocus.pro.ui.components.SanctuaryAppearanceSheet
import com.zenfocus.pro.ui.screens.BlockerScreen
import com.zenfocus.pro.ui.screens.FocusScreen
import com.zenfocus.pro.ui.screens.GuardScreen
import com.zenfocus.pro.ui.screens.InsightsScreen
import com.zenfocus.pro.ui.screens.SoundsScreen
import com.zenfocus.pro.ui.theme.ForestSurfaceContainer
import com.zenfocus.pro.ui.theme.MutedSage
import com.zenfocus.pro.ui.theme.ObsidianDeep
import com.zenfocus.pro.ui.theme.SaffronGold
import com.zenfocus.pro.ui.theme.SacredCream
import com.zenfocus.pro.ui.theme.ZenFocusTheme

private enum class ZenDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    FOCUS("focus", "Focus", Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement),
    BLOCKER("blocker", "Blocker", Icons.Filled.Block, Icons.Outlined.Block),
    SOUNDS("sounds", "Sounds", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    GUARD("guard", "Guard", Icons.Filled.Shield, Icons.Outlined.Shield),
    INSIGHTS("insights", "Insights", Icons.Filled.BarChart, Icons.Outlined.BarChart)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZenFocusTheme {
                ZenFocusApp()
            }
        }
    }
}

@Composable
fun ZenFocusApp(
    viewModel: ZenFocusViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ZenDestination.FOCUS.route

    val liveState by viewModel.liveFocusState.collectAsStateWithLifecycle()
    val selectedDuration by viewModel.selectedDurationMinutes.collectAsStateWithLifecycle()
    val selectedSound by viewModel.selectedSound.collectAsStateWithLifecycle()
    val isSoundEnabled by viewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val soundVolume by viewModel.soundVolume.collectAsStateWithLifecycle()
    val selectedTheme by viewModel.selectedThemeMode.collectAsStateWithLifecycle()
    val dimness by viewModel.backgroundDimness.collectAsStateWithLifecycle()
    val customBgPath by viewModel.customBackgroundPath.collectAsStateWithLifecycle()
    val blockedPackages by viewModel.blockedPackages.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val guardStatus by viewModel.guardStatus.collectAsStateWithLifecycle()
    val insightsState by viewModel.insightsState.collectAsStateWithLifecycle()

    var showAppearanceSheet by rememberSaveable { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshGuardStatus()
        viewModel.startFocusSession()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomBackground(uri)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SanataniBackground(
            themeMode = selectedTheme,
            dimness = dimness,
            customImagePath = customBgPath
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                NavigationBar(
                    containerColor = ObsidianDeep.copy(alpha = 0.90f),
                    contentColor = SacredCream,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    ZenDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != dest.route) {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SaffronGold,
                                selectedTextColor = SaffronGold,
                                indicatorColor = ForestSurfaceContainer,
                                unselectedIconColor = MutedSage,
                                unselectedTextColor = MutedSage
                            ),
                            modifier = Modifier.testTag("nav_tab_${dest.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ZenDestination.FOCUS.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(ZenDestination.FOCUS.route) {
                    FocusScreen(
                        liveState = liveState,
                        selectedDurationMinutes = selectedDuration,
                        selectedSound = selectedSound,
                        isSoundEnabled = isSoundEnabled,
                        selectedTheme = selectedTheme,
                        blockedAppsCount = blockedPackages.size,
                        onSelectDuration = viewModel::selectDuration,
                        onStartSession = {
                            viewModel.stopPreviewIfActive()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.startFocusSession()
                            }
                        },
                        onToggleSoundEnabled = viewModel::toggleSoundEnabled,
                        onOpenAppearanceSheet = { showAppearanceSheet = true }
                    )
                }

                composable(ZenDestination.BLOCKER.route) {
                    BlockerScreen(
                        installedApps = installedApps,
                        blockedPackages = blockedPackages,
                        isLoadingApps = isLoadingApps,
                        accessibilityEnabled = guardStatus.accessibilityEnabled,
                        isSessionActive = liveState.isActive,
                        onToggleAppBlocked = viewModel::toggleAppBlocked,
                        onRefreshApps = viewModel::refreshInstalledApps,
                        onOpenGuardTab = {
                            navController.navigate(ZenDestination.GUARD.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(ZenDestination.SOUNDS.route) {
                    SoundsScreen(
                        selectedSound = selectedSound,
                        isSoundEnabled = isSoundEnabled,
                        soundVolume = soundVolume,
                        liveState = liveState,
                        onSelectSound = viewModel::selectSound,
                        onToggleSoundEnabled = viewModel::toggleSoundEnabled,
                        onVolumeChange = viewModel::setSoundVolume,
                        onTogglePreview = viewModel::togglePreviewSound
                    )
                }

                composable(ZenDestination.GUARD.route) {
                    GuardScreen(
                        guardStatus = guardStatus,
                        selectedTheme = selectedTheme,
                        dimness = dimness,
                        onRefreshGuardStatus = viewModel::refreshGuardStatus,
                        onOpenAppearanceSheet = { showAppearanceSheet = true }
                    )
                }

                composable(ZenDestination.INSIGHTS.route) {
                    InsightsScreen(insights = insightsState)
                }
            }
        }

        if (showAppearanceSheet) {
            SanctuaryAppearanceSheet(
                selectedTheme = selectedTheme,
                dimness = dimness,
                hasCustomImage = !customBgPath.isNullOrBlank(),
                onSelectTheme = viewModel::selectThemeMode,
                onPickCustomImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onDimnessChange = viewModel::setBackgroundDimness,
                onDismiss = { showAppearanceSheet = false }
            )
        }
    }
}
