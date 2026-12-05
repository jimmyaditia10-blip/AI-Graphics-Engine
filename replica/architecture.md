# Architecture — AI Graphics Engine 0.2.0

## Stack
- Native Android Java Activity: minimal dependency footprint and direct Android platform APIs.
- Android Storage Access Framework: user-selected image input without broad storage permission.
- Bitmap API: portable CPU fallback for current resize/sharpen pipeline.
- SharedPreferences: small local game-profile notes.
- Single-thread ExecutorService: keep image decode, processing and benchmark work off the UI thread.

## Data model
- GameProfile: key = game display name; value = free-form notes. Stored locally in SharedPreferences.
- ImageJob: source Bitmap, scale factor (1.5× or 2×), output cap (2560 px), sharpen strength (0.65), result Bitmap, elapsed milliseconds. In-memory only.
- BenchmarkResult: pass count, elapsed milliseconds, average milliseconds per pass. In-memory only.

## Processing constraints
- Decode bounds first and sample input so its largest dimension is at most 1536 px.
- Cap output's largest dimension at 2560 px.
- Sharpen with three scanline buffers rather than allocating full-frame source and destination integer arrays.
- Run processing on one worker thread; update views on the UI thread.
- Report OOM as a recoverable failure; do not label conventional interpolation/sharpening as AI.

## Build order
1. Shell and local core loop.
2. Memory-safe image pipeline and export.
3. Profiles and benchmark.
4. Device testing and performance tuning.
5. Optional neural model only after measuring RAM, latency and thermal behaviour.

## Platform boundary
No non-root Android API is used to inject into arbitrary third-party game renderers. MediaProjection, if added later, must be user-consented screen capture and must not be described as low-latency GPU injection.
