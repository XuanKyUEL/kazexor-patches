# KAZEXOR OMEGA — Main Update Decisions

- **DEC-001 (Scope Boundary):** Left **Locket**, **Zalo**, and **Netflix** 100% untouched from `origin/main` (`809ac764`) per explicit owner directive.
- **DEC-002 (In-Scope Provenance & Policy Purges):** Removed 12 copied CapCut `pro/` files, `photosSpoofFeaturesPatch`, Tinder's 4 paywall/rewind/screenshot bypasses, Instagram's 6 & Messenger's 4 View-Once/screenshot bypasses, Facebook's 2 screenshot bypasses + blind `hookWaveVByStrings`, Threads' `allowScreenshotsPatch` + `WindowSecurityHook`, Snapchat's `snapchatDisableScreenshotPatch`, and 408 dead enums.
- **DEC-003 (Live Facebook 589 Fix #36):** Added `fbIsRedexStringTable(Method)` across `FacebookWaveOHookEngine.kt` and all 4 Wave O string scanners + `CharSequence` guard in `filterAffiliateObject` + permanent regression tests.
- **DEC-004 (Honest Reporting):** All ledgers, `README.md`, `APP_REGISTRY.md`, and `RELEASE_CHECKLIST.md` accurately report `1,911` unique patches / `1,979` assignments, the exact exclusion of Locket/Zalo/Netflix, and remaining external dependencies (`NON_ROOT_DEVICE_UNAVAILABLE`, `MISSING_OFFICIAL_STOCK_APK_BASELINE`).
