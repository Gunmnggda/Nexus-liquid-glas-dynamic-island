package com.nexusliquid.app.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.settings.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class OverlayManager(
    private val context: Context,
    private val settingsManager: SettingsManager,
    private val mediaSessionManager: MediaSessionManager
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var composeView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private val isExpandedFlow = MutableStateFlow(false)

    private val layoutParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        },
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    fun attach() {
        if (composeView != null) return

        val owner = OverlayLifecycleOwner()
        owner.performRestore()
        owner.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        owner.handleLifecycleEvent(Lifecycle.Event.ON_START)
        owner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        lifecycleOwner = owner

        val view = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val settings by settingsManager.settingsFlow.collectAsState(initial = IslandSettings())
                val activeStack by LiveActivityManager.activeStack.collectAsState()
                val activeMode by LiveActivityManager.activeMode.collectAsState()
                val stackedBack by LiveActivityManager.stackedBackModes.collectAsState()
                val notificationHistory by LiveActivityManager.notificationHistory.collectAsState()
                val isCenterOpen by LiveActivityManager.isNotificationCenterOpen.collectAsState()
                val autoPopupVisible by LiveActivityManager.autoPopupVisible.collectAsState()
                val userExpanded by isExpandedFlow.collectAsState()

                val effectiveExpanded = userExpanded || (
                    autoPopupVisible && (
                        activeMode is com.nexusliquid.app.model.ActiveIslandMode.NotificationAlert ||
                            activeMode is com.nexusliquid.app.model.ActiveIslandMode.IncomingCall
                        )
                    )

                LiquidGlassOverlayHost(
                    settings = settings,
                    activeMode = activeMode,
                    activeStack = activeStack,
                    stackedBackModes = stackedBack,
                    notificationHistory = notificationHistory,
                    isExpanded = effectiveExpanded,
                    isNotificationCenterOpen = isCenterOpen,
                    onToggleExpand = {
                        if (autoPopupVisible && !userExpanded) {
                            LiveActivityManager.collapseAutoPopup()
                            isExpandedFlow.value = true
                        } else {
                            LiveActivityManager.collapseAutoPopup()
                            isExpandedFlow.value = !isExpandedFlow.value
                        }
                    },
                    onCollapse = {
                        LiveActivityManager.collapseAutoPopup()
                        isExpandedFlow.value = false
                    },
                    onHidePopupOnly = {
                        isExpandedFlow.value = false
                        LiveActivityManager.dismissCurrentPopupOnly()
                    },
                    onSwapStack = {
                        LiveActivityManager.collapseAutoPopup()
                        LiveActivityManager.swapToNextActivity()
                    },
                    onSelectStackActivity = { key ->
                        LiveActivityManager.collapseAutoPopup()
                        LiveActivityManager.selectActivityByKey(key)
                    },
                    onOpenNotificationCenter = {
                        LiveActivityManager.collapseAutoPopup()
                        isExpandedFlow.value = false
                        LiveActivityManager.openNotificationCenter()
                    },
                    onCloseNotificationCenter = {
                        LiveActivityManager.closeNotificationCenter()
                    },
                    onDismissSingleNotification = { key ->
                        LiveActivityManager.userDismissFromNotificationCenter(key)
                    },
                    onClearAllDismissible = {
                        LiveActivityManager.userClearAllDismissible()
                    },
                    onPlayPause = { mediaSessionManager.togglePlayPause() },
                    onNextTrack = { mediaSessionManager.skipNext() },
                    onPrevTrack = { mediaSessionManager.skipPrevious() },
                    onLaunchMediaApp = {
                        isExpandedFlow.value = false
                        mediaSessionManager.launchPlayerApp()
                    },
                    onToggleTimerPause = { LiveActivityManager.toggleTimerPause() },
                    onStopTimer = {
                        isExpandedFlow.value = false
                        LiveActivityManager.stopTimer()
                    },
                    onToggleStopwatch = {
                        if (LiveActivityManager.stopwatch.value.isRunning) {
                            LiveActivityManager.pauseStopwatch()
                        } else {
                            LiveActivityManager.startOrResumeStopwatch()
                        }
                    },
                    onResetStopwatch = {
                        isExpandedFlow.value = false
                        LiveActivityManager.resetStopwatch()
                    }
                )
            }
        }

        composeView = view
        runCatching { windowManager.addView(view, layoutParams) }

        scope.launch {
            settingsManager.settingsFlow.collectLatest { settings ->
                layoutParams.x = dpToPx(settings.offsetXdp + settings.punchHoleOffsetDp)
                // Kompensasi padding atas 6dp pada Host agar shadow tidak terpotong batas jendela
                layoutParams.y = dpToPx((settings.offsetYdp + settings.statusBarMarginDp - 6f).coerceAtLeast(0f))
                updateWindowSafe()
            }
        }
    }

    fun onConfigurationChanged() {
        isExpandedFlow.value = false
        LiveActivityManager.collapseAutoPopup()
        LiveActivityManager.closeNotificationCenter()
        updateWindowSafe()
    }

    private fun updateWindowSafe() {
        val view = composeView ?: return
        if (view.isAttachedToWindow) {
            runCatching { windowManager.updateViewLayout(view, layoutParams) }
        }
    }

    fun detach() {
        scope.cancel()
        composeView?.let { view ->
            runCatching {
                if (view.isAttachedToWindow) {
                    windowManager.removeViewImmediate(view)
                }
            }
        }
        composeView = null
        lifecycleOwner?.let { owner ->
            owner.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            owner.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            owner.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        lifecycleOwner = null
    }

    private fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        ).roundToInt()
    }

    private class OverlayLifecycleOwner :
        LifecycleOwner,
        ViewModelStoreOwner,
        SavedStateRegistryOwner {

        private val lifecycleRegistry = LifecycleRegistry(this)
        private val store = ViewModelStore()
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val viewModelStore: ViewModelStore get() = store
        override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

        fun performRestore() {
            savedStateController.performRestore(null)
        }

        fun handleLifecycleEvent(event: Lifecycle.Event) {
            lifecycleRegistry.handleLifecycleEvent(event)
        }
    }
}
