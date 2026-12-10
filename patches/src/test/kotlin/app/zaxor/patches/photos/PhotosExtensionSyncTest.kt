// patches/src/test/kotlin/app/zaxor/patches/photos/PhotosExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, clean-room kernel checks, codec-isolation, version-resilience & zero-bloat policy test

package app.zaxor.patches.photos

import app.zaxor.patches.photos.feed.photosHideAiToolsPatch
import app.zaxor.patches.photos.feed.photosHideMemoriesNagsPatch
import app.zaxor.patches.photos.feed.photosHidePrintShopOffersPatch
import app.zaxor.patches.photos.feed.photosHideStoragePromosPatch
import app.zaxor.patches.photos.feed.photosRemoveTelemetryPatch
import app.zaxor.patches.photos.media.photosDuplicateHashScannerPatch
import app.zaxor.patches.photos.media.photosEnableDcimBackupControlPatch
import app.zaxor.patches.photos.media.photosFixDcimClassificationPatch
import app.zaxor.patches.photos.media.photosIndependentMediaScannerPatch
import app.zaxor.patches.photos.media.photosLift200MbMediaCapPatch
import app.zaxor.patches.photos.media.photosOnlyRealCameraDcimPatch
import app.zaxor.patches.photos.media.photosTimelineFolderFilterPatch
import app.zaxor.patches.photos.media.photosUploadPhotosOnlyPatch
import app.zaxor.patches.photos.privacy.photosBiometricAppLockPatch
import app.zaxor.patches.photos.privacy.photosCacheDiagnosticsCleanerPatch
import app.zaxor.patches.photos.privacy.photosDoubleBackExitPatch
import app.zaxor.patches.photos.privacy.photosExifPrivacyScrubberPatch
import app.zaxor.patches.photos.privacy.photosPrivacyRecentsShieldPatch
import app.zaxor.patches.photos.privacy.photosSanitizeSharedLinksPatch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.system.photosChangePackageNamePatch
import app.zaxor.patches.photos.system.photosCrashHandlerLogsPatch
import app.zaxor.patches.photos.system.photosCustomAppNamePatch
import app.zaxor.patches.photos.system.photosDeviceProfileSpoofPatch
import app.zaxor.patches.photos.system.photosDisablePlayAutoUpdatesPatch
import app.zaxor.patches.photos.system.photosFixSelectedAccountPatch
import app.zaxor.patches.photos.system.photosFloatingSettingsPillPatch
import app.zaxor.patches.photos.system.photosGmsCoreSupportPatch
import app.zaxor.patches.photos.viewer.photosAmoledDarkThemePatch
import app.zaxor.patches.photos.viewer.photosDisableHapticsPatch
import app.zaxor.patches.photos.viewer.photosHighRefreshRatePatch
import app.zaxor.patches.photos.viewer.photosKeepScreenOnViewerPatch
import app.zaxor.patches.photos.viewer.photosOledNightDimmerPatch
import app.zaxor.patches.photos.viewer.photosViewerMaxBrightnessPatch
import java.io.File
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.xml.sax.InputSource

class PhotosExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        photosSettingsMenuPatch,
        // Clean, AI & Promos (5)
        photosHideAiToolsPatch,
        photosHideStoragePromosPatch,
        photosHideMemoriesNagsPatch,
        photosHidePrintShopOffersPatch,
        photosRemoveTelemetryPatch,
        // Camera & Local Media (8)
        photosOnlyRealCameraDcimPatch,
        photosEnableDcimBackupControlPatch,
        photosFixDcimClassificationPatch,
        photosIndependentMediaScannerPatch,
        photosLift200MbMediaCapPatch,
        photosUploadPhotosOnlyPatch,
        photosTimelineFolderFilterPatch,
        photosDuplicateHashScannerPatch,
        // Viewer & Display (6)
        photosAmoledDarkThemePatch,
        photosViewerMaxBrightnessPatch,
        photosKeepScreenOnViewerPatch,
        photosHighRefreshRatePatch,
        photosOledNightDimmerPatch,
        photosDisableHapticsPatch,
        // Privacy & Security (6)
        photosBiometricAppLockPatch,
        photosPrivacyRecentsShieldPatch,
        photosExifPrivacyScrubberPatch,
        photosSanitizeSharedLinksPatch,
        photosDoubleBackExitPatch,
        photosCacheDiagnosticsCleanerPatch,
        // MicroG & System (8)
        photosFloatingSettingsPillPatch,
        photosFixSelectedAccountPatch,
        photosGmsCoreSupportPatch,
        photosChangePackageNamePatch,
        photosCustomAppNamePatch,
        photosDisablePlayAutoUpdatesPatch,
        photosCrashHandlerLogsPatch,
        photosDeviceProfileSpoofPatch,
    )

    private val optInPatches = setOf(
        photosEnableDcimBackupControlPatch,
        photosFixDcimClassificationPatch,
        photosUploadPhotosOnlyPatch,
        photosTimelineFolderFilterPatch,
        photosViewerMaxBrightnessPatch,
        photosOledNightDimmerPatch,
        photosDisableHapticsPatch,
        photosBiometricAppLockPatch,
        photosPrivacyRecentsShieldPatch,
        photosGmsCoreSupportPatch,
        photosChangePackageNamePatch,
        photosCustomAppNamePatch,
        photosDisablePlayAutoUpdatesPatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/photos").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Photos patch has valid metadata, category, defaults, and verified Google signature`() {
        val allowedCategories = setOf(
            PhotosConstants.CATEGORY_SETTINGS,
            PhotosConstants.CATEGORY_CLEAN_AI,
            PhotosConstants.CATEGORY_MEDIA_DCIM,
            PhotosConstants.CATEGORY_VIEWER,
            PhotosConstants.CATEGORY_PRIVACY,
            PhotosConstants.CATEGORY_SYSTEM,
        )
        assertEquals(34, allPatches.size, "Expected 34 focused Google Photos patches (1 base + 33 features).")
        assertEquals(34, allPatches.mapNotNull { it.name }.toSet().size, "All Photos patch names must be unique.")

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
            assertNotNull(compat, "Patch ${patch.name} must declare Google Photos compatibility.")
            assertEquals(PhotosConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(PhotosConstants.GOOGLE_PHOTOS_CERT_SHA256_V3) == true,
                "Patch ${patch.name} must include verified official Google Photos V3 SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin PhotosFeatureId stays 1-to-1 with Java PhotosPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/photos")
        val extRoot = File(repoRoot, "extensions/photos/src/main/java/app/zaxor/extension/photos")

        val featureJava = File(extRoot, "PhotosPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(33, javaFeatureIds.size, "Expected 33 enum entries in PhotosPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            PhotosFeatureId.HIDE_AI_TOOLS,
            PhotosFeatureId.HIDE_STORAGE_PROMOS,
            PhotosFeatureId.HIDE_MEMORIES_NAGS,
            PhotosFeatureId.HIDE_PRINT_SHOP_OFFERS,
            PhotosFeatureId.REMOVE_TELEMETRY,
            PhotosFeatureId.ONLY_REAL_CAMERA_DCIM,
            PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL,
            PhotosFeatureId.FIX_DCIM_CLASSIFICATION,
            PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER,
            PhotosFeatureId.LIFT_200MB_MEDIA_CAP,
            PhotosFeatureId.UPLOAD_PHOTOS_ONLY,
            PhotosFeatureId.TIMELINE_FOLDER_FILTER,
            PhotosFeatureId.PHOTOS_DUPLICATE_HASH_SCANNER,
            PhotosFeatureId.AMOLED_DARK_THEME,
            PhotosFeatureId.VIEWER_MAX_BRIGHTNESS,
            PhotosFeatureId.KEEP_SCREEN_ON_VIEWER,
            PhotosFeatureId.HIGH_REFRESH_RATE,
            PhotosFeatureId.OLED_NIGHT_DIMMER,
            PhotosFeatureId.DISABLE_HAPTICS,
            PhotosFeatureId.BIOMETRIC_APP_LOCK,
            PhotosFeatureId.PRIVACY_RECENTS_SHIELD,
            PhotosFeatureId.EXIF_PRIVACY_SCRUBBER,
            PhotosFeatureId.SANITIZE_SHARED_LINKS,
            PhotosFeatureId.DOUBLE_BACK_EXIT,
            PhotosFeatureId.CACHE_DIAGNOSTICS_CLEANER,
            PhotosFeatureId.FLOATING_SETTINGS_PILL,
            PhotosFeatureId.FIX_SELECTED_ACCOUNT,
            PhotosFeatureId.GMSCORE_SUPPORT,
            PhotosFeatureId.CHANGE_PACKAGE_NAME,
            PhotosFeatureId.CUSTOM_APP_NAME,
            PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES,
            PhotosFeatureId.CRASH_HANDLER_LOGS,
            PhotosFeatureId.DEVICE_PROFILE_SPOOF,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin PhotosFeatureId must match Java PhotosPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markPhotosFeatureApplied\(PhotosFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(33, markedConsts.size, "All 33 feature patches must call markPhotosFeatureApplied(...).")
    }

    @Test
    fun `PhotosPatchKernel protects Media3 ExoPlayer CameraX WorkManager and Aurora from Build spoofing`() {
        assertTrue(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_surface_container", "#ff1e1f20", false))
        assertTrue(PhotosPatchKernel.isAmoledEligibleSurfaceColor("photos_daynight_white", "#ff121212", true))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("photos_daynight_white", "#ffffffff", false))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_on_surface", "#ffe3e3e3", false))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_primary", "#ffa8c7fa", false))

        assertEquals(
            "app.revanced.android.gms",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms"),
        )
        assertEquals(
            "content://app.revanced.android.gms.phenotype/photos",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("content://com.google.android.gms.phenotype/photos"),
        )
        // MicroG-RE service bind actions for Phenotype Heterodyne sync & MDD on-demand editor models
        assertEquals(
            "app.revanced.android.gms.phenotype.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.service.START"),
        )
        assertEquals(
            "app.revanced.android.mdd.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.mdd.service.START"),
        )
        assertEquals(
            "app.revanced.android.gms.auth.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.auth.service.START"),
        )
        // AIDL descriptors, update broadcast actions, and Phenotype registration metadata keys MUST remain untouched
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.internal.IPhenotypeService"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.UPDATE"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.registration.binarypb:"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("https://photos.google.com"))

        // Internal KazeXor namespaces excluded from both PackageManager & Build hooks
        assertTrue(PhotosPatchKernel.isInternalKazeXorClass("Lapp/zaxor/extension/photos/PhotosHooks;"))
        assertTrue(PhotosPatchKernel.isInternalKazeXorClass("Lapp/zaxor/aurora/AuroraDiagnosticReport;"))
        assertFalse(PhotosPatchKernel.isInternalKazeXorClass("Lcom/google/android/apps/photos/home/HomeActivity;"))

        // Media3, ExoPlayer2, CameraX & WorkManager MUST be excluded from Build spoofing so 4K video/uploads stay native-accelerated
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/media3/exoplayer/mediacodec/MediaCodecUtil;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Lcom/google/android/exoplayer2/util/Util;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/camera/camera2/internal/compat/quirk/DeviceQuirks;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/work/impl/WorkManagerImpl;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Lapp/zaxor/aurora/AuroraDiagnosticReport;"))
        assertFalse(PhotosPatchKernel.isBuildSpoofExcludedClass("Lcom/google/android/apps/photos/backup/Eligibility;"))
        assertFalse(PhotosPatchKernel.isBuildSpoofExcludedClass("Laab;"))

        // Clean-room Auto Pixel XL 4K & 10 GiB video cap defaults
        assertEquals("Spoof Pixel device profile", photosDeviceProfileSpoofPatch.name)
        assertTrue(photosDeviceProfileSpoofPatch.default)
        assertEquals("auto", photosDeviceProfileSpoofPatch.options["deviceProfile"].default)
        assertTrue(photosLift200MbMediaCapPatch.default)
        assertFalse(photosUploadPhotosOnlyPatch.default)
    }

    @Test
    fun `PhotosPatchKernel manifest privacy strips telemetry while keeping backup and upload intact`() {
        val sampleManifest = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.photos">
                <uses-permission android:name="android.permission.INTERNET"/>
                <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
                <application>
                    <meta-data android:name="com.google.android.gms.phenotype.registration.xml:com.google.android.gms.clearcut_client" android:value="1"/>
                    <meta-data android:name="com.google.android.gms.phenotype.registration.xml:com.google.android.apps.photos" android:value="1"/>
                    <meta-data android:name="android.net.http.EnableTelemetry" android:value="true"/>
                    <receiver android:name="com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"/>
                    <service android:name="com.google.android.apps.photos.backup.core.BackupService"/>
                </application>
            </manifest>
        """.trimIndent()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(InputSource(StringReader(sampleManifest)))
        val rule = PhotosPatchKernel.ManifestPrivacyRule(
            stripPermissions = setOf("com.google.android.gms.permission.AD_ID"),
            stripReceivers = setOf("com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"),
            stripPhenotypePackages = setOf("com.google.android.gms.clearcut_client"),
            setMetaDataValues = mapOf("android.net.http.EnableTelemetry" to "false"),
            upsertAppMetaData = mapOf("firebase_analytics_collection_deactivated" to "true"),
        )
        val report = PhotosPatchKernel.applyManifestPrivacy(doc, rule)
        assertEquals(1, report.removedMeta)
        assertEquals(1, report.removedReceivers)
        assertEquals(1, report.removedPermissions)
        assertEquals(1, doc.getElementsByTagName("service").length, "BackupService must remain intact.")
        assertEquals(1, doc.getElementsByTagName("uses-permission").length, "INTERNET permission must remain intact.")
    }

    @Test
    fun `Photos suite is strictly non-root, zero R8 hardcoding, and free of removed blind-heuristic bloat`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/photos"),
            File(repoRoot, "extensions/photos/src/main/java/app/zaxor/extension/photos"),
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
            "spoofBuildField",
            "photosSpoofFeaturesPatch",
            "LoudnessEnhancer",
            "MobileDataDownload",
            "OMX.Exynos.",
            "PhotosToolkit",
            "PhotosNotesVault",
            "PhotosSessionGuard",
            "PhotosProxyRouter",
            "PhotosPhenotypeManager",
        )
        val r8DescriptorRe = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        val hexResIdRe = Regex("""0x7f[0-9a-fA-F]{6}""")

        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(
                        text.contains(tok),
                        "Forbidden non-root/policy/bloat token '$tok' found in ${f.name}",
                    )
                }
                val r8Hit = r8DescriptorRe.find(text)
                assertEquals(null, r8Hit?.value, "Hardcoded obfuscated R8 descriptor ${r8Hit?.value} found in ${f.name}")
                val hexHit = hexResIdRe.find(text)
                assertEquals(null, hexHit?.value, "Hardcoded Android hex resource ID ${hexHit?.value} found in ${f.name}")
            }
        }
    }
}
