# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **KAZEXOR OMEGA Main Branch Update** (`1,911` Unique Patches / `1,979` Catalog Assignments across **49 Apps / 52 Package Channels**; **Locket, Zalo, and Netflix left untouched from `origin/main` `809ac764` per owner directive**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.91.0.mpp` (`69,579,472` bytes, SHA-256 `c80b9b32fc52b53ede0f28a7adb276ee1e7d1de2a390be5db5ce57fdaf08ea94`)  
> **Machine-Readable Ledgers:** [`docs/omega/RELEASE_GATES.json`](omega/RELEASE_GATES.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** `BUILD SUCCESSFUL` (`50` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report`, `patch_health_report`, `support_center_gate --strict` (`49/49`), `feature_gap_gate --strict` (`51` apps, `1,963` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`50/50` `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.

## 2. In-Scope Real Morphe CLI + Physical Android 15 (`49d8c506`) Verification (`12 / 12` PASS)
All `12 / 12` in-scope official publisher-signed stock APK baselines (`Candy Crush 1.342.1.1`, `Subway Surfers 3.72.10`, `Gmail 2026.11.09`, `Google Photos 8.2.1`, `CapCut 20.5.0`, `Gboard 18.8.3`, `SoundCloud 2026.12.03`, `Messenger 589`, `Messenger 590`, `Instagram 458`, `Facebook 589` with live `#36` Redex string-table fix, `TikTok 48.2.1`) passed Morphe CLI (`592` applied / `0` failed), `dexdump -c` (`270/270` DEX), `apksigner` (`minSdk=26`), and FIFO-coordinated Android 15 `art_verify_gate.py` (`0` hard errors) + live cold start (`0` fatals) + clean clone uninstall.

## 3. Honest External Dependencies & Scope Notes
- **Excluded per Owner Directive:** `Locket`, `Zalo`, and `Netflix` were left untouched (`0` files modified).
- **`NON_ROOT_DEVICE_UNAVAILABLE`:** Dedicated non-root hardware (`su = NO_SU`) confirmation remains pending external hardware.
- **`MISSING_OFFICIAL_STOCK_APK_BASELINE`:** `37` remaining in-scope package channels await official publisher-signed stock APK baselines (all pass build, unit, bridge, API 26, and CI gates).
