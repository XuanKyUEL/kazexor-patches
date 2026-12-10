/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosDeviceProfileEngineTest.java
// Java / JUnit 4 / Exhaustive clean-room tests for PhotosDeviceProfileEngine, generation isolation & Build/PackageManager bridges

package app.zaxor.extension.photos;

import android.content.SharedPreferences;
import android.content.pm.FeatureInfo;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PhotosDeviceProfileEngineTest {

    private MapPrefs mockPrefs;

    @Before
    public void setUp() {
        mockPrefs = new MapPrefs();
        PhotosSettings.resetForTesting(mockPrefs);
        PhotosSettings.markApplied(PhotosPatchFeature.DEVICE_PROFILE_SPOOF.id);
    }

    @Test
    public void testProfileNormalizationAndAliases() {
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId(null));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId(""));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId("auto"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId("auto_4k"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId("pixel_xl_4k"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_XL, PhotosDeviceProfileEngine.normalizeProfileId("MARLIN"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_XL, PhotosDeviceProfileEngine.normalizeProfileId("pixel_xl"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_5, PhotosDeviceProfileEngine.normalizeProfileId("pixel_5"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_5, PhotosDeviceProfileEngine.normalizeProfileId("redfin"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL, PhotosDeviceProfileEngine.normalizeProfileId("pixel_9_pro_xl"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL, PhotosDeviceProfileEngine.normalizeProfileId("komodo"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_STOCK, PhotosDeviceProfileEngine.normalizeProfileId("stock"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_STOCK, PhotosDeviceProfileEngine.normalizeProfileId("off"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_STOCK, PhotosDeviceProfileEngine.normalizeProfileId("disabled"));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosDeviceProfileEngine.normalizeProfileId("unknown_device"));

        // Default unconfigured profile must auto-lock directly to Pixel XL 4K Original
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosSettings.getDeviceProfile());
        assertEquals("Pixel XL", PhotosHooks.resolveDeviceModel("SM-S928B"));
        assertEquals("marlin", PhotosHooks.resolveDeviceCodename("e3q"));
        assertEquals("Auto · Pixel XL 4K", PhotosDeviceProfileEngine.formatShortBadge(false));
        assertEquals("Tự động · Pixel XL 4K", PhotosDeviceProfileEngine.formatShortBadge(true));
        assertTrue(PhotosDeviceProfileEngine.formatDiagnosticLine().contains("4K Original"));
    }

    @Test
    public void testPixelXlBuildIdentityAndStrictGenerationIsolation() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_XL);

        assertEquals("Google", PhotosHooks.resolveDeviceManufacturer("Samsung"));
        assertEquals("google", PhotosHooks.resolveDeviceBrand("samsung"));
        assertEquals("Pixel XL", PhotosHooks.resolveDeviceModel("SM-S928B"));
        assertEquals("marlin", PhotosHooks.resolveDeviceCodename("e3q"));
        assertEquals("marlin", PhotosHooks.resolveDeviceProduct("e3qxxx"));
        assertEquals("google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
                PhotosHooks.resolveDeviceFingerprint("samsung/e3qxxx/e3q:15/AP3A/1:user/release-keys"));
        assertEquals("QP1A.191005.007.A3", PhotosHooks.resolveDeviceBuildId("AP3A.250101.001"));
        assertEquals("release-keys", PhotosHooks.resolveDeviceBuildTags("test-keys"));
        assertEquals("user", PhotosHooks.resolveDeviceBuildType("userdebug"));

        // Pixel XL MUST grant 2016 / Nexus preload & core Pixel experience
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL,
                        "com.google.android.apps.photos.NEXUS_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL,
                        "com.google.android.apps.photos.nexus_preload"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL,
                        "com.google.android.apps.photos.PIXEL_2016_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL,
                        "com.google.android.feature.PIXEL_EXPERIENCE"));
        assertTrue(PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.NEXUS_PRELOAD"));
        assertTrue(PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.PIXEL_2016_PRELOAD", 0));

        // Pixel XL MUST explicitly SUPPRESS 2017..2026+ & Tablet/Fold flags to prevent downgrade on real Pixels
        String[] suppressed = {
                "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE",
                "com.google.android.apps.photos.PIXEL_2021_EXPERIENCE",
                "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE",
                "com.google.android.apps.photos.PIXEL_2025_EXPERIENCE",
                "com.google.android.apps.photos.PIXEL_2026_EXPERIENCE",
                "com.google.android.feature.PIXEL_2023_EXPERIENCE",
                "com.google.android.feature.PIXEL_TABLET_2023_EXPERIENCE",
                "com.google.android.feature.PIXEL_FOLD_2023_EXPERIENCE"
        };
        for (String flag : suppressed) {
            assertEquals("Expected SUPPRESS for " + flag,
                    PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                    PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL, flag));
            assertFalse(PhotosHooks.evaluateSystemFeature(null, flag));
        }

        // Unrelated Android hardware/software features MUST delegate untouched
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.DELEGATE_STOCK,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_XL,
                        "android.hardware.camera.any"));
    }

    @Test
    public void testPixel5AndPixel9ProXlGenerationBounds() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);

        // Pixel 5: grants 2017..2020, suppresses 2016/NEXUS and 2021+
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_5);
        assertEquals("Pixel 5", PhotosHooks.resolveDeviceModel("Galaxy S24"));
        assertEquals("redfin", PhotosHooks.resolveDeviceCodename("e3q"));
        assertEquals("UP1A.231105.001", PhotosHooks.resolveDeviceBuildId("ORIG"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.apps.photos.NEXUS_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.apps.photos.PIXEL_2016_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.apps.photos.PIXEL_2019_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.apps.photos.PIXEL_2021_EXPERIENCE"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_5,
                        "com.google.android.feature.PIXEL_2024_EXPERIENCE"));

        // Pixel 9 Pro XL: grants 2017..2024, suppresses 2016/NEXUS and 2025+
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL);
        assertEquals("Pixel 9 Pro XL", PhotosHooks.resolveDeviceModel("Galaxy S24"));
        assertEquals("komodo", PhotosHooks.resolveDeviceProduct("e3q"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_9_PRO_XL,
                        "com.google.android.apps.photos.PIXEL_2016_PRELOAD"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.GRANT,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_9_PRO_XL,
                        "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE"));
        assertEquals(PhotosDeviceProfileEngine.CapabilityDecision.SUPPRESS,
                PhotosDeviceProfileEngine.evaluateCapability(PhotosDeviceProfileEngine.SPEC_PIXEL_9_PRO_XL,
                        "com.google.android.apps.photos.PIXEL_2025_EXPERIENCE"));
    }

    @Test
    public void testStockToggleOffAndMasterPausePassthrough() {
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_STOCK);
        assertNull(PhotosDeviceProfileEngine.activeSpecOrNull());
        assertEquals("Galaxy S24", PhotosHooks.resolveDeviceModel("Galaxy S24"));
        assertEquals("samsung", PhotosHooks.resolveDeviceBrand("samsung"));

        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_XL);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, false);
        assertNull(PhotosDeviceProfileEngine.activeSpecOrNull());
        assertEquals("Galaxy S24", PhotosHooks.resolveDeviceModel("Galaxy S24"));

        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        PhotosSettings.setMasterPaused(true);
        assertNull(PhotosDeviceProfileEngine.activeSpecOrNull());
        assertEquals("Galaxy S24", PhotosHooks.resolveDeviceModel("Galaxy S24"));
    }

    @Test
    public void testFeatureArrayFilterRemovesConflictingAndInjectsWithoutDuplicates() {
        FeatureInfo cam = new FeatureInfo();
        cam.name = "android.hardware.camera.any";
        FeatureInfo pixel2024 = new FeatureInfo();
        pixel2024.name = "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE";
        FeatureInfo tablet = new FeatureInfo();
        tablet.name = "com.google.android.feature.PIXEL_TABLET_2023_EXPERIENCE";
        FeatureInfo existingExp = new FeatureInfo();
        existingExp.name = "com.google.android.feature.PIXEL_EXPERIENCE";

        FeatureInfo[] filtered = PhotosDeviceProfileEngine.filterFeatureArray(
                new FeatureInfo[]{cam, pixel2024, tablet, existingExp},
                PhotosDeviceProfileEngine.SPEC_PIXEL_XL
        );
        Set<String> names = new HashSet<>();
        for (FeatureInfo fi : filtered) {
            assertNotNull(fi);
            assertTrue("Duplicate feature injected: " + fi.name, names.add(fi.name));
        }
        assertTrue(names.contains("android.hardware.camera.any"));
        assertTrue(names.contains("com.google.android.feature.PIXEL_EXPERIENCE"));
        assertTrue(names.contains("com.google.android.apps.photos.NEXUS_PRELOAD"));
        assertTrue(names.contains("com.google.android.apps.photos.PIXEL_2016_PRELOAD"));
        assertFalse(names.contains("com.google.android.apps.photos.PIXEL_2024_EXPERIENCE"));
        assertFalse(names.contains("com.google.android.feature.PIXEL_TABLET_2023_EXPERIENCE"));

        // Null PackageManager must fail safely to empty array
        assertEquals(0, PhotosHooks.filterAvailableSystemFeatures(null).length);
    }

    @Test
    public void testParsePixelGenerationYearEdgeCases() {
        assertEquals(2016, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.apps.photos.PIXEL_2016_PRELOAD"));
        assertEquals(2020, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE"));
        assertEquals(2026, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.feature.PIXEL_2026_EXPERIENCE"));
        assertEquals(-1, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.feature.PIXEL_EXPERIENCE"));
        assertEquals(-1, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.apps.photos.PIXEL_2015_PRELOAD"));
        assertEquals(-1, PhotosDeviceProfileEngine.parsePixelGenerationYear("com.google.android.apps.photos.PIXEL_20201_BAD"));
        assertEquals(-1, PhotosDeviceProfileEngine.parsePixelGenerationYear("android.hardware.bluetooth"));
        assertEquals(-1, PhotosDeviceProfileEngine.parsePixelGenerationYear(null));
    }

    @Test
    public void testJsonBackupTelemetryAndBadges() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_5);
        assertEquals("Pixel 5 · Saver", PhotosDeviceProfileEngine.formatShortBadge(false));
        assertEquals("Pixel 5 · Tiết kiệm", PhotosDeviceProfileEngine.formatShortBadge(true));

        PhotosHooks.resolveDeviceModel("StockPhone");
        PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE");
        PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE");
        assertTrue(PhotosDeviceProfileEngine.getBuildRewriteCount() >= 1);
        assertTrue(PhotosDeviceProfileEngine.getFeatureGrantCount() >= 1);
        assertTrue(PhotosDeviceProfileEngine.getFeatureSuppressCount() >= 1);
        String diag = PhotosDeviceProfileEngine.formatDiagnosticLine();
        assertTrue(diag.contains("pixel_5"));
        assertTrue(diag.contains("redfin"));

        String exported = PhotosSettings.exportJson();
        assertTrue(exported.contains(PhotosSettings.KEY_DEVICE_PROFILE));
        assertTrue(exported.contains("pixel_5"));

        String importedJson = "{\"schema\":\"kazexor-photos-x0r-v1\",\"strings\":{\"photos_device_profile\":\"pixel_9_pro_xl\"}}";
        assertTrue(PhotosSettings.importJson(importedJson));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL, PhotosSettings.getDeviceProfile());

        // Invalid imported value falls back cleanly to auto (Auto Pixel XL 4K)
        String invalidJson = "{\"schema\":\"kazexor-photos-x0r-v1\",\"strings\":{\"photos_device_profile\":\"malicious_profile\"}}";
        assertTrue(PhotosSettings.importJson(invalidJson));
        assertEquals(PhotosDeviceProfileEngine.PROFILE_AUTO, PhotosSettings.getDeviceProfile());
    }

    @Test
    public void testVolatileCacheInvalidatesImmediatelyOnEveryStateTransition() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_AUTO);
        assertEquals("Pixel XL", PhotosHooks.resolveDeviceModel("SM-S928B"));

        // Switching profile invalidates cached spec immediately
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_PIXEL_5);
        assertEquals("Pixel 5", PhotosHooks.resolveDeviceModel("SM-S928B"));

        // Toggling feature OFF invalidates cache immediately -> stock passthrough
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, false);
        assertEquals("SM-S928B", PhotosHooks.resolveDeviceModel("SM-S928B"));

        // Toggling back ON + Master Pause ON invalidates cache immediately
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        assertEquals("Pixel 5", PhotosHooks.resolveDeviceModel("SM-S928B"));
        PhotosSettings.setMasterPaused(true);
        assertEquals("SM-S928B", PhotosHooks.resolveDeviceModel("SM-S928B"));
        PhotosSettings.setMasterPaused(false);
        assertEquals("Pixel 5", PhotosHooks.resolveDeviceModel("SM-S928B"));

        // Reset restores Auto Pixel XL 4K immediately
        PhotosSettings.resetNonSecurityDefaults();
        assertEquals("Pixel XL", PhotosHooks.resolveDeviceModel("SM-S928B"));
    }

    @Test
    public void testConcurrentHotPathStressWithLiveProfileSwitching() throws Exception {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.DEVICE_PROFILE_SPOOF, true);
        PhotosSettings.setDeviceProfile(PhotosDeviceProfileEngine.PROFILE_AUTO);

        int threads = 8;
        int iterationsPerThread = 10_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        AtomicReference<Throwable> failure = new AtomicReference<>();

        String[] profiles = {
                PhotosDeviceProfileEngine.PROFILE_AUTO,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_XL,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_5,
                PhotosDeviceProfileEngine.PROFILE_PIXEL_9_PRO_XL,
                PhotosDeviceProfileEngine.PROFILE_STOCK
        };

        for (int t = 0; t < threads; t++) {
            final int workerId = t;
            pool.submit(() -> {
                try {
                    startGate.await(5, TimeUnit.SECONDS);
                    for (int i = 0; i < iterationsPerThread; i++) {
                        if (workerId == 0 && (i % 250 == 0)) {
                            PhotosSettings.setDeviceProfile(profiles[(i / 250) % profiles.length]);
                        }
                        String model = PhotosHooks.resolveDeviceModel("StockPhone");
                        if (!"Pixel XL".equals(model)
                                && !"Pixel 5".equals(model)
                                && !"Pixel 9 Pro XL".equals(model)
                                && !"StockPhone".equals(model)) {
                            throw new AssertionError("Unexpected model under concurrency: " + model);
                        }
                        String brand = PhotosHooks.resolveDeviceBrand("oem");
                        if (!"google".equals(brand) && !"oem".equals(brand)) {
                            throw new AssertionError("Unexpected brand under concurrency: " + brand);
                        }
                        PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.NEXUS_PRELOAD");
                        PhotosHooks.evaluateSystemFeature(null, "com.google.android.apps.photos.PIXEL_2025_EXPERIENCE");
                    }
                } catch (Throwable err) {
                    failure.compareAndSet(null, err);
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        assertTrue("Concurrent stress test timed out", doneGate.await(30, TimeUnit.SECONDS));
        pool.shutdownNow();
        assertNull("Concurrent hot-path error: " + failure.get(), failure.get());
    }

    private static final class MapPrefs implements SharedPreferences {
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
