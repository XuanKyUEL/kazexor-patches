// patches/src/main/kotlin/app/zaxor/patches/discord/ui/DiscordSupersetPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 26 Wave M Policy-Clean Superset Patches for Discord X0R
// 100% Non-Root, Zero Paid-Nitro Bypasses, Zero Account-Risk ToS Exploits.

package app.zaxor.patches.discord.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CHAT
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_CLEAN_UI
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

// ==================== 1. Privacy & Safety (+5) ====================

@Suppress("unused")
val discordInviteGuardPatch = patch(
    name = "Invite link send guard",
    description = "Guards accidental sends containing discord.gg or discord.com/invite links outside code blocks (confirm on second tap within 4s).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.INVITE_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordMentionGuardPatch = patch(
    name = "Mass mention & role ping guard",
    description = "Guards accidental @everyone, @here, or role pings outside code blocks (confirm on second tap within 4s).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.MENTION_GUARD, jsDefaultOn = true) }
}

@Suppress("unused")
val discordCleanCopiedLinksPatch = patch(
    name = "Strip trackers from copied links",
    description = "Removes utm_*, fbclid, gclid, si, and igsh tracking parameters whenever copying links to the clipboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CLEAN_COPIED_LINKS, jsDefaultOn = true) }
}

// ==================== 2. Clean UI & Reading (+6) ====================

// ==================== 3. Chat Composer & Productivity (+9) ====================

// ==================== 4. Voice, Media & QoL (+6) ====================

@Suppress("unused")
val discordAutoMuteNewServersPatch = patch(
    name = "Auto-mute newly joined servers",
    description = "Automatically mutes notifications and suppresses @everyone on newly joined servers after startup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.AUTO_MUTE_NEW_SERVERS, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLeaveEmptyVoicePatch = patch(
    name = "Auto-leave empty voice calls",
    description = "Automatically disconnects from a voice channel after a 90-second grace window when everyone else leaves.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LEAVE_EMPTY_VOICE, jsDefaultOn = false) }
}

@Suppress("unused")
val discordLeaveWhenDeafenedPatch = patch(
    name = "Auto-leave voice after long deafen",
    description = "Automatically disconnects from voice if you remain self-deafened for 15 continuous minutes to save battery.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LEAVE_WHEN_DEAFENED, jsDefaultOn = false) }
}

@Suppress("unused")
val discordQuietCallNotificationsPatch = patch(
    name = "Quiet notification banners in calls",
    description = "Suppresses distracting in-app notification popups while you are actively connected to a voice channel.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.QUIET_CALL_NOTIFICATIONS, jsDefaultOn = false) }
}
