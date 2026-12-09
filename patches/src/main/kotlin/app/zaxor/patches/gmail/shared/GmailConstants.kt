// patches/src/main/kotlin/app/zaxor/patches/gmail/shared/GmailConstants.kt
// Kotlin / Morphe Patcher 2.7 / Gmail X0R compatibility, categories, extension descriptors & feature IDs

package app.zaxor.patches.gmail.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

enum class GmailFeatureId(val id: String) {
    HIDE_ADS("hide_ads"),
    HIDE_AI("hide_ai"),
    HIDE_UPSELLS("hide_upsells"),
    REMOVE_TELEMETRY("remove_telemetry"),
    TURN_OFF_SMART_COMPOSE("turn_off_smart_compose"),
    HIDE_MEET_CHAT_TABS("hide_meet_chat_tabs"),
    BLOCK_REMOTE_IMAGES("block_remote_images"),
    STRIP_LINK_TRACKERS("strip_link_trackers"),
    EXTERNAL_LINK_GUARD("external_link_guard"),
    ACCOUNT_SWITCHER_VISIBILITY("account_switcher_visibility"),
    BIOMETRIC_APP_LOCK("biometric_app_lock"),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield"),
    CONFIRM_SEND_DELETE("confirm_send_delete"),
    MARK_AS_READ_NOTIFICATION("mark_as_read_notification"),
    EXTRA_COMPACT_LIST("extra_compact_list"),
    SQUARE_AVATARS("square_avatars"),
    BLACK_THEME("black_theme"),
    MICROG_SUPPORT("microg_support"),
    CHANGE_APP_NAME("change_app_name"),
    DISPLAY_COMFORT("display_comfort"),
    FLOATING_PILL_AND_DIAG("floating_pill_and_diag"),
}

object GmailConstants {
    const val PACKAGE_GMAIL = "com.google.android.gm"
    const val PACKAGE_NAME = PACKAGE_GMAIL
    const val EXTENSION_MPE = "extensions/gmail.mpe"

    /** Verified official Google Gmail legacy V1/V2 certificate SHA-1 (for MicroG-RE spoofing metadata). */
    const val STOCK_CERT_SHA1 = "38918a453d07199354f8b19af05ec6562ced5788"

    /** Verified official Google Gmail V2 (minSdk 24..32) and rotated V3 (minSdk 33+) SHA-256 signatures. */
    const val GOOGLE_GMAIL_CERT_SHA256_V2 = "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83"
    const val GOOGLE_GMAIL_CERT_SHA256_V3 = "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"

    const val CATEGORY_SETTINGS = "Settings"
    const val CATEGORY_PRIVACY = "Privacy & Security"
    const val CATEGORY_INBOX = "Inbox & Layout"
    const val CATEGORY_UI = "Appearance & Layout"
    const val CATEGORY_MICROG = "microG"
    const val CATEGORY_SYSTEM = "System & Comfort"

    const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.gmail.GmailSettingsActivity"
    const val NEEDS_MICROG_ACTIVITY_NAME = "app.zaxor.extension.gmail.GmailNeedsMicrogActivity"

    const val RUNTIME_CLASS = "Lapp/zaxor/extension/gmail/GmailRuntime;"
    const val SETTINGS_CLASS = "Lapp/zaxor/extension/gmail/GmailSettings;"
    const val HOOKS_CLASS = "Lapp/zaxor/extension/gmail/GmailHooks;"
    const val DONE_CLASS = "Lapp/zaxor/extension/gmail/GmailDone;"
    const val LINKS_CLASS = "Lapp/zaxor/extension/gmail/GmailLinks;"
    const val AVATARS_CLASS = "Lapp/zaxor/extension/gmail/GmailAvatars;"
    const val MARK_READ_CLASS = "Lapp/zaxor/extension/gmail/GmailMarkRead;"
    const val SAFE_CLASS = "Lapp/zaxor/extension/gmail/GmailSafe;"
    const val BG_SYNC_CLASS = "Lapp/zaxor/extension/gmail/GmailBackgroundSync;"
    const val PUSH_CLASS = "Lapp/zaxor/extension/gmail/GmailPush;"
    const val NEEDS_MICROG_CLASS = "Lapp/zaxor/extension/gmail/GmailNeedsMicrogActivity;"
    const val ACCOUNT_VIS_CLASS = "Lapp/zaxor/extension/gmail/GmailAccountVisibility;"

    val COMPATIBILITY_GMAIL = Compatibility(
        name = "Gmail",
        packageName = PACKAGE_GMAIL,
        description = "Privacy-first Gmail X0R suite with Ad/AI/Upsell/Telemetry removal, tracker stripping, Account Switcher Visibility, AMOLED Black theme, Aurora X0R Settings Hub (200+ languages), and standalone MicroG-RE support.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xEA4335,
        signatures = setOf(GOOGLE_GMAIL_CERT_SHA256_V2, GOOGLE_GMAIL_CERT_SHA256_V3),
        targets = listOf(
            AppTarget(version = "2026.11.09.1019722178.Release", minSdk = 32),
            AppTarget(version = "2026.11.02.1012472355.Release", minSdk = 32),
            AppTarget(version = null, minSdk = 26, isExperimental = true),
        ),
    )
}
