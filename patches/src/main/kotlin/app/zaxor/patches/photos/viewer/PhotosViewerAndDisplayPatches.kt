/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosViewerAndDisplayPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Viewer, Dynamic AMOLED & Display Comfort patches

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.isPhotosSubtypeOf
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.io.File

private fun formatInvokeRegisters(insn: Instruction): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        "{ ${regs.joinToString(", ") { "v$it" }} }"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "{ v$start .. v$end }"
    }
    else -> null
}

// ---------------------------------------------------------------------------
// 1. AMOLED pure black dark theme (Dynamic semantic + sRGB luminance classifier)
// ---------------------------------------------------------------------------
private val photosAmoledColorsResourcePatch = resourcePatch {
    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = get("res")
        if (!resDir.isDirectory) {
            throw PatchException("Photos: Decoded res directory not found for AMOLED theme.")
        }
        var transformed = 0
        resDir.walkTopDown()
            .filter { f ->
                f.isFile && f.extension == "xml" &&
                    f.parentFile?.name?.startsWith("values") == true
            }
            .forEach { file: File ->
                if (!file.readText().contains("<color")) return@forEach
                val rel = "res/${file.relativeTo(resDir).invariantSeparatorsPath}"
                val isNight = file.parentFile?.name?.contains("-night") == true
                document(rel).use { doc ->
                    transformed += PhotosPatchKernel.applyAmoledColorTransform(doc, isNight)
                }
            }
        if (transformed == 0) {
            throw PatchException("Photos: Dynamic AMOLED color classifier matched 0 dark surface tokens.")
        }
    }
}

@Suppress("unused")
val photosAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "Dynamically converts dark-theme surfaces, bars, and gallery viewer backdrops to pure #000000 via KazeXor's semantic luminance classifier while keeping Light Mode untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch, photosAmoledColorsResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.AMOLED_DARK_THEME)
    }
}

// ---------------------------------------------------------------------------
// 2-5. Window & Viewer Studio Features (Brightness Boost, Keep Screen On, 120Hz, OLED Dimmer)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerMaxBrightnessPatch = patch(
    name = "Viewer brightness boost",
    description = "Automatically boosts screen brightness (configurable 40-100%) inside Google Photos full-screen photo/video viewer and restores system brightness on exit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_MAX_BRIGHTNESS)
    }
}

@Suppress("unused")
val photosKeepScreenOnViewerPatch = patch(
    name = "Keep screen on in viewer",
    description = "Keeps the display awake with owned FLAG_KEEP_SCREEN_ON while inspecting full-screen photos and videos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.KEEP_SCREEN_ON_VIEWER)
    }
}

@Suppress("unused")
val photosHighRefreshRatePatch = patch(
    name = "120Hz high refresh rate",
    description = "Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) on every Google Photos window for ultra-smooth gallery scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIGH_REFRESH_RATE)
    }
}

@Suppress("unused")
val photosOledNightDimmerPatch = patch(
    name = "OLED night comfort dimmer",
    description = "Adds an adjustable (0-65%) warm-amber or pure-dim touch-passthrough night filter supporting both full-app and viewer-only scope with optional 20:00-06:00 dusk-to-dawn scheduling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.OLED_NIGHT_DIMMER)
    }
}

// ---------------------------------------------------------------------------
// 6. Disable Haptic Feedback (Zero-scratch call-site wrappers)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Suppresses View haptic taps and Vibrator pulses across Google Photos interactions. Toggleable live in Photos X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_HAPTICS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.photosMethodRef() ?: return@any false
                    (r.name == "performHapticFeedback" && r.returnType == "Z" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/view/View;")) ||
                        (r.name == "vibrate" && r.returnType == "V" &&
                            isPhotosSubtypeOf(r.definingClass, "Landroid/os/Vibrator;"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var sites = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.photosMethodRef() ?: continue
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val op = if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) "invoke-static/range" else "invoke-static"
                    val regs = formatInvokeRegisters(insn) ?: continue

                    if (r.name == "performHapticFeedback" && r.returnType == "Z" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/view/View;") &&
                        (params == listOf("I") || params == listOf("I", "I"))
                    ) {
                        val sig = "$HOOKS_CLASS->performHapticFeedback(Landroid/view/View;${params.joinToString("")})Z"
                        m.replaceInstruction(i, "$op $regs, $sig")
                        sites++
                    } else if (r.name == "vibrate" && r.returnType == "V" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/os/Vibrator;")
                    ) {
                        val sig = when (params) {
                            listOf("J") -> "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;J)V"
                            listOf("Landroid/os/VibrationEffect;") ->
                                "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
                            listOf("Landroid/os/VibrationEffect;", "Landroid/os/VibrationAttributes;") ->
                                "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/os/VibrationAttributes;)V"
                            else -> null
                        }
                        if (sig != null) {
                            m.replaceInstruction(i, "$op $regs, $sig")
                            sites++
                        }
                    }
                }
            }
        }
        if (sites == 0) {
            throw PatchException("Photos: Could not locate any View/Vibrator haptic call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Floating tab bar (Stock / Compact / Minimal)
// ---------------------------------------------------------------------------
private val photosFloatingTabBarStyleOption = stringOption(
    key = "floatingBarStyle",
    default = "compact",
    values = mapOf(
        "Stock" to "stock",
        "Compact" to "compact",
        "Minimal (Icons Only)" to "minimal",
    ),
    title = "Floating tab bar style",
    description = "Initial Floating Menu Bar style (Stock / Compact / Minimal), also switchable live in Photos X0R.",
    required = true,
) { it in setOf("stock", "compact", "minimal") }

@Suppress("unused")
val photosFloatingTabBarPatch = patch(
    name = "Floating tab bar",
    description = "Enables Floating Menu Bar style switching (Stock / Compact / Minimal), adjustable both at patch time and inside Photos X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosFloatingTabBarStyleOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_TAB_BAR)
        applyPhotosDefault("photos_floating_tab_bar_style", photosFloatingTabBarStyleOption.value ?: "compact")
    }
}

// ---------------------------------------------------------------------------
// 8. Story fonts & Memory carousel
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosStoryFontsCarouselPatch = patch(
    name = "Story fonts & Memory carousel",
    description = "Preloads Google Sans story fonts for Skottie rendering and enables the organic scrapbook Memory carousel styling and typography.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.STORY_FONTS_MEMORY_CAROUSEL)

        val anchors = photosMethodsUsing(setOf("scrapbook", "skottie"))
        val fontOrCarousel = (anchors["scrapbook"].orEmpty() + anchors["skottie"].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in fontOrCarousel.take(4)) {
            PhotosPatchKernel.prependFeatureGuard(
                photosMutable(hit),
                "shouldEnableStoryFontsAndCarousel",
                GuardOutcome.RETURN_TRUE,
                "kazexor_photos_stock_story_fonts",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Exynos video encoder compatibility
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosExynosVideoCompatPatch = patch(
    name = "Exynos video encoder compatibility",
    description = "Applies Exynos MediaCodec video encoder compatibility fixes for smoother playback and export without Google One storage spoofing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.EXYNOS_VIDEO_COMPAT)

        val anchors = photosMethodsUsing(setOf("OMX.Exynos.", "c2.exynos."))
        val codecChecks = (anchors["OMX.Exynos."].orEmpty() + anchors["c2.exynos."].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in codecChecks.take(4)) {
            PhotosPatchKernel.prependFeatureGuard(
                photosMutable(hit),
                "shouldApplyExynosVideoCompat",
                GuardOutcome.RETURN_TRUE,
                "kazexor_photos_stock_exynos",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 10-11. Unified EXIF/GPS Privacy & Display HUD + Video Loudness Normalizer
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosExifHudInspectorPatch = patch(
    name = "Viewer EXIF & display HUD badge",
    description = "Shows a compact non-blocking corner HUD badge in full-screen viewer with display Hz and 1-tap live JPEG GPS/EXIF/XMP/motion-trailer privacy audit & lossless scrubber.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.EXIF_HUD_INSPECTOR)
    }
}

@Suppress("unused")
val photosVideoLoudnessNormalizerPatch = patch(
    name = "Video playback loudness normalizer",
    description = "Applies session-local LoudnessEnhancer (+0 to +800 mB) during full-screen video playback so quiet home clips stay audible without modifying source files.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIDEO_LOUDNESS_NORMALIZER)
    }
}
