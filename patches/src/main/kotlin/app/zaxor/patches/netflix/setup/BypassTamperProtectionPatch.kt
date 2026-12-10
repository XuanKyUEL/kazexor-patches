/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/setup/BypassTamperProtectionPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor native tamper-loader & Application bootstrap

package app.zaxor.patches.netflix.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETUP
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.setNetflixApplicationClass
import org.w3c.dom.Element
import java.util.WeakHashMap

private object NativePayloadAnchor

private const val TARGET_ABI = "arm64-v8a"
private const val NATIVE_SHIM_NAME = "libnfkill.so"
private const val BUNDLE_PROBE_LIB = "libsqlcipher.so"

private val resolvedAppDescriptors = WeakHashMap<Any, String>()

private fun storeManifestApplicationDescriptor(descriptor: String) {
    synchronized(resolvedAppDescriptors) {
        resolvedAppDescriptors[packageMetadata] = descriptor
    }
}

private fun requireManifestApplicationDescriptor(): String {
    val descriptor = synchronized(resolvedAppDescriptors) { resolvedAppDescriptors[packageMetadata] }
    if (descriptor.isNullOrEmpty()) {
        throw PatchException("Netflix Application class was not resolved from AndroidManifest.xml")
    }
    return descriptor
}

/**
 * Resource-stage bootstrapper: validates arm64-v8a APKM/APKS split presence, packages the prebuilt
 * 16 KB-aligned arm64-v8a native shim (attributed under GPL-3.0 in NOTICE & docs/PROVENANCE.md),
 * enables `android:extractNativeLibs`, and records the Application DEX descriptor per-session.
 */
private val stageNativeTamperPayloadPatch = resourcePatch {
    execute {
        val hasArm64Split = runCatching {
            resourceFile("lib/$TARGET_ABI/$BUNDLE_PROBE_LIB").exists()
        }.getOrDefault(false)
        if (!hasArm64Split) {
            throw PatchException(
                "Missing Netflix $TARGET_ABI native split ($BUNDLE_PROBE_LIB). " +
                    "Provide a full APKM/APKS bundle containing base + arm64_v8a splits.",
            )
        }

        val payload = NativePayloadAnchor::class.java
            .getResourceAsStream("/netflix/native/$TARGET_ABI/$NATIVE_SHIM_NAME")
            ?.use { it.readBytes() }
            ?: throw PatchException("Missing bundled native payload /netflix/native/$TARGET_ABI/$NATIVE_SHIM_NAME")

        val dest = resourceFile("lib/$TARGET_ABI/$NATIVE_SHIM_NAME")
        dest.parentFile?.mkdirs()
        dest.outputStream().use { it.write(payload) }

        document("AndroidManifest.xml").use { manifest ->
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix AndroidManifest.xml missing <application> element")
            appEl.setAttribute("android:extractNativeLibs", "true")

            val pkgName = manifest.documentElement.getAttribute("package")
            val appName = appEl.getAttribute("android:name")
            storeManifestApplicationDescriptor(
                NetflixPolicyBinder.resolveApplicationDescriptor(pkgName, appName),
            )
        }
    }
}

@Suppress("unused")
val bypassTamperProtectionPatch = bytecodePatch(
    name = "Bypass tamper protection",
    description = "Keeps a patched (re-signed) Netflix build from killing its own process after launch using bundled libnfkill.so. Non-root compatible and preserves Widevine L1. Required for all other Netflix patches.",
    default = true,
) {
    category(CATEGORY_SETUP)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(stageNativeTamperPayloadPatch)
    extendWith(EXTENSION_FILE)

    execute {
        val appDescriptor = requireManifestApplicationDescriptor()
        if (classDefByOrNull(appDescriptor) == null) {
            throw PatchException("Resolved Netflix Application class $appDescriptor not found in DEX")
        }
        setNetflixApplicationClass(appDescriptor)

        val attachBase = mutableClassDefBy(appDescriptor).methods.firstOrNull { m ->
            m.name == "attachBaseContext" &&
                m.returnType == "V" &&
                m.paramTypeStrings() == listOf("Landroid/content/Context;") &&
                m.implementation != null
        } ?: throw PatchException("$appDescriptor does not override attachBaseContext(Context)")

        attachBase.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, $RUNTIME_CLASS->onAttachBaseContext(Landroid/content/Context;)V",
        )

        markNetflixFeatureApplied(NetflixFeatureId.BYPASS_TAMPER)
    }
}
