# KazeXor Patches — Provenance, Originality & Classification Ledger

> **Focused 4-App Portfolio:** **4 Applications · 378 Patches · 4 Extension Modules + `shared-ui` + `native/kxguard/`** (`0` upstream-modified Kotlin/Java/C sources, `0` prebuilt third-party binaries, `0/378` exact patch-name collisions across 332 tracked external repos; 100% clean-room KazeXor)  
> **Upstream Repository Directory:** [`docs/UPSTREAM.md`](UPSTREAM.md) · **Legal Notices:** [`NOTICE`](../NOTICE) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md)

This document records the code-level provenance audit of every retained module in KazeXor Patches. It distinguishes independently developed KazeXor code from attributed open-source derivatives and framework infrastructure, and records the permanent removal of all 15 overlapping third-party app suites (`953` patches removed) plus 30 earlier consolidated apps.

---

## 1. Classification Taxonomy

| Class | Meaning | Distribution Eligibility |
| :---: | :--- | :--- |
| **A** | **Independently developed KazeXor implementation** — original architecture, user problem, and source code authored in this repository. | Eligible |
| **B** | **Attributed derivative with substantial improvements** — derived from GPL-3.0-compatible community work, credited with upstream repository links, and substantially modified (zero hardcoded R8/Redex names, live toggles, structural bug fixes, API 26+ / D8 safety hardening, policy curation). | Eligible |
| **C** | **Legitimately reused framework infrastructure** — Morphe Patcher toolchain, MicroG-RE integration, and third-party libraries/datasets used under their original licenses. | Eligible |
| **D** | **Overlapping multi-app bundles, unjustified copies, or minor derivatives** — overlapping community apps or code without independent differentiation. | **Excluded / Removed** |
| **E** | **Unknown or insufficiently verified provenance** — unlicensed (`NONE`/`NOASSERTION`) or unverified origin. | **Excluded / Removed** |

---

## 2. Class A — Independently Developed KazeXor Infrastructure & Flagship Implementations

### 2.1 Shared Cross-App Platform (`shared-ui/` & `patches/.../shared/`)

| Component | Source Evidence | Problem Solved & Original Implementation | Verification Status |
| :--- | :--- | :--- | :--- |
| **Aurora X0R v4.0 Design System** | `shared-ui/src/main/java/app/zaxor/aurora/AuroraGraphics.java` (1,120 LOC), `AuroraComponents.java` (1,289 LOC), `AuroraThemeStudioDialog.java` (1,143 LOC), `AuroraPerformanceGovernor.java` (186 LOC), `AuroraConfig.java` (1,166 LOC) | Provides a unified, live-toggleable in-app control hub across all 4 apps without root or Xposed: `0.25x` quarter-resolution AGSL `RuntimeShader` with zero-allocation `RadialGradient` fallback on Android 8–12, GPU blur driver probe for Android 17+, 14 WCAG 2.2 AA themes, thermal/frame-budget governor, and `X0R1` CRC32 theme share codes. | `PASS` (`:shared-ui:test`, `aurora_performance_gate.py`, AnimalSniffer API 26, Android 15 physical QA) |
| **222-Language Offline Localization Engine** | `AuroraGlobalStrings.java` (8,790 LOC), `AuroraLocaleRegistry.java` (293 LOC), `AuroraLocaleSearchEngine.java` (270 LOC), `AuroraLanguagePackManager.java` (243 LOC), `AuroraI18n.java` (474 LOC) | Translates Patch Settings across 222 distinct languages + 26 regional/script variants (248 locales, 17 RTL, 50,592 strings) with diacritic-free multi-script offline search, BiDi isolation (`\u2066...\u2069`), and strict host-app locale isolation. References Unicode CLDR metadata (Unicode License v3). | `PASS` (`localization_quality_gate.py --strict`, `translation_review_gate.py`, 0 errors) |
| **Smart Support Center & `AuroraRedactor`** | `AuroraSupportCenterDialog.java` (1,074 LOC), `AuroraDiagnosticReport.java` (935 LOC), `AuroraRedactor.java` (218 LOC) | Offline-capable crash/exit diagnostics (`ApplicationExitInfo` API 30+), Safe Recovery Mode, TXT/JSON/ZIP export, and linear `O(N)` regex-safe PII/token/cookie scrubber with zero background telemetry. | `PASS` (`support_center_gate.py --strict` 4/4 apps, `test_diagnostic_processor.py`) |
| **D8 `RETURN_VOID` Register Safety Guards** | `patches/src/main/kotlin/app/zaxor/patches/shared/ReturnVoidSafety.kt` (96 LOC), `ReturnHookSafety.kt` (33 LOC) | Statically inspects DEX instruction register liveness to prevent D8/R8 parameter-register clobbering (`VerifyError`) when injecting hooks before `RETURN_VOID`. | `PASS` (`ReturnVoidSafetyTest.kt`, `verify_return_hooks_audit.py --strict`) |

### 2.2 Independently Developed Application Modules

| Application | Original KazeXor Source Files | Independent Technical Contribution | Verification Status |
| :--- | :--- | :--- | :--- |
| **Zalo** *(141-patch clean-room suite)* | `PrismBackdropSampler.java`, `PrismOpticsRenderer.java`, `FrostedGlassSurface.java`, `ZaloMicroGSupport.java`, `MapsMicroG.java`, `MapsLocationSource.java`, `PhishingLinkGuardPatch.kt`, `ChatEntityExtractorPatch.kt`, `ImageOcrPatch.kt`, `OledNightDimmerPatch.kt`, `JavaAudioCaptureSession.java` | Clean-room KazeXor PrismGlass Cauchy-dispersion AGSL renderer (replacing MIT `Liquid-Glass-Android`), zero-register-bloat microG Drive/Maps bridges (`BridgePhase` state machine + `IBinder.DeathRecipient`), consolidated Voice Note Tools (`142 -> 141`), SSRF-hardened `HEAD`-only phishing guard, offline entity extractor, OCR/VietQR, OLED Night Dimmer, and pure-Java call capture (`#6`). | `PASS` (Gradle + `ZaloPrismGlassTest` + `MapsLocationSourceTest` + `ZaloExtensionSyncTest`) |
| **Locket Widget** *(132-patch clean-room suite)* | `Wave9HermesRewriter.kt`, `LocketUsernameLookup.java`, `LocketAccentColorEngine.java`, `LocketMediaListenerService.java`, `ProCameraStudioPatch.kt`, `CustomLut3DStudioPatch.kt`, `BurstPhotoboothPatch.kt`, `ProColorToneStudioPatch.kt`, `LocketWrappedStatsPatch.kt`, `StoryCardStudioPatch.kt`, `VipWidgetStudioPatch.kt`, `AppIconStudioPatch.kt`, AVC transcoder (`123f177b`) | Unified single `NotificationListenerService` (`133 -> 132`), purged dead Section-19 `KeepDeletedMoments`, clean-room WCAG-contrast `LocketAccentColorEngine`, TTL LRU + JSON-tree `LocketUsernameLookup`, clean-room HBC v96 rewriters, 22 interactive Camera/Color/LUT/Photobooth/Wrapped/Story Card studios, and empirical HEVC-to-AVC upload transcoding. | `PASS` (Gradle + `LocketCleanRoomTest` + `LocketFuncAudit126KotlinTest` + `ExtensionSyncTest`) |
| **Netflix** *(71-patch clean-room suite + clean-room `libkxguard.so`)* | `native/kxguard/` (`kxguard.c`, `kx_a64_reloc.h`, `kx_policy.h`, `build_kxguard.py`), `NetflixPolicyBinder.kt`, `NetflixGenreCatalog.java`, `kazexor_genre_catalog.json` (263 genres / 12 groups), `NetflixAutoSkipper.java`, `NetflixRotationLock.java`, MX-Player gesture controller, A-B loop, WCAG subtitle backdrop, Cinema Audio DSP, thermal governor | Replaced prebuilt upstream `libnfkill.so` (`And64InlineHook`) with KazeXor's clean-room W^X 16 KB BTI/PAC AArch64 `libkxguard.so` (live-verified on physical Android 15 ARM64 `49d8c506`: `8/8` near hooks, `rwx_maps=0`); consolidated 3 duplicate Wave V patches (`74 -> 71`), replaced upstream TSV with structured JSON catalog, clean-room `NetflixPolicyBinder`, cached-reflection `NetflixAutoSkipper`, and unified `OrientationRecord` state machine. | `PASS` (Gradle + `test_kxguard_host.c` + physical Android 15 `49d8c506` ARM64 self-test + `NetflixCleanRoomTest` + `NetflixExtensionSyncTest`) |
| **Google Photos** *(34-patch zero-bloat suite)* | `PhotosPatchKernel.kt`, `PhotosDeviceProfileEngine.java` (wait-free `volatile` Auto 4K XL + `Media3`/`ExoPlayer`/`WorkManager` codec isolation), `PhotosTimelineSqlRewriter.java` (finite-state SQLite lexical tokenizer), lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hooks, PBKDF2-100k App Lock, Aurora X0R v4.0 hub | Pruned 21 bloat/placebo/blind-heuristic patches (`55 -> 34`), added wait-free `PhotosDeviceProfileEngine` (`Auto 4K XL` default, `#66`) with automatic 2016–2099 generation-flag suppression, all-3 `PackageManager` API hooks, and `Media3`/`ExoPlayer`/`CameraX`/`WorkManager` hardware codec isolation + 10 GiB 4K default cap. | `PASS` (Gradle + 80k-op concurrent `PhotosDeviceProfileEngineTest` + `PhotosSqlTokenizerRewriterTest` + `PhotosExtensionSyncTest` + `PhotosExtensionLogicTest`) |

---

## 3. Class B & C — Retained Prebuilt Binary, Framework & Historical Inspiration Attribution

All `31` previously upstream-derived Kotlin/Java source files across Zalo, Google Photos, Netflix, and Locket Widget, plus the previously bundled `libnfkill.so` native binary and `PatchListGenerator.kt` template, have been completely replaced by clean-room KazeXor implementations (`modified_by=0`, `0` third-party prebuilt binaries verified by `scripts/provenance_attribution_gate.py --strict` and `NetflixExtensionSyncTest`). Full ecosystem research inspirations and historical attributions are preserved transparently below and in [`docs/UPSTREAM.md`](UPSTREAM.md):

| Application | Retained Prebuilt / Ecosystem Reference | Clean-Room KazeXor Replacement & Consolidation |
| :--- | :--- | :--- |
| **Zalo** (`141p`, `-1` dup) | Ecosystem research references (`Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, etc.; `QWEA0/Liquid-Glass-Android` replaced) | Replaced MIT `Liquid-Glass-Android` with KazeXor `PrismBackdropSampler`/`PrismOpticsRenderer`/`FrostedGlassSurface`; clean-room `ZaloMicroGSupport`, `MapsMicroG`, `MapsLocationSource`; merged `Voice playback speed memory` into `Voice note tools`. |
| **Locket Widget** (`132p`, `-1` dup) | Ecosystem research references (`RyuuseiAkira/locket-patches`, `toidicakhia/morphe-app-patches`) | Unified duplicate `NotificationListenerService` (`Live Now-Playing Auto-Sync` merged into `Now Playing Music spoofer`); purged dead Section-19 `KeepDeletedMoments`; clean-room `Wave9HermesRewriter`, `LocketUsernameLookup` (LRU + JSON tree), `LocketAccentColorEngine` (WCAG contrast). |
| **Netflix** (`71p`, `-3` dups) | Ecosystem research references (`semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`; legacy `libnfkill.so` & `hidden_genres.tsv` permanently replaced) | Replaced prebuilt `libnfkill.so` with clean-room W^X 16 KB BTI/PAC `libkxguard.so` (`native/kxguard/`); replaced upstream TSV with `kazexor_genre_catalog.json` (263 genres / 12 groups) + `NetflixGenreCatalog`; clean-room `NetflixPolicyBinder`, `NetflixAutoSkipper`, `NetflixRotationLock`; merged 3 Wave V duplicates. |
| **Google Photos** (`34p`, `-26` dups/bloat, `+1` clean-room `#66`) | Ecosystem research references (`Akash-Sriram/*`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`) | Pruned 21 bloat/blind-heuristic patches; replaced regex SQL rewriting with clean-room finite-state lexical tokenizer `PhotosTimelineSqlRewriter` + declarative `PhotosPatchKernel`; added wait-free `PhotosDeviceProfileEngine` (`Auto 4K XL` default + `Media3`/`ExoPlayer`/`WorkManager` codec isolation, `#66`). |

---

## 4. Class C — Reused Framework & Third-Party Libraries

- **Morphe Toolchain (`GPL-3.0`):** `MorpheApp/morphe-patcher` (`app.morphe.patches` Gradle plugin `2.1.2`) and `@MorpheApp/changelog` semantic-release plugin (catalog serialization replaced by clean-room `PatchCatalogExporter.kt`).
- **Clean-Room Native Guard (`GPL-3.0`, KazeXor Original):** `patches/src/main/resources/netflix/native/arm64-v8a/libkxguard.so` (built reproducibly from `native/kxguard/kxguard.c`, `kx_a64_reloc.h`, `kx_policy.h` via `native/kxguard/build_kxguard.py`; 16 KB `PT_LOAD`-aligned, BTI/PAC/RELRO/BIND_NOW, zero permanent `RWX` pages).
- **MicroG-RE (`Apache-2.0`):** `MorpheApp/MicroG-RE` integration for side-by-side non-root Google services on Google Photos and Zalo Drive/Maps backup.
- **Third-Party Reference Taxonomies:** `ClearURLs/Rules` (`LGPL-3.0`) and Unicode CLDR metadata (`Unicode-3.0`).

---

## 5. Class D & E Removals & Portfolio Consolidation (`v1.92.0` – `v1.96.0`)

To eliminate overlapping third-party app bundles, inflated patch counts, copied code, and policy-violating implementations, the following removals were permanently executed:

1. **15 Overlapping Community Apps Deleted (`v1.96.0`, `-953` patches):** Removed **CapCut** (`79p`), **Chess.com** (`61p`), **Discord** (`60p`), **Duolingo** (`11p`), **Facebook** (`169p`), **Facebook Lite** (`9p`), **Gmail** (`20p`), **Google Maps** (`107p` + `maps-car`), **Instagram** (`58p`), **Messenger** (`85p`), **SoundCloud** (`79p`), **Spotify** (`69p`), **Threads** (`73p`), **TikTok** (`20p`), and **Tinder** (`53p`) — along with all 16 extension modules, 7 resource directories, per-app docs, and legacy scraped registry dumps — after cross-checking against the live 777-bundle `morphe-patches.software` catalog so KazeXor does not duplicate or outrank dedicated original community authors.
2. **30-App Earlier Consolidation (`9147003e` & `1d30613d`):** Removed 29 applications in `v1.93.0` plus InShot in `v1.95.0`.
3. **Policy-Violating & Copied Patch Purges (`edb3b886`):** Removed Google Photos `photosSpoofFeaturesPatch`, all 12 copied `capcut/pro/` files, and all previously present View-Once/screenshot/paywall bypasses.
4. **Unlicensed (`NONE`/`NOASSERTION`) Exclusion:** Enforced programmatically by `scripts/feature_gap_gate.py --strict` via a positive SPDX license allowlist (`GPL-3.0`, `LGPL-3.0`, `MIT`, `Apache-2.0`, `BSD-2/3-Clause`, `ISC`, `CC0-1.0`).
