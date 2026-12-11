/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/NetflixFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Curated 14-suite Netflix Flagship catalog (consolidated from 71, 0 feature loss)

package app.zaxor.patches.netflix

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.ads.blockUmaPopupsPatch
import app.zaxor.patches.netflix.ads.declutterHomeFeedPatch
import app.zaxor.patches.netflix.ads.disableSmartDownloadsPatch
import app.zaxor.patches.netflix.ads.hideGamesRowsPatch
import app.zaxor.patches.netflix.ads.hidePauseAdsPatch
import app.zaxor.patches.netflix.ads.hidePlayerButtonsPatch
import app.zaxor.patches.netflix.ads.hideRatingPromptPatch
import app.zaxor.patches.netflix.ads.muteFeedTrailersPatch
import app.zaxor.patches.netflix.ads.removeNavTabsPatch
import app.zaxor.patches.netflix.ads.skipAdsPatch
import app.zaxor.patches.netflix.appearance.amoledDarkThemePatch
import app.zaxor.patches.netflix.appearance.appRefreshRatePatch
import app.zaxor.patches.netflix.appearance.autoSelectProfilePatch
import app.zaxor.patches.netflix.appearance.customBrowseFontScalePatch
import app.zaxor.patches.netflix.appearance.disableHapticFeedbackPatch
import app.zaxor.patches.netflix.appearance.doubleBackExitPatch
import app.zaxor.patches.netflix.appearance.enableSplitScreenPatch
import app.zaxor.patches.netflix.appearance.grayscaleBrowseModePatch
import app.zaxor.patches.netflix.appearance.hiddenCategoriesPatch
import app.zaxor.patches.netflix.appearance.skipStartupSplashPatch
import app.zaxor.patches.netflix.appearance.storageArtworkCleanerPatch
import app.zaxor.patches.netflix.appearance.thermalPlaybackGovernorPatch
import app.zaxor.patches.netflix.appearance.unlockCatalogLanguagesPatch
import app.zaxor.patches.netflix.appearance.watchTimeGuardPatch
import app.zaxor.patches.netflix.appearance.watchlistNotesPatch
import app.zaxor.patches.netflix.playback.audioChannelBalancePatch
import app.zaxor.patches.netflix.playback.audioVolumeBoostPatch
import app.zaxor.patches.netflix.playback.autoPauseNoisyPatch
import app.zaxor.patches.netflix.playback.autoSkipPatch
import app.zaxor.patches.netflix.playback.backgroundPlaybackPatch
import app.zaxor.patches.netflix.playback.cinemaNightFilterPatch
import app.zaxor.patches.netflix.playback.customControlsTimeoutPatch
import app.zaxor.patches.netflix.playback.customHoldSpeedPatch
import app.zaxor.patches.netflix.playback.customSeekStepPatch
import app.zaxor.patches.netflix.playback.customSubtitleStylePatch
import app.zaxor.patches.netflix.playback.defaultVideoZoomPatch
import app.zaxor.patches.netflix.playback.disableAutoplayPatch
import app.zaxor.patches.netflix.playback.disablePauseTimeoutPatch
import app.zaxor.patches.netflix.playback.disablePostPlayShrinkPatch
import app.zaxor.patches.netflix.playback.earHealthGuardPatch
import app.zaxor.patches.netflix.playback.enablePictureInPicturePatch
import app.zaxor.patches.netflix.playback.expandedPlaybackSpeedPatch
import app.zaxor.patches.netflix.playback.hideContentAdvisoryPatch
import app.zaxor.patches.netflix.playback.highContrastSubtitleBoxPatch
import app.zaxor.patches.netflix.playback.horizontalSwipeSeekPatch
import app.zaxor.patches.netflix.playback.keepBrightnessPatch
import app.zaxor.patches.netflix.playback.keepScreenAwakePatch
import app.zaxor.patches.netflix.playback.offlineDownloadTweaksPatch
import app.zaxor.patches.netflix.playback.perDeviceAudioProfilesPatch
import app.zaxor.patches.netflix.playback.playerABLoopPatch
import app.zaxor.patches.netflix.playback.playerOrientationPatch
import app.zaxor.patches.netflix.playback.playerSwipeGesturesPatch
import app.zaxor.patches.netflix.playback.playerTouchLockPatch
import app.zaxor.patches.netflix.playback.preferredLanguagePatch
import app.zaxor.patches.netflix.playback.removeBitrateCapPatch
import app.zaxor.patches.netflix.playback.respectRotationLockPatch
import app.zaxor.patches.netflix.playback.sceneBookmarksPatch
import app.zaxor.patches.netflix.playback.skipStillWatchingPatch
import app.zaxor.patches.netflix.playback.unlockCodecsAndHdrPatch
import app.zaxor.patches.netflix.playback.volumeKeySeekPatch
import app.zaxor.patches.netflix.privacy.blockPromoNotificationsPatch
import app.zaxor.patches.netflix.privacy.blockTelemetryPatch
import app.zaxor.patches.netflix.privacy.bypassForcedUpdatePatch
import app.zaxor.patches.netflix.privacy.hideDeviceIdentifiersPatch
import app.zaxor.patches.netflix.privacy.netflixAppLockPatch
import app.zaxor.patches.netflix.privacy.sanitizeShareLinksPatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE

/**
 * Curated 11 composed Netflix Flagship Suites (plus 3 standalone patches:
 * Per-app SOCKS5 / HTTP proxy, Custom app name, Disable Play Store auto-updates = 14 total).
 * Consolidates all 71 Netflix patches with zero feature loss and zero external name collisions.
 */

@Suppress("unused")
val netflixCoreHubSuitePatch = patch(
    name = "Netflix X0R Core & Aurora Hub",
    description = "Widevine-L1 safe KazeXor native launch guard, Aurora X0R v5.0 Spatial Glass Settings Hub (222+ languages, Dual When ON / When OFF cards, Safe Mode, Hook Health & .kxprof backup), Forced-Update Skip & symlink-safe Artwork Cache Cleaner.",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        bypassTamperProtectionPatch,
        netflixSettingsMenuPatch,
        bypassForcedUpdatePatch,
        storageArtworkCleanerPatch,
    )
}

@Suppress("unused")
val netflixAdFreeHomeSuitePatch = patch(
    name = "Ad-Free & Clean Home Feed Shield",
    description = "Skips pre/mid/post-roll video ads and pause ads, blocks UMA upsell popups, declutters Home feed rows, hides Games rows & Play Store rating prompts, mutes browse trailers, removes unwanted bottom navigation tabs, disables Smart Downloads & blocks promo notifications.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        skipAdsPatch,
        hidePauseAdsPatch,
        blockUmaPopupsPatch,
        declutterHomeFeedPatch,
        hideGamesRowsPatch,
        hideRatingPromptPatch,
        muteFeedTrailersPatch,
        removeNavTabsPatch,
        disableSmartDownloadsPatch,
        blockPromoNotificationsPatch,
    )
}

@Suppress("unused")
val netflixCodecsHdrSuitePatch = patch(
    name = "Cinema Codecs, HDR & Bitrate Suite",
    description = "Unlocks AV1, HDR10, Dolby Vision & AV1 HDR10+, removes cellular 600 kbps bitrate caps, enables offline surround download tweaks, background playback, always-available Picture-in-Picture, split-screen multi-window, auto-profile selection & fast startup splash/Tudum skip.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        unlockCodecsAndHdrPatch,
        removeBitrateCapPatch,
        offlineDownloadTweaksPatch,
        backgroundPlaybackPatch,
        enablePictureInPicturePatch,
        enableSplitScreenPatch,
        autoSelectProfilePatch,
        skipStartupSplashPatch,
    )
}

@Suppress("unused")
val netflixSmartSkipBingeSuitePatch = patch(
    name = "Smart Skip, Autoplay & Binge Controls",
    description = "Auto-skips intros, recaps & credits, controls trailer and next-episode autoplay, disables pause timeout, post-play credit shrink & 'Are you still watching?' prompts, hides content advisory badges & adds a local Watch-Time Binge Guard.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        autoSkipPatch,
        disableAutoplayPatch,
        disablePauseTimeoutPatch,
        disablePostPlayShrinkPatch,
        skipStillWatchingPatch,
        hideContentAdvisoryPatch,
        watchTimeGuardPatch,
    )
}

@Suppress("unused")
val netflixPlayerToolboxSuitePatch = patch(
    name = "Player X0R Toolbox, Speed & Bookmarks",
    description = "Draggable in-player X0R Quick Toolbox with precision A-B dialogue loop, 32 scene bookmarks, expanded & persistent playback speed, custom hold-to-speedup rate, custom double-tap seek step, player controls auto-hide timeout, Sleep Timer & customizable player overlay buttons.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerABLoopPatch,
        sceneBookmarksPatch,
        expandedPlaybackSpeedPatch,
        customHoldSpeedPatch,
        customSeekStepPatch,
        customControlsTimeoutPatch,
        keepScreenAwakePatch,
        hidePlayerButtonsPatch,
    )
}

@Suppress("unused")
val netflixProGesturesZoomSuitePatch = patch(
    name = "Pro Gestures, Zoom & Touch Lock",
    description = "MX-style vertical brightness & volume swipe gestures, horizontal swipe-to-seek, volume-key long-press seek, 1-tap Player Child Touch Lock, default fill-screen zoom, custom player orientation & system rotation lock, plus system brightness preservation.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerSwipeGesturesPatch,
        horizontalSwipeSeekPatch,
        volumeKeySeekPatch,
        playerTouchLockPatch,
        defaultVideoZoomPatch,
        playerOrientationPatch,
        respectRotationLockPatch,
        keepBrightnessPatch,
    )
}

@Suppress("unused")
val netflixProAudioSuitePatch = patch(
    name = "Pro Audio Boost, Balance & Ear Guard",
    description = "Hardware Loudness Enhancer audio boost, Left/Right stereo channel balance, Safe Listening Ear Health Guard, Per-Device audio profiles (headphones/speaker/Bluetooth) & auto-pause on headphone disconnect (Widevine-L1 safe).",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        audioVolumeBoostPatch,
        audioChannelBalancePatch,
        earHealthGuardPatch,
        perDeviceAudioProfilesPatch,
        autoPauseNoisyPatch,
    )
}

@Suppress("unused")
val netflixSubtitlesLanguageSuitePatch = patch(
    name = "Subtitles, Catalog & Language Lab",
    description = "Persistent default audio & subtitle language preference, Catalog Language Unlocker (browse titles in other locales without VPN), Custom Subtitle Styling & High-Contrast WCAG AA subtitle backdrop enhancer.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        preferredLanguagePatch,
        unlockCatalogLanguagesPatch,
        customSubtitleStylePatch,
        highContrastSubtitleBoxPatch,
    )
}

@Suppress("unused")
val netflixOledCinemaSuitePatch = patch(
    name = "OLED Cinema, Night Filter & 120Hz",
    description = "True-black OLED cinema theme, Cinema Night Filter / Extra-Dim / OLED Blackout, Grayscale late-night browse mode, 60/90/120Hz refresh rate lock with Thermal Playback Governor, browse card font scale, player haptic silence & Double-Back to exit.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        amoledDarkThemePatch,
        cinemaNightFilterPatch,
        grayscaleBrowseModePatch,
        appRefreshRatePatch,
        thermalPlaybackGovernorPatch,
        customBrowseFontScalePatch,
        disableHapticFeedbackPatch,
        doubleBackExitPatch,
    )
}

@Suppress("unused")
val netflixHiddenCategoriesSuitePatch = patch(
    name = "Hidden Categories & Watchlist Studio",
    description = "Unlocks Netflix's hidden secret genre codes browser with Surprise Me randomizer, plus local offline Watchlist & Episode Notes Vault.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        hiddenCategoriesPatch,
        watchlistNotesPatch,
    )
}

@Suppress("unused")
val netflixPrivacySecuritySuitePatch = patch(
    name = "Biometric Lock & Anti-Tracking Shield",
    description = "Fail-closed Biometric & PIN app lock, telemetry & analytics blocker, device identifier & VPN privacy masking, and tracking-free sharing link sanitizer.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        netflixAppLockPatch,
        blockTelemetryPatch,
        hideDeviceIdentifiersPatch,
        sanitizeShareLinksPatch,
    )
}
