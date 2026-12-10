/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosDeviceProfileEngine.java
// Java / Android API 26+ / Clean-room generation-isolated Pixel device identity & PackageManager capability matrix

package app.zaxor.extension.photos;

import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Clean-room KazeXor device identity and Android system-feature capability matrix for Google Photos.
 *
 * <p>Key engineering guarantees over naive Build/feature spoofers:
 * <ul>
 *   <li>Strict Pixel generation-year isolation ({@code minPixelYear..maxPixelYear}) parsed in O(1)
 *       without regex allocations, explicitly suppressing newer Pixel experience flags (including
 *       future 2025..2099 flags) so real Pixel 6-10 / Pixel-Experience ROMs never downgrade Pixel XL
 *       original-quality or Pixel 5 storage-saver eligibility.</li>
 *   <li>Handles all three {@link PackageManager} capability paths: {@code hasSystemFeature(String)},
 *       {@code hasSystemFeature(String, int)}, and {@code getSystemAvailableFeatures()}.</li>
 *   <li>Accurate {@code Build.BRAND="google"} vs {@code Build.MANUFACTURER="Google"} plus matched
 *       {@code ID}/{@code TAGS}/{@code TYPE} while never mutating {@code SDK_INT}, {@code HARDWARE},
 *       {@code BOARD}, or native codec properties.</li>
 *   <li>Lazy cold-start metadata bootstrap so static {@code <clinit>} reads before
 *       {@code Application.onCreate()} immediately observe the configured profile.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosDeviceProfileEngine {

    public static final String PROFILE_AUTO = "auto";
    public static final String PROFILE_PIXEL_XL = "pixel_xl";
    public static final String PROFILE_PIXEL_5 = "pixel_5";
    public static final String PROFILE_PIXEL_9_PRO_XL = "pixel_9_pro_xl";
    public static final String PROFILE_STOCK = "stock";

    public static final int SLOT_MANUFACTURER = 0;
    public static final int SLOT_BRAND = 1;
    public static final int SLOT_MODEL = 2;
    public static final int SLOT_DEVICE = 3;
    public static final int SLOT_PRODUCT = 4;
    public static final int SLOT_FINGERPRINT = 5;
    public static final int SLOT_ID = 6;
    public static final int SLOT_TAGS = 7;
    public static final int SLOT_TYPE = 8;

    private static final String PHOTOS_PIXEL_PREFIX = "com.google.android.apps.photos.PIXEL_";
    private static final String FEATURE_PIXEL_PREFIX = "com.google.android.feature.PIXEL_";
    private static final String FEATURE_PIXEL_TABLET_PREFIX = "com.google.android.feature.PIXEL_TABLET_";
    private static final String FEATURE_PIXEL_FOLD_PREFIX = "com.google.android.feature.PIXEL_FOLD_";
    private static final String FEATURE_NEXUS_PRELOAD_UPPER = "com.google.android.apps.photos.NEXUS_PRELOAD";
    private static final String FEATURE_NEXUS_PRELOAD_LOWER = "com.google.android.apps.photos.nexus_preload";
    private static final String FEATURE_PIXEL_EXPERIENCE = "com.google.android.feature.PIXEL_EXPERIENCE";
    private static final String FEATURE_GOOGLE_BUILD = "com.google.android.feature.GOOGLE_BUILD";
    private static final String FEATURE_GOOGLE_EXPERIENCE = "com.google.android.feature.GOOGLE_EXPERIENCE";

    public enum CapabilityDecision {
        GRANT,
        SUPPRESS,
        DELEGATE_STOCK
    }

    public static final class ProfileSpec {
        public final String id;
        public final String buildHitKey;
        public final String labelEn;
        public final String labelVi;
        public final boolean passthrough;
        public final String manufacturer;
        public final String brand;
        public final String model;
        public final String device;
        public final String product;
        public final String fingerprint;
        public final String buildId;
        public final String tags;
        public final String type;
        public final int minPixelYear;
        public final int maxPixelYear;
        public final boolean legacyNexusPreload;
        public final List<String> advertisedFeatures;

        ProfileSpec(
                String id,
                String labelEn,
                String labelVi,
                boolean passthrough,
                String manufacturer,
                String brand,
                String model,
                String device,
                String product,
                String fingerprint,
                String buildId,
                String tags,
                String type,
                int minPixelYear,
                int maxPixelYear,
                boolean legacyNexusPreload,
                List<String> advertisedFeatures
        ) {
            this.id = id;
            this.buildHitKey = "device_profile_build_" + id;
            this.labelEn = labelEn;
            this.labelVi = labelVi;
            this.passthrough = passthrough;
            this.manufacturer = manufacturer;
            this.brand = brand;
            this.model = model;
            this.device = device;
            this.product = product;
            this.fingerprint = fingerprint;
            this.buildId = buildId;
            this.tags = tags;
            this.type = type;
            this.minPixelYear = minPixelYear;
            this.maxPixelYear = maxPixelYear;
            this.legacyNexusPreload = legacyNexusPreload;
            this.advertisedFeatures = Collections.unmodifiableList(advertisedFeatures);
        }

        public String resolveField(int slot, String original) {
            if (passthrough) return original;
            switch (slot) {
                case SLOT_MANUFACTURER:
                    return manufacturer;
                case SLOT_BRAND:
                    return brand;
                case SLOT_MODEL:
                    return model;
                case SLOT_DEVICE:
                    return device;
                case SLOT_PRODUCT:
                    return product;
                case SLOT_FINGERPRINT:
                    return fingerprint;
                case SLOT_ID:
                    return buildId;
                case SLOT_TAGS:
                    return tags;
                case SLOT_TYPE:
                    return type;
                default:
                    return original;
            }
        }
    }

    private static final List<String> PIXEL_XL_4K_ADVERTISED_FEATURES = Collections.unmodifiableList(Arrays.asList(
            FEATURE_GOOGLE_BUILD,
            FEATURE_GOOGLE_EXPERIENCE,
            FEATURE_PIXEL_EXPERIENCE,
            FEATURE_NEXUS_PRELOAD_UPPER,
            FEATURE_NEXUS_PRELOAD_LOWER,
            "com.google.android.apps.photos.PIXEL_2016_PRELOAD"
    ));

    public static final ProfileSpec SPEC_AUTO_PIXEL_XL_4K = new ProfileSpec(
            PROFILE_AUTO,
            "Auto — Pixel XL 4K Unlimited Original (Recommended)",
            "Tự động — Pixel XL 4K gốc không giới hạn (Khuyên dùng)",
            false,
            "Google",
            "google",
            "Pixel XL",
            "marlin",
            "marlin",
            "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
            "QP1A.191005.007.A3",
            "release-keys",
            "user",
            2016,
            2016,
            true,
            PIXEL_XL_4K_ADVERTISED_FEATURES
    );

    public static final ProfileSpec SPEC_PIXEL_XL = new ProfileSpec(
            PROFILE_PIXEL_XL,
            "Pixel XL (4K Unlimited Original Quality)",
            "Pixel XL (Chất lượng gốc 4K không giới hạn)",
            false,
            "Google",
            "google",
            "Pixel XL",
            "marlin",
            "marlin",
            "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys",
            "QP1A.191005.007.A3",
            "release-keys",
            "user",
            2016,
            2016,
            true,
            PIXEL_XL_4K_ADVERTISED_FEATURES
    );

    public static final ProfileSpec SPEC_PIXEL_5 = new ProfileSpec(
            PROFILE_PIXEL_5,
            "Pixel 5 (Unlimited Storage Saver)",
            "Pixel 5 (Tiết kiệm dung lượng không giới hạn)",
            false,
            "Google",
            "google",
            "Pixel 5",
            "redfin",
            "redfin",
            "google/redfin/redfin:14/UP1A.231105.001/10817346:user/release-keys",
            "UP1A.231105.001",
            "release-keys",
            "user",
            2017,
            2020,
            false,
            Arrays.asList(
                    FEATURE_GOOGLE_BUILD,
                    FEATURE_GOOGLE_EXPERIENCE,
                    FEATURE_PIXEL_EXPERIENCE,
                    "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_MIDYEAR_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2020_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2017_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2018_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_MIDYEAR_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_MIDYEAR_EXPERIENCE"
            )
    );

    public static final ProfileSpec SPEC_PIXEL_9_PRO_XL = new ProfileSpec(
            PROFILE_PIXEL_9_PRO_XL,
            "Pixel 9 Pro XL (Modern Pixel Editor & AI)",
            "Pixel 9 Pro XL (Tính năng chỉnh sửa & AI mới)",
            false,
            "Google",
            "google",
            "Pixel 9 Pro XL",
            "komodo",
            "komodo",
            "google/komodo/komodo:15/AP3A.241005.015/12366759:user/release-keys",
            "AP3A.241005.015",
            "release-keys",
            "user",
            2017,
            2024,
            false,
            Arrays.asList(
                    FEATURE_GOOGLE_BUILD,
                    FEATURE_GOOGLE_EXPERIENCE,
                    FEATURE_PIXEL_EXPERIENCE,
                    "com.google.android.apps.photos.PIXEL_2017_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2018_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2019_PRELOAD",
                    "com.google.android.apps.photos.PIXEL_2020_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2021_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2022_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2023_EXPERIENCE",
                    "com.google.android.apps.photos.PIXEL_2024_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2017_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2018_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2019_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2020_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2021_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2022_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2023_EXPERIENCE",
                    "com.google.android.feature.PIXEL_2024_EXPERIENCE"
            )
    );

    public static final ProfileSpec SPEC_STOCK = new ProfileSpec(
            PROFILE_STOCK,
            "Stock (Real Device — Passthrough)",
            "Gốc (Thiết bị thật — Không giả lập)",
            true,
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            "",
            0,
            0,
            false,
            Collections.<String>emptyList()
    );

    private static final AtomicLong BUILD_REWRITE_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_GRANT_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_SUPPRESS_COUNT = new AtomicLong(0L);
    private static final AtomicLong FEATURE_ARRAY_FILTER_COUNT = new AtomicLong(0L);

    /**
     * Wait-free hot-path cache for the active profile so thousands of {@code Build.*} and
     * {@code PackageManager.hasSystemFeature} calls never contend on {@code SharedPreferencesImpl} locks
     * or allocate strings during 120Hz scrolling and 4K photo/video backup.
     */
    private static volatile ProfileSpec cachedActiveSpec;
    private static volatile boolean cacheValid;

    private PhotosDeviceProfileEngine() {
    }

    public static void invalidateCache() {
        cacheValid = false;
        cachedActiveSpec = null;
    }

    public static String normalizeProfileId(String raw) {
        if (raw == null) return PROFILE_AUTO;
        String norm = raw.trim().toLowerCase(Locale.ROOT);
        if (PROFILE_AUTO.equals(norm) || "auto_4k".equals(norm) || "pixel_xl_4k".equals(norm)) {
            return PROFILE_AUTO;
        }
        if (PROFILE_PIXEL_XL.equals(norm) || "marlin".equals(norm)) {
            return PROFILE_PIXEL_XL;
        }
        if (PROFILE_PIXEL_5.equals(norm) || "redfin".equals(norm)) {
            return PROFILE_PIXEL_5;
        }
        if (PROFILE_PIXEL_9_PRO_XL.equals(norm) || "komodo".equals(norm)) {
            return PROFILE_PIXEL_9_PRO_XL;
        }
        if (PROFILE_STOCK.equals(norm) || "off".equals(norm) || "none".equals(norm) || "disabled".equals(norm)) {
            return PROFILE_STOCK;
        }
        return PROFILE_AUTO;
    }

    public static ProfileSpec specForId(String rawId) {
        String id = normalizeProfileId(rawId);
        if (PROFILE_PIXEL_XL.equals(id)) return SPEC_PIXEL_XL;
        if (PROFILE_PIXEL_5.equals(id)) return SPEC_PIXEL_5;
        if (PROFILE_PIXEL_9_PRO_XL.equals(id)) return SPEC_PIXEL_9_PRO_XL;
        if (PROFILE_STOCK.equals(id)) return SPEC_STOCK;
        return SPEC_AUTO_PIXEL_XL_4K;
    }

    public static ProfileSpec activeSpecOrNull() {
        if (cacheValid) {
            return cachedActiveSpec;
        }
        return refreshActiveSpecCache();
    }

    private static ProfileSpec refreshActiveSpecCache() {
        PhotosSettings.ensureBuildMetadataRegistered();
        ProfileSpec resolved = null;
        if (PhotosSettings.isFeatureActive(PhotosPatchFeature.DEVICE_PROFILE_SPOOF)) {
            ProfileSpec spec = specForId(PhotosSettings.getDeviceProfile());
            if (!spec.passthrough) {
                resolved = spec;
            }
        }
        cachedActiveSpec = resolved;
        cacheValid = true;
        return resolved;
    }

    public static String resolveBuildIdentity(int slot, String original) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec == null) {
                return original;
            }
            String resolved = spec.resolveField(slot, original);
            BUILD_REWRITE_COUNT.incrementAndGet();
            PhotosHooks.recordHit(spec.buildHitKey);
            return resolved;
        } catch (Throwable ignored) {
            return original;
        }
    }

    /**
     * Parses a 4-digit Pixel generation year (2016..2099) directly following {@code PIXEL_} in
     * {@code com.google.android.apps.photos.PIXEL_*} or {@code com.google.android.feature.PIXEL_*},
     * using zero heap allocations. Returns {@code -1} when not a generation-scoped Pixel feature.
     */
    public static int parsePixelGenerationYear(String featureName) {
        if (featureName == null) return -1;
        int offset;
        if (featureName.startsWith(PHOTOS_PIXEL_PREFIX)) {
            offset = PHOTOS_PIXEL_PREFIX.length();
        } else if (featureName.startsWith(FEATURE_PIXEL_PREFIX)) {
            offset = FEATURE_PIXEL_PREFIX.length();
        } else {
            return -1;
        }
        if (featureName.length() < offset + 4) return -1;
        char c0 = featureName.charAt(offset);
        char c1 = featureName.charAt(offset + 1);
        char c2 = featureName.charAt(offset + 2);
        char c3 = featureName.charAt(offset + 3);
        if (c0 != '2' || c1 != '0' || c2 < '0' || c2 > '9' || c3 < '0' || c3 > '9') {
            return -1;
        }
        if (featureName.length() > offset + 4 && featureName.charAt(offset + 4) != '_') {
            return -1;
        }
        int year = 2000 + (c2 - '0') * 10 + (c3 - '0');
        return year >= 2016 ? year : -1;
    }

    public static CapabilityDecision evaluateCapability(ProfileSpec spec, String featureName) {
        if (spec == null || spec.passthrough || featureName == null || featureName.isEmpty()) {
            return CapabilityDecision.DELEGATE_STOCK;
        }
        if (FEATURE_NEXUS_PRELOAD_UPPER.equals(featureName) || FEATURE_NEXUS_PRELOAD_LOWER.equals(featureName)) {
            return spec.legacyNexusPreload ? CapabilityDecision.GRANT : CapabilityDecision.SUPPRESS;
        }
        if (FEATURE_PIXEL_EXPERIENCE.equals(featureName)
                || FEATURE_GOOGLE_BUILD.equals(featureName)
                || FEATURE_GOOGLE_EXPERIENCE.equals(featureName)) {
            return CapabilityDecision.GRANT;
        }
        if (featureName.startsWith(FEATURE_PIXEL_TABLET_PREFIX)
                || featureName.startsWith(FEATURE_PIXEL_FOLD_PREFIX)) {
            return CapabilityDecision.SUPPRESS;
        }
        int year = parsePixelGenerationYear(featureName);
        if (year >= 2016) {
            return (year >= spec.minPixelYear && year <= spec.maxPixelYear)
                    ? CapabilityDecision.GRANT
                    : CapabilityDecision.SUPPRESS;
        }
        return CapabilityDecision.DELEGATE_STOCK;
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec != null && featureName != null) {
                CapabilityDecision decision = evaluateCapability(spec, featureName);
                if (decision == CapabilityDecision.GRANT) {
                    FEATURE_GRANT_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_grant");
                    return true;
                }
                if (decision == CapabilityDecision.SUPPRESS) {
                    FEATURE_SUPPRESS_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_suppress");
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return pm != null && featureName != null && pm.hasSystemFeature(featureName);
    }

    public static boolean evaluateSystemFeature(PackageManager pm, String featureName, int version) {
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec != null && featureName != null) {
                CapabilityDecision decision = evaluateCapability(spec, featureName);
                if (decision == CapabilityDecision.GRANT) {
                    FEATURE_GRANT_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_grant");
                    return true;
                }
                if (decision == CapabilityDecision.SUPPRESS) {
                    FEATURE_SUPPRESS_COUNT.incrementAndGet();
                    PhotosHooks.recordHit("device_profile_feat_suppress");
                    return false;
                }
            }
        } catch (Throwable ignored) {
        }
        return pm != null && featureName != null && pm.hasSystemFeature(featureName, version);
    }

    public static FeatureInfo[] filterAvailableSystemFeatures(PackageManager pm) {
        if (pm == null) return new FeatureInfo[0];
        FeatureInfo[] stock = pm.getSystemAvailableFeatures();
        try {
            ProfileSpec spec = activeSpecOrNull();
            if (spec == null) {
                return stock != null ? stock : new FeatureInfo[0];
            }
            FEATURE_ARRAY_FILTER_COUNT.incrementAndGet();
            PhotosHooks.recordHit("device_profile_feat_list");
            return filterFeatureArray(stock, spec);
        } catch (Throwable ignored) {
            return stock != null ? stock : new FeatureInfo[0];
        }
    }

    /**
     * Pure deterministic array filter for {@link PackageManager#getSystemAvailableFeatures()}:
     * drops any feature suppressed by [spec] and appends missing advertised features without duplicates.
     */
    public static FeatureInfo[] filterFeatureArray(FeatureInfo[] stock, ProfileSpec spec) {
        if (spec == null || spec.passthrough) {
            return stock != null ? stock : new FeatureInfo[0];
        }
        int baseLen = stock != null ? stock.length : 0;
        List<FeatureInfo> out = new ArrayList<>(baseLen + spec.advertisedFeatures.size());
        Set<String> seen = new HashSet<>();
        if (stock != null) {
            for (FeatureInfo fi : stock) {
                if (fi == null) continue;
                String name = fi.name;
                if (name != null) {
                    if (evaluateCapability(spec, name) == CapabilityDecision.SUPPRESS) {
                        continue;
                    }
                    seen.add(name);
                }
                out.add(fi);
            }
        }
        for (String adv : spec.advertisedFeatures) {
            if (seen.add(adv)) {
                FeatureInfo synthetic = new FeatureInfo();
                synthetic.name = adv;
                out.add(synthetic);
            }
        }
        return out.toArray(new FeatureInfo[0]);
    }

    public static long getBuildRewriteCount() {
        return BUILD_REWRITE_COUNT.get();
    }

    public static long getFeatureGrantCount() {
        return FEATURE_GRANT_COUNT.get();
    }

    public static long getFeatureSuppressCount() {
        return FEATURE_SUPPRESS_COUNT.get();
    }

    public static long getFeatureArrayFilterCount() {
        return FEATURE_ARRAY_FILTER_COUNT.get();
    }

    public static String formatShortBadge(boolean vi) {
        ProfileSpec spec = activeSpecOrNull();
        if (spec == null) {
            return vi ? "Gốc (Tắt)" : "Stock (Off)";
        }
        if (PROFILE_AUTO.equals(spec.id)) {
            return vi ? "Tự động · Pixel XL 4K" : "Auto · Pixel XL 4K";
        }
        if (PROFILE_PIXEL_XL.equals(spec.id)) {
            return vi ? "Pixel XL · 4K gốc" : "Pixel XL · 4K Original";
        }
        if (PROFILE_PIXEL_5.equals(spec.id)) {
            return vi ? "Pixel 5 · Tiết kiệm" : "Pixel 5 · Saver";
        }
        if (PROFILE_PIXEL_9_PRO_XL.equals(spec.id)) {
            return "Pixel 9 Pro XL · AI";
        }
        return spec.id;
    }

    public static String formatDiagnosticLine() {
        ProfileSpec active = activeSpecOrNull();
        String activeId = active != null
                ? active.id + " (" + active.model + "/" + active.device + (active.legacyNexusPreload ? " · 4K Original" : "") + ")"
                : "stock/off";
        return "DeviceProfile: " + activeId
                + " | build=" + BUILD_REWRITE_COUNT.get()
                + " | grant=" + FEATURE_GRANT_COUNT.get()
                + " | suppress=" + FEATURE_SUPPRESS_COUNT.get()
                + " | listFilter=" + FEATURE_ARRAY_FILTER_COUNT.get();
    }

    public static void resetForTesting() {
        invalidateCache();
        BUILD_REWRITE_COUNT.set(0L);
        FEATURE_GRANT_COUNT.set(0L);
        FEATURE_SUPPRESS_COUNT.set(0L);
        FEATURE_ARRAY_FILTER_COUNT.set(0L);
    }
}
