# NEXUS LIQUID — Liquid Glass Dynamic Island for Samsung One UI

A complete native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, `NotificationListenerService`, `MediaSessionManager`, and `WindowManager` overlays (`SYSTEM_ALERT_WINDOW`), engineered specifically for Samsung Galaxy devices running **One UI** (Android 8.0 API 26 – Android 15 API 35).

## Architecture Overview

- `MainActivity.kt`: Edge-to-edge Jetpack Compose host, runtime permission observer (`ON_RESUME`), navigation across Dashboard and all 7 configuration modules.
- `service/DynamicIslandService.kt`: Typed Foreground Service (`specialUse|mediaPlayback`), battery charging `BroadcastReceiver`, `AudioPlaybackCallback`, and `OverlayManager` lifecycle controller.
- `service/NexusNotificationListener.kt`: Non-destructive `NotificationListenerService` supporting WhatsApp, Instagram, Telegram, Facebook, Messenger, TikTok, Gmail, and all launcher apps. Keeps all original notifications intact in Samsung's Notification Panel, syncs notification history & quick action buttons, detects Samsung Screen Recorder, and only removes clearable alerts when explicitly cleared by the user inside the Notification Center.
- `overlay/OverlayManager.kt`: Lifecycle-aware `ComposeView` inside `WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY` with `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` for Infinity-O punch-hole cameras and zero Quick Settings or navigation gesture interference.
- `overlay/LiquidGlassIsland.kt`: Spring-animated Liquid Glass capsule + pop-up alert with action buttons + **Custom Liquid Glass Notification Center** (grouped by app, timestamps, preview, open app, individual remove, and user-initiated clear all) accessible via swipe-down on the capsule or the Notification Center button.
- `media/MediaSessionManager.kt`: Binds to active `MediaController` sessions (Spotify, YouTube Music, Samsung Music) with real transport controls (`play`, `pause`, `skipToNext`, `skipToPrevious`) and Bluetooth/wired `AudioDeviceInfo` output detection.
- `live/LiveActivityManager.kt`: Priority state machine uniting Incoming Notifications, Screen Recording, Countdown Timer, Stopwatch, Media Playback, Battery Charging, and Audio Activity.
- `settings/SettingsManager.kt`: Jetpack DataStore Preferences storing presets (`iPhone Dynamic Island`, `Liquid Glass`, `Minimal Black`, `Neon Glass`) and calibration sliders.

## Building the Release APK

### Option 1: Android Studio (Recommended)
1. Open the `android/` directory in **Android Studio Ladybug / Meerkat** (JDK 17).
2. Let Gradle sync (`gradle-8.9`, AGP `8.7.3`, Kotlin `2.0.21`).
3. To build a release APK directly:
   - Menu: **Build → Generate Signed Bundle / APK → APK** (or run `./gradlew assembleRelease` in terminal).
4. Output APK location:
   - `app/build/outputs/apk/release/app-release.apk`
   - `app/build/outputs/apk/debug/app-debug.apk`

### Option 2: Automated GitHub Actions CI Build
1. Push the contents of `android/` to a GitHub repository.
2. Open the **Actions** tab — `.github/workflows/build-apk.yml` automatically compiles both `app-debug.apk` and `app-release.apk` and attaches them as downloadable artifacts.

### Option 3: Install via ADB on Samsung Galaxy
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Samsung One UI First-Launch Setup
1. Open **NEXUS LIQUID → Permissions**.
2. Grant **Display over other apps** (`SYSTEM_ALERT_WINDOW`).
3. Grant **Notification access** (`NexusNotificationListener`).
4. On Android 13+, allow **Notifications** for the foreground service indicator.
5. Recommended: Set **Battery → Unrestricted** in One UI Device Care so notifications trigger instantly.
6. Optional: In **Samsung Settings → Notifications → Notification pop-up style**, disable duplicate Brief Pop-ups for apps you manage via NEXUS LIQUID.
