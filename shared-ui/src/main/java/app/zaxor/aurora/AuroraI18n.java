package app.zaxor.aurora;

import android.content.Context;
import android.os.Build;
import android.os.LocaleList;
import android.view.View;

import java.text.Collator;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Shared global multilingual localization engine (38 verified languages + full RTL layout support)
 * and diacritic-/script-aware live search normalizer for Aurora X0R v3.0 across all 14 patched
 * applications.
 *
 * <p>100% pure Java / Android API 24–38 compatible (zero Java 11+ APIs, strictly {@link Locale#ROOT}
 * case-folding so Turkish dotted/dotless {@code İ}/{@code ı} never corrupt keys or search queries,
 * and 100% binary compatible with all legacy {@code boolean vi} and {@code auto|en|vi|tr} callers).
 */
public final class AuroraI18n {
    public static final String LANG_AUTO = "auto";
    public static final String LANG_EN = "en";
    public static final String LANG_VI = "vi";
    public static final String LANG_TR = "tr";

    private static volatile String activeLanguageMode = LANG_AUTO;

    private AuroraI18n() { }

    /**
     * Normalizes any language preference string into {@code auto} or one of the 38 verified
     * canonical BCP-47 locale codes (e.g. {@code en}, {@code vi}, {@code tr}, {@code ar},
     * {@code zh-CN}, {@code pt-BR}, {@code ja}, {@code ko}, {@code hi}, {@code he}, etc.).
     */
    public static String normalizeMode(String raw) {
        if (raw == null) return LANG_AUTO;
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || LANG_AUTO.equalsIgnoreCase(trimmed)) return LANG_AUTO;
        String canon = AuroraGlobalStrings.canonicalize(trimmed);
        return canon != null ? canon : LANG_AUTO;
    }

    /** Returns true when {@code raw} is {@code "auto"} or any verified Aurora locale code/alias. */
    public static boolean isSupportedMode(String raw) {
        if (raw == null) return false;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return false;
        return LANG_AUTO.equalsIgnoreCase(trimmed) || AuroraGlobalStrings.canonicalize(trimmed) != null;
    }

    /** Records the host app's active language mode so shared Aurora modals follow it automatically. */
    public static void syncActiveLanguageMode(String mode) {
        activeLanguageMode = normalizeMode(mode);
    }

    public static String getActiveLanguageMode() {
        return activeLanguageMode;
    }

    /** Resolves an explicit or {@code auto} language mode to a concrete verified BCP-47 code. */
    public static String resolveEffective(String mode) {
        String norm = normalizeMode(mode);
        if (!LANG_AUTO.equals(norm)) return norm;
        return resolveSystemLanguage();
    }

    /**
     * Resolves the current Android/JVM default {@link Locale} to the best matching verified
     * locale across all 38 supported languages (preserving regional/script variants like
     * {@code zh-CN}/{@code zh-TW} and {@code pt-BR}/{@code pt-PT}), falling back to {@code en}.
     */
    public static String resolveSystemLanguage() {
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                LocaleList list = LocaleList.getDefault();
                if (list != null) {
                    for (int i = 0; i < list.size(); i++) {
                        String hit = matchLocale(list.get(i));
                        if (hit != null) return hit;
                    }
                }
            } catch (Throwable ignored) { }
        }
        String hit = matchLocale(Locale.getDefault());
        return hit != null ? hit : LANG_EN;
    }

    private static String matchLocale(Locale loc) {
        if (loc == null) return null;
        String lang = loc.getLanguage();
        if (lang == null || lang.isEmpty()) return null;
        String lowerLang = lang.toLowerCase(Locale.ROOT);
        String country = loc.getCountry() != null ? loc.getCountry().toLowerCase(Locale.ROOT) : "";
        String script = loc.getScript() != null ? loc.getScript().toLowerCase(Locale.ROOT) : "";

        // 1. Check exact language-script-region tag first (e.g. zh-Hant-HK -> zh-HK, sr-Latn-RS -> sr-Latn).
        if (!script.isEmpty() && !country.isEmpty()) {
            String byAll = AuroraGlobalStrings.canonicalize(lowerLang + "-" + script + "-" + country);
            if (byAll != null) return byAll;
        }
        // 2. Check script-qualified tag next (e.g. zh-Hant -> zh-TW, zh-Hans -> zh-CN, sr-Latn -> sr-Latn).
        if (!script.isEmpty()) {
            String byScript = AuroraGlobalStrings.canonicalize(lowerLang + "-" + script);
            if (byScript != null) return byScript;
        }
        // 3. Check region-qualified tag next (e.g. en-GB, en-AU, pt-PT, pt-BR, es-MX, fr-CA, zh-HK, zh-TW, ar-EG, de-CH).
        if (!country.isEmpty()) {
            String byRegion = AuroraGlobalStrings.canonicalize(lowerLang + "-" + country);
            if (byRegion != null) return byRegion;
        }
        // 4. Check parent-locale chain from universal registry (e.g. es-419 -> es-MX/es).
        if (!country.isEmpty()) {
            AuroraLocaleRegistry.GlobalLocaleEntry entry = AuroraLocaleRegistry.find(lowerLang + "-" + country);
            if (entry != null && entry.parentLocale != null) {
                String parentCanon = AuroraGlobalStrings.canonicalize(entry.parentLocale);
                if (parentCanon != null) return parentCanon;
            }
        }
        // 5. Fall back to base language (handles legacy ISO aliases in->id, iw->he, tl->fil, no->nb).
        return AuroraGlobalStrings.canonicalize(lowerLang);
    }

    /**
     * Resolves the effective Aurora UI language while preserving full binary compatibility with
     * legacy {@code boolean vi} callers across all 14 applications.
     */
    public static String resolveForAurora(boolean legacyViFlag) {
        if (legacyViFlag) return LANG_VI;
        return resolveEffective(activeLanguageMode);
    }

    /**
     * Context-aware overload that restores persisted {@link AuroraConfig#getLanguageMode(Context)}.
     * An explicit non-{@code auto} global selection in {@link AuroraConfig} takes precedence over
     * the legacy {@code boolean vi} flag so users on a Vietnamese device can switch to Arabic,
     * Japanese, English, or any of the 38 supported languages immediately.
     */
    public static String resolveForAurora(Context ctx, boolean legacyViFlag) {
        if (ctx != null) {
            String saved = AuroraConfig.getLanguageMode(ctx);
            if (!LANG_AUTO.equals(saved)) {
                activeLanguageMode = saved;
                return resolveEffective(saved);
            }
        }
        return resolveForAurora(legacyViFlag);
    }

    public static boolean isVietnamese(String mode) {
        return LANG_VI.equals(resolveEffective(mode));
    }

    public static boolean isTurkish(String mode) {
        return LANG_TR.equals(resolveEffective(mode));
    }

    /** Returns true when the resolved language uses Right-to-Left layout (all RTL scripts + ar|fa|he|ur). */
    public static boolean isRtl(String mode) {
        String eff = resolveEffective(mode);
        return AuroraGlobalStrings.isRtlCode(eff) || AuroraLocaleRegistry.isRtlLocale(eff);
    }

    /** Wraps mixed-direction text (URLs, brand names, version tags) in Unicode FSI/PDI isolation. */
    public static String bidiIsolate(String text) {
        return bidiIsolate(text, true);
    }

    /** Wraps mixed-direction text (URLs, brand names, version tags) in Unicode FSI/PDI isolation. */
    public static String bidiIsolate(String text, boolean rtlContext) {
        if (text == null || text.isEmpty()) return "";
        if (!rtlContext) return text;
        return "\u2068" + text + "\u2069";
    }

    public static Locale toLocaleForCode(String bcp47) {
        if (bcp47 == null || bcp47.trim().isEmpty() || LANG_AUTO.equalsIgnoreCase(bcp47.trim())) {
            return Locale.getDefault();
        }
        try {
            return Locale.forLanguageTag(bcp47.trim().replace('_', '-'));
        } catch (Throwable ignored) {
            return Locale.US;
        }
    }

    public static String formatNumber(String lang, long value) {
        try {
            return NumberFormat.getIntegerInstance(toLocaleForCode(resolveEffective(lang))).format(value);
        } catch (Throwable ignored) {
            return String.valueOf(value);
        }
    }

    public static String formatPercent(String lang, double fraction) {
        try {
            return NumberFormat.getPercentInstance(toLocaleForCode(resolveEffective(lang))).format(fraction);
        } catch (Throwable ignored) {
            return Math.round(fraction * 100.0) + "%";
        }
    }

    public static String formatDate(String lang, long epochMs) {
        try {
            DateFormat df = DateFormat.getDateInstance(DateFormat.MEDIUM, toLocaleForCode(resolveEffective(lang)));
            return df.format(new Date(epochMs));
        } catch (Throwable ignored) {
            return String.valueOf(epochMs);
        }
    }

    public static int compareLocaleAware(String lang, String a, String b) {
        try {
            Collator col = Collator.getInstance(toLocaleForCode(resolveEffective(lang)));
            col.setStrength(Collator.PRIMARY);
            return col.compare(a != null ? a : "", b != null ? b : "");
        } catch (Throwable ignored) {
            return (a != null ? a : "").compareToIgnoreCase(b != null ? b : "");
        }
    }

    public static String normalizeNfc(String input) {
        if (input == null) return "";
        return Normalizer.normalize(input, Normalizer.Form.NFC);
    }

    /** Applies explicit RTL or LTR layout direction to an Aurora root view (API 17+ / Android 7–18). */
    public static void applyLayoutDirection(View root, String mode) {
        if (root == null) return;
        try {
            root.setLayoutDirection(isRtl(mode) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        } catch (Throwable ignored) { }
    }

    /** Returns all 38 verified supported locale descriptors for searchable language pickers. */
    public static AuroraGlobalStrings.LocaleInfo[] supportedLocales() {
        return AuroraGlobalStrings.supportedLocales();
    }

    /** Cycles through the quick 4-way shortcut ({@code auto -> vi -> tr -> en -> auto}). */
    public static String cycleMode(String current) {
        String norm = normalizeMode(current);
        if (LANG_AUTO.equals(norm)) return LANG_VI;
        if (LANG_VI.equals(norm)) return LANG_TR;
        if (LANG_TR.equals(norm)) return LANG_EN;
        return LANG_AUTO;
    }

    /** Short uppercase badge label for compact chips ({@code AUTO}, {@code EN}, {@code VI}, {@code AR}, {@code JA}, ...). */
    public static String chipLabel(String mode) {
        String norm = normalizeMode(mode);
        if (LANG_AUTO.equals(norm)) return "AUTO";
        return norm.toUpperCase(Locale.ROOT);
    }

    /** Native display label for language pickers and dialogs (always shown in native script). */
    public static String displayLabel(String mode) {
        String norm = normalizeMode(mode);
        if (!LANG_AUTO.equals(norm)) {
            return AuroraGlobalStrings.findLocale(norm).nativeName;
        }
        String eff = resolveSystemLanguage();
        if (LANG_VI.equals(eff)) return "T\u1ef1 \u0111\u1ed9ng (VI)";
        if (LANG_TR.equals(eff)) return "Otomatik (TR)";
        if (LANG_EN.equals(eff)) return "Auto (EN)";
        return s(eff, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM) + " (" + eff.toUpperCase(Locale.ROOT) + ")";
    }

    /** Looks up a verified localized string across all 38 supported locales by key ID. */
    public static String s(String lang, int keyId) {
        return AuroraGlobalStrings.get(resolveEffective(lang), keyId);
    }

    /** Formats a verified localized string across all 38 supported locales safely (never throws). */
    public static String sf(String lang, int keyId, Object... args) {
        String eff = resolveEffective(lang);
        String template = AuroraGlobalStrings.get(eff, keyId);
        if (args == null || args.length == 0) return template;
        try {
            return String.format(Locale.US, escapeLiteralPercents(template), args);
        } catch (Throwable ignored) {
            try {
                return String.format(Locale.US, escapeLiteralPercents(AuroraGlobalStrings.get(LANG_EN, keyId)), args);
            } catch (Throwable ignored2) {
                return template;
            }
        }
    }

    /** Escapes literal '%' characters (e.g. "100%" or Turkish "%100") while keeping "%1$s"/"%2$d"/"%%". */
    private static String escapeLiteralPercents(String template) {
        if (template == null || template.indexOf('%') < 0) return template;
        int len = template.length();
        StringBuilder sb = new StringBuilder(len + 4);
        for (int i = 0; i < len; i++) {
            char c = template.charAt(i);
            if (c != '%') {
                sb.append(c);
                continue;
            }
            if (i + 1 < len && template.charAt(i + 1) == '%') {
                sb.append("%%");
                i++;
            } else if (i + 3 < len
                    && template.charAt(i + 1) >= '1' && template.charAt(i + 1) <= '9'
                    && template.charAt(i + 2) == '$'
                    && (template.charAt(i + 3) == 's' || template.charAt(i + 3) == 'd' || template.charAt(i + 3) == 'f')) {
                sb.append(template, i, i + 4);
                i += 3;
            } else {
                sb.append("%%");
            }
        }
        return sb.toString();
    }

    /** Trilingual selector accepting an explicit resolved or raw language mode. */
    public static String t(String lang, String en, String vi, String tr) {
        String eff = resolveEffective(lang);
        if (LANG_VI.equals(eff)) return vi != null ? vi : en;
        if (LANG_TR.equals(eff)) return tr != null ? tr : en;
        return en;
    }

    /**
     * Convenience selector for legacy bilingual {@code (en, vi)} call sites:
     * returns {@code vi} in Vietnamese, translates {@code en} via {@link AuroraTrDictionary} in
     * Turkish, and returns {@code en} in other locales.
     */
    public static String selectEnViOrTr(String mode, String en, String vi) {
        String eff = resolveEffective(mode);
        if (LANG_VI.equals(eff)) return vi != null ? vi : en;
        if (LANG_TR.equals(eff)) return translateEnToTr(en);
        return en;
    }

    /** Translates an English UI label, heading, or patch description into natural Turkish. */
    public static String translateEnToTr(String en) {
        return AuroraTrDictionary.translate(en);
    }

    /**
     * Folds Vietnamese ({@code đ/Đ}), Turkish ({@code ı/İ/ş/ğ/ç/ö/ü}), Polish ({@code ł/Ł}),
     * German ({@code ß}), Nordic ({@code ø/æ}), Arabic diacritics/Alef variants, and combining marks
     * for instant diacritic-free live search across all 38 languages and all 14 apps.
     */
    public static String foldForSearch(String input) {
        if (input == null || input.isEmpty()) return "";
        StringBuilder pre = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '\u0111': // đ
                case '\u0110': // Đ
                    pre.append('d');
                    break;
                case '\u0131': // ı (Turkish dotless i)
                case '\u0130': // İ (Turkish dotted capital I)
                    pre.append('i');
                    break;
                case '\u0142': // ł
                case '\u0141': // Ł
                    pre.append('l');
                    break;
                case '\u00df': // ß
                    pre.append("ss");
                    break;
                case '\u00f8': // ø
                case '\u00d8': // Ø
                    pre.append('o');
                    break;
                case '\u00e6': // æ
                case '\u00c6': // Æ
                    pre.append("ae");
                    break;
                case '\u0622': // آ
                case '\u0623': // أ
                case '\u0625': // إ
                case '\u0671': // ٱ
                    pre.append('\u0627'); // ا
                    break;
                case '\u0649': // ى
                case '\u06cc': // ی (Persian/Kurdish/Urdu/Pashto Yeh)
                case '\u06d2': // ے (Urdu Barree Yeh)
                case '\u06cd': // ۍ (Pashto Yeh)
                    pre.append('\u064a'); // ي
                    break;
                case '\u06a9': // ک (Persian/Kurdish/Urdu/Pashto Kaf)
                case '\u06aa': // ڪ (Sindhi Swash Kaf)
                    pre.append('\u0643'); // ك
                    break;
                case '\u0629': // ة
                    pre.append('\u0647'); // ه
                    break;
                case '\u0640': // tatweel
                case '\u200c': // ZWNJ
                    break;
                default:
                    pre.append(c);
                    break;
            }
        }
        String nfd = Normalizer.normalize(pre.toString(), Normalizer.Form.NFD);
        StringBuilder out = new StringBuilder(nfd.length());
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK) {
                continue;
            }
            if (c >= 'A' && c <= 'Z') {
                out.append((char) (c + ('a' - 'A')));
            } else {
                out.append(Character.toLowerCase(c));
            }
        }
        return out.toString().trim();
    }

    /**
     * Ranks a supported locale against a user search query offline.
     * Returns -1 for no match, or a non-negative relevance tier (lower = stronger match):
     *   0 = Exact match on code, distinct language, native name, English name, Vietnamese name, or alias
     *   1 = Prefix match on code, native/English/Vietnamese name, country, or alias
     *   2 = Country, territory, region, or alias token match
     *   3 = Substring match on native/English/Vietnamese name or code
     *   4 = Conservative bounded fuzzy match (edit distance <= 1 for len 4..6, <= 2 for len >= 7)
     */
    public static int rankLocaleSearch(String rawQuery, AuroraGlobalStrings.LocaleInfo info) {
        if (info == null) return -1;
        String q = foldForSearch(rawQuery);
        if (q.isEmpty()) return 0;

        String code = foldForSearch(info.code);
        String dist = foldForSearch(info.distinctLanguage);
        String nat = foldForSearch(info.nativeName);
        String eng = foldForSearch(info.englishName);
        String vi = foldForSearch(info.vietnameseName);
        String reg = foldForSearch(info.region);
        String countries = foldForSearch(info.countries);
        String aliases = foldForSearch(info.searchAliases);

        // Tier 0: exact match
        if (q.equals(code) || q.equals(dist) || q.equals(nat) || q.equals(eng) || q.equals(vi)) {
            return 0;
        }
        if (tokenExactMatch(aliases, q) || tokenExactMatch(countries, q)) {
            return 0;
        }

        // Tier 1: prefix match
        if (code.startsWith(q) || nat.startsWith(q) || eng.startsWith(q) || vi.startsWith(q)
                || tokenPrefixMatch(aliases, q) || tokenPrefixMatch(countries, q) || wordPrefixMatch(eng, q)
                || wordPrefixMatch(vi, q) || wordPrefixMatch(nat, q)) {
            return 1;
        }

        // Tier 2: country / region / alias substring match
        if (countries.contains(q) || reg.contains(q) || aliases.contains(q)) {
            return 2;
        }

        // Tier 3: general substring match
        if (nat.contains(q) || eng.contains(q) || vi.contains(q) || code.contains(q)) {
            return 3;
        }

        // Tier 4: conservative typo tolerance (only for queries >= 4 chars to never merge short codes)
        int qLen = q.length();
        if (qLen >= 4) {
            int maxDist = qLen >= 7 ? 2 : 1;
            if (fuzzyMatchAnyWord(eng, q, maxDist)
                    || fuzzyMatchAnyWord(nat, q, maxDist)
                    || fuzzyMatchAnyWord(vi, q, maxDist)
                    || fuzzyMatchAnyWord(countries, q, maxDist)
                    || fuzzyMatchAnyWord(aliases, q, maxDist)) {
                return 4;
            }
        }
        return -1;
    }

    /** Offline ranked search across all verified bundled locales (100% pure-JVM testable). */
    public static List<AuroraGlobalStrings.LocaleInfo> searchSupportedLocales(String rawQuery) {
        AuroraGlobalStrings.LocaleInfo[] all = supportedLocales();
        String q = foldForSearch(rawQuery);
        if (q.isEmpty()) {
            ArrayList<AuroraGlobalStrings.LocaleInfo> copy = new ArrayList<>(all.length);
            Collections.addAll(copy, all);
            return copy;
        }
        ArrayList<Object[]> scored = new ArrayList<>();
        for (int i = 0; i < all.length; i++) {
            int rank = rankLocaleSearch(q, all[i]);
            if (rank >= 0) {
                scored.add(new Object[] { rank, i, all[i] });
            }
        }
        Collections.sort(scored, new Comparator<Object[]>() {
            @Override
            public int compare(Object[] a, Object[] b) {
                int r = Integer.compare((Integer) a[0], (Integer) b[0]);
                if (r != 0) return r;
                // Prefer distinct languages over regional variants at equal rank unless code matched
                AuroraGlobalStrings.LocaleInfo la = (AuroraGlobalStrings.LocaleInfo) a[2];
                AuroraGlobalStrings.LocaleInfo lb = (AuroraGlobalStrings.LocaleInfo) b[2];
                if (la.isVariant != lb.isVariant && (Integer) a[0] > 0) {
                    return la.isVariant ? 1 : -1;
                }
                return Integer.compare((Integer) a[1], (Integer) b[1]);
            }
        });
        ArrayList<AuroraGlobalStrings.LocaleInfo> out = new ArrayList<>(scored.size());
        for (Object[] row : scored) {
            out.add((AuroraGlobalStrings.LocaleInfo) row[2]);
        }
        return out;
    }

    private static boolean tokenExactMatch(String csv, String q) {
        if (csv == null || csv.isEmpty()) return false;
        String[] parts = csv.split(",");
        for (String p : parts) {
            if (q.equals(p.trim())) return true;
        }
        return false;
    }

    private static boolean tokenPrefixMatch(String csv, String q) {
        if (csv == null || csv.isEmpty()) return false;
        String[] parts = csv.split(",");
        for (String p : parts) {
            if (p.trim().startsWith(q)) return true;
        }
        return false;
    }

    private static boolean wordPrefixMatch(String text, String q) {
        if (text == null || text.isEmpty()) return false;
        String[] words = text.split("[\\s(),/\\-]+");
        for (String w : words) {
            if (w.startsWith(q)) return true;
        }
        return false;
    }

    private static boolean fuzzyMatchAnyWord(String text, String q, int maxDist) {
        if (text == null || text.isEmpty()) return false;
        String[] words = text.split("[\\s(),/\\-]+");
        for (String w : words) {
            if (w.length() < 4) continue;
            if (Math.abs(w.length() - q.length()) > maxDist) continue;
            if (boundedLevenshtein(w, q, maxDist) <= maxDist) return true;
        }
        return false;
    }

    private static int boundedLevenshtein(String a, String b, int maxDist) {
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) > maxDist) return maxDist + 1;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            cur[0] = i;
            int rowMin = cur[0];
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + cost);
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (rowMin > maxDist) return maxDist + 1;
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[m];
    }

    /** Resets volatile active language state for pure-JVM unit tests. */
    public static void clearForTests() {
        activeLanguageMode = LANG_AUTO;
    }
}
