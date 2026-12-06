# GTA SA PS2 → Xbox 360

Dedicated workspace for a native Xbox 360 port/reimplementation targeting original PS2-era San Andreas content, starting with a 30 Hz (30 FPS) simulation target.

This is not an emulator and contains no Rockstar source code, executable, game data, models, textures, audio, videos, or missions. Use only game files and source material that you are authorized to use.

## First target

- Native Xbox 360 XEX title.
- Stable 30 Hz simulation/update loop.
- Platform layer for Xenos graphics, Xbox 360 controller, storage/streaming, audio, and diagnostics.
- RenderWare asset loading/conversion for authorized PS2 DFF/TXD/IMG data.
- Streaming and memory budgets that fit the 360.
- First in-console milestone: display a frame, navigate a basic test scene, read a small test asset, and play a test sound.

## Why this is not a simple recompile

The PS2 game executable is MIPS/R5900 code, while Xbox 360 executes PowerPC code. PS2 graphics and audio paths also target different hardware. The engine must be ported/reimplemented and its data pipeline adapted; a disc image alone is not source code.

## Existing open-source research

- openSA is MIT-licensed C++ reimplementation work with data loading and streaming, but its own status says it is still an early-stage viewer/data layer, not a playable game. Its reference target is the PC 1.0 US executable, so it is a reference and possible donor of separable components, not a finished PS2 port.
- librw states that it can read PS2 DFF/TXD formats, with limitations (not all pre-instanced PS2 DFFs and no BSP support). This is a promising asset-format starting point, not a guarantee every PS2 asset will work.
- xsdk is a public MIT Xbox 360 homebrew SDK with native Xenos GPU, input, audio, storage, and vblank-paced presentation facilities. It is a stronger candidate for the actual console runtime layer than a compiler/packer-only pipeline. The first stage here still reuses the already-validated OpenXeChain toolchain to keep the initial build small and reproducible.

## Current status

- [x] Dedicated branch created.
- [x] Fixed 30 Hz clock/simulation scheduler implemented as portable C.
- [x] Host-side timing tests added and passed in CI.
- [x] Scheduler compiled for Xbox 360 and XEX packaged in CI (run 47695738302).
- [ ] Real Xbox 360 timer and wait/sleep integration.
- [ ] Xenos renderer, controller, storage, and audio backends.
- [ ] PS2-specific asset compatibility tests.
- [ ] Playable world/gameplay systems.

## Latest build verification

GitHub Actions run 47695738302 completed successfully. The host test printed `GTA SA 30 Hz frame-clock tests passed`; the PE was PowerPC/Xbox 360 (`machine 0x01F2`, subsystem `0x000E`), the XEX header magic was `XEX2`, and the XEX SHA-256 was `a6aaf41edf5f4977e5e77deb166064ba913c388493c976e80e49ae6ebf24d70c`. This verifies compilation and packaging only. The XEX has not been tested on a physical console and is not a game build.

Build page: https://github.com/teupaiecorno12349-creator/DinizIPTV/actions/runs/47695738302

## Layout

- gtasa360/src/frame_clock.*: deterministic 30 Hz update scheduler (portable, no platform calls).
- gtasa360/src/platform_probe.c: XEX packaging probe that exercises the scheduler with synthetic time; it is not gameplay.
- gtasa360/tests/frame_clock_test.c: host tests for rate, jitter, catch-up and reset.
- gtasa360/docs/PORTING_PLAN.md: technical work plan and constraints.

The 30 Hz scheduler is not a claim that the console is already rendering at 30 FPS. Real frame pacing, presentation, and performance have to be integrated and measured on the RGH Xbox 360.
