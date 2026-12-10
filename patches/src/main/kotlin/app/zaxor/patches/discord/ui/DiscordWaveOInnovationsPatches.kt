// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordWaveOInnovationsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Original Discord-Specific Innovations (Wave O)
// 100% Local, Non-Root, Zero-ToS-Risk, Zero Paid-Nitro Bypasses.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_SYSTEM
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_ACTIVITY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// 9. Volume-key push-to-mute in calls (Native MainActivity.dispatchKeyEvent hook)
@Suppress("unused")
val discordHardwareKeyVoiceMutePatch = patch(
    name = "Volume-key push-to-mute in calls",
    description = "Active only during active voice calls: double-pressing Volume Down toggles microphone mute immediately with haptic feedback.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.HARDWARE_KEY_VOICE_MUTE, jsDefaultOn = false)
        var cursor: String? = MAIN_ACTIVITY_DESC
        var hops = 0
        while (cursor != null && !cursor.startsWith("Landroid/") && hops++ < 8) {
            val cls = classDefByOrNull(cursor) ?: break
            val dispatchKey = mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "dispatchKeyEvent" &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/view/KeyEvent;") &&
                    it.implementation != null
            }
            if (dispatchKey != null && dispatchKey.discordLocalRegisterCount() >= 1) {
                val orig = dispatchKey.getInstruction(0)
                dispatchKey.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $NATIVE_WAVE_O_CLASS->onActivityKeyEvent(Landroid/app/Activity;Landroid/view/KeyEvent;)Z
                        move-result v0
                        if-eqz v0, :zaxor_hw_mute_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_hw_mute_orig", orig),
                )
                break
            }
            cursor = cls.superclass
        }
    }
}

// 11. Adaptive OLED burn-in micro-shift
@Suppress("unused")
val discordOledBurnInGuardPatch = patch(
    name = "Adaptive OLED burn-in micro-shift",
    description = "Applies subtle periodic 1px window micro-shifting during long sessions to reduce static OLED chrome burn-in.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_SYSTEM)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.OLED_BURNIN_GUARD, jsDefaultOn = false) }
}

// ==================== Wave P Fresh fifix 0.1.17 Upstream Sync & Original Innovations (+7) ====================
