# Morphe Source Evidence Package (Partial Scope — Excluding Locket, Zalo, Netflix)

> **Important Scope Disclosure:** Generated on `2026-12-10T10:15:00Z` for the `main` update (`1,911` unique patches / `1,979` assignments). Per owner directive, **Locket (`com.locket.Locket`), Zalo (`com.zing.zalo`), and Netflix (`com.netflix.mediaclient`, `com.netflix.ninja`) were NOT modified in this update** and retain their prior `origin/main` (`809ac764`) state. This document is for internal owner review only — no Morphe outreach has been made.

## Verified In-Scope Remediation (45 Applications / 48 Channels)
- Deleted all **12** copied `patches/.../capcut/pro/` files + locked with `CapCutExtensionSyncTest.kt`.
- Removed policy-violating patches across **Google Photos** (`photosSpoofFeaturesPatch`), **Tinder** (4 paywall/rewind/screenshot bypasses), **Instagram** (6 View-Once/screenshot bypasses), **Messenger** (4 View-Once/screenshot bypasses), **Facebook** (2 screenshot bypasses + blind `hookWaveVByStrings`), **Threads** (`allowScreenshotsPatch` + `WindowSecurityHook`), and **Snapchat** (`snapchatDisableScreenshotPatch`).
- Purged **408** dead feature enums (`246` Instagram, `159` Discord, `3` Messenger).
- Fixed live Facebook 589 cold-start crash (`#36`, Redex global string table `LX/03fH;.A00`), Messenger `#59` + `590.0.0.12.199`, X/Twitter `#56`/`#55`, Discord `#48`, Chess `#45`, Spotify `#38`, TikTok `48.2.1`, Alight Motion & Lightroom promo filters, and reconciled root `NOTICE`.
- Verified `50` extension modules + `shared-ui` + `:patches:test` (`0` AnimalSniffer API 26 violations), `18/18` CI gates, and `12/12` in-scope real official stock APK baselines via Morphe CLI + `dexdump -c` (`270/270` DEX) + `apksigner` + physical Android 15 (`49d8c506`, `0` hard ART errors, `0` fatals).
