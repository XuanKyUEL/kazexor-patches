// patches/src/main/kotlin/app/zaxor/patches/instagram/ads/InstagramWaveTDeclutterAndFeedPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Dedicated Instagram 457 Surface Blockers & Declutter patches
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_ADS_AI
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_TRACKING
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureFeedItemJsonFilterHook
import app.zaxor.patches.instagram.shared.ensureInboxSectionsFilterHooked
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureQuickPromotionFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveTIgdsBannerHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// ── 1. Hide Friend Map & Location Map Prompts ────────────────────────────────

// ── 2. Hide Schools & Campus Prompts ─────────────────────────────────────────

// ── 3. Block AI Studio & AI Character Chats ──────────────────────────────────

// ── 4. Block GenAI Stickers, Imagine & Rewrite Prompts ───────────────────────

// ── 5. Hide Threads Cross-Posts & Barcelona Cards ────────────────────────────

@Suppress("unused")
val hideThreadsCrosspostsPatch = bytecodePatch(
    name = "Hide Threads cross-posts and Barcelona cards",
    description = "Filters Threads (Barcelona) teaser carousels and cross-promo units injected into your Instagram Home feed. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_THREADS_CROSSPOSTS)
    }
}

// ── 6. Hide Boost Post & Ad Promote Upsells ──────────────────────────────────

@Suppress("unused")
val hideBoostPromoteUpsellsPatch = bytecodePatch(
    name = "Hide Boost Post and Ad Promote upsells",
    description = "Suppresses paid Boost Post and Promote Reel upsell endpoints, IgdsBanners, and feed netego prompts for Creator/Business accounts. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_ADS_AI)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureFeedItemJsonFilterHook()
        ensureQuickPromotionFilterHook()
        ensureWaveTIgdsBannerHook()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_BOOST_PROMOTE_UPSELLS)
    }
}

// ── 7. Block Lead-Gen & Instant Ad Forms ─────────────────────────────────────

// ── 8. Hide Creator Fan Club & Subscription Upsells ──────────────────────────

// ── 9. Hide Carrier Free-Mode & Zero-Rating Banners ──────────────────────────

// ── 10. Hide 3D Avatar Prompts & Sticker Nudges ──────────────────────────────

// ── 11. Disable Discover People & Account Chaining (Piko GPL-3.0) ────────────

