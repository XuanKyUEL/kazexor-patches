// patches/src/main/kotlin/app/zaxor/patches/discord/shared/DiscordConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Canonical Discord X0R constants & 59 Curated Feature IDs

package app.zaxor.patches.discord.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi

internal object DiscordConstants {
    const val PACKAGE_NAME = "com.discord"
    const val EXTENSION_FILE = "extensions/discord.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/discord/"

    /**
     * Verified official Discord signing certificate SHA-256 (verified against stock 356.11 - Stable).
     */
    const val DISCORD_CERT_SHA256 =
        "3c39d23ccaa9f0c2014c81cf065c8791df18e5890f15f6a66270e5e4f8bfa113"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/discord/DiscordRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/discord/DiscordSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/discord/DiscordHooks;"
    const val NATIVE_WAVE_O_CLASS = "Lapp/zaxor/extension/discord/DiscordNativeWaveO;"
    const val GIF_PAUSE_CLASS = "Lapp/zaxor/extension/discord/DiscordGifGridPause;"
    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.discord.DiscordSettingsActivity"

    const val MAIN_APPLICATION_DESC = "Lcom/discord/MainApplication;"
    const val MAIN_ACTIVITY_DESC = "Lcom/discord/main/MainActivity;"
    const val FILE_MODULE_DESC = "Lcom/discord/file_manager/FileModule;"
    const val SECURITY_KEY_MODULE_DESC = "Lcom/discord/security_key/SecurityKeyManagerModule;"
    const val AUDIO_PLAYER_MODULE_DESC = "Lcom/discord/chat/presentation/message/view/voicemessages/AudioPlayerModule;"
    const val FAST_IMAGE_MANAGER_DESC = "Lcom/discord/image/fast_image/react/FastImageViewManager;"
    const val MEDIA_VIEW_DESC = "Lcom/discord/chat/presentation/message/view/MediaView;"
    const val PROMISE_DESC = "Lcom/facebook/react/bridge/Promise;"
    const val CALLBACK_DESC = "Lcom/facebook/react/bridge/Callback;"
    const val READABLE_ARRAY_DESC = "Lcom/facebook/react/bridge/ReadableArray;"
    const val READABLE_MAP_DESC = "Lcom/facebook/react/bridge/ReadableMap;"
    const val WRITABLE_MAP_DESC = "Lcom/facebook/react/bridge/WritableMap;"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Telemetry"
    const val CATEGORY_CLEAN_UI = "Clean UI & Anti-Upsell"
    const val CATEGORY_CHAT = "Chat & Productivity"
    const val CATEGORY_VOICE_MEDIA = "Voice, Media & Performance"
    const val CATEGORY_SYSTEM = "Display, Security & System"

    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = PACKAGE_NAME,
        description = "Customize Discord with Discord X0R (60 curated non-root patches, Aurora X0R Global Hub): Native & JS Privacy/Telemetry/Sentry/JankStats/TTI/Ads/AppsFlyer blocking, Tracking Link Cleaner & Invite/Mention Guards; Clean UI & Anti-Upsell (Hide Nitro Upsells, Quest Banner, Blocked/System Messages, Cosmetics/Clan Flair, Message Highlight Gutter, Auto-Expand Bios, Collapse Folders); Chat & Productivity (Social Embed Fix, Split Long Messages, Send Safety Guard, Quiet Replies, Snowflake Dates, Persistent Drafts, Local Bookmarks & Spoiler Filter); Voice, Media & Performance (Bluetooth A2DP Clarity, Video PiP, Android 14-17 Screenshare FGS Fix, Pause GIF Picker, Background Media, Full-Res Images, Auto-Mute Voice/Servers, Auto-Leave Empty/Deafened Voice, Volume-Key Push-to-Mute, 120Hz & Animation Speed); and System (AMOLED Pure Black, OLED Night Dimmer & Burn-In Guard, SAF Custom Font & Color-Emoji Import Studio, Biometric/PIN App Lock, Built-in Hermes Bundle Pinning, Passkey Re-sign Hint, Side-by-Side Clone). 100% non-root, zero paid-Nitro bypasses, zero Account-Risk ToS exploits.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5865F2,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(DISCORD_CERT_SHA256),
        targets = listOf(
            AppTarget(
                version = "357.13 - Stable",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 357013,
                ),
                minSdk = 26,
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                minSdk = 26,
            ),
        ),
    )
}

internal object DiscordFeatureId {
    // 1. Privacy & Telemetry (11)
    const val BLOCK_ANALYTICS = "block_analytics"
    const val BLOCK_CRASH_REPORTING = "block_crash_reporting"
    const val BLOCK_JANK_TTI_TELEMETRY = "block_jank_tti_telemetry"
    const val BLOCK_ADS_ATTRIBUTION = "block_ads_attribution"
    const val CLEAN_TRACKING_LINKS = "clean_tracking_links"
    const val REVEAL_MASKED_LINKS = "reveal_masked_links"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val ANONYMOUS_FILE_NAMES = "anonymous_file_names"
    const val INVITE_GUARD = "invite_guard"
    const val MENTION_GUARD = "mention_guard"
    const val CLEAN_COPIED_LINKS = "clean_copied_links"

    // 2. Clean UI & Anti-Upsell (9)
    const val HIDE_NITRO_UPSELLS = "hide_nitro_upsells"
    const val HIDE_QUEST_BANNER = "hide_quest_banner"
    const val HIDE_COSMETICS_FLAIR = "hide_cosmetics_flair"
    const val HIDE_BLOCKED_MESSAGES = "hide_blocked_messages"
    const val HIDE_SYSTEM_MESSAGES = "hide_system_messages"
    const val ALWAYS_EXPAND_BIOS = "always_expand_bios"
    const val COLLAPSE_FOLDERS_ON_LAUNCH = "collapse_folders_on_launch"
    const val MESSAGE_HIGHLIGHT_GUTTER = "message_highlight_gutter"
    const val CLEAN_USERNAME_FLAIR = "clean_username_flair"

    // 3. Chat & Productivity (8)
    const val FIX_SOCIAL_EMBEDS = "fix_social_embeds"
    const val SPLIT_LONG_MESSAGES = "split_long_messages"
    const val SEND_SAFETY_GUARD = "send_safety_guard"
    const val QUICK_DELETE_MESSAGES = "quick_delete_messages"
    const val QUIET_REPLIES_DEFAULT = "quiet_replies_default"
    const val SNOWFLAKE_CREATION_DATES = "snowflake_creation_dates"
    const val PERSISTENT_DRAFTS = "persistent_drafts"
    const val LOCAL_BOOKMARKS_FILTER = "local_bookmarks_filter"

    // 4. Voice, Media & Performance (17)
    const val PAUSE_GIF_PICKER = "pause_gif_picker"
    const val KEEP_MEDIA_PLAYING = "keep_media_playing"
    const val FULL_RES_IMAGES = "full_res_images"
    const val AUTO_MUTE_VOICE_JOIN = "auto_mute_voice_join"
    const val VOICE_CALL_TIMER_ALERT = "voice_call_timer_alert"
    const val PREVENT_AFK_DISCONNECT = "prevent_afk_disconnect"
    const val ANIMATION_SPEED_BOOST = "animation_speed_boost"
    const val HIGH_REFRESH_RATE = "high_refresh_rate"
    const val KEEP_SCREEN_AWAKE = "keep_screen_awake"
    const val AUTO_MUTE_NEW_SERVERS = "auto_mute_new_servers"
    const val LEAVE_EMPTY_VOICE = "leave_empty_voice"
    const val LEAVE_WHEN_DEAFENED = "leave_when_deafened"
    const val QUIET_CALL_NOTIFICATIONS = "quiet_call_notifications"
    const val BLUETOOTH_A2DP_CLARITY = "bluetooth_a2dp_clarity"
    const val BACKGROUND_MEDIA_PIP = "background_media_pip"
    const val SCREENSHARE_FGS_COMPAT_FIX = "screenshare_fgs_compat_fix"
    const val HARDWARE_KEY_VOICE_MUTE = "hardware_key_voice_mute"

    // 5. Display, Security & System (14)
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val OLED_NIGHT_DIMMER = "oled_night_dimmer"
    const val BIOMETRIC_APP_LOCK = "biometric_app_lock"
    const val PRIVACY_RECENTS_SHIELD = "privacy_recents_shield"
    const val DOUBLE_BACK_EXIT = "double_back_exit"
    const val FLOATING_SETTINGS_PILL = "floating_settings_pill"
    const val PIN_BUILTIN_BUNDLE = "pin_builtin_bundle"
    const val PASSKEY_RESIGN_HINT = "passkey_resign_hint"
    const val CHANGE_PACKAGE_NAME = "change_package_name"
    const val CUSTOM_BRANDING = "custom_branding"
    const val CRASH_GUARD_CLEANER = "crash_guard_cleaner"
    const val CUSTOM_FONT_OVERRIDE = "custom_font_override"
    const val SYSTEM_EMOJI_OVERRIDE = "system_emoji_override"
    const val OLED_BURNIN_GUARD = "oled_burnin_guard"
}
