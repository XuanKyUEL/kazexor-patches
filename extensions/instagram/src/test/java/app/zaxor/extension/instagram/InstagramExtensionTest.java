package app.zaxor.extension.instagram;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.Assert.*;

public class InstagramExtensionTest {

    @Before
    public void setUp() {
        InstagramSettings.resetForTests();
        InstagramLogger.resetForTest();
        InstagramSignature.setOwnSha256HashesForTest(Collections.<String>emptySet());
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            InstagramSettings.markApplied(f.id);
        }
    }

    @Test
    public void i18nFoldHandlesVietnameseDiacriticsAndDBar() {
        assertEquals("chan quang cao", InstagramI18n.fold("Chặn quảng cáo"));
        assertEquals("thuoc phim an danh", InstagramI18n.fold("Thước phim ẩn danh"));
        assertEquals("dat lai mac dinh", InstagramI18n.fold("Đặt lại mặc định"));
        assertTrue(InstagramI18n.containsFolded("Đổi tên miền liên kết chia sẻ", "doi ten mien"));
    }

    @Test
    public void localizationPurityZeroLeaksAcrossAll57CuratedFeatures() {
        assertEquals(57, InstagramPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        Set<String> prefKeys = new HashSet<>();
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            if (f.prefKey != null) {
                assertTrue("Duplicate prefKey: " + f.prefKey, prefKeys.add(f.prefKey));
            }
            assertNotNull(f.titleVi);
            assertNotNull(f.titleEn);
            assertNotNull(f.descVi);
            assertNotNull(f.descEn);
            assertFalse("Blank VI title: " + f.id, f.titleVi.trim().isEmpty());
            assertFalse("Blank EN title: " + f.id, f.titleEn.trim().isEmpty());
            assertNotEquals("VI/EN identical: " + f.id, f.titleVi, f.titleEn);
            assertEquals("VN diacritic leaked into EN title: " + f.titleEn,
                    f.titleEn.toLowerCase(Locale.US), InstagramI18n.fold(f.titleEn));
            assertEquals("VN diacritic leaked into EN desc: " + f.descEn,
                    f.descEn.toLowerCase(Locale.US), InstagramI18n.fold(f.descEn));
        }
    }

    @Test
    public void masterPauseAndCrashGuardSafeModeWork() {
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        assertTrue(InstagramSettings.setMasterPaused(true));
        assertFalse(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        assertTrue("Build-time restore_trust stays active while paused",
                InstagramSettings.isActive(InstagramPatchFeature.RESTORE_TRUST));
        assertTrue(InstagramSettings.setMasterPaused(false));
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));

        // CrashGuard Safe Mode pauses all optional toggleable hooks
        InstagramLogger.setSafeModeForTest(true);
        assertTrue(InstagramSettings.isMasterPaused());
        assertFalse(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
        InstagramLogger.clearSafeMode();
        assertTrue(InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS));
    }

    @Test
    public void jsonBackupRoundTripRedactsSecretsAndEnforcesStrictAllowlist() {
        InstagramSettings.setLanguage("vi");
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_STORIES, true);
        InstagramSettings.setProxyConfig("SOCKS5", "10.0.0.1", 1080);
        InstagramSettings.setPin("432199");

        String exported = InstagramSettings.exportJson();
        assertTrue(exported.contains("zaxor-instagram-settings"));
        assertFalse("Proxy host leaked!", exported.contains("10.0.0.1"));
        assertFalse("PIN salt/hash leaked!", exported.contains("ig_sensitive_"));
        assertFalse("Master pause must not be exported!", exported.contains(InstagramSettings.KEY_MASTER_PAUSE));
        assertFalse("App Lock grace must not be exported!", exported.contains("ig_app_lock_grace_sec"));

        InstagramSettings.clearPin();
        InstagramSettings.resetAllToDefaults();
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_STORIES, false);
        assertFalse(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_STORIES));
        assertTrue(InstagramSettings.importJson(exported));
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.GHOST_STORIES));
        assertEquals("vi", InstagramSettings.getLanguage());

        // Reject malformed, wrong schema, invalid domain, oversized (>64KB) payloads
        assertFalse(InstagramSettings.importJson(null));
        assertFalse(InstagramSettings.importJson("{bad"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"wrong\",\"version\":1,\"settings\":{}}"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"zaxor-instagram-settings\",\"version\":99,\"settings\":{}}"));
        assertFalse(InstagramSettings.importJson("{\"schema\":\"zaxor-instagram-settings\",\"version\":1,\"settings\":{\"ig_share_domain_value\":\"javascript:alert(1)\"}}"));
        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 70_000; i++) huge.append('a');
        assertFalse(InstagramSettings.importJson(huge.toString()));
    }

    @Test
    public void linkSanitizerAndHardenedExternalUrlSecurityWork() {
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SANITIZE_SHARE_LINKS, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.OPEN_LINKS_EXTERNALLY, true);

        String raw = "Check https://www.instagram.com/reel/AbCd123/?igsh=TRACK1&utm_source=ig_web&img_index=2&fbclid=XYZ";
        assertEquals("Check https://www.instagram.com/reel/AbCd123/?img_index=2",
                InstagramPrivacyAndDmHelpers.cleanLinkText(raw));

        // IG 450+ rotating 4-letter base64 share ID stripping (preserves real 4-letter params like page)
        assertTrue(InstagramPrivacyAndDmHelpers.isRotatingShareId("xqrp", "YWJjZGVmZ2gxMjM0"));
        assertFalse(InstagramPrivacyAndDmHelpers.isRotatingShareId("page", "YWJjZGVmZ2gxMjM0"));
        assertEquals("https://www.instagram.com/p/XYZ123/?img_index=3",
                InstagramPrivacyAndDmHelpers.cleanLinkText(
                        "https://www.instagram.com/p/XYZ123/?xqrp=YWJjZGVmZ2gxMjM0&img_index=3&igsh=ABC"));

        // Scoped tracking param stripping preserves YouTube ?t=, WordPress ?s=, GitLab ?ref= while stripping x.com ?s=&t=
        assertEquals("https://youtu.be/dQw4w9WgXcQ?t=120",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://youtu.be/dQw4w9WgXcQ?t=120&si=TRACK99", true, false));
        assertEquals("https://blog.example.com/?s=android",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://blog.example.com/?s=android&utm_source=ig", true, false));
        assertEquals("https://gitlab.example.com/repo?ref=v2",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://gitlab.example.com/repo?ref=v2&fbclid=ZZZ", true, false));
        assertEquals("https://x.com/user/status/123",
                InstagramPrivacyAndDmHelpers.sanitizeSingleUrl("https://x.com/user/status/123?s=20&t=abc", true, false));

        // External URL unwrapper blocks intent://, javascript:, control chars, 3-hop chains, and URL-confusion attacks
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("intent://evil/#Intent;scheme=app;end"));
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("https://l.instagram.com/?u=javascript%3Aalert(1)"));
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl("https://example.com/a\r\nb"));
        String threeHop = "https://l.instagram.com/?u=https%3A%2F%2Fl.instagram.com%2F%3Fu%3Dhttps%253A%252F%252Fl.instagram.com%252F%253Fu%253Dhttps%25253A%25252F%25252Fevil.tld";
        assertNull(InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(threeHop));
        assertEquals("https://example.com/page",
                InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(
                        "https://l.instagram.com/?u=https%3A%2F%2Fexample.com%2Fpage%3Ffbclid%3D12345&e=AT0"));
        String confusion = "https://trusted.example/docs/l.instagram.com?menu=https%3A%2F%2Fphish.example";
        assertEquals(confusion, InstagramPrivacyAndDmHelpers.unwrapAndValidateExternalUrl(confusion));
    }

    @Test
    public void networkFeedAdsMetaAiAndViewOnceBoundaryPreservationWork() {
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("ad4ad"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("meta_ai_in_feed_unit"));
        assertEquals("zaxor_dropped_unit", InstagramNetworkAndFeedHelpers.replaceFeedItemType("barcelona_in_feed_unit"));
        assertEquals("media_or_ad", InstagramNetworkAndFeedHelpers.replaceFeedItemType("media_or_ad"));

        Object dummyMedia = new Object();
        InstagramNetworkAndFeedHelpers.onMediaParseStart();
        InstagramNetworkAndFeedHelpers.onMediaField("injected");
        assertNull(InstagramNetworkAndFeedHelpers.onMediaParseEnd(dummyMedia));

        // Organic post with benign fields MUST NOT be dropped
        InstagramNetworkAndFeedHelpers.onMediaParseStart();
        InstagramNetworkAndFeedHelpers.onMediaField("caption");
        assertSame(dummyMedia, InstagramNetworkAndFeedHelpers.onMediaParseEnd(dummyMedia));

        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/ads/inject/"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/logging_client_events"));
        assertTrue(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/business/promote/upsell/"));
        assertFalse(InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/inbox/"));
        // Policy guard: View-Once / disappearing visual_threads receipts & screenshot callbacks MUST NOT be blocked!
        assertFalse("View-Once visual_threads item_seen must never be blocked",
                InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/visual_threads/123/item_seen/"));
        assertFalse("View-Once visual_threads expire must never be blocked",
                InstagramNetworkAndFeedHelpers.shouldBlockUriPath("/api/v1/direct_v2/visual_threads/123/expire/"));

        // Pando paid partnership filter preserves flag for outer feed/reels filters
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PAID_PARTNERSHIPS, true);
        assertEquals(Boolean.TRUE,
                InstagramNetworkAndFeedHelpers.filterPandoBoolean("is_paid_partnership".hashCode(), Boolean.TRUE));
        List<Object> dmReels = new ArrayList<>();
        dmReels.add("r1");
        assertSame(dmReels, InstagramNetworkAndFeedHelpers.filterReelsPage(dmReels, "direct_thread"));
        assertSame(dmReels, InstagramNetworkAndFeedHelpers.filterReelsPage(dmReels, "clips_profile"));
    }

    @Test
    public void ownCertStrictSha256CdnAllowlistFilenameSanitizerAndJpegScrubberWork() {
        String validSha256Hex = "3a10c50c18ba937506c2875e9047be74f8fd8b86fae2ff9feaa50a81fcb4c014";
        String otherSha256Hex = "5f3e50f435583c9ae626302a71f7340044087a7e2c60adacfc254205a993e305";
        InstagramSignature.setOwnSha256HashesForTest(Collections.singleton(validSha256Hex));
        assertTrue(InstagramSignature.isOwnCertificate(validSha256Hex));
        assertFalse(InstagramSignature.isOwnCertificate(otherSha256Hex));
        assertTrue(InstagramSignature.areBothOwnCertificate(validSha256Hex, validSha256Hex));
        assertFalse(InstagramSignature.areBothOwnCertificate(validSha256Hex, otherSha256Hex));

        // Meta CDN allowlist prevents SSRF
        assertTrue(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://scontent.cdninstagram.com/v/t51.2885-15/abc.jpg"));
        assertTrue(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://video.fbcdn.net/v/video.mp4"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("http://scontent.cdninstagram.com/cleartext.jpg"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://attacker.tld/huge.mp4"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://l.instagram.com/?u=https%3A%2F%2Fevil.tld"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://scontent.cdninstagram.com:8443/a.jpg"));
        assertFalse(InstagramMediaAndCreationHelpers.isAllowedMetaCdnUrl("https://evil@scontent.cdninstagram.com/a.jpg"));

        // Filename sanitizer blocks path traversal
        String sanitized = InstagramMediaAndCreationHelpers.sanitizeFileToken("../../etc/passwd");
        assertFalse(sanitized.contains("/"));
        assertFalse(sanitized.contains(".."));
        assertFalse(InstagramMediaAndCreationHelpers.sanitizeFileToken(".hidden").startsWith("."));

        // MobileConfig overrides
        assertTrue(InstagramSettings.setMobileConfigOverridesJson("{\"12345\":true,\"0xabc\":42,\"77\":3.5,\"99\":\"hello\"}"));
        assertTrue(InstagramMediaAndCreationHelpers.overrideBoolean(12345L, false));
        assertEquals(42L, InstagramMediaAndCreationHelpers.overrideLong(0xabcL, 1L));
        assertEquals(3.5, InstagramMediaAndCreationHelpers.overrideDouble(77L, 1.0), 0.0001);
        assertEquals("hello", InstagramMediaAndCreationHelpers.overrideString(99L, "orig"));

        // JPEG EXIF/COM scrubber handles ITU-T T.81 repeated 0xFF fill bytes + trims post-EOI trailers
        byte[] jpegWithFillAndExif = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 0x45, 0x78, 0x69, 0x66,
                (byte) 0xFF, (byte) 0xFE, 0x00, 0x04, 0x41, 0x42,
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, 0x11, 0x22, (byte) 0xFF, (byte) 0xD9,
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1, 0x00, 0x04, 0x47, 0x50
        };
        byte[] scrubbed = InstagramMediaAndCreationHelpers.scrubJpegExifGps(jpegWithFillAndExif);
        assertEquals(10, scrubbed.length);

        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STRIP_UPLOAD_EXIF_GPS, true);
        assertNull(InstagramMediaAndCreationHelpers.filterExifValue("GPSLatitude", "10.762622"));
        assertNull(InstagramMediaAndCreationHelpers.filterExifValue("Make", "Xiaomi"));
        assertEquals("6", InstagramMediaAndCreationHelpers.filterExifValue("Orientation", "6"));
    }

    @Test
    public void focusLockProtectsDisableReelsShield() {
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY, true);
        InstagramSettings.activateFocusLockHours(24);
        assertTrue(InstagramSettings.isFocusLockActive());
        assertFalse(InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY, false));
        assertFalse("Master Pause must be refused during Focus Lock", InstagramSettings.setMasterPaused(true));
        assertFalse("Reset must be refused during Focus Lock", InstagramSettings.resetAllToDefaults());
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY));
    }

    private enum FakePresence { ACTIVE, IDLE }
    private enum FakeInboxSection { HEADER, TRAY, THREADS }

    @Test
    public void curatedGhostPlaybackAppearanceAndAntiRevokeWork() {
        // Presence ACTIVE -> IDLE spoof
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_ONLINE_STATUS, true);
        assertEquals(FakePresence.IDLE, InstagramPrivacyAndDmHelpers.spoofPresenceStatus(FakePresence.ACTIVE));

        // Direct Inbox Notes TRAY filter
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_NOTES_TRAY, true);
        Object[] filteredSecs = InstagramPrivacyAndDmHelpers.filterInboxSections(
                new FakeInboxSection[]{FakeInboxSection.HEADER, FakeInboxSection.TRAY, FakeInboxSection.THREADS});
        assertEquals(2, filteredSecs.length);

        // AMOLED pure black color replacement
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.AMOLED_PURE_BLACK, true);
        assertEquals(0xFF000000, InstagramAppearanceAndSystemHelpers.filterAmoledColor(0xFF0C1014));

        // Playback, Story, Double-Tap, Developer, Live heartbeat gates
        assertTrue(InstagramMediaAndCreationHelpers.isDeveloperOptionsUnlocked());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STOP_VIDEO_LOOPING, true);
        assertFalse(InstagramAppearanceAndSystemHelpers.filterVideoLooping(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_VIDEO_AUTOPLAY, true);
        assertFalse(InstagramAppearanceAndSystemHelpers.filterVideoAutoplay(true));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.STOP_STORY_AUTO_ADVANCE, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldHoldStoryAdvance());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.DISABLE_DOUBLE_TAP_LIKE, true);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldBlockDoubleTapLike());
        assertNull(InstagramAppearanceAndSystemHelpers.filterDoubleTapAction(new Object()));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_LIVE, true);
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHoldLiveHeartbeat("12345"));

        // MARK_READ_AFTER_REPLY single-use mutation->Tigon permit
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.GHOST_DM_SEEN, true);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.MARK_READ_AFTER_REPLY, true);
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());
        InstagramPrivacyAndDmHelpers.onDmReplySent();
        assertFalse(InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHidden());
        assertFalse(InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());
        assertTrue(InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork());

        // Tap-to-play scroll-vs-tap discrimination
        InstagramAppearanceAndSystemHelpers.resetTouchStateForTests();
        long t0 = System.currentTimeMillis();
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 100f, 500f, t0);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_MOVE, 100f, 380f, t0 + 40L);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 100f, 200f, t0 + 90L);
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldHoldAutoplayStart("auto"));
        long tapNow = System.currentTimeMillis();
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 200f, 400f, tapNow);
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_UP, 204f, 403f, tapNow + 60L);
        assertFalse(InstagramAppearanceAndSystemHelpers.shouldHoldAutoplayStart("auto"));

        // Keep stories playing on zoom
        InstagramAppearanceAndSystemHelpers.resetStoryZoomForTests();
        InstagramAppearanceAndSystemHelpers.resetTouchStateForTests();
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.KEEP_STORIES_PLAYING_ON_ZOOM, true);
        long now = System.currentTimeMillis();
        InstagramAppearanceAndSystemHelpers.onTouchCoords(android.view.MotionEvent.ACTION_DOWN, 100f, 100f, now);
        InstagramAppearanceAndSystemHelpers.onStoryViewerPaused("tapped");
        assertTrue(InstagramAppearanceAndSystemHelpers.shouldKeepStoryPlayingOnZoom());
        InstagramAppearanceAndSystemHelpers.onStoryViewerResumed();
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterStoryZoomDragging(1));

        // Gallery GPS hide, Bottom space removal, Translated x86 guard, Follows-You label
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS, true);
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideGalleryItemLocation());
        assertTrue(InstagramPrivacyAndDmHelpers.shouldHideExifLocation());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.REMOVE_BOTTOM_SPACE, true);
        assertEquals(0, InstagramAppearanceAndSystemHelpers.filterGuessedNavBarHeight(126));
        assertFalse(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[]{"arm64-v8a", "armeabi-v7a"}));
        assertTrue(InstagramAppearanceAndSystemHelpers.isTranslatedArmOnX86("arm64", new String[]{"x86_64", "x86", "arm64-v8a"}));
        InstagramSettings.setLanguage("en");
        assertEquals("Follows you", InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(Boolean.TRUE, Boolean.FALSE));
        assertEquals("Mutual", InstagramAppearanceAndSystemHelpers.computeFriendshipLabel(Boolean.TRUE, Boolean.TRUE));

        // Anti-revoke DM archival strictly excludes vanish/ephemeral messages
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.SAVE_DELETED_DM_MESSAGES, true);
        InstagramWaveTSupersetHelpers.clearSavedDeletedMessages();
        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage("t1", "item_vanish", "alice", "secret", true);
        assertFalse(InstagramWaveTSupersetHelpers.onDmUnsendEvent("t1", "item_vanish"));
        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage("t1", "item_99", "alice", "hello world");
        InstagramWaveTSupersetHelpers.observeDmUnsendNetworkPath("/api/v1/direct_v2/threads/t1/items/item_99/delete/");
        assertEquals(1, InstagramWaveTSupersetHelpers.getSavedDeletedMessages().size());
        assertTrue(InstagramWaveTSupersetHelpers.getSavedDeletedMessagesSummary().contains("alice"));
        InstagramWaveTSupersetHelpers.clearSavedDeletedMessages();

        // Presets work cleanly with curated 57 features
        InstagramSettings.applyPreset("ghost");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS));
        InstagramSettings.applyPreset("clean");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.HIDE_THREADS_CROSSPOSTS));
        InstagramSettings.applyPreset("creator");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.UPLOAD_FULL_QUALITY_VIDEO));
        InstagramSettings.applyPreset("focus");
        assertTrue(InstagramSettings.isFeatureEnabled(InstagramPatchFeature.DISABLE_REELS_COMPLETELY));
    }
}
