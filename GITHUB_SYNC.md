# NEXUS LIQUID — AI Studio → GitHub Sync & Automated APK Build

Workspace ini siap langsung disinkronkan ke GitHub dari **Google AI Studio**, maupun diekspor sebagai ZIP project Android Studio (`NEXUS-LIQUID-Android-Project.zip`).

## Opsi 1: Build APK Otomatis via AI Studio → GitHub Sync

1. Klik ikon **GitHub** di toolbar AI Studio untuk menghubungkan dan melakukan push seluruh workspace ke repositori GitHub Anda (branch `main` atau `master`).
2. Workflow **`.github/workflows/android-apk.yml`** di root repositori akan otomatis berjalan di GitHub Actions menggunakan **JDK 17** dan **Gradle 8.9** pada direktori `android/`.
3. Buka tab **Actions → Build NEXUS LIQUID Android APK** di GitHub.
4. Setelah selesai, unduh artifact **`nexus-liquid-apks`** untuk mendapatkan:
   - `app-debug.apk`
   - `app-release.apk`
5. Anda juga bisa memicu build manual kapan saja lewat tombol **Run workflow** (`workflow_dispatch`).

## Opsi 2: Build Lokal di Android Studio (ZIP Export)

1. Klik **Export Android Studio Project (.zip)** di **Android Studio Source Explorer** pada aplikasi web ini.
2. Ekstrak file `NEXUS-LIQUID-Android-Project.zip`.
3. Buka folder hasil ekstrak di **Android Studio Ladybug / Meerkat** (JDK 17).
4. Tunggu Gradle Sync selesai (`AGP 8.7.3`, `Kotlin 2.0.21`, `Gradle 8.9`).
5. Pilih **Build → Build Bundle(s) / APK(s) → Build APK(s)** atau jalankan di terminal:
   ```bash
   gradle assembleRelease
   ```
6. Jika Anda mem-push isi folder ZIP langsung ke repo GitHub terpisah, workflow `.github/workflows/build-apk.yml` di dalam folder Android juga tetap aktif secara otomatis.

## Pengaturan Wajib di Samsung One UI Setelah Install APK

1. Buka **NEXUS LIQUID → Permissions**.
2. Aktifkan **Display over other apps** (`SYSTEM_ALERT_WINDOW`).
3. Aktifkan **Notification access** (`NexusNotificationListener`).
4. Izinkan **Notifications** (Android 13+) untuk layanan foreground.
5. Buka **Settings → Apps → NEXUS LIQUID → Battery → Unrestricted** agar notifikasi real-time tidak ditunda oleh One UI.
