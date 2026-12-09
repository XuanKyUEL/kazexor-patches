// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailI18n.java
// Java / Android API 26+ / Patch-Settings-only localization bridge for Gmail X0R (never alters host Gmail language)

package app.zaxor.extension.gmail;

import app.zaxor.aurora.AuroraI18n;

import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailI18n {

    private GmailI18n() {
    }

    public static String resolvedLocaleTag() {
        return AuroraI18n.resolveForAurora(GmailSettings.getAppContext(), isVietnamese());
    }

    public static boolean isVietnamese() {
        String lang = GmailSettings.getLanguage();
        if ("vi".equalsIgnoreCase(lang) || (lang != null && lang.toLowerCase(Locale.ROOT).startsWith("vi-"))) {
            return true;
        }
        if (lang != null && !"auto".equalsIgnoreCase(lang) && !lang.isEmpty()) {
            return false;
        }
        Locale def = Locale.getDefault();
        return def != null && "vi".equalsIgnoreCase(def.getLanguage());
    }

    public static String t(String en, String vi) {
        return isVietnamese() ? vi : en;
    }

    public static String featureTitle(GmailPatchFeature feature) {
        if (feature == null) return "";
        return isVietnamese() ? feature.titleVi : feature.titleEn;
    }

    public static String featureDesc(GmailPatchFeature feature) {
        if (feature == null) return "";
        return isVietnamese() ? feature.descVi : feature.descEn;
    }

    public static String sectionTitle(GmailPatchFeature.Section section) {
        if (section == null) return "";
        return isVietnamese() ? section.titleVi : section.titleEn;
    }
}
