package com.nexusliquid.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.service.DynamicIslandService
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.FloatingLiquidNavBar
import com.nexusliquid.app.ui.components.FloatingNavItem
import com.nexusliquid.app.ui.components.LiquidGlassBackground
import com.nexusliquid.app.ui.dashboard.DashboardScreen
import com.nexusliquid.app.ui.screens.AboutScreen
import com.nexusliquid.app.ui.screens.AppearanceScreen
import com.nexusliquid.app.ui.screens.IslandCustomizerScreen
import com.nexusliquid.app.ui.screens.LiveActivitiesScreen
import com.nexusliquid.app.ui.screens.MusicPlayerScreen
import com.nexusliquid.app.ui.screens.NotificationSettingsScreen
import com.nexusliquid.app.ui.screens.PermissionsScreen
import com.nexusliquid.app.ui.screens.PrivacyScreen
import com.nexusliquid.app.ui.screens.SettingsHubScreen
import com.nexusliquid.app.ui.theme.NexusLiquidTheme
import kotlinx.coroutines.launch

enum class AppRoute {
    HOME,
    ISLAND,
    NOTIFICATIONS,
    APPEARANCE,
    SETTINGS,
    MUSIC_PLAYER,
    LIVE_ACTIVITIES,
    PRIVACY,
    PERMISSIONS,
    ABOUT
}

private val PRIMARY_NAV_ITEMS = listOf(
    FloatingNavItem(AppRoute.HOME.name, "Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
    FloatingNavItem(AppRoute.ISLAND.name, "Island", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    FloatingNavItem(AppRoute.NOTIFICATIONS.name, "Notifikasi", Icons.Outlined.Notifications, Icons.Rounded.Notifications),
    FloatingNavItem(AppRoute.APPEARANCE.name, "Tampilan", Icons.Outlined.Palette, Icons.Rounded.Palette),
    FloatingNavItem(AppRoute.SETTINGS.name, "Pengaturan", Icons.Outlined.Tune, Icons.Rounded.Tune)
)

class MainActivity : ComponentActivity() {

    private lateinit var settingsManager: SettingsManager
    private lateinit var mediaSessionManager: MediaSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsManager = SettingsManager(applicationContext)
        mediaSessionManager = MediaSessionManager(applicationContext)
        mediaSessionManager.startListening()

        setContent {
            val settings by settingsManager.settingsFlow.collectAsState(
                initial = com.nexusliquid.app.model.IslandSettings()
            )
            val scope = rememberCoroutineScope()
            var currentRoute by remember { mutableStateOf(AppRoute.HOME) }
            var permissionSnapshot by remember {
                mutableStateOf(PermissionManager.snapshot(applicationContext))
            }

            val notificationPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                permissionSnapshot = PermissionManager.snapshot(applicationContext)
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        permissionSnapshot = PermissionManager.snapshot(applicationContext)
                        mediaSessionManager.refresh()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val activeNavTabId = when (currentRoute) {
                AppRoute.HOME, AppRoute.MUSIC_PLAYER, AppRoute.LIVE_ACTIVITIES -> AppRoute.HOME.name
                AppRoute.ISLAND -> AppRoute.ISLAND.name
                AppRoute.NOTIFICATIONS -> AppRoute.NOTIFICATIONS.name
                AppRoute.APPEARANCE -> AppRoute.APPEARANCE.name
                AppRoute.SETTINGS, AppRoute.PRIVACY, AppRoute.PERMISSIONS, AppRoute.ABOUT -> AppRoute.SETTINGS.name
            }

            NexusLiquidTheme(settings = settings) {
                LiquidGlassBackground(
                    settings = settings,
                    modifier = Modifier.fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(150, easing = FastOutSlowInEasing))
                        },
                        label = "routeTransition"
                    ) { route ->
                        when (route) {
                            AppRoute.HOME -> DashboardScreen(
                                settings = settings,
                                permissionSnapshot = permissionSnapshot,
                                mediaSessionManager = mediaSessionManager,
                                onToggleService = { enabled ->
                                    if (enabled && !permissionSnapshot.overlayGranted) {
                                        currentRoute = AppRoute.PERMISSIONS
                                    } else {
                                        scope.launch {
                                            settingsManager.update { it.copy(isServiceEnabled = enabled) }
                                            if (enabled) {
                                                DynamicIslandService.start(applicationContext)
                                            } else {
                                                DynamicIslandService.stop(applicationContext)
                                            }
                                        }
                                    }
                                },
                                onNavigate = { currentRoute = it }
                            )

                            AppRoute.ISLAND -> IslandCustomizerScreen(
                                settings = settings,
                                settingsManager = settingsManager
                            )

                            AppRoute.NOTIFICATIONS -> NotificationSettingsScreen(
                                settings = settings,
                                settingsManager = settingsManager,
                                permissionSnapshot = permissionSnapshot
                            )

                            AppRoute.APPEARANCE -> AppearanceScreen(
                                settings = settings,
                                settingsManager = settingsManager
                            )

                            AppRoute.SETTINGS -> SettingsHubScreen(
                                settings = settings,
                                settingsManager = settingsManager,
                                permissionSnapshot = permissionSnapshot,
                                onNavigate = { currentRoute = it }
                            )

                            AppRoute.MUSIC_PLAYER -> MusicPlayerScreen(
                                mediaSessionManager = mediaSessionManager,
                                onBack = { currentRoute = AppRoute.HOME }
                            )

                            AppRoute.LIVE_ACTIVITIES -> LiveActivitiesScreen(
                                onBack = { currentRoute = AppRoute.HOME }
                            )

                            AppRoute.PRIVACY -> PrivacyScreen(
                                settings = settings,
                                settingsManager = settingsManager,
                                onBack = { currentRoute = AppRoute.SETTINGS }
                            )

                            AppRoute.PERMISSIONS -> PermissionsScreen(
                                permissionSnapshot = permissionSnapshot,
                                onRequestPostNotifications = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onBack = { currentRoute = AppRoute.SETTINGS }
                            )

                            AppRoute.ABOUT -> AboutScreen(
                                onBack = { currentRoute = AppRoute.SETTINGS }
                            )
                        }
                    }

                    FloatingLiquidNavBar(
                        items = PRIMARY_NAV_ITEMS,
                        selectedId = activeNavTabId,
                        onSelect = { id -> currentRoute = AppRoute.valueOf(id) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        mediaSessionManager.stopListening()
        super.onDestroy()
    }
}
