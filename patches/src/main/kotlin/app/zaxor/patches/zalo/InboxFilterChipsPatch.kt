/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * MessagesView pads its conversation list for the "Ưu tiên | Khác" row (J7 on resume and on each tab
 * switch, E7 when the row goes away) and reads that padding back to skip needless work. Routes those
 * calls through InboxFilter, which keeps the tab strip's height added on top of Zalo's value and gives
 * Zalo back its own. Otherwise each J7 lays the list out once without the strip's room, and the first
 * conversation stays under the strip.
 */
internal fun routeMessagesListPadding(messagesView: MutableClass): List<MutableMethod> {
    val routed = mutableListOf<MutableMethod>()
    var writes = 0
    var reads = 0
    messagesView.methods.forEach { method ->
        val instructions = method.implementation?.instructions?.toList() ?: return@forEach
        var touched = false
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return@forEachIndexed
            val call = (instruction as ReferenceInstruction).reference as? MethodReference ?: return@forEachIndexed
            if (call.definingClass != "Landroid/view/View;") return@forEachIndexed
            val parameters = call.parameterTypes.map { it.toString() }
            val helper = when {
                call.name == "setPadding" && parameters == listOf("I", "I", "I", "I") && call.returnType == "V" ->
                    "zaloSetsListPadding(Landroid/view/View;IIII)V".also { writes++ }
                call.name == "getPaddingTop" && parameters.isEmpty() && call.returnType == "I" ->
                    "zaloListTopPadding(Landroid/view/View;)I".also { reads++ }
                else -> return@forEachIndexed
            }
            val args = instruction as FiveRegisterInstruction
            val registers = listOf(args.registerC, args.registerD, args.registerE, args.registerF, args.registerG)
                .take(args.registerCount)
                .joinToString { "v$it" }
            method.replaceInstruction(index, "invoke-static {$registers}, $INBOX_FILTER->$helper")
            touched = true
        }
        if (touched) routed += method
    }
    check(writes > 0 && reads > 0) { "MessagesView no longer pads its conversation list (writes=$writes, reads=$reads)" }
    return routed
}

internal val inboxFilterChipsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INBOX_FILTER_CHIPS)
        installSharedConversationMenuHook(PatchId.INBOX_FILTER_CHIPS)
        enableConversationMenuContributor("isChatTagsPatchApplied")

        // 1. Attach the horizontal filter bar right before MessagesView.onCreateView returns its root view.
        val createView = ZaloMessagesViewAnchor.hookCreateViewReturns(INBOX_FILTER, "attachFilterBar")

        // 2. Filter the Messages list according to the active chip (high-register-safe invoke-static/range).
        val listMethod = ZaloMessagesViewAnchor.wrapMessagesListReturns(INBOX_FILTER, "filterList")

        // 3. Keep room for the dock strip when Zalo pads the list for its own tab row.
        val paddingMethods = routeMessagesListPadding(mutableClassDefBy(createView.definingClass))

        registerHooks(PatchId.INBOX_FILTER_CHIPS, createView, listMethod, *paddingMethods.toTypedArray())
        attachZaxorSettings("attachInboxFilterChips")
    }
}
