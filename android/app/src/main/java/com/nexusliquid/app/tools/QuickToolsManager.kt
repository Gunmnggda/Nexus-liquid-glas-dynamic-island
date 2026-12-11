package com.nexusliquid.app.tools

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.model.DeviceMonitorSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Pengelola Panel Cepat (Senter, Wi-Fi, Bluetooth, Kecerahan Layar)
 * dan Pemantau Perangkat langsung (RAM, Baterai, Suhu, Jaringan).
 */
object QuickToolsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _torchEnabled = MutableStateFlow(false)
    val torchEnabled: StateFlow<Boolean> = _torchEnabled.asStateFlow()

    private val _brightnessPercent = MutableStateFlow(70)
    val brightnessPercent: StateFlow<Int> = _brightnessPercent.asStateFlow()

    private val _wifiEnabled = MutableStateFlow(false)
    val wifiEnabled: StateFlow<Boolean> = _wifiEnabled.asStateFlow()

    private val _bluetoothEnabled = MutableStateFlow(false)
    val bluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

    private val _monitor = MutableStateFlow(DeviceMonitorSnapshot())
    val monitor: StateFlow<DeviceMonitorSnapshot> = _monitor.asStateFlow()

    private var monitorStarted = false
    private var torchCallbackRegistered = false

    fun startMonitoring(context: Context) {
        val appCtx = context.applicationContext
        registerTorchCallback(appCtx)
        refreshSnapshot(appCtx)

        if (monitorStarted) return
        monitorStarted = true
        scope.launch {
            while (isActive) {
                refreshSnapshot(appCtx)
                delay(2500L)
            }
        }
    }

    fun refreshSnapshot(context: Context) {
        // 1. Brightness
        val rawBrightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 178)
        }.getOrDefault(178)
        _brightnessPercent.value = ((rawBrightness * 100f) / 255f).toInt().coerceIn(5, 100)

        // 2. Wi-Fi
        val wifiMgr = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        _wifiEnabled.value = runCatching { wifiMgr?.isWifiEnabled ?: false }.getOrDefault(false)

        // 3. Bluetooth
        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        _bluetoothEnabled.value = runCatching { btMgr?.adapter?.isEnabled ?: false }.getOrDefault(false)

        // 4. RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        var ramPct = 0
        var usedMb = 0L
        var totalMb = 0L
        if (am != null) {
            am.getMemoryInfo(memInfo)
            totalMb = memInfo.totalMem / (1024L * 1024L)
            val availMb = memInfo.availMem / (1024L * 1024L)
            usedMb = (totalMb - availMb).coerceAtLeast(0L)
            if (totalMb > 0L) {
                ramPct = ((usedMb * 100L) / totalMb).toInt().coerceIn(0, 100)
            }
        }

        // 5. Battery & Temperature
        val batIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batPct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val tempTenths = batIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10f
        val status = batIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        // 6. Network
        val netLabel = resolveNetworkLabel(context)

        _monitor.value = DeviceMonitorSnapshot(
            ramUsedPercent = ramPct,
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            batteryPercent = batPct,
            batteryTempC = tempC,
            isCharging = charging,
            networkLabel = netLabel
        )
    }

    fun toggleFlashlight(context: Context) {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: run {
            ActivityFeedbackManager.showFailure("Senter Tidak Tersedia", "Perangkat tidak memiliki modul flash kamera.")
            return
        }
        runCatching {
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: throw IllegalStateException("Lampu flash tidak ditemukan")

            val next = !_torchEnabled.value
            cm.setTorchMode(cameraId, next)
            _torchEnabled.value = next
            ActivityFeedbackManager.showSuccess(
                title = if (next) "Senter Dinyalakan" else "Senter Dimatikan",
                message = if (next) "Lampu flash belakang aktif." else "Lampu flash dimatikan."
            )
        }.onFailure { err ->
            ActivityFeedbackManager.showFailure(
                title = "Gagal Mengatur Senter",
                message = err.message ?: "Kamera sedang digunakan aplikasi lain."
            )
        }
    }

    fun setBrightnessPercent(context: Context, percent: Int) {
        val clamped = percent.coerceIn(5, 100)
        _brightnessPercent.value = clamped
        if (!Settings.System.canWrite(context)) {
            ActivityFeedbackManager.showInfo(
                title = "Perlu Izin Ubah Pengaturan Sistem",
                message = "Izinkan NEXUS LIQUID mengubah kecerahan layar secara langsung."
            )
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
            return
        }
        runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val value = ((clamped / 100f) * 255f).toInt().coerceIn(10, 255)
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
        }.onFailure {
            ActivityFeedbackManager.showFailure(
                title = "Gagal Mengubah Kecerahan",
                message = "Tidak dapat menulis kecerahan sistem."
            )
        }
    }

    fun openWifiPanel(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_WIFI)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openBluetoothSettings(context: Context) {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openAirplaneSettings(context: Context) {
        val intent = Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun registerTorchCallback(context: Context) {
        if (torchCallbackRegistered) return
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            cm.registerTorchCallback(
                object : CameraManager.TorchCallback() {
                    override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                        _torchEnabled.value = enabled
                    }
                },
                null
            )
            torchCallbackRegistered = true
        }
    }

    private fun resolveNetworkLabel(context: Context): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return "Siaga"
        val net = cm.activeNetwork ?: return "Offline"
        val caps = cm.getNetworkCapabilities(net) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Aktif"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Data Seluler"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Online"
        }
    }
}
