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
val inboxFilterChipsPatch = patch(
    name = "Inbox filter chips",
    description = "Adds a Liquid Glass horizontal filter bar (All, Unread, Direct, Groups, Strangers, OA) with live unread counters and local custom Chat Tags (Tem chat) at the top of Messages and in conversation long-press menus.",
    default = true,
) {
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

        registerHooks(PatchId.INBOX_FILTER_CHIPS, createView, listMethod)
        attachZaxorSettings("attachInboxFilterChips")
    }
}
