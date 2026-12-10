# Upstream Projects & Community Patch Bundles

> **Scope:** Complete, URL-verified upstream attribution directory for the **19 applications** (`1,356` live patches on `dev`) currently distributed in KazeXor Patches, separated cleanly from third-party libraries and historical removed-app attributions.  
> **Companion Documents:** [`README.md`](../README.md#upstream-projects-and-attribution) · [`docs/PROVENANCE.md`](PROVENANCE.md) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`NOTICE`](../NOTICE)

All active upstream links below were verified live against GitHub, GitLab, and Codeberg on `2026-12-10`. Repositories that have since been removed, renamed, or subjected to takedown are explicitly labeled rather than linked as dead URLs.

---

## 1. Framework & Shared Ecosystem Infrastructure

| Project | Repository | License | Role in KazeXor Patches |
| :--- | :--- | :--- | :--- |
| **Morphe Patcher** | https://github.com/MorpheApp/morphe-patcher | `GPL-3.0` | Core DEX/resource patcher SDK and `app.morphe.patches` Gradle plugin (`2.1.2`). |
| **Morphe Patches** | https://github.com/MorpheApp/morphe-patches | `GPL-3.0` | Universal patch architecture patterns (Play Store auto-update disable, link sanitization, audio/video/display UX concepts) and release workflow template. |
| **MicroG-RE** | https://github.com/MorpheApp/MicroG-RE | `Apache-2.0` | Non-root GmsCore compatibility layer referenced by Google Maps, Google Photos, Gmail, and Zalo Drive backup. |

---

## 2. Current 19-Application Community Patch Bundles

### Zalo (`com.zing.zalo`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **Nezumi Zalo Patches** | https://github.com/Nezumi-2711/morphe-patches | `GPL-3.0` | Core Zalo patch suite, settings base, call recording, rich text, media saving, Chat File Keeper, non-ChatRow recalled timestamps, MicroG Maps bridge | Replaced native JNI call capture with pure-Java `JavaAudioCaptureSession` (`#6`); fixed `QuickCommentView.R6` `VerifyError` & Mini Chat bitmask-delta touch bounds (`#22`/`#30`); added original Phishing/Punycode Guard, Entity Extractor, OCR/VietQR, OLED Night Dimmer, and Aurora X0R v4.0. |
| **zeldrisho Morphe Patches** | https://github.com/zeldrisho/morphe-patches | `GPL-3.0` | Google Drive / microG backup, expired media access, backup age-limit removal, promo filter, telemetry hardening | Added Android 13–15 foreground OAuth consent launcher & `onActivityResult(1003)` recovery (`#27`). |
| **PATCoder97 Zalo TP75** | https://github.com/PATCoder97/morphe-zalo-tp75 | `GPL-3.0` | Zalo feature parity references | Integrated into Aurora X0R live switches. |
| **rustybrozen anhpan-patches** | https://github.com/rustybrozen/anhpan-patches | `GPL-3.0` | High video quality compression override | Exposed as live toggle inside Aurora X0R. |
| **segfawlt Zalo Patches** | https://github.com/segfawlt/morphe-patches-zalo | `GPL-3.0` | Zalo UI and chat behavior research | Integrated with structural zero-R8 hooks. |
| **MrZen287 zensetting-patches** | https://github.com/MrZen287/zensetting-patches | `GPL-3.0` | Call-ended toast suppression | Integrated as reversible live switch. |
| **mnhqngl quang-patches** | https://github.com/mnhqngl/quang-patches | `GPL-3.0` | Google Photos picker package redirect | Expanded into 4-surface `WallCommentPhotoPicker` (Wall, Profile, Image comment, New Post — `#20`). |
| **ElectroHeavenVN morphe-patches** | https://github.com/ElectroHeavenVN/morphe-patches | `GPL-3.0` | Zalo internals & story view research | Clean-room structural integration. |

### Locket Widget (`com.locket.Locket`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **RyuuseiAkira locket-patches** | https://github.com/RyuuseiAkira/locket-patches | `GPL-3.0` | HBC v96 patch engine foundation, camera/history/widget suite, biometric lock, bulk save, chat export | Consolidated into single-pass offset-free HBC v96 session; added 22 interactive Camera/Color/LUT/Photobooth/Wrapped/Story Card studios and empirical HEVC-to-AVC upload transcoding; removed paid Gold and anti-unsend features (`f6c50063`). |
| **toidicakhia morphe-app-patches** | https://github.com/toidicakhia/morphe-app-patches | `GPL-3.0` | Firebase cert spoofing, mic toggle, username display, caption presets, FHD_4_3 cap, Play Integrity `@username` fallback, zoom picker, seasonal captions | Removed version-pinned HBC offsets; fixed `#32` Photo-Mode zoom freeze & zoom clamp; integrated into Aurora X0R v4.0 live toggles; excluded SSL-pinning, reCAPTCHA, keep-deleted, and screenshot-privacy bypasses (`f6c50063`). |

### Facebook (`com.facebook.katana`) & Facebook Lite (`com.facebook.lite`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **SysAdminDoc HushFacebook** | https://github.com/SysAdminDoc/HushFacebook | `GPL-3.0` | Core Facebook ad/suggested/Meta AI filtering, feed/story/reels privacy, Breakpad SIGKILL & long-press copy concepts | Rewrote without hardcoded Redex `LX/*` class names; added `fbIsRedexStringTable()` global string-table guard fixing live `589` cold-start crash (`#36`); purged screenshot bypasses. |
| **andrewliang25 morphe-patches** | https://github.com/andrewliang25/morphe-patches | `GPL-3.0` | Meta coexistence, feed/story/privacy feature patterns | Added per-clone Meta signature permission scoping (`app.zaxor.<pkg>.*`). |
| **RookieEnough De-Vanced** | https://github.com/RookieEnough/De-Vanced | `GPL-3.0` | Feed-unit filtering, BrowserLite external redirect, trust recovery | Zero-R8 structural hooks + Aurora X0R v4.0 live toggles. |
| **Just-a-lurker facebook-morphe-patches** | https://github.com/Just-a-lurker/facebook-morphe-patches | `GPL-3.0` | Own-UID `TrustedApp` internal link fix after re-signing (`@603ab8d5`) | Zero-`LX/*` structural `widenFieldToPublic` implementation. |
| **Prophet1218 Facebook-patches** | https://github.com/Prophet1218/Facebook-patches | `GPL-3.0` | Facebook/Messenger ad and inbox declutter research | Structural integration with unit/sync tests. |
| **SapitoSucio FroggoMorphePatches** | https://github.com/SapitoSucio/FroggoMorphePatches | `GPL-3.0` | Facebook feed declutter parity | Structural zero-R8 adaptation. |
| **meridianfresco morphe-meta-patches** | https://github.com/meridianfresco/morphe-meta-patches | `GPL-3.0` | Meta feed/UI parity references | Structural zero-R8 adaptation. |
| **sonnytf patches** *(Facebook Lite)* | *Formerly `github.com/sonnytf/patches` (404 / unavailable as of 2026-12-10)* | `GPL-3.0` *(at commit `7aefa490`)* | Meta coexistence permission namespacing, BrowserLite disable, system font guard | Added 31-local `/range` synthetic `zaxor_bootstrap`, AD_ID stripping, AMOLED/120Hz, Clone, and Aurora X0R v4.0. |

### Messenger (`com.facebook.orca`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **SysAdminDoc HushMessenger** | https://github.com/SysAdminDoc/HushMessenger | `GPL-3.0` | Signature trust recovery, coexistence, Redex kill-switch research, read/delivery seams, `xHE-AAC`, chat-head TextureView, telemetry hardening | Curated to 82 verified flagship patches (`7fc7121b`, `f6c50063`); fixed `590` Redex `MarkReadProcessor` ModularSync read receipts & public-API Note filter (`#59`); enabled GPU AGSL iOS 27.3 RC Liquid Glass by default; purged View-Once, screenshot, and covert unsent-message retention hooks. |
| **Just-a-lurker messenger-morphe-patches** | https://github.com/Just-a-lurker/messenger-morphe-patches | `GPL-3.0` | Disable Audience Network manifest guard & structural QuickSnap removal | Zero hardcoded Redex names; verified on `590` & `589`. |
| **RookieEnough De-Vanced** | https://github.com/RookieEnough/De-Vanced | `GPL-3.0` | Messenger ad/declutter and typing/story privacy concepts | Live-toggleable Aurora X0R v4.0 integration. |
| **rushiforai morphe-patches** | https://github.com/rushiforai/morphe-patches | `GPL-3.0` | Messenger declutter references | Structural integration. |
| **C10udburst MessengerEx** | https://github.com/C10udburst/MessengerEx | `MIT` | Analytics2 upload service entrypoint research | Reference only; clean-room structural guard. |
| **YMGPwcca FacebookGoodies** | https://github.com/YMGPwcca/FacebookGoodies | `Apache-2.0` | Independent public reference for Messenger `589` inbox ad filtering | Reference only; no source code copied. |

### Instagram (`com.instagram.android`) & Threads (`com.instagram.barcelona`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **SysAdminDoc HushGram** | https://github.com/SysAdminDoc/HushGram | `GPL-3.0` | Core Instagram DM/Feed/Reels/Stories privacy & declutter, Android 17 GPU blur probe concept (`@f222a8e0`) | Curated from 302 to 57 verified zero-Redex patches (`48d21479`, `edb3b886`, `f6c50063`); purged View-Once, screenshot, and deleted-DM retention hooks; promoted GPU blur probe into `shared-ui` `AuroraGraphics.isGpuBlurOperational()`. |
| **crimera piko** | https://github.com/crimera/piko | `GPL-3.0` | Instagram Reels/Stories/feed/ad & link tracking patterns | Zero-`LX/*` structural reimplementation + Aurora X0R v4.0. |
| **Sayan201 jellyfinsta-morphe** | https://github.com/Sayan201/jellyfinsta-morphe | `GPL-3.0` | Android 12+ `PendingIntent.FLAG_IMMUTABLE` notification fix (`@c99c8b7`), dock hide parity | Integrated into verified `458`/`457` suite. |
| **SatanMerde D-moniakPatches** | https://github.com/SatanMerde/D-moniakPatches | `GPL-3.0` | Instagram inbox/stories/reels UI customization parity | Curated into live-toggleable Aurora X0R v4.0 switches. |
| **Prophet1218 iris-patches** | https://github.com/Prophet1218/iris-patches | `GPL-3.0` | x86 `TranslatedStart`, TextureView video, VP9 preference, scroll-place preservation | Integrated with zero-R8 guards. |
| **Additional Instagram GPL-3.0 References** | [southstar21dev/southstar21-patches](https://github.com/southstar21dev/southstar21-patches) · [aic0d3r/oxbow](https://github.com/aic0d3r/oxbow) · [brosssh/morphe-patches](https://github.com/brosssh/morphe-patches) · [ahmedyarub/morphe-patches](https://github.com/ahmedyarub/morphe-patches) · [ineednotitle/Proteus-Patches](https://github.com/ineednotitle/Proteus-Patches) · [oomblues-ai/extra-morphe-patches-by-kveld](https://github.com/oomblues-ai/extra-morphe-patches-by-kveld) · [anddea/revanced-patches](https://github.com/anddea/revanced-patches) · [inotia00/revanced-patches](https://github.com/inotia00/revanced-patches) | `GPL-3.0` | Feed, Reels, Stories, profile & link-sanitization parity references *(note: `ReVanced/revanced-patches` observed HTTP 451 unavailable)* | Clean-room structural hooks; zero `NOASSERTION` code copied (`hemk651/meta-patches` excluded from code reuse). |
| **SysAdminDoc HushThreads** | https://github.com/SysAdminDoc/HushThreads | `GPL-3.0` | Threads `457` core suite, Master Pause/CrashGuard concepts, feed/comment filtering, media saving | Removed `allowScreenshotsPatch` + `WindowSecurityHook` (`edb3b886`), hardened `458+` `playInternal`/`PermalinkScreenCoordinator`, unified onto Aurora X0R v4.0 (222 languages). |
| **Additional Threads Bundles** | [durgesh0505/chiggi_morphe_patches](https://github.com/durgesh0505/chiggi_morphe_patches) · [MrxSiN/ThreadsHideAds](https://github.com/MrxSiN/ThreadsHideAds) · [kareemlukitomo/morphe-patches](https://github.com/kareemlukitomo/morphe-patches) | `GPL-3.0` | Threads ad/AD_ID stripping and packaging parity | Unified under Aurora X0R v4.0. |

### Discord (`com.discord`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **fyfixCOM fifix** | https://github.com/fyfixCOM/fifix | `GPL-3.0` | React Native / Hermes stability, keyword/long-message filters (`@2d810923`), scrollable `expandBar` | Reimplemented as zero-ID pure 7-bit ASCII ES5 `HBC98` JS bridge with ReDoS-safe rule compilation, non-mutating collapse, and automated Node regression suite (`test_discord_bootstrap.mjs`). |
| **Kevz-ozz Bettercord-Patches** | https://github.com/Kevz-ozz/Bettercord-Patches | `GPL-3.0` | Declutter, message guards, voice ergonomics research | Curated from 219 to 60 verified policy-clean hooks (`78718226`); strictly zero Nitro/badge/self-bot cheats. |
| **VenusIsJaded Venus-Patches** | https://github.com/VenusIsJaded/Venus-Patches | `GPL-3.0` | Hermes declutter & voice ergonomics research | Zero-ID dynamic resolution + Aurora X0R v4.0 + original SAF Font & Color-Emoji Studio (`#48`). |
| **JAPofc japatch** | https://github.com/JAPofc/japatch | `GPL-3.0` | Chat metadata & composer tools research | Pure ES5 7-bit ASCII integration. |
| **lildanlid1 Cordly** | https://github.com/lildanlid1/Cordly | `GPL-3.0` | Quest dock `AdCreativeType.NO_FILL` post-login crash research (`@a468e7e`) | Dynamic zero-module-ID `AdCreativeType.NO_FILL` sentinel fixing Issue `#26`. |
| **uta-a cadence & jrddupont discord-patches** | [uta-a/cadence](https://github.com/uta-a/cadence) · [jrddupont/discord-patches](https://github.com/jrddupont/discord-patches) | `GPL-3.0` | Voice & UI ergonomics parity | Live-toggleable Aurora X0R integration. |

### Google Maps (`com.google.android.apps.maps`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **johninnld nl-morphe-patches** | https://gitlab.com/johninnld/nl-morphe-patches | `GPL-3.0` | Maps `26.47` core compatibility, `maps-car` native Android Auto host, external road alerts, System Voice, microG-RE, offline saved places/timeline, speed/Flock cameras | Fixed `26.49` Explore Sheet (`HIDDEN` enum) & `SearchAds` Placemark `hasAd()` (`#28`), API 29 `getDisplay()`/`WindowInsets` crashes, API 31 `START_STICKY` location FGS crash, and added original Driving Profiles, Thermal Shield, SOS Card, Parking Saver, and `.gpx` Trip Computer. |
| **bearinmindcat morphe-patches** | https://github.com/bearinmindcat/morphe-patches | `GPL-3.0` | Ungoogled Maps UI/MediaPanel/SearchAds/BlackTheme/BetterOfflineMaps refinements | Fixed `26.49` `BetterOfflineMaps` `cmpg-double` ART `VerifyError` & `HideMapWatermark` `p0` clobber; unified into Aurora X0R v4.0. |
| **v1rtu0s Blitzer & Maps Patches** | [v1rtu0s/morphe-googlemaps-blitzer](https://github.com/v1rtu0s/morphe-googlemaps-blitzer) · [v1rtu0s/morphe-patches](https://github.com/v1rtu0s/morphe-patches) | `GPL-3.0` | Blitzer.de / Atudo live mobile speed camera alerts & route preview cameras (`@3cddd98`) | Unified with OSM/Flock/VIETMAP alert router. |
| **fangkampanat Automotive & GMaps** | [fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) · [fangkampanat/gmaps-patches](https://github.com/fangkampanat/gmaps-patches) | `GPL-3.0` | BYD EV battery/range navigation card & ElevenLabs AI voice UI | Unified under Aurora X0R v4.0 non-root settings. |
| **ShindouAris morphe-patches** | https://github.com/ShindouAris/morphe-patches | `GPL-3.0` | Nav button elevation, modded YTM mini-player, PiP, Live Update, non-root VIETMAP LIVE widget reader, `26.49` & MicroG-RE `7.5` diagnostics | Integrated non-root VIETMAP widget & `26.49` fixes. |
| **Dan1elTheMan1el Morphe-Patches** | https://github.com/Dan1elTheMan1el/Morphe-Patches | `GPL-3.0` | Map icons while navigating, 3D vehicle in all travel modes, Find Hub AA, Ditto vehicle | Verified in `ExtensionBridgeVerificationTest`. |
| **selim-durmus ungoogled-maps-local-enhancements** | https://github.com/selim-durmus/ungoogled-maps-local-enhancements | `GPL-3.0` | Offline Home & Work chips, on-device saved-place search (`26.49`) | Integrated into Aurora X0R live switches. |
| **shuili1013 Maps-AA-AnyMode-Morphe** | https://github.com/shuili1013/Maps-AA-AnyMode-Morphe | `GPL-3.0` | Android Auto unrestricted travel modes, two-wheeler default, template-only manifest | Integrated into `maps-car`. |
| **Additional Maps Cross-Verification** | [bartlomiejfornalczyk/morphe-patches](https://github.com/bartlomiejfornalczyk/morphe-patches) · [darkfakinaway69/byd-app-morphe-patches](https://github.com/darkfakinaway69/byd-app-morphe-patches) · [rhubarbshoelaces/morphe-patches](https://github.com/rhubarbshoelaces/morphe-patches) · [kennyric/byd-maps-patches](https://github.com/kennyric/byd-maps-patches) · [Johnnycyan/waze-morphe-patches](https://github.com/Johnnycyan/waze-morphe-patches) · [hyperstown/maps-patches](https://github.com/hyperstown/maps-patches) | `GPL-3.0` | BYD, route & Maps UI parity cross-verification | Structural integration under Aurora X0R v4.0. |

### SoundCloud (`com.soundcloud.android`), Spotify (`com.spotify.music`) & Netflix (`com.netflix.mediaclient`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **Allvoid arsound** | https://github.com/Allvoid/arsound | `GPL-3.0` | SoundCloud 10-band biquad EQ / reverb / ITU-R BS.1770 (`-14 LUFS`) DSP, ExoPlayer cache, Android Auto SDUI, Play Next FIFO, Whole Cover player, 120Hz, crash diagnostics | Added per-output-device (BT/DAC/Speaker) EQ auto-switching, synced LRCLIB lyrics + search, 30s Go+ preview skip, `WholeCoverPlayerPatch` D8 `p0`-reuse ART fix, and Media3 `WifiLock` fix. |
| **2kshoka morphe-patches** | https://github.com/2kshoka/morphe-patches | `GPL-3.0` | SoundCloud AGSL Liquid Glass tab bar & circular Sleep Timer dial | Added API 29–32 `RenderNode` backdrop gating and Android 17 GPU blur probe. |
| **Additional SoundCloud Bundles** | [gitlab.com/johninnld/nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches) · [longthree1/morphe-patches](https://github.com/longthree1/morphe-patches) · [V4n1X/morphe-patches](https://github.com/V4n1X/morphe-patches) · [kondratjev/morphe-patches](https://github.com/kondratjev/morphe-patches) · [hhgddd184-pixel/morphe-patches-sc](https://github.com/hhgddd184-pixel/morphe-patches-sc) *(formerly also `Hoo-dles/morphe-patches`, `lootdev78/psylos-morphe-patches`, currently 404)* | `GPL-3.0` | Playback ergonomics, SDUI Home filter, Upload/Bell visibility, AMOLED/nav bar | Unified into Aurora X0R v4.0 live toggles. |
| **spicetify morphe-patches** | https://github.com/spicetify/morphe-patches | `GPL-3.0` | Spotify Cosmos/Esperanto/Wire `PlayerBridge`, Shuffle+, Trash Bin, Keep Repeat One, Hide Podcasts, URL sanitization, TalkBack labels | Removed `Lp/*` anchors; added non-empty Home feed fail-safe (`#38`), circular Sleep Timer, A-B loop, SAF fonts, PBKDF2-100k Lock; zero DRM/paid-tier bypasses. |
| **Additional Spotify Bundles** | [pablobaro/pablobaro-morphe-patches](https://github.com/pablobaro/pablobaro-morphe-patches) · [sircoderin/morphe-patches](https://github.com/sircoderin/morphe-patches) · [sujaan13/spotify-scroll-lock-patches](https://github.com/sujaan13/spotify-scroll-lock-patches) · [farbener/shuffle-plus-spotify](https://github.com/farbener/shuffle-plus-spotify) · [DesmondNdunda/Nightwave](https://github.com/DesmondNdunda/Nightwave) · [dunecache/oyasumi-patches](https://github.com/dunecache/oyasumi-patches) · [menipdf-svg/Spotify-patch](https://github.com/menipdf-svg/Spotify-patch) · [miercolesv/miercolesv-patches](https://github.com/miercolesv/miercolesv-patches) | `GPL-3.0` | DarkPlayer, Clone, 3rd-party launcher widgets, Home/NowPlaying scroll fixes, Shuffle+ cooldown, AutoSkip, AudioOnly, pure-DEX speed flag, redacted diagnostics | Unified into one zero-`Lp/*` Aurora X0R v4.0 suite with no native shims or DRM bypasses. |
| **semicoloncolonel mobile-morphe-patches** | https://github.com/semicoloncolonel/mobile-morphe-patches | `GPL-3.0` | Netflix `libnfkill.so` non-root tamper bypass, `hidden_genres.tsv`, playback controls, still-watching, PiP/background, per-app proxy | Preserved Widevine L1 & verified 16 KB ELF alignment; expanded with MX-Player gestures, A-B loop, WCAG subtitle backdrop, Cinema Audio DSP, thermal refresh governor, and Aurora X0R v4.0. |
| **ajstrick81 morphe-androidtv-patches** | https://github.com/ajstrick81/morphe-androidtv-patches | `GPL-3.0` | Netflix network fingerprint minimization research | Integrated into mobile privacy toggles. |

### Chess.com (`com.chess`), CapCut (`com.lemon.lvoverseas`), Google Photos (`com.google.android.apps.photos`), Tinder (`com.tinder`), Gmail (`com.google.android.gm`), TikTok (`com.zhiliaoapp.musically`) & Duolingo (`com.duolingo`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **Chess.com Community Bundles** | [ImNoammm/Noams-Morphe-Patches](https://github.com/ImNoammm/Noams-Morphe-Patches) · [hyzor/hyzor-morphe-patches](https://github.com/hyzor/hyzor-morphe-patches) · [PrathxmOp/Prathxm-Patches](https://github.com/PrathxmOp/Prathxm-Patches) · [quwi26/Quwis-Patches](https://github.com/quwi26/Quwis-Patches) | `GPL-3.0` | Chess.com `4.10.33` Stockfish 19 post-game Game Review, Lichess Puzzles, arrows, LAN `sf-bridge`, Lichess Cloud Eval/Syzygy, Blindfold, coordinates, TTS, Zen/AMOLED, fair-play gate | Added compiled-MPE `ArrowsBar.readState()`/`bindState()` regression guard (`#45`), API 28–29 `BiometricAppLock` hardening, `169.254.169.254` SSRF deny in `NetEngine`, and Aurora X0R v4.0. |
| **CapCut Slimmer Credits** | [kveld9/kveld-extra-morphe-patches](https://codeberg.org/kveld9/kveld-extra-morphe-patches) · [durgesh0505/chiggi_morphe_patches](https://github.com/durgesh0505/chiggi_morphe_patches) | `GPL-3.0` | Only 2 non-entitlement slimmers retained (locale assets slimmer & native ad crash library slimmer) | All 12 previously copied `capcut/pro/` files were deleted and locked by `CapCutExtensionSyncTest.kt`; remaining 77 CapCut patches are clean-room KazeXor creator ergonomics. |
| **Google Photos Bundles** | [Akash-Sriram/morphe-patches](https://github.com/Akash-Sriram/morphe-patches) · [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches) · [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches) · [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced) · [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches) · [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner) | `GPL-3.0` | Google Photos `8.3.0` UI/banner declutter, v8.3 `TimelineSqlRewriter`, DCIM folder fixes, MicroG-RE | Purged Pixel/unlimited-storage spoofing (`edb3b886`); added lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hooks, PBKDF2-100k Lock, and Aurora X0R v4.0. |
| **Tinder Bundles** | [WaggBR/Wagg13Patch_Morphe](https://github.com/WaggBR/Wagg13Patch_Morphe) · [Kirby1997/morphe-patches](https://github.com/Kirby1997/morphe-patches) · [AWTMODS/AWT-Patches](https://github.com/AWTMODS/AWT-Patches) | `GPL-3.0` | Distance First, Block User button, Ads/Nimbus/Offer/Upsell removal, WebView preconnect crash fix, CMP consent suppression | Purged paid Unlimited Rewind, paywall, and screenshot bypasses; migrated to `17.46.1`; fixed MicroG default flag (`#21`); added daily swipe budget guard & Aurora X0R v4.0. |
| **Gmail Bundles** | [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches) · [Mlkem/Morphe](https://github.com/Mlkem/Morphe) | `GPL-3.0` | Inbox ads, Gemini AI & upsell cleanup, remote-image/tracker stripping, AMOLED, compact list, Mark as read notification, MicroG-RE, account switcher filter | Excluded Play Protect bypasses; added zero-R8 `GmailAccountVisibility`, Punycode External Link Guard, scoped `app.revanced.android.gms` check, PBKDF2-100k Lock, and Aurora X0R v4.0. |
| **TikTok Bundles** | [SysAdminDoc/hushfeed](https://github.com/SysAdminDoc/hushfeed) · [icysymmetra/tiktok-patches-for-morphe](https://github.com/icysymmetra/tiktok-patches-for-morphe) | `GPL-3.0` | Feed/Splash/Shop/LIVE/AIGC filtering, telemetry/Pitaya suppression, link sanitization, SDR/Original Audio/exact counts | Excluded watermark removal & DRM/integrity bypasses; added zero-R8 `zaxor_bootstrap`, `48.2.1` support, and Aurora X0R v4.0. |
| **Duolingo Bundles** | [hyzor/hyzor-morphe-patches](https://github.com/hyzor/hyzor-morphe-patches) · [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches) | `GPL-3.0` | Ad/telemetry neutralization, dynamic icon cleanup, dark theme concepts | Strictly excluded Super/Max/Play Integrity/timer cheats; preserved `FacebookContentProvider` OAuth; added zero-R8 color-literal AMOLED, Pomodoro Study Timer, and Aurora X0R v4.0. |


---

## 3. Third-Party Libraries & Datasets

| Project | Repository / URL | License | Usage |
| :--- | :--- | :--- | :--- |
| **Liquid-Glass-Android** | https://github.com/QWEA0/Liquid-Glass-Android | `MIT` | Refraction/dispersion shaders adapted in Zalo and Messenger Liquid Glass navigation bars (full MIT notice retained in derived files). |
| **Official Stockfish 19** | https://github.com/official-stockfish/Stockfish | `GPL-3.0` | Offline post-game analysis engine bundled for Chess.com (strictly disabled during live games). |
| **Lichess Chess Openings** | https://github.com/lichess-org/chess-openings | `CC0-1.0` | ECO opening book metadata bundled for Chess.com offline study. |
| **Lichess Puzzle Database** | https://database.lichess.org/ | `CC0-1.0` | Offline chess puzzle dataset for Chess.com study mode. |
| **ClearURLs Rules** | https://github.com/ClearURLs/Rules | `LGPL-3.0` | Tracking-parameter taxonomy referenced by clean-room URL sanitizers. |
| **Material Design Icons (Pictogrammers)** | https://github.com/Templarian/MaterialDesign | `Apache-2.0` | Vector icon paths in Threads X0R UI. |
| **Unicode CLDR** | https://www.unicode.org/license.txt | `Unicode-3.0` | ISO 639 / BCP 47 language, script, and territory metadata for the 222-language localization registry. |

---

## 4. Historical Attributions (Removed Applications)

The following applications existed in earlier repository waves (Waves P, U, V) and were **completely removed** from the source tree and distributed `.mpp` bundles in commits `9147003e` (`v1.93.0`) and `1d30613d` (`v1.95.0`, InShot). Their historical upstream attributions are retained here and in [`NOTICE`](../NOTICE) for Git-history transparency:

- **Gboard** (`jasonwu1994/Gboard-patches`, `havaem/Gboard-patches`, `JZ6/Flexboard`, `kveld9/kveld-morphe-patches`, `Akshayykadam/PixelBoard`, `muhib-karim/Rambler-Bangla`, `vortexnode/GboardSamsung`, `bin0culars/bin0culars-patches`, `abotmaker/gboard-rambler-enhancements`, `JacksonJones2003/immersive-keyboard-patches`, `leverageinventions/GboardTweaks`)
- **WhatsApp** (`mich111discord/MightyMichs-Patches`, `BOPBOP-glitch/WhatsApp-share`)
- **YouTube Kids / TV / Unplugged / VR** (`JoFSlash/morphe-patches`, `titaniumgui/yt-kids-morphe-patches`, `BIRDY141/Birdy-Patches`, `KyVexo/farotv-patches`, `ysamjo/morphe-patches`, `semicoloncolonel/tv-morphe-patches`, `commit-regrets/morphe-youtube-vr-patches`)
- **Telegram** (`SysAdminDoc/HushTelegram`, `rahul9999xda/morphe-patches`)
- **Candy Crush Saga** (`hxreborn/morphe-patches`)
- **Twitter / X** (`crimera/piko`)
- **Twitch** (`jordanwoodson/lurk-morphe-patches`, `sabopura/sabopura-morphe-patches`)
- **LINE** (`uta-a/linimal`)
- **Truecaller & CamScanner** (`heval99/Heval-Morphe-Patches`)
- **Brave Browser** (`zimza1abim/kanye-morphe-patches`, `beepboopmachine/brave-patches`, `dh6k/morphe-patches`, `bufferk/morphe-patches`, `RayBourn/medium`)
- **Reddit** (`jkennethcarino/adobo`, `bryceaspringfield/morphe-reddit-keyword-filter`, `Santodan/santodan-patches`, `DrTron1c/reddit-user-insights`, `henr1klmb/henr1k-patches`, `beepboopmachine/redsave`, `the-nelsonator/custom-morphe-patches`, `pomee4/morphe-patches`, `Mubelotix/my-morphe-patches`, `warleysr/reddit-nsfw-blocker`, `TahmidSummy/proxy-patches`)
- **TikTok Lite** (`KyVexo/tiktok-lite-patches`)
- **Pinterest** (`SysAdminDoc/HushPinterest`, `browzomje/browzomje-patches`, `archivesteak/Quest`, `SouBryan/pinterest-morphed`, `binarymend/morphe-patches`)
- **Snapchat, VSCO, Deezer, PicsArt, 1.1.1.1, Alight Motion, InShot, Lightroom, Remini, KineMaster, Subway Surfers, Netflix TV** (`josselinonduty/morphe-patches`, `Rov3r/morphe-patches`, `LuckyTheCookie/unison-morphe-patches`, and clean-room non-entitlement implementations)
