# Product recon — AI Graphics Engine Android

## Scope
- Platform: native Android app, no root.
- Core loop: import a local image → process locally → inspect output → save output.
- Secondary loops: save per-game notes and run a repeatable local image-processing benchmark.
- Audience: Android users who want transparent, on-device image enhancement experiments.

## Screen inventory
| ID | Screen | Purpose | Key states |
|---|---|---|---|
| S01 | Dashboard | Explain capabilities and limits; show device identity | loaded, telemetry unavailable |
| S02 | Image enhancement | Import, resize, sharpen, preview and export | empty, loading, processing, success, error, low memory |
| S03 | Frame generation | Explain current status and future offline-video scope | not implemented |
| S04 | Game profiles | Save and view local per-game notes | empty, saved, invalid name |
| S05 | Benchmark | Measure local bitmap pipeline | ready, running, result, low memory |

## User flows
- F01 Image flow: S02 choose image → decode at bounded resolution → process → preview → save PNG.
- F02 Profile flow: S04 enter game name and notes → save locally → view saved profiles.
- F03 Benchmark flow: S05 run fixed bitmap workload → show elapsed time and average per pass.

## Feature matrix
| Feature | Priority | Status | Notes |
|---|---|---|---|
| Native Android shell | must | yes | Java Activity |
| Import image via SAF | must | yes | ACTION_OPEN_DOCUMENT |
| Bounded image decode | must | yes | sample to max 1536 px dimension |
| Conventional resize/sharpen | must | yes | row-buffer processing, max output 2560 px |
| Export PNG | must | yes | MediaStore Pictures folder |
| Local game profiles | should | yes | SharedPreferences |
| Repeatable bitmap benchmark | should | yes | not game FPS |
| Neural super-resolution | could | no | future model integration |
| Motion-aware frame interpolation | could | no | future offline video experiment |
| Arbitrary system-wide game injection | skip | no | unavailable to ordinary non-root app |
| DLSS / DLSS 5 | skip | no | NVIDIA hardware and game integration required |

## Out of scope
System-wide rendering interception, arbitrary game FPS modification, NVIDIA DLSS, proprietary game integration, cloud processing, account creation and paid APIs.
