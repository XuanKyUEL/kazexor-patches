// patches/src/main/kotlin/app/zaxor/patches/instagram/tracking/InstagramTrackingAndSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / 5 Telemetry, Crash Diagnostics, Notification Grouping & UFI patches for Instagram X0R

package app.zaxor.patches.instagram.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.APPEARANCE_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.instagram.shared.InstagramConstants.MEDIA_CLASS_IG
import app.zaxor.patches.instagram.shared.InstagramConstants.NETWORK_FEED_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensurePandoBooleanHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.igAddInstructionsAtControlFlowLabel
import app.zaxor.patches.instagram.shared.igBranchesToEntry
import app.zaxor.patches.instagram.shared.igDisableComponents
import app.zaxor.patches.instagram.shared.igFieldRef
import app.zaxor.patches.instagram.shared.igIsTypedNonConstAt
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igMethodRef
import app.zaxor.patches.instagram.shared.igParamVReg
import app.zaxor.patches.instagram.shared.igReadRegs
import app.zaxor.patches.instagram.shared.igRegisterList
import app.zaxor.patches.instagram.shared.igReturnVoidIf
import app.zaxor.patches.instagram.shared.igStringRef
import app.zaxor.patches.instagram.shared.igStripPermissions
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

// ── 98. Block Analytics2, XAnalytics & AD_ID Trackers ────────────────────────

private val telemetryManifestPurgePatch = resourcePatch {
    execute {
        val blockedPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        val blockedComponents = setOf(
            "com.instagram.common.analytics.fdidlite.AsyncInstagramFDIDLiteProvider",
            "com.instagram.common.analytics.phoneid.AsyncInstagramPhoneIdProvider",
            "com.instagram.contentprovider.InstallReferrerProvider",
            "com.facebook.analytics2.fabric.onefabric.FFAlarmUploadJobService",
            "com.facebook.analytics2.logger.GooglePlayUploadService",
            "com.facebook.analytics2.logger.legacy.uploader.AlarmBasedUploadService",
            "com.facebook.analytics2.logger.legacy.uploader.Analytics2UploadService",
            "com.facebook.analytics2.logger.legacy.uploader.LollipopUploadService",
            "com.facebook.analytics2.logger.service.LollipopUploadSafeService",
            "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.google.android.gms.analytics.AnalyticsJobService",
            "com.google.android.gms.analytics.AnalyticsService",
            "com.meta.mfa.service.MfaCrossAppServiceImpl",
            "com.meta.trusteddevice.service.TrustedDeviceFoundationServiceImpl",
            "com.meta.wearable.acdc.sdk.service.ACDCRegistrationService",
            "com.facebook.analytics2.fabric.onefabric.OneFabricUploadAlarmReceiver",
            "com.facebook.analytics2.logger.legacy.uploader.HighPriUploadRetryReceiver",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
            "com.google.android.gms.analytics.AnalyticsReceiver",
            "com.instagram.analytics.uploadscheduler.AnalyticsUploadAlarmReceiver",
            "com.instagram.common.analytics.phoneid.InstagramPhoneIdRequestReceiver",
        )
        document("AndroidManifest.xml").use { doc ->
            doc.igStripPermissions(blockedPerms)
            doc.igDisableComponents(blockedComponents)
        }
    }
}

@Suppress("unused")
val blockTelemetryTrackersPatch = bytecodePatch(
    name = "Block Analytics2 and AD_ID trackers",
    description = "Strips 6 AD_ID/AdServices permissions, disables 22 analytics/FDID/PhoneId manifest components, blocks telemetry Tigon endpoints, and structurally hooks Analytics2 uploaders (zero hardcoded obfuscated method names). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch, telemetryManifestPurgePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BLOCK_TELEMETRY_TRACKERS)
        ensureTigonNetworkBlockedHook()

        // Structural Analytics2 uploader hook (zero hardcoded "I7X" or LX/* types!)
        val uploaderClasses = listOf(
            "Lcom/instagram/analytics/analytics2/IgAnalytics2TaskBasedUploader;",
            "Lcom/instagram/analytics/analytics2/IGAnalytics2SimpleUploader;",
            "Lcom/facebook/analytics2/logger/legacy/uploader/PrivacyControlledUploader;",
        )
        for (clsDesc in uploaderClasses) {
            val mutCls = mutableClassDefByOrNull(clsDesc) ?: continue
            val uploadMethod = mutCls.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<init>" &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes.all { it.toString().startsWith("L") } &&
                    m.igLocalCount() >= 1
            }
            uploadMethod?.igReturnVoidIf(NETWORK_FEED_CLASS, "shouldBlockTelemetryUpload")
        }
    }
}

// ── 99. Disable Lacrima, Dumper, Flipper & Oxygen Preloads ───────────────────

private val crashDiagnosticsManifestPatch = resourcePatch {
    execute {
        val bloatComponents = setOf(
            "com.facebook.analytics.appstatelogger.AppStateBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.LockScreenBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.SecureShutdownBootBroadcastReceiver",
            "com.facebook.errorreporting.lacrima.detector.broadcast.MemoryDumpBroadcastReceiver",
            "com.facebook.dumper.DumperUploadService",
            "com.facebook.flipper.android.diagnostics.FlipperDiagnosticActivity",
            "com.facebook.oxygen.preloads.sdk.firstparty.settings.TosAcceptedFlag",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppFlag",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppReceiver",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheService",
            "com.facebook.oxygen.preloads.sdk.firstparty.managedappcache.IsManagedAppCacheJobService",
            "com.instagram.leadads.activity.LeadAdsActivity",
        )
        document("AndroidManifest.xml").use { doc ->
            doc.igDisableComponents(bloatComponents)
        }
    }
}

// ── 100. Force Clean Notification Grouping (One UI & Android Fix) ────────────

private val COMPAT_NOTIF_BUILDERS = setOf(
    "Landroidx/core/app/NotificationCompat\$Builder;",
    "Landroid/support/v4/app/NotificationCompat\$Builder;",
)

private fun Instruction.invokeRegList(count: Int): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(count)
    is RegisterRangeInstruction -> (startRegister until startRegister + count).toList()
    else -> emptyList()
}

// ── 101. Reduce Background Wake-Ups ──────────────────────────────────────────

// ── 102. Hide Repost & Clutter Action Buttons (Pando LiveTreeJNI) ────────────

// ── 103. Disable In-App Haptic Feedback ──────────────────────────────────────

private val HAPTIC_TARGETS = mapOf(
    "Landroid/view/View;->performHapticFeedback(I)Z"
        to "$APPEARANCE_CLASS->performHapticBridge(Landroid/view/View;I)Z",
    "Landroid/view/View;->performHapticFeedback(II)Z"
        to "$APPEARANCE_CLASS->performHapticBridgeFlags(Landroid/view/View;II)Z",
    "Landroid/os/Vibrator;->vibrate(J)V"
        to "$APPEARANCE_CLASS->vibrateMillisBridge(Landroid/os/Vibrator;J)V",
    "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;)V"
        to "$APPEARANCE_CLASS->vibrateEffectBridge(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V",
    "Landroid/os/Vibrator;->vibrate(Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V"
        to "$APPEARANCE_CLASS->vibrateEffectAttrsBridge(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V",
)

// ── 104. Double-Back Press to Exit ───────────────────────────────────────────

// ── 105. Fix Push Notification Registration Crash (Android 12+, GPL-3.0 Jellyfinsta/Piko) ──

private const val IG_PENDING_INTENT_CLASS = "Landroid/app/PendingIntent;"
private const val IG_FLAG_IMMUTABLE = 0x04000000

private object IgNotificationTokenRegistrationFingerprint : Fingerprint(
    returnType = "Landroid/os/Bundle;",
    strings = listOf(
        "com.google.iid.TOKEN_REQUEST",
        "com.google.example.invalidpackage",
    ),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = IG_PENDING_INTENT_CLASS,
            name = "getBroadcast",
            parameters = listOf("Landroid/content/Context;", "I", "Landroid/content/Intent;", "I"),
            returnType = IG_PENDING_INTENT_CLASS,
        ),
    ),
)

@Suppress("unused")
val fixNotificationRegistrationCrashPatch = bytecodePatch(
    name = "Fix push notification registration crash",
    description = "Ensures PendingIntent.FLAG_IMMUTABLE is set on Google IID token registration broadcasts so patched Instagram does not crash on launch on Android 12+. Adapted from Jellyfinsta/Piko (GPL-3.0). [Build-time]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_TRACKING)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val match = IgNotificationTokenRegistrationFingerprint.matchOrNull() ?: return@execute
        val method = match.method
        val callMatch = match.instructionMatches.firstOrNull() ?: return@execute
        val callIndex = callMatch.index
        val ref = callMatch.methodReference ?: return@execute
        val registers = method.getInstruction(callIndex).registersUsed
        if (registers.size < 4 || registers.any { it >= 16 }) return@execute

        val alreadyImmutable = (callIndex - 1 downTo 0)
            .asSequence()
            .map { method.getInstruction(it) }
            .takeWhile { instr ->
                instr.opcode == Opcode.CONST ||
                    instr.opcode == Opcode.CONST_HIGH16 ||
                    instr.opcode == Opcode.CONST_16 ||
                    instr.opcode == Opcode.CONST_4 ||
                    instr.opcode == Opcode.NOP
            }.any { instr ->
                instr is OneRegisterInstruction &&
                    instr.registerA == registers[3] &&
                    instr is WideLiteralInstruction &&
                    (instr.wideLiteral.toInt() and IG_FLAG_IMMUTABLE) == IG_FLAG_IMMUTABLE
            }
        if (alreadyImmutable) {
            markInstagramFeatureApplied(InstagramFeatureId.FIX_NOTIFICATION_REGISTRATION_CRASH)
            return@execute
        }

        val flagsReg = try {
            method.getFreeRegisterProvider(
                index = callIndex,
                numberOfFreeRegistersNeeded = 1,
                *registers.toIntArray(),
            ).getFreeRegister()
        } catch (_: IllegalArgumentException) {
            return@execute
        }
        if (flagsReg >= 16) return@execute

        method.replaceInstruction(
            callIndex,
            "invoke-static {v${registers[0]}, v${registers[1]}, v${registers[2]}, v$flagsReg}, $ref",
        )
        method.igAddInstructionsAtControlFlowLabel(
            callIndex,
            """
                const v$flagsReg, 0x04000000
                or-int v$flagsReg, v${registers[3]}, v$flagsReg
            """.trimIndent(),
        )
        markInstagramFeatureApplied(InstagramFeatureId.FIX_NOTIFICATION_REGISTRATION_CRASH)
    }
}
