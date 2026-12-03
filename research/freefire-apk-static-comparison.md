# Free Fire APK static comparison

Date: 2026-12-03  
Scope: static inspection of the two APK files supplied in the conversation. Neither APK was installed or executed.

## Executive findings

The 451.85 MB APK is not a byte-for-byte copy of Free Fire 1.26.1 with extra maps. It is a repackaged build whose manifest identifies it as version 1.28.0, with embedded game data marked 1.28.1. The 64.95 MB APK identifies as version 1.26.1 and explicitly has Unity's `useObb=True` setting, indicating that the APK expects expansion data outside the APK.

The recovered package also contains a custom launch/integrity layer and references a versioned external service on a fixed IP/port. This is strong evidence of client-side changes beyond simply bundling assets. Static strings alone do not prove which exact service handles login, matchmaking, or gameplay.

## File fingerprints and structure

| Finding | Recovered APK | Original APK |
|---|---:|---:|
| File size | 451,850,340 bytes | 64,951,721 bytes |
| SHA-256 | `0172f5359b99c8d01a6deadc6c48291dade7a892351fcde58250fabe02a1dc7e` | `2a6d0bf4abf9a4f6233544f3312e735815fa5534d8d6362aa4c81c4efe5674bd` |
| ZIP entries | 22,759 | 794 |
| Uncompressed ZIP contents | 1,035,977,302 bytes | 192,370,289 bytes |
| ZIP integrity test | passed | passed |

The recovered APK contains 21,924 entries under `assets/bin/Data/` (about 853 MB uncompressed). The 1.26.1 APK contains only 26 entries there (about 26 MB uncompressed). This is a major part of the size difference.

## Versions, package identity and launch flow

### Recovered APK

- Manifest package: `com.dts.privateprojectth`
- Manifest version: `1.28.0`
- Version code: `2019031820`
- Target SDK: 28
- Unity data file `assets/android/versioninfo`: `1.28.1 / 21`
- Unity setting: `useObb=False`
- Declares `com.dts.freefireth.FFMainActivity`, but that activity is not exported.
- Launcher activity is an added `anticheatclaude.android.PortaoActivity`.
- Adds a `networkSecurityConfig` resource that explicitly sets `cleartextTrafficPermitted=True` in its base configuration, and adds `FOREGROUND_SERVICE` permission.
- `allowBackup=False`.

### Original Free Fire 1.26.1 APK

- Manifest package: `com.dts.freefireth`
- Manifest version: `1.26.1`
- Version code: `2019011720`
- Target SDK: 26
- Unity setting: `useObb=True`
- Launcher activity is `com.dts.freefireth.FFMainActivity`.
- No custom `PortaoActivity` was found in its DEX files.
- No manifest `networkSecurityConfig` reference was found.
- `allowBackup=True`.

**Practical implication before the OBB arrived:** the 1.26.1 APK is a base APK that expects external expansion data. The matching OBB has now been supplied and validated; see the next section. Missing OBB is therefore no longer the leading explanation, provided Android has the OBB installed in the correct expansion directory.


## Matching OBB supplied and validated

The file `main.2019011720.com.dts.freefireth.obb` has now been supplied and inspected.

| OBB check | Result |
|---|---|
| File size | 372,350,383 bytes |
| SHA-256 | `f38f1237e93ffd060ab5a3ace743f3f1fb774d84856ff3512cad36ae3df49083` |
| ZIP/OBB integrity | passed full decompression and CRC test |
| Entries | 22,315 |
| Uncompressed contents | 838,942,410 bytes |
| Compressed size reported by ZIP central directory | 368,322,059 bytes |
| `assets/android/versioninfo` | `1.26.1 / 17` |
| `assets/android/fileinfo` | 8 metadata records |
| Unity data entries | 22,304 under `assets/bin/Data/` |

This OBB matches the original APK identity in its filename: version code `2019011720` and package `com.dts.freefireth`. The APK's own Unity `settings.xml` says `useObb=True`, and its manifest declares version `1.26.1` / version code `2019011720`. The OBB version metadata also says `1.26.1`.

### Updated size comparison

The correct comparison is not 451.85 MB versus 64.95 MB alone. The 1.26.1 installation consists of both the APK and its OBB:

- 1.26.1 APK + OBB: **437,302,104 bytes** combined.
- Recovered APK: **451,850,340 bytes**.
- Combined uncompressed APK + OBB contents for 1.26.1: **1,031,312,699 bytes**.
- Recovered APK uncompressed contents: **1,035,977,302 bytes**.

So the two distributions are surprisingly close in total footprint once the OBB is counted. The large standalone-APK size difference is primarily a packaging/layout difference, not evidence that 1.26.1 is missing most of its maps or assets.

**Updated conclusion:** the correct expansion file is present, readable and internally consistent with the 1.26.1 APK. This removes a major installation-completeness uncertainty. It does not prove that the OBB is placed correctly on the Android device or that the game's remote services are available; it also does not explain server-side login or matchmaking failures.

## What changed in the recovered client

The recovered APK has a different package ID and a different signing identity. Its signing certificate is self-signed with subject `C=BR, O=study, CN=ff`; the original APK is signed with a certificate identifying Google Inc. (Android). The recovered package therefore is not the original Google Play-signed binary.

The recovered APK adds a sizeable DEX module under `anticheatclaude`. Its class and method names indicate a launch gate and integrity checks involving build identity, package/signature identity, file/library hashes, process maps and memory state. The launcher activity is routed through this module before the original game activity. This module is custom to the recovered APK; it is not present in the uploaded 1.26.1 APK.

The two APKs share many Unity and SDK libraries, but their `libil2cpp.so`, `global-metadata.dat`, Java DEX files and several support libraries differ. The game code is therefore not identical between the two versions.

## Network configuration clues

Static string inspection found these broad differences:

- The original 1.26.1 DEX contains Garena authentication/service hostname references, including `connect.garena.com`, `connect.garenanow.com` and `sso.garena.com`.
- The recovered DEX and Unity metadata contain references to a fixed numeric host on port `18000`, plus a version namespace `v128`. The Java DEX also contains app-information and feedback route strings on that host.
- The recovered DEX contains a custom online integrity-check component with challenge, rules and report concepts. Its added Java module includes build/package/signature identity checks and file/library/process/memory-integrity components.
- The numeric host has been intentionally redacted from this report because it belongs to a third-party private service.

These are static references, not proof of successful live requests. In particular, they do not establish that the same host serves authentication, lobby, matchmaking and live game traffic. Confirming those roles would require authorized runtime observation or documentation from the service operator.

## What this establishes — and what it does not

Established from the supplied files:
1. The recovered APK is a modified/repackaged 1.28.0 build with data marked 1.28.1, not version 1.26.1.
2. It embeds a much larger Unity resource set and disables OBB use; the 1.26.1 APK expects OBB expansion data.
3. The recovered APK has a custom launcher/integrity layer and a different signing certificate/package ID.
4. Its static network references differ from the 1.26.1 APK and include a fixed-host, port-18000, v128 service reference.

Not established:
1. Whether that host is the game backend, an update/config service, an integrity service, or a combination.
2. The request/response protocol, authentication rules, session model or gameplay transport.
3. Whether the 1.26.1 backend protocol is compatible with the service referenced by the recovered build.
4. Whether the recovered APK's assets can be used by 1.26.1. The version mismatch makes that unsafe to assume.
5. Whether the 1.26.1 application can complete startup on the user's device with the supplied OBB correctly installed. Static inspection establishes a matching OBB, not successful runtime startup.

## Recommended next research step

The matching 1.26.1 OBB is now available and passes its archive integrity check. The next useful diagnostic is to confirm whether the device installs this OBB under `Android/obb/com.dts.freefireth/` and whether the game reaches its local title/loading stage before reporting a network error. Separately, review the recovered APK's added launch/integrity module and map service roles only through authorized documentation or owner-provided diagnostics. Do not assume that changing a hostname alone is sufficient to make the older client compatible.


## New symptom reported: startup shows "failed / could not download"

The user reports that after installing the 1.26.1 APK with this OBB, the game opens and then reports that a download failed.

The OBB has now been checked directly from the uploaded bytes:
- SHA-256: `f38f1237e93ffd060ab5a3ace743f3f1fb774d84856ff3512cad36ae3df49083`
- Full ZIP CRC/integrity test: passed (`unzip -tq`, exit code 0; no errors)
- `assets/android/versioninfo`: `1.26.1`, build marker `17`
- `assets/android/fileinfo` lists the expected gameassetbundles, gameentry, localization/resconf, avatar index and optional asset bundles.

The original APK's Unity settings file contains `useObb=True`. The original APK's DEX also includes the legacy Garena/Beetalk SDK components, an update manager, and the literal initialization string `Initializing Download of Application Config`. This proves that the client contains an application-configuration download path, but it does not prove that this is the exact dialog or failed request seen by the user.

### Diagnostic interpretation

The OBB archive itself is not corrupt and its internal version marker matches 1.26.1. Therefore the reported download error is not explained by a damaged OBB archive. Two possibilities remain distinct:
1. Android/game cannot locate or read the OBB because it is not installed under the exact package expansion path `Android/obb/com.dts.freefireth/main.2019011720.com.dts.freefireth.obb`.
2. The game reads local OBB data but then fails to retrieve a required online bootstrap/configuration/update resource from its legacy service infrastructure.

To distinguish these, confirm the exact on-device path (no extra nested folder) and capture the complete error screen, including when it appears. Static inspection cannot determine whether the corresponding remote endpoint is currently reachable.


## Screenshot diagnosis: startup download failure

The user supplied a screenshot showing the game splash/loading screen ("CARREGANDO...") with the dialog "Falha no download — Tentar novamente?". The failure happens before the lobby/login flow, during the loading stage.

Additional static checks on the original 1.26.1 APK:
- Its DEX string pool contains the literal `Initializing Download of Application Config`.
- Its manifest declares `com.unity3d.plugin.downloader.UnityDownloaderActivity` and `UnityDownloaderService`.
- Its OBB is marked `useObb=True` in `assets/bin/Data/settings.xml`.

Additional direct checks on the supplied OBB:
- Full CRC test passes.
- `assets/android/versioninfo` says `1.26.1 / 17`.
- `assets/android/fileinfo` lists eight logical resource groups: gameassetbundles, main/gameentry, localization/lochotfix, config/resconf, avatar/assetindexer and optionalab_1 through optionalab_3.
- Five corresponding core files exist under `assets/android/gameassetbundles/` in the OBB: gameassetbundles, gameentry, lochotfix, resconf and avatar/assetindexer. The optionalab groups are listed in metadata but are not separate files at that path.

### Assessment

The OBB is internally readable and version-matched, so a corrupt or wrong-version OBB is not supported by the evidence. The screenshot plus the APK's application-config download string and Unity downloader components point toward a startup bootstrap/config/resource download failing. This is the leading hypothesis, not a proven identification of the exact request: the generic dialog does not expose a URL, HTTP status or component name.

This screenshot does not show an authentication or matchmaking failure; it occurs earlier. It also does not establish whether the failure is caused by an unavailable legacy Garena endpoint, a CDN/asset endpoint, a local OBB path/permission issue, DNS/TLS compatibility, or a version/config mismatch.

### Most useful next diagnostic

Confirm the OBB's exact on-device location:
`/storage/emulated/0/Android/obb/com.dts.freefireth/main.2019011720.com.dts.freefireth.obb`

Then distinguish:
- If the game reports the same error with the OBB at that exact path and the device has working internet, the next step is an authorized diagnostic log (Android logcat or developer-provided logs) to identify the failed component/status code.
- If the file is nested in an extra folder, has a renamed filename, or sits under another package directory, Android/game expansion lookup may not find it.

No server protocol, authentication bypass, anti-cheat bypass or private service emulation was attempted.


## Recovered APK: likely first-launch content download

The recovered APK's `assets/android/fileinfo` contains 37 resource records:
- 27 entries marked `True` match 27 files present under `assets/android/gameassetbundles/` inside the APK (5,814,837 bytes total).
- 10 entries named `optionalab_1` through `optionalab_10` are marked `False` and have no corresponding bundled file in the APK.
- Their combined listed size is **108,118,744 bytes (about 103.1 MiB / 108.1 MB)**.

The added DEX also contains a literal `Optional/android/gameassetbundles/` path marker alongside `Compulsory/android/fileinfo`, `Compulsory/android/versioninfo` and `Compulsory/android/gameassetbundles/`. This is strong static evidence that the recovered build can fetch optional Unity AssetBundles after installation and is the best candidate for the first-launch content download the user describes.

The `optionalab_N` names are generic identifiers. Static metadata does not reveal whether an individual bundle holds a map, skin, mode or another asset, nor whether all ten download at once. A runtime file listing or authorized download log from the device after the download would identify the exact subset.

### Separate online integrity/config channel

The recovered APK also includes a custom launch/integrity module with a separate online rules/configuration channel. Its DEX references `localConfig.json` and a remote rules-fetch operation. This is separate from the ten Unity AssetBundles and appears to be small integrity/configuration data, not the large game-content package. Static inspection does not prove that this is the prompt the user accepted.

**Best-supported answer:** the first-launch download is most likely one or more of the ten optional Unity AssetBundles (`optionalab_1`–`optionalab_10`), up to about 103 MiB if all ten are fetched. This is a strong static inference, not a captured download trace.


## User reports the recovered APK's first download is about 20 MB

This approximate amount is consistent with the first two optional resource records:
- `optionalab_1`: 10,695,926 bytes (about 10.7 MB)
- `optionalab_2`: 7,610,238 bytes (about 7.6 MB)
- Combined: **18,306,164 bytes (about 18.3 MB / 17.5 MiB)**, which could reasonably be shown or remembered as roughly 20 MB.

For comparison:
- `optionalab_1` + `optionalab_2` + `optionalab_3`: 24,924,698 bytes (about 24.9 MB).
- All ten optional records: 108,118,744 bytes (about 108.1 MB / 103.1 MiB).

This makes `optionalab_1` and `optionalab_2` the best size-based candidates for the download the user saw. It is **not yet proof** that those exact two bundles were downloaded: the amount reported by the UI may be rounded, include transport overhead or reflect a different configuration/update payload. To prove the file identities we would need an authorized post-download file listing or download log from the device.


## Clarification: startup bootstrap vs optional asset bundles

The user clarified that the observed failure is during the initial "CARREGANDO..." stage, before the lobby/interface appears. The original 1.26.1 APK has the string `Initializing Download of Application Config`, so a small bootstrap/application-configuration request is a more direct candidate for this particular failure than the recovered APK's `optionalab_N` Unity bundles.

The earlier observation that `optionalab_1` + `optionalab_2` total about 18.3 MB only makes them a size-compatible candidate for the separate approximately-20-MB download that the user reports seeing in the recovered APK. It does **not** establish that the original 1.26.1 startup error concerns optional bundles, nor that the recovered APK's first download is the bootstrap required to render the lobby.

The distinction is:
1. **Bootstrap/application config:** likely a small manifest/config response required early in startup; may determine version, region, maintenance state, endpoints or which content to fetch. Its actual schema/content has not yet been established from the evidence in this report.
2. **Optional Unity AssetBundles:** additional game content identified as `optionalab_1`–`optionalab_10` in the recovered build's resource metadata. The manifest sizes do not prove which were downloaded in the user's 20-MB event.

Therefore the most defensible interpretation of the 1.26.1 screenshot is: the client fails in an early download/bootstrap stage before the lobby. The exact failed resource, URL and response status remain unknown. A generic dialog and a DEX log string are insufficient to identify the precise request. The next static-analysis focus should be the caller and surrounding method for `Initializing Download of Application Config`, plus the downloader's error-handling path; runtime logs from the device would then confirm the failing component and status.
