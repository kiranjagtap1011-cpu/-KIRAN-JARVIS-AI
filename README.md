# KIRAN JARVIS AI (starter)

A small Android voice-assistant starter for Android 6+ (tested target: Android 11).
It supports voice recognition, spoken replies, opening Settings/browser, and opening
the dialer or SMS composer. Calls and messages require the user's confirmation in
the Android phone/messaging app.

## Build
This repository uses Gradle and GitHub Actions. The workflow is in
`.github/workflows/build-apk.yml`. Push the project to GitHub, open Actions,
run **Build KIRAN JARVIS APK**, then download the `KIRAN-JARVIS-debug-apk` artifact.

This is a starter project, not a full-device controller. It does not silently send
SMS, place calls, read private data, bypass Android permissions, or control every app.
