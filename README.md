# Sangeet — Premium Glass UI

This repository is the Android project home for Sangeet 1.17.1.

## Glass UI redesign prepared
The supplied project archive contains the updated Jetpack Compose interface, including:
- Dark teal glassmorphism visual system with translucent surfaces and gradient highlights
- Glass song/library cards and navigation
- Glossy mini-player and full-screen Now Playing experience
- Glass-style settings and audio panels
- Updated playback widget styling

## Project import
The complete Android source archive is available in the ChatGPT conversation as **Sangeet_Glass_UI_Edited.zip**. It must be extracted into the repository root (the archive contains the `sangeet_work/` parent folder; copy its contents, not that wrapper folder).

## Build
The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, and compileSdk 35. After the full archive has been added, run:

```bash
gradle --no-daemon assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

> The archive has not yet been imported into this repository and the APK has not been built or tested.
