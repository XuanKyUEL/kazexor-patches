// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive logic, EXIF scrubber, URL sanitizer, DCIM, promo, SQLite tokenizer, duplicate hash & PBKDF2 security tests

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosExtensionLogicTest {

    private InMemoryPrefs mockPrefs;

    private enum FakeCategory { MONETIZATION, GTM, FREE_FEATURES, BACKUP, GNP_IN_APP, URGENT_PRIVACY_LEGAL, BROKEN_STATE }
    private enum FakeSurface { ALL_PHOTOS_GRID, ASK_PHOTOS, MY_FITS }

    @Before
    public void setUp() {
        mockPrefs = new InMemoryPrefs();
        PhotosSettings.resetForTesting(mockPrefs);
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void testFeatureCountAndUniqueIds() {
        assertEquals(33, PhotosPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            assertEquals(f, PhotosPatchFeature.fromId(f.id));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
        }
    }

    @Test
    public void testDcimCameraFolderSeparation() {
        assertEquals(1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_001.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Restored/old.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/mars_files/secret.jpg"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.ONLY_REAL_CAMERA_DCIM, false);
        assertEquals(-1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/shot.png"));
    }

    @Test
    public void testPromoSuppressionPreservesLegalAndBrokenState() {
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.URGENT_PRIVACY_LEGAL, "privacy_notice", FakeSurface.ALL_PHOTOS_GRID));
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.BROKEN_STATE, "storage_full_warning", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.GTM, "ask_photos_banner", FakeSurface.ASK_PHOTOS));
        assertTrue(PhotosHooks.shouldSuppressPromo(FakeCategory.FREE_FEATURES, "print_photobook_offer", FakeSurface.ALL_PHOTOS_GRID));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.HIDE_STORAGE_PROMOS, false);
        assertFalse(PhotosHooks.shouldSuppressPromo(FakeCategory.MONETIZATION, "google_one_upsell", FakeSurface.ALL_PHOTOS_GRID));
    }

    @Test
    public void testShareUrlSanitizer() {
        String dirty = "Check out (https://photos.app.goo.gl/abc123?utm_source=android&si=xyz99&key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.";
        String clean = PhotosHooks.sanitizeTextUrls(dirty);
        assertEquals("Check out (https://photos.app.goo.gl/abc123?key=keepMe#top) and HTTPS://example.com/#/album?utm_source=x.", clean);

        assertEquals("https://photos.google.com/share/AF1Qip",
                PhotosHooks.sanitizeSingleUrl("https://photos.google.com/share/AF1Qip?fbclid=123&gclid=456&utm_campaign=x"));
        assertEquals("https://github.com/org/repo?ref=main",
                PhotosHooks.sanitizeSingleUrl("https://github.com/org/repo?ref=main"));
    }

    @Test
    public void testExifScrubberStripsExifGpsXmpAndPostEoiWhilePreservingIccAndScan() throws Exception {
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] app0 = "JFIF\u0000\u0001\u0001\u0000\u0000\u0001\u0000\u0001\u0000\u0000".getBytes(StandardCharsets.ISO_8859_1);
        writeSegment(jpeg, 0xE0, app0);
        byte[] exif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exif);
        writeSegment(jpeg, 0xE1, "http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta/>".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xE2, "ICC_PROFILE\u0000\u0001\u0001XYZ".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xFE, "Camera Serial 99999".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, 0x33, (byte) 0xFF, 0x00, 0x44, (byte) 0xFF, (byte) 0xD9});
        jpeg.write("ftypmp42FAKEVIDEO".getBytes(StandardCharsets.ISO_8859_1));

        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(jpeg.toByteArray());
        assertTrue(res.report.validJpeg);
        assertTrue(res.report.hasExif);
        assertTrue(res.report.hasGpsTag);
        assertTrue(res.report.hasXmp);
        assertTrue(res.report.hasComment);
        assertTrue(res.report.hasPostEoiTrailer);
        assertNotNull(res.cleanedBytes);

        PhotosExifScrubber.ScrubResult verify = PhotosExifScrubber.inspectAndScrub(res.cleanedBytes);
        assertTrue(verify.report.validJpeg);
        assertFalse(verify.report.hasExif);
        assertFalse(verify.report.hasGpsTag);
        assertFalse(verify.report.hasXmp);
        assertFalse(verify.report.hasComment);
        assertFalse(verify.report.hasPostEoiTrailer);
        String cleanedAscii = new String(res.cleanedBytes, StandardCharsets.ISO_8859_1);
        assertTrue(cleanedAscii.contains("ICC_PROFILE"));
        assertFalse(cleanedAscii.contains("Camera Serial"));
        assertFalse(cleanedAscii.contains("ftypmp42"));
    }

    private static void writeSegment(ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        int len = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((len >> 8) & 0xFF);
        out.write(len & 0xFF);
        out.write(payload);
    }

    @Test
    public void testJsonBackupExcludesSecurityKeysAndPreservesAppLockOnReset() {
        assertTrue(PhotosAppLock.setCustomPin("2468"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        PhotosSettings.setViewerBrightnessPct(95);
        PhotosSettings.setLanguage("vi");

        String json = PhotosSettings.exportJson();
        assertFalse(json.contains(PhotosSettings.KEY_PIN_HASH));
        assertFalse(json.contains("biometric_app_lock"));
        assertFalse(json.contains("privacy_recents_shield"));
        assertTrue(json.contains("95"));

        String tampered = "{\"schema\":\"kazexor-photos-x0r-v1\",\"booleans\":{\"feat_biometric_app_lock\":false,\"feat_amoled_dark_theme\":false},\"integers\":{\"photos_viewer_brightness_pct\":999},\"strings\":{\"photos_language\":\"ckb\"}}";
        assertTrue(PhotosSettings.importJson(tampered));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertEquals(100, PhotosSettings.getViewerBrightnessPct());
        assertFalse(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));
        assertEquals("ckb", PhotosSettings.getLanguage());

        PhotosSettings.resetNonSecurityDefaults();
        assertTrue(PhotosAppLock.hasCustomPin());
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue(PhotosSettings.isFeatureToggledOn(PhotosPatchFeature.AMOLED_DARK_THEME));
    }

    @Test
    public void testMasterPauseImmunityAndPbkdf2Verification() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, true);
        PhotosSettings.setMasterPaused(true);
        assertTrue(PhotosSettings.isFeatureActive(PhotosPatchFeature.BIOMETRIC_APP_LOCK));
        assertFalse(PhotosSettings.isFeatureActive(PhotosPatchFeature.HIDE_STORAGE_PROMOS));

        String hash = PhotosAppLock.hashPinPbkdf2("135790");
        assertNotNull(hash);
        assertTrue(PhotosAppLock.verifyPinHash("135790", hash));
        assertFalse(PhotosAppLock.verifyPinHash("135791", hash));
    }

    @Test
    public void testExifScrubberOverflowProgressiveAndTruncatedJpegSecurity() throws Exception {
        ByteArrayOutputStream crafted = new ByteArrayOutputStream();
        crafted.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] badExif = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x7F,
                0x00, 0x00
        };
        writeSegment(crafted, 0xE1, badExif);
        writeSegment(crafted, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        crafted.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r1 = PhotosExifScrubber.inspectAndScrub(crafted.toByteArray());
        assertTrue(r1.report.validJpeg);
        assertTrue(r1.report.hasExif);
        assertFalse(r1.report.hasGpsTag);

        ByteArrayOutputStream prog = new ByteArrayOutputStream();
        prog.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x10, 0x20});
        writeSegment(prog, 0xFE, "HiddenAfterSos".getBytes(StandardCharsets.ISO_8859_1));
        writeSegment(prog, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        prog.write(new byte[]{0x30, 0x40, (byte) 0xFF, (byte) 0xD9});
        PhotosExifScrubber.ScrubResult r2 = PhotosExifScrubber.inspectAndScrub(prog.toByteArray());
        assertTrue(r2.report.validJpeg);
        assertTrue(r2.report.hasComment);
        assertFalse(new String(r2.cleanedBytes, StandardCharsets.ISO_8859_1).contains("HiddenAfterSos"));

        PhotosExifScrubber.ScrubResult r3 = PhotosExifScrubber.inspectAndScrub(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xFF});
        assertFalse(r3.report.validJpeg);
        assertNull(r3.cleanedBytes);
    }

    @Test
    public void testLoggerRedactionAndDiacriticSearch() {
        String raw = "Auth failed for user@example.com with Bearer ya29.secret_token_12345\n"
                + "Cookie: SID=abc111; HSID=def222; SAPISID=ghi333\n"
                + "Failed reading /storage/emulated/0/DCIM/Camera/passport.jpg";
        String red = PhotosLogger.redact(raw);
        assertFalse(red.contains("user@example.com"));
        assertFalse(red.contains("secret_token"));
        assertFalse(red.contains("SID=abc111"));
        assertFalse(red.contains("SAPISID=ghi333"));
        assertFalse(red.contains("passport.jpg"));

        assertEquals("xoa exif & toa do gps", PhotosI18n.normalizeSearch("Xóa EXIF & tọa độ GPS"));
    }

    @Test
    public void testTimelineFolderFilterAndUploadPhotosOnlyGuard() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_BLOCKLIST);
        PhotosTimelineFilter.addFolder("Screenshots");
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Screenshots/shot.png"));
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("/storage/emulated/0/DCIM/Camera/IMG_01.jpg"));

        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        assertTrue(PhotosHooks.shouldShowFolderInTimeline("Screenshots"));
        assertFalse(PhotosHooks.shouldShowFolderInTimeline("WhatsApp Images"));

        // Upload photos only is OFF by default so 4K video uploads are never blocked
        assertFalse(PhotosHooks.shouldSkipVideoBackup("video/mp4"));
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.UPLOAD_PHOTOS_ONLY, true);
        assertTrue(PhotosHooks.shouldSkipVideoBackup("video/mp4"));
        assertTrue(PhotosHooks.shouldSkipVideoBackup("/DCIM/Camera/VID_4K_60FPS.mp4"));
        assertFalse(PhotosHooks.shouldSkipVideoBackup("image/jpeg"));
    }

    @Test
    public void testTimelineSqlRewriterV83Hardening() {
        String folderSql = "SELECT * FROM media JOIN local_media ON media.dedup_key = local_media.dedup_key WHERE local_media.bucket_id = 12345";
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery(folderSql));
        assertEquals(folderSql, PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(folderSql, java.util.Collections.singleton("999")));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM memories WHERE state = 0"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM edits WHERE status = 1"));

        String v83Timeline = "SELECT * FROM media WHERE media.is_deleted = 0 AND burst_media.bucket_id IS NULL "
                + "AND (media.owner_package_name IN('com.android.systemui') OR media.has_local = 1) "
                + "AND NOT owner_package_name IN('com.hidden.app') AND local_media.in_camera_folder = 1";
        Set<String> customOnly = new HashSet<>(java.util.Arrays.asList("123456"));
        String rewritten = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(v83Timeline, customOnly);
        assertTrue(rewritten.contains("0=1 AND media.owner_package_name IN("));
        assertTrue(rewritten.contains("NOT owner_package_name IN("));
        assertFalse(rewritten.contains(" OR media.has_local = 1"));
        assertTrue(rewritten.contains("local_media.bucket_id IN (123456)"));
        assertTrue(rewritten.contains("media.has_local = 0"));

        assertFalse(PhotosTimelineSqlRewriter.isSafeBucketId("123; DROP TABLE media"));
        assertTrue(PhotosTimelineSqlRewriter.isSafeBucketId("-1739773001"));
        assertEquals(
                PhotosTimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID,
                PhotosTimelineSqlRewriter.computeMediaStoreBucketId("/storage/emulated/0/DCIM/Camera")
        );

        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE bucket_id=99"));
        assertTrue(PhotosTimelineSqlRewriter.isFolderQuery("SELECT * FROM media WHERE local_media.bucket_id IN(1,2)"));
        String notParenSql = "SELECT * FROM media WHERE media.is_deleted = 0 AND is_hidden = 0 "
                + "AND NOT (media.owner_package_name IN('com.hidden')) "
                + "AND local_media.in_camera_folder=1 AND +local_in_camera_folder = 1";
        String notParenOut = PhotosTimelineSqlRewriter.rewriteTimelineSqlQuery(notParenSql, customOnly);
        assertTrue(notParenOut.contains("NOT (media.owner_package_name IN('com.hidden'))"));
        assertTrue(notParenOut.contains("local_media.bucket_id IN (123456)"));
        assertTrue(notParenOut.contains("+local_in_camera_folder = -1"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
        PhotosTimelineFilter.setMode(PhotosTimelineFilter.MODE_ALLOWLIST);
        PhotosTimelineFilter.setConfiguredFolders(customOnly);
        String hookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue(hookOut.contains("local_media.bucket_id IN (123456)"));
        PhotosTimelineFilter.setConfiguredFolders(java.util.Collections.singleton("Screenshots"));
        String namedHookOut = PhotosHooks.rewriteTimelineSql(v83Timeline);
        assertTrue(namedHookOut.contains("local_media.bucket_id IN ("));
    }

    @Test
    public void testDuplicateInspectorExifPreviewDimmerAndCacheMemTrim() throws Exception {
        PhotosWaveVController.resetForTesting();

        // 1. Local Duplicate Photo SHA-256 Inspector
        String h1 = PhotosWaveVController.sha256Hex("photo-payload-A".getBytes(StandardCharsets.UTF_8));
        String h2 = PhotosWaveVController.sha256Hex("photo-payload-B".getBytes(StandardCharsets.UTF_8));
        java.util.List<PhotosWaveVController.MediaItem> items = java.util.Arrays.asList(
                new PhotosWaveVController.MediaItem(1L, "IMG_1.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(2L, "IMG_1_copy.jpg", 204800L, h1),
                new PhotosWaveVController.MediaItem(3L, "IMG_2.jpg", 204800L, h2),
                new PhotosWaveVController.MediaItem(4L, "IMG_3.jpg", 99999L, h1)
        );
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER, true);
        PhotosWaveVController.DuplicateScanResult dupOn = PhotosWaveVController.scanDuplicateCandidates(items);
        assertTrue(dupOn.featureActive);
        assertEquals(1, dupOn.groups.size());
        assertEquals(204800L, dupOn.totalReclaimableBytes);
        String dupReport = PhotosWaveVController.formatDuplicateScanReport(dupOn, false);
        assertTrue(dupReport.contains("IMG_1.jpg"));
        assertTrue(dupReport.contains("200.0 KB"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHOTOS_DUPLICATE_HASH_SCANNER, false);
        PhotosWaveVController.DuplicateScanResult dupOff = PhotosWaveVController.scanDuplicateCandidates(items);
        assertFalse(dupOff.featureActive);
        assertTrue(dupOff.groups.isEmpty());

        // 2. EXIF Privacy Preview (owned by EXIF_PRIVACY_SCRUBBER)
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] exifWithGps = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A, 0x00, 0x00, 0x00
        };
        writeSegment(jpeg, 0xE1, exifWithGps);
        writeSegment(jpeg, 0xDA, new byte[]{0x01, 0x01, 0x00, 0x00, 0x3F, 0x00});
        jpeg.write(new byte[]{0x11, 0x22, (byte) 0xFF, (byte) 0xD9});

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER, true);
        PhotosWaveVController.PrivacyAuditSummary auditOn = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertTrue(auditOn.featureActive);
        assertTrue(auditOn.hasRisk);
        assertTrue(auditOn.hasGps);
        assertTrue(auditOn.hasExif);
        assertTrue(auditOn.badgeLabelEn.contains("GPS"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.EXIF_PRIVACY_SCRUBBER, false);
        PhotosWaveVController.PrivacyAuditSummary auditOff = PhotosWaveVController.auditJpegPrivacy(jpeg.toByteArray());
        assertFalse(auditOff.featureActive);

        // 3. OLED Night Dimmer helper
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.OLED_NIGHT_DIMMER, true);
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, true) > 80);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, true));
        assertTrue(PhotosWaveVController.resolveViewerDimmerAlpha(40, 14, false) > 80);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.OLED_NIGHT_DIMMER, false);
        assertEquals(0, PhotosWaveVController.resolveViewerDimmerAlpha(40, 22, false));

        // 4. Low-Memory Expired Thumbnail Cache Trim (owned by CACHE_DIAGNOSTICS_CLEANER)
        java.nio.file.Path tmpCache = java.nio.file.Files.createTempDirectory("photos_thumb_guard_test");
        try {
            java.io.File thumbDir = new java.io.File(tmpCache.toFile(), "glide_thumb_cache");
            assertTrue(thumbDir.mkdirs());
            java.io.File oldThumb = new java.io.File(thumbDir, "old.jpg");
            java.nio.file.Files.write(oldThumb.toPath(), new byte[1024]);
            assertTrue(oldThumb.setLastModified(System.currentTimeMillis() - 48L * 60L * 60L * 1000L));

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER, false);
            assertFalse(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            assertEquals(0L, PhotosWaveVController.trimExpiredThumbnails(tmpCache.toFile(), System.currentTimeMillis(), 3600_000L));
            assertTrue(oldThumb.exists());

            PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.CACHE_DIAGNOSTICS_CLEANER, true);
            assertTrue(PhotosWaveVController.shouldTrimAtLevel(android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
            long reclaimed = PhotosWaveVController.trimExpiredThumbnails(tmpCache.toFile(), System.currentTimeMillis(), 3600_000L);
            assertEquals(1024L, reclaimed);
            assertFalse(oldThumb.exists());
            assertTrue(PhotosWaveVController.getTotalTrimmedBytes() >= 1024L);
        } finally {
            java.io.File td = new java.io.File(tmpCache.toFile(), "glide_thumb_cache");
            java.io.File f = new java.io.File(td, "old.jpg");
            f.delete();
            td.delete();
            tmpCache.toFile().delete();
        }
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String def) { Object v = data.get(key); return v instanceof String ? (String) v : def; }
        @Override public Set<String> getStringSet(String key, Set<String> def) { return def; }
        @Override public int getInt(String key, int def) { Object v = data.get(key); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String key, long def) { Object v = data.get(key); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String key, float def) { Object v = data.get(key); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String key, boolean def) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean cleared;
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { cleared = true; return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (cleared) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                }
            };
        }
    }
}
