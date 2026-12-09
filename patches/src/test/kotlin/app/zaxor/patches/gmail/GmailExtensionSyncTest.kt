// patches/src/test/kotlin/app/zaxor/patches/gmail/GmailExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, zero-R8-hardcoding & non-root policy test for Gmail X0R

package app.zaxor.patches.gmail

import app.zaxor.patches.gmail.microg.gmailMicrogSupportPatch
import app.zaxor.patches.gmail.privacy.gmailAccountSwitcherVisibilityPatch
import app.zaxor.patches.gmail.privacy.gmailBlockRemoteImagesPatch
import app.zaxor.patches.gmail.privacy.gmailExternalLinkGuardPatch
import app.zaxor.patches.gmail.privacy.gmailHideAdsPatch
import app.zaxor.patches.gmail.privacy.gmailRemoveTelemetryPatch
import app.zaxor.patches.gmail.privacy.gmailStripLinkTrackersPatch
import app.zaxor.patches.gmail.privacy.gmailTurnOffSmartComposePatch
import app.zaxor.patches.gmail.settings.gmailSettingsMenuPatch
import app.zaxor.patches.gmail.shared.GmailConstants
import app.zaxor.patches.gmail.shared.GmailFeatureId
import app.zaxor.patches.gmail.system.gmailBiometricAppLockPatch
import app.zaxor.patches.gmail.system.gmailConfirmSendDeletePatch
import app.zaxor.patches.gmail.system.gmailDisplayComfortAndPillPatch
import app.zaxor.patches.gmail.system.gmailHideMeetChatTabsPatch
import app.zaxor.patches.gmail.system.gmailPrivacyRecentsShieldPatch
import app.zaxor.patches.gmail.ui.gmailBlackThemePatch
import app.zaxor.patches.gmail.ui.gmailChangeAppNamePatch
import app.zaxor.patches.gmail.ui.gmailExtraCompactListPatch
import app.zaxor.patches.gmail.ui.gmailHideAiPatch
import app.zaxor.patches.gmail.ui.gmailHideUpsellsPatch
import app.zaxor.patches.gmail.ui.gmailMarkAsReadNotificationPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GmailExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        gmailSettingsMenuPatch,
        // Privacy & Security (10)
        gmailHideAdsPatch,
        gmailRemoveTelemetryPatch,
        gmailBlockRemoteImagesPatch,
        gmailStripLinkTrackersPatch,
        gmailTurnOffSmartComposePatch,
        gmailExternalLinkGuardPatch,
        gmailAccountSwitcherVisibilityPatch,
        gmailBiometricAppLockPatch,
        gmailPrivacyRecentsShieldPatch,
        gmailConfirmSendDeletePatch,
        // Inbox & Appearance (6)
        gmailHideAiPatch,
        gmailHideUpsellsPatch,
        gmailHideMeetChatTabsPatch,
        gmailMarkAsReadNotificationPatch,
        gmailBlackThemePatch,
        gmailExtraCompactListPatch,
        // microG & System (3)
        gmailMicrogSupportPatch,
        gmailChangeAppNamePatch,
        gmailDisplayComfortAndPillPatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/gmail").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Gmail patch has valid metadata, category, and verified Google signatures`() {
        val allowedCategories = setOf(
            GmailConstants.CATEGORY_SETTINGS,
            GmailConstants.CATEGORY_PRIVACY,
            GmailConstants.CATEGORY_INBOX,
            GmailConstants.CATEGORY_UI,
            GmailConstants.CATEGORY_MICROG,
            GmailConstants.CATEGORY_SYSTEM,
        )
        assertEquals(20, allPatches.size, "Expected 20 unified Gmail X0R patches.")
        assertEquals(20, allPatches.mapNotNull { it.name }.toSet().size, "All Gmail patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(patch.category in allowedCategories, "Unexpected category: ${patch.category}")
            val compat = patch.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch ${patch.name} must declare Gmail compatibility.")
            assertEquals(GmailConstants.PACKAGE_GMAIL, compat.packageName)
            assertTrue(
                compat.signatures?.contains(GmailConstants.GOOGLE_GMAIL_CERT_SHA256_V3) == true &&
                    compat.signatures?.contains(GmailConstants.GOOGLE_GMAIL_CERT_SHA256_V2) == true,
                "Patch ${patch.name} must include verified official Google Gmail V2/V3 SHA-256 signatures.",
            )
        }
    }

    @Test
    fun `Kotlin GmailFeatureId stays 1-to-1 with Java GmailPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/gmail")
        val extRoot = File(repoRoot, "extensions/gmail/src/main/java/app/zaxor/extension/gmail")

        val featureJava = File(extRoot, "GmailPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        val kotlinFeatureIds = GmailFeatureId.entries.map { it.id }.toSet()
        assertEquals(21, kotlinFeatureIds.size, "Expected 21 GmailFeatureId entries.")
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin GmailFeatureId must match Java GmailPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markGmailFeatureApplied\(GmailFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(
            GmailFeatureId.entries.map { it.name }.toSet(),
            markedConsts,
            "Every GmailFeatureId must be marked applied by a Gmail patch.",
        )
    }

    @Test
    fun `Gmail suite is strictly non-root with zero hardcoded R8 descriptors and zero Play Protect bypass`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/gmail"),
            File(repoRoot, "extensions/gmail/src/main/java/app/zaxor/extension/gmail"),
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
            "PlayProtect",
        )
        val r8DescriptorRe = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        val hexResIdRe = Regex("""0x7f[0-9a-fA-F]{6}""")

        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(text.contains(tok), "Forbidden non-root/policy token '$tok' found in ${f.name}")
                }
                assertEquals(null, r8DescriptorRe.find(text)?.value, "Hardcoded R8 descriptor found in ${f.name}")
                assertEquals(null, hexResIdRe.find(text)?.value, "Hardcoded hex resource ID found in ${f.name}")
            }
        }
    }
}
