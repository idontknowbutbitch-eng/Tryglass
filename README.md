# Glasmio Glass Test

A minimal Android Compose app for testing Glasmio's Liquid Glass renderer independently of AndroidForge and iKeyx.

## Build
GitHub Actions builds the debug APK on a hosted runner. Open the Actions tab, select **Android APK**, and run it with **Run workflow** (or push a change).

The app uses JDK 21, Gradle 9.6, Android SDK 37.1, and `glasmio-glass:0.1.8`.


## CI
Every push to `main` runs the Android APK workflow. The build artifact is retained for 7 days.


Selective-assets experiment: this branch builds Glasmio from source and packages only the SF Symbols referenced by the glass modules and test app.
