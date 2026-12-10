// patches/src/main/kotlin/app/zaxor/patches/facebook/privacy/FacebookPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 3 Verified Zero-Stub Privacy & Anti-Tracking patches for Facebook X0R

package app.zaxor.patches.facebook.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.ATTRIBUTION_PROVIDER_DESC
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_PRIVACY
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.LIVE_SHARE_DIALOG_MODEL_DESC
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookBrowserLiteHooked
import app.zaxor.patches.facebook.shared.fbLocalRegisterCount
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.isClassDefFromZaxor
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import app.zaxor.patches.facebook.shared.methodContainsString
import app.zaxor.patches.facebook.shared.neuterFacebookClassVoidMethods
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val AD_TELEMETRY_CLASSES = listOf(
    "Lcom/facebook/ads/screenshot/AdsScreenshotController;",
    "Lcom/facebook/feed/platformads/AppInstallTrackerScheduler;",
    "Lcom/facebook/feed/platformads/AppInstallService;",
    "Lcom/facebook/attribution/LatStatusJob;",
    "Lcom/facebook/privacysandbox/PrivacySandboxCapabilitiesChecker;",
    "Lcom/facebook/privacysandbox/protectedaudience/TestPACustomAudienceAppJob;",
)

private val AD_ID_SENDER_MARKERS = listOf(
    "ReportAdvertiserIDMutation",
    "app_new_install",
    "https://www.facebook.com/privacy_sandbox/mobile/register/source?tracking_data=",
)

private val PROVIDER_QUERY_PARAMS = listOf(
    "Landroid/net/Uri;",
    "[Ljava/lang/String;",
    "Ljava/lang/String;",
    "[Ljava/lang/String;",
    "Ljava/lang/String;",
)

// 1. Block ad telemetry & Advertising ID
@Suppress("unused")
val facebookBlockAdTelemetryPatch = patch(
    name = "Block ad telemetry & Advertising ID",
    description = "Stops AdsScreenshotController, AppInstallTracker, LatStatusJob, PrivacySandbox jobs, ad-ID mutation senders, and returns a null row from AttributionIdProvider.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        var neutered = 0
        for (desc in AD_TELEMETRY_CLASSES) {
            neutered += neuterFacebookClassVoidMethods(desc, "blockAdTelemetry")
        }
        if (neutered == 0) {
            throw PatchException("Facebook Block Ad Telemetry: None of the verified ad telemetry classes matched.")
        }

        // Neuter single-match Advertising ID void senders
        for (marker in AD_ID_SENDER_MARKERS) {
            val matches = mutableListOf<Method>()
            classDefForEach { cd ->
                if (isClassDefFromZaxor(cd)) return@classDefForEach
                for (m in cd.methods) {
                    if (m.returnType == "V" && m.implementation != null && methodContainsString(m, marker)) {
                        matches += m
                    }
                }
            }
            val single = matches.singleOrNull() ?: continue
            val mut = findMutableFbMethod(single)
            if (mut.fbLocalRegisterCount() >= 1) {
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $HOOKS_CLASS->blockAdTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_orig_adid
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_orig_adid", first),
                )
            }
        }

        // Return a clean single row of nulls from AttributionIdProvider$Impl.query when active
        classDefByOrNull(ATTRIBUTION_PROVIDER_DESC)?.let { cd ->
            val q = cd.methods.singleOrNull {
                it.returnType == "Landroid/database/Cursor;" &&
                    it.parameterTypes.map { p -> p.toString() } == PROVIDER_QUERY_PARAMS &&
                    it.implementation != null
            }
            if (q != null && q.fbLocalRegisterCount() >= 3) {
                val mut = findMutableFbMethod(q)
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $HOOKS_CLASS->blockAdTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_orig_attr_query
                        const-string v0, "aid"
                        const-string v1, "androidid"
                        const-string v2, "limit_tracking"
                        filled-new-array { v0, v1, v2 }, [Ljava/lang/String;
                        move-result-object v0
                        new-instance v1, Landroid/database/MatrixCursor;
                        invoke-direct { v1, v0 }, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;)V
                        const/4 v0, 0x0
                        filled-new-array { v0, v0, v0 }, [Ljava/lang/Object;
                        move-result-object v0
                        invoke-virtual { v1, v0 }, Landroid/database/MatrixCursor;->addRow([Ljava/lang/Object;)V
                        return-object v1
                    """.trimIndent(),
                    ExternalLabel("zaxor_orig_attr_query", first),
                )
            }
        }

        markFacebookFeatureApplied(FacebookFeatureId.BLOCK_AD_TELEMETRY)
    }
}

// 2. Sanitize shared links (strip tracking)
@Suppress("unused")
val facebookSanitizeSharingLinksPatch = patch(
    name = "Sanitize shared links (strip tracking)",
    description = "Unwraps l.facebook.com redirects and strips mibextid, extid, sfnsn, fbclid, and utm_* tracking parameters from copied or shared links.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val sanitizeTargets = linkedSetOf<Method>()
        classDefForEach { cd ->
            if (isClassDefFromZaxor(cd)) return@classDefForEach
            for (m in cd.methods) {
                if (m.returnType != "Ljava/lang/String;" || m.implementation == null) continue
                val params = m.parameterTypes.map { it.toString() }
                val isExternalTracker = params.size == 6 &&
                    params[0] == "Lcom/facebook/auth/usersession/FbUserSession;" &&
                    params[5] == "Z" &&
                    methodContainsString(m, "ExternalShareTracker")
                val isSfnsnAppender = AccessFlags.STATIC.isSet(m.accessFlags) &&
                    params == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                    methodContainsString(m, "sfnsn")
                val isLiveShare = cd.type == LIVE_SHARE_DIALOG_MODEL_DESC &&
                    params.isEmpty() &&
                    methodContainsString(m, "sfnsn")
                if (isExternalTracker || isSfnsnAppender || isLiveShare) {
                    sanitizeTargets += m
                }
            }
        }

        var hookedReturns = 0
        for (stock in sanitizeTargets) {
            val mut = findMutableFbMethod(stock)
            hookedReturns += sanitizeStringReturns(mut)
        }
        if (hookedReturns == 0) {
            throw PatchException("Facebook Sanitize Sharing Links: No share URL builder methods matched.")
        }

        markFacebookFeatureApplied(FacebookFeatureId.SANITIZE_SHARING_LINKS)
    }
}

/**
 * Branch-target-safe return sanitizer: replaces `return-object vR` at `idx` with `invoke-static/range`
 * and re-emits `move-result-object` + `return-object` after it so any branch jumping to `idx` enters our hook!
 */
private fun sanitizeStringReturns(method: MutableMethod): Int {
    val insns = method.instructions.toList()
    val retSites = insns.withIndex().filter { (_, i) -> i.opcode == Opcode.RETURN_OBJECT }
    for ((idx, insn) in retSites.asReversed()) {
        val reg = (insn as OneRegisterInstruction).registerA
        method.replaceInstruction(
            idx,
            "invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->sanitizeSharedUrl(Ljava/lang/String;)Ljava/lang/String;",
        )
        method.addInstruction(idx + 1, "move-result-object v$reg")
        method.addInstruction(idx + 2, "return-object v$reg")
    }
    return retSites.size
}

// 3. Open web links in external browser (uses shared idempotent BrowserLite hook also used by Link Forensics)
@Suppress("unused")
val facebookOpenLinksExternallyPatch = patch(
    name = "Open web links in external browser",
    description = "Redirects external web links launched in BrowserLiteDIActivity & BrowserLiteActivity directly to Android's default browser with tracking removed.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookBrowserLiteHooked()
        markFacebookFeatureApplied(FacebookFeatureId.OPEN_LINKS_EXTERNALLY)
    }
}
