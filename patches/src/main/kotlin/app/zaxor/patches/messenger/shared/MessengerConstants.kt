// patches/src/main/kotlin/app/zaxor/patches/messenger/shared/MessengerConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Messenger curated 85-patch flagship metadata & feature IDs

package app.zaxor.patches.messenger.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object MessengerConstants {
    const val PACKAGE_NAME = "com.facebook.orca"
    const val EXTENSION_FILE = "extensions/messenger.mpe"

    const val CATEGORY_SETUP = "Setup & Coexistence"
    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Ghost Mode"
    const val CATEGORY_ADS_AI = "Ads & Meta AI"
    const val CATEGORY_DECLUTTER = "Inbox & Tab Declutter"
    const val CATEGORY_MEDIA = "Media & Picker"
    const val CATEGORY_CONVERSATIONS = "Conversations & UX"
    const val CATEGORY_APPEARANCE = "Appearance & UX"
    const val CATEGORY_TRACKING = "Tracking & System"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/messenger/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}MessengerRuntime;"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}MessengerSettings;"
    const val SIGNATURE_CLASS = "${EXTENSION_PREFIX}MessengerSignature;"
    const val MESSAGE_LOG_CLASS = "${EXTENSION_PREFIX}MessengerMessageLog;"
    const val MEDIA_CLASS = "${EXTENSION_PREFIX}MessengerMediaHelpers;"
    const val CLONE_COMPAT_CLASS = "${EXTENSION_PREFIX}MessengerCloneCompat;"
    const val VOICE_STORY_CLASS = "${EXTENSION_PREFIX}MessengerVoiceAndStoryHelpers;"
    const val PRIVACY_SAFETY_CLASS = "${EXTENSION_PREFIX}MessengerPrivacySafetyHelpers;"
    const val APPEARANCE_NAV_CLASS = "${EXTENSION_PREFIX}MessengerAppearanceNavHelpers;"
    const val SYSTEM_CALLS_CLASS = "${EXTENSION_PREFIX}MessengerSystemAndCallsHelpers;"
    const val PRIVACY_CONTACTS_CLASS = "${EXTENSION_PREFIX}MessengerPrivacyAndContactsHelpers;"
    const val INBOX_CHAT_CLASS = "${EXTENSION_PREFIX}MessengerInboxAndChatHelpers;"
    const val MEDIA_MENUS_CLASS = "${EXTENSION_PREFIX}MessengerMediaAndMenusHelpers;"
    const val APPEARANCE_W3_CLASS = "${EXTENSION_PREFIX}MessengerAppearanceWave3Helpers;"
    const val LINK_CLEANER_CLASS = "${EXTENSION_PREFIX}MessengerLinkCleaner;"
    const val APP_LOCK_CLASS = "${EXTENSION_PREFIX}MessengerAppLock;"
    const val WAVE_V_CLASS = "${EXTENSION_PREFIX}MessengerWaveVHelpers;"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.messenger.MessengerSettingsActivity"

    const val APP_CLASS = "Lcom/facebook/messenger/app/MessengerApplication;"
    const val COMPONENT_FACTORY_CLASS = "Lcom/facebook/common/appcomponentfactory/m4a/M4aAppComponentFactory;"
    const val MAIN_ACTIVITY_CLASS = "Lcom/facebook/messenger/neue/MainActivity;"
    const val SETTINGS_HOST_ACTIVITY_CLASS = "Lcom/facebook/messaging/settings/mesettings/surface/MessengerMePreferenceActivity;"
    const val MEDIA_VIEW_FRAGMENT_CLASS = "Lcom/facebook/messaging/media/viewer/fragment/mediaview/MediaViewFragment;"
    const val FB_USER_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
    const val THREAD_KEY_TYPE = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
    const val THREAD_SUMMARY_TYPE = "Lcom/facebook/messaging/model/threads/ThreadSummary;"
    const val MESSAGE_TYPE = "Lcom/facebook/messaging/model/messages/Message;"
    const val SECRET_STRING_TYPE = "Lcom/facebook/secure/secrettypes/SecretString;"
    const val IMMUTABLE_LIST = "Lcom/google/common/collect/ImmutableList;"
    const val MEDIA_TRANSCODER = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"

    const val META_CERT_SHA256_API33 =
        "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27"
    const val META_CERT_SHA256_LEGACY =
        "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1"

    val COMPATIBILITY_MESSENGER = Compatibility(
        name = "Messenger",
        packageName = PACKAGE_NAME,
        description = "Meta Messenger with Zaxor X0R 85-patch curated flagship suite: GPU AGSL iOS 27.3 RC Liquid Glass, Mini Chat & Chat Heads, Ghost Mode (590 ModularSync/E2EE read receipts), Anti-Unsend & Message Log, Biometric App Lock, Ad/Meta AI removal, HD Media/Voice, and Aurora X0R v4.0 control hub.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0A66FF,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(META_CERT_SHA256_API33, META_CERT_SHA256_LEGACY),
        targets = listOf(
            AppTarget(version = "590.0.0.12.199", minSdk = 28),
            AppTarget(version = "589.0.0.118.98", minSdk = 28),
            AppTarget(version = "588.1.0.66.98", minSdk = 28),
            AppTarget(version = null, isExperimental = true, minSdk = 28),
        ),
    )
}

/**
 * All 85 curated flagship Feature IDs synced 1:1 with Java {@code MessengerPatchFeature}
 * (enforced strictly by {@code MessengerExtensionSyncTest}).
 */
internal object MessengerFeatureId {
    // 1. Setup & Coexistence (8)
    const val INSTALL_BESIDE_META_APPS = "install_beside_meta_apps"
    const val RESTORE_TRUST = "restore_trust"
    const val SKIP_PASSKEY_LOGIN = "skip_passkey_login"
    const val KEEP_CHAT_POPUPS = "keep_chat_popups"
    const val CLONE_COMPAT = "clone_compat"
    const val CLONE_INSTALL = "clone_install"
    const val OPEN_SETTINGS_FROM_MENU = "open_settings_from_menu"
    const val SPOOF_PACKAGE_VERSION = "spoof_package_version"

    // 2. Privacy, Ghost Mode & Security (19)
    const val HIDE_READ_RECEIPTS = "hide_read_receipts"
    const val LOCAL_READ_STATE = "local_read_state"
    const val MARK_CHATS_READ_LOCALLY = "mark_chats_read_locally"
    const val MARK_READ_BUTTON = "mark_read_button"
    const val HIDE_TYPING_INDICATOR = "hide_typing_indicator"
    const val HIDE_DELIVERY_RECEIPTS = "hide_delivery_receipts"
    const val APPEAR_OFFLINE = "appear_offline"
    const val ANONYMOUS_STORIES = "anonymous_stories"
    const val KEEP_UNSENT_MESSAGES = "keep_unsent_messages"
    const val MESSAGE_LOG = "message_log"
    const val MESSAGE_LOG_EXPORT = "message_log_export"
    const val MESSENGER_APP_LOCK = "messenger_app_lock"
    const val SECURE_CHAT = "secure_chat"
    const val CONFIRM_BEFORE_CALL = "confirm_before_call"
    const val RECORD_CALLS = "record_calls"
    const val CLEAN_TRACKING_URLS = "clean_tracking_urls"
    const val BLOCK_META_AI_CHATS = "block_meta_ai_chats"
    const val SHOW_RECOVERY_CODE = "show_recovery_code"
    const val PRE_SEND_EXIF_SCRUBBER = "pre_send_exif_scrubber"

    // 3. Ads, Meta AI & Telemetry (11)
    const val HIDE_INBOX_ADS = "hide_inbox_ads"
    const val REMOVE_META_AI = "remove_meta_ai"
    const val HIDE_AI_SUMMARIES = "hide_ai_summaries"
    const val HIDE_AI_STICKERS = "hide_ai_stickers"
    const val HIDE_INBOX_PROMOTIONS = "hide_inbox_promotions"
    const val HIDE_CHAT_PROMOTIONS = "hide_chat_promotions"
    const val HIDE_GROWTH_PROMPTS = "hide_growth_prompts"
    const val DISABLE_AUDIENCE_NETWORK = "disable_audience_network"
    const val BLOCK_ANALYTICS = "block_analytics"
    const val STOP_MQTT_TELEMETRY = "stop_mqtt_telemetry"
    const val STOP_PHONEID_SYNC = "stop_phoneid_sync"

    // 4. Appearance, Liquid Glass iOS 27.3 RC & Chat Heads (19)
    const val LIQUID_GLASS_TAB_BAR = "liquid_glass_tab_bar"
    const val TRANSLUCENT_CHAT_BARS = "translucent_chat_bars"
    const val FLOATING_TAB_BAR = "floating_tab_bar"
    const val SEE_THROUGH_TAB_BAR = "see_through_tab_bar"
    const val BLUR_BEHIND_MENUS = "blur_behind_menus"
    const val ENABLE_CHAT_HEADS_SPLIT = "enable_chat_heads_split"
    const val MINICHAT_BOUNDS_ROTATION_GUARD = "minichat_bounds_rotation_guard"
    const val AMOLED_DARK_THEME = "amoled_dark_theme"
    const val MATERIAL_YOU_THEME = "material_you_theme"
    const val SCREEN_REFRESH_RATE = "screen_refresh_rate"
    const val SLIDE_CHAT_TRANSITIONS = "slide_chat_transitions"
    const val SWIPE_BETWEEN_TABS = "swipe_between_tabs"
    const val HIDE_TAB_BAR_SCROLLING = "hide_tab_bar_scrolling"
    const val HIDE_TAB_LABELS = "hide_tab_labels"
    const val HIDE_TAB_BADGES = "hide_tab_badges"
    const val HIDE_STORIES_TAB = "hide_stories_tab"
    const val CUSTOM_HOME_HEADER = "custom_home_header"
    const val USE_SYSTEM_EMOJI = "use_system_emoji"
    const val USE_OWN_FONT = "use_own_font"

    // 5. Inbox & Search Declutter (10)
    const val HIDE_FACEBOOK_BUTTONS = "hide_facebook_buttons"
    const val HIDE_PYMK = "hide_pymk"
    const val HIDE_FRIEND_REQUESTS = "hide_friend_requests"
    const val HIDE_STORIES_TRAY = "hide_stories_tray"
    const val HIDE_CREATE_STORY_TILE = "hide_create_story_tile"
    const val HIDE_INSTANTS_BUTTON = "hide_instants_button"
    const val HIDE_CHOSEN_CHATS = "hide_chosen_chats"
    const val HIDE_SEARCH_SUGGESTED = "hide_search_suggested"
    const val HIDE_SEARCH_STRANGERS = "hide_search_strangers"
    const val KEEP_SEARCH_BAR = "keep_search_bar"

    // 6. Conversations & UX (10)
    const val CHAT_PREVIEW_LONG_PRESS = "chat_preview_long_press"
    const val BIGGER_CHAT_PREVIEW = "bigger_chat_preview"
    const val KEEP_TAPS_IN_CHAT_PREVIEW = "keep_taps_in_chat_preview"
    const val PIN_MORE_CHATS = "pin_more_chats"
    const val TYPING_IN_CHAT_LIST = "typing_in_chat_list"
    const val UNSEND_SEVERAL_MESSAGES = "unsend_several_messages"
    const val WRITE_LONGER_NOTES = "write_longer_notes"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val DISABLE_DISAPPEARING_SWIPE = "disable_disappearing_swipe"
    const val BOLD_ITALIC_TEXT = "bold_italic_text"

    // 7. Media & Voice (8)
    const val ORIGINAL_PHOTO_QUALITY = "original_photo_quality"
    const val ORIGINAL_VIDEO_PASSTHROUGH = "original_video_passthrough"
    const val FIX_XHE_AUDIO_VIDEO = "fix_xhe_audio_video"
    const val FIX_CHAT_HEAD_VIDEO = "fix_chat_head_video"
    const val FIX_PHOTOS_PICKER = "fix_photos_picker"
    const val SAVE_ANY_STORY = "save_any_story"
    const val SAVE_VOICE_BUTTON = "save_voice_button"
    const val SAVE_VOICE_MESSAGES = "save_voice_messages"
}
