# Build log

## 0.3.0 implementation
- Added importable TensorFlow Lite super-resolution runner with explicit NHWC float32 RGB tensor contract; CPU inference only.
- Added native NDK Vulkan capability probe for instance/API/device/compute-queue discovery; no compute shader pipeline is connected yet.
- Added two-image midpoint frame blending baseline and export path.
- Added benchmark-page Vulkan probe action and UI labels that distinguish implemented baseline from future GPU/motion-aware work.
- Added TensorFlow Lite runtime dependency and CMake native target.

## Validation
- Static source, manifest, Gradle, CMake, shader-contract and archive checks only.
- Android SDK/NDK/Gradle are not installed in the execution environment; no APK build, device install, TFLite model inference, or Vulkan runtime test has been performed.
