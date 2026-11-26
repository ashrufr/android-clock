# android-clock

Android app and home-screen widget that displays the current time in
Arabic words, with the Hijri (Islamic) date, Gregorian date, day name, and
location. The app name is "الساعة الآن" (The Hour Now).

## Features

- Time expressed in Arabic words (hours, minutes, quarters, halves)
- Hijri date computed from the Gregorian date
- Gregorian date with Arabic day/month names
- Day of week in Arabic
- Location display (translated city names for many time zones)
- Home-screen app widget with configurable background and text colors
- Widget refreshes every minute (alarm-based)
- Restores widget updates after device reboot
- WebView-based main screen loading a local HTML asset

## Requirements

- Android Studio / Gradle
- Android SDK: compileSdk 35, minSdk 21, targetSdk 35
- Java 17

## Build

```sh
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Project structure

```
app/src/main/java/com/clock/alsaa/
  ArabicTimeHelper.java      # Arabic time/date/Hijri conversion
  MainActivity.java          # WebView host
  TimeWidgetProvider.java    # App widget + alarm scheduling
  WidgetSettingsActivity.java# Color picker for widget
  BootReceiver.java          # Re-schedule updates after reboot
app/src/main/res/           # layouts, drawables, mipmap icons
app/src/main/assets/index.html
```

## Permissions

- `INTERNET`, location (fine/coarse), `RECEIVE_BOOT_COMPLETED`,
  `SCHEDULE_EXACT_ALARM` — used for location display, widget refresh, and
  restoring updates after reboot.

## License

No license specified.
