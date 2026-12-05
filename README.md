# AI Graphics Engine — Android 0.4.0

Offline Android image-processing prototype. This is **not** a system-wide game graphics injector and does not claim to increase FPS in arbitrary games.

## Features available in the app
- Import an image using Android's Storage Access Framework.
- Conventional 1.5×/2× bitmap resize and edge sharpening (works without an AI model).
- Optional TensorFlow Lite CPU inference using a user-imported compatible SR model.
- Two-image midpoint blend as a frame-pipeline baseline (not optical flow or AI frame generation).
- Native Vulkan capability probe (not a Vulkan processing backend).
- Local game notes and bitmap benchmark.
- PNG export to the device media library.

## AI SR model contract
Import a `.tflite` model with fixed float32 NHWC RGB input `[1,H,W,3]`, float32 NHWC RGB output `[1,H2,W2,3]`, normalized input/output values in `[0,1]`. The app caps model input at 2 megapixels, output at 4 megapixels, and model file size at 512 MB. Models with quantized tensors, dynamic shapes, different normalization, or non-RGB channels are not supported by this adapter. No model is bundled; no AI SR result is claimed until a compatible model is imported and tested.

## Frame baseline
The midpoint tool blends matching image coordinates and uses row buffers to limit temporary memory. It cannot synthesize motion-correct intermediate frames and cannot be applied to a game's live frame stream.

## Vulkan status
The native module checks whether a Vulkan physical device and compute-capable queue are exposed. It does not dispatch a compute shader or accelerate image processing.

## Device and OS constraints
Minimum Android 8.0 (API 26), target/compile SDK 35, Java 17 build toolchain, Android NDK 27.2.12479018, CMake 3.22.1. Native ABIs: arm64-v8a and armeabi-v7a. No root or broad storage permission is required.

Ordinary third-party Android apps cannot intercept arbitrary games' rendering pipelines. System-wide game upscaling/frame generation would require OEM/game integration or privileged/root-level graphics hooks and is outside this no-root app's capabilities.

## Build
Open this folder in Android Studio with Android SDK 35, NDK 27.2.12479018 and CMake 3.22.1 installed. Or run:

```bash
gradle --no-daemon clean assembleDebug assembleRelease
```

The included `.github/workflows/android-build.yml` builds debug and unsigned release APKs on GitHub Actions and uploads them as an artifact. Trigger it by pushing this project to a GitHub repository (branch `main`/`master`) or using **Actions → Android APK Build → Run workflow**. The debug APK is installable for testing; the release APK is unsigned and is not a distributable signed release.

## Current verification status
The source archive can be inspected and checked for structural consistency here, but this execution environment has no Android SDK, NDK, Gradle installation, or outbound DNS/network access. Therefore **no APK has been compiled or device-tested in this session**. Do not treat the source ZIP as an APK. A real build is accepted only after the GitHub Actions job succeeds and the resulting debug APK installs and passes device tests.

