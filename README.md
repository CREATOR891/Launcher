# My Launcher

Native Android launcher built with Kotlin and Jetpack Compose.

## Requirements
- Android Studio
- JDK 17
- Android SDK 35

## Build
Open the project in Android Studio and run the `app` configuration, or use GitHub Actions:
**Actions → Android APK → Run workflow**.

The debug APK is published as the `my-launcher-debug-apk` artifact.

## Make it the default home app
Install the APK, press Home, and select **My Launcher** when Android asks which home app to use. You can also change the default launcher in Android system settings.

## Current foundation
- Home-screen activity registered as an Android HOME app
- Installed-app discovery and launching
- Compose UI and persistent appearance preferences
- Icon shape, size, color mode, labels, and grid-column controls
- GitHub Actions debug APK workflow

Some appearance effects depend on Android's icon rendering and app-provided adaptive icons. A third-party launcher cannot replace the secure system lock screen.
