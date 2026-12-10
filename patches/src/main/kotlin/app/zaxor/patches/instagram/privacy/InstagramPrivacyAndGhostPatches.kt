// patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramPrivacyAndGhostPatches.kt
// Kotlin / Morphe Patcher 2.7 / 18 Privacy & Ghost Mode patches for Instagram X0R

package app.zaxor.patches.instagram.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.INTERACTION_GUARDS_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.PRIVACY_DM_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.USER_SESSION
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureShareLinksHook
import app.zaxor.patches.instagram.shared.ensureStorySwipeUpHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igEl
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMakeClassPublic
import app.zaxor.patches.instagram.shared.igMakeFieldPublic
import app.zaxor.patches.instagram.shared.igMakeMethodPublic
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnNullIf
import app.zaxor.patches.instagram.shared.igReturnStringIf
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igRewriteStaticStub
import app.zaxor.patches.instagram.shared.igRunState
import app.zaxor.patches.instagram.shared.igStringLoadedAt
import app.zaxor.patches.instagram.shared.igWrittenRegs
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.threads.util.RegisterLiveness
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val TEXT = "Ljava/lang/String;"

// ── 13. View Stories Anonymously ─────────────────────────────────────────────

@Suppress("unused")
val ghostStoriesPatch = bytecodePatch(
    name = "View stories anonymously",
    description = "Blocks story seen-state requests and reels_tray view telemetry so you never appear in viewer lists. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_STORIES)
        ensureTigonNetworkBlockedHook()

        val stateType = Fingerprint(strings = listOf("media/seen/?reel=%s&live_vod=0")).classDefOrNull?.type
        val storeCls = Fingerprint(strings = listOf("PendingReelSeenStateStore.deserializeFromDisk")).classDefOrNull
        if (stateType != null && storeCls != null) {
            val send = storeCls.methods.singleOrNull {
                it.returnType == "V" && it.parameterTypes.map(Any::toString) == listOf(stateType)
            }
            if (send != null) {
                mutableClassDefBy(storeCls).methods.first {
                    it.name == send.name && it.parameterTypes == send.parameterTypes
                }.igReturnVoidIf(PRIVACY_DM_CLASS, "isStorySeenHidden")
            }
        }
        Fingerprint(
            returnType = TEXT,
            parameters = listOf("Ljava/util/Map;"),
            strings = listOf("reel_media_owner_id", "reel_media_creation_seen_at"),
        ).methodOrNull?.igReturnStringIf(PRIVACY_DM_CLASS, "isStorySeenHidden", "[]")
    }
}

// ── 14. View Live Streams Anonymously ────────────────────────────────────────

@Suppress("unused")
val ghostLivePatch = bytecodePatch(
    name = "View live streams anonymously",
    description = "Blocks live viewer heartbeat and join beacons at the Tigon layer when watching broadcasts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_LIVE)
        ensureTigonNetworkBlockedHook()

        // Client-side viewer heartbeat suppression at entry of heartbeat request method (zero mid-method clobbering, zero COROUTINE_SUSPENDED hang)
        var reqMethod: Method? = null
        classDefForEach { cls ->
            if (reqMethod != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Ljava/lang/Object;") continue
                val p = m.parameterTypes.map(Any::toString)
                if (p.size == 4 && p[0] != "J" && p[0] != "D" && p[1] == "Ljava/lang/Integer;" && p[2] == TEXT &&
                    m.igLoadsString("live_with_eligibility")
                ) {
                    reqMethod = m
                    break
                }
            }
        }
        reqMethod?.let { hbReq ->
            val mutReq = mutableClassDefBy(hbReq.definingClass).methods.single {
                it.name == hbReq.name && it.parameterTypes == hbReq.parameterTypes && it.returnType == hbReq.returnType
            }
            if (mutReq.igLocalCount() >= 1 && !mutReq.igBranchesToEntry()) {
                val broadcastP = mutReq.igParamPReg(2)
                mutReq.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p$broadcastP .. p$broadcastP }, $PRIVACY_DM_CLASS->shouldHoldLiveHeartbeat(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :ig_orig_live_hb
                        sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("ig_orig_live_hb", mutReq.getInstruction(0)),
                )
            }
        }
    }
}

// ── 15. Hide DM Read Receipts (with Local Unread Sync) ───────────────────────

@Suppress("unused")
val ghostDmSeenPatch = bytecodePatch(
    name = "Hide DM read receipts",
    description = "Blocks outbound IGDirectItemSeenMutation receipts while locally reconciling unread state so chats still look read on your screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_DM_SEEN)
        ensureTigonNetworkBlockedHook()
        val state = igRunState()
        if (!state.dmSeenHooked) {
            state.dmSeenHooked = true

            // 1) Intercept IGDirectItemSeenMutation sender & complete queued callback locally
            val receipt = Fingerprint(
                returnType = "V",
                strings = listOf("IGDirectItemSeenMutation", "xig_direct_item_seen"),
                custom = { m, _ -> !AccessFlags.STATIC.isSet(m.accessFlags) && m.parameterTypes.size == 3 },
            ).methodOrNull
            if (receipt != null && receipt.igLocalCount() >= 2 && receipt.parameterTypes[1].toString().startsWith("L")) {
                val cbCls = classDefByOrNull(receipt.parameterTypes[1].toString())
                val done = cbCls?.methods?.singleOrNull {
                    it.returnType == "V" &&
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        !AccessFlags.PRIVATE.isSet(it.accessFlags) &&
                        !AccessFlags.CONSTRUCTOR.isSet(it.accessFlags) &&
                        it.parameterTypes.size == 2 &&
                        it.parameterTypes[0].toString() !in setOf("J", "D") &&
                        it.parameterTypes[1].toString() == TEXT
                }
                if (done != null) {
                    val cbParamP = receipt.igParamPReg(1)
                    val doneDesc = "${done.definingClass}->${done.name}(${done.parameterTypes.joinToString("")})V"
                    val isIface = AccessFlags.INTERFACE.isSet(cbCls.accessFlags)
                    val invokeOp = if (isIface) "invoke-interface" else "invoke-virtual"
                    receipt.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $PRIVACY_DM_CLASS->isDmSeenHidden()Z
                            move-result v0
                            if-eqz v0, :ig_send_seen
                            move-object/from16 v0, p$cbParamP
                            if-eqz v0, :ig_skip_cb
                            const/4 v1, 0x0
                            $invokeOp { v0, v1, v1 }, $doneDesc
                            :ig_skip_cb
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_send_seen", receipt.getInstruction(0)),
                    )
                } else {
                    receipt.igReturnVoidIf(PRIVACY_DM_CLASS, "isDmSeenHidden")
                }
            }

            // 2) Record locally read message IDs at "mark_thread_seen-"
            val queued = Fingerprint(
                returnType = "V",
                strings = listOf("mark_thread_seen-"),
                custom = { m, _ -> AccessFlags.STATIC.isSet(m.accessFlags) },
            ).methodOrNull
            if (queued != null && queued.igLocalCount() >= 1) {
                val strIndices = queued.parameterTypes.indices.filter { queued.parameterTypes[it].toString() == TEXT }
                val targetIndices = if (strIndices == listOf(2, 3, 4)) listOf(3) else strIndices
                val calls = targetIndices.joinToString("\n") { idx ->
                    val p = queued.igParamPReg(idx)
                    "invoke-static/range { p$p .. p$p }, $PRIVACY_DM_CLASS->rememberSeenItem(Ljava/lang/String;)V"
                }
                if (calls.isNotEmpty()) {
                    queued.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $PRIVACY_DM_CLASS->isDmSeenHidden()Z
                            move-result v0
                            if-eqz v0, :ig_queue_seen
                            $calls
                        """.trimIndent(),
                        ExternalLabel("ig_queue_seen", queued.getInstruction(0)),
                    )
                }
            }

            // 3) Reconcile inbox unread state locally via ChatUnreadAnswerFingerprint
            val unread = Fingerprint(
                returnType = "Z",
                parameters = listOf(USER_SESSION),
                custom = { m, _ ->
                    var flags = 0
                    var checks = 0
                    for (ins in m.implementation?.instructions ?: return@Fingerprint false) {
                        val ref = ins.igMethodRef() ?: continue
                        if (ref.definingClass != m.definingClass || ref.returnType != "Z") continue
                        if (ref.parameterTypes.isEmpty()) flags++
                        else if (ref.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)) checks++
                    }
                    flags >= 1 && checks == 1
                },
            ).methodOrNull
            if (unread != null) {
                val seenCheckRef = unread.instructions.mapNotNull { it.igMethodRef() }
                    .singleOrNull {
                        it.definingClass == unread.definingClass && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)
                    }
                if (seenCheckRef != null) {
                    val seenMethod = mutableClassDefBy(unread.definingClass).methods.singleOrNull {
                        it.name == seenCheckRef.name && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == listOf(TEXT, TEXT, TEXT)
                    }
                    if (seenMethod != null && seenMethod.igLocalCount() >= 1) {
                        val msgIdP = seenMethod.igParamPReg(1)
                        seenMethod.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static/range { p$msgIdP .. p$msgIdP }, $PRIVACY_DM_CLASS->isItemSeenLocally(Ljava/lang/String;)Z
                                move-result v0
                                if-eqz v0, :ig_orig_seen
                                const/4 v0, 0x1
                                return v0
                            """.trimIndent(),
                            ExternalLabel("ig_orig_seen", seenMethod.getInstruction(0)),
                        )
                    }
                }
            }
        }
    }
}

// ── 16. Auto-Mark DM Read After Reply ────────────────────────────────────────

@Suppress("unused")
val markReadAfterReplyPatch = bytecodePatch(
    name = "Auto-mark DM read after reply",
    description = "Automatically flushes the held read state once you send a reply inside a thread while Ghost DM Seen is enabled. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch, ghostDmSeenPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MARK_READ_AFTER_REPLY)
        Fingerprint(
            strings = listOf("DirectThreadFragment.sendTextMessage"),
        ).methodOrNull?.addInstructions(
            0,
            "invoke-static { }, $PRIVACY_DM_CLASS->onDmReplySent()V",
        )
    }
}

// ── 17. Hide Typing Indicator ────────────────────────────────────────────────

@Suppress("unused")
val ghostTypingPatch = bytecodePatch(
    name = "Hide typing indicator",
    description = "Blocks outbound MQTT indicate_activity packets so typing status is never shown to recipients. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_TYPING)
        ensureTigonNetworkBlockedHook()
        Fingerprint(
            returnType = "V",
            strings = listOf("indicate_activity"),
            custom = { _, cls -> !cls.type.startsWith(EXTENSION_PREFIX) },
        ).methodOrNull?.igReturnVoidIf(PRIVACY_DM_CLASS, "isTypingHidden")
    }
}

// ── 18. Hide Active Online Status ────────────────────────────────────────────

@Suppress("unused")
val ghostOnlineStatusPatch = bytecodePatch(
    name = "Hide active online status",
    description = "Suppresses presence heartbeat endpoints so your active green dot stays hidden. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_ONLINE_STATUS)
        ensureTigonNetworkBlockedHook()

        // One-sided presence spoof inside kept PresenceWriteRequest.<init> (ACTIVE -> IDLE)
        val pModel = "Lcom/facebook/presence/model/upi/"
        val reqCls = mutableClassDefByOrNull("${pModel}PresenceWriteRequest;")
        val statusType = "${pModel}PresenceStatus;"
        val expectedParams = listOf(
            "${pModel}AppState;",
            "${pModel}PresencePollingMode;",
            statusType,
            "${pModel}PresenceWriteRequestType;",
            "Ljava/lang/Long;",
            TEXT,
        )
        val ctor = reqCls?.methods?.singleOrNull {
            it.name == "<init>" && it.returnType == "V" && it.parameterTypes.map(Any::toString) == expectedParams
        }
        if (ctor != null && !ctor.igBranchesToEntry()) {
            val statusP = ctor.igParamPReg(2)
            ctor.addInstructions(
                0,
                """
                    invoke-static/range { p$statusP .. p$statusP }, $PRIVACY_DM_CLASS->spoofPresenceStatus(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p$statusP
                    check-cast p$statusP, $statusType
                """.trimIndent(),
            )
        }
    }
}

// ── 19–20, 22–23. View-Once / Ephemeral / Screenshot Privacy Boundaries ──────
// Policy: Ephemeral Instants/Visual-DM seen bypasses and disappearing-media screenshot/FLAG_SECURE
// bypasses removed to strictly preserve View-Once and disappearing-media privacy boundaries.

// ── 21. Don't Send Feed & Reels Watch History ────────────────────────────────

@Suppress("unused")
val ghostFeedHistoryPatch = bytecodePatch(
    name = "Block feed and Reels watch history",
    description = "Drops feed and Reels watch-duration impression beacons at the Tigon layer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.GHOST_FEED_HISTORY)
        ensureTigonNetworkBlockedHook()
    }
}

// ── 24. Sanitize Sharing Links ───────────────────────────────────────────────

@Suppress("unused")
val sanitizeShareLinksPatch = bytecodePatch(
    name = "Sanitize sharing links",
    description = "Strips tracking parameters (igsh, igshid, utm_*, fbclid, si) from copied and shared Instagram links while preserving img_index and comment_id. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SANITIZE_SHARE_LINKS)
        ensureShareLinksHook()
    }
}

// ── 25. Custom Sharing Domain ────────────────────────────────────────────────

// ── 26. Open Links in External Browser (Hardened http/https Allowlist) ───────

private val START_ACTIVITY_TARGETS = setOf(
    "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V",
    "Landroid/app/Activity;->startActivity(Landroid/content/Intent;)V",
)

@Suppress("unused")
val openLinksExternallyPatch = bytecodePatch(
    name = "Open links in external browser",
    description = "Bypasses Instagram's in-app browser, unwraps l.instagram.com redirectors with strict URI host parsing, and enforces http/https + CATEGORY_BROWSABLE. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_LINKS_EXTERNALLY)
        ensureShareLinksHook()

        // 1) Hook kept BrowserLiteInMainProcessIGActivity.onCreate & onNewIntent right after super
        val iabDesc = "Lcom/instagram/inappbrowser/fragments/BrowserLiteInMainProcessIGActivity;"
        mutableClassDefByOrNull(iabDesc)?.let { iabCls ->
            fun hookIabMethod(methodName: String, paramType: String, helperCall: String, rangeArgs: String) {
                val m = iabCls.methods.singleOrNull {
                    it.name == methodName && it.returnType == "V" &&
                        it.parameterTypes.map(Any::toString) == listOf(paramType) && it.implementation != null
                } ?: return
                val code = m.instructions.toList()
                val superIdx = code.indices.firstOrNull { i ->
                    val ins = code[i]
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.igMethodRef()?.let { r ->
                            r.name == methodName && r.parameterTypes.map(Any::toString) == listOf(paramType)
                        } == true &&
                        // Skip handoff paths that call finish() immediately after super
                        (i + 1 until minOf(i + 40, code.size)).none { j ->
                            code[j].igMethodRef()?.let { r ->
                                r.name == "finish" && r.parameterTypes.isEmpty() && r.returnType == "V"
                            } == true
                        }
                } ?: return
                // Ensure neither p0 (this) nor p1 (Bundle/Intent) is overwritten before superCall
                val thisV = m.igLocalCount()
                val arg1V = m.igParamVReg(0)
                val writtenBeforeSuper = HashSet<Int>()
                for (j in 0 until superIdx) {
                    writtenBeforeSuper.addAll(code[j].igWrittenRegs())
                }
                if (thisV in writtenBeforeSuper || arg1V in writtenBeforeSuper || m.igLocalCount() < 1) return

                // Pick a local v0..v15 NEVER written before superIdx (guaranteed dead at superIdx + 1 regardless of CFG)
                val maxLocal = minOf(m.igLocalCount(), 16)
                val freeReg = (0 until maxLocal).firstOrNull { it !in writtenBeforeSuper } ?: return

                // Find balanced trace close only if every arg of lastClose is defined by (lastClose - 1) or before superIdx
                val tracerCls = (0 until superIdx).firstNotNullOfOrNull { j ->
                    if (code[j].opcode == Opcode.INVOKE_STATIC && code[j].igMethodRef()?.returnType == "I") {
                        code[j].igMethodRef()?.definingClass
                    } else null
                }
                val traceCloseIdx = if (tracerCls != null) {
                    val closes = code.indices.filter { j ->
                        j > superIdx && code[j].opcode == Opcode.INVOKE_STATIC &&
                            code[j].igMethodRef()?.let { it.definingClass == tracerCls && it.returnType == "V" } == true &&
                            code.getOrNull(j + 1)?.opcode == Opcode.RETURN_VOID
                    }
                    val lastClose = closes.lastOrNull()
                    if (lastClose != null && lastClose > superIdx + 1 &&
                        code[lastClose - 1].opcode in setOf(Opcode.CONST, Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST_HIGH16)
                    ) {
                        val setAtPrev = code[lastClose - 1].igWrittenRegs().toSet()
                        val closeArgs = code[lastClose].igArgRegs()
                        val safeArgs = closeArgs.all { arg -> arg in setAtPrev || arg in writtenBeforeSuper }
                        if (safeArgs) lastClose - 1 else null
                    } else null
                } else null

                if (traceCloseIdx != null) {
                    m.addInstructionsWithLabels(
                        superIdx + 1,
                        """
                            invoke-static/range { $rangeArgs }, $helperCall
                            move-result v$freeReg
                            if-nez v$freeReg, :ig_iab_handled
                        """.trimIndent(),
                        ExternalLabel("ig_iab_handled", m.getInstruction(traceCloseIdx)),
                    )
                } else {
                    m.addInstructionsWithLabels(
                        superIdx + 1,
                        """
                            invoke-static/range { $rangeArgs }, $helperCall
                            move-result v$freeReg
                            if-eqz v$freeReg, :ig_iab_keep
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ig_iab_keep", m.getInstruction(superIdx + 1)),
                    )
                }
            }
            hookIabMethod(
                "onCreate",
                "Landroid/os/Bundle;",
                "$PRIVACY_DM_CLASS->redirectInAppBrowserOnCreate(Landroid/app/Activity;)Z",
                "p0 .. p0",
            )
            hookIabMethod(
                "onNewIntent",
                "Landroid/content/Intent;",
                "$PRIVACY_DM_CLASS->redirectInAppBrowser(Landroid/app/Activity;Landroid/content/Intent;)Z",
                "p0 .. p1",
            )
        }

        // 2) Also unwrap redirectors on direct startActivity(Intent) calls across app DEX (including Redex classes)
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type == iabDesc) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ins.igMethodRef()?.toString() in START_ACTIVITY_TARGETS
                } == true
            }
            if (!hits) return@classDefForEach
            mutableClassDefBy(cls).methods.forEach { m ->
                val code = m.implementation?.instructions?.toList() ?: return@forEach
                code.forEachIndexed { idx, ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@forEachIndexed
                    if (ins.igMethodRef()?.toString() !in START_ACTIVITY_TARGETS) return@forEachIndexed
                    val isRange = ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE
                    m.replaceInstruction(
                        idx,
                        "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $PRIVACY_DM_CLASS->startActivityChecked(Landroid/content/Context;Landroid/content/Intent;)V",
                    )
                }
            }
        }
    }
}

// ── 27. PIN App Lock & Recents Privacy Shield ────────────────────────────────

private val biometricPermissionResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val perms = root.getElementsByTagName("uses-permission")
            val hasBio = (0 until perms.length).any { i ->
                (perms.item(i) as? org.w3c.dom.Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!hasBio) {
                root.appendChild(manifest.igEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC"))
            }
        }
    }
}

// ── 28. Per-App HTTP / SOCKS5 Proxy Router ───────────────────────────────────

// ── 29. Confirm Before Following (+ Skip Redundant Review Sheet) ─────────────

// ── 30. Do Not Save Recent Searches ──────────────────────────────────────────

// ── 31. Keep Photo Locations From Instagram (Wave 4) ─────────────────────────

private const val IG_MEDIA_LOC_FAILED = "Could not extract media location."
private const val IG_GPS_LATITUDE = "GPSLatitude"
private const val IG_REQUIRE_ORIGINAL = "Landroid/provider/MediaStore;->setRequireOriginal(Landroid/net/Uri;)Landroid/net/Uri;"

@Suppress("unused")
val hideGalleryLocationsPatch = bytecodePatch(
    name = "Keep photo locations from Instagram",
    description = "Prevents Instagram from reading GPS coordinates from gallery photos and videos across all MediaStore.setRequireOriginal callers, gallery items, and EXIF GPS tag readers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_GALLERY_LOCATIONS)

        fun toMutable(stock: Method): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod {
            val sig = stock.parameterTypes.map(Any::toString)
            return mutableClassDefBy(stock.definingClass).methods.single {
                it.name == stock.name && it.returnType == stock.returnType && it.parameterTypes.map(Any::toString) == sig
            }
        }

        // Route 1: APK-wide 1-for-1 bridge replacing ALL MediaStore.setRequireOriginal(Uri) calls (zero IF_EQZ hazard!)
        val origOwners = linkedSetOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == IG_REQUIRE_ORIGINAL
                } == true
            }
            if (hits) origOwners += cls.type
        }
        var rewrittenOrigCalls = 0
        for (ownerType in origOwners) {
            val mutCls = mutableClassDefBy(ownerType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                code.forEachIndexed { idx, ins ->
                    if ((ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == IG_REQUIRE_ORIGINAL
                    ) {
                        val isRange = ins.opcode == Opcode.INVOKE_STATIC_RANGE
                        m.replaceInstruction(
                            idx,
                            "invoke-static${if (isRange) "/range" else ""} { ${ins.igRegisterList()} }, $PRIVACY_DM_CLASS->filterMediaStoreRequireOriginal(Landroid/net/Uri;)Landroid/net/Uri;",
                        )
                        rewrittenOrigCalls++
                    }
                }
            }
        }
        if (rewrittenOrigCalls == 0) {
            throw PatchException("Keep photo locations: No MediaStore.setRequireOriginal(Uri) call sites matched in APK.")
        }

        // Route 2: Gallery item location reader ("Could not extract media location.", instance (ContentResolver)[D)
        val itemCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "[D" &&
                    m.parameterTypes.map(Any::toString) == listOf("Landroid/content/ContentResolver;") &&
                    m.igLoadsString(IG_MEDIA_LOC_FAILED)
                ) {
                    itemCandidates += m
                }
            }
        }
        val galleryItem = toMutable(
            itemCandidates.singleOrNull()
                ?: throw PatchException("Keep photo locations: Expected 1 gallery item location reader, found ${itemCandidates.size}."),
        )
        if (galleryItem.igLocalCount() < 1 || galleryItem.igBranchesToEntry()) {
            throw PatchException("Keep photo locations: Gallery item reader unsafe for entry guard.")
        }
        galleryItem.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PRIVACY_DM_CLASS->shouldHideGalleryItemLocation()Z
                move-result v0
                if-eqz v0, :ig_orig_gallery_loc
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("ig_orig_gallery_loc", galleryItem.getInstruction(0)),
        )

        // Route 3: Static EXIF GPS tag reader ("GPSLatitude", static (L...)[D)
        val exifCandidates = mutableListOf<Method>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "[D" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString().startsWith("L") &&
                    m.igLoadsString(IG_GPS_LATITUDE)
                ) {
                    exifCandidates += m
                }
            }
        }
        val exifReader = toMutable(
            exifCandidates.singleOrNull()
                ?: throw PatchException("Keep photo locations: Expected 1 static EXIF GPS reader, found ${exifCandidates.size}."),
        )
        if (exifReader.igLocalCount() < 1 || exifReader.igBranchesToEntry()) {
            throw PatchException("Keep photo locations: EXIF GPS reader unsafe for entry guard.")
        }
        exifReader.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $PRIVACY_DM_CLASS->shouldHideExifLocation()Z
                move-result v0
                if-eqz v0, :ig_orig_exif_loc
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
            ExternalLabel("ig_orig_exif_loc", exifReader.getInstruction(0)),
        )
    }
}

// ── 32. Do Not Report Blend Visits (Wave 4) ──────────────────────────────────

private const val IG_BLEND_MEDIAS = "clips/get_blend_medias/"
private const val IG_BLEND_LAST_VISIT = "UpdateBlendLastVisitedTime"

