# Google Photos X0R (`com.google.android.apps.photos`) — Curated Zero-Bloat Patch Catalog

**Target Official Stable APK:** `8.3.0.1035852144` (`versionCode: 52801740`, `minSdk: 26`, Universal 4-ABI `arm64-v8a`/`armeabi-v7a`/`x86`/`x86_64`)  
**Extension Module:** `:extensions:photos` (`extensions/photos.mpe`, Aurora X0R v4.0 UI)  
**Total Patches:** `34` (`1` base Settings Hub + `33` configurable features; `21` default-ON, `13` opt-in)  
**Engineering Architecture:** 100% clean-room KazeXor implementation (`0` copied upstream files, `0` hardcoded R8/hex IDs, `0` root/Xposed dependencies, `0` invasive permissions). Wait-free `volatile` profile caching + `Media3`/`ExoPlayer`/`CameraX`/`WorkManager` Build-spoof isolation keep 4K/60fps HDR video playback and photo/video uploads running at native hardware speed.

## 1. Settings (1 Patch — Base Dependency)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Settings menu** | ON | — | Installs the Aurora X0R v4.0 `Photos X0R` Settings Hub (`PhotosSettingsActivity`, `exported="false"`), deep link (`zaxor-photos://settings`), launcher Dynamic Shortcut, 248-locale offline localization, 14 themes, 5 adaptive perf modes, 12-tile Quick Studios grid, Favorites/Recents, Quick Profiles + Undo, JSON Backup, and Diagnostics. |

## 2. Clean, AI & Promos (5 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Hide AI & Gemini tools** | ON | `hide_ai_tools` | Dynamically gates Ask Photos, Gemini, Help me edit, Magic Editor, Remix, Photo-to-Video, and generative Create tools via live `PhotosSettings` toggles. |
| **Hide Google One & storage promos** | ON | `hide_storage_promos` | Suppresses Google One upgrade offers, backup nags, winback banners, and account-menu storage upsell cards without breaking library views. |
| **Hide Memories & Creations nags** | ON | `hide_memories_nags` | Suppresses `"Try this"` launch promos, Create tab stamps, and intrusive memory feature tooltips while preserving legal and storage-full alerts. |
| **Hide print & photo-book offers** | ON | `hide_print_shop_offers` | Suppresses Print Store, Photo Book, Canvas, and mug purchase prompts inside the library and viewer. |
| **Remove telemetry & analytics** | ON | `remove_telemetry` | Deregisters Clearcut/Primes/Surveys Phenotype packages, disables Cronet & Firebase Analytics, removes `AD_ID` permission, null-routes HaTS survey hosts, and neutralizes GrowthKit startup while preserving `BackupService` & `INTERNET`. |

## 3. Camera, Upload & Local Media (8 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Only DCIM/Camera counts as Camera** | ON | `only_real_camera_dcim` | Restricts automatic Camera-roll classification strictly to `DCIM/Camera` (excludes `DCIM/Screenshots`, `DCIM/ScreenRecorder`, etc.). |
| **Enable DCIM folders backup control** | OFF | `enable_dcim_backup_control` | Unlocks individual cloud backup toggles for Camera and every other subfolder inside `DCIM/` (opt-in; live toggleable in Photos X0R). |
| **Fix DCIM folder classification** | OFF | `fix_dcim_classification` | Filters forced `LocalMedia` `inCameraFolder` flags for full manual DCIM folder backup control (opt-in; live toggleable in Photos X0R). |
| **Independent local media scanner** | ON | `independent_media_scanner` | Relaxes `ContentResolverWrapper` local read permission bottlenecks so local folders index reliably without root. |
| **Lift 200 MiB local file cap** | ON | `lift_200mb_media_cap` | Raises legacy 200 MiB (`209,715,200` B) client-side file size limits to 10 GiB so large 4K/60fps local videos back up smoothly alongside Pixel XL Original Quality. |
| **Timeline folder filter** | OFF | `timeline_folder_filter` | Per-folder allowlist/blocklist filtering powered by KazeXor's SQLite lexical tokenizer rewriter to control which device folders appear in the main timeline. |
| **Upload photos only** | OFF | `upload_photos_only` | Scoped strictly to backup/upload queue classes (`BackupQueue`, `BackupUpload`, `backup_item`) to skip video uploads while keeping photo backup and local video playback untouched. |
| **Local duplicate photo size/hash inspector** | ON | `local_duplicate_inspector` | Read-only Scoped Storage MediaStore scan grouping exact byte-size and SHA-256 photo duplicates locally without root or broad storage permissions. |

## 4. Viewer & Display (6 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **AMOLED pure black dark theme** | ON | `amoled_dark_theme` | Maps dark-theme surfaces, bars, and gallery backdrops to pure `#000000` via KazeXor's semantic luminance classifier with deduplicated `OWNED_AMOLED_WINDOWS` updates while keeping Light Mode untouched. |
| **120Hz high refresh rate** | ON | `high_refresh_rate` | Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) for smooth gallery scrolling with built-in 30s-cached thermal & low-battery safety step-down (zero per-resume Binder IPC stalls). |
| **Keep screen on in viewer** | ON | `keep_screen_on_viewer` | Holds an extension-owned `FLAG_KEEP_SCREEN_ON` inside the full-screen photo/video viewer without colliding with host flags. |
| **Viewer brightness boost** | OFF | `viewer_max_brightness` | Opt-in configurable screen brightness boost (40–100%) in `HostPhotoPagerActivity` that restores prior system brightness cleanly on exit. |
| **OLED night comfort dimmer** | OFF | `oled_night_dimmer` | Opt-in in-window warm-amber or pure-dim touch-passthrough comfort scrim (0–65%) supporting full-app or viewer-only scope with optional 20:00–06:00 dusk-to-dawn scheduling (zero overlay permission). |
| **Disable haptic feedback** | OFF | `disable_haptics` | Opt-in suppression of UI View haptic taps and Vibrator pulses across gallery gestures. |

## 5. Privacy & Security (6 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Biometric & PIN app lock** | OFF | `biometric_app_lock` | Fail-closed `BIOMETRIC_STRONG` + salted PBKDF2-HMAC-SHA256 (100,000 iterations, constant-time compare, monotonic `elapsedRealtime` exponential lockout across reboots) + opaque veil + API 33+ Predictive Back trap (`AuroraBackGuard`). |
| **Privacy recents shield** | OFF | `privacy_recents_shield` | Extension-owned per-window `FLAG_SECURE` recents/screenshot shield with optional link to App Lock. |
| **EXIF & GPS privacy scrubber** | ON | `exif_privacy_scrubber` | Built-in EXIF Privacy Lab with live JPEG GPS/EXIF preview and lossless ITU-T T.81 APPn allowlist scrubber (strips EXIF/GPS/XMP/IPTC/Comment/post-EOI trailers while preserving ICC/JFIF/pixel frames via SAF). |
| **Sanitize shared links** | ON | `sanitize_shared_links` | Strips tracking query parameters (`utm_*`, `fbclid`, `gclid`, `si`, `igsh`, etc.) from outgoing shared links. |
| **Double-back exit guard** | ON | `double_back_exit` | Requires pressing Back twice within 2 seconds on Home and full-screen viewer before exiting (API 33+ `AuroraBackGuard` Predictive Back safe). |
| **Storage & cache cleaner** | ON | `cache_diagnostics_cleaner` | Symlink-safe NIO (`NOFOLLOW_LINKS`) app cache analyzer/cleaner with automatic external-cache `.nomedia` shield and `ComponentCallbacks2` low-RAM expired thumbnail trim that never touches user photos. |

## 6. Device Identity, MicroG & System (8 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Spoof Pixel device profile** | ON | `device_profile_spoof` | Clean-room generation-isolated Pixel device engine (`PhotosDeviceProfileEngine`) defaulting to **`Auto — Pixel XL 4K Unlimited Original`** (`marlin`) across 9 `android.os.Build` fields and all 3 `PackageManager` APIs, backed by wait-free `volatile` caching and excluding `Media3`, `ExoPlayer`, `CameraX`, `WorkManager`, and Aurora diagnostics so 4K HDR video decoding and uploads run at full native hardware speed. |
| **Floating X0R quick-access pill** | ON | `floating_settings_pill` | Draggable in-window frosted `X0R` quick-access pill with persisted coordinates (zero `SYSTEM_ALERT_WINDOW`). |
| **Fix selected account persistence** | ON | `fix_selected_account` | Prevents `AccountValidityMonitor` and `FrictionlessEligibility` from clearing the active Google account after cold start under MicroG-RE. |
| **GmsCore / MicroG-RE support** | OFF | `gmscore_support` | Routes Play Services bindings, permissions, push actions, and certificate verification to `app.revanced.android.gms` for non-root Google sign-in. |
| **Install beside stock Photos (Clone)** | OFF | `change_package_name` | Renames package (default `com.google.android.apps.photos.x0r`), all declared permissions, all 16+ provider authorities (including Samsung media-sync and Locked Folder `mars`), task affinities, and DEX string literals for side-by-side install alongside stock Google Photos. |
| **Custom app name** | OFF | `custom_app_name` | Customizes the launcher label (default `Photos X0R`) and optional branding accent. |
| **Disable Play Store auto-updates** | OFF | `disable_play_auto_updates` | Suppresses Google Play in-app update checks and version upgrade nags on patched builds. |
| **CrashGuard & redacted logs** | ON | `crash_handler_logs` | Installs an uncaught-exception CrashGuard with Safe Mode recovery and secret/PII-redacted in-app diagnostics logs (`EXTRA_IS_SENSITIVE` clipboard). |
