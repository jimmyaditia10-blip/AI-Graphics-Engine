# AI Graphics Engine — Android 0.5.0

Android app prototype with a dedicated installed-game picker and per-game local profiles.

## New in v0.5.0
- A second launcher entry, **AI Graphics Game Manager**, opens the installed-app/game list.
- Lists apps that expose a launcher activity, shows Android's GAME category when the app declares it, and allows selection.
- Stores the selected package and a per-game Performance / Balanced / Quality preset locally.
- Opens the selected game through its normal Android launch intent.
- The original AI Graphics Engine image-processing screen remains available.

## Important limits
The per-game preset is a local preference only. Android does not provide ordinary third-party apps with a universal API to force graphics settings inside other games. This build does not inject into games, alter their renderer, unlock FPS, or promise system-wide upscaling.

## Existing image tools
- Conventional bitmap resize and sharpening.
- Optional TensorFlow Lite CPU inference with a compatible user-imported .tflite model.
- Two-image midpoint blend baseline (not optical flow or neural frame generation).
- Vulkan capability probe only (not a Vulkan compute image-processing backend).
- Local bitmap benchmark (not game FPS).

## Build
Android SDK 35, Java 17, NDK 27.2.12479018, CMake 3.22.1, Gradle 8.9.
Run gradle --no-daemon clean assembleDebug assembleRelease, or use GitHub Actions → Android APK Build.

## Verification
The source change is committed and the CI workflow is triggered by pushes to main/master. An APK is considered built only after the workflow succeeds and the artifact exists. Device installation and game-launch tests still require a real Android device.
