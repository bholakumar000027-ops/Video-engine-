# Video Engine AI (Android)

Ultra-premium dark cinematic Android video editing app built with **Kotlin**, **Jetpack Compose**, **Media3 (ExoPlayer + Transformer + Effects)**, **Room Database**, **DataStore**, **Coil**, and **Moshi**.

## Install APK
1. Open **`apk/VideoEngineAI-debug.apk`** in this repository and tap **Download** (or download the latest build from **Releases** once GitHub Actions finishes).
2. Open the downloaded `.apk` file on your Android phone (Android 7.0+ / API 24+).
3. Allow **Install unknown apps** for your browser/file manager if prompted, then tap **Install**.

## Automated APK Builds
Every push to `main` or `master` runs `.github/workflows/build-apk.yml`, which compiles `app-debug.apk`, uploads it as an Actions artifact, and updates the `latest` GitHub Release.
