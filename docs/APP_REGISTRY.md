# KazeXor Patches — Master Application Registry (`APP_REGISTRY.md`)

> **Repository:** https://github.com/k4z3x0r/kazexor-patches  
> **Last Updated:** `2026-12-10 (UTC+7 — Main Update atop v1.91.0 809ac764)`  
> **Total Live Verified Scale:** **`1,911` Unique Non-Root Morphe Patches** (**`1,979` catalog assignments**) across **49 Android Applications** (`52` package channels & **50** extension modules + `shared-ui`).  
> **Scope Note:** **Locket (`com.locket.Locket`)**, **Zalo (`com.zing.zalo`)**, and **Netflix (`com.netflix.mediaclient`, `com.netflix.ninja`)** were explicitly left untouched from `origin/main` (`809ac764`) per user directive (`SKIPPED_BY_USER_DIRECTIVE`).  
> **Machine-Readable Ledgers:** [`docs/omega/APPLICATION_REGISTRY.json`](omega/APPLICATION_REGISTRY.json) & [`docs/omega/DEVICE_TEST_MATRIX.json`](omega/DEVICE_TEST_MATRIX.json).

## 1. Live Package Inventory (52 Channels / 49 Apps)

| # | Application | Package Channel | Patches | Scope / Verification Status |
| :---: | :--- | :--- | :---: | :--- |
| 1 | **1.1.1.1** | `com.cloudflare.onedotonedotonedotone` | **8** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 2 | **Alight Motion** | `com.alightcreative.motion` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 3 | **Brave Beta** | `com.brave.browser_beta` | **26** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 4 | **Brave Browser** | `com.brave.browser` | **26** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 5 | **Brave Nightly** | `com.brave.browser_nightly` | **26** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 6 | **CamScanner** | `com.intsig.camscanner` | **10** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 7 | **Candy Crush Saga** | `com.king.candycrushsaga` | **12** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 8 | **CapCut** | `com.lemon.lvoverseas` | **79** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 9 | **Chess.com** | `com.chess` | **61** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 10 | **Deezer** | `deezer.android.app` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 11 | **Discord** | `com.discord` | **60** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 12 | **Duolingo** | `com.duolingo` | **11** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 13 | **Facebook** | `com.facebook.katana` | **169** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 14 | **Facebook Lite** | `com.facebook.lite` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 15 | **Gboard** | `com.google.android.inputmethod.latin` | **48** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 16 | **Gmail** | `com.google.android.gm` | **20** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 17 | **Google Maps** | `com.google.android.apps.maps` | **107** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 18 | **Google Photos** | `com.google.android.apps.photos` | **59** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 19 | **InShot** | `com.camerasideas.instashot` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 20 | **Instagram** | `com.instagram.android` | **58** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 21 | **KineMaster** | `com.nexstreaming.app.kinemasterfree` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 22 | **Lightroom Mobile** | `com.adobe.lrmobile` | **10** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 23 | **LINE** | `jp.naver.line.android` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 24 | **Locket Widget** | `com.locket.Locket` | **141** | `SKIPPED_BY_USER_DIRECTIVE` · `UNTOUCHED_FROM_ORIGIN_MAIN_809ac764` |
| 25 | **Messenger** | `com.facebook.orca` | **167** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 26 | **Netflix** | `com.netflix.mediaclient` | **76** | `SKIPPED_BY_USER_DIRECTIVE` · `UNTOUCHED_FROM_ORIGIN_MAIN_809ac764` |
| 27 | **Netflix (Android TV)** | `com.netflix.ninja` | **7** | `SKIPPED_BY_USER_DIRECTIVE` · `UNTOUCHED_FROM_ORIGIN_MAIN_809ac764` |
| 28 | **PicsArt** | `com.picsart.studio` | **8** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 29 | **Pinterest** | `com.pinterest` | **16** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 30 | **Reddit** | `com.reddit.frontpage` | **31** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 31 | **Remini** | `com.bigwinepot.nwdn.international` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 32 | **Snapchat** | `com.snapchat.android` | **9** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 33 | **SoundCloud** | `com.soundcloud.android` | **79** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 34 | **Spotify** | `com.spotify.music` | **69** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 35 | **Subway Surfers** | `com.kiloo.subwaysurf` | **10** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 36 | **Telegram** | `org.telegram.messenger` | **16** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 37 | **Telegram (Direct Web APK)** | `org.telegram.messenger.web` | **16** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 38 | **Threads** | `com.instagram.barcelona` | **73** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 39 | **TikTok** | `com.zhiliaoapp.musically` | **20** | `IN_SCOPE` · `BUILD_UNIT_CLI_DEX_ANDROID15_ART_LAUNCH_PASS` |
| 40 | **TikTok Lite** | `com.zhiliaoapp.musically.go` | **14** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 41 | **Tinder** | `com.tinder` | **53** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 42 | **Truecaller** | `com.truecaller` | **14** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 43 | **Twitch** | `tv.twitch.android.app` | **10** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 44 | **VSCO** | `com.vsco.cam` | **10** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 45 | **WhatsApp** | `com.whatsapp` | **36** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 46 | **X (Twitter)** | `com.twitter.android` | **16** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 47 | **YouTube for Android TV** | `com.google.android.youtube.tv` | **18** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 48 | **YouTube Kids** | `com.google.android.apps.youtube.kids` | **18** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 49 | **YouTube TV** | `com.google.android.apps.youtube.unplugged` | **22** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 50 | **YouTube TV (Android TV)** | `com.google.android.youtube.tvunplugged` | **14** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 51 | **YouTube VR** | `com.google.android.apps.youtube.vr.oculus` | **17** | `IN_SCOPE` · `BUILD_UNIT_BRIDGE_API26_CI_PASS_AWAITING_STOCK_APK` |
| 52 | **Zalo** | `com.zing.zalo` | **146** | `SKIPPED_BY_USER_DIRECTIVE` · `UNTOUCHED_FROM_ORIGIN_MAIN_809ac764` |
