package com.nexusliquid.app.permissions

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

data class PermissionSnapshot(
    val overlayGranted: Boolean,
    val notificationAccessGranted: Boolean,
    val postNotificationsGranted: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val writeSecureSettingsGranted: Boolean,
    val systemHeadsUpEnabled: Boolean,
    val writeSettingsGranted: Boolean = false
) {
    val allCoreGranted: Boolean
        get() = overlayGranted && notificationAccessGranted && postNotificationsGranted
}

object PermissionManager {

    const val ADB_HEADS_UP_COMMAND =
        "adb shell pm grant com.nexusliquid.app android.permission.WRITE_SECURE_SETTINGS"

    fun snapshot(context: Context): PermissionSnapshot {
        val overlay = Settings.canDrawOverlays(context)
        val enabledListeners = NotificationManagerCompat.getEnabledListenerPackages(context)
        val notifAccess = enabledListeners.contains(context.packageName)

        val postNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryIgnored = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false

        val writeSecure = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED

        val headsUpEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, "heads_up_notifications_enabled", 1) != 0
        }.getOrDefault(true)

        val writeSettings = Settings.System.canWrite(context)

        return PermissionSnapshot(
            overlayGranted = overlay,
            notificationAccessGranted = notifAccess,
            postNotificationsGranted = postNotif,
            batteryOptimizationIgnored = batteryIgnored,
            writeSecureSettingsGranted = writeSecure,
            systemHeadsUpEnabled = headsUpEnabled,
            writeSettingsGranted = writeSettings
        )
    }

    fun setSystemHeadsUpEnabled(context: Context, enabled: Boolean): Boolean {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasPerm) return false

        return runCatching {
            Settings.Global.putInt(
                context.contentResolver,
                "heads_up_notifications_enabled",
                if (enabled) 1 else 0
            )
        }.getOrDefault(false)
    }

    fun copyAdbCommand(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(
            ClipData.newPlainText("Perintah ADB NEXUS LIQUID", ADB_HEADS_UP_COMMAND)
        )
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
    }

    fun openWriteSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
    }

    fun openNotificationListenerSettings(context: Context) {
        val listenerComponent = ComponentName(
            context.packageName,
            "com.nexusliquid.app.service.NexusNotificationListener"
        )
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
                putExtra(
                    Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    listenerComponent.flattenToString()
                )
            }
        } else {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(intent) }
            .onFailure {
                context.startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { context.startActivity(intent) }
            .onFailure {
                context.startActivity(
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
    }

    fun openSamsungBriefPopupSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val fallback = Intent("android.settings.NOTIFICATION_SETTINGS")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(fallback) }
            .onFailure {
                runCatching { context.startActivity(intent) }
            }
    }
}
