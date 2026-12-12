# Watchlog Android (Kotlin + Jetpack Compose + Material 3)

Standalone native Android app built for Android (minSdk 26 / Android 8.0+, targetSdk 35).

## Features Included
- **Material 3 NavigationBar** switching smoothly between **Watchlog**, **Chronicle**, and **Showcase**.
- **Collapsing Hero Header + Live Palette Morphing**: Extracts dominant hue via `androidx.palette:palette-ktx` and morphs accent color with `animateColorAsState`.
- **Direct OkHttp Networking**: Queries AniList GraphQL and MyAnimeList (`load.json`, API v2, Jikan fallback) directly on Android without CORS proxies.
- **Room Database Offline Cache**: Persists anime entries, franchise bridge nodes, MAL stats, and rating history locally.
- **Native Exporters**: Wrap Card Studio PNG renderer using Android `Canvas`, Self-Contained Offline HTML snapshot, and full Artwork + JSON ZIP archive via `ZipOutputStream`.

## Option 1 — Build APK in Android Studio
1. Extract this ZIP and open the folder in **Android Studio Ladybug / Meerkat** or newer.
2. Let Gradle sync dependencies (`gradle/libs.versions.toml`).
3. Connect an Android phone (USB Debugging) or launch an emulator, then press **Run** or choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. Output APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Option 2 — Build APK Automatically on GitHub (No PC Android Studio Needed)
1. Upload this folder to a new GitHub repository.
2. Open the **Actions** tab — `.github/workflows/build-apk.yml` compiles `app-debug.apk` and uploads it as a downloadable artifact automatically.
