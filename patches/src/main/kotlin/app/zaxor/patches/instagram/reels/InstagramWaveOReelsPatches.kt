// patches/src/main/kotlin/app/zaxor/patches/instagram/reels/InstagramWaveOReelsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 17 Wave O Reels Controls & Content Filter patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_O_PLAYBACK_STORIES_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsFollowButtonFlagHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTabListHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igAnswerFlagLoads
import app.zaxor.patches.instagram.shared.igFindFlagLoads
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// Verified Instagram 457.0.0.55.73 MobileConfig flags
private const val PINCH_CLEAR_MODE_FLAG = 0x81057f000a1998L
private val REEL_SEEK_BAR_BOOL_FLAGS = listOf(
    0x8108b1001031dcL,
    0x8108b1001131ddL,
    0x8108b1001431dfL,
)
private const val REEL_SEEK_BAR_MIN_DUR_FLAG = 0x8208b100291340L
private const val DOUBLE_TAP_SKIP_FLAG = 0x8111f1000164e2L
private const val DOUBLE_TAP_SKIP_SEC_FLAG = 0x8411f10002046fL
private const val DOUBLE_TAP_SKIP_EDGE_FLAG = 0x8411f10000046eL
private val REELS_AUTOSCROLL_BOOL_FLAGS = listOf(
    0x8108e8000a32feL,
    0x8108e8000032f9L,
    0x810d7500a24c26L,
)
private const val REELS_AUTOSCROLL_LEAD_MS_FLAG = 0x8208e8000c13c3L
private const val OPEN_REEL_LINKS_DIRECT_FLAG = 0x81033400080c42L

// ── 1. Clean Up Reels Overlay & Pinch Clear Mode ─────────────────────────────

// ── 2. Always Show Reel Seek Bar ─────────────────────────────────────────────

@Suppress("unused")
val reelSeekBarAlwaysPatch = bytecodePatch(
    name = "Always show Reel seek bar",
    description = "Shows the interactive scrubbing bar on every Reel regardless of video length by lifting Instagram's minimum-duration gate. [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val boolLoads = REEL_SEEK_BAR_BOOL_FLAGS.flatMap { flag ->
            igFindFlagLoads("Always show Reel seek bar", flag, setOf("Z"), strict = false)
        }
        val minDurLoads = igFindFlagLoads("Always show Reel seek bar", REEL_SEEK_BAR_MIN_DUR_FLAG, setOf("J"), strict = false)
        val answers = boolLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelSeekBarFlag(I)Z" } +
            minDurLoads.map { it to "$WAVE_O_PLAYBACK_STORIES_CLASS->reelSeekBarMinDuration(J)J" }
        if (answers.isNotEmpty()) igAnswerFlagLoads(answers)
        markInstagramFeatureApplied(InstagramFeatureId.REEL_SEEK_BAR_ALWAYS)
    }
}

// ── 3. Double-Tap Left/Right Edges to Skip Reels ─────────────────────────────

// ── 4. Reel Tap-to-Pause & Volume Button Behavior ────────────────────────────

// ── 5. Keep Reel Playback Speed Across Reels ─────────────────────────────────

// ── 6. Keep Reels Auto-Scroll On ─────────────────────────────────────────────

// ── 7. Control Reel While Comments Are Open ──────────────────────────────────

// ── 8. Show Exact Reel Timestamps ────────────────────────────────────────────

// ── 9. Filter Reels & Posts by Caption Keywords ──────────────────────────────

// ── 10. Filter Reels by Views & Duration Metrics ─────────────────────────────

// ── 11. Hide Live Streams in Reels ───────────────────────────────────────────

// ── 12. Hide Reels Suggestions & Catch-Up Cards ──────────────────────────────

// ── 13. Hide Already-Seen Reels ──────────────────────────────────────────────

// ── 14. Open Shared Reel Links Directly ──────────────────────────────────────

// ── 15. Keep Bottom Tab Bar When Opening Reels ───────────────────────────────

// ── 16. Let Screen Sleep When Reel Is Paused ─────────────────────────────────

// ── 17. Pause Reels Watch History ────────────────────────────────────────────

