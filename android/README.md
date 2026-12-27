# Android app — on-device observer prototype

## Device target

The initial target is the user's itel P70 Android phone. Verify its exact Android version under **Settings → About phone** before final SDK/device testing.

## Open and run

1. Open the `android` folder in Android Studio.
2. Allow Gradle sync. The app uses the bundled Google ML Kit text-recognition dependency.
3. Connect the itel P70 with USB debugging enabled, or use an Android emulator.
4. Run the `app` configuration.
5. Tap **Start observing**. Grant **Display over other apps** and Android's screen-capture permission.
6. Return to Climb. The floating panel reports recognized draft/tactics screens.

## What works in this milestone

- Native dashboard UI and expandable overlay.
- User-triggered MediaProjection capture session and persistent foreground notification.
- On-device Latin text recognition using ML Kit.
- Climb screen parser for `BAN PHASE` / `PICK PHASE`, the `x/20` counter, visible action label and countdown.
- Exact-name matching for the 40 Icon labels that appear on the picker grid.
- Recognition of the tactics page and extraction of the eleven displayed setting values when OCR returns each label/value on a line.
- No screenshot or OCR text upload; the recognized summary is passed to the app's own overlay locally.

## Known limits

- The parser does not yet identify confirmed picks/bans, because the supplied image only shows the available Icon picker during the user's first ban. It avoids turning visible grid names into draft history.
- The parser does not yet identify Blue/Red side with certainty.
- Tactics option sets for the final seven settings still need selector screenshots.
- The Android app does not yet call the Python API, so it does not yet show live AI pick/ban suggestions.
- Build and device behavior still need verification on the itel P70.

## Android implementation notes

- MediaProjection is started only after a user-approved capture flow. Android 14+ requires the foreground service type and service permission declared in the manifest.
- The overlay requires the user to grant the special `Display over other apps` access.
- OCR is performed on-device with the bundled model. The service processes one sampled frame roughly every 1.1 seconds and avoids concurrent OCR jobs.
- No tap/accessibility automation is included.
