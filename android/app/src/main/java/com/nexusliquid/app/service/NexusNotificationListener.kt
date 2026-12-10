package com.nexusliquid.app.service

import android.app.Notification
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationActionItem
import com.nexusliquid.app.model.NotificationItem
import com.nexusliquid.app.model.NotificationPriorityFilter
import com.nexusliquid.app.settings.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Non-destructive NotificationListenerService.
 * Never removes notifications automatically on arrival; original notifications remain
 * intact in Samsung's Notification Panel. Notifications are only removed if the user
 * explicitly taps Clear/Dismiss inside the Liquid Glass Notification Center.
 */
class NexusNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settingsManager: SettingsManager
    private val recentSignatures = LinkedHashMap<String, Long>(32, 0.75f, true)

    override fun onCreate() {
        super.onCreate()
        settingsManager = SettingsManager(applicationContext)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        LiveActivityManager.bindNotificationCallbacks(
            onDismissSingle = { key ->
                runCatching { cancelNotification(key) }
            },
            onClearAll = { keys ->
                keys.forEach { key -> runCatching { cancelNotification(key) } }
            }
        )

        scope.launch {
            val settings = settingsManager.settingsFlow.first()
            runCatching {
                activeNotifications?.forEach { sbn ->
                    if (inspectSystemRecording(sbn, isRemoved = false)) return@forEach
                    val item = parseNotificationItem(sbn, settings) ?: return@forEach
                    LiveActivityManager.upsertNotificationInCenter(item)
                }
            }
        }
    }

    override fun onListenerDisconnected() {
        LiveActivityManager.unbindNotificationCallbacks()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName == packageName) return

        // Detect Samsung One UI or Android SystemUI Screen Recording live activity
        if (inspectSystemRecording(sbn, isRemoved = false)) {
            return
        }

        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if (notification.category == Notification.CATEGORY_TRANSPORT) return

        scope.launch {
            val settings = settingsManager.settingsFlow.first()
            if (!settings.isServiceEnabled) return@launch

            val item = parseNotificationItem(sbn, settings) ?: return@launch

            // Deduplicate rapid double-posts from WhatsApp / Telegram / One UI
            val signature = "${sbn.packageName}|${item.senderName}|${item.messageBody}"
            val now = System.currentTimeMillis()
            val lastSeen = recentSignatures[signature]
            if (lastSeen != null && (now - lastSeen) < 1800L) {
                LiveActivityManager.upsertNotificationInCenter(item)
                return@launch
            }
            recentSignatures[signature] = now
            if (recentSignatures.size > 40) {
                val oldestKey = recentSignatures.keys.firstOrNull()
                if (oldestKey != null) recentSignatures.remove(oldestKey)
            }

            // Show Liquid Glass Pop-up & store in Liquid Glass Notification Center
            // NEVER auto-dismiss original notification from Samsung panel!
            val showPopup = settings.showNotificationPreview &&
                settings.enabledAppPackages.contains(sbn.packageName) &&
                passesPriorityFilter(item.importance, settings.priorityFilter)

            LiveActivityManager.postNotification(
                item = item,
                autoDismissSeconds = settings.notificationDurationSec,
                showPopup = showPopup
            )
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        if (inspectSystemRecording(sbn, isRemoved = true)) return
        // Mirror removal when user clears a notification from Samsung's native panel
        LiveActivityManager.removeNotificationByKey(sbn.key)
    }

    private fun parseNotificationItem(
        sbn: StatusBarNotification,
        settings: IslandSettings
    ): NotificationItem? {
        val notification = sbn.notification ?: return null
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return null
        if (notification.category == Notification.CATEGORY_TRANSPORT) return null

        val importance = resolveImportance(sbn)
        val extras = notification.extras
        val conversationTitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            extras?.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
        } else {
            null
        }
        val title = conversationTitle
            ?: extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: resolveAppName(sbn.packageName)

        val rawBody = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: ""

        if (title.isBlank() && rawBody.isBlank()) return null

        val body = if (settings.hideNotificationContent) {
            "Notification preview hidden"
        } else {
            rawBody.ifBlank { "Tap to open" }
        }

        val appIconBitmap = loadAppIconBitmap(sbn.packageName)
        val avatarBitmap = if (settings.hideNotificationContent) null else extractSenderAvatar(notification)

        val actions = notification.actions
            ?.take(2)
            ?.mapNotNull { action ->
                val actionTitle = action.title?.toString()?.trim()
                if (actionTitle.isNullOrBlank()) null
                else NotificationActionItem(actionTitle, action.actionIntent)
            }
            ?: emptyList()

        return NotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = resolveAppName(sbn.packageName),
            senderName = if (settings.hideNotificationContent) resolveAppName(sbn.packageName) else title,
            messageBody = body,
            timestampMs = sbn.postTime,
            accentColorHex = resolveAppAccentColor(sbn.packageName),
            appIconBitmap = appIconBitmap,
            senderAvatarBitmap = avatarBitmap,
            contentIntent = notification.contentIntent,
            actions = actions,
            importance = importance,
            isClearable = sbn.isClearable,
            isSensitive = settings.hideNotificationContent
        )
    }

    private fun inspectSystemRecording(sbn: StatusBarNotification, isRemoved: Boolean): Boolean {
        val pkg = sbn.packageName
        val isSamsungRecorder = pkg == "com.samsung.android.app.screenrecorder" ||
            pkg == "com.sec.android.app.screenrecorder"
        val isSystemUiRecorder = pkg == "com.android.systemui" &&
            (sbn.tag?.contains("record", ignoreCase = true) == true ||
                sbn.notification.extras.getCharSequence(Notification.EXTRA_TITLE)
                    ?.toString()?.contains("record", ignoreCase = true) == true)

        if (!isSamsungRecorder && !isSystemUiRecorder) return false

        if (isRemoved) {
            LiveActivityManager.updateScreenRecording(isRecording = false)
        } else {
            val stopAction = sbn.notification.actions?.firstOrNull { action ->
                action.title?.toString()?.contains("stop", ignoreCase = true) == true ||
                    action.title?.toString()?.contains("berhenti", ignoreCase = true) == true
            }
            LiveActivityManager.updateScreenRecording(
                isRecording = true,
                canStop = stopAction?.actionIntent != null,
                stopIntent = stopAction?.actionIntent
            )
        }
        return true
    }

    private fun resolveImportance(sbn: StatusBarNotification): Int {
        val ranking = Ranking()
        val found = currentRanking?.getRanking(sbn.key, ranking) ?: false
        return if (found) ranking.importance else 3
    }

    private fun passesPriorityFilter(importance: Int, filter: NotificationPriorityFilter): Boolean {
        return when (filter) {
            NotificationPriorityFilter.ALL -> true
            NotificationPriorityFilter.HIGH_AND_DEFAULT -> importance >= 3
            NotificationPriorityFilter.IMPORTANT_ONLY -> importance >= 4
        }
    }

    private fun resolveAppName(packageName: String): String {
        return runCatching {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }

    private fun loadAppIconBitmap(packageName: String): Bitmap? {
        return runCatching {
            drawableToBitmap(packageManager.getApplicationIcon(packageName), 96)
        }.getOrNull()
    }

    private fun extractSenderAvatar(notification: Notification): Bitmap? {
        return runCatching {
            val largeIcon: Icon? = notification.getLargeIcon()
            val drawable = largeIcon?.loadDrawable(this) ?: return null
            drawableToBitmap(drawable, 128)
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun resolveAppAccentColor(packageName: String): Long {
        return when (packageName) {
            "com.whatsapp", "com.whatsapp.w4b" -> 0xFF25D366L
            "com.instagram.android" -> 0xFFE1306CL
            "org.telegram.messenger" -> 0xFF229ED9L
            "com.facebook.katana" -> 0xFF1877F2L
            "com.facebook.orca" -> 0xFF00B2FFL
            "com.zhiliaoapp.musically", "com.ss.android.ugc.trill" -> 0xFFFF0050L
            "com.google.android.gm" -> 0xFFEA4335L
            else -> 0xFF38BDF8L
        }
    }

    override fun onDestroy() {
        LiveActivityManager.unbindNotificationCallbacks()
        scope.cancel()
        super.onDestroy()
    }
}
