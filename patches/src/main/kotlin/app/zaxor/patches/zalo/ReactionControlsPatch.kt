/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ReactionControlsMeasureFingerprint : Fingerprint(
    definingClass = ZALO_REACTION_PICKER_VIEW,
    name = "onMeasure",
    parameters = listOf("I", "I"),
    returnType = "V",
)

private object ReactionControlsLayoutFingerprint : Fingerprint(
    definingClass = ZALO_REACTION_PICKER_VIEW,
    name = "onLayout",
    parameters = listOf("Z", "I", "I", "I", "I"),
    returnType = "V",
)

@Suppress("unused")
val reactionControlsPatch = patch(
    name = "Reaction controls",
    description = "Opt-in toggles in Zaxor Settings to either hide the chat reaction bar & suppress accidental heart gestures, or add a custom arbitrary Unicode emoji reaction picker button.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.REACTION_CONTROLS)

        check(ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsMeasureFingerprint.matchAll(1..1).size == 1)
        check(ReactionControlsLayoutFingerprint.matchAll(1..1).size == 1)

        val baseInit = ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.method
        val onMeasure = ReactionControlsMeasureFingerprint.method
        val onLayout = ReactionControlsLayoutFingerprint.method
        val quickHeart = ZaloReactionAndComposerAnchor.resolveChatRowQuickHeartMethod()

        // Structurally resolve listener send method and reaction model class (zero hardcoded R8 names).
        val listenerType = baseInit.parameterTypes[3].toString()
        val listenerCls = classDefBy(listenerType)
        val sendMethod = listenerCls.methods.single { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == "Ljava/lang/String;" &&
                m.parameterTypes[0].toString().startsWith("L")
        }
        val modelDescriptor = sendMethod.parameterTypes[0].toString()
        val modelBinaryName = modelDescriptor.removePrefix("L").removeSuffix(";").replace('/', '.')
        val pickerCls = classDefBy(ZALO_REACTION_PICKER_VIEW)
        val voidListenerMethods = listenerCls.methods
            .filter { it.parameterTypes.isEmpty() && it.returnType == "V" }
            .map { it.name }
            .toSet()
        val dismissMethod = pickerCls.methods.flatMap { m ->
            (m.implementation?.instructions ?: emptyList()).mapNotNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null && ref.definingClass == listenerType && ref.parameterTypes.isEmpty() &&
                    ref.returnType == "V" && ref.name in voidListenerMethods
                ) ref.name else null
            }
        }.distinct().let { hits ->
            hits.singleOrNull() ?: voidListenerMethods.minOrNull()
        }
        check(!dismissMethod.isNullOrEmpty()) { "Could not resolve dismiss method on $listenerType" }
        bakeStringStub(REACTION_CONTROLS, "bakedReactionModelClass", modelBinaryName)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerSendMethod", sendMethod.name)
        bakeStringStub(REACTION_CONTROLS, "bakedListenerDismissMethod", dismissMethod)

        fun hookVoidExits(method: MutableMethod, helperName: String) {
            val hooked = app.zaxor.patches.shared.insertSafeReturnVoidHook(
                method,
                "invoke-static/range {p0 .. p0}, $REACTION_CONTROLS->$helperName(Landroid/view/View;)V",
                "Zalo/ReactionControls/$helperName",
                0,
            )
            check(hooked > 0)
        }

        // baseInit & onMeasure never overwrite p0; ReactionPickerInContextMenuView delegates through
        // super.<init> (baseInit) and dispatches on runtime class name inside onReactionPickerCreated.
        hookVoidExits(baseInit, "onReactionPickerCreated")
        hookVoidExits(onMeasure, "afterMeasure")

        // onLayout reuses p0 before return-void, so wrap via shared verifier-safe trampoline.
        val pickerMutableCls = mutableClassDefBy(ZALO_REACTION_PICKER_VIEW)
        val onLayoutWrapper = ZaloPolicyKernel.wrapVoidMethodWithPostHook(
            cls = pickerMutableCls,
            orig = onLayout,
            postHookSmali = "invoke-static/range {p0 .. p0}, $REACTION_CONTROLS->afterLayout(Landroid/view/View;)V",
        )

        val qhFirst = checkNotNull(quickHeart.implementation).instructions.first()
        quickHeart.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $REACTION_CONTROLS->isReactionBarHidden()Z
                move-result v0
                if-eqz v0, :zaxor_allow_quick_heart_ctrl
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_quick_heart_ctrl", qhFirst),
        )

        registerHooks(PatchId.REACTION_CONTROLS, baseInit, onMeasure, onLayoutWrapper, quickHeart)
        attachZaxorSettings("attachReactionControls")
    }
}
