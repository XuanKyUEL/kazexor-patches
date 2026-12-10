// patches/src/main/kotlin/app/zaxor/patches/instagram/shared/InstagramConstants.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Instagram X0R compatibility metadata & 57 curated feature IDs

package app.zaxor.patches.instagram.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object InstagramConstants {
    const val PACKAGE_NAME = "com.instagram.android"
    const val EXTENSION_FILE = "extensions/instagram.mpe"

    const val CATEGORY_SETUP = "Setup & Coexistence"
    const val CATEGORY_SETTINGS = "Settings & Power Tools"
    const val CATEGORY_PRIVACY = "Privacy & Ghost Mode"
    const val CATEGORY_ADS_AI = "Ads & Meta AI"
    const val CATEGORY_FEED = "Feed & Distraction-Free"
    const val CATEGORY_REELS = "Reels Controls"
    const val CATEGORY_STORIES = "Stories Controls"
    const val CATEGORY_DM = "Direct Messages"
    const val CATEGORY_MEDIA = "Media & Creation"
    const val CATEGORY_APPEARANCE = "Appearance & Display"
    const val CATEGORY_TRACKING = "Telemetry & System"

    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/instagram/"
    const val RUNTIME_CLASS = "${EXTENSION_PREFIX}InstagramRuntime;"
    const val SETTINGS_CLASS = "${EXTENSION_PREFIX}InstagramSettings;"
    const val SIGNATURE_CLASS = "${EXTENSION_PREFIX}InstagramSignature;"
    const val NETWORK_FEED_CLASS = "${EXTENSION_PREFIX}InstagramNetworkAndFeedHelpers;"
    const val PRIVACY_DM_CLASS = "${EXTENSION_PREFIX}InstagramPrivacyAndDmHelpers;"
    const val MEDIA_CLASS = "${EXTENSION_PREFIX}InstagramMediaAndCreationHelpers;"
    const val APPEARANCE_CLASS = "${EXTENSION_PREFIX}InstagramAppearanceAndSystemHelpers;"
    const val INTERACTION_GUARDS_CLASS = "${EXTENSION_PREFIX}InstagramInteractionGuards;"
    const val SUPERSET_HOOKS_CLASS = "${EXTENSION_PREFIX}InstagramSupersetHooks;"
    const val WAVE_O_DM_PROFILE_CLASS = "${EXTENSION_PREFIX}InstagramWaveODmProfileHelpers;"
    const val WAVE_O_FEED_COMMENTS_CLASS = "${EXTENSION_PREFIX}InstagramWaveOFeedCommentsHelpers;"
    const val WAVE_O_PLAYBACK_STORIES_CLASS = "${EXTENSION_PREFIX}InstagramWaveOPlaybackStoriesHelpers;"
    const val WAVE_O_SYSTEM_INNOVATIONS_CLASS = "${EXTENSION_PREFIX}InstagramWaveOSystemInnovationsHelpers;"
    const val WAVE_T_SUPERSET_CLASS = "${EXTENSION_PREFIX}InstagramWaveTSupersetHelpers;"
    const val WAVE_T_INNOVATIONS_CLASS = "${EXTENSION_PREFIX}InstagramWaveTInnovationsHelpers;"
    const val WAVE_V_HELPERS_CLASS = "${EXTENSION_PREFIX}InstagramWaveVHelpers;"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.instagram.InstagramSettingsActivity"

    const val APP_CLASS = "Lcom/instagram/app/InstagramAppShell;"
    const val COMPONENT_FACTORY_CLASS = "Lcom/instagram/process/instagram/Ig4aAppComponentFactory;"
    const val MAIN_ACTIVITY_CLASS = "Lcom/instagram/mainactivity/InstagramMainActivity;"
    const val TIGON_SERVICE_LAYER = "Lcom/instagram/api/tigon/TigonServiceLayer;"
    const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
    const val MEDIA_CLASS_IG = "Lcom/instagram/feed/media/Media;"
    const val USER_CLASS_IG = "Lcom/instagram/user/model/User;"
    const val MEDIA_OPTION = "Lcom/instagram/feed/media/mediaoption/MediaOption\$Option;"
    const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"
    const val BASE_PRISM_COLORS = "Lcom/instagram/compose/core/theme/BasePrismColors;"
    const val BASE_PRISM_COLORS_V2 = "Lcom/instagram/compose/core/theme/BasePrismColorsV2;"
    const val LIVE_TREE_JNI = "Lcom/instagram/pando/livetree/LiveTreeJNI;"

    // Verified official Meta signing certificates for com.instagram.android (apksigner verify --print-certs)
    const val IG_CERT_SHA256_ROTATED =
        "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014"
    const val IG_CERT_SHA256_LEGACY =
        "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305"

    val COMPATIBILITY_INSTAGRAM = Compatibility(
        name = "Instagram",
        packageName = PACKAGE_NAME,
        description = "Instagram X0R — 58 curated high-utility non-root patches: Ad & Meta AI removal, Full Ghost Mode & Privacy, HD Media & DM Voice Downloads, Full-Quality Uploads, Anti-Revoke DMs, Background Play & PiP, AMOLED Dark, Coexistence & Restore Trust, and Aurora X0R Control Hub.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE1306C,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(IG_CERT_SHA256_ROTATED, IG_CERT_SHA256_LEGACY),
        targets = listOf(
            AppTarget(version = "458.0.0.58.163", minSdk = 28),
            AppTarget(version = "457.0.0.55.73", minSdk = 28),
            AppTarget(version = null, isExperimental = true, minSdk = 28),
        ),
    )
}

/**
 * All 57 curated Feature IDs synced 1:1 with Java {@code InstagramPatchFeature}
 * (enforced strictly by {@code InstagramExtensionSyncTest}).
 */
internal object InstagramFeatureId {
    const val RESTORE_TRUST = "restore_trust"
    const val INSTALL_BESIDE_META_APPS = "install_beside_meta_apps"
    const val REMOVE_BUILD_EXPIRED_POPUP = "remove_build_expired_popup"
    const val DISABLE_PLAY_AUTO_UPDATES = "disable_play_auto_updates"
    const val CLONE_INSTAGRAM = "clone_instagram"
    const val GMSCORE_SUPPORT = "gmscore_support"
    const val TRANSLATED_START_X86 = "translated_start_x86"
    const val UNLOCK_DEVELOPER_OPTIONS = "unlock_developer_options"
    const val MOBILECONFIG_OVERRIDE_ENGINE = "mobileconfig_override_engine"
    const val GHOST_STORIES = "ghost_stories"
    const val GHOST_LIVE = "ghost_live"
    const val GHOST_DM_SEEN = "ghost_dm_seen"
    const val MARK_READ_AFTER_REPLY = "mark_read_after_reply"
    const val GHOST_TYPING = "ghost_typing"
    const val GHOST_ONLINE_STATUS = "ghost_online_status"
    const val GHOST_FEED_HISTORY = "ghost_feed_history"
    const val SANITIZE_SHARE_LINKS = "sanitize_share_links"
    const val OPEN_LINKS_EXTERNALLY = "open_links_externally"
    const val HIDE_GALLERY_LOCATIONS = "hide_gallery_locations"
    const val HIDE_FEED_ADS = "hide_feed_ads"
    const val HIDE_REELS_STORIES_ADS = "hide_reels_stories_ads"
    const val HIDE_SUGGESTED_POSTS = "hide_suggested_posts"
    const val HIDE_PAID_PARTNERSHIPS = "hide_paid_partnerships"
    const val HIDE_META_AI = "hide_meta_ai"
    const val HIDE_SHOPPING_AND_PROMOS = "hide_shopping_and_promos"
    const val DISABLE_DOUBLE_TAP_LIKE = "disable_double_tap_like"
    const val DISABLE_REELS_COMPLETELY = "disable_reels_completely"
    const val STOP_VIDEO_LOOPING = "stop_video_looping"
    const val DISABLE_VIDEO_AUTOPLAY = "disable_video_autoplay"
    const val START_MEDIA_WITH_SOUND = "start_media_with_sound"
    const val STORY_MENTION_INDICATOR = "story_mention_indicator"
    const val STOP_STORY_AUTO_ADVANCE = "stop_story_auto_advance"
    const val KEEP_STORIES_PLAYING_ON_ZOOM = "keep_stories_playing_on_zoom"
    const val KEEP_DM_SCROLL_POSITION = "keep_dm_scroll_position"
    const val HIDE_NOTES_TRAY = "hide_notes_tray"
    const val DISABLE_DISAPPEARING_SWIPE = "disable_disappearing_swipe"
    const val DOWNLOAD_MEDIA_HD = "download_media_hd"
    const val SAVE_PROFILE_PICTURE = "save_profile_picture"
    const val FULL_RESOLUTION_UPLOADS = "full_resolution_uploads"
    const val PRESERVE_POST_CAPTION = "preserve_post_caption"
    const val DOWNLOAD_DM_VOICE_AND_MEDIA = "download_dm_voice_and_media"
    const val STRIP_UPLOAD_EXIF_GPS = "strip_upload_exif_gps"
    const val AMOLED_PURE_BLACK = "amoled_pure_black"
    const val CUSTOMIZE_NAV_TABS = "customize_nav_tabs"
    const val HIDE_PROFILE_THREADS_BUTTON = "hide_profile_threads_button"
    const val SHOW_FOLLOWS_YOU_BADGE = "show_follows_you_badge"
    const val REMOVE_BOTTOM_SPACE = "remove_bottom_space"
    const val BLOCK_TELEMETRY_TRACKERS = "block_telemetry_trackers"
    const val FIX_NOTIFICATION_REGISTRATION_CRASH = "fix_notification_registration_crash"
    const val COPY_AND_SAVE_COMMENTS = "copy_and_save_comments"
    const val REEL_SEEK_BAR_ALWAYS = "reel_seek_bar_always"
    const val BACKGROUND_PLAY_AND_PIP = "background_play_and_pip"
    const val UPLOAD_FULL_QUALITY_VIDEO = "upload_full_quality_video"
    const val RUN_WITHOUT_PLAY_SERVICES = "run_without_play_services"
    const val SAVE_DELETED_DM_MESSAGES = "save_deleted_dm_messages"
    const val HIDE_THREADS_CROSSPOSTS = "hide_threads_crossposts"
    const val HIDE_BOOST_PROMOTE_UPSELLS = "hide_boost_promote_upsells"
}
