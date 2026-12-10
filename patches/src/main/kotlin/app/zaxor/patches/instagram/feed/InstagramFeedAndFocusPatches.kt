// patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramFeedAndFocusPatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Feed, Home & Distraction-Free patches for Instagram X0R

package app.zaxor.patches.instagram.feed

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.INTERACTION_GUARDS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureStoriesTrayCacheAndParserHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchTarget
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igFindFreeLocalsAt
import app.zaxor.patches.instagram.shared.igIndexInTryBlock
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReturnFalseIf
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igSkipProfileHeaderItemType
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// ── 41. Following-Only Chronological Home Feed ───────────────────────────────

// ── 42. Hide Home Feed Completely ────────────────────────────────────────────

// ── 43. Hide Reels Inside Home Feed ──────────────────────────────────────────

// ── 44. Hide Explore Recommendation Grid ─────────────────────────────────────

// ── 45. Hide Stories Tray on Home ────────────────────────────────────────────

// ── 46. Hide Suggested Stories in Tray ───────────────────────────────────────

// ── 47. Hide Comments Everywhere ─────────────────────────────────────────────

// ── 48. Hide Like Counts ─────────────────────────────────────────────────────

// ── 49. Disable Double-Tap to Like (Feed, Reels, Comments & DM) ──────────────

@Suppress("unused")
val disableDoubleTapLikePatch = bytecodePatch(
    name = "Disable double-tap to like",
    description = "Blocks accidental double-tap likes across Feed posts, Reels, comments, and Direct chat messages without breaking other gestures. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_DOUBLE_TAP_LIKE)

        // 1) Feed posts ("DefaultMediaHolderGestureDetectorDelegateImpl#onDoubleTapMedia called with null activity")
        val feedHolder = Fingerprint(
            strings = listOf("DefaultMediaHolderGestureDetectorDelegateImpl#onDoubleTapMedia called with null activity"),
        ).methodOrNull
        if (feedHolder != null) {
            val likeRef = feedHolder.instructions.mapNotNull { it.igMethodRef() }.firstOrNull { r ->
                r.returnType == "V" && r.parameterTypes.size >= 2 &&
                    r.parameterTypes[0].toString() == "Landroid/view/View;" &&
                    r.parameterTypes[1].toString() == MEDIA_CLASS_IG
            }
            if (likeRef != null) {
                val targetParams = likeRef.parameterTypes.map(Any::toString)
                val directCls = classDefByOrNull(likeRef.definingClass)
                val directConcrete = directCls?.methods?.singleOrNull {
                    it.name == likeRef.name && it.returnType == "V" && it.implementation != null &&
                        it.parameterTypes.map(Any::toString) == targetParams
                }
                if (directConcrete != null) {
                    mutableClassDefBy(directCls).methods.single {
                        it.name == directConcrete.name && it.parameterTypes == directConcrete.parameterTypes && it.returnType == "V"
                    }.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                } else {
                    // Resolve concrete implementations when likeRef targets an interface/abstract class
                    var implHooked = false
                    classDefForEach { cls ->
                        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
                        val implementsIt = cls.interfaces.contains(likeRef.definingClass) || cls.superclass == likeRef.definingClass
                        if (!implementsIt) return@classDefForEach
                        val cm = cls.methods.singleOrNull {
                            it.name == likeRef.name && it.returnType == "V" && it.implementation != null &&
                                it.parameterTypes.map(Any::toString) == targetParams
                        } ?: return@classDefForEach
                        mutableClassDefBy(cls).methods.single {
                            it.name == cm.name && it.parameterTypes == cm.parameterTypes && it.returnType == "V"
                        }.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                        implHooked = true
                    }
                    if (!implHooked) {
                        feedHolder.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
                    }
                }
            }
        }

        // 2) Reels, Comments & DM double-tap gesture handlers (single pass across DEX, Redex-pool safe)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            var reelsTarget: com.android.tools.smali.dexlib2.iface.Method? = null
            val commentTargets = ArrayList<com.android.tools.smali.dexlib2.iface.Method>()
            var dmTarget: com.android.tools.smali.dexlib2.iface.Method? = null

            for (m in cls.methods) {
                if (m.implementation == null || AccessFlags.STATIC.isSet(m.accessFlags)) continue
                val isOnDoubleTap = m.name == "onDoubleTap" && m.returnType == "Z" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/view/MotionEvent;")
                if (isOnDoubleTap) {
                    if (m.igLoadsString("fb_comment_double_tap") ||
                        (m.igLoadsString("like_comment") && m.igLoadsString("unlike_comment"))
                    ) {
                        commentTargets += m
                    } else if (m.igLoadsString("double_tap")) {
                        val code = m.implementation!!.instructions.toList()
                        val hasFn4 = code.indices.any { i ->
                            code[i].opcode == Opcode.IGET_OBJECT &&
                                code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                                (i + 2 until minOf(i + 9, code.size)).any { j ->
                                    code[j].opcode == Opcode.INVOKE_INTERFACE &&
                                        code[j].igMethodRef()?.let { r -> r.name == "invoke" && r.parameterTypes.size == 4 } == true
                                }
                        }
                        if (hasFn4) reelsTarget = m
                    }
                } else if (m.returnType == "V" &&
                    m.igLoadsString("should_show_like_direct_message_count") && m.igLoadsString("double_tap")
                ) {
                    val hasMsgId = m.implementation!!.instructions.any {
                        it.opcode == Opcode.INVOKE_INTERFACE &&
                            it.igMethodRef()?.parameterTypes?.any { pt ->
                                pt.toString() == "Lcom/instagram/model/direct/messageid/MessageIdentifier;"
                            } == true
                    }
                    if (hasMsgId) dmTarget = m
                }
            }

            if (reelsTarget == null && commentTargets.isEmpty() && dmTarget == null) return@classDefForEach
            val mutCls = mutableClassDefBy(cls)

            reelsTarget?.let { rt ->
                val m = mutCls.methods.single { it.name == rt.name && it.parameterTypes == rt.parameterTypes && it.returnType == rt.returnType }
                val code = m.instructions.toList()
                val idx = code.indices.firstOrNull { i ->
                    code[i].opcode == Opcode.IGET_OBJECT &&
                        code.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                        (code[i] as TwoRegisterInstruction).registerA == (code[i + 1] as OneRegisterInstruction).registerA &&
                        (i + 2 until minOf(i + 9, code.size)).any { j ->
                            code[j].opcode == Opcode.INVOKE_INTERFACE &&
                                code[j].igMethodRef()?.let { r -> r.name == "invoke" && r.parameterTypes.size == 4 } == true
                        }
                }
                if (idx != null) {
                    val fieldType = code[idx].igFieldRef()!!.type
                    val reg = (code[idx] as TwoRegisterInstruction).registerA
                    m.addInstructions(
                        idx + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $APPEARANCE_CLASS->filterDoubleTapAction(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$reg
                            check-cast v$reg, $fieldType
                        """.trimIndent(),
                    )
                }
            }
            for (ct in commentTargets) {
                val m = mutCls.methods.single { it.name == ct.name && it.parameterTypes == ct.parameterTypes && it.returnType == ct.returnType }
                m.igReturnFalseIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
            }
            dmTarget?.let { dt ->
                val m = mutCls.methods.single { it.name == dt.name && it.parameterTypes == dt.parameterTypes && it.returnType == dt.returnType }
                m.igReturnVoidIf(APPEARANCE_CLASS, "shouldBlockDoubleTapLike")
            }
        }
    }
}

// ── 50. Confirm Before Liking (Feed, Reels & Comments) ───────────────────────

// ── 51. Stop Swipe to Create (SwipeNavigationContainer.setInternalPosition) ──

// ── 52. Hide Suggested Accounts on User Profiles ─────────────────────────────

// ── 53. Skip Collections Tray on Save (Wave 4) ───────────────────────────────

private const val IG_SAVE_TRAY_COUNT = "direct_collab_collection_feed_creation_nux_impression_count"

// ── 13. Keep Your Place in Home (Wave 4 — Warm Start + Alarm + App Reset) ────

private const val IG_BACKSTACK_MGR = "Lcom/instagram/mainactivity/appentry/appreset/ActivityBackstackManager;"
private const val IG_HOT_START_TRACE = "MainFeedFragment.onHotStart"
private const val IG_MIN_TIME_AWAY = "MinTimeAway"
private const val IG_BG_REFRESH_FIRED = "bg_refresh_fired"
private const val IG_MS_SINCE_BG = "ms_since_backgrounded"
private val IG_OBJ_MOVE_OPS = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

