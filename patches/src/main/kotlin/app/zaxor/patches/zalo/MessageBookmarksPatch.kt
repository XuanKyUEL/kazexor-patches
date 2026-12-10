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
val messageBookmarksPatch = patch(
    name = "Message bookmarks",
    description = "Adds unlimited private local message bookmarking from the message long-press menu with a searchable Bookmarks Vault in Zaxor Settings and Chat Info (no 3-pin limit, never synced to cloud).",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.MESSAGE_BOOKMARKS, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.MESSAGE_BOOKMARKS)
        enableMessageMenuContributor("isBookmarksPatchApplied")
        registerChatInfoRowFeature(PatchId.MESSAGE_BOOKMARKS, MESSAGE_BOOKMARKS)
        attachZaxorSettings("attachMessageBookmarks")
    }
}
