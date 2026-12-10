// patches/src/main/kotlin/app/zaxor/patches/instagram/dm/InstagramWaveTDmAndSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Wave T DM, Safety & System Compatibility patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.
// GPL-3.0 upstream architecture credits: SysAdminDoc/HushGram, crimera/piko.

package app.zaxor.patches.instagram.dm

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETUP
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_T_SUPERSET_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInboxSectionsFilterHooked
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.ensureWaveODirectThreadHooks
import app.zaxor.patches.instagram.shared.ensureWaveTUrlHandlerHook
import app.zaxor.patches.instagram.shared.igArgRegs
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FIREBASE_PLACEHOLDER_PKG = "com.google.example.invalidpackage"
private const val ACTION_BAR_VM_DESC =
    "Lcom/instagram/direct/fragment/thread/actionbar/viewmodel/DirectThreadActionBarViewModel;"
private const val CREATE_CALLING_BUTTONS_SIG =
    "createCallingButtons($ACTION_BAR_VM_DESC" + "Landroid/content/Context;)Ljava/util/List;"
private const val PENDING_INTENT_GET_BROADCAST =
    "Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"
private const val SHORTCUT_MGR_MAX =
    "Landroid/content/pm/ShortcutManager;->getMaxShortcutCountPerActivity()I"
private const val SHORTCUT_MGR_GET_DYN =
    "Landroid/content/pm/ShortcutManager;->getDynamicShortcuts()Ljava/util/List;"
private const val SHORTCUT_MGR_ADD_DYN =
    "Landroid/content/pm/ShortcutManager;->addDynamicShortcuts(Ljava/util/List;)Z"

// ── 1. Run Without Google Play Services (Firebase PendingIntent Fix) ─────────

@Suppress("unused")
val runWithoutPlayServicesPatch = bytecodePatch(
    name = "Run without Google Play Services",
    description = "Marks Firebase token PendingIntents immutable so Instagram stays stable after login on Android 12+ devices without Google Play Services or with microG (HushGram GPL-3.0). [Toggle in Settings: Restart]",
    default = true,
) {
    category(CATEGORY_SETUP)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        classDefForEach { cd ->
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
                if (m.returnType != "Landroid/os/Bundle;" || m.parameterTypes.size != 2) continue
                if (m.parameterTypes.first().toString() != "Landroid/os/Bundle;") continue
                if (!m.igLoadsString(FIREBASE_PLACEHOLDER_PKG)) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                val callIndices = code.indices.filter { idx ->
                    val ins = code[idx]
                    (ins.opcode == Opcode.INVOKE_STATIC || ins.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ins.igMethodRef()?.toString() == PENDING_INTENT_GET_BROADCAST
                }
                if (callIndices.size != 1) continue
                val callIdx = callIndices.single()
                val ins = code[callIdx]
                val replacement = when (ins) {
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${ins.startRegister} .. v${ins.startRegister + ins.registerCount - 1} }, " +
                            "$WAVE_T_SUPERSET_CLASS->getImmutableFirebaseBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"
                    is FiveRegisterInstruction -> if (ins.registerCount == 4) {
                        "invoke-static { v${ins.registerC}, v${ins.registerD}, v${ins.registerE}, v${ins.registerF} }, " +
                            "$WAVE_T_SUPERSET_CLASS->getImmutableFirebaseBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"
                    } else null
                    else -> null
                } ?: continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                mut.replaceInstruction(callIdx, replacement)
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.RUN_WITHOUT_PLAY_SERVICES)
    }
}

// ── 2. Direct Share Shortcut Limit Guard (Piko GPL-3.0) ──────────────────────

// ── 3. Hide DM Audio & Video Call Buttons (Piko GPL-3.0) ─────────────────────

// ── 4. Save Deleted & Unsent DM Messages (Piko GPL-3.0) ──────────────────────

@Suppress("unused")
val saveDeletedDmMessagesPatch = bytecodePatch(
    name = "Save deleted and unsent DM messages",
    description = "Locally archives received Direct Messages on your device so unsent messages stay readable in your X0R Hub with one-tap wipe (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        ensureTigonNetworkBlockedHook()
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_DELETED_DM_MESSAGES)
    }
}

// ── 5. Hide Hidden Requests (Spam) Row (Piko GPL-3.0) ────────────────────────

// ── 6. Hidden Chats Private Vault (Piko GPL-3.0) ─────────────────────────────

// ── 7. Swipe Through Chat Photos & Shared Posts (HushGram GPL-3.0) ───────────

// ── 8. Preserve Unknown Friendship Badge State (Piko GPL-3.0) ────────────────

// ── 9. Flatten DM Chat Theme to AMOLED Dark ──────────────────────────────────

// ── 10. Sanitize Incoming Share & Deep-Link Intents ──────────────────────────

