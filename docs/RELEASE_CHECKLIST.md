# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **InShot Suite Removal & 19-App Portfolio Consolidation** (`1,375` Unique Patches across **19 Apps / 19 Package Channels**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.94.0.mpp` (`38,277,647` bytes, SHA-256 `2c164cd70df447239d3504b771be06bdf362b06ed31560988d7949079326239e`)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** `BUILD SUCCESSFUL` (`20` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`19/19` channels & version sources), `patch_health_report`, `support_center_gate --strict` (`19/19`), `feature_gap_gate --strict` (`19` apps, `1,375` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`20/20` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.
- **Messenger `590.0.0.12.199` & `589.0.0.118.98` Curated 85-Patch Device QA:** Both stock APKs passed Morphe CLI ALL `85/85` applied (`0` failed), `apksigner --min-sdk-version 26` PASS, `dexdump -c` (`20/20` & `21/21` DEX PASS), `shouldSuppressModularMarkRead` hooked in `590` DEX (`True`), Full Combo GPU AGSL iOS 27.3 RC Liquid Glass default ON (`True`), and physical Android 15 (`49d8c506`) `art_verify_gate=PASS` (`hard_errors=0`) + cold start (`0` fatals) + `MessengerSettingsActivity` Aurora Hub PASS + clean clone uninstall.
