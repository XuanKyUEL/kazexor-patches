# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Single Latest Google Play Stable Pins (19-App Portfolio — `v1.95.0` → `dev`)** (`1,375` Unique Patches across **19 Apps / 19 Package Channels / 20 Extension Modules**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Stable Baseline (`origin/main`):** `5e8b3876` (`v1.95.0` + PR #62 governance)  
> **Verified Local `.mpp` SHA-256 (`patches-1.95.0.mpp`):** `3df99811676c4511eab58806632f29df06aea4a2b24059d4dd05cc1544ee3874`  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) · [`docs/omega/VERIFICATION_LEDGER.json`](omega/VERIFICATION_LEDGER.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** Local `:patches:test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` **PASS** (`BUILD SUCCESSFUL`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`19/19` channels, single latest Google Play stable version per app + `null` experimental fallback), `patch_health_report`, `support_center_gate --strict` (`19/19`), `feature_gap_gate --strict` (`19` apps, `1,375` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`20/20` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites **PASS**.
- **Single-Stable Portfolio Consolidation & Docs Sync:** Removed all legacy and pinned `experimental` version entries across all 19 apps so `patches-list.json`, `README.md`, `PATCHES.md`, and `docs/PATCHES.md` declare exactly one verified Google Play stable version per app (`BAD_COUNT=0`).
- **Real Google Play (`com.android.vending`) Stock APK Morphe CLI Verification (`49d8c506` Xiaomi 12T Pro, Android 15):**
  - **PASS (8/9 tested fresh CH Play pulls, `failedPatches=0`):** Discord `357.13 - Stable` (`36/36`), Duolingo `6.108.3` (`7/7`), Facebook `589.0.0.100.55` (`68/68`), Facebook Lite `542.0.0.7.103` (`7/7`), Messenger `589.0.0.118.98` (`74/74`), Netflix `9.95.0 build 3 74836` (`12/12`), SoundCloud `2026.12.04-release` (`60/60`), Spotify `9.2.8.2987` (`36/36`).
  - **FAIL / Held Back Honestly (1/9):** Threads `458.0.0.54.164` failed `16` patches (`50/66` applied) due to Redex/Compose drift (`PostDenseUfi.kt`); Threads remains pinned at verified stable `457.0.0.57.74` per `AGENTS.md` Rule 13 & Rule 15.
  - **Device Hygiene:** Uninstalled 9 obsolete `.x0r` / PoC clone packages from `49d8c506` and updated installed apps to official Google Play builds.
