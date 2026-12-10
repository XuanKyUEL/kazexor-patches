// patches/src/main/kotlin/app/zaxor/patches/discord/media/DiscordWaveOVoiceMediaPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 25 Wave O Voice, Media & Native Audio/PiP/FGS Patches
// Zero hardcoded R8 class names, 100% non-root, zero paid-Nitro bypasses (ZERO 1080p60 / ZERO soundboard bypass!).

package app.zaxor.patches.discord.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_ACTIVITY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.MEDIA_VIEW_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordEl
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.discordMethodRef
import app.zaxor.patches.discord.shared.discordStringRef
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

// 1. Bluetooth A2DP call clarity (Structural zero-R8-name AudioManager redirect)
@Suppress("unused")
val discordBluetoothA2dpClarityPatch = patch(
    name = "Bluetooth A2DP call clarity",
    description = "Preserves stereo A2DP Bluetooth music quality during voice calls by guarding AudioManager SCO/communication-mode switches while using your phone's mic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLUETOOTH_A2DP_CLARITY, jsDefaultOn = true)
        val audioMgr = "Landroid/media/AudioManager;"
        val targets = setOf(
            "setMode(I)V",
            "startBluetoothSco()V",
            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z",
        )
        data class AudioSite(val cls: String, val name: String, val params: List<String>, val ret: String)
        val sites = mutableListOf<AudioSite>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) ||
                cls.type.startsWith("Landroid/") ||
                cls.type.startsWith("Landroidx/") ||
                cls.type.startsWith("Lcom/google/android/")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                val hasHit = insns.any { ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = ins.discordMethodRef() ?: return@any false
                    r.definingClass == audioMgr && "${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}" in targets
                }
                if (hasHit) {
                    sites.add(AudioSite(cls.type, m.name, m.parameterTypes.map { it.toString() }, m.returnType))
                }
            }
        }
        var replaced = 0
        for (site in sites) {
            val mutM = mutableClassDefBy(site.cls).methods.firstOrNull { m ->
                m.name == site.name &&
                    m.returnType == site.ret &&
                    m.parameterTypes.map { it.toString() } == site.params &&
                    m.implementation != null
            } ?: continue
            val insns = mutM.implementation!!.instructions.toList()
            for ((idx, ins) in insns.withIndex()) {
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = ins.discordMethodRef() ?: continue
                if (r.definingClass != audioMgr) continue
                val proto = "${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
                if (proto !in targets) continue
                val newInsn = when (ins) {
                    is FiveRegisterInstruction -> {
                        val regs = listOf(ins.registerC, ins.registerD, ins.registerE).take(ins.registerCount)
                        val argStr = regs.joinToString(", ") { "v$it" }
                        when (proto) {
                            "setMode(I)V" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetMode(Landroid/media/AudioManager;I)V"
                            "startBluetoothSco()V" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothStartSco(Landroid/media/AudioManager;)V"
                            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetCommDevice(Landroid/media/AudioManager;Landroid/media/AudioDeviceInfo;)Z"
                            else -> continue
                        }
                    }
                    is RegisterRangeInstruction -> {
                        val endReg = ins.startRegister + ins.registerCount - 1
                        val rangeStr = "v${ins.startRegister} .. v$endReg"
                        when (proto) {
                            "setMode(I)V" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetMode(Landroid/media/AudioManager;I)V"
                            "startBluetoothSco()V" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothStartSco(Landroid/media/AudioManager;)V"
                            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetCommDevice(Landroid/media/AudioManager;Landroid/media/AudioDeviceInfo;)Z"
                            else -> continue
                        }
                    }
                    else -> continue
                }
                mutM.replaceInstruction(idx, newInsn)
                replaced++
            }
        }
        if (replaced == 0) {
            throw PatchException("Discord: No AudioManager SCO/mode call sites found for bluetooth_a2dp_clarity.")
        }
    }
}

// 2. Video PiP & media playback controls
@Suppress("unused")
val discordBackgroundMediaPipPatch = patch(
    name = "Video PiP & media playback controls",
    description = "Adds Android Picture-in-Picture support on MainActivity, preserves MediaView configuration across PiP transitions, and declares FOREGROUND_SERVICE_MEDIA_PLAYBACK.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BACKGROUND_MEDIA_PIP, jsDefaultOn = true)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val fgsPerm = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"
            val hasPerm = (0 until perms.length).any { idx ->
                (perms.item(idx) as? Element)?.getAttribute("android:name") == fgsPerm
            }
            if (!hasPerm) {
                val appEl = manifest.getElementsByTagName("application").item(0)
                val el = manifest.discordEl("uses-permission", "android:name" to fgsPerm)
                if (appEl != null) root.insertBefore(el, appEl) else root.appendChild(el)
            }
            val activities = manifest.getElementsByTagName("activity")
            for (ai in 0 until activities.length) {
                val act = activities.item(ai) as? Element ?: continue
                val actName = act.getAttribute("android:name")
                if (actName == "com.discord.main.MainActivity" || actName.endsWith(".MainActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                }
            }
        }

        classDefByOrNull(MAIN_ACTIVITY_DESC)?.let { mainCls ->
            val mutMain = mutableClassDefBy(mainCls.type)
            mutMain.methods.firstOrNull {
                it.name == "onUserLeaveHint" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val superCall = m.implementation!!.instructions.firstOrNull { ins ->
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.discordMethodRef()?.name == "onUserLeaveHint"
                }?.discordMethodRef()
                if (superCall != null) {
                    val origFirst = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $NATIVE_WAVE_O_CLASS->onActivityUserLeaveHint(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :zaxor_pip_leave_orig
                            invoke-super/range { p0 .. p0 }, $superCall
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_pip_leave_orig", origFirst),
                    )
                }
            }

            mutMain.methods.filter {
                it.name == "onPictureInPictureModeChanged" &&
                    it.returnType == "V" &&
                    it.parameterTypes.firstOrNull()?.toString() == "Z" &&
                    it.implementation != null
            }.forEach { m ->
                m.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $NATIVE_WAVE_O_CLASS->onActivityPipChanged(Landroid/app/Activity;Z)V",
                )
            }
        }

        classDefByOrNull(MEDIA_VIEW_DESC)?.let { mvCls ->
            val mutMv = mutableClassDefBy(mvCls.type)
            mutMv.methods.firstOrNull {
                it.name == "onConfigurationChanged" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/res/Configuration;") &&
                    it.implementation != null
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val superCall = m.implementation!!.instructions.firstOrNull { ins ->
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.discordMethodRef()?.name == "onConfigurationChanged"
                }?.discordMethodRef()
                if (superCall != null) {
                    val origFirst = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $NATIVE_WAVE_O_CLASS->shouldKeepVideoConfig(Landroid/view/View;)Z
                            move-result v0
                            if-eqz v0, :zaxor_mv_cfg_orig
                            invoke-super/range { p0 .. p1 }, $superCall
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_mv_cfg_orig", origFirst),
                    )
                }
            }
        }
    }
}

// 5. Android 14-17 screenshare FGS fix (STRICTLY OS crash fix — ZERO 1080p60 Nitro quality bypass!)
@Suppress("unused")
val discordScreenshareFgsCompatFixPatch = patch(
    name = "Android 14-17 screenshare FGS fix",
    description = "Fixes Android 14-17 ForegroundService permission crashes during standard screensharing by removing the redundant RECORD_AUDIO pre-gate next to FOREGROUND_SERVICE_MEDIA_PROJECTION.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.SCREENSHARE_FGS_COMPAT_FIX, jsDefaultOn = true)
        val permMic = "android.permission.FOREGROUND_SERVICE_MICROPHONE"
        val permMp = "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"
        val permRec = "android.permission.RECORD_AUDIO"

        data class FgsSite(val cls: String, val name: String, val params: List<String>, val ret: String)
        val candidates = mutableListOf<FgsSite>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                var hasMic = false
                var hasMp = false
                var hasRec = false
                for (ins in insns) {
                    when (ins.discordStringRef()) {
                        permMic -> hasMic = true
                        permMp -> hasMp = true
                        permRec -> hasRec = true
                    }
                }
                if (hasMic && hasMp && hasRec) {
                    candidates.add(FgsSite(cls.type, m.name, m.parameterTypes.map { it.toString() }, m.returnType))
                }
            }
        }
        var fixed = 0
        for (site in candidates) {
            val mutM = mutableClassDefBy(site.cls).methods.firstOrNull { m ->
                m.name == site.name &&
                    m.returnType == site.ret &&
                    m.parameterTypes.map { it.toString() } == site.params &&
                    m.implementation != null
            } ?: continue
            val insns = mutM.implementation!!.instructions.toList()
            val mpIdx = insns.indexOfFirst {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    it.discordStringRef() == permMp
            }
            if (mpIdx < 0) continue
            val recIdx = (mpIdx + 1 until minOf(mpIdx + 8, insns.size)).firstOrNull { idx ->
                val ins = insns[idx]
                (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ins.discordStringRef() == permRec
            } ?: continue
            val reg = (insns[recIdx] as OneRegisterInstruction).registerA
            mutM.replaceInstruction(recIdx, "const-string v$reg, \"$permMp\"")
            fixed++
        }
        if (fixed == 0) {
            throw PatchException("Discord: Structural screenshare ForegroundService permission check not found.")
        }
    }
}
