// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettings.java
// Java / Android API 26+ / Persistent SharedPreferences settings, applied-feature registry & safe non-sensitive backup

package app.zaxor.extension.gmail;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@SuppressWarnings("unused")
public final class GmailSettings {

    private static final String PREFS_NAME = "gmail_x0r_settings";
    private static final String KEY_MASTER_PAUSED = "master_paused";
    private static final String KEY_LANGUAGE = "ui_language";
    private static final String KEY_DIMMER_PCT = "oled_dimmer_pct";
    private static final String KEY_DIMMER_WARM = "oled_dimmer_warm";
    private static final String KEY_KEEP_AWAKE = "keep_screen_awake";
    private static final String KEY_MAX_REFRESH = "max_refresh_rate";
    private static final String KEY_LOCK_GRACE_SEC = "app_lock_timeout_sec";
    private static final String KEY_PILL_X = "pill_pos_x";
    private static final String KEY_PILL_Y = "pill_pos_y";

    private static volatile Context appContext;
    private static final Set<String> APPLIED_FEATURES = Collections.synchronizedSet(new LinkedHashSet<>());

    private GmailSettings() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    public static Context getAppContext() {
        return appContext;
    }

    private static SharedPreferences prefs() {
        Context ctx = appContext;
        if (ctx == null) return null;
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_FEATURES.add(featureId);
        }
    }

    public static boolean isApplied(GmailPatchFeature feature) {
        return feature != null && APPLIED_FEATURES.contains(feature.id);
    }

    public static boolean isApplied(String featureId) {
        return featureId != null && APPLIED_FEATURES.contains(featureId);
    }

    public static int getAppliedCount() {
        return APPLIED_FEATURES.size();
    }

    public static int getActiveFeatureCount() {
        int count = 0;
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            if (isApplied(f) && isFeatureActive(f)) {
                count++;
            }
        }
        return count;
    }

    public static boolean isMasterPaused() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_MASTER_PAUSED, false);
    }

    public static void setMasterPaused(boolean paused) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MASTER_PAUSED, paused).apply();
        }
    }

    public static boolean isFeatureEnabled(GmailPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs();
        if (p == null) return true;
        return p.getBoolean("feat_" + feature.id, true);
    }

    public static void setFeatureEnabled(GmailPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean("feat_" + feature.id, enabled).apply();
        }
    }

    /**
     * Returns true iff feature is applied, enabled by user, and not bypassed by Master Pause / Safe Mode
     * (security features like Biometric App Lock and Privacy Recents Shield stay active during Master Pause).
     */
    public static boolean isFeatureActive(GmailPatchFeature feature) {
        if (feature == null) return false;
        if (!APPLIED_FEATURES.isEmpty() && !APPLIED_FEATURES.contains(feature.id)) {
            return false;
        }
        boolean isSecurity = feature == GmailPatchFeature.BIOMETRIC_APP_LOCK
                || feature == GmailPatchFeature.PRIVACY_RECENTS_SHIELD;
        if (!isSecurity && (isMasterPaused() || GmailLogger.isSafeModeActive())) {
            return false;
        }
        return isFeatureEnabled(feature);
    }

    /** Alias kept for compatibility with existing extension callers. */
    public static boolean isActive(GmailPatchFeature feature) {
        return isFeatureActive(feature);
    }

    /** Convenience string overload for smali hook checks. */
    public static boolean isActiveId(String featureId) {
        return isFeatureActive(GmailPatchFeature.byId(featureId));
    }

    public static String getLanguage() {
        SharedPreferences p = prefs();
        return p == null ? "auto" : p.getString(KEY_LANGUAGE, "auto");
    }

    public static void setLanguage(String lang) {
        SharedPreferences p = prefs();
        if (p != null && lang != null && !lang.isEmpty()) {
            p.edit().putString(KEY_LANGUAGE, lang).apply();
        }
    }

    public static boolean isKeepAwakeEnabled() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_KEEP_AWAKE, false);
    }

    public static void setKeepAwakeEnabled(boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_KEEP_AWAKE, enabled).apply();
        }
    }

    public static boolean isMaxRefreshEnabled() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_MAX_REFRESH, true);
    }

    public static void setMaxRefreshEnabled(boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MAX_REFRESH, enabled).apply();
        }
    }

    public static int getDimmerLevel() {
        SharedPreferences p = prefs();
        int raw = p == null ? 0 : p.getInt(KEY_DIMMER_PCT, 0);
        return Math.max(0, Math.min(72, raw));
    }

    public static void setDimmerLevel(int pct) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_DIMMER_PCT, Math.max(0, Math.min(72, pct))).apply();
        }
    }

    public static boolean isDimmerWarm() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_DIMMER_WARM, true);
    }

    public static void setDimmerWarm(boolean warm) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_DIMMER_WARM, warm).apply();
        }
    }

    public static int getLockGraceSeconds() {
        SharedPreferences p = prefs();
        int raw = p == null ? 60 : p.getInt(KEY_LOCK_GRACE_SEC, 60);
        return Math.max(0, Math.min(3600, raw));
    }

    public static void setLockGraceSeconds(int sec) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putInt(KEY_LOCK_GRACE_SEC, Math.max(0, Math.min(3600, sec))).apply();
        }
    }

    public static float getPillX() {
        SharedPreferences p = prefs();
        return p == null ? -1f : p.getFloat(KEY_PILL_X, -1f);
    }

    public static float getPillY() {
        SharedPreferences p = prefs();
        return p == null ? -1f : p.getFloat(KEY_PILL_Y, -1f);
    }

    public static void setPillPosition(float x, float y) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putFloat(KEY_PILL_X, x).putFloat(KEY_PILL_Y, y).apply();
        }
    }

    /** Exports ONLY non-sensitive Gmail X0R feature toggles and UI options as JSON (never accounts/emails/tokens/lock creds). */
    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "gmail-x0r-settings/v1");
            root.put(KEY_MASTER_PAUSED, isMasterPaused());
            root.put(KEY_LANGUAGE, getLanguage());
            root.put(KEY_DIMMER_PCT, getDimmerLevel());
            root.put(KEY_DIMMER_WARM, isDimmerWarm());
            root.put(KEY_KEEP_AWAKE, isKeepAwakeEnabled());
            root.put(KEY_MAX_REFRESH, isMaxRefreshEnabled());
            JSONObject feats = new JSONObject();
            for (GmailPatchFeature f : GmailPatchFeature.values()) {
                if (f == GmailPatchFeature.BIOMETRIC_APP_LOCK) continue;
                feats.put(f.id, isFeatureEnabled(f));
            }
            root.put("features", feats);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    public static String exportNonSensitiveJson() {
        return exportJson();
    }

    /** Imports non-sensitive Gmail X0R feature toggles from JSON safely (never modifies biometric app lock). */
    public static boolean importJson(String jsonText) {
        if (jsonText == null || jsonText.trim().isEmpty()) return false;
        SharedPreferences p = prefs();
        if (p == null) return false;
        try {
            JSONObject root = new JSONObject(jsonText);
            SharedPreferences.Editor ed = p.edit();
            if (root.has(KEY_MASTER_PAUSED)) ed.putBoolean(KEY_MASTER_PAUSED, root.optBoolean(KEY_MASTER_PAUSED, false));
            if (root.has(KEY_LANGUAGE)) ed.putString(KEY_LANGUAGE, root.optString(KEY_LANGUAGE, "auto"));
            if (root.has(KEY_DIMMER_PCT)) {
                ed.putInt(KEY_DIMMER_PCT, Math.max(0, Math.min(72, root.optInt(KEY_DIMMER_PCT, 0))));
            }
            if (root.has(KEY_DIMMER_WARM)) ed.putBoolean(KEY_DIMMER_WARM, root.optBoolean(KEY_DIMMER_WARM, true));
            if (root.has(KEY_KEEP_AWAKE)) ed.putBoolean(KEY_KEEP_AWAKE, root.optBoolean(KEY_KEEP_AWAKE, false));
            if (root.has(KEY_MAX_REFRESH)) ed.putBoolean(KEY_MAX_REFRESH, root.optBoolean(KEY_MAX_REFRESH, true));
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                for (GmailPatchFeature f : GmailPatchFeature.values()) {
                    if (f == GmailPatchFeature.BIOMETRIC_APP_LOCK) continue;
                    if (feats.has(f.id)) {
                        ed.putBoolean("feat_" + f.id, feats.optBoolean(f.id, true));
                    }
                }
            }
            ed.apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean importNonSensitiveJson(String jsonText) {
        return importJson(jsonText);
    }

    public static void resetDefaults() {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().clear().apply();
        }
    }
}
