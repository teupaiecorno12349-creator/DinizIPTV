# Feasibility: PlayStation 3 to Xbox 360

## Executive assessment

This is not a straightforward recompile. It is a substantial engine port, and without the original source code and authorization to port it, a faithful native port cannot be produced from the PS3 game files alone.

Sony's 2013 announcement identifies The Last of Us as a Naughty Dog title released exclusively for PlayStation 3:
https://sony.mediaroom.com/2013-06-14-Award-winning-Developer-Naughty-Dog-Launches-New-IP-The-Last-of-Us-Exclusively-For-PlayStation-3

## CPU and parallel work

The PS3 Cell processor combines a PowerPC-based PPE with specialized Synergistic Processing Elements (SPEs). SPE work uses local stores and explicit data movement, rather than behaving like ordinary general-purpose CPU threads. The Xbox 360 Xenon has three general-purpose PowerPC-based CPU cores.

Consequences for a port:
- ordinary PPU/PPE code is not automatically a drop-in Xbox 360 binary: pointer width, ABI, system calls, libraries, and compiler assumptions differ;
- every SPU kernel that performs gameplay, animation, geometry, decompression, or other work must be understood and rewritten for Xenon's cores/VMX128 or another Xbox 360 path;
- the job scheduler, synchronization, memory ownership, and data-transfer model must be redesigned and profiled.

A developer account of Naughty Dog's PS3-to-PS4 work describes the original game as highly optimized around Cell SPUs and notes that moving away from that architecture required rebuilding and re-optimizing engine systems:
https://megagames.com/news/naughty-dog-porting-last-us-ps3-ps4-was-hell

This is a useful warning about the scale of the task, not a direct estimate of Xbox 360 performance.

## GPU and rendering

The PS3 uses NVIDIA RSX; the Xbox 360 uses ATI/AMD Xenos. The rendering backend would need to be rebuilt for the Xbox 360 graphics API and GPU:
- translate or recreate shaders and material permutations;
- redesign render targets, depth/stencil, post-processing, lighting, shadows, and anti-aliasing;
- convert texture and vertex formats and account for tiling/swizzling and alignment;
- reproduce skinning, blend shapes, particles, foliage, terrain, and effects;
- validate visual output scene by scene.

Copying RSX command streams or shader binaries is not a native Xenos renderer.

## Memory and streaming

The PS3 has separate 256 MiB system and 256 MiB graphics memory pools. Xbox 360 has 512 MiB unified GDDR3 memory and a separate on-GPU eDRAM render-target store. Equal headline totals do not mean compatible layouts.

The port would need a new memory map, budgets for CPU and GPU resources, streaming priorities, asset lifetime rules, and render-target allocation. Memory fragmentation and peak scene usage must be measured on hardware.

## Content pipeline

Characters, environments, animation, audio, cinematics, collision, navigation, and level streaming are engine data, not just loose model files. A usable port requires loaders/converters and runtime support for the relevant formats.

This workspace must not fetch or commit unauthorized game dumps, copyrighted asset packs, leaked source, or repackaged game files. We can build parsers and converters for files the project is authorized to use, and test them with original synthetic assets.

## Required starting material

For an actual source port, the essential input is authorized engine/game source code for the PS3 version, including the relevant build scripts, platform abstraction layers, SPU source, shader source, and content pipeline. A disc dump or asset archive alone cannot reconstruct those components.

If source code is unavailable, the project must be described as a clean-room recreation, not a port. That route requires independently implemented systems and original or appropriately licensed content.

## Go/no-go gates

1. **Source and rights gate:** establish that usable source and porting rights exist. If not, do not label the work a faithful port.
2. **Platform gate:** compile and run a native Xbox 360 test title on actual hardware.
3. **Runtime gate:** verify video presentation, controller input, storage reads, audio output, and stable scheduling.
4. **Content gate:** load original test meshes, textures, animations, and audio through an Xbox 360 pipeline.
5. **Vertical-slice gate:** only after gates 1–4, attempt one small, independently verifiable slice.
