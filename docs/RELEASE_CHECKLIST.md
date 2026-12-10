# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Morphe Final Compliance (20-App Portfolio)** (`1,384` Unique Patches across **20 Apps / 20 Package Channels**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Compiled `.mpp` Bundle:** `patches/build/libs/patches-1.94.0.mpp` (`39259381` bytes, SHA-256 `a5ff5bda8845f8b37c5dea4b8faf7af70bf821663a380181e4a08790adc3b409`)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) · [`docs/omega/VERIFICATION_LEDGER.json`](omega/VERIFICATION_LEDGER.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** `BUILD SUCCESSFUL` (`21` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**, `0` removed-app class files in `.mpp`).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`20/20` channels & version sources), `patch_health_report`, `support_center_gate --strict` (`20/20`), `feature_gap_gate --strict` (`20` apps, `1,384` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`21/21` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.
- **Documentation & Provenance Compliance:** Rewritten `README.md` verified compatible with `.github/scripts/generate_patches_readme.py`; `docs/PATCHES.md`, `docs/PROVENANCE.md`, `docs/UPSTREAM.md`, `THIRD_PARTY_NOTICES.md`, `NOTICE`, and `AGENTS.md` synchronized to the live 20-app portfolio.
- **Physical Android 15 (`49d8c506`) Real-Device QA:** Official stock Messenger `590.0.0.12.199` patched with freshly built `patches-1.94.0.mpp` via Morphe CLI `--validate` (zero `--force`), verified with `apksigner --min-sdk-version 26`, `dexdump -c` on all DEX files, `scripts/art_verify_gate.py` (`hard_errors=0`), live launch + `zaxor-messenger://settings` Aurora Hub check (`0` fatals), and clean clone uninstall (`com.facebook.orca.x0r`).
