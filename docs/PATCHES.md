# KazeXor Patches — Supported Application Guide

> **Catalog Source:** [`patches-list.json`](../patches-list.json) (`v1.94.0` baseline) · **20 Applications / 20 Package Channels · 1,384 Unique Patches**  
> **Complete Per-Patch Reference:** [`PATCHES.md`](../PATCHES.md) (auto-generated on every release from `patches-list.json`)  
> **Provenance & Originality Breakdown:** [`docs/PROVENANCE.md`](PROVENANCE.md) · [`docs/UPSTREAM.md`](UPSTREAM.md)

This guide summarizes the **20 applications** currently included in the KazeXor Patches distribution bundle, their provenance classification, declared target versions, and where to find per-app catalogs and test records.

## Classification Legend

- **A — Original (KazeXor):** Independently developed KazeXor platform or clean-room application implementation.
- **A + B — Original + Improved Derivative:** Combines substantial independently developed KazeXor features/studios with heavily refactored, attributed upstream GPL-3.0 patches.
- **B — Improved Derivative:** Adapted from attributed open-source community bundles with structural hardening (zero hardcoded R8/Redex names, live ON/OFF switches, Aurora X0R v4.0 integration, policy curation, and API 26+ / D8 safety verification).

## Shared Platform Infrastructure (All 20 Applications)

| Module | Source Path | Classification | Capabilities |
| :--- | :--- | :---: | :--- |
| **Aurora X0R v4.0 UI & Theme Studio** | `shared-ui/src/main/java/app/zaxor/aurora/` | **A** | `0.25x` AGSL `RuntimeShader` with Android 8–12 fallback, `AuroraPerformanceGovernor`, 14 WCAG 2.2 AA themes, `X0R1` CRC32 share codes, live OS theme sync. |
| **Offline 222-Language Localization Engine** | `shared-ui/` (`AuroraGlobalStrings.java`, `AuroraLocaleRegistry.java`, `AuroraLocaleSearchEngine.java`) | **A** *(CLDR v3 data)* | 222 distinct languages + 26 regional/script variants = 248 locales (17 RTL), 50,592 CI-validated Patch Settings strings, BiDi isolation, host-app locale isolation. |
| **Smart Support & Diagnostics Center** | `shared-ui/` (`AuroraSupportCenterDialog.java`, `AuroraDiagnosticReport.java`, `AuroraRedactor.java`) | **A** | API 30+ `ApplicationExitInfo` crash log, Safe Recovery Mode, linear `O(N)` PII/token redaction, TXT/JSON/ZIP diagnostic exports, zero background telemetry. |
| **D8 Return-Hook Safety Guards** | `patches/src/main/kotlin/app/zaxor/patches/shared/` | **A** | `ReturnVoidSafety.kt` and `ReturnHookSafety.kt` register-clobber guards preventing ART `VerifyError`s before `RETURN_VOID` hooks. |

## Currently Distributed Applications (20 Apps · 1,384 Patches)

### Social & Messaging

| Application | Package | Patches | Declared Target Versions | Classification | Detailed Docs |
| :--- | :--- | ---: | :--- | :---: | :--- |
| **Facebook** | `com.facebook.katana` | 169 | `589.0.0.103.55` | **B** | [Catalog](facebook/PATCH_CATALOG.md) · [Tests](facebook/TEST_RESULTS.md) · [All Patches](../PATCHES.md#facebook-comfacebookkatana) |
| **Zalo** | `com.zing.zalo` | 146 | `26.12.01` | **A + B** | [Catalog](zalo/RESEARCH_AND_CATALOG.md) · [All Patches](../PATCHES.md#zalo-comzingzalo) |
| **Locket Widget** | `com.locket.Locket` | 141 | `1.247.3`, `1.247.2`, `1.247.1` | **A + B** | [Engineering Report](LOCKET_ENGINEERING_REPORT.md) · [All Patches](../PATCHES.md#locket-widget-comlocketlocket) |
| **Messenger** | `com.facebook.orca` | 85 | `590.0.0.12.199`, `589.0.0.118.98`, `588.1.0.66.98` | **A + B** | [Catalog](messenger/PATCH_CATALOG.md) · [Tests](messenger/TEST_RESULTS.md) · [All Patches](../PATCHES.md#messenger-comfacebookorca) |
| **Threads** | `com.instagram.barcelona` | 73 | `457.0.0.57.74` | **B** | [Catalog](threads/PATCH_CATALOG.md) · [All Patches](../PATCHES.md#threads-cominstagrambarcelona) |
| **Discord** | `com.discord` | 60 | `356.11 - Stable` | **A + B** | [Catalog](discord/PATCH_CATALOG.md) · [Tests](discord/TEST_RESULTS.md) · [All Patches](../PATCHES.md#discord-comdiscord) |
| **Instagram** | `com.instagram.android` | 58 | `458.0.0.58.163`, `457.0.0.55.73` | **B** | [Catalog](instagram/PATCH_CATALOG.md) · [Tests](instagram/TEST_RESULTS.md) · [All Patches](../PATCHES.md#instagram-cominstagramandroid) |
| **Tinder** | `com.tinder` | 53 | `17.46.1`, `17.45.0` | **B** | [Catalog](tinder/PATCH_CATALOG.md) · [Tests](tinder/TEST_RESULTS.md) · [All Patches](../PATCHES.md#tinder-comtinder) |
| **Facebook Lite** | `com.facebook.lite` | 9 | `536.0.0.11.107` | **B** | [Overview](facebooklite/README.md) · [All Patches](../PATCHES.md#facebook-lite-comfacebooklite) |

### Audio, Video & Entertainment

| Application | Package | Patches | Declared Target Versions | Classification | Detailed Docs |
| :--- | :--- | ---: | :--- | :---: | :--- |
| **SoundCloud** | `com.soundcloud.android` | 79 | `2026.12.03-release` through `2026.08.26-release` | **B** | [Tests](soundcloud/TEST_RESULTS.md) · [All Patches](../PATCHES.md#soundcloud-comsoundcloudandroid) |
| **Netflix** | `com.netflix.mediaclient` | 76 | `9.88.0` – `9.95.0` *(+ experimental `9.96.0`)* | **B** | [Tests](netflix/TEST_RESULTS.md) · [All Patches](../PATCHES.md#netflix-comnetflixmediaclient) |
| **Spotify** | `com.spotify.music` | 69 | `9.2.6.2785`, `9.2.4.2659`, `9.2.4.2644` | **B** | [Catalog](spotify/PATCH_CATALOG.md) · [Tests](spotify/TEST_RESULTS.md) · [All Patches](../PATCHES.md#spotify-comspotifymusic) |
| **Chess.com** | `com.chess` | 61 | `4.10.33-googleplay` | **B** | [Catalog](chess/PATCH_CATALOG.md) · [Tests](chess/TEST_RESULTS.md) · [All Patches](../PATCHES.md#chesscom-comchess) |
| **TikTok** | `com.zhiliaoapp.musically` | 20 | `48.2.1`, `48.1.3`, `47.9.3`, `47.4.3` | **B** | [Overview](tiktok/README.md) · [All Patches](../PATCHES.md#tiktok-comzhiliaoappmusically) |

### Creative, Photo & Video Editing

| Application | Package | Patches | Declared Target Versions | Classification | Detailed Docs |
| :--- | :--- | ---: | :--- | :---: | :--- |
| **CapCut** | `com.lemon.lvoverseas` | 79 | `20.5.0`, `20.3.0`, `20.0.0` | **A** *(+ 2 B slimmers)* | [Catalog](capcut/PATCH_CATALOG.md) · [Tests](capcut/TEST_RESULTS.md) · [All Patches](../PATCHES.md#capcut-comlemonlvoverseas) |
| **Google Photos** | `com.google.android.apps.photos` | 59 | `8.3.0.1035852144` | **B** | [Catalog](photos/PATCH_CATALOG.md) · [Tests](photos/TEST_RESULTS.md) · [All Patches](../PATCHES.md#google-photos-comgoogleandroidappsphotos) |
| **InShot** | `com.camerasideas.instashot` | 9 | `2.243.1555`, `2.214.1539` | **A** | [Overview](inshot/README.md) · [All Patches](../PATCHES.md#inshot-comcamerasideasinstashot) |

### Navigation, Email & Learning

| Application | Package | Patches | Declared Target Versions | Classification | Detailed Docs |
| :--- | :--- | ---: | :--- | :---: | :--- |
| **Google Maps** | `com.google.android.apps.maps` | 107 | `26.49.00.1032234246`, `26.47.00.1022347503`, `26.44.06.1006895251` | **A + B** | [Catalog](maps/PATCH_CATALOG.md) · [Tests](maps/TEST_RESULTS.md) · [All Patches](../PATCHES.md#google-maps-comgoogleandroidappsmaps) |
| **Gmail** | `com.google.android.gm` | 20 | `2026.11.09.1019722178.Release`, `2026.11.02.1012472355.Release` | **B** | [Overview](gmail/README.md) · [All Patches](../PATCHES.md#gmail-comgoogleandroidgm) |
| **Duolingo** | `com.duolingo` | 11 | `6.107.4`, `6.106.7`, `6.106.6` | **B** | [Overview](duolingo/README.md) · [All Patches](../PATCHES.md#duolingo-comduolingo) |

## Removed Applications (Historical Consolidation)

Prior to `v1.93.0` (`9147003e`), the repository briefly contained up to 49 applications. **29 applications** were removed from the source tree and distributed `.mpp` bundle to focus maintenance strictly on verified, differentiated suites. Removed applications are not present in `patches-list.json` or `patches-1.94.0.mpp`; historical attribution for removed work is preserved transparently in [`docs/UPSTREAM.md`](UPSTREAM.md#historical-attributions-removed-applications) and [`NOTICE`](../NOTICE).
