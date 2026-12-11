/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.x / Curated 20-Patch Flagship Zalo X0R Suite (consolidated from 141 micro-patches, zero feature loss)

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

@Suppress("unused")
val vietnamAntiScamSecurityShieldPatch = patch(
    name = "Vietnam Anti-Scam & Security Shield",
    description = "100% client-side anti-phishing shield (Punycode/IDN homoglyphs, VNeID/VN-bank lookalikes, " +
        "SSRF-hardened HEAD preview), lossless EXIF/GPS photo scrubber, Privacy Mosaic & CCCD Watermark Studio, " +
        "Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN, Biometric App/Chat Lock, Passcode Relock Delay, " +
        "Recents Privacy Shield, 1-Tap Message Privacy Blur, and Lockscreen Notification Stealth. All live-toggleable in Aurora X0R v5.0.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        phishingLinkGuardPatch,
        stripPhotoExifPatch,
        biometricAppLockPatch,
        passcodeRelockGracePatch,
        hideInRecentsPatch,
        messageShieldPatch,
        notificationPrivacyShieldPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val ghostModeStealthPrivacySuitePatch = patch(
    name = "Ghost Mode & Stealth Privacy Suite",
    description = "Master 1-tap Ghost Mode toggle plus independent live switches for Read Receipts (with on-demand " +
        "Mark as Read button), Delivery Receipts, Typing & Voice-Recording Indicators, Anonymous Story Views, " +
        "Private Online Presence, Per-Chat Read-Only Composer Lock, Custom Disappearing TTL (10s–7d), and E2EE Everywhere.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        oneTapGhostModePatch,
        hideReadReceiptsPatch,
        hideDeliveryReceiptsPatch,
        hideTextTypingPatch,
        hideStoryViewsPatch,
        viewOnlineStatusPrivatelyPatch,
        readOnlyChatsPatch,
        customDisappearingTtlPatch,
        enableE2eeEverywherePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val adFreeZeroTelemetryShieldPatch = patch(
    name = "Ad-Free & Zero-Telemetry Shield",
    description = "Eliminates inline inbox ZInstant ads, Timeline sponsored cards, Story/Community/Adtima offline ads, " +
        "ZVideo feed ads, Global Search OA promos, rating & update nags, Ad ID/Crashlytics telemetry, passive background " +
        "trackers, QoS tracking endpoints, and bypasses Zalo built-in DoH so Android Private DNS / AdGuard works cleanly.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        disableSponsoredAdsPatch,
        hideMessageAdsPatch,
        hideFeedAdsPatch,
        hideZaloVideoAdsPatch,
        disableTelemetryPatch,
        blockZaloTrackingEndpointsPatch,
        blockBackgroundTrackersPatch,
        cleanGlobalSearchPatch,
        disableBuiltInDohPatch,
        blockRatingPromptsPatch,
        hideUpdatePromptsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val accidentalTapSafetyGuardsPatch = patch(
    name = "Accidental-Tap Safety Guards",
    description = "Multi-layer protection against costly mis-taps: confirmation dialogs before voice/video/group calls, " +
        "per-chat Confirm Send Guard for sensitive work groups (with 60s grace unlock), double-tap sticker send guard, " +
        "two-tap unfriend/leave-group protection, and hiding accidental call-back buttons in the chat list.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        confirmBeforeCallPatch,
        confirmSendGuardPatch,
        confirmStickerSendPatch,
        confirmUnfriendLeaveGroupPatch,
        hideChatListCallButtonPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val offlineVietQrOcrEntityStudioPatch = patch(
    name = "Offline VietQR, OCR & Entity Studio",
    description = "Zero-bloat on-device image OCR & VietQR scanner, Offline VietQR Quick-Card Generator & 45+ VN Bank " +
        "EMVCo CRC-16 Verifier, offline Chat Entity Extractor (Vietnamese bank STK, phone numbers, courier tracking codes, " +
        "suspicious links), and live Media Info inspector (EXIF/GPS, dimensions, Original/HD verdict).",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        imageOcrPatch,
        chatEntityExtractorPatch,
        mediaInfoPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val personalCrmNotesChatExporterPatch = patch(
    name = "Personal CRM, Notes & Chat Exporter",
    description = "Turn Zalo into a private offline workspace: searchable Per-Contact Notes Vault, unlimited local " +
        "Message Bookmarks, per-chat Local Message Reminders, Liquid Glass Inbox Filter Chips & custom Chat Tags, " +
        "Comm4Work Chat Labels, My Cloud PIN hide & 10-chat pinning, Group Nicknames, Quick Header Rename, " +
        "Offline HTML/TXT Chat History Exporter, and Auto-Save Chat Drafts.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        contactNotesPatch,
        messageBookmarksPatch,
        localMessageReminderPatch,
        inboxFilterChipsPatch,
        unlockChatLabelsPatch,
        unlockMyCloudHideAndPinningPatch,
        enableGroupNicknamesPatch,
        quickRenameInChatHeaderPatch,
        offlineChatExporterPatch,
        autoSaveChatDraftsPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val fastPushSmartNotificationEnginePatch = patch(
    name = "Fast Push & Smart Notification Engine",
    description = "Non-root push accelerator (rate-budgeted FCM WakeLock, 15s socket reconnect cap, optional Keep-Alive), " +
        "Work-Hours Quiet Schedule & VIP Bypass (silences evening/weekend work groups while letting Family & Calls through), " +
        "Vietnamese diacritic-insensitive Notification Rules, Notification History Log (500 entries), Burst Cooldown, " +
        "Quick Mark-Read actions, Promo Mute, Stranger Alerts, Group @All Silence, and Custom / Per-Contact Ringtones.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        fastNotificationsPatch,
        notificationRulesPatch,
        notificationHistoryPatch,
        notificationCooldownPatch,
        notificationMarkAsReadPatch,
        filterPromoNotificationsPatch,
        enableStrangerNotificationsPatch,
        muteAllNotificationsPatch,
        customSoundsPatch,
        perContactSoundPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val prismGlassVisualThemeStudioPatch = patch(
    name = "PrismGlass AGSL & Visual Theme Studio",
    description = "Clean-room KazeXor PrismGlass Cauchy-dispersion AGSL renderer across the Navigation Dock, Chat Screen, " +
        "and Context Menu, plus Dynamic Accent Colors, 5-target Chat Text Color Studio, Custom Wallpaper Studio, " +
        "Custom Typeface & App Font Scale (89%–160%), Animated Avatar Comet, WCAG High-Contrast Timestamps, " +
        "Zero-Overlay OLED Night Dimmer & Warm Filter, and 90/120/144Hz High Refresh Rate lock.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        liquidGlassNavigationBarPatch,
        chatScreenGlassPatch,
        conversationGlassMenuPatch,
        customAccentColorPatch,
        customChatTextColorPatch,
        customChatWallpaperPatch,
        customFontPatch,
        customAppFontScalePatch,
        chatAvatarCometPatch,
        highContrastChatTimestampsPatch,
        oledNightDimmerPatch,
        forceHighRefreshRatePatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val inboxTimelineNavigationDeclutterPatch = patch(
    name = "Inbox, Timeline & Navigation Declutter",
    description = "Full workspace declutter studio: Hide & reorder bottom navigation tabs, Minimal Top Bar, " +
        "Per-chat inbox privacy declutter, Hide Media/Business/OA/zStyle/zCloud/Birthday/Stories/ZVideo/Friend-Suggestion/" +
        "Tooltips/Discovery red dots, Disable Timeline video autoplay & background precache, Hold Stories at end, " +
        "Disable auto-share profile edits, 5×2 Recent Contacts Grid, Chat Focus Reader, and Restore Profile MP3 Music.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        customizeNavigationTabsPatch,
        minimalTopBarPatch,
        cleanChatListPatch,
        hideMediaBoxPatch,
        hideBusinessBoxPatch,
        hideOfficialAccountsPatch,
        hideZStyleBusinessPatch,
        hideFriendSuggestionsPatch,
        hideChatTooltipsPatch,
        hideZCloudPromptsPatch,
        hideBirthdayHubPatch,
        hideDiscoveryRedDotsPatch,
        hideStoriesBarPatch,
        hideFeedVideoSectionPatch,
        hideTimelineZVideoTabPatch,
        disableVideoAutoplayPatch,
        disableTimelinePrecacheAndReloadPatch,
        disableAutoShareProfilePatch,
        holdStoryAtEndPatch,
        searchRecentContactsGridPatch,
        chatFocusReaderPatch,
        restoreProfileMusicPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val pureJavaCallStudioHudPatch = patch(
    name = "Pure-Java Call Studio & Quality HUD",
    description = "100% Pure-Java 1:1 & group voice/video call recorder (AAC/Opus/H.264/HEVC, zero native JNI hooks), " +
        "live Wi-Fi/4G-5G Call Network Quality HUD pill, Native Call Volume Boost, Video Call Rotation & Beauty Unlock, " +
        "Call-Ended Toast Suppressor, Floating Mini Chat Heads, and Foldable/Rotation Bounds Guard.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        callRecordingPatch,
        callNetworkQualityHudPatch,
        boostCallVolumePatch,
        enhanceVideoCallsPatch,
        hideCallEndedToastPatch,
        chatHeadsPatch,
        miniChatBoundsRotationGuardPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val proMediaVoiceStickerStudioPatch = patch(
    name = "Pro Media, Voice & Sticker Studio",
    description = "Lossless full-resolution photo sender, uncompressed 1080p/60fps video uploads, 1-tap Avatar/Cover/" +
        "Story/ZVideo/HLS saver, expired media access preservation, 44.1kHz studio voice notes + persistent playback " +
        "speed & .m4a downloader, Sticker/GIF saver, hidden sticker sharing, anti-autoplay & compact sticker tray, " +
        "and 4-surface Wall/Comment Google Photos Picker.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        sendPhotoAsFilePatch,
        forceHighestVideoQualityPatch,
        saveMediaPatch,
        keepExpiredMediaPatch,
        voiceNoteToolsPatch,
        highQualityVoiceMessagesPatch,
        saveStickerPatch,
        shareHiddenStickerPacksPatch,
        disableAutoPlayStickersPatch,
        hideStickerSuggestionsPatch,
        compactStickerPickerBarPatch,
        wallCommentGooglePhotosPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val powerComposerTranslatorAutoReplyPatch = patch(
    name = "Power Composer, Translator & Auto-Reply",
    description = "Markdown & Rich Text formatting toolbar (Aa), Inline 8-Language Message Translator, Smart Away/Driving " +
        "Auto-Reply via Android RemoteInput, Uncapped Quick-Reply Templates, Expandable Composer Height, External Browser " +
        "Link Routing, Partial Substring & Zero-Width-Free Copy, Exact HH:mm:ss Timestamps, Auto-Hide Keyboard, " +
        "Keep Screen Awake, 200-Msg/100-Photo Multi-Select, Pinned-Message Jump, Custom Reactions, and Thanos Delete.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        richTextFormattingPatch,
        unlimitedQuickMessagesPatch,
        messageInputLinesPatch,
        openLinksExternallyPatch,
        copyMessagePartPatch,
        cleanTextQuickCopyPatch,
        exactTimestampsPatch,
        autoHideKeyboardPatch,
        keepScreenOnInChatPatch,
        expandMultiSelectLimitPatch,
        quickJumpPinnedMessagesPatch,
        disableChatEffectsPatch,
        reactionControlsPatch,
        instantDeleteEffectPatch,
        inlineMessageTranslatorPatch,
        smartAutoReplyPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}

@Suppress("unused")
val microGDriveBackupMapsSuitePatch = patch(
    name = "MicroG Drive, Backup & Maps Suite",
    description = "Complete non-root Google ecosystem bridge for Zalo: restores hidden Google Drive backup UI, " +
        "routes OAuth consent recovery & Drive token binding via MicroG-RE, bypasses Drive Contacts permission, " +
        "unlocks configurable 1/3/6/12h backup intervals, removes cloud media backup age cutoff, and restores " +
        "location-sharing Google Maps via leak-safe MicroG Dynamite bridge.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(
        nativeSignaturePatch,
        restoreGoogleDriveBackupPatch,
        driveBackupMicroGPatch,
        bypassDriveContactsPermissionPatch,
        configurableBackupIntervalPatch,
        removeBackupMediaLimitPatch,
        googleMapsMicroGPatch,
    )
    extendWith(ZALO_EXTENSION_FILE)
}
