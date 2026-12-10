// patches/src/test/kotlin/app/zaxor/patches/discord/DiscordExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, pure-ASCII bootstrap, zero paid-Nitro & zero ToS-abuse policy test

package app.zaxor.patches.discord

import app.zaxor.patches.discord.media.discordAnimationSpeedBoostPatch
import app.zaxor.patches.discord.media.discordAutoMuteVoiceJoinPatch
import app.zaxor.patches.discord.media.discordBackgroundMediaPipPatch
import app.zaxor.patches.discord.media.discordBluetoothA2dpClarityPatch
import app.zaxor.patches.discord.media.discordFullResImagesPatch
import app.zaxor.patches.discord.media.discordHighRefreshRatePatch
import app.zaxor.patches.discord.media.discordKeepMediaPlayingPatch
import app.zaxor.patches.discord.media.discordKeepScreenAwakePatch
import app.zaxor.patches.discord.media.discordPauseGifPickerPatch
import app.zaxor.patches.discord.media.discordPreventAfkDisconnectPatch
import app.zaxor.patches.discord.media.discordScreenshareFgsCompatFixPatch
import app.zaxor.patches.discord.media.discordVoiceCallTimerAlertPatch
import app.zaxor.patches.discord.privacy.discordAnonymousFileNamesPatch
import app.zaxor.patches.discord.privacy.discordBlockAdsAttributionPatch
import app.zaxor.patches.discord.privacy.discordBlockAnalyticsPatch
import app.zaxor.patches.discord.privacy.discordBlockCrashReportingPatch
import app.zaxor.patches.discord.privacy.discordBlockJankTtiPatch
import app.zaxor.patches.discord.privacy.discordCleanTrackingLinksPatch
import app.zaxor.patches.discord.privacy.discordOpenLinksExternallyPatch
import app.zaxor.patches.discord.privacy.discordRevealMaskedLinksPatch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.system.discordAmoledDarkThemePatch
import app.zaxor.patches.discord.system.discordBiometricAppLockPatch
import app.zaxor.patches.discord.system.discordChangePackageNamePatch
import app.zaxor.patches.discord.system.discordCleanUsernameFlairPatch
import app.zaxor.patches.discord.system.discordCrashGuardCleanerPatch
import app.zaxor.patches.discord.system.discordCustomBrandingPatch
import app.zaxor.patches.discord.system.discordCustomFontOverridePatch
import app.zaxor.patches.discord.system.discordDoubleBackExitPatch
import app.zaxor.patches.discord.system.discordFloatingSettingsPillPatch
import app.zaxor.patches.discord.system.discordMessageHighlightGutterPatch
import app.zaxor.patches.discord.system.discordOledNightDimmerPatch
import app.zaxor.patches.discord.system.discordPasskeyResignHintPatch
import app.zaxor.patches.discord.system.discordPinBuiltinBundlePatch
import app.zaxor.patches.discord.system.discordPrivacyRecentsShieldPatch
import app.zaxor.patches.discord.system.discordSystemEmojiOverridePatch
import app.zaxor.patches.discord.ui.discordAlwaysExpandBiosPatch
import app.zaxor.patches.discord.ui.discordAutoMuteNewServersPatch
import app.zaxor.patches.discord.ui.discordCleanCopiedLinksPatch
import app.zaxor.patches.discord.ui.discordCollapseFoldersOnLaunchPatch
import app.zaxor.patches.discord.ui.discordFixSocialEmbedsPatch
import app.zaxor.patches.discord.ui.discordHardwareKeyVoiceMutePatch
import app.zaxor.patches.discord.ui.discordHideBlockedMessagesPatch
import app.zaxor.patches.discord.ui.discordHideCosmeticsFlairPatch
import app.zaxor.patches.discord.ui.discordHideNitroUpsellsPatch
import app.zaxor.patches.discord.ui.discordHideQuestBannerPatch
import app.zaxor.patches.discord.ui.discordHideSystemMessagesPatch
import app.zaxor.patches.discord.ui.discordInviteGuardPatch
import app.zaxor.patches.discord.ui.discordLeaveEmptyVoicePatch
import app.zaxor.patches.discord.ui.discordLeaveWhenDeafenedPatch
import app.zaxor.patches.discord.ui.discordLocalBookmarksFilterPatch
import app.zaxor.patches.discord.ui.discordMentionGuardPatch
import app.zaxor.patches.discord.ui.discordOledBurnInGuardPatch
import app.zaxor.patches.discord.ui.discordPersistentDraftsPatch
import app.zaxor.patches.discord.ui.discordQuickDeleteMessagesPatch
import app.zaxor.patches.discord.ui.discordQuietCallNotificationsPatch
import app.zaxor.patches.discord.ui.discordQuietRepliesDefaultPatch
import app.zaxor.patches.discord.ui.discordSendSafetyGuardPatch
import app.zaxor.patches.discord.ui.discordSnowflakeCreationDatesPatch
import app.zaxor.patches.discord.ui.discordSplitLongMessagesPatch
import app.zaxor.patches.discord.shared.DiscordConstants
import app.zaxor.patches.discord.shared.DiscordFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DiscordExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        discordSettingsMenuPatch,
        // Privacy & Telemetry (24)
        discordAnonymousFileNamesPatch,
        discordBlockAdsAttributionPatch,
        discordBlockAnalyticsPatch,
        discordBlockCrashReportingPatch,
        discordBlockJankTtiPatch,
        discordCleanCopiedLinksPatch,
        discordCleanTrackingLinksPatch,
        discordInviteGuardPatch,
        discordMentionGuardPatch,
        discordOpenLinksExternallyPatch,
        discordRevealMaskedLinksPatch,
        // Clean UI & Anti-Upsell (35)
        discordAlwaysExpandBiosPatch,
        discordCleanUsernameFlairPatch,
        discordCollapseFoldersOnLaunchPatch,
        discordHideBlockedMessagesPatch,
        discordHideCosmeticsFlairPatch,
        discordHideNitroUpsellsPatch,
        discordHideQuestBannerPatch,
        discordHideSystemMessagesPatch,
        discordMessageHighlightGutterPatch,
        // Chat & Productivity (74)
        discordFixSocialEmbedsPatch,
        discordLocalBookmarksFilterPatch,
        discordPersistentDraftsPatch,
        discordQuickDeleteMessagesPatch,
        discordQuietRepliesDefaultPatch,
        discordSendSafetyGuardPatch,
        discordSnowflakeCreationDatesPatch,
        discordSplitLongMessagesPatch,
        // Voice, Media & Performance (45)
        discordAnimationSpeedBoostPatch,
        discordAutoMuteNewServersPatch,
        discordAutoMuteVoiceJoinPatch,
        discordBackgroundMediaPipPatch,
        discordBluetoothA2dpClarityPatch,
        discordFullResImagesPatch,
        discordHardwareKeyVoiceMutePatch,
        discordHighRefreshRatePatch,
        discordKeepMediaPlayingPatch,
        discordKeepScreenAwakePatch,
        discordLeaveEmptyVoicePatch,
        discordLeaveWhenDeafenedPatch,
        discordPauseGifPickerPatch,
        discordPreventAfkDisconnectPatch,
        discordQuietCallNotificationsPatch,
        discordScreenshareFgsCompatFixPatch,
        discordVoiceCallTimerAlertPatch,
        // Display, Security & System (21)
        discordAmoledDarkThemePatch,
        discordBiometricAppLockPatch,
        discordChangePackageNamePatch,
        discordCrashGuardCleanerPatch,
        discordCustomBrandingPatch,
        discordCustomFontOverridePatch,
        discordDoubleBackExitPatch,
        discordFloatingSettingsPillPatch,
        discordOledBurnInGuardPatch,
        discordOledNightDimmerPatch,
        discordPasskeyResignHintPatch,
        discordPinBuiltinBundlePatch,
        discordPrivacyRecentsShieldPatch,
        discordSystemEmojiOverridePatch,
        // Wave P Fresh fifix 0.1.17 Upstream Sync & Innovations (7)
        // Wave V Bettercord/Fifix/JaPatch Parity & Original Innovations (12)
    )

    private val optInPatches = setOf(
        discordAnimationSpeedBoostPatch,
        discordAnonymousFileNamesPatch,
        discordAutoMuteNewServersPatch,
        discordAutoMuteVoiceJoinPatch,
        discordBiometricAppLockPatch,
        discordChangePackageNamePatch,
        discordCleanUsernameFlairPatch,
        discordCollapseFoldersOnLaunchPatch,
        discordCustomBrandingPatch,
        discordCustomFontOverridePatch,
        discordFixSocialEmbedsPatch,
        discordHardwareKeyVoiceMutePatch,
        discordHideCosmeticsFlairPatch,
        discordHideSystemMessagesPatch,
        discordLeaveEmptyVoicePatch,
        discordLeaveWhenDeafenedPatch,
        discordMessageHighlightGutterPatch,
        discordOledBurnInGuardPatch,
        discordOpenLinksExternallyPatch,
        discordPreventAfkDisconnectPatch,
        discordPrivacyRecentsShieldPatch,
        discordQuickDeleteMessagesPatch,
        discordQuietCallNotificationsPatch,
        discordSystemEmojiOverridePatch,
        // Wave V opt-in patches (4)
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/discord").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Discord patch has valid metadata, category, defaults, and verified Discord signature`() {
        val allowedCategories = setOf(
            DiscordConstants.CATEGORY_SETTINGS,
            DiscordConstants.CATEGORY_PRIVACY,
            DiscordConstants.CATEGORY_CLEAN_UI,
            DiscordConstants.CATEGORY_CHAT,
            DiscordConstants.CATEGORY_VOICE_MEDIA,
            DiscordConstants.CATEGORY_SYSTEM,
        )
        assertEquals(60, allPatches.size, "Expected 60 verified Discord patches (1 base + 59 features).")
        assertEquals(60, allPatches.mapNotNull { it.name }.toSet().size, "All Discord patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            if (patch in optInPatches) {
                assertFalse(patch.default, "Opt-in patch ${patch.name} must default to OFF.")
            } else {
                assertTrue(patch.default, "Core patch ${patch.name} must default to ON.")
            }
            val compat = patch.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch ${patch.name} must declare Discord compatibility.")
            assertEquals(DiscordConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(DiscordConstants.DISCORD_CERT_SHA256) == true,
                "Patch ${patch.name} must include verified official Discord SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin DiscordFeatureId stays 1-to-1 with Java DiscordPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/discord")
        val extRoot = File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord")

        val featureJava = File(extRoot, "DiscordPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*Section\.[A-Z0-9_]+,\s*(true|false),""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(59, javaFeatureIds.size, "Expected 59 curated enum entries in DiscordPatchFeature.java (zero dead orphans).")

        val kotlinFeatureIds = setOf(
            // 1. Privacy & Telemetry (11)
            DiscordFeatureId.BLOCK_ANALYTICS,
            DiscordFeatureId.BLOCK_CRASH_REPORTING,
            DiscordFeatureId.BLOCK_JANK_TTI_TELEMETRY,
            DiscordFeatureId.BLOCK_ADS_ATTRIBUTION,
            DiscordFeatureId.CLEAN_TRACKING_LINKS,
            DiscordFeatureId.REVEAL_MASKED_LINKS,
            DiscordFeatureId.OPEN_LINKS_EXTERNALLY,
            DiscordFeatureId.ANONYMOUS_FILE_NAMES,
            DiscordFeatureId.INVITE_GUARD,
            DiscordFeatureId.MENTION_GUARD,
            DiscordFeatureId.CLEAN_COPIED_LINKS,
            // 2. Clean UI & Anti-Upsell (9)
            DiscordFeatureId.HIDE_NITRO_UPSELLS,
            DiscordFeatureId.HIDE_QUEST_BANNER,
            DiscordFeatureId.HIDE_COSMETICS_FLAIR,
            DiscordFeatureId.HIDE_BLOCKED_MESSAGES,
            DiscordFeatureId.HIDE_SYSTEM_MESSAGES,
            DiscordFeatureId.ALWAYS_EXPAND_BIOS,
            DiscordFeatureId.COLLAPSE_FOLDERS_ON_LAUNCH,
            DiscordFeatureId.MESSAGE_HIGHLIGHT_GUTTER,
            DiscordFeatureId.CLEAN_USERNAME_FLAIR,
            // 3. Chat & Productivity (8)
            DiscordFeatureId.FIX_SOCIAL_EMBEDS,
            DiscordFeatureId.SPLIT_LONG_MESSAGES,
            DiscordFeatureId.SEND_SAFETY_GUARD,
            DiscordFeatureId.QUICK_DELETE_MESSAGES,
            DiscordFeatureId.QUIET_REPLIES_DEFAULT,
            DiscordFeatureId.SNOWFLAKE_CREATION_DATES,
            DiscordFeatureId.PERSISTENT_DRAFTS,
            DiscordFeatureId.LOCAL_BOOKMARKS_FILTER,
            // 4. Voice, Media & Performance (17)
            DiscordFeatureId.PAUSE_GIF_PICKER,
            DiscordFeatureId.KEEP_MEDIA_PLAYING,
            DiscordFeatureId.FULL_RES_IMAGES,
            DiscordFeatureId.AUTO_MUTE_VOICE_JOIN,
            DiscordFeatureId.VOICE_CALL_TIMER_ALERT,
            DiscordFeatureId.PREVENT_AFK_DISCONNECT,
            DiscordFeatureId.ANIMATION_SPEED_BOOST,
            DiscordFeatureId.HIGH_REFRESH_RATE,
            DiscordFeatureId.KEEP_SCREEN_AWAKE,
            DiscordFeatureId.AUTO_MUTE_NEW_SERVERS,
            DiscordFeatureId.LEAVE_EMPTY_VOICE,
            DiscordFeatureId.LEAVE_WHEN_DEAFENED,
            DiscordFeatureId.QUIET_CALL_NOTIFICATIONS,
            DiscordFeatureId.BLUETOOTH_A2DP_CLARITY,
            DiscordFeatureId.BACKGROUND_MEDIA_PIP,
            DiscordFeatureId.SCREENSHARE_FGS_COMPAT_FIX,
            DiscordFeatureId.HARDWARE_KEY_VOICE_MUTE,
            // 5. Display, Security & System (14)
            DiscordFeatureId.AMOLED_DARK_THEME,
            DiscordFeatureId.OLED_NIGHT_DIMMER,
            DiscordFeatureId.BIOMETRIC_APP_LOCK,
            DiscordFeatureId.PRIVACY_RECENTS_SHIELD,
            DiscordFeatureId.DOUBLE_BACK_EXIT,
            DiscordFeatureId.FLOATING_SETTINGS_PILL,
            DiscordFeatureId.PIN_BUILTIN_BUNDLE,
            DiscordFeatureId.PASSKEY_RESIGN_HINT,
            DiscordFeatureId.CHANGE_PACKAGE_NAME,
            DiscordFeatureId.CUSTOM_BRANDING,
            DiscordFeatureId.CRASH_GUARD_CLEANER,
            DiscordFeatureId.CUSTOM_FONT_OVERRIDE,
            DiscordFeatureId.SYSTEM_EMOJI_OVERRIDE,
            DiscordFeatureId.OLED_BURNIN_GUARD,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin DiscordFeatureId must match Java DiscordPatchFeature 1-to-1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markDiscordFeatureApplied\(DiscordFeatureId\.([A-Z0-9_]+)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(59, markedConsts.size, "All 59 verified Discord feature patches must call markDiscordFeatureApplied(...).")
        assertEquals(javaFeatureIds.size, markedConsts.size, "Zero orphan unpatched feature enums allowed in DiscordPatchFeature.")

        // Anti-fake-switch CI gate: every non-build-time Discord feature key MUST be wired in bootstrap.js or runtime Java.
        val bootstrapSrc = File(repoRoot, "patches/src/main/resources/zaxor/discord/bootstrap.js").readText(Charsets.UTF_8)
        val runtimeJavaSrc = File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord")
            .walkTopDown()
            .filter { it.isFile && it.extension == "java" && it.name != "DiscordPatchFeature.java" && !it.name.contains("SettingsDialog") && !it.name.contains("I18n") }
            .joinToString("\n") { it.readText(Charsets.UTF_8) }
        val combinedRuntime = bootstrapSrc + "\n" + runtimeJavaSrc
        val buildTimeOnlyKeys = setOf("change_package_name", "custom_branding", "screenshare_fgs_compat_fix")
        val unwired = javaFeatureIds.filter { key ->
            key !in buildTimeOnlyKeys && !combinedRuntime.contains("\"$key\"") && !combinedRuntime.contains(key.uppercase())
        }
        assertTrue(unwired.isEmpty(), "Unwired/fake Discord feature switches detected: $unwired")
    }

    @Test
    fun `Discord bootstrap is pure 7-bit ASCII and entire suite enforces zero Nitro bypasses, zero ToS exploits, zero root`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val bootstrapFile = File(repoRoot, "patches/src/main/resources/zaxor/discord/bootstrap.js")
        assertTrue(bootstrapFile.isFile, "Missing Discord bootstrap.js resource.")
        val js = bootstrapFile.readText(Charsets.UTF_8)
        assertTrue(js.all { it.code in 0..127 }, "bootstrap.js MUST be pure 7-bit ASCII for HBC98 DP prelude injection.")
        assertTrue(js.contains("/*__ZAXOR_FEATURES__*/{}"), "bootstrap.js must preserve feature injection marker.")

        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/discord"),
            File(repoRoot, "extensions/discord/src/main/java/app/zaxor/extension/discord"),
            bootstrapFile,
        )
        val forbiddenTokens = listOf(
            "org.lsposed",
            "HiddenApiBypass",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "SYSTEM_ALERT_WINDOW",
            "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES",
            "MANAGE_EXTERNAL_STORAGE",
            "de.robv.android.xposed",
            // Zero paid Nitro / entitlement bypasses:
            "freeNitro",
            "unlockStreamQuality",
            "unlockSoundboard",
            "unlockSpotifyFree",
            "premiumType",
            // Zero Account-Risk ToS exploits:
            "platformSpoof",
            "silentEdit",
            "silentDelete",
            "fastDeleteChannels",
            "bypassSlowmode",
            "fakeDeafen",
            "noTyping",
            "noDelete",
        )
        for (target in scanDirs) {
            val files = if (target.isFile) listOf(target) else target.walkTopDown().filter { it.isFile }.toList()
            for (f in files) {
                val content = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(
                        content.contains(tok),
                        "Forbidden policy/root/Nitro/ToS token '$tok' found in ${f.name}",
                    )
                }
            }
        }
    }
}
