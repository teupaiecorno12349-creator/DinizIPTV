# GTA San Andreas PS2 → Xbox 360 port plan

## Scope

Initial goal: a native title on Xbox 360 that can eventually load and run authorized PS2-era San Andreas data. First performance target is 30 simulation updates per second. Avoid a PC binary compatibility layer and avoid PS2 emulation: this is intended to become a native PowerPC/Xenos implementation.

## Major compatibility gaps

### CPU and game logic
- PS2's Emotion Engine is a MIPS-derived R5900 processor with vector units; Xbox 360 is a three-core PowerPC Xenon.
- PS2 executable instructions, calling conventions, threading, timers, DMA/VIF/VU work, and platform libraries cannot be used directly.
- Recreate systems in portable C/C++ where feasible, then optimize for Xenon and VMX128.

### Graphics
- PS2 rendering uses the GS and its texture/framebuffer memory model; Xbox 360 uses Xenos, tiled resources, eDRAM render targets, and a different command interface.
- Rebuild the renderer, shader/material path, texture upload and tiling, render targets, post-processing, and presentation.
- Start with opaque static world geometry, then alpha/vegetation, vehicles, skinning, particles, lighting, weather, and effects.

### Audio
- PS2 audio uses its own sound hardware and data/playback model. Build an Xbox 360 mixer/streaming backend and convert supported source assets only where lawful.

### Memory and streaming
- San Andreas depends on streaming world sectors, models, textures, collision, animations, and audio. A 30 Hz target alone does not make the streaming budget safe.
- Set explicit memory budgets for world sectors, models, textures, collision, animation, audio, and render targets.
- Load asynchronously, pin resources in-use, and release distant sectors without stalls or fragmentation.

### Data formats
- DFF/TXD/IMG and the game's IDE/IPL/COL/IFP/SCM-style content need readers and validators.
- PS2 variants can differ from PC assets; treat every format assumption as unverified until tested against PS2 data.
- librw's upstream README lists PS2 DFF/TXD reading support, but also notes unsupported pre-instanced PS2 DFF cases and no BSP implementation. That limitation needs a compatibility test suite.
- No copyrighted commercial game data belongs in this repository. Tests should start with synthetic assets or content the project is authorized to process.

## 30 Hz timing policy

- Use a monotonic hardware clock, not the number of render-loop iterations.
- Simulation update interval is exactly 1/30 second, represented in microsecond-rate units to avoid a truncated 33,333 µs step.
- Input is sampled at a defined point before each simulation update.
- Rendering is decoupled from simulation. The first gameplay milestone may render once per simulation tick; later, a 60 Hz vblank can present the latest completed 30 Hz state twice.
- Clamp excessive wall-clock deltas and cap catch-up updates to avoid a spiral of death. Record dropped simulation ticks in diagnostics; do not silently hide them.
- Do not claim 30 FPS until the Xenos presentation loop is synchronized to display timing and measured on real hardware.

## Milestones

1. Build foundation: deterministic 30 Hz scheduler, host tests, Xbox 360 cross-compile and XEX packaging.
2. Console runtime: monotonic time, waits, controller polling, safe exit, diagnostics.
3. Graphics bring-up: initialize Xenos, clear/present at 720p or a lower fallback, then draw a textured triangle/quad and a static test mesh.
4. Asset pipeline: test IMG/IDE/IPL/COL and PS2 DFF/TXD readers on synthetic fixtures, then authorized PS2 assets; document per-format differences.
5. World streaming: load a small region, render LODs, collision, and unload behind the camera.
6. Character/vehicles: skeletal animation, player movement, vehicle handling and camera.
7. Gameplay/audio: scripts, missions, weapons, pedestrians, traffic, radio, sound effects.
8. Performance/compatibility: memory ceilings, frame-time captures, long-session stability, and 30 Hz hardware verification.

## Toolchain decision

OpenXeChain has already produced a valid Xbox 360 XEX in this repository, so it is used for the small initial compiler/packager check. For actual graphics, input, audio, and presentation, evaluate/integrate xsdk: its public repository documents a native Xenos GPU layer, controller APIs, audio, storage, logging, and vblank-paced 720p presentation tested on RGH hardware. Do not infer that the OpenXeChain smoke-test alone supplies these runtime services.
