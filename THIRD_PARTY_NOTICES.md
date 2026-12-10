# Third-Party Notices

KazeXor Patches is licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)).  
This file preserves required copyright notices, trademark/naming restrictions, and third-party license attributions for all software, patch derivations, and datasets used in KazeXor Patches.

For the full repository-by-repository attribution table with direct URLs and technical modification notes, see [`docs/UPSTREAM.md`](docs/UPSTREAM.md) and [`NOTICE`](NOTICE).

---

## 1. Morphe GPL-3.0 §7(c) Project Name Restriction

KazeXor Patches is an independent community patch bundle compatible with Morphe. It is **not** affiliated with, endorsed by, or authored by the Morphe project. Per Morphe's GPL-3.0 §7(c) additional terms (preserved in full in [`NOTICE`](NOTICE)):

- The name "Morphe" is used solely in a descriptive compatibility context (e.g., "compatible with Morphe").
- This project uses its own distinct name and branding (**KazeXor Patches**).

---

## 2. Third-Party Libraries & Embedded Datasets

### Liquid-Glass-Android (`MIT License`)
- **Source:** https://github.com/QWEA0/Liquid-Glass-Android
- **Copyright:** Copyright (c) 2025–2026 pandadog
- **Used in:** Zalo and Messenger Liquid Glass navigation bar extensions (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/`, Messenger AGSL glass shaders). Full MIT license text is preserved in derived source files.

### Official Stockfish 19 (`GNU General Public License v3.0`)
- **Source:** https://github.com/official-stockfish/Stockfish
- **Used in:** Chess.com offline post-game analysis extension (strictly disabled during live online games).

### Lichess Chess Openings & Puzzle Database (`CC0-1.0 Universal`)
- **Sources:** https://github.com/lichess-org/chess-openings · https://database.lichess.org/
- **Used in:** Chess.com offline ECO opening book and puzzle study database.

### ClearURLs Rules (`LGPL-3.0`)
- **Source:** https://github.com/ClearURLs/Rules
- **Used in:** Tracking-parameter reference taxonomy across clean-room URL sanitizers.

### MicroG-RE (`Apache License 2.0`)
- **Source:** https://github.com/MorpheApp/MicroG-RE
- **Used in:** Side-by-side non-root GmsCore compatibility integration across Google Maps, Google Photos, Gmail, and Zalo Drive backup.

### Material Design Icons / Pictogrammers (`Apache License 2.0`)
- **Source:** https://github.com/Templarian/MaterialDesign
- **Used in:** Vector icon paths in Threads X0R UI.

### Unicode CLDR Data (`Unicode License v3`)
- **Source:** https://www.unicode.org/license.txt
- **Copyright:** Copyright © 1991–2026 Unicode, Inc.
- **Used in:** ISO 639 / BCP 47 language, script, and territory metadata for the 222-language Patch Settings localization engine (`shared-ui/` and `docs/l10n/`).

### MessengerEx (`MIT License`) & FacebookGoodies (`Apache License 2.0`)
- **Sources:** https://github.com/C10udburst/MessengerEx · https://github.com/YMGPwcca/FacebookGoodies
- **Used in:** Public technical research references for Messenger Analytics2 upload service and `589` inbox ad filtering (clean-room implementation).

---

## 3. Upstream Open-Source Patch Bundles (`GPL-3.0`)

Portions of KazeXor Patches are derived from or adapted from GPL-3.0 community Morphe patch bundles. Copyright remains with the respective upstream authors, and all derivative works in this repository are distributed under GPL-3.0 in compliance with GPL-3.0 §5 and §7(b)/(c)/(e):

- **Framework:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches`
- **Zalo:** `Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, `PATCoder97/morphe-zalo-tp75`, `rustybrozen/anhpan-patches`, `segfawlt/morphe-patches-zalo`, `MrZen287/zensetting-patches`, `mnhqngl/quang-patches`, `ElectroHeavenVN/morphe-patches`
- **Locket Widget:** `RyuuseiAkira/locket-patches`, `toidicakhia/morphe-app-patches`
- **Facebook & Facebook Lite:** `SysAdminDoc/HushFacebook`, `andrewliang25/morphe-patches`, `RookieEnough/De-Vanced`, `Just-a-lurker/facebook-morphe-patches`, `Prophet1218/Facebook-patches`, `SapitoSucio/FroggoMorphePatches`, `meridianfresco/morphe-meta-patches`, `sonnytf/patches`
- **Messenger:** `SysAdminDoc/HushMessenger`, `Just-a-lurker/messenger-morphe-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `Prophet1218/Facebook-patches`, `mnhqngl/quang-patches`
- **Instagram:** `SysAdminDoc/HushGram`, `crimera/piko`, `Sayan201/jellyfinsta-morphe`, `SatanMerde/D-moniakPatches`, `Prophet1218/iris-patches`, `southstar21dev/southstar21-patches`, `aic0d3r/oxbow`, `brosssh/morphe-patches`, `ahmedyarub/morphe-patches`, `ineednotitle/Proteus-Patches`, `oomblues-ai/extra-morphe-patches-by-kveld`, `anddea/revanced-patches`, `inotia00/revanced-patches`
- **Threads:** `SysAdminDoc/HushThreads`, `durgesh0505/chiggi_morphe_patches`, `MrxSiN/ThreadsHideAds`, `kareemlukitomo/morphe-patches`, `zeldrisho/morphe-patches`
- **Discord:** `fyfixCOM/fifix`, `Kevz-ozz/Bettercord-Patches`, `VenusIsJaded/Venus-Patches`, `JAPofc/japatch`, `lildanlid1/Cordly`, `uta-a/cadence`, `jrddupont/discord-patches`
- **Google Maps:** `johninnld/nl-morphe-patches` (GitLab), `bearinmindcat/morphe-patches`, `v1rtu0s/morphe-googlemaps-blitzer`, `v1rtu0s/morphe-patches`, `fangkampanat/google-maps-automotive-patches`, `fangkampanat/gmaps-patches`, `ShindouAris/morphe-patches`, `Dan1elTheMan1el/Morphe-Patches`, `selim-durmus/ungoogled-maps-local-enhancements`, `shuili1013/Maps-AA-AnyMode-Morphe`, `bartlomiejfornalczyk/morphe-patches`, `darkfakinaway69/byd-app-morphe-patches`, `rhubarbshoelaces/morphe-patches`, `kennyric/byd-maps-patches`, `Johnnycyan/waze-morphe-patches`, `hyperstown/maps-patches`
- **SoundCloud:** `Allvoid/arsound`, `2kshoka/morphe-patches`, `johninnld/nl-morphe-patches` (GitLab), `longthree1/morphe-patches`, `V4n1X/morphe-patches`, `kondratjev/morphe-patches`, `hhgddd184-pixel/morphe-patches-sc`
- **Spotify:** `spicetify/morphe-patches`, `pablobaro/pablobaro-morphe-patches`, `sircoderin/morphe-patches`, `sujaan13/spotify-scroll-lock-patches`, `farbener/shuffle-plus-spotify`, `DesmondNdunda/Nightwave`, `dunecache/oyasumi-patches`, `johninnld/nl-morphe-patches` (GitLab), `menipdf-svg/Spotify-patch`, `miercolesv/miercolesv-patches`
- **Netflix:** `semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`
- **Chess.com:** `ImNoammm/Noams-Morphe-Patches`, `hyzor/hyzor-morphe-patches`, `PrathxmOp/Prathxm-Patches`, `quwi26/Quwis-Patches`
- **CapCut (2 retained slimmers only):** `kveld9/kveld-extra-morphe-patches` (Codeberg), `durgesh0505/chiggi_morphe_patches`
- **Google Photos:** `Akash-Sriram/morphe-patches`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`
- **Tinder:** `WaggBR/Wagg13Patch_Morphe`, `Kirby1997/morphe-patches`, `AWTMODS/AWT-Patches`
- **Gmail:** `bearinmindcat/morphe-patches`, `Mlkem/Morphe`
- **TikTok:** `SysAdminDoc/hushfeed`, `icysymmetra/tiktok-patches-for-morphe`
- **Duolingo:** `hyzor/hyzor-morphe-patches`, `hxreborn/morphe-patches`

Historical attributions for the 30 applications removed in `v1.93.0` (`9147003e`) and `v1.95.0` (`1d30613d`, InShot) are preserved in [`NOTICE`](NOTICE) and [`docs/UPSTREAM.md`](docs/UPSTREAM.md#historical-attributions-removed-applications).
