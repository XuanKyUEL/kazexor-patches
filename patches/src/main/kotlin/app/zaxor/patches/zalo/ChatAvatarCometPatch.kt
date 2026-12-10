/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMMON_ITEM_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/TabMsgCommonItemModuleView;"
private const val NORMAL_MSG_MODULE_VIEW = "Lcom/zing/zalo/ui/moduleview/message/NormalMsgModuleView;"

@Suppress("unused")
val chatAvatarCometPatch = patch(
    name = "Chat avatar comet",
    description = "Draws a customizable animated glowing comet border around avatars in chats and the conversation list.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_AVATAR_COMET)

        val chatRow = mutableClassDefBy(ZALO_CHAT_ROW)
        val drawRow = chatRow.methods.single {
            it.name == "onDraw" && it.parameterTypes == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
        }
        val drawRowInsns = drawRow.implementation!!.instructions.toList()
        val restoreIndex = drawRowInsns.indices.single {
            (drawRowInsns[it] as? ReferenceInstruction)?.reference?.toString() == "Landroid/graphics/Canvas;->restore()V"
        }
        val restoreCall = drawRowInsns[restoreIndex] as FiveRegisterInstruction
        val canvasReg = restoreCall.registerC
        check(
            restoreCall.registerCount == 1 &&
                canvasReg < 16 &&
                drawRow.implementation!!.registerCount <= 16 &&
                !app.zaxor.patches.shared.isParamRegisterClobbered(drawRow, 0),
        ) {
            "Unexpected Canvas.restore() register layout in ChatRow.onDraw (canvas=v$canvasReg)"
        }
        drawRow.replaceInstruction(
            restoreIndex,
            "invoke-static {p0, v$canvasReg}, $CHAT_AVATAR_COMET->drawRowAvatarAndRestore(Landroid/view/View;Landroid/graphics/Canvas;)V",
        )

        // Structurally resolve NormalMsgModuleView's row-node builder, base node type, and avatar module type
        // from the unique call to TabMsgCommonItemModuleView.setMAvatar(AvatarModule)V (zero hardcoded R8 names).
        val normalRow = mutableClassDefBy(NORMAL_MSG_MODULE_VIEW)
        val rowAndSetAvatar = normalRow.methods.mapNotNull { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val idx = insns.indexOfFirst { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == COMMON_ITEM_MODULE_VIEW &&
                    ref.name == "setMAvatar" &&
                    ref.parameterTypes.size == 1 &&
                    ref.returnType == "V"
            }
            if (idx < 0) null else Triple(method, insns, idx)
        }.single()
        val (createRow, createInsns, setAvatarIdx) = rowAndSetAvatar
        val baseNodeType = createRow.returnType
        val setAvatarCall = createInsns[setAvatarIdx] as FiveRegisterInstruction
        val setAvatarRef = (createInsns[setAvatarIdx] as ReferenceInstruction).reference as MethodReference
        val avatarType = setAvatarRef.parameterTypes.single().toString()
        check(setAvatarCall.registerCount == 2)
        createRow.addInstructions(
            setAvatarIdx + 1,
            "invoke-static {v${setAvatarCall.registerC}, v${setAvatarCall.registerD}}, " +
                "$CHAT_AVATAR_COMET->markListAvatar(Landroid/view/View;Ljava/lang/Object;)V",
        )

        // Structurally resolve the avatar module's draw(Canvas)V method by its super draw delegation.
        val avatarModule = mutableClassDefBy(avatarType)
        val avatarSuper = checkNotNull(avatarModule.superclass) { "Avatar module $avatarType has no superclass" }
        val baseNodeFields = classDefBy(baseNodeType).fields
            .filter { it.type == "I" }
            .map { it.name }
            .toSet()
        check("l" in baseNodeFields && "m" in baseNodeFields) {
            "Expected int bounds fields l/m on $baseNodeType, found $baseNodeFields"
        }
        val drawAndSuperIdx = avatarModule.methods.mapNotNull { method ->
            if (method.parameterTypes.map(CharSequence::toString) != listOf("Landroid/graphics/Canvas;") ||
                method.returnType != "V"
            ) {
                return@mapNotNull null
            }
            val insns = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val idx = insns.indexOfFirst { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@indexOfFirst false
                ref.definingClass == avatarSuper &&
                    ref.name == method.name &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;") &&
                    ref.returnType == "V"
            }
            if (idx < 0) null else method to idx
        }.single()
        val (drawAvatar, drawChildrenIdx) = drawAndSuperIdx
        check(drawAvatar.implementation!!.registerCount in 4..16) {
            "Unexpected register count in $avatarType->${drawAvatar.name}: ${drawAvatar.implementation!!.registerCount}"
        }
        drawAvatar.addInstructions(
            drawChildrenIdx + 1,
            """
                iget v0, p0, $baseNodeType->l:I
                iget v1, p0, $baseNodeType->m:I
                invoke-static {p0, p1, v0, v1}, $CHAT_AVATAR_COMET->drawListAvatar(Ljava/lang/Object;Landroid/graphics/Canvas;II)V
            """.trimIndent(),
        )

        registerHooks(PatchId.CHAT_AVATAR_COMET, drawRow, createRow, drawAvatar)
        attachZaxorSettings("attachAvatarComet")
    }
}
