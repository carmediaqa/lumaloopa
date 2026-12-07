# Android focus companion

This optional native companion pauses only the apps you select. When its Accessibility service sees a selected app open, it shows a pause screen. The service reads the foreground app's package name only; it does not retrieve screen text, messages, or website content. Your three checked daily LumaLoop steps are passed from the LumaLoop web page through an in-app JavaScript bridge. The companion stops blocking at three steps, after 12 hours, or when you switch it off.

## Build

The easiest route is to upload the LumaLoop folder to GitHub and run **Actions → Build Android companion → Run workflow**. Download the completed `lumaloop-focus-debug-apk` artifact and extract its APK. If you have Android Studio, you can also open this project, install Android SDK 35 and Gradle 8.10.2, then use **Build → Build APK(s)**. The debug APK will appear under `app/build/outputs/apk/debug/`.

## Setup on the phone

1. Install the debug APK on your own Android phone.
2. Publish LumaLoop over HTTPS and enter its full URL in the companion.
3. Choose which apps to pause.
4. Enable **LumaLoop app blocker** in Android Accessibility settings.
5. Return to the companion and turn blocking on. Complete any three daily steps inside the companion's LumaLoop page to release the selected apps.

The Android system displays a persistent Accessibility-service indicator while enabled. You can turn off a blocking session from the pause screen or companion at any time. Android may stop accessibility services after a restart; reopen the companion and check the setting.
