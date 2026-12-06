# TLOU360 — native Xbox 360 port research

This branch is a **technical porting workspace**, not a playable copy of The Last of Us.

The aim is to investigate whether a native Xbox 360 implementation can be built with the OpenXeChain toolchain already validated in this repository. No commercial game executable, source code, models, textures, audio, dialogue, levels, or other copyrighted game data are included.

## Reality check

The original The Last of Us was released as a PlayStation 3 exclusive by Naughty Dog/Sony. An Xbox 360 XEX produced by the same compiler pipeline is only an Xbox 360 executable container; it does not convert PS3 code or assets into Xbox 360-compatible content.

A true native port requires either:
- authorized original source code and the right to port it, followed by extensive platform engineering; or
- a separate clean-room reimplementation, which is a much larger project and must use independently created code and content.

A PS3 disc image or extracted asset folder alone is not sufficient to create a native port. It can be useful for lawful format research and data-pipeline experiments, but it does not replace the game engine source.

## First engineering target

1. Keep the build reproducible with the same prebuilt OpenXeChain toolchain used by the XenonPS2 proof of concept.
2. Prove the new branch can compile and package a native Xbox 360 XEX.
3. Build the Xbox 360 platform layer: memory budget, threads/jobs, timing, filesystem, controller input, audio, graphics, and diagnostics.
4. Establish a lawful content-pipeline test using original test assets created for this project.
5. Only after a real source-code and rights path exists, scope a title-specific port.

## Current status

The platform probe compiled as PowerPC/Xbox 360 PE and was packaged by SynthXEX as XEX2. This verifies only the toolchain and container format; it has not been tested on a physical Xbox 360 and contains no graphics, sound, game code, or game assets.

- [x] Separate tlou360-native-port-research branch created.
- [x] Technical feasibility and architecture notes added.
- [x] New branch XEX build verified in CI (run 47694357021; artifact TLOU360-Platform-Probe).
- [ ] Native graphics/input/audio runtime.
- [ ] Any game-specific code or content (not present).

See porting feasibility (docs/PORTING_FEASIBILITY.md) and architecture (docs/PORT_ARCHITECTURE.md).
