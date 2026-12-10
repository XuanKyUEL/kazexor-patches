// patches/src/test/kotlin/app/zaxor/patches/messenger/MessengerExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Strict 85-patch curated flagship contract & non-root hygiene tests for Messenger X0R

package app.zaxor.patches.messenger

import app.zaxor.patches.messenger.ads.disableAudienceNetworkPatch
import app.zaxor.patches.messenger.ads.hideAiStickersPatch
import app.zaxor.patches.messenger.ads.hideAiSummariesPatch
import app.zaxor.patches.messenger.ads.hideChatPromotionsPatch
import app.zaxor.patches.messenger.ads.hideGrowthPromptsPatch
import app.zaxor.patches.messenger.ads.hideInboxAdsPatch
import app.zaxor.patches.messenger.ads.hideInboxPromotionsPatch
import app.zaxor.patches.messenger.ads.removeMetaAiPatch
import app.zaxor.patches.messenger.appearance.amoledDarkThemePatch
import app.zaxor.patches.messenger.appearance.blurBehindMenusPatch
import app.zaxor.patches.messenger.appearance.customHomeHeaderPatch
import app.zaxor.patches.messenger.appearance.enableChatHeadsAndSplitScreenPatch
import app.zaxor.patches.messenger.appearance.floatingTabBarPatch
import app.zaxor.patches.messenger.appearance.hideStoriesTabPatch
import app.zaxor.patches.messenger.appearance.hideTabBadgesPatch
import app.zaxor.patches.messenger.appearance.hideTabBarWhileScrollingPatch
import app.zaxor.patches.messenger.appearance.hideTabLabelsPatch
import app.zaxor.patches.messenger.appearance.materialYouThemePatch
import app.zaxor.patches.messenger.appearance.screenRefreshRatePatch
import app.zaxor.patches.messenger.appearance.seeThroughTabBarPatch
import app.zaxor.patches.messenger.appearance.slideChatTransitionsPatch
import app.zaxor.patches.messenger.appearance.swipeBetweenTabsPatch
import app.zaxor.patches.messenger.appearance.translucentChatBarsPatch
import app.zaxor.patches.messenger.appearance.useOwnFontPatch
import app.zaxor.patches.messenger.appearance.useSystemEmojiPatch
import app.zaxor.patches.messenger.conversations.biggerChatPreviewPatch
import app.zaxor.patches.messenger.conversations.boldItalicTextPatch
import app.zaxor.patches.messenger.conversations.chatPreviewLongPressPatch
import app.zaxor.patches.messenger.conversations.disableDisappearingSwipePatch
import app.zaxor.patches.messenger.conversations.keepTapsInChatPreviewPatch
import app.zaxor.patches.messenger.conversations.messageLogExportPatch
import app.zaxor.patches.messenger.conversations.miniChatBoundsRotationGuardPatch
import app.zaxor.patches.messenger.conversations.openLinksExternallyPatch
import app.zaxor.patches.messenger.conversations.pinMoreChatsPatch
import app.zaxor.patches.messenger.conversations.preSendExifScrubberPatch
import app.zaxor.patches.messenger.conversations.typingInChatListPatch
import app.zaxor.patches.messenger.conversations.unsendSeveralMessagesPatch
import app.zaxor.patches.messenger.conversations.writeLongerNotesPatch
import app.zaxor.patches.messenger.declutter.hideChosenChatsPatch
import app.zaxor.patches.messenger.declutter.hideCreateStoryTilePatch
import app.zaxor.patches.messenger.declutter.hideFacebookButtonsPatch
import app.zaxor.patches.messenger.declutter.hideFriendRequestsPatch
import app.zaxor.patches.messenger.declutter.hideInstantsButtonPatch
import app.zaxor.patches.messenger.declutter.hidePymkPatch
import app.zaxor.patches.messenger.declutter.hideSearchStrangersPatch
import app.zaxor.patches.messenger.declutter.hideSearchSuggestedPatch
import app.zaxor.patches.messenger.declutter.hideStoriesTrayPatch
import app.zaxor.patches.messenger.declutter.keepSearchBarPatch
import app.zaxor.patches.messenger.media.fixChatHeadVideoPatch
import app.zaxor.patches.messenger.media.fixPhotosPickerPatch
import app.zaxor.patches.messenger.media.fixXheAudioVideoPatch
import app.zaxor.patches.messenger.media.originalPhotoQualityPatch
import app.zaxor.patches.messenger.media.originalVideoPassthroughPatch
import app.zaxor.patches.messenger.media.saveAnyStoryPatch
import app.zaxor.patches.messenger.media.saveVoiceButtonPatch
import app.zaxor.patches.messenger.media.saveVoiceMessagesPatch
import app.zaxor.patches.messenger.privacy.anonymousStoriesPatch
import app.zaxor.patches.messenger.privacy.appearOfflinePatch
import app.zaxor.patches.messenger.privacy.blockMetaAiChatsPatch
import app.zaxor.patches.messenger.privacy.cleanTrackingUrlsPatch
import app.zaxor.patches.messenger.privacy.confirmBeforeCallPatch
import app.zaxor.patches.messenger.privacy.hideDeliveryReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideReadReceiptsPatch
import app.zaxor.patches.messenger.privacy.hideTypingIndicatorPatch
import app.zaxor.patches.messenger.privacy.keepUnsentMessagesPatch
import app.zaxor.patches.messenger.privacy.localReadStatePatch
import app.zaxor.patches.messenger.privacy.markChatsReadLocallyPatch
import app.zaxor.patches.messenger.privacy.markReadButtonPatch
import app.zaxor.patches.messenger.privacy.messageLogPatch
import app.zaxor.patches.messenger.privacy.messengerAppLockPatch
import app.zaxor.patches.messenger.privacy.recordCallsPatch
import app.zaxor.patches.messenger.privacy.secureChatPatch
import app.zaxor.patches.messenger.privacy.showRecoveryCodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.setup.cloneCompatPatch
import app.zaxor.patches.messenger.setup.cloneInstallPatch
import app.zaxor.patches.messenger.setup.installBesideMetaAppsPatch
import app.zaxor.patches.messenger.setup.keepChatPopupsPatch
import app.zaxor.patches.messenger.setup.openSettingsFromMenuPatch
import app.zaxor.patches.messenger.setup.restoreTrustPatch
import app.zaxor.patches.messenger.setup.skipPasskeyLoginPatch
import app.zaxor.patches.messenger.shared.MessengerConstants
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.tracking.blockAnalyticsUploadsPatch
import app.zaxor.patches.messenger.tracking.spoofPackageVersionPatch
import app.zaxor.patches.messenger.tracking.stopMqttTelemetryPatch
import app.zaxor.patches.messenger.tracking.stopPhoneIdSyncPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MessengerExtensionSyncTest {

    private val allPatches = listOf(
        // 1. Setup & Coexistence (7) + Settings Hub (1) = 8
        installBesideMetaAppsPatch,
        restoreTrustPatch,
        skipPasskeyLoginPatch,
        keepChatPopupsPatch,
        cloneCompatPatch,
        cloneInstallPatch,
        openSettingsFromMenuPatch,
        messengerSettingsMenuPatch,
        // 2. Privacy, Ghost Mode & Security (19)
        hideReadReceiptsPatch,
        localReadStatePatch,
        markChatsReadLocallyPatch,
        markReadButtonPatch,
        hideTypingIndicatorPatch,
        hideDeliveryReceiptsPatch,
        appearOfflinePatch,
        anonymousStoriesPatch,
        keepUnsentMessagesPatch,
        messageLogPatch,
        messageLogExportPatch,
        messengerAppLockPatch,
        secureChatPatch,
        confirmBeforeCallPatch,
        recordCallsPatch,
        cleanTrackingUrlsPatch,
        blockMetaAiChatsPatch,
        showRecoveryCodePatch,
        preSendExifScrubberPatch,
        // 3. Ads & Meta AI (8)
        hideInboxAdsPatch,
        removeMetaAiPatch,
        hideAiSummariesPatch,
        hideAiStickersPatch,
        hideInboxPromotionsPatch,
        hideChatPromotionsPatch,
        hideGrowthPromptsPatch,
        disableAudienceNetworkPatch,
        // 4. Inbox & Search Declutter (10)
        hideFacebookButtonsPatch,
        hidePymkPatch,
        hideFriendRequestsPatch,
        hideStoriesTrayPatch,
        hideCreateStoryTilePatch,
        hideInstantsButtonPatch,
        hideChosenChatsPatch,
        hideSearchSuggestedPatch,
        hideSearchStrangersPatch,
        keepSearchBarPatch,
        // 5. Media, Quality & Voice (8)
        originalPhotoQualityPatch,
        originalVideoPassthroughPatch,
        fixXheAudioVideoPatch,
        fixChatHeadVideoPatch,
        fixPhotosPickerPatch,
        saveAnyStoryPatch,
        saveVoiceButtonPatch,
        saveVoiceMessagesPatch,
        // 6. Conversations & UX (10)
        chatPreviewLongPressPatch,
        biggerChatPreviewPatch,
        keepTapsInChatPreviewPatch,
        pinMoreChatsPatch,
        typingInChatListPatch,
        unsendSeveralMessagesPatch,
        writeLongerNotesPatch,
        openLinksExternallyPatch,
        disableDisappearingSwipePatch,
        boldItalicTextPatch,
        // 7. Appearance, iOS 27.3 RC Liquid Glass & Chat Heads (18 + Settings liquid_glass_tab_bar = 19)
        translucentChatBarsPatch,
        floatingTabBarPatch,
        seeThroughTabBarPatch,
        blurBehindMenusPatch,
        enableChatHeadsAndSplitScreenPatch,
        miniChatBoundsRotationGuardPatch,
        amoledDarkThemePatch,
        materialYouThemePatch,
        screenRefreshRatePatch,
        slideChatTransitionsPatch,
        swipeBetweenTabsPatch,
        hideTabBarWhileScrollingPatch,
        hideTabLabelsPatch,
        hideTabBadgesPatch,
        hideStoriesTabPatch,
        customHomeHeaderPatch,
        useSystemEmojiPatch,
        useOwnFontPatch,
        // 8. Tracking & System (4)
        blockAnalyticsUploadsPatch,
        stopMqttTelemetryPatch,
        stopPhoneIdSyncPatch,
        spoofPackageVersionPatch,
    )

    private fun resolveRepoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(5) {
            if (File(dir, "extensions/messenger").exists()) return dir
            dir = dir.parentFile ?: return dir
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    @Test
    fun `all 85 curated Messenger patches have unique names and target com_facebook_orca`() {
        assertEquals(85, allPatches.size)
        val names = allPatches.mapNotNull { it.name }
        assertEquals(allPatches.size, names.size)
        assertEquals(allPatches.size, names.toSet().size)
        assertTrue(floatingTabBarPatch.default, "Floating tab bar must default ON for full iOS 27.3 Liquid Glass combo")
        assertTrue(seeThroughTabBarPatch.default, "See-through tab bar must default ON for full iOS 27.3 Liquid Glass combo")
        assertTrue(translucentChatBarsPatch.default, "Liquid Glass chat bars must default ON")
        allPatches.forEach { p ->
            assertTrue(!p.description.isNullOrBlank(), "Missing description for ${p.name}")
            val compat = p.compatibility?.singleOrNull()
            assertEquals(MessengerConstants.PACKAGE_NAME, compat?.packageName, "${p.name} missing Messenger compatibility")
            val sigs = compat?.signatures.orEmpty()
            assertTrue(
                MessengerConstants.META_CERT_SHA256_API33 in sigs &&
                    MessengerConstants.META_CERT_SHA256_LEGACY in sigs,
                "${p.name} missing verified Meta signatures",
            )
        }
    }

    @Test
    fun `MessengerFeatureId constants match Java MessengerPatchFeature enum 1-to-1`() {
        val kotlinIds = setOf(
            // Setup (7)
            MessengerFeatureId.INSTALL_BESIDE_META_APPS,
            MessengerFeatureId.RESTORE_TRUST,
            MessengerFeatureId.SKIP_PASSKEY_LOGIN,
            MessengerFeatureId.KEEP_CHAT_POPUPS,
            MessengerFeatureId.CLONE_COMPAT,
            MessengerFeatureId.CLONE_INSTALL,
            MessengerFeatureId.OPEN_SETTINGS_FROM_MENU,
            // Privacy (19)
            MessengerFeatureId.HIDE_READ_RECEIPTS,
            MessengerFeatureId.LOCAL_READ_STATE,
            MessengerFeatureId.MARK_CHATS_READ_LOCALLY,
            MessengerFeatureId.MARK_READ_BUTTON,
            MessengerFeatureId.HIDE_TYPING_INDICATOR,
            MessengerFeatureId.HIDE_DELIVERY_RECEIPTS,
            MessengerFeatureId.APPEAR_OFFLINE,
            MessengerFeatureId.ANONYMOUS_STORIES,
            MessengerFeatureId.KEEP_UNSENT_MESSAGES,
            MessengerFeatureId.MESSAGE_LOG,
            MessengerFeatureId.MESSAGE_LOG_EXPORT,
            MessengerFeatureId.MESSENGER_APP_LOCK,
            MessengerFeatureId.SECURE_CHAT,
            MessengerFeatureId.CONFIRM_BEFORE_CALL,
            MessengerFeatureId.RECORD_CALLS,
            MessengerFeatureId.CLEAN_TRACKING_URLS,
            MessengerFeatureId.BLOCK_META_AI_CHATS,
            MessengerFeatureId.SHOW_RECOVERY_CODE,
            MessengerFeatureId.PRE_SEND_EXIF_SCRUBBER,
            // Ads & AI (8)
            MessengerFeatureId.HIDE_INBOX_ADS,
            MessengerFeatureId.REMOVE_META_AI,
            MessengerFeatureId.HIDE_AI_SUMMARIES,
            MessengerFeatureId.HIDE_AI_STICKERS,
            MessengerFeatureId.HIDE_INBOX_PROMOTIONS,
            MessengerFeatureId.HIDE_CHAT_PROMOTIONS,
            MessengerFeatureId.HIDE_GROWTH_PROMPTS,
            MessengerFeatureId.DISABLE_AUDIENCE_NETWORK,
            // Declutter (10)
            MessengerFeatureId.HIDE_FACEBOOK_BUTTONS,
            MessengerFeatureId.HIDE_PYMK,
            MessengerFeatureId.HIDE_FRIEND_REQUESTS,
            MessengerFeatureId.HIDE_STORIES_TRAY,
            MessengerFeatureId.HIDE_CREATE_STORY_TILE,
            MessengerFeatureId.HIDE_INSTANTS_BUTTON,
            MessengerFeatureId.HIDE_CHOSEN_CHATS,
            MessengerFeatureId.HIDE_SEARCH_SUGGESTED,
            MessengerFeatureId.HIDE_SEARCH_STRANGERS,
            MessengerFeatureId.KEEP_SEARCH_BAR,
            // Media (8)
            MessengerFeatureId.ORIGINAL_PHOTO_QUALITY,
            MessengerFeatureId.ORIGINAL_VIDEO_PASSTHROUGH,
            MessengerFeatureId.FIX_XHE_AUDIO_VIDEO,
            MessengerFeatureId.FIX_CHAT_HEAD_VIDEO,
            MessengerFeatureId.FIX_PHOTOS_PICKER,
            MessengerFeatureId.SAVE_ANY_STORY,
            MessengerFeatureId.SAVE_VOICE_BUTTON,
            MessengerFeatureId.SAVE_VOICE_MESSAGES,
            // Conversations (10)
            MessengerFeatureId.CHAT_PREVIEW_LONG_PRESS,
            MessengerFeatureId.BIGGER_CHAT_PREVIEW,
            MessengerFeatureId.KEEP_TAPS_IN_CHAT_PREVIEW,
            MessengerFeatureId.PIN_MORE_CHATS,
            MessengerFeatureId.TYPING_IN_CHAT_LIST,
            MessengerFeatureId.UNSEND_SEVERAL_MESSAGES,
            MessengerFeatureId.WRITE_LONGER_NOTES,
            MessengerFeatureId.OPEN_LINKS_EXTERNALLY,
            MessengerFeatureId.DISABLE_DISAPPEARING_SWIPE,
            MessengerFeatureId.BOLD_ITALIC_TEXT,
            // Appearance (19)
            MessengerFeatureId.LIQUID_GLASS_TAB_BAR,
            MessengerFeatureId.TRANSLUCENT_CHAT_BARS,
            MessengerFeatureId.FLOATING_TAB_BAR,
            MessengerFeatureId.SEE_THROUGH_TAB_BAR,
            MessengerFeatureId.BLUR_BEHIND_MENUS,
            MessengerFeatureId.ENABLE_CHAT_HEADS_SPLIT,
            MessengerFeatureId.MINICHAT_BOUNDS_ROTATION_GUARD,
            MessengerFeatureId.AMOLED_DARK_THEME,
            MessengerFeatureId.MATERIAL_YOU_THEME,
            MessengerFeatureId.SCREEN_REFRESH_RATE,
            MessengerFeatureId.SLIDE_CHAT_TRANSITIONS,
            MessengerFeatureId.SWIPE_BETWEEN_TABS,
            MessengerFeatureId.HIDE_TAB_BAR_SCROLLING,
            MessengerFeatureId.HIDE_TAB_LABELS,
            MessengerFeatureId.HIDE_TAB_BADGES,
            MessengerFeatureId.HIDE_STORIES_TAB,
            MessengerFeatureId.CUSTOM_HOME_HEADER,
            MessengerFeatureId.USE_SYSTEM_EMOJI,
            MessengerFeatureId.USE_OWN_FONT,
            // Tracking (4)
            MessengerFeatureId.BLOCK_ANALYTICS,
            MessengerFeatureId.STOP_MQTT_TELEMETRY,
            MessengerFeatureId.STOP_PHONEID_SYNC,
            MessengerFeatureId.SPOOF_PACKAGE_VERSION,
        )
        assertEquals(85, kotlinIds.size)

        val root = resolveRepoRoot()
        val featureFile = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerPatchFeature.java")
        assertTrue(featureFile.isFile, "Missing ${featureFile.absolutePath}")
        val src = featureFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""").findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(kotlinIds, javaIds, "Mismatch between MessengerFeatureId and MessengerPatchFeature.java")
    }

    @Test
    fun `required extension classes and curated DEX bridge methods exist with zero root or broken-590 regressions`() {
        val root = resolveRepoRoot()
        val javaDir = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger")
        val requiredJava = listOf(
            "MessengerI18n.java",
            "MessengerLogger.java",
            "MessengerPatchFeature.java",
            "MessengerSettings.java",
            "MessengerSignature.java",
            "MessengerMessageLog.java",
            "MessengerMediaHelpers.java",
            "MessengerCloneCompat.java",
            "MessengerVoiceAndStoryHelpers.java",
            "MessengerPrivacySafetyHelpers.java",
            "MessengerAppearanceNavHelpers.java",
            "MessengerGlassTabBar.java",
            "MessengerChatGlass.java",
            "MessengerSystemAndCallsHelpers.java",
            "MessengerPrivacyAndContactsHelpers.java",
            "MessengerInboxAndChatHelpers.java",
            "MessengerMediaAndMenusHelpers.java",
            "MessengerAppearanceWave3Helpers.java",
            "MessengerRuntime.java",
            "MessengerSettingsUi.java",
            "MessengerVectorIcons.java",
            "MessengerLinkCleaner.java",
            "MessengerAppLock.java",
            "MessengerWaveVHelpers.java",
            "MessengerSettingsDialog.java",
            "MessengerSettingsActivity.java",
            "liquidglass/MessengerBackdropCapture.java",
            "liquidglass/MessengerGlassLensRenderer.java",
            "liquidglass/MessengerGlassStyle.java",
            "liquidglass/MessengerHardwareBackdropBlur.java",
            "liquidglass/MessengerLiquidGlassView.java",
        )
        requiredJava.forEach { file ->
            assertTrue(File(javaDir, file).isFile, "Missing $file")
        }

        val sysCalls = File(javaDir, "MessengerSystemAndCallsHelpers.java").readText()
        listOf(
            "setOriginalVersionCode",
            "readVersionCode",
            "readLongVersionCode",
            "appendJavaAudioOverlayLayer",
            "onCallPlayoutStarted",
            "onCallPlayoutStopped",
            "onFarEndPcm",
            "onNearEndPcm",
        ).forEach { assertTrue(sysCalls.contains(it), "MessengerSystemAndCallsHelpers missing $it") }

        val privContacts = File(javaDir, "MessengerPrivacyAndContactsHelpers.java").readText()
        listOf(
            "filterTitleBarButtons",
            "blankAddFriendSlots",
            "registerChatSeenMethod",
            "onChatSeenBroadcast",
            "recordHeldChatSeen",
            "recordHeldE2eeMarker",
            "registerSdkThreadMapping",
            "shouldSuppressModularMarkRead",
            "hasHeldReadForThread",
            "onConfirmedReadWatermark",
        ).forEach { assertTrue(privContacts.contains(it), "MessengerPrivacyAndContactsHelpers missing $it") }

        val privSafety = File(javaDir, "MessengerPrivacySafetyHelpers.java").readText()
        listOf(
            "evaluateLocalReadComparison",
            "overrideCommunityThreadUnread",
            "overrideThreadUnread",
            "interceptMarkThreads",
            "onUnreadBadgeUpdate",
            "adjustUnreadBadgeCount",
            "onChatViewOpened",
            "markThreadLocallyReadManual",
            "registerInboxSupplier",
            "registerInboxCoordinator",
            "setInboxRefreshMethodName",
            "setSummaryTimestampFields",
        ).forEach { assertTrue(privSafety.contains(it), "MessengerPrivacySafetyHelpers missing $it") }

        val inboxChat = File(javaDir, "MessengerInboxAndChatHelpers.java").readText()
        listOf(
            "onMsysChatViewCreated",
            "filterInboxThreadSummaries",
            "pinnedChatLimit",
            "unsendPickMoreLabel",
            "setUnsendExecutorMeta",
        ).forEach { assertTrue(inboxChat.contains(it), "MessengerInboxAndChatHelpers missing $it") }

        val mediaMenus = File(javaDir, "MessengerMediaAndMenusHelpers.java").readText()
        listOf(
            "onLogoLongPressed",
            "onVoiceUriResolved",
            "injectSaveVoiceAction",
            "filterChatLongPressRows",
        ).forEach { assertTrue(mediaMenus.contains(it), "MessengerMediaAndMenusHelpers missing $it") }

        val appW3 = File(javaDir, "MessengerAppearanceWave3Helpers.java").readText()
        listOf(
            "remapMaterialYouDarkColor",
            "DARK_080809",
            "floatingTabBarFlag",
            "seeThroughTabBarColor",
            "tabBarScrollAwayFlag",
            "setTabSwipeRoute",
            "wrapTabRootForSwipe",
            "onChatViewCreatedForTranslucentBars",
            "resolveCustomFont",
            "applyCustomFontToTextView",
        ).forEach { assertTrue(appW3.contains(it), "MessengerAppearanceWave3Helpers missing $it") }

        // Strict static non-root, policy, and broken-590 regression hygiene check
        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "/sbin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "de.robv.android",
            "lsposed",
            "magisk",
            "kernelsu",
        )
        val forbiddenPolicyAndBrokenTokens = listOf(
            "quicksnapViewOnceReplayPatch",
            "saveQuicksnapViewOncePatch",
            "allowScreenshotsPatch",
            "blockScreenshotDetectionPatch",
            "QUICKSNAP_VIEWONCE_REPLAY",
            "SAVE_QUICKSNAP_VIEWONCE",
            "ALLOW_SCREENSHOTS",
            "BLOCK_SCREENSHOT_DETECTION",
            "ensureMediaViewFragmentHooked",
            "ensureEphemeralMediaActionHooked",
            "shouldBlockEphemeralAction",
            "shouldAllowScreenshots",
            "shouldBlockScreenshotDetection",
            // Broken or silent zero-hook patches on Messenger 590.0.0.12.199 (pruned permanently)
            "holdStoryAtEndPatch",
            "removeQuickSnapPatch",
            "meteredMediaPreloadGuardPatch",
            "doubleBackExitGuardPatch",
            "voiceSpeedMemoryPatch",
        )
        val ktDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/messenger")
        val allSources = javaDir.walkTopDown().filter { it.extension == "java" }.toList() +
            ktDir.walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(allSources.size >= 105, "Expected >= 105 curated Messenger source files, found ${allSources.size}")
        for (file in allSources) {
            val raw = file.readText()
            val contentLower = raw.lowercase()
            for (token in forbiddenTokens) {
                assertFalse(contentLower.contains(token.lowercase()), "Forbidden root/hook token '$token' found in ${file.name}")
            }
            for (token in forbiddenPolicyAndBrokenTokens) {
                assertFalse(raw.contains(token), "Forbidden policy/broken-590 token '$token' found in ${file.name}")
            }
        }
    }
}
