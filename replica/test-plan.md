# Test plan

## Automated/static checks
- Parse Android manifest XML and design-token JSON.
- Check Java/C++ source delimiters and required feature entry points.
- Verify TFLite model tensor contract validation and memory output cap.
- Verify CMake links Android Vulkan loader and JNI target.
- Verify archive integrity.

## Device tests still required
- Install on Vivo Y19s (6 GB RAM), open Enhance, import a compatible float32 NHWC SR model, run 2x model inference, export and compare quality/memory/thermal behavior.
- Run Vulkan probe and record device/API/compute queue. Do not interpret a positive probe as an active GPU compute backend.
- Select two adjacent video frames, generate midpoint, inspect ghosting and export.
- Repeat under memory pressure and verify activity recreation/cancellation behavior.

## Acceptance boundaries
- AI SR passes only with a real compatible model and output inspection.
- Vulkan acceleration passes only after a compute shader is wired to a real image operation and benchmarked against CPU.
- AI frame generation passes only after motion-aware model inference and video pipeline tests. The current midpoint blend is a baseline only.
