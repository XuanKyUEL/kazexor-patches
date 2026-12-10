// patches/src/test/kotlin/app/zaxor/patches/instagram/InstagramExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Strict curated patch contract, 1:1 sync & non-root hygiene tests for Instagram X0R

package app.zaxor.patches.instagram

import app.morphe.patcher.patch.Patch
import app.zaxor.patches.instagram.ads.*
import app.zaxor.patches.instagram.appearance.*
import app.zaxor.patches.instagram.dm.*
import app.zaxor.patches.instagram.feed.*
import app.zaxor.patches.instagram.media.*
import app.zaxor.patches.instagram.privacy.*
import app.zaxor.patches.instagram.reels.*
import app.zaxor.patches.instagram.settings.*
import app.zaxor.patches.instagram.setup.*
import app.zaxor.patches.instagram.shared.InstagramConstants
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.stories.*
import app.zaxor.patches.instagram.tracking.*
import java.io.File
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class InstagramExtensionSyncTest {

    private val allInstagramPatches: List<Patch> = listOf(
        // 1. Setup & Coexistence (8)
        installBesideMetaAppsPatch,
        restoreTrustPatch,
        removeBuildExpiredPopupPatch,
        disablePlayAutoUpdatesPatch,
        cloneInstagramPatch,
        gmscoreSupportPatch,
        translatedStartX86Patch,
        runWithoutPlayServicesPatch,
        // 2. Settings & Core Engine (3)
        instagramSettingsMenuPatch,
        unlockDeveloperOptionsPatch,
        mobileConfigOverrideEnginePatch,
        // 3. Ads & Meta AI (8)
        hideFeedAdsPatch,
        hideReelsStoriesAdsPatch,
        hideSuggestedPostsPatch,
        hidePaidPartnershipsPatch,
        hideMetaAiPatch,
        hideShoppingAndPromosPatch,
        hideThreadsCrosspostsPatch,
        hideBoostPromoteUpsellsPatch,
        // 4. Privacy & Ghost Mode (10)
        ghostStoriesPatch,
        ghostLivePatch,
        ghostDmSeenPatch,
        markReadAfterReplyPatch,
        ghostTypingPatch,
        ghostOnlineStatusPatch,
        ghostFeedHistoryPatch,
        sanitizeShareLinksPatch,
        openLinksExternallyPatch,
        hideGalleryLocationsPatch,
        // 5. Media Download & HD Quality (8)
        downloadMediaHdPatch,
        saveProfilePicturePatch,
        downloadDmVoiceAndMediaPatch,
        fullResolutionUploadsPatch,
        uploadFullQualityVideoPatch,
        stripUploadExifGpsPatch,
        preservePostCaptionPatch,
        backgroundPlayAndPipPatch,
        // 6. DM, Feed, Reels & Stories UX Essentials (12)
        keepDmScrollPositionPatch,
        disableDisappearingSwipePatch,
        hideNotesTrayPatch,
        disableDoubleTapLikePatch,
        disableReelsCompletelyPatch,
        stopVideoLoopingPatch,
        disableVideoAutoplayPatch,
        startMediaWithSoundPatch,
        reelSeekBarAlwaysPatch,
        keepStoriesPlayingOnZoomPatch,
        stopStoryAutoAdvancePatch,
        storyMentionIndicatorPatch,
        // 7. Appearance, Nav & Anti-Tracking Essentials (8)
        amoledPureBlackPatch,
        customizeNavTabsPatch,
        showFollowsYouBadgePatch,
        removeBottomSpacePatch,
        hideProfileThreadsButtonPatch,
        copyAndSaveCommentsPatch,
        blockTelemetryTrackersPatch,
        fixNotificationRegistrationCrashPatch,
    )

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (File(dir, "extensions/instagram").isDirectory) return dir
            dir = dir.parentFile ?: return dir
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    @Test
    fun `patch catalog has exactly 57 unique valid Instagram patches with verified Meta certs`() {
        assertEquals(57, allInstagramPatches.size)
        val names = LinkedHashSet<String>()
        for (p in allInstagramPatches) {
            val name = p.name
            assertNotNull(name, "Every exported Instagram patch must have a non-null name")
            assertTrue(name.isNotBlank(), "Patch name must be non-blank")
            assertTrue(names.add(name), "Duplicate Instagram patch name: $name")
            assertFalse(p.description.isNullOrBlank(), "Blank description for $name")

            val compat = p.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch $name missing Compatibility")
            assertEquals(InstagramConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                InstagramConstants.IG_CERT_SHA256_ROTATED in (compat.signatures ?: emptySet()),
                "Patch $name missing rotated Meta certificate SHA-256",
            )
            assertTrue(
                InstagramConstants.IG_CERT_SHA256_LEGACY in (compat.signatures ?: emptySet()),
                "Patch $name missing legacy Instagram certificate SHA-256",
            )
        }
    }

    @Test
    fun `InstagramFeatureId stays strictly 1 to 1 synced with Java InstagramPatchFeature`() {
        val kotlinIds = InstagramFeatureId::class.java.declaredFields
            .filter { Modifier.isStatic(it.modifiers) && it.type == String::class.java }
            .map {
                it.isAccessible = true
                it.get(null) as String
            }
            .toSet()
        assertEquals(56, kotlinIds.size)

        val javaEnumFile = File(
            repoRoot(),
            "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java",
        )
        assertTrue(javaEnumFile.isFile, "Missing InstagramPatchFeature.java at ${javaEnumFile.absolutePath}")
        val enumText = javaEnumFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""")
            .findAll(enumText)
            .map { it.groupValues[1] }
            .toSet()

        assertEquals(kotlinIds, javaIds, "Mismatch between Kotlin InstagramFeatureId and Java InstagramPatchFeature")
    }

    @Test
    fun `required Java extension classes and static DEX bridges exist`() {
        val extDir = File(repoRoot(), "extensions/instagram/src/main/java/app/zaxor/extension/instagram")
        val requiredFiles = listOf(
            "InstagramI18n.java",
            "InstagramLogger.java",
            "InstagramPatchFeature.java",
            "InstagramSettings.java",
            "InstagramSignature.java",
            "InstagramNetworkAndFeedHelpers.java",
            "InstagramPrivacyAndDmHelpers.java",
            "InstagramMediaAndCreationHelpers.java",
            "InstagramAppearanceAndSystemHelpers.java",
            "InstagramInteractionGuards.java",
            "InstagramSupersetHooks.java",
            "InstagramWaveODmProfileHelpers.java",
            "InstagramWaveOFeedCommentsHelpers.java",
            "InstagramWaveOPlaybackStoriesHelpers.java",
            "InstagramWaveOSystemInnovationsHelpers.java",
            "InstagramWaveTSupersetHelpers.java",
            "InstagramWaveTInnovationsHelpers.java",
            "InstagramWaveVHelpers.java",
            "InstagramRuntime.java",
            "InstagramSettingsActivity.java",
            "InstagramSettingsDialog.java",
        )
        for (name in requiredFiles) {
            assertTrue(File(extDir, name).isFile, "Missing extension file: $name")
        }
        val runtimeText = File(extDir, "InstagramRuntime.java").readText()
        assertTrue("tryInstantiateExtensionActivity(" in runtimeText)
        assertTrue("onApplicationCreate(" in runtimeText)
        val mediaText = File(extDir, "InstagramMediaAndCreationHelpers.java").readText()
        assertTrue("isDeveloperOptionsUnlocked(" in mediaText)
        assertTrue("saveDirectVoice(" in mediaText)
        assertTrue("offerDirectSave(" in mediaText)
        val sigText = File(extDir, "InstagramSignature.java").readText()
        assertTrue("isOwnCertificate(" in sigText)
        assertTrue("areBothOwnCertificate(" in sigText)
        assertTrue("getOriginalVersionCode(" in sigText)
    }

    @Test
    fun `static non-root hygiene and zero hardcoded LX class pins across Instagram module`() {
        val forbiddenRootTokens = listOf(
            "su -c",
            "/system/bin/su",
            "/sbin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "de.robv.android",
            "lsposed",
            "magisk",
            "kernelsu",
            "HiddenApiBypass",
            "SYSTEM_ALERT_WINDOW",
            "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES",
            "MANAGE_EXTERNAL_STORAGE",
        )
        val forbiddenPolicyTokens = listOf(
            "makeEphemeralPermanentPatch",
            "ghostDmVisualMediaPatch",
            "allowScreenshotsPatch",
            "blockScreenshotDetectionPatch",
            "saveInstantsMediaPatch",
            "ghostInstantsPatch",
            "MAKE_EPHEMERAL_PERMANENT",
            "GHOST_DM_VISUAL_MEDIA",
            "ALLOW_SCREENSHOTS",
            "BLOCK_SCREENSHOT_DETECTION",
            "SAVE_INSTANTS_MEDIA",
            "GHOST_INSTANTS",
            "ensureKeepInChatHook",
            "rewriteVisualMediaViewMode",
            "shouldLiftScreenshotBlock",
            "noteInstantMedia",
            "saveDeletedDmMessagesPatch",
            "SAVE_DELETED_DM_MESSAGES",
        )
        val hardcodedLxRegex = Regex("""LX/[A-Za-z0-9_]+;""")
        val hardcodedResHexRegex = Regex("""0x7f[0-9a-fA-F]{6}""")

        val dirsToScan = listOf(
            File(repoRoot(), "extensions/instagram/src/main/java"),
            File(repoRoot(), "patches/src/main/kotlin/app/zaxor/patches/instagram"),
        )
        for (dir in dirsToScan) {
            assertTrue(dir.isDirectory, "Missing source dir: ${dir.absolutePath}")
            dir.walkTopDown().filter { it.isFile && (it.extension == "java" || it.extension == "kt") }.forEach { f ->
                val text = f.readText()
                val lower = text.lowercase()
                for (tok in forbiddenRootTokens) {
                    assertFalse(
                        tok.lowercase() in lower,
                        "Forbidden root/hooking token '$tok' found in ${f.name}",
                    )
                }
                for (tok in forbiddenPolicyTokens) {
                    assertFalse(
                        tok in text,
                        "Forbidden View-Once / disappearing-media bypass token '$tok' found in ${f.name}",
                    )
                }
                assertFalse(
                    hardcodedLxRegex.containsMatchIn(text),
                    "Hardcoded obfuscated LX/* class pin found in ${f.name}",
                )
                assertFalse(
                    hardcodedResHexRegex.containsMatchIn(text),
                    "Hardcoded 0x7f resource hex ID found in ${f.name}",
                )
            }
        }
    }
}
