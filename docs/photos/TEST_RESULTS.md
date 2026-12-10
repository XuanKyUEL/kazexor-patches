# Google Photos X0R (`8.3.0.1035852144`) — Verification & Dual-Device Test Results

## 0. Current Curated Zero-Bloat & 4K Smoothness Build (`34` Patches — `dev`, 2026-12-10)

| Gate | Command / Tool | Status | Notes |
| :--- | :--- | :---: | :--- |
| Fresh Non-Cached Full Gradle Suite | `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --rerun-tasks --no-daemon --console=plain` | **PASS** | `210/210` tasks succeeded (`1m 39s`), 0 Kotlin warnings, AnimalSniffer API 26 clean, `patches-1.97.0-dev.1.mpp` (`11,391,525` B, `378` total / `34` Photos patches) |
| Extension Unit & 80k-Op Concurrency Stress | `:extensions:photos:test` (`PhotosDeviceProfileEngineTest`, `PhotosExtensionLogicTest`) | **PASS** | Verifies wait-free `volatile` cache invalidation, 8-thread × 10,000-iteration concurrent profile switching (80,000 ops), 33 features, ITU-T T.81 EXIF scrubber, PBKDF2-100k PIN, link sanitizer |
| Patch Contract & DEX Bridge Audit | `:patches:test` (`PhotosExtensionSyncTest`, `ExtensionBridgeVerificationTest`) | **PASS** | Verifies exact `34` patch / `33` feature sync, `Media3`/`ExoPlayer2`/`CameraX`/`WorkManager`/`Aurora` Build-spoof exclusion, `BackupService`/`INTERNET` retention, and ban on removed bloat/blind-heuristic tokens |
| Static, Provenance, Return-Hook, L10N & Perf CI Gates | All 18 Python/Node CI gates (`.github/workflows/ci.yml`) | **PASS** | `18/18` PASS: `sources=801`, `modified_by=0`, `patches=378`, `blockers=0`, `warnings=0`, `errors=0`, `0` unguarded HIGH-risk return hooks |
| Morphe CLI `--validate` against stock Photos 8.3.0.1035852144 APK | `morphe-cli patch --validate` | **NOT_RUN** | Stock Google Photos APK not staged in local workspace during this pass |
| Physical Android Device Runtime & 4K Upload Verification | Live patched install on physical device | **REAL_DEVICE_TEST_REQUIRED** | Requires patching stock APK and validating live 4K photo/video upload + 120Hz UI on physical Android hardware |

---

## 1. Historical Baseline Automated Build & Dual-Device Record (`v1.60.0` — `30` Patches)

| Gate | Command / Tool | Result | Notes |
| :--- | :--- | :---: | :--- |
| Extension Unit Tests | `.\gradlew.bat :extensions:photos:test` | **PASS** | `PhotosExtensionLogicTest` (all 29 features, ITU-T T.81 JPEG EXIF scrubber, link sanitizer, PBKDF2-100k PIN, positive JSON backup allowlist) |
| Patch Contract & Bridge Tests | `.\gradlew.bat :patches:test` | **PASS** | `PhotosExtensionSyncTest` (zero root, zero Pixel/storage spoofing, exact enum/constant sync) + `ExtensionBridgeVerificationTest` |
| Android API 26 Parity | `.\gradlew.bat :patches:checkAndroidApi` | **PASS** | AnimalSniffer 0 violations |
| Patch Bundle Build | `.\gradlew.bat :patches:buildAndroid` | **PASS** | `patches-1.60.0.mpp` (`30` Photos X0R patches) |

## 2. Live Morphe `--validate` Patching & Cryptographic / DEX Integrity

Target APK: `com.google.android.apps.photos` `8.3.0.1035852144` (`vc 52801740`, SHA-256 `581bbebc6f99754a9406ab3f73bf10dba8d0294539ab7300a37f478cd67f7249`)

| Config | Patches | Package | `morphe --validate` | `apksigner verify` | `dexdump -c` |
| :--- | :---: | :--- | :---: | :---: | :---: |
| **Config A (Default-22)** | 22/22 | `com.google.android.apps.photos` | **PASS (20.4s)** | **PASS** | **11/11 DEX PASS** |
| **Config B (Stock-27)** | 27/27 | `com.google.android.apps.photos` | **PASS** | **PASS** | **11/11 DEX PASS** |
| **Config C (All-30 Clone + MicroG-RE)** | 30/30 | `com.google.android.apps.photos.x0r` (`Photos X0R`) | **PASS (20.1s)** | **PASS** | **11/11 DEX PASS** |

## 3. Dual-Device Real-Runtime Verification

| Check | `127.0.0.1:16544` Non-Root Android 12 (`SU=NO_SU`) — Config B (`stock`) | `127.0.0.1:16544` Non-Root Android 12 (`SU=NO_SU`) — Config C (`clone`) | `49d8c506` Xiaomi 12T Pro Android 15 ARM64 — Config C (`clone` beside stock `8.2.1`) |
| :--- | :---: | :---: | :---: |
| `adb install -r` | **PASS** | **PASS** | **PASS** |
| `cmd package compile -m verify -f` (ART) | **Success** | **Success** | **Success** |
| `PhotosSettingsActivity` `exported="false"` | **SecurityException (PASS)** | **SecurityException (PASS)** | **SecurityException (PASS)** |
| Cold Launch `HomeActivity` | **1472 ms (PID 7593)** | **1478 ms (PID 8056)** | **513 ms (PID 29078)** |
| `PhotosX0R` Init Log | `applied=26, safeMode=false` | `applied=29, safeMode=false` | `applied=29, safeMode=false` |
| Fatal / VerifyError / ANR | **0** | **0** | **0** |
| Aurora X0R v2 Hub (`zaxor-photos://settings`) | **PASS (25.1 KB UI tree)** | **PASS (25.4 KB UI tree)** | **PASS (`PhotosSettingsActivity` 370 ms)** |
| Memory PSS | `185.0 MB` | `177.3 MB` | `233.5 MB` |
| Jank Frames | `0 / 141 (0.00%)` | `0 / 123 (0.00%)` | `90th=19ms` |
| Force-Stop & Warm Restart | **PASS (PID 7798)** | **PASS (PID 8239)** | **PASS (PID 15338)** |
| Stock `com.google.android.apps.photos` Untouched | N/A | N/A | **PASS (`8.2.1.1030128190` unchanged)** |
