// patches/src/main/kotlin/app/zaxor/patches/gmail/settings/GmailSettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Core Aurora X0R Control Hub & Lifecycle integration for Gmail X0R

package app.zaxor.patches.gmail.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.gmail.shared.GmailConstants.CATEGORY_SETTINGS
import app.zaxor.patches.gmail.shared.GmailConstants.COMPATIBILITY_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.EXTENSION_MPE
import app.zaxor.patches.gmail.shared.GmailConstants.PACKAGE_GMAIL
import app.zaxor.patches.gmail.shared.GmailConstants.RUNTIME_CLASS
import app.zaxor.patches.gmail.shared.GmailConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.gmail.shared.gmailMethodsUsing
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import org.w3c.dom.Element

private const val GMAIL_APP_TRACE = "HubTikTokApplication"

@Suppress("unused")
val gmailSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R Control Hub (Global Offline Localization + RTL, 5-Mode Theme Studio, Support Center, Quick Profiles & CrashGuard) into Gmail via zaxor-gmail://settings, launcher shortcut, and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GMAIL)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_MPE)

    execute {
        var appClassDescriptor: String? = null
        val candidateLauncherDescs = mutableListOf<String>()

        // 1. Register GmailSettingsActivity (exported=false) & non-BROWSABLE zaxor-gmail://settings deep-link
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { PACKAGE_GMAIL }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Gmail: AndroidManifest.xml missing <application> element.")

            val rawAppName = appEl.getAttribute("android:name").trim()
            if (rawAppName.isNotEmpty()) {
                val fqcn = if (rawAppName.startsWith(".")) pkg + rawAppName else rawAppName
                appClassDescriptor = "L${fqcn.replace('.', '/')};"
            }

            attachVerifiedSettingsHubManifest(
                doc = manifest,
                scheme = "zaxor-gmail",
                settingsActivityClass = SETTINGS_ACTIVITY_NAME,
            )

            // Collect main conversation/launcher activities for onNewIntent hook
            val acts = appEl.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as? Element ?: continue
                val nm = act.getAttribute("android:name").trim()
                if (nm.endsWith("ConversationListActivityGmail") || nm.endsWith("MailActivityGmail")) {
                    val fqcn = if (nm.startsWith(".")) pkg + nm else nm
                    candidateLauncherDescs += "L${fqcn.replace('.', '/')};"
                }
            }
        }

        // 2. Hook Application.onCreate() via manifest android:name or HubTikTokApplication trace class
        val traceAppTypes = gmailMethodsUsing(setOf(GMAIL_APP_TRACE))[GMAIL_APP_TRACE]
            .orEmpty()
            .filter { it.method.name == "onCreate" && it.method.parameterTypes.isEmpty() }
            .map { it.type }

        val appTargets = buildList {
            appClassDescriptor?.let { add(it) }
            addAll(traceAppTypes)
            add("Lcom/google/android/gm/GmailApplication;")
        }.distinct()

        var hookedApp = false
        for (desc in appTargets) {
            val onCreate = mutableClassDefByOrNull(desc)?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onCreate != null) {
                onCreate.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V",
                )
                hookedApp = true
                break
            }
        }
        if (!hookedApp) {
            throw PatchException("Gmail: Could not locate Application.onCreate() among $appTargets.")
        }

        // 3. Hook onNewIntent(Intent) on Gmail launcher activities if overridden
        for (desc in candidateLauncherDescs.distinct()) {
            mutableClassDefByOrNull(desc)?.methods?.firstOrNull {
                it.name == "onNewIntent" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                    it.implementation != null
            }?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        // 4. Best-effort long-press entry on OneGoogle SelectedAccountDisc avatar
        mutableClassDefByOrNull("Lcom/google/android/libraries/onegoogle/accountmenu/SelectedAccountDisc;")?.methods
            ?.filter { it.name == "<init>" && it.implementation != null }
            ?.forEach { ctor ->
                val insns = ctor.implementation!!.instructions.toList()
                val retIdx = insns.indexOfLast { it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID }
                if (retIdx >= 0 && app.zaxor.patches.gmail.shared.isParamIntact(ctor, 0)) {
                    ctor.addInstruction(
                        retIdx,
                        "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->attachAvatarLongPress(Landroid/view/View;)V",
                    )
                }
            }

        // 5. Best-effort Gmail Settings Activity toolbar entry (HubPreferenceActivity on Gmail 2026+)
        val prefActivities = listOf(
            "Lcom/google/android/apps/gmail/featurelibraries/settingsv2/impl/activity/HubPreferenceActivity;",
            "Lcom/google/android/gm/preference/GmailPreferenceActivity;",
        )
        for (prefDesc in prefActivities) {
            val prefCls = mutableClassDefByOrNull(prefDesc) ?: continue
            prefCls.methods.firstOrNull {
                it.name == "onPrepareOptionsMenu" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/Menu;") &&
                    it.returnType == "Z" && it.implementation != null
            }?.addInstruction(
                0,
                "invoke-static/range { p1 .. p1 }, $RUNTIME_CLASS->onPrepareSettingsMenu(Landroid/view/Menu;)V",
            )
            prefCls.methods.firstOrNull {
                it.name == "onOptionsItemSelected" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MenuItem;") &&
                    it.returnType == "Z" && it.implementation != null
            }?.let { m ->
                if (m.implementation!!.registerCount >= 3) {
                    val orig = m.implementation!!.instructions.first()
                    app.morphe.patcher.extensions.InstructionExtensions.run {
                        m.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS->onSettingsMenuSelected(Landroid/app/Activity;Landroid/view/MenuItem;)Z
                                move-result v0
                                if-eqz v0, :zaxor_gmail_menu_orig
                                const/4 v0, 0x1
                                return v0
                            """.trimIndent(),
                            app.morphe.patcher.util.smali.ExternalLabel("zaxor_gmail_menu_orig", orig),
                        )
                    }
                }
            }
        }
    }
}
