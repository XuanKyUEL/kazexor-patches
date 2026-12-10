# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Messenger 85-Patch Curated Flagship Update (20-App Portfolio)** (`1,384` Unique Patches across **20 Apps / 20 Package Channels**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.93.0.mpp` (`39,268,683` bytes, SHA-256 `35f309cf2f12023530c79c22b32618853cb994ab06ab2454a838cd9585a2babf`)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** `BUILD SUCCESSFUL` (`21` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`20/20` channels & version sources), `patch_health_report`, `support_center_gate --strict` (`20/20`), `feature_gap_gate --strict` (`20` apps, `1,384` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`21/21` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.
- **Messenger `590.0.0.12.199` & `589.0.0.118.98` Curated 85-Patch Device QA:** Both stock APKs passed Morphe CLI ALL `85/85` applied (`0` failed), `apksigner --min-sdk-version 26` PASS, `dexdump -c` (`20/20` & `21/21` DEX PASS), `shouldSuppressModularMarkRead` hooked in `590` DEX (`True`), Full Combo GPU AGSL iOS 27.3 RC Liquid Glass default ON (`True`), and physical Android 15 (`49d8c506`) `art_verify_gate=PASS` (`hard_errors=0`) + cold start (`0` fatals) + `MessengerSettingsActivity` Aurora Hub PASS + clean clone uninstall.
