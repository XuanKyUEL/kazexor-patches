// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWaveOFeedCommentsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 25 Wave O Feed, Explore & Comments patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_FEED_COMMENTS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureWaveOBackPressHook
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val START_FOLLOWING_REMEMBERED_FLAG = 0x810db000064d69L
private const val START_FOLLOWING_PICKER_FLAG = 0x810db000004d63L
private val HOLD_FEED_2X_BOOL_FLAGS = listOf(
    0x810e7300005127L,
    0x810e7300015128L,
    0x810e7300025129L,
    0x810e730003512aL,
    0x810e730004512bL,
    0x810e730005512cL,
    0x20810e730006512dL,
)
private const val HOLD_FEED_2X_SPEED_FLAG = 0x840e7300070383L

// ── 1. Start Home on Following / Favorites ───────────────────────────────────

// ── 2. Feed Video Seek Bar & Time Remaining ──────────────────────────────────

// ── 3. Start Feed Videos With Sound ──────────────────────────────────────────

// ── 4. Tap Feed Video to Pause ───────────────────────────────────────────────

// ── 5. Hold Feed Video for 2x Speed ──────────────────────────────────────────

// ── 6. Watch Again in Feed (Hide Watch More Reels) ───────────────────────────

// ── 7. Home Reels Below Author Name ──────────────────────────────────────────

// ── 8. Feed Auto-Scroll ──────────────────────────────────────────────────────

// ── 9. Long-Press Photo/Video Zoom ───────────────────────────────────────────

// ── 10. Carousel Left/Right Arrows & Looping ─────────────────────────────────

// ── 11. Expand Captions & Filter Hashtags ────────────────────────────────────

// ── 12. Hide Captions (Feed & Reels) ─────────────────────────────────────────

// ── 13. Show Exact Post Timestamps ───────────────────────────────────────────

// ── 14. Rounded Post Corners ─────────────────────────────────────────────────

// ── 15. Ask Before Refresh & Tab Retap Guard ─────────────────────────────────

// ── 16. Hide Blocked Accounts' Posts Immediately ─────────────────────────────

// ── 17. Hide Follow Button on Feed Posts ─────────────────────────────────────

// ── 18. Hide Header Subtitle Line ────────────────────────────────────────────

// ── 19. Granular UFI Action Button Hider ─────────────────────────────────────

// ── 20. Explore & Search Power Tools ─────────────────────────────────────────

// ── 21. Copy & Save Comments + Search Comments ───────────────────────────────

@Suppress("unused")
val copyAndSaveCommentsPatch = bytecodePatch(
    name = "Copy comments, save comment photos & search",
    description = "Adds one-tap clipboard copy for comment text and author handles, high-res saving of comment photos/GIFs, and keyword search across comments. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOBackPressHook()
        markInstagramFeatureApplied(InstagramFeatureId.COPY_AND_SAVE_COMMENTS)
    }
}

// ── 22. Auto-Translate Foreign Comments ──────────────────────────────────────

// ── 23. Hide Comment GIFs & Row Clutter ──────────────────────────────────────

// ── 24. Disable Accidental Comment Tap-to-Reply ──────────────────────────────

// ── 25. Comment Photo/GIF Zoom & Back-Closes-Photo ───────────────────────────

