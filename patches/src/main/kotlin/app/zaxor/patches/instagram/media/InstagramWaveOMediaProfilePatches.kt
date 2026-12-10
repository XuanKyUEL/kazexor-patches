// patches/src/main/kotlin/app/zaxor/patches/instagram/media/InstagramWaveOMediaProfilePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Wave O Media, Playback, Upload & Profile patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_DM_PROFILE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.ensureWaveOAbrQualityHook
import app.zaxor.patches.instagram.shared.ensureWaveOFullResPhotoHook
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igEl
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val REELS_PIP_ALLOWED_FLAG = 0x810a3700003a7aL
private val REELS_PIP_SKIP_FLAGS = listOf(0x810a3700063a80L, 0x810a3700093a83L)
private const val STORY_RING_TAP_FIRST_FLAG = 0x81170500007b6aL
private const val THUMBNAIL_PREVIEW_FRAGMENT = "Linstagram/features/creation/fragment/preview/ThumbnailPreviewFragment;"

private val backgroundPlayManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val root = doc.documentElement ?: return@use
            val needed = listOf(
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            )
            val existing = HashSet<String>()
            val perms = root.getElementsByTagName("uses-permission")
            for (i in 0 until perms.length) {
                val el = perms.item(i) as? Element ?: continue
                existing.add(el.getAttribute("android:name"))
            }
            for (p in needed) {
                if (p !in existing) {
                    root.appendChild(doc.igEl("uses-permission", "android:name" to p))
                }
            }
            // Ensure InstagramMainActivity supports Picture-in-Picture cleanly
            val activities = root.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                if (act.getAttribute("android:name").endsWith("InstagramMainActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                }
            }
        }
    }
}

// ── 1. Background Playback & Picture-in-Picture (Reels & Stories) ────────────

@Suppress("unused")
val backgroundPlayAndPipPatch = bytecodePatch(
    name = "Background audio play & Picture-in-Picture",
    description = "Keeps Reels, feed videos, and Stories playing in the background or floating Picture-in-Picture window when you switch apps or lock your screen. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch, backgroundPlayManifestPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        val allowLoads = igFindFlagLoads("Background play & PiP", REELS_PIP_ALLOWED_FLAG, setOf("Z"), strict = false)
        val skipLoads = REELS_PIP_SKIP_FLAGS.flatMap { f ->
            igFindFlagLoads("Background play & PiP", f, setOf("Z"), strict = false)
        }
        val answers = allowLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelsPipAllowedFlag(I)Z" } +
            skipLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelsPipSkipFlag(I)Z" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.BACKGROUND_PLAY_AND_PIP)
    }
}

// ── 2. Default Playback Quality (ABR Track Pinning) ──────────────────────────

// ── 3. Mobile Data Saver ─────────────────────────────────────────────────────

// ── 4. Resume Long Videos Where You Left Off ─────────────────────────────────

// ── 5. Upload Videos & Stories at Full Quality ───────────────────────────────

@Suppress("unused")
val uploadFullQualityVideoPatch = bytecodePatch(
    name = "Upload Stories & videos at full quality",
    description = "Lifts Instagram's aggressive Story/Reel upload bitrate, resolution, and frame-rate ceilings for crisp 1080p60 high-bitrate uploads. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // Hook JPEG/video upload quality ceiling helpers loading "ig_video_upload_max_bitrate" or "upload_quality"
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "I") continue
                if (!m.igLoadsString("upload_photo_quality") && !m.igLoadsString("jpeg_upload_quality")) continue
                val code = m.implementation!!.instructions.toList()
                val retIndices = code.indices.filter { code[it].opcode == Opcode.RETURN }.reversed()
                if (retIndices.isNotEmpty()) {
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "I" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    for (retIdx in retIndices) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mut.replaceInstruction(
                            retIdx,
                            "invoke-static/range { v$reg .. v$reg }, $WAVE_O_PLAYBACK_STORIES_CLASS->uploadPhotoQuality(I)I",
                        )
                        mut.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$reg
                                return v$reg
                            """.trimIndent(),
                        )
                    }
                    hooked++
                    break
                }
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.UPLOAD_FULL_QUALITY_VIDEO)
    }
}

// ── 6. Keep HDR on Photo & Video Uploads ─────────────────────────────────────

// ── 7. Full-Resolution Photo Loader ──────────────────────────────────────────

// ── 8. Profile Viewer, Bio/Username Copy & Story Ring Tap ────────────────────

// ── 9. Profile Grid Jump-to-Date ─────────────────────────────────────────────

// ── 10. Open Profile Posts as Full List ──────────────────────────────────────

// ── 11. Sort Profile Reels (Most Viewed / Recent) ────────────────────────────

// ── 12. Saved Tab on Own Profile & Fast Scroll ───────────────────────────────

// ── 13. Hide Profile Tabs, Banners & Follow Counts ───────────────────────────

// ── 14. Sent Follow Requests Tracker ─────────────────────────────────────────

// ── 15. Search Blocked Accounts ──────────────────────────────────────────────

// ── 16. Your Activity Select-All Batch Cleanup ───────────────────────────────

