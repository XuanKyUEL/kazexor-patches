# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Morphe Final Compliance (19-App Portfolio — `v1.95.0` Baseline)** (`1,375` Unique Patches across **19 Apps / 19 Package Channels / 20 Extension Modules**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Stable Baseline (`origin/main`):** `42022a09` (`v1.95.0`, InShot removed in `1d30613d`)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) · [`docs/omega/VERIFICATION_LEDGER.json`](omega/VERIFICATION_LEDGER.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** Verified on `dev` via GitHub Actions CI & Release (`20` extension modules + `shared-ui` + `:patches:test`, **`0` AnimalSniffer API 26 violations**).
- **18 / 18 Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`19/19` channels & version sources), `patch_health_report`, `support_center_gate --strict` (`19/19`), `feature_gap_gate --strict` (`19` apps, `1,375` live tracked patches, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`20/20` modules, `0` risky), `test_discord_bootstrap.mjs`, `upstream_version_watch.mjs`, and all 6 Python test suites PASS.
- **Documentation & Provenance Compliance:** Rewritten `README.md` verified compatible with `.github/scripts/generate_patches_readme.py`; `docs/PATCHES.md`, `docs/PROVENANCE.md`, `docs/UPSTREAM.md`, `THIRD_PARTY_NOTICES.md`, `NOTICE`, and `AGENTS.md` synchronized to the live 19-app `v1.95.0` portfolio.
- **Physical Android 15 (`49d8c506`) Real-Device QA:** Official stock Messenger `590.0.0.12.199` patched via Morphe CLI `--validate` (zero `--force`), verified with `apksigner --min-sdk-version 26`, `dexdump -c` (`20/20` DEX), `scripts/art_verify_gate.py` (`hard_errors=0`), live launch + `zaxor-messenger://settings` Aurora Hub check (`0` fatals), and clean clone uninstall (`com.facebook.orca.x0r`).
