# Glasmio Android Reference Kit — AI / Developer Handoff

This repository folder is a reproducible technical handoff for integrating the upstream Glasmio 0.1.8 Liquid Glass renderer into Android Jetpack Compose apps.

## Contents
- `ANALYSIS_AR.md`: detailed Arabic engineering report.
- `upstream/Glasmio/`: complete, unmodified upstream Git checkout pinned to commit `ee1e02054de7e70339ee43f25a3efb5885c18350`.
- `test-app/`: minimal app that was used to validate the renderer.
- `results/`: measured APK and build metadata.
- `LICENSES.md`: license and provenance reminder.

## Verified outcome
The full APK measured 78,350,738 bytes (74.72 MiB). The selective-assets APK measured 6,462,847 bytes (6.16 MiB), a 91.75% reduction. The full APK contained 75 SFCompose shard files totalling 75,658,190 uncompressed bytes. The selective APK contains three SFCompose files totalling 11,954 bytes. Its DEX remained 1,634,952 bytes, and its native libraries remain packaged for four ABIs. The ARM64 native library `libglasmio_liquid_menu_sdf.so` remains present.

The selective build did not remove the `glasmio-icons` Gradle module. It narrowed the SFCompose asset packager's source roots to `glasmio-core`, `glasmio-glass`, and the host app. This works for the icon-free probe app. It is not a universal safe setting for apps that request symbols dynamically.

## Core integration rules
1. Wrap the screen in `GlasmioTheme`.
2. Use `GlasmioBackdropHost` (or a suitable provider).
3. Put the real background in `sampledContent`.
4. Put glass surfaces and UI in `overlayContent`.
5. Never record a glass surface into the same backdrop it samples.
6. Preserve every SFCompose symbol used by static or dynamic runtime calls.
7. Keep upstream source and third-party license notices intact.

## Read first
- `ANALYSIS_AR.md`
- `upstream/Glasmio/README.md`
- `upstream/Glasmio/docs/backdrop.md`
- `upstream/Glasmio/docs/native-materials.md`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/GlassBackdrop.kt`
- `upstream/Glasmio/glasmio-glass/src/main/java/io/github/neoruaa/glasmio/glass/GlassSurface.kt`
- `upstream/Glasmio/scripts/package_sfcompose.py`
- `upstream/Glasmio/glasmio-icons/build.gradle.kts`

## Instructions for an AI coding agent
You are modifying an Android Jetpack Compose application using Glasmio 0.1.8. Treat `upstream/Glasmio/` as the source of truth. Read the actual API before writing code; do not invent symbols or overloads. Preserve the backdrop sampling boundary. Do not remove `glasmio-icons` from the dependency graph just to shrink the app. If optimizing assets, modify only the symbol-selection inputs and retain all runtime-requested names. After each change, build a Release APK, inspect the APK entries and exact byte size, verify native libraries and SFCompose assets, and report actual results. Do not claim device validation unless a user has installed and tested that build.

Glasmio is an independent Android implementation inspired by iOS Liquid Glass; it is not Apple's framework and does not execute Apple's Metal binaries. Review the upstream license and third-party notices before redistribution.
