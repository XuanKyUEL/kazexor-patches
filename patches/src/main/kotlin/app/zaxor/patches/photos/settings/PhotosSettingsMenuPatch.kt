/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/settings/PhotosSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Photos X0R Aurora Hub + Pill + CrashGuard + Storage Hygiene & Cache Cleaner

package app.zaxor.patches.photos.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosLifecycleHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosEl
import org.w3c.dom.Element

private val photosDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Photos X0R in-app Aurora X0R v4 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

@Suppress("unused")
val photosSettingsMenuPatch = patch(
    name = "Photos X0R settings hub",
    description = "Adds the Aurora X0R v4.0 control hub (222 languages / 17 RTL, 26 Quick Studios) with draggable X0R pill, CrashGuard + PII-redacted diagnostics, Safe Cache Cleaner, Storage Hygiene & System Trash (3-zone SHA-256 duplicates, offline dHash similar/blur detector, corrupt/0-byte sweeper, heavy videos >=100 MB, aging screenshots), Privacy Mosaic & CCCD Anti-Fraud Watermark Studio, RAW .dng Sidecar Manager (Orphan Guard), Offline Photos Wrapped Analytics, 4-Corner Document Scanner & Multi-Page PDF Studio, A/B 8x Sync Loupe Comparator, Target-KB Compressor & Vertical Screenshot Stitcher, Google Takeout JSON->EXIF Restorer & Offline GPS Home-Leak Auditor (Lossless GPS-Only Strip + GPX), SAF .nomedia Shield & Batch Renamer, Motion Photo & Ultra HDR Lab, Batch EXIF Date Fixer & Film Frame Studio, Portable AES-256-GCM Vault (.kxv + Decoy PIN), HEIC->JPEG Converter / Lossless Video Mute / .m4a Audio Extract / 4K Frame Grabber, and 4K Backup Dry-Run & MicroG Health Monitor.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    photosDefaultLanguageOption()

    execute {
        ensurePhotosLifecycleHooked()
        applyPhotosDefault("photos_language", photosDefaultLanguageOption.value ?: "auto")

        // Built-in core utilities owned directly by Photos X0R Hub (zero redundant checkboxes, live-toggleable inside Hub)
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_SETTINGS_PILL)
        markPhotosFeatureApplied(PhotosFeatureId.CRASH_HANDLER_LOGS)
        markPhotosFeatureApplied(PhotosFeatureId.CACHE_DIAGNOSTICS_CLEANER)
        markPhotosFeatureApplied(PhotosFeatureId.STORAGE_HYGIENE_CLEANER)

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Photos: AndroidManifest.xml missing <application> element.")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var homeActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.google.android.apps.photos.home.HomeActivity" || name == ".home.HomeActivity") {
                    homeActivityEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.photosEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Photos X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            // Internal deep link zaxor-photos://settings (non-BROWSABLE, AppLock-gated in PhotosRuntime).
            if (homeActivityEl != null) {
                val hasFilter = (0 until homeActivityEl.childNodes.length).any { idx ->
                    val n = homeActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-photos"
                    }
                }
                if (!hasFilter) {
                    homeActivityEl.appendChild(
                        manifest.photosEl(
                            "intent-filter",
                            children = listOf(
                                manifest.photosEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.photosEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.photosEl(
                                    "data",
                                    "android:scheme" to "zaxor-photos",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }
    }
}
