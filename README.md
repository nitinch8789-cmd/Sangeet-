# Sangeet — Premium Glass Music Player

Android local-music player built with Kotlin, Jetpack Compose and AndroidX Media3.

## Interface
- Dark teal glassmorphism visual system with translucent cards, gradient highlights and rounded surfaces.
- Local music library with search by song, artist or album.
- Media3 playback service with previous, play/pause and next controls.
- Compact glass mini-player.
- Resizable home-screen playback widget.

## Audio library
The app requests the Android audio permission and reads local music from MediaStore. Playback is handled by an ExoPlayer-backed MediaSession service.

## Build
- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- JDK: 17
- compileSdk / targetSdk: 35
- minSdk: 26

Run:

```bash
gradle --no-daemon assembleDebug
```

The GitHub Actions workflow also builds a debug APK on pushes to `main` and manual workflow dispatch. The APK is uploaded as a workflow artifact (14-day retention).

## Version
The checked-in Gradle configuration currently identifies this project as version **1.13** (versionCode 13). The APK has not yet been verified on a physical device.
