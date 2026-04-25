# NEXUS Android App (APK-Ready)

This repository now contains a runnable Android app project so you can build an APK.

## What is included
- Kotlin Android app (`:app`) with a WebView-based browser shell.
- Search/URL bar + Go button.
- Local AI summary placeholder (`LocalAiEngine`) running on-device logic.
- VPN Mode toggle + region selector UI.
- Anonymous Mode button (guest-style session + VPN ON).
- Two destructive actions:
  - **Clear Local Data** (keeps account)
  - **Delete Account + Data** (clears account prefs too)

## Build APK in Android Studio (recommended)
1. Open this folder in **Android Studio**.
2. Let Gradle sync complete.
3. Build debug APK:
   - **Build > Build Bundle(s) / APK(s) > Build APK(s)**
4. Output path:
   - `app/build/outputs/apk/debug/app-debug.apk`

## Build APK from terminal
If Gradle wrapper is present, run:

```bash
./gradlew assembleDebug
```

APK output:

```bash
app/build/outputs/apk/debug/app-debug.apk
```

## Core files
- `app/src/main/java/com/nexus/browser/MainActivity.kt`
- `app/src/main/res/layout/activity_main.xml`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`

## Notes
- Current VPN behavior is UI/state simulation (no real tunnel implementation yet).
- Local AI is currently a lightweight placeholder method; replace with on-device Llama runtime integration when ready.
