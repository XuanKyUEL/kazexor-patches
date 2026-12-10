/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

@Suppress("unused")
val inlineMessageTranslatorPatch = patch(
    name = "Inline message translator",
    description = "Adds a Translate action to the chat message long-press menu to translate messages into Vietnamese, English, Chinese, Japanese, Korean, French, German, or Thai in a clean popup.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.INLINE_MESSAGE_TRANSLATOR, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.INLINE_MESSAGE_TRANSLATOR)
        enableMessageMenuContributor("isTranslatorPatchApplied")
        attachZaxorSettings("attachInlineTranslator")
    }
}
