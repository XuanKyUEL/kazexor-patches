/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosSystemAndCoexistPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Coexistence, MicroG-RE, Account Persistence & System patches

package app.zaxor.patches.photos.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.GuardOutcome
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.GOOGLE_PHOTOS_LEGACY_SHA1
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.PACKAGE_NAME
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.PhotosPatchKernel.MicroGRouteTable
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.currentPhotosState
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsIntLiteral
import app.zaxor.patches.photos.shared.photosEl
import app.zaxor.patches.photos.shared.photosFieldRef
import app.zaxor.patches.photos.shared.photosHasString
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import app.zaxor.patches.photos.shared.photosStringRef
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val DEFAULT_CLONE_PKG = "com.google.android.apps.photos.x0r"
private const val DEFAULT_APP_LABEL = "Photos X0R"
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun Document.allElements(tag: String): List<Element> {
    val nl = getElementsByTagName(tag)
    return (0 until nl.length).mapNotNull { nl.item(it) as? Element }
}

private fun relocateIdentifier(name: String, newPkg: String): String = when {
    name == PACKAGE_NAME -> newPkg
    name.startsWith("$PACKAGE_NAME.") -> newPkg + name.substring(PACKAGE_NAME.length)
    name.startsWith("com.google.android.") -> "$newPkg." + name.removePrefix("com.google.android.")
    else -> "$newPkg.$name"
}

// ---------------------------------------------------------------------------
// 1. Floating X0R Quick-Access Pill
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFloatingSettingsPillPatch = patch(
    name = "Floating X0R quick-access pill",
    description = "Shows a draggable frosted 'X0R' quick-access pill inside Google Photos with persisted coordinates (zero overlay permission).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_SETTINGS_PILL)
    }
}

// ---------------------------------------------------------------------------
// 2. Fix Selected Account Persistence
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosFixSelectedAccountPatch = patch(
    name = "Fix selected account persistence",
    description = "Prevents Google Photos from clearing the selected Google account after cold start when running under MicroG-RE (live toggleable in Photos X0R).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FIX_SELECTED_ACCOUNT)

        // 2a. Guard AccountValidityMonitor CheckAccountTask dispatch
        var monitorHooked = false
        classDefForEach { cls ->
            if (monitorHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("AccountValidityMonitor") ||
                !cls.photosHasString("com.google.android.apps.photos.login.AccountValidityMonitor.CheckAccountTask")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "V" || m.parameterTypes.isNotEmpty()) continue
                val insns = m.implementation?.instructions ?: continue
                val hasIntField = insns.any { it.photosFieldRef()?.type == "I" }
                val refsCheckTask = insns.any { insn ->
                    val s = insn.photosStringRef()
                    val r = insn.photosMethodRef()
                    (s != null && s.contains("CheckAccountTask")) ||
                        (r != null && r.definingClass.contains("CheckAccountTask"))
                }
                val invokesVoidSingleObj = insns.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.size == 1 && r.parameterTypes[0].startsWith("L")
                }
                if (hasIntField && invokesVoidSingleObj && refsCheckTask) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "V"
                    }
                    if (PhotosPatchKernel.prependFeatureGuard(
                            mut,
                            "shouldFixSelectedAccount",
                            GuardOutcome.RETURN_VOID,
                            "kazexor_photos_allow_acct_check",
                        )
                    ) {
                        monitorHooked = true
                        break
                    }
                }
            }
        }

        // 2b. Guard Frictionless eligibility fallback so MicroG status never clears the chosen account
        var frctHooked = false
        classDefForEach { cls ->
            if (frctHooked || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.photosHasString("checkPlayServices") || !cls.photosHasString("ProvideFrctAccountTask")) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (!AccessFlags.PUBLIC.isSet(m.accessFlags) || !AccessFlags.FINAL.isSet(m.accessFlags)) continue
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
                if (!m.photosContainsIntLiteral(-1)) continue
                val insns = m.implementation?.instructions ?: continue
                val clearsIntAccount = insns.any { insn ->
                    val r = insn.photosMethodRef()
                    r != null && r.returnType == "V" && r.parameterTypes.map(CharSequence::toString) == listOf("I")
                }
                if (clearsIntAccount) {
                    val mut = mutableClassDefBy(cls.type).methods.single {
                        it.name == m.name && it.parameterTypes.isEmpty() && it.returnType == "Z"
                    }
                    if (PhotosPatchKernel.prependFeatureGuard(
                            mut,
                            "shouldFixSelectedAccount",
                            GuardOutcome.RETURN_TRUE,
                            "kazexor_photos_stock_frct",
                        )
                    ) {
                        frctHooked = true
                        break
                    }
                }
            }
        }

        if (!monitorHooked && !frctHooked) {
            throw PatchException("Photos: AccountValidityMonitor and FrictionlessEligibility hooks not found.")
        }
    }
}

// ---------------------------------------------------------------------------
// 3. GmsCore / MicroG-RE Support
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosGmsCoreSupportPatch = patch(
    name = "GmsCore / MicroG-RE support",
    description = "Routes Google Play Services bindings, permissions, push actions, and signature checks through MicroG-RE (app.revanced.android.gms) for non-root installs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch, photosFixSelectedAccountPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.GMSCORE_SUPPORT)

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val app = manifest.allElements("application").single()

            for (el in manifest.allElements("*")) {
                val attrs = when (el.tagName) {
                    "permission", "uses-permission" -> listOf("android:name")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attr in attrs) {
                    val routed = MicroGRouteTable.PERMISSION_MAP[el.getAttribute(attr)] ?: continue
                    el.setAttribute(attr, routed)
                }
            }
            for (act in manifest.allElements("action")) {
                val routed = MicroGRouteTable.ACTION_MAP[act.getAttribute("android:name")] ?: continue
                act.setAttribute("android:name", routed)
            }

            val queries = manifest.allElements("queries").firstOrNull { it.parentNode == root }
                ?: manifest.createElement("queries").also { root.insertBefore(it, root.firstChild) }
            queries.appendChild(manifest.photosEl("package", "android:name" to MicroGRouteTable.GMS_PACKAGE))
            queries.appendChild(manifest.photosEl("package", "android:name" to MicroGRouteTable.MORPHE_GMS_PACKAGE))

            fun upsertMeta(key: String, value: String) {
                val existing = manifest.allElements("meta-data").firstOrNull { it.getAttribute("android:name") == key }
                if (existing != null) {
                    existing.setAttribute("android:value", value)
                } else {
                    app.appendChild(manifest.photosEl("meta-data", "android:name" to key, "android:value" to value))
                }
            }
            upsertMeta("${MicroGRouteTable.GMS_PACKAGE}.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
            upsertMeta("${MicroGRouteTable.GMS_PACKAGE}.SPOOFED_PACKAGE_SIGNATURE", GOOGLE_PHOTOS_LEGACY_SHA1)
            upsertMeta("${MicroGRouteTable.VENDOR_NAMESPACE}.MICROG_PACKAGE_NAME", MicroGRouteTable.GMS_PACKAGE)
            upsertMeta("${MicroGRouteTable.GMS_PACKAGE}.MICROG_PACKAGE_NAME", MicroGRouteTable.GMS_PACKAGE)
        }

        val index = photosMethodsUsing(setOf("Unable to obtain package certificate history.", "com.google.android.gms.version"))
        val sigVerifier = index["Unable to obtain package certificate history."]?.singleOrNull()
        if (sigVerifier != null && sigVerifier.method.returnType == "Z" &&
            sigVerifier.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageInfo;", "Z")
        ) {
            val mut = photosMutable(sigVerifier)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x1\nreturn v0")
            }
        }
        val gmsAvail = index["com.google.android.gms.version"].orEmpty().singleOrNull {
            it.method.returnType == "I" &&
                it.method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I")
        }
        if (gmsAvail != null) {
            val mut = photosMutable(gmsAvail)
            if (mut.photosLocalRegisterCount() >= 1) {
                mut.addInstructionsWithLabels(0, "const/4 v0, 0x0\nreturn v0")
            }
        }
    }

    finalize {
        val rewritten = PhotosPatchKernel.rewriteDexStringLiterals(MicroGRouteTable::mapDexString)
        if (rewritten < 30) {
            throw PatchException("Photos: MicroG-RE DEX router rewrote only $rewritten literals (expected >= 30).")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Install beside stock Google Photos (Side-by-Side Clone, Opt-In)
// ---------------------------------------------------------------------------
private val photosClonePackageOption = stringOption(
    key = "clonePackageName",
    default = DEFAULT_CLONE_PKG,
    title = "Clone package name",
    description = "Target Android package name for side-by-side install alongside preinstalled stock Google Photos.",
    required = true,
) { it != null && it != PACKAGE_NAME && PKG_REGEX.matches(it) }

@Suppress("unused")
val photosChangePackageNamePatch = patch(
    name = "Install beside stock Photos (Clone)",
    description = "Renames package name, all provider authorities (including Samsung media-sync and Locked Folder), permissions, task affinities, and internal DEX literals so Photos X0R installs side-by-side with system Google Photos.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosClonePackageOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CHANGE_PACKAGE_NAME)
        val runState = currentPhotosState()
        val targetPkg = (photosClonePackageOption.value ?: DEFAULT_CLONE_PKG).trim()
        if (targetPkg == PACKAGE_NAME || !PKG_REGEX.matches(targetPkg)) {
            throw PatchException("Photos: Invalid clone package name '$targetPkg'.")
        }
        runState.cloneTargetPkg = targetPkg
        val renamedMap = runState.cloneRenamedMap
        renamedMap.clear()
        renamedMap[PACKAGE_NAME] = targetPkg

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            root.setAttribute("package", targetPkg)

            val declaredPerms = (manifest.allElements("permission") +
                manifest.allElements("permission-group") +
                manifest.allElements("permission-tree")).mapNotNull { el ->
                el.getAttribute("android:name").takeIf { it.isNotEmpty() }
            }.toSet()
            for (p in declaredPerms) {
                renamedMap[p] = relocateIdentifier(p, targetPkg)
            }

            val compTags = setOf("application", "activity", "activity-alias", "service", "receiver", "provider")
            for (el in manifest.allElements("*")) {
                val attrs = when (el.tagName) {
                    "permission", "permission-group", "permission-tree", "uses-permission", "uses-permission-sdk-23" ->
                        listOf("android:name", "android:permissionGroup")
                    else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                }
                for (attr in attrs) {
                    val mapped = renamedMap[el.getAttribute(attr)] ?: continue
                    el.setAttribute(attr, mapped)
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity.startsWith("com.google.android.")) {
                    el.setAttribute("android:taskAffinity", relocateIdentifier(affinity, targetPkg))
                }
                val cname = el.getAttribute("android:name")
                if (el.tagName in compTags && cname.isNotEmpty()) {
                    if (cname.startsWith(".")) {
                        el.setAttribute("android:name", "$PACKAGE_NAME$cname")
                    } else if (!cname.contains('.')) {
                        el.setAttribute("android:name", "$PACKAGE_NAME.$cname")
                    }
                }
                val targetAct = el.getAttribute("android:targetActivity")
                if (targetAct.isNotEmpty()) {
                    if (targetAct.startsWith(".")) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME$targetAct")
                    } else if (!targetAct.contains('.')) {
                        el.setAttribute("android:targetActivity", "$PACKAGE_NAME.$targetAct")
                    }
                }
            }

            val application = manifest.allElements("application").single()
            for (provider in manifest.allElements("provider").filter { it.parentNode == application }) {
                val rawAuths = provider.getAttribute("android:authorities")
                if (rawAuths.isEmpty()) continue
                val updated = rawAuths.split(';').map { raw ->
                    val auth = raw.trim()
                    if (auth.isEmpty() || auth.startsWith("@")) {
                        auth
                    } else {
                        val moved = relocateIdentifier(auth, targetPkg)
                        renamedMap[auth] = moved
                        moved
                    }
                }
                provider.setAttribute("android:authorities", updated.joinToString(";"))
            }
        }
    }

    finalize {
        val runState = currentPhotosState()
        val renamedMap = runState.cloneRenamedMap
        val targetPkg = runState.cloneTargetPkg
        PhotosPatchKernel.rewriteDexStringLiterals { value ->
            renamedMap[value]?.let { return@rewriteDexStringLiterals it }
            if (value.startsWith("content://")) {
                val rest = value.removePrefix("content://")
                val auth = rest.substringBefore('/')
                renamedMap[auth]?.let { moved ->
                    return@rewriteDexStringLiterals "content://$moved" + rest.substring(auth.length)
                }
                if (auth == PACKAGE_NAME || auth.startsWith("$PACKAGE_NAME.")) {
                    return@rewriteDexStringLiterals "content://" + relocateIdentifier(auth, targetPkg) + rest.substring(auth.length)
                }
            }
            null
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Custom App Name & Branding Style (Opt-In)
// ---------------------------------------------------------------------------
private val photosAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    title = "Custom application label",
    description = "Display name shown on the launcher and Android Recents.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

private val photosBrandingStyleOption = stringOption(
    key = "brandingStyle",
    default = "stock",
    values = mapOf(
        "Stock Pinwheel" to "stock",
        "Violet Pinwheel" to "violet",
        "Teal Pinwheel" to "teal",
        "Indigo Pinwheel" to "indigo",
        "Slate Pinwheel" to "slate",
        "Hand-Drawn Style" to "hand_drawn",
    ),
    title = "Custom branding style",
    description = "Optional custom branding style (violet / teal / indigo / slate pinwheel, hand-drawn style).",
    required = true,
) { it in setOf("stock", "violet", "teal", "indigo", "slate", "hand_drawn") }

@Suppress("unused")
val photosCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Customizes Google Photos' launcher display label (default: Photos X0R) and optional branding style (violet / teal / indigo / slate / hand-drawn).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosAppNameOption()
    photosBrandingStyleOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CUSTOM_APP_NAME)
        applyPhotosDefault("photos_branding_style", photosBrandingStyleOption.value ?: "stock")
        val label = (photosAppNameOption.value ?: DEFAULT_APP_LABEL).trim()
        val stockLabels = setOf("@string/photos_launchericon_label", "@string/photos_theme_google_photos")
        document("AndroidManifest.xml").use { manifest ->
            for (el in manifest.allElements("*")) {
                if (el.getAttribute("android:label") in stockLabels) {
                    el.setAttribute("android:label", label)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Disable Play Store Auto-Updates (Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisablePlayAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Suppresses Google Play in-app update checks and version upgrade nags on patched Photos X0R builds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }
    }
}

// ---------------------------------------------------------------------------
// 7. CrashGuard & Redacted Diagnostic Logs
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCrashHandlerLogsPatch = patch(
    name = "CrashGuard & redacted logs",
    description = "Installs CrashGuard Safe Mode and PII-redacted diagnostic logging (automatically stripping OAuth tokens, emails, and cookies) inside Photos X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CRASH_HANDLER_LOGS)
    }
}

// ---------------------------------------------------------------------------
// 8. Google Photos Toolkit
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosToolkitPatch = patch(
    name = "Google Photos toolkit",
    description = "Enables the Native Media Toolkit, local WebView Toolkit bridge, and resumable Batch Export Queue inside Photos X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_TOOLKIT)
    }
}

// ---------------------------------------------------------------------------
// 9. Phenotype Flag Manager
// ---------------------------------------------------------------------------
private val photosPhenotypePresetOption = stringOption(
    key = "phenotypePreset",
    default = "none",
    values = mapOf(
        "None (Manual)" to "none",
        "Ultra Pixel (HDR & RAW)" to "ultra_pixel",
        "Modern UI (Floating Bar & Carousel)" to "modern_ui",
        "Pro Editor (Tone & Depth)" to "editor",
    ),
    title = "Initial Phenotype preset",
    description = "Curated feature flag preset applied automatically on startup (also switchable live in Photos X0R).",
    required = true,
) { it in setOf("none", "ultra_pixel", "modern_ui", "editor") }

@Suppress("unused")
val photosPhenotypeFlagManagerPatch = patch(
    name = "Phenotype flag manager",
    description = "Enables the in-app Phenotype Flag Manager, curated feature flag presets (Ultra Pixel, Modern UI, Editor), and automatic curated flag overrides on startup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosPhenotypePresetOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHENOTYPE_FLAG_MANAGER)
        applyPhotosDefault("photos_phenotype_preset", photosPhenotypePresetOption.value ?: "none")

        val flagAnchors = photosMethodsUsing(setOf("PhenotypeFlag"))
        val boolGetters = flagAnchors["PhenotypeFlag"].orEmpty()
            .filter {
                it.method.returnType == "Z" &&
                    it.method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
            }
            .distinctBy { it.type to it.method.name }
        for (hit in boolGetters.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val isStatic = AccessFlags.STATIC.isSet(mut.accessFlags)
            val keyReg = if (isStatic) "p0" else "p1"
            val defReg = if (isStatic) "p1" else "p2"
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static { $keyReg, $defReg }, $HOOKS_CLASS->filterPhenotypeBool(Ljava/lang/String;Z)Z
                    move-result $defReg
                """.trimIndent(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 10. Clean-Room Generation-Isolated Pixel Device Profile Engine
// ---------------------------------------------------------------------------
private val photosDeviceProfileOption = stringOption(
    key = "deviceProfile",
    default = "auto",
    values = mapOf(
        "Auto — Pixel XL 4K Unlimited Original (Recommended)" to "auto",
        "Pixel XL (4K Unlimited Original Quality)" to "pixel_xl",
        "Pixel 5 (Unlimited Storage Saver)" to "pixel_5",
        "Pixel 9 Pro XL (Modern Pixel Editor & AI)" to "pixel_9_pro_xl",
        "Stock (Real Device — Passthrough)" to "stock",
    ),
    title = "Initial Pixel device profile",
    description = "Auto-locks to generation-isolated Pixel XL 4K Unlimited Original Quality by default (switchable in Photos X0R).",
    required = true,
) { it in setOf("auto", "pixel_xl", "pixel_5", "pixel_9_pro_xl", "stock") }

private val PACKAGE_MANAGER_CAPABILITY_REDIRECTS = listOf(
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "hasSystemFeature",
        parameterTypes = listOf("Ljava/lang/String;"),
        returnType = "Z",
        staticBridge = "$HOOKS_CLASS->evaluateSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;)Z",
    ),
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "hasSystemFeature",
        parameterTypes = listOf("Ljava/lang/String;", "I"),
        returnType = "Z",
        staticBridge = "$HOOKS_CLASS->evaluateSystemFeature(Landroid/content/pm/PackageManager;Ljava/lang/String;I)Z",
    ),
    PhotosPatchKernel.VirtualCallRedirect(
        superClass = "Landroid/content/pm/PackageManager;",
        methodName = "getSystemAvailableFeatures",
        parameterTypes = emptyList(),
        returnType = "[Landroid/content/pm/FeatureInfo;",
        staticBridge = "$HOOKS_CLASS->filterAvailableSystemFeatures(Landroid/content/pm/PackageManager;)[Landroid/content/pm/FeatureInfo;",
    ),
)

private val BUILD_IDENTITY_BRIDGES = mapOf(
    "MANUFACTURER" to "$HOOKS_CLASS->resolveDeviceManufacturer(Ljava/lang/String;)Ljava/lang/String;",
    "BRAND" to "$HOOKS_CLASS->resolveDeviceBrand(Ljava/lang/String;)Ljava/lang/String;",
    "MODEL" to "$HOOKS_CLASS->resolveDeviceModel(Ljava/lang/String;)Ljava/lang/String;",
    "DEVICE" to "$HOOKS_CLASS->resolveDeviceCodename(Ljava/lang/String;)Ljava/lang/String;",
    "PRODUCT" to "$HOOKS_CLASS->resolveDeviceProduct(Ljava/lang/String;)Ljava/lang/String;",
    "FINGERPRINT" to "$HOOKS_CLASS->resolveDeviceFingerprint(Ljava/lang/String;)Ljava/lang/String;",
    "ID" to "$HOOKS_CLASS->resolveDeviceBuildId(Ljava/lang/String;)Ljava/lang/String;",
    "TAGS" to "$HOOKS_CLASS->resolveDeviceBuildTags(Ljava/lang/String;)Ljava/lang/String;",
    "TYPE" to "$HOOKS_CLASS->resolveDeviceBuildType(Ljava/lang/String;)Ljava/lang/String;",
)

@Suppress("unused")
val photosDeviceProfileSpoofPatch = patch(
    name = "Spoof Pixel device profile",
    description = "Auto-locks to generation-isolated Pixel XL (4K Unlimited Original Quality) by default, with optional Pixel 5 (Unlimited Storage Saver) or Pixel 9 Pro XL emulation across android.os.Build and all 3 PackageManager APIs while suppressing conflicting newer Pixel flags.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosDeviceProfileOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DEVICE_PROFILE_SPOOF)
        applyPhotosDefault("photos_device_profile", photosDeviceProfileOption.value ?: "auto")

        PhotosPatchKernel.redirectVirtualCallsToStatic(PACKAGE_MANAGER_CAPABILITY_REDIRECTS)
        PhotosPatchKernel.wrapStaticStringFieldReads("Landroid/os/Build;", BUILD_IDENTITY_BRIDGES)
    }
}

// ---------------------------------------------------------------------------
// 11-13. Headphone Auto-Pause, Metered Backup Reminder & Thermal Governor
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHeadphoneAutopausePatch = patch(
    name = "Headphone disconnect auto-pause",
    description = "Listens for ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses video playback cleanly when headphones disconnect.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HEADPHONE_AUTOPAUSE)
    }
}

@Suppress("unused")
val photosMeteredBackupReminderPatch = patch(
    name = "Metered cellular backup reminder",
    description = "Detects active metered cellular connections on startup and surfaces a once-per-session reminder so large video backups never unexpectedly burn mobile data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.METERED_BACKUP_REMINDER)
    }
}

@Suppress("unused")
val photosThermalBatteryGovernorPatch = patch(
    name = "Thermal & low-battery refresh governor",
    description = "Automatically steps down 120Hz display negotiation to system default when thermal status reaches moderate+ (API 29+) or unplugged battery drops to 15%.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.THERMAL_BATTERY_GOVERNOR)
    }
}
