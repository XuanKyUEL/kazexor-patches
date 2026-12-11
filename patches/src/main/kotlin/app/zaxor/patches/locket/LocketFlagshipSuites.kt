/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Curated 18-suite Locket Flagship catalog (consolidated from 132, 0 feature loss)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.ads.removeAdsPatch
import app.zaxor.patches.locket.camera.alwaysOnTorchPatch
import app.zaxor.patches.locket.camera.alwaysShowZoomButtonPatch
import app.zaxor.patches.locket.camera.autoSaveSentMomentsPatch
import app.zaxor.patches.locket.camera.boomerangSlideshowPatch
import app.zaxor.patches.locket.camera.burstPhotoboothPatch
import app.zaxor.patches.locket.camera.cameraBrightnessBoostPatch
import app.zaxor.patches.locket.camera.cameraExposureAndFocusPatch
import app.zaxor.patches.locket.camera.cameraGesturesAndRemotePatch
import app.zaxor.patches.locket.camera.cameraGridOverlayPatch
import app.zaxor.patches.locket.camera.cameraOrientationRotationPatch
import app.zaxor.patches.locket.camera.cameraRollHomePreviewPatch
import app.zaxor.patches.locket.camera.capCameraPhotoResolutionPatch
import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
import app.zaxor.patches.locket.camera.customLut3DStudioPatch
import app.zaxor.patches.locket.camera.defaultBackCameraPatch
import app.zaxor.patches.locket.camera.doodleBlurEditorPatch
import app.zaxor.patches.locket.camera.dualCameraPipPatch
import app.zaxor.patches.locket.camera.exifWatermarkAndSignaturePatch
import app.zaxor.patches.locket.camera.extraCaptionPresetsPatch
import app.zaxor.patches.locket.camera.fasterCameraShutterPatch
import app.zaxor.patches.locket.camera.fasterPhotoFallbackPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.forceJpegUploadsPatch
import app.zaxor.patches.locket.camera.forceSilentShutterPatch
import app.zaxor.patches.locket.camera.granularCaptionFiltersPatch
import app.zaxor.patches.locket.camera.halfFrameDiptychPatch
import app.zaxor.patches.locket.camera.highContrastCameraHudPatch
import app.zaxor.patches.locket.camera.highQualityMediaPatch
import app.zaxor.patches.locket.camera.interactiveZoomPickerPatch
import app.zaxor.patches.locket.camera.keepHolidayCaptionsPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.liveDynamicBadgesPatch
import app.zaxor.patches.locket.camera.localDraftsVaultPatch
import app.zaxor.patches.locket.camera.mechanicalShutterSoundPatch
import app.zaxor.patches.locket.camera.microphoneTogglePatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.nightBoostAndOpticalProPatch
import app.zaxor.patches.locket.camera.noCropGalleryFitPatch
import app.zaxor.patches.locket.camera.offlineCaptionMusicHistoryPatch
import app.zaxor.patches.locket.camera.opticalLensFxPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.preventDoubleShutterPatch
import app.zaxor.patches.locket.camera.proCameraStudioPatch
import app.zaxor.patches.locket.camera.proColorToneStudioPatch
import app.zaxor.patches.locket.camera.quickCaptionTemplatesPatch
import app.zaxor.patches.locket.camera.retroDateStampPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.smoothCameraRenderPatch
import app.zaxor.patches.locket.camera.stickerOverlayEditorPatch
import app.zaxor.patches.locket.camera.storyCardStudioPatch
import app.zaxor.patches.locket.camera.textStatusStudioPatch
import app.zaxor.patches.locket.camera.unlimitedCaptionsPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.unlockQrCodePatch
import app.zaxor.patches.locket.camera.unmirrorSelfiePatch
import app.zaxor.patches.locket.camera.videoBgmVoiceFxPatch
import app.zaxor.patches.locket.camera.videoFiltersAndStampPatch
import app.zaxor.patches.locket.camera.videoPassthroughPatch
import app.zaxor.patches.locket.camera.videoPlaybackControlPatch
import app.zaxor.patches.locket.camera.videoSpeedAndMutePatch
import app.zaxor.patches.locket.camera.vietnameseCaptionPresetsPatch
import app.zaxor.patches.locket.camera.virtualHorizonAndProHudPatch
import app.zaxor.patches.locket.camera.volumeZoomAndTimerPatch
import app.zaxor.patches.locket.camera.weatherLocationSpooferPatch
import app.zaxor.patches.locket.camera.zodiacSeasonSpooferPatch
import app.zaxor.patches.locket.camera.zoomTapStopsPatch
import app.zaxor.patches.locket.gold.celebrityStarBadgePatch
import app.zaxor.patches.locket.gold.customGoldColorPatch
import app.zaxor.patches.locket.history.customQuickReactionsPatch
import app.zaxor.patches.locket.history.exactTimestampsPatch
import app.zaxor.patches.locket.history.fixHistoryReactionsPatch
import app.zaxor.patches.locket.history.hideHistoryFriendCardPatch
import app.zaxor.patches.locket.history.historyCacheAndEventsPatch
import app.zaxor.patches.locket.history.iosSmoothHistoryBoostPatch
import app.zaxor.patches.locket.history.keepReactionAnimationsPatch
import app.zaxor.patches.locket.history.monthlyRewind247Patch
import app.zaxor.patches.locket.history.unlockCatchUpPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.misc.keepScreenAwakePatch
import app.zaxor.patches.locket.misc.locketWrappedStatsPatch
import app.zaxor.patches.locket.misc.memoriesCalendarAndFavoritesPatch
import app.zaxor.patches.locket.misc.nativeUxPolishPackPatch
import app.zaxor.patches.locket.misc.remoteConfigExplorerPatch
import app.zaxor.patches.locket.misc.scheduledLocketQueuePatch
import app.zaxor.patches.locket.misc.streakNudgeSilencerPatch
import app.zaxor.patches.locket.misc.uploadSizeDebugPatch
import app.zaxor.patches.locket.network.showEmailLoginPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.accountExportAndLinkPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.chatExportPatch
import app.zaxor.patches.locket.privacy.chatGhostModePatch
import app.zaxor.patches.locket.privacy.disableTrackingPatch
import app.zaxor.patches.locket.privacy.friendNotificationMutePatch
import app.zaxor.patches.locket.privacy.ghostModePatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.privacy.momentSearchAndVaultPatch
import app.zaxor.patches.locket.privacy.notificationPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.panicPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.privacyExifScrubberPatch
import app.zaxor.patches.locket.privacy.recentsPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.unlockGroupsAndRollcallPatch
import app.zaxor.patches.locket.privacy.unsendDeletePatch
import app.zaxor.patches.locket.privacy.usernameInFriendListsPatch
import app.zaxor.patches.locket.privacy.usernameLookupBypassPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.autoSaveVipMomentsPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.share.removeShareWatermarksPatch
import app.zaxor.patches.locket.share.saveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.ui.amoledBackdropThemePatch
import app.zaxor.patches.locket.ui.backgroundBlurPatch
import app.zaxor.patches.locket.ui.copyTextPatch
import app.zaxor.patches.locket.ui.customAppFontPatch
import app.zaxor.patches.locket.ui.defaultStartTabPatch
import app.zaxor.patches.locket.ui.disableHapticsPatch
import app.zaxor.patches.locket.ui.flashListGalleryPatch
import app.zaxor.patches.locket.ui.fullResAvatarSavePatch
import app.zaxor.patches.locket.ui.hideRollcallBannersPatch
import app.zaxor.patches.locket.ui.hideUpgradePromptsPatch
import app.zaxor.patches.locket.ui.highRefreshRatePatch
import app.zaxor.patches.locket.updates.bypassForcedUpdatesPatch
import app.zaxor.patches.locket.widget.cleanMinimalWidgetPatch
import app.zaxor.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import app.zaxor.patches.locket.widget.vipWidgetStudioPatch
import app.zaxor.patches.locket.widget.widgetBatteryThrottlePatch
import app.zaxor.patches.locket.widget.widgetControlPatch
import app.zaxor.patches.locket.widget.widgetProAndEncryptedBackupPatch

/**
 * Curated 15 composed Locket Widget Flagship Suites (plus 3 standalone patches:
 * App icon studio (35 icons), Custom app name, Disable Play Store auto-updates = 18 total).
 * Consolidates all 132 Locket patches with zero feature loss and zero external name collisions.
 */

@Suppress("unused")
val locketCoreHubSuitePatch = patch(
    name = "Locket X0R Core & Aurora Hub",
    description = "Core Firebase signature compatibility, Aurora X0R v5.0 Spatial Glass Settings Hub (222+ languages, Dual When ON / When OFF cards, Safe Mode, Hook Health & .kxprof backup), Live Remote Config Inspector, Native UI Polish, Forced-Update Skip, Email Sign-In & Upload Size HUD.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        bypassForcedUpdatesPatch,
        showEmailLoginPatch,
        remoteConfigExplorerPatch,
        nativeUxPolishPackPatch,
        uploadSizeDebugPatch,
    )
}

@Suppress("unused")
val locketProCameraEngineSuitePatch = patch(
    name = "Pro Camera Engine & Shutter Lab",
    description = "Low-latency instant camera shutter, 92% high-clarity JPEG & 1080p capture, preview snapshot fallback, accidental double-shutter debounce, high-fluidity UI rendering, rear-lens launch, unmirrored selfie, landscape rotation, home gallery preview, silent mode & mechanical shutter sounds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        fasterCameraShutterPatch,
        fasterPhotoFallbackPatch,
        preventDoubleShutterPatch,
        smoothCameraRenderPatch,
        capCameraPhotoResolutionPatch,
        highQualityMediaPatch,
        forceJpegUploadsPatch,
        defaultBackCameraPatch,
        unmirrorSelfiePatch,
        cameraOrientationRotationPatch,
        cameraRollHomePreviewPatch,
        forceSilentShutterPatch,
        mechanicalShutterSoundPatch,
    )
}

@Suppress("unused")
val locketOpticalControlsSuitePatch = patch(
    name = "Optical Pro, Zoom & Hardware Controls",
    description = "Always-visible zoom button, interactive 0.5x–5x zoom picker bar, optical zoom tap stops, Pro EV exposure & focus ring, Night Low-Light Boost, screen brightness boost, selfie fill-light, continuous hold-to-torch LED, composition grid, virtual horizon HUD, high-contrast outdoor HUD, volume-key zoom/timer, Bluetooth/shake shutter & video mic mute.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        alwaysShowZoomButtonPatch,
        interactiveZoomPickerPatch,
        zoomTapStopsPatch,
        cameraExposureAndFocusPatch,
        nightBoostAndOpticalProPatch,
        cameraBrightnessBoostPatch,
        selfieScreenFlashPatch,
        alwaysOnTorchPatch,
        cameraGridOverlayPatch,
        virtualHorizonAndProHudPatch,
        highContrastCameraHudPatch,
        volumeZoomAndTimerPatch,
        cameraGesturesAndRemotePatch,
        microphoneTogglePatch,
    )
}

@Suppress("unused")
val locketFilmLutFxSuitePatch = patch(
    name = "Analog Film, 3D LUT & Optical FX Studio",
    description = "15 real-time GPU iOS/Film filters, live viewfinder Pro Color Tone & .cube 3D LUT cinema grading, CineStill 800T Halation & Light Leaks, 0.5x Fisheye/Bokeh/Auto-HDR, Pro-Mist glow & Leica frames, retro film date stamp & real EXIF camera signature.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        liveCameraFiltersPatch,
        proColorToneStudioPatch,
        customLut3DStudioPatch,
        cinemaFilmFxPatch,
        opticalLensFxPatch,
        proCameraStudioPatch,
        retroDateStampPatch,
        exifWatermarkAndSignaturePatch,
    )
}

@Suppress("unused")
val locketDualCamPhotoboothSuitePatch = patch(
    name = "Dual-Cam, Half-Frame & Photobooth Studio",
    description = "BeReal-style Dual-Camera PiP, Olympus Pen F 35mm Half-Frame Diptych, Live 4-Shot Burst Photobooth, hardware H.264 Boomerang & Photo-to-Video Reels, No-Crop gallery blur & Polaroid frames, 9:16 Story Card Studio & Aesthetic Text Status Studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        dualCameraPipPatch,
        halfFrameDiptychPatch,
        burstPhotoboothPatch,
        boomerangSlideshowPatch,
        noCropGalleryFitPatch,
        storyCardStudioPatch,
        textStatusStudioPatch,
    )
}

@Suppress("unused")
val locketVideoBgmStudioSuitePatch = patch(
    name = "Pro Video Speed, BGM & Playback Studio",
    description = "Zero-recrop square video passthrough, GPU video filters & date stamps, Slow-Mo/2x speed & mute export, Video Voice FX & custom MP3/M4A BGM mixer, plus Wi-Fi / tap-to-play adaptive autoplay & bandwidth saver.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        videoPassthroughPatch,
        videoFiltersAndStampPatch,
        videoSpeedAndMutePatch,
        videoBgmVoiceFxPatch,
        videoPlaybackControlPatch,
    )
}

@Suppress("unused")
val locketDoodleEditorSuitePatch = patch(
    name = "Doodle, Mosaic & Sticker Cutout Editor",
    description = "Built-in touch photo editor for freehand drawing & privacy mosaic blur, interactive transparent PNG sticker cutout editor, and local offline drafts vault.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        doodleBlurEditorPatch,
        stickerOverlayEditorPatch,
        localDraftsVaultPatch,
    )
}

@Suppress("unused")
val locketCaptionsSpoofersSuitePatch = patch(
    name = "Interactive Captions, Spoofers & Packs",
    description = "Unlocks all interactive camera overlays 24/7 with granular filters, unlimited multi-line captions, curated seasonal/holiday & Vietnamese viral packs, quick caption templates, Poll/Streak/Zodiac cards, Live Battery/Love/Music photo badges, Music/Weather/Location/Zodiac spoofers & offline caption history.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        unlockOverlaysPatch,
        granularCaptionFiltersPatch,
        unlimitedCaptionsPatch,
        extraCaptionPresetsPatch,
        keepHolidayCaptionsPatch,
        vietnameseCaptionPresetsPatch,
        quickCaptionTemplatesPatch,
        pollStreakZodiacCaptionsPatch,
        liveDynamicBadgesPatch,
        musicCaptionSpooferPatch,
        weatherLocationSpooferPatch,
        fixWeatherLocationOverlaysPatch,
        zodiacSeasonSpooferPatch,
        offlineCaptionMusicHistoryPatch,
    )
}

@Suppress("unused")
val locketStealthPrivacySuitePatch = patch(
    name = "Stealth Ghost Mode & Privacy Shield",
    description = "Stealth moment & chat ghost mode, EXIF/GPS privacy scrubber, Biometric Vault Lock for app & chats, shake-to-lock Panic Privacy Blur, Recents thumbnail shield, lockscreen notification redactor, selective per-friend feed & alert mutes, retract/delete sent items & offline Moment Search / Secret Vault.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        ghostModePatch,
        chatGhostModePatch,
        privacyExifScrubberPatch,
        appChatLockPatch,
        panicPrivacyShieldPatch,
        recentsPrivacyShieldPatch,
        notificationPrivacyShieldPatch,
        localFriendMutePatch,
        friendNotificationMutePatch,
        unsendDeletePatch,
        momentSearchAndVaultPatch,
    )
}

@Suppress("unused")
val locketAdFreeCleanFeedSuitePatch = patch(
    name = "Ad-Free, Zero-Telemetry & Clean Feed",
    description = "Disables History & feed ads, blocks AppsFlyer/Amplitude/Sentry/Firebase/Nimbus analytics & telemetry SDKs, hides Gold upsell, referral, Rollcall & friend-recommendation banners, and silences daily streak nudge prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        removeAdsPatch,
        disableTrackingPatch,
        hideUpgradePromptsPatch,
        hideRollcallBannersPatch,
        hideHistoryFriendCardPatch,
        streakNudgeSilencerPatch,
    )
}

@Suppress("unused")
val locketHistoryReactionsSuitePatch = patch(
    name = "History Archive, Catch Up & Reactions",
    description = "iOS-smooth 120Hz FlashList gallery & archive boost, 60-month History cache & Birthday config, precise clock/date timestamps, restored & customizable quick-react emoji bar with smooth particle motion, Catch Up recap deck, 24/7 Monthly Rewind, hold-to-copy captions & keep screen awake.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        iosSmoothHistoryBoostPatch,
        flashListGalleryPatch,
        historyCacheAndEventsPatch,
        exactTimestampsPatch,
        fixHistoryReactionsPatch,
        keepReactionAnimationsPatch,
        customQuickReactionsPatch,
        unlockCatchUpPatch,
        monthlyRewind247Patch,
        copyTextPatch,
        keepScreenAwakePatch,
    )
}

@Suppress("unused")
val locketVipDownloadExportSuitePatch = patch(
    name = "VIP Downloads, Bulk Export & Transcripts",
    description = "Direct watermark-free moment & MP4 downloads, automatic local backup of sent moments & incoming VIP friend moments, batch gallery exporter with original timestamps, HD profile avatar inspector/saver, offline chat transcript exporter & account data export / profile link copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        saveMomentsPatch,
        removeShareWatermarksPatch,
        autoSaveSentMomentsPatch,
        autoSaveVipMomentsPatch,
        bulkSaveMomentsPatch,
        fullResAvatarSavePatch,
        chatExportPatch,
        accountExportAndLinkPatch,
    )
}

@Suppress("unused")
val locketRadarWrappedMemoriesSuitePatch = patch(
    name = "Friend Radar, Wrapped & Memories Studio",
    description = "100% offline Ghost Friends activity radar, Locket Wrapped stats & charts, Memories calendar with Favorites & Streak Guard, Scheduled Locket Queue & reminders, 3D QR friend code & scanner, Groups chat & Rollcall unlock, @handles in friend lists & cached @username lookup fallback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        ghostFriendsRadarPatch,
        locketWrappedStatsPatch,
        memoriesCalendarAndFavoritesPatch,
        scheduledLocketQueuePatch,
        unlockQrCodePatch,
        unlockGroupsAndRollcallPatch,
        usernameInFriendListsPatch,
        usernameLookupBypassPatch,
    )
}

@Suppress("unused")
val locketWidgetProSuitePatch = patch(
    name = "Home Widget Pro, Slideshow & Backup",
    description = "Configurable home-screen widget sync scheduler, clean frameless minimal widget layout, VIP home widget slideshow & frames, battery-aware widget refresh throttle, widget shuffle & privacy blur tile, .zaxor encrypted backup, plus Quick Settings tile & launcher shortcuts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        widgetControlPatch,
        cleanMinimalWidgetPatch,
        vipWidgetStudioPatch,
        widgetBatteryThrottlePatch,
        widgetProAndEncryptedBackupPatch,
        quickSettingsTileAndShortcutsPatch,
    )
}

@Suppress("unused")
val locketVisualThemesSuitePatch = patch(
    name = "Visual Themes, Gold Accent & 120Hz Studio",
    description = "Custom Gold accent & 8-color WCAG palette studio, true-black AMOLED & curated backdrop themes, translucent frosted backdrop blur, global custom .ttf/.otf font studio, 120Hz high refresh rate lock, custom initial startup screen, tactile haptics mute & local self Celebrity Star badge.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(
        customGoldColorPatch,
        amoledBackdropThemePatch,
        backgroundBlurPatch,
        customAppFontPatch,
        highRefreshRatePatch,
        defaultStartTabPatch,
        disableHapticsPatch,
        celebrityStarBadgePatch,
    )
}
