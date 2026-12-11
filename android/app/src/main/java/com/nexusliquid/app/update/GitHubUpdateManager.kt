package com.nexusliquid.app.update

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.nexusliquid.app.BuildConfig
import com.nexusliquid.app.live.ActivityFeedbackManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val versionName: String,
    val releaseTitle: String,
    val notes: String,
    val apkDownloadUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long
)

sealed interface DownloadProgressState {
    data object Idle : DownloadProgressState
    data class Downloading(
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : DownloadProgressState
    data class WaitingInstallPermission(val apkPath: String) : DownloadProgressState
    data class ReadyToInstall(val apkPath: String) : DownloadProgressState
    data class Failed(val errorMessage: String) : DownloadProgressState
}

sealed interface AppUpdateGateState {
    data object Checking : AppUpdateGateState
    data class UpToDate(val currentVersion: String) : AppUpdateGateState
    data class OfflineBypass(val message: String) : AppUpdateGateState
    data class UpdateRequired(
        val release: GitHubReleaseInfo,
        val downloadState: DownloadProgressState
    ) : AppUpdateGateState
}

/**
 * Pemeriksa & pengunduh pembaruan otomatis APK Release langsung dari GitHub Releases.
 */
class GitHubUpdateManager(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _gateState = MutableStateFlow<AppUpdateGateState>(AppUpdateGateState.Checking)
    val gateState: StateFlow<AppUpdateGateState> = _gateState.asStateFlow()

    private var activeJob: Job? = null
    private var hasCheckedInitialLaunch = false

    fun checkAtStartup(forceManualCheck: Boolean = false) {
        if (hasCheckedInitialLaunch && !forceManualCheck) return
        hasCheckedInitialLaunch = true

        activeJob?.cancel()
        activeJob = scope.launch {
            _gateState.value = AppUpdateGateState.Checking
            val result = withContext(Dispatchers.IO) { fetchLatestReleaseFromGitHub() }

            result.fold(
                onSuccess = { release ->
                    if (release == null) {
                        _gateState.value = AppUpdateGateState.UpToDate(BuildConfig.VERSION_NAME)
                        if (forceManualCheck) {
                            ActivityFeedbackManager.showInfo(
                                title = "Belum Ada Rilis APK",
                                message = "Belum ditemukan paket APK Release pada repositori GitHub."
                            )
                        }
                        return@fold
                    }

                    val newer = isRemoteVersionNewer(
                        remoteVersion = release.versionName,
                        localVersion = BuildConfig.VERSION_NAME
                    )
                    if (newer) {
                        _gateState.value = AppUpdateGateState.UpdateRequired(
                            release = release,
                            downloadState = DownloadProgressState.Idle
                        )
                        ActivityFeedbackManager.showInfo(
                            title = "Pembaruan Tersedia",
                            message = "Versi ${release.tagName} ditemukan di GitHub. Mengunduh otomatis..."
                        )
                        startAutomaticDownloadAndInstall(release)
                    } else {
                        _gateState.value = AppUpdateGateState.UpToDate(BuildConfig.VERSION_NAME)
                        if (forceManualCheck) {
                            ActivityFeedbackManager.showSuccess(
                                title = "Aplikasi Sudah Terbaru",
                                message = "Anda sudah menggunakan NEXUS LIQUID v${BuildConfig.VERSION_NAME}."
                            )
                        }
                    }
                },
                onFailure = { err ->
                    val offline = !isNetworkAvailable()
                    val reason = if (offline) {
                        "Perangkat sedang offline. Pemeriksaan pembaruan GitHub dilewati."
                    } else {
                        err.message ?: "Gagal memeriksa pembaruan dari GitHub."
                    }
                    _gateState.value = AppUpdateGateState.OfflineBypass(reason)
                    ActivityFeedbackManager.showFailure(
                        title = "Cek Pembaruan Gagal",
                        message = reason
                    )
                }
            )
        }
    }

    fun retryDownloadOrInstall() {
        val current = _gateState.value
        if (current !is AppUpdateGateState.UpdateRequired) {
            checkAtStartup(forceManualCheck = true)
            return
        }
        when (val dl = current.downloadState) {
            is DownloadProgressState.ReadyToInstall -> {
                triggerApkInstaller(File(dl.apkPath))
            }
            is DownloadProgressState.WaitingInstallPermission -> {
                if (canInstallUnknownApps()) {
                    triggerApkInstaller(File(dl.apkPath))
                } else {
                    openUnknownAppInstallSettings()
                }
            }
            else -> {
                startAutomaticDownloadAndInstall(current.release)
            }
        }
    }

    fun onHostResumed() {
        val current = _gateState.value as? AppUpdateGateState.UpdateRequired ?: return
        val dl = current.downloadState
        if (dl is DownloadProgressState.WaitingInstallPermission && canInstallUnknownApps()) {
            triggerApkInstaller(File(dl.apkPath))
        }
    }

    fun openUnknownAppInstallSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        runCatching { appContext.startActivity(intent) }
            .onFailure {
                ActivityFeedbackManager.showFailure(
                    title = "Gagal Membuka Pengaturan",
                    message = "Buka Pengaturan Android -> Instal aplikasi yang tidak dikenal untuk mengizinkan pembaruan."
                )
            }
    }

    private fun startAutomaticDownloadAndInstall(release: GitHubReleaseInfo) {
        activeJob?.cancel()
        activeJob = scope.launch {
            updateRequiredDownloadState(
                release = release,
                state = DownloadProgressState.Downloading(0, 0L, release.apkSizeBytes)
            )

            val downloadResult = withContext(Dispatchers.IO) {
                downloadApkFile(release) { downloaded, total ->
                    val pct = if (total > 0L) {
                        ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                    } else 0
                    scope.launch {
                        updateRequiredDownloadState(
                            release = release,
                            state = DownloadProgressState.Downloading(pct, downloaded, total)
                        )
                    }
                }
            }

            downloadResult.fold(
                onSuccess = { apkFile ->
                    if (canInstallUnknownApps()) {
                        updateRequiredDownloadState(
                            release = release,
                            state = DownloadProgressState.ReadyToInstall(apkFile.absolutePath)
                        )
                        ActivityFeedbackManager.showSuccess(
                            title = "APK Pembaruan Siap",
                            message = "Unduhan ${release.tagName} selesai. Membuka pemasang otomatis..."
                        )
                        triggerApkInstaller(apkFile)
                    } else {
                        updateRequiredDownloadState(
                            release = release,
                            state = DownloadProgressState.WaitingInstallPermission(apkFile.absolutePath)
                        )
                        ActivityFeedbackManager.showInfo(
                            title = "Perlu Izin Pemasangan",
                            message = "Aktifkan 'Izinkan dari sumber ini' agar pembaruan ${release.tagName} dapat dipasang otomatis."
                        )
                    }
                },
                onFailure = { error ->
                    val msg = error.message ?: "Gagal mengunduh file APK pembaruan."
                    updateRequiredDownloadState(
                        release = release,
                        state = DownloadProgressState.Failed(msg)
                    )
                    ActivityFeedbackManager.showFailure(
                        title = "Unduh Pembaruan Gagal",
                        message = msg
                    )
                }
            )
        }
    }

    private fun updateRequiredDownloadState(release: GitHubReleaseInfo, state: DownloadProgressState) {
        val curr = _gateState.value
        if (curr is AppUpdateGateState.UpdateRequired && curr.release.tagName == release.tagName) {
            _gateState.value = curr.copy(downloadState = state)
        }
    }

    private fun canInstallUnknownApps(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    private fun triggerApkInstaller(apkFile: File) {
        if (!apkFile.exists()) {
            ActivityFeedbackManager.showFailure(
                title = "File APK Hilang",
                message = "Silakan ketuk Unduh Ulang untuk mengambil paket versi terbaru."
            )
            return
        }

        val current = _gateState.value as? AppUpdateGateState.UpdateRequired
        if (current != null) {
            updateRequiredDownloadState(
                release = current.release,
                state = DownloadProgressState.ReadyToInstall(apkFile.absolutePath)
            )
        }

        runCatching {
            val contentUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            appContext.startActivity(installIntent)
        }.onFailure { err ->
            ActivityFeedbackManager.showFailure(
                title = "Gagal Membuka Pemasang",
                message = err.message ?: "Tidak dapat meluncurkan installer APK Android."
            )
        }
    }

    private fun fetchLatestReleaseFromGitHub(): Result<GitHubReleaseInfo?> {
        return runCatching {
            val repo = BuildConfig.GITHUB_REPO
            val apiUrl = "https://api.github.com/repos/$repo/releases/latest"
            val conn = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 6000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "NEXUS-LIQUID-Android/${BuildConfig.VERSION_NAME}")
            }

            try {
                val code = conn.responseCode
                if (code == 404) {
                    return@runCatching null
                }
                if (code !in 200..299) {
                    throw IllegalStateException("Server GitHub mengembalikan status HTTP $code")
                }

                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tagName = json.optString("tag_name", "").trim()
                val versionClean = normalizeVersion(tagName)
                val releaseTitle = json.optString("name", tagName).ifBlank { tagName }
                val notes = json.optString("body", "").trim()
                val assets = json.optJSONArray("assets") ?: return@runCatching null

                var selectedUrl = ""
                var selectedName = ""
                var selectedSize = 0L

                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val dlUrl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && dlUrl.isNotBlank()) {
                        // Prioritaskan APK Release (non-debug)
                        val isDebug = name.contains("debug", ignoreCase = true)
                        if (!isDebug || selectedUrl.isEmpty()) {
                            selectedUrl = dlUrl
                            selectedName = name
                            selectedSize = asset.optLong("size", 0L)
                            if (!isDebug) break
                        }
                    }
                }

                if (selectedUrl.isBlank() || versionClean.isBlank()) {
                    null
                } else {
                    GitHubReleaseInfo(
                        tagName = tagName,
                        versionName = versionClean,
                        releaseTitle = releaseTitle,
                        notes = notes.ifBlank { "Pembaruan stabilitas, performa, dan peningkatan fitur NEXUS LIQUID." },
                        apkDownloadUrl = selectedUrl,
                        apkFileName = selectedName,
                        apkSizeBytes = selectedSize
                    )
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun downloadApkFile(
        release: GitHubReleaseInfo,
        onProgress: (Long, Long) -> Unit
    ): Result<File> {
        return runCatching {
            val updatesDir = File(appContext.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.delete() }

            val targetFile = File(updatesDir, "nexus-liquid-latest.apk")
            var currentUrl = release.apkDownloadUrl
            var connection: HttpURLConnection? = null

            for (hop in 0..5) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 10_000
                    readTimeout = 20_000
                    setRequestProperty("User-Agent", "NEXUS-LIQUID-Android/${BuildConfig.VERSION_NAME}")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (loc.isNullOrBlank()) throw IllegalStateException("Redirect URL kosong")
                    currentUrl = loc
                    continue
                }
                connection = conn
                break
            }

            val finalConn = connection ?: throw IllegalStateException("Terlalu banyak pengalihan URL")
            try {
                if (finalConn.responseCode !in 200..299) {
                    throw IllegalStateException("Gagal mengunduh APK (HTTP ${finalConn.responseCode})")
                }
                val total = finalConn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
                var downloaded = 0L
                var lastReportMs = 0L

                BufferedInputStream(finalConn.inputStream).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 120L || (total > 0L && downloaded >= total)) {
                                lastReportMs = now
                                onProgress(downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }

                if (!targetFile.exists() || targetFile.length() < 100_000L) {
                    targetFile.delete()
                    throw IllegalStateException("File APK terunduh tidak lengkap atau rusak")
                }

                targetFile
            } finally {
                finalConn.disconnect()
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        fun normalizeVersion(raw: String): String {
            return raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .trim()
        }

        fun isRemoteVersionNewer(remoteVersion: String, localVersion: String): Boolean {
            val remoteParts = normalizeVersion(remoteVersion).split(".").mapNotNull { it.toIntOrNull() }
            val localParts = normalizeVersion(localVersion).split(".").mapNotNull { it.toIntOrNull() }
            if (remoteParts.isEmpty() || localParts.isEmpty()) {
                return remoteVersion.isNotBlank() && remoteVersion != localVersion
            }
            val maxLen = maxOf(remoteParts.size, localParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val l = localParts.getOrElse(i) { 0 }
                if (r > l) return true
                if (r < l) return false
            }
            return false
        }
    }
}
