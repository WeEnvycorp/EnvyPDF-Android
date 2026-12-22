# EnvyPDF for Android

**A calmer way to read PDFs - by Envy Corp.**
Made with love in Gangarampur. Made and designed by P SARKAR.
Website: https://envypdf.pages.dev

EnvyPDF for Android is the pocket companion of ENVY PDF for Windows
(Stable 2.5): a private, offline document reader for PDF, DOCX, text,
Markdown, CSV/TSV and HTML files. No ads, no accounts, no tracking.

## Download

Latest stable APK (Android 8 or newer):
https://github.com/WeEnvycorp/EnvyPDF-Android/releases/latest/download/EnvyPDF-1.0.0-release-signed.apk

Releases: https://github.com/WeEnvycorp/EnvyPDF-Android/releases
Website: https://envypdf.pages.dev

## Building (for developers)

This project is built with the Gradle wrapper using the desktop JDK
bundled with Android Studio. No emulator is needed; test on a real
phone over ADB.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleEnvyDebug
adb install -r app\build\outputs\apk\envy\debug\envypdf-*-envy-debug.apk
```

Signed release builds need a private `keystore.properties` file in this
folder (see `keystore.properties_sample`). That file and the keystore
itself are git-ignored and must never be committed or shared:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleEnvyRelease
```

## Project layout

- `app/` - Android app source, resources, and unit tests.
- `mammoth-android/` - local Android-compatible build of upstream Mammoth
  1.12.2 (BSD-2-Clause) used for DOCX to HTML conversion. See its `README.md`
  for the small Android parser patch.
- `gradle/libs.versions.toml` - dependency versions.

## License

**In plain words:** EnvyPDF for Android is proprietary software owned by
Envy Corp. All rights reserved. It is not open source. You may use the app,
but you may not copy, reuse, or republish its code or assets without
written permission from Envy Corp.

A few third-party helpers handle PDF and document reading; those remain
under their own permissive licenses (see `NOTICE.md` and the in-app
About screen). Full terms: `LICENSE`.
