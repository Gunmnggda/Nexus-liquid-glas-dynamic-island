package com.nexusliquid.app.service

import android.app.Notification
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.LruCache
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.DownloadProgressState
import com.nexusliquid.app.model.IncomingCallState
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationActionItem
import com.nexusliquid.app.model.NotificationItem
import com.nexusliquid.app.model.NotificationPriorityFilter
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.settings.SettingsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * NotificationListenerService untuk NEXUS LIQUID.
 * - Menggunakan cache sinkron settings + izin agar pemblokiran pop-up bawaan berjalan < 1ms sebelum banner One UI muncul.
 * - Mendukung deteksi Panggilan Masuk, Progress Unduhan sistem/browser, Perekam Layar, serta Notifikasi pesan.
 */
class NexusNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settingsManager: SettingsManager

    @Volatile
    private var cachedSettings: IslandSettings = IslandSettings()

    private val recentSignatures = LinkedHashMap<String, Long>(32, 0.75f, true)
    private val locallySuppressedKeys = LinkedHashMap<String, Long>(64, 0.75f, true)
    private val appIconCache = LruCache<String, Bitmap>(32)

    override fun onCreate() {
        super.onCreate()
        settingsManager = SettingsManager(applicationContext)
        scope.launch {
            settingsManager.settingsFlow.collectLatest { latest ->
                cachedSettings = latest
            }
        }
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
            cachedSettings = settings
            runCatching {
                activeNotifications?.forEach { sbn ->
                    if (inspectSystemRecording(sbn, isRemoved = false)) return@forEach
                    if (inspectIncomingCall(sbn, isRemoved = false)) return@forEach
                    if (inspectDownloadProgress(sbn, isRemoved = false)) return@forEach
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

        val settings = cachedSettings

        // 1. Perekam Layar
        if (inspectSystemRecording(sbn, isRemoved = false)) {
            return
        }

        val notification = sbn.notification ?: return
        if (notification.category == Notification.CATEGORY_TRANSPORT) return

        // 2. Panggilan Masuk (WhatsApp, Telegram, Telepon)
        if (settings.isServiceEnabled && inspectIncomingCall(sbn, isRemoved = false)) {
            return
        }

        // 3. Progress Unduhan (Chrome, Play Store, Telegram, Unduhan Sistem)
        if (settings.isServiceEnabled && inspectDownloadProgress(sbn, isRemoved = false)) {
            return
        }

        // 4. SINKRON < 1ms: Segera cegah pop-up bawaan Samsung sebelum SystemUI menggambar banner heads-up!
        if (settings.isServiceEnabled && settings.suppressSystemHeadsUp) {
            suppressNativeHeadsUpSynchronously(sbn, notification, settings)
        }

        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        scope.launch {
            val latestSettings = settingsManager.settingsFlow.first().also { cachedSettings = it }
            if (!latestSettings.isServiceEnabled) return@launch

            val item = parseNotificationItem(sbn, latestSettings) ?: return@launch

            // Cegah duplikasi kilat dari aplikasi pesan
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

            val isPackageEnabled = latestSettings.enabledAppPackages.contains(sbn.packageName) ||
                isCommonMessagingPackage(sbn.packageName)
            val showPopup = latestSettings.showNotificationPreview &&
                isPackageEnabled &&
                passesPriorityFilter(item.importance, latestSettings.priorityFilter)

            LiveActivityManager.postNotification(
                item = item,
                autoDismissSeconds = latestSettings.notificationDurationSec,
                showPopup = showPopup,
                autoExpandPopup = latestSettings.autoExpandNotificationPopup
            )
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        if (inspectSystemRecording(sbn, isRemoved = true)) return
        if (inspectIncomingCall(sbn, isRemoved = true)) return
        if (inspectDownloadProgress(sbn, isRemoved = true)) return

        // Jika penghapusan dipicu oleh pengalih pop-up bawaan kami sendiri, pertahankan di Pusat Notifikasi Liquid Glass!
        val suppressedAt = locallySuppressedKeys.remove(sbn.key)
        if (suppressedAt != null && (System.currentTimeMillis() - suppressedAt) < 12_000L) {
            return
        }

        LiveActivityManager.removeNotificationByKey(sbn.key)
    }

    private fun suppressNativeHeadsUpSynchronously(
        sbn: StatusBarNotification,
        notification: Notification,
        settings: IslandSettings
    ) {
        val perms = PermissionManager.snapshot(applicationContext)
        if (perms.writeSecureSettingsGranted) {
            if (perms.systemHeadsUpEnabled) {
                PermissionManager.setSystemHeadsUpEnabled(applicationContext, false)
            }
            // WRITE_SECURE_SETTINGS aktif: One UI tidak akan memunculkan pop-up heads-up,
            // dan notifikasi asli tetap aman tersimpan di panel tarik Samsung!
            return
        }

        // Tanpa WRITE_SECURE_SETTINGS: hentikan banner pop-up mengambang seketika (<1ms) untuk pesan/peringatan
        // yang diizinkan agar tidak muncul ganda di atas Dynamic Island, sementara salinannya disimpan aman
        // di Pusat Notifikasi Liquid Glass.
        if (!settings.instantReplaceHeadsUpWithoutAdb) return
        if (!sbn.isClearable) return
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return

        val category = notification.category
        if (category == Notification.CATEGORY_CALL ||
            category == Notification.CATEGORY_ALARM ||
            category == Notification.CATEGORY_SYSTEM ||
            category == Notification.CATEGORY_PROGRESS ||
            category == Notification.CATEGORY_SERVICE
        ) {
            return
        }

        val isWatched = settings.enabledAppPackages.contains(sbn.packageName) ||
            isCommonMessagingPackage(sbn.packageName) ||
            category == Notification.CATEGORY_MESSAGE ||
            category == Notification.CATEGORY_SOCIAL ||
            category == Notification.CATEGORY_EMAIL

        if (!isWatched) return

        synchronized(locallySuppressedKeys) {
            locallySuppressedKeys[sbn.key] = System.currentTimeMillis()
            if (locallySuppressedKeys.size > 80) {
                val oldest = locallySuppressedKeys.keys.firstOrNull()
                if (oldest != null) locallySuppressedKeys.remove(oldest)
            }
        }
        runCatching { cancelNotification(sbn.key) }
    }

    private fun isCommonMessagingPackage(pkg: String): Boolean {
        return pkg.startsWith("com.whatsapp") ||
            pkg.startsWith("org.telegram") ||
            pkg.contains("telegram", ignoreCase = true) ||
            pkg == "com.instagram.android" ||
            pkg == "com.facebook.orca" ||
            pkg == "com.discord"
    }

    private fun inspectIncomingCall(sbn: StatusBarNotification, isRemoved: Boolean): Boolean {
        val notification = sbn.notification ?: return false
        val isCall = notification.category == Notification.CATEGORY_CALL ||
            (notification.fullScreenIntent != null && (notification.flags and Notification.FLAG_INSISTENT) != 0)
        if (!isCall) return false

        if (isRemoved) {
            LiveActivityManager.clearIncomingCallByKey(sbn.key)
            return true
        }

        val extras = notification.extras
        val caller = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() } ?: "Panggilan Masuk"
        val appName = resolveAppName(sbn.packageName)
        val icon = loadAppIconBitmap(sbn.packageName)

        var answerIntent: android.app.PendingIntent? = null
        var declineIntent: android.app.PendingIntent? = null
        notification.actions?.forEach { action ->
            val t = action.title?.toString()?.lowercase().orEmpty()
            if (answerIntent == null && (t.contains("answer") || t.contains("jawab") || t.contains("terima") || t.contains("accept"))) {
                answerIntent = action.actionIntent
            } else if (declineIntent == null && (t.contains("decline") || t.contains("reject") || t.contains("tolak") || t.contains("tutup") || t.contains("end") || t.contains("hang"))) {
                declineIntent = action.actionIntent
            }
        }

        LiveActivityManager.updateIncomingCall(
            IncomingCallState(
                key = sbn.key,
                isActive = true,
                callerName = caller,
                appName = appName,
                appIconBitmap = icon,
                answerIntent = answerIntent,
                declineIntent = declineIntent,
                contentIntent = notification.contentIntent
            )
        )
        return true
    }

    private fun inspectDownloadProgress(sbn: StatusBarNotification, isRemoved: Boolean): Boolean {
        val notification = sbn.notification ?: return false
        val extras = notification.extras ?: return false
        val max = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        val hasProgress = max > 0 && !indeterminate
        if (!hasProgress && notification.category != Notification.CATEGORY_PROGRESS) return false

        if (isRemoved) {
            LiveActivityManager.clearDownloadProgressByKey(sbn.key)
            return true
        }
        if (!hasProgress) return false

        val progress = extras.getInt(Notification.EXTRA_PROGRESS, 0)
        val pct = ((progress * 100f) / max.toFloat()).toInt().coerceIn(0, 100)
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim()
            ?.takeIf { it.isNotBlank() } ?: "Mengunduh..."
        val subText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim()
            ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim()
            ?: "$pct% selesai"

        val cancelIntent = notification.actions?.firstOrNull { action ->
            val t = action.title?.toString()?.lowercase().orEmpty()
            t.contains("cancel") || t.contains("batal") || t.contains("stop") || t.contains("henti")
        }?.actionIntent

        LiveActivityManager.updateDownloadProgress(
            DownloadProgressState(
                key = sbn.key,
                isActive = true,
                title = title,
                progressPercent = pct,
                detailText = subText,
                appIconBitmap = loadAppIconBitmap(sbn.packageName),
                cancelIntent = cancelIntent,
                contentIntent = notification.contentIntent
            )
        )
        return true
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
            "Isi pesan disembunyikan"
        } else {
            rawBody.ifBlank { "Ketuk untuk membuka" }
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
                sbn.notification.extras?.getCharSequence(Notification.EXTRA_TITLE)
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
        appIconCache.get(packageName)?.let { return it }
        return runCatching {
            val bmp = drawableToBitmap(packageManager.getApplicationIcon(packageName), 96)
            appIconCache.put(packageName, bmp)
            bmp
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
            val src = drawable.bitmap
            val safe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && src.config == Bitmap.Config.HARDWARE) {
                src.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                src
            }
            if (safe != null) {
                return Bitmap.createScaledBitmap(safe, sizePx, sizePx, true)
            }
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun resolveAppAccentColor(packageName: String): Long {
        return when {
            packageName.startsWith("com.whatsapp") -> 0xFF25D366L
            packageName == "com.instagram.android" -> 0xFFE1306CL
            packageName.contains("telegram", ignoreCase = true) -> 0xFF229ED9L
            packageName == "com.facebook.katana" -> 0xFF1877F2L
            packageName == "com.facebook.orca" -> 0xFF00B2FFL
            packageName == "com.zhiliaoapp.musically" || packageName == "com.ss.android.ugc.trill" -> 0xFFFF0050L
            packageName == "com.google.android.gm" -> 0xFFEA4335L
            else -> 0xFFA855F7L
        }
    }

    override fun onDestroy() {
        LiveActivityManager.unbindNotificationCallbacks()
        scope.cancel()
        super.onDestroy()
    }
}
