# ik.

An experimental Android input method with an iOS 26-inspired Liquid Glass keyboard UI, powered by the real Glasmio Compose renderer.

## Current prototype
- Android InputMethodService registered as **ik.**
- QWERTY layout with shift, delete, numbers/symbols, comma, period, space, and enter.
- Glasmio glass surfaces for the keyboard controls.
- Lightweight selective SFCompose asset packaging.
- GitHub Actions release APK build.

## Build
Open the Actions tab and run **ik. keyboard APK**, or push a commit to the `ik-keyboard` branch.

## Notes
This is an early test build. The current design is a first pass; sizing, actual-device IME lifecycle, input behavior, and glass rendering still need validation on a physical Android device.
