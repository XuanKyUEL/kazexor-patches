# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Focused 20-App Portfolio Consolidation** (`1,466` Unique Patches across **20 Apps / 20 Package Channels**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.92.0.mpp` (`40,065,016` bytes)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** `BUILD SUCCESSFUL` (`21` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`20/20` channels & version sources), `patch_health_report`, `support_center_gate --strict` (`20/20`), `feature_gap_gate --strict` (`20` apps, `1,466` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`21/21` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.
