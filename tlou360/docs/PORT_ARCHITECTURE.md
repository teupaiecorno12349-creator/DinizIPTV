# Native Xbox 360 runtime architecture

This describes the structure needed for a legitimate native port. It is a target design, not a claim that these subsystems are implemented.

## Layer boundaries

- **Platform/XEX:** process entry, kernel-facing services, paths, timing, error reporting, title lifecycle.
- **Memory:** explicit arenas/pools for permanent data, level data, transient frame data, audio, and GPU resources.
- **Jobs:** worker queues and synchronization designed for three Xenon cores; no assumption that PS3 SPUs exist.
- **Graphics/Xenos:** resource creation, shader/material system, render graph, texture upload, render-target management, presentation.
- **Input:** Xbox 360 controller polling, button mapping, analog dead zones, edge/repeat handling.
- **Audio:** voice allocation, streaming, mixing, spatialization, and graceful handling of missing assets.
- **Storage/content:** asynchronous reads, decompression, archive parsing, streaming cache, asset validation.
- **Game systems:** animation, physics, AI, gameplay, UI, world/level logic. These cannot be filled in by the XEX packager.
- **Diagnostics:** log ring buffer, memory statistics, frame timing, job timing, file-read statistics, crash marker.

## Rules

- Do not let game systems call platform APIs directly; use narrow interfaces.
- Do not assume PS3 addresses, DMA, SPU local-store behavior, RSX formats, or PS3 library calls exist on Xbox 360.
- Keep all platform resources behind Xbox 360 implementations.
- Every asset conversion must be reproducible and carry source/format metadata.
- Use original synthetic test assets until a lawful, authorized content set is available.
- Measure memory and frame time on the actual RGH Xbox 360; desktop CI is not a substitute.

## Vertical-slice order

1. XEX starts and writes a boot diagnostic.
2. Xbox 360 graphics path clears and presents a frame.
3. Controller can move a focus marker.
4. Storage reads a small test archive.
5. Renderer draws an original test mesh with a texture.
6. Audio plays an original short test sound.
7. Streaming test loads/unloads several synthetic scene chunks.
8. Only then integrate title-specific systems if source and rights are available.
