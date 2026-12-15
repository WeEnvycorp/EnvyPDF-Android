# EnvyPDF for Android

**A calmer way to read PDFs — by Envy Corp.**
Made with love in Gangarampur. Made and designed by P SARKAR.
Website: https://envypdf.pages.dev

EnvyPDF for Android is the pocket companion of ENVY PDF for Windows
(Stable 2.5): a private, offline document reader for PDF, DOCX, text,
Markdown, CSV/TSV and HTML files. No ads, no accounts, no tracking.

## Building (for developers)

This project is built with the Gradle wrapper using the desktop JDK
bundled with Android Studio — no emulator is needed; test on a real
phone over ADB.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleEnvyDebug
adb install -r app\build\outputs\apk\envy\debug\envypdf-*-envy-debug.apk
```

## License / credits

Built on top of Fossify Documents (GPL-3.0-only) by Naveen Singh and
the Fossify contributors. See `NOTICE.md` and `LICENSE` — please keep
them with any copy you share. Thank you! 💙
