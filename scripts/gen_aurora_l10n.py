#!/usr/bin/env python3
"""
Generate shared-ui/src/main/java/app/zaxor/aurora/AuroraGlobalStrings.java
and AuroraLocaleRegistry.java from shared-ui/l10n/manifest.json,
shared-ui/l10n/locales/*.json, and docs/l10n/global-locale-registry.json.

Scalable GZIP+Base64 chunked string-bank architecture (16 locales per compressed block):
- Supports 200+ genuinely distinct languages + regional/script variants 100% offline.
- Keeps DEX string-pool tiny (~300 strings instead of 45,000+) and total compressed size compact.
- Deterministic (gzip mtime=0), pure 7-bit ASCII escaped Java, AnimalSniffer API 26 compatible,
  with lazy per-group decoding into AtomicReferenceArray<String[]>.
"""
from __future__ import annotations

import base64
import gzip
import io
import json
import pathlib
import sys
from typing import Dict, List

ROOT = pathlib.Path(__file__).resolve().parent.parent
L10N_DIR = ROOT / "shared-ui" / "l10n"
MANIFEST_PATH = L10N_DIR / "manifest.json"
LOCALES_DIR = L10N_DIR / "locales"
DOCS_L10N = ROOT / "docs" / "l10n"
GLOBAL_LOCALE_REGISTRY = DOCS_L10N / "global-locale-registry.json"
OUT_JAVA = ROOT / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraGlobalStrings.java"
OUT_REGISTRY_JAVA = ROOT / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora" / "AuroraLocaleRegistry.java"

GROUP_SIZE = 16


def java_escape(s: str) -> str:
    out: List[str] = []
    for ch in s:
        cp = ord(ch)
        if ch == "\\":
            out.append("\\\\")
        elif ch == '"':
            out.append('\\"')
        elif ch == "\n":
            out.append("\\n")
        elif ch == "\r":
            out.append("\\r")
        elif ch == "\t":
            out.append("\\t")
        elif 0x20 <= cp <= 0x7E:
            out.append(ch)
        elif cp <= 0xFFFF:
            out.append(f"\\u{cp:04x}")
        else:
            cp -= 0x10000
            hi = 0xD800 + (cp >> 10)
            lo = 0xDC00 + (cp & 0x3FF)
            out.append(f"\\u{hi:04x}\\u{lo:04x}")
    return '"' + "".join(out) + '"'


def tsv_escape(s: str) -> str:
    return (
        s.replace("\\", "\\\\")
        .replace("\t", "\\t")
        .replace("\r", "\\r")
        .replace("\n", "\\n")
    )


def gzip_b64(raw_bytes: bytes) -> str:
    buf = io.BytesIO()
    with gzip.GzipFile(fileobj=buf, mode="wb", mtime=0) as gz:
        gz.write(raw_bytes)
    return base64.b64encode(buf.getvalue()).decode("ascii")


def build_java_source() -> str:
    manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
    locales: List[Dict] = manifest["locales"]
    en_path = LOCALES_DIR / "en.json"
    en_map: Dict[str, str] = json.loads(en_path.read_text(encoding="utf-8"))
    keys = list(en_map.keys())
    key_index = {k: i for i, k in enumerate(keys)}

    tables: List[List[str]] = []
    distinct_langs = set()
    variant_count = 0
    for loc in locales:
        code = loc["code"]
        distinct_lang = loc.get("distinctLanguage") or code.split("-")[0]
        distinct_langs.add(distinct_lang)
        if loc.get("isVariant"):
            variant_count += 1
        p = LOCALES_DIR / f"{code}.json"
        if not p.exists():
            raise FileNotFoundError(f"Missing locale JSON: {p}")
        data: Dict[str, str] = json.loads(p.read_text(encoding="utf-8"))
        missing = [k for k in keys if k not in data]
        extra = [k for k in data if k not in key_index]
        if missing or extra:
            raise ValueError(f"Locale {code} key mismatch: missing={missing[:5]} extra={extra[:5]}")
        tables.append([data[k] for k in keys])

    # Compress groups of GROUP_SIZE locales into deterministic GZIP+Base64 chunks
    group_chunks: List[List[str]] = []
    for g_start in range(0, len(locales), GROUP_SIZE):
        g_tables = tables[g_start:g_start + GROUP_SIZE]
        # Each line = one locale; columns separated by \t
        raw_lines = ["\t".join(tsv_escape(v) for v in row) for row in g_tables]
        b64 = gzip_b64("\n".join(raw_lines).encode("utf-8"))
        # Slice into 160-char Java string literals (well below 65KB UTF-8 constant limit)
        group_chunks.append([b64[i:i + 160] for i in range(0, len(b64), 160)])

    # Pack LocaleInfo metadata into a single GZIP+Base64 table to keep <clinit> tiny too!
    meta_rows: List[str] = []
    for loc in locales:
        code = loc["code"]
        distinct_lang = loc.get("distinctLanguage") or code.split("-")[0]
        is_var = "1" if loc.get("isVariant") else "0"
        native = loc.get("nativeName", code)
        eng = loc.get("englishName", code)
        vi_name = loc.get("vietnameseName", eng)
        region = loc.get("region", "Global")
        rtl = "1" if loc.get("rtl") else "0"
        countries = ",".join(loc.get("countries", [region]))
        aliases = ",".join(loc.get("aliases", []))
        meta_rows.append("\t".join(tsv_escape(x) for x in [
            code, native, eng, region, rtl, distinct_lang, is_var, vi_name, countries, aliases
        ]))
    meta_b64 = gzip_b64("\n".join(meta_rows).encode("utf-8"))
    meta_chunks = [meta_b64[i:i + 160] for i in range(0, len(meta_b64), 160)]

    lines: List[str] = [
        "// AUTO-GENERATED by scripts/gen_aurora_l10n.py from shared-ui/l10n/locales/*.json.",
        "// DO NOT EDIT DIRECTLY — update shared-ui/l10n/locales/<locale>.json and re-run the generator.",
        "package app.zaxor.aurora;",
        "",
        "import android.util.Base64;",
        "import java.io.BufferedReader;",
        "import java.io.ByteArrayInputStream;",
        "import java.io.InputStreamReader;",
        "import java.nio.charset.StandardCharsets;",
        "import java.util.Collections;",
        "import java.util.HashMap;",
        "import java.util.Locale;",
        "import java.util.Map;",
        "import java.util.concurrent.atomic.AtomicReferenceArray;",
        "import java.util.zip.GZIPInputStream;",
        "",
        "/**",
        f" * Verified global offline multilingual string catalog for Aurora X0R v4.0",
        f" * ({len(distinct_langs)} genuinely distinct languages + {variant_count} regional/script variants =",
        f" * {len(locales)} total verified locales x {len(keys)} Patch Settings keys = {len(locales) * len(keys):,} strings).",
        " * Stored in deterministic GZIP+Base64 blocks decoded lazily on first access for minimal DEX size.",
        " */",
        "public final class AuroraGlobalStrings {",
        "    private AuroraGlobalStrings() { }",
        "",
        "    /** Immutable metadata for one verified supported locale. */",
        "    public static final class LocaleInfo {",
        "        public final String code;",
        "        public final String nativeName;",
        "        public final String englishName;",
        "        public final String region;",
        "        public final boolean rtl;",
        "        public final String distinctLanguage;",
        "        public final boolean isVariant;",
        "        public final String vietnameseName;",
        "        public final String countries;",
        "        public final String searchAliases;",
        "",
        "        LocaleInfo(String code, String nativeName, String englishName, String region, boolean rtl,",
        "                String distinctLanguage, boolean isVariant, String vietnameseName,",
        "                String countries, String searchAliases) {",
        "            this.code = code;",
        "            this.nativeName = nativeName;",
        "            this.englishName = englishName;",
        "            this.region = region;",
        "            this.rtl = rtl;",
        "            this.distinctLanguage = distinctLanguage;",
        "            this.isVariant = isVariant;",
        "            this.vietnameseName = vietnameseName;",
        "            this.countries = countries;",
        "            this.searchAliases = searchAliases;",
        "        }",
        "    }",
        "",
        f"    public static final int KEY_COUNT = {len(keys)};",
        f"    public static final int LOCALE_COUNT = {len(locales)};",
        f"    public static final int DISTINCT_LANGUAGE_COUNT = {len(distinct_langs)};",
        f"    public static final int REGIONAL_VARIANT_COUNT = {variant_count};",
        f"    private static final int GROUP_SIZE = {GROUP_SIZE};",
        "",
    ]

    for idx, k in enumerate(keys):
        const_name = "K_" + k.upper()
        lines.append(f"    public static final int {const_name} = {idx};")

    lines.append("")
    lines.append("    private static final String[] META_CHUNKS = new String[] {")
    for ch in meta_chunks:
        lines.append(f"        \"{ch}\",")
    lines.append("    };")
    lines.append("")
    lines.append("    private static final String[] KEY_NAMES = new String[] {")
    for k in keys:
        lines.append(f"        {java_escape(k)},")
    lines.append("    };")
    lines.append("")
    lines.append("    private static final LocaleInfo[] LOCALES;")
    lines.append("    private static final Map<String, Integer> CODE_TO_INDEX;")
    lines.append("    private static final Map<String, String> ALIAS_TO_CODE;")
    lines.append("    private static final Map<String, Integer> KEY_TO_ID;")
    lines.append("    private static final AtomicReferenceArray<String[]> CACHE = new AtomicReferenceArray<>(LOCALE_COUNT);")
    lines.append("")
    lines.append("    static {")
    lines.append("        LOCALES = decodeMeta();")
    lines.append("        HashMap<String, Integer> c2i = new HashMap<>(LOCALE_COUNT * 2);")
    lines.append("        HashMap<String, String> a2c = new HashMap<>(LOCALE_COUNT * 4);")
    lines.append("        for (int i = 0; i < LOCALES.length; i++) {")
    lines.append("            LocaleInfo info = LOCALES[i];")
    lines.append("            c2i.put(info.code, i);")
    lines.append("            String lower = info.code.toLowerCase(Locale.ROOT);")
    lines.append("            if (!a2c.containsKey(lower)) a2c.put(lower, info.code);")
    lines.append("            String under = lower.replace('-', '_');")
    lines.append("            if (!a2c.containsKey(under)) a2c.put(under, info.code);")
    lines.append("        }")
    lines.append("        for (int i = 0; i < LOCALES.length; i++) {")
    lines.append("            LocaleInfo info = LOCALES[i];")
    lines.append("            if (info.searchAliases == null || info.searchAliases.isEmpty()) continue;")
    lines.append("            String[] als = info.searchAliases.split(\",\");")
    lines.append("            for (String al : als) {")
    lines.append("                String norm = al.trim().toLowerCase(Locale.ROOT);")
    lines.append("                if (norm.isEmpty()) continue;")
    lines.append("                if (!a2c.containsKey(norm)) a2c.put(norm, info.code);")
    lines.append("                String hy = norm.replace('_', '-');")
    lines.append("                if (!a2c.containsKey(hy)) a2c.put(hy, info.code);")
    lines.append("                String un = norm.replace('-', '_');")
    lines.append("                if (!a2c.containsKey(un)) a2c.put(un, info.code);")
    lines.append("            }")
    lines.append("        }")
    lines.append("        CODE_TO_INDEX = Collections.unmodifiableMap(c2i);")
    lines.append("        ALIAS_TO_CODE = Collections.unmodifiableMap(a2c);")
    lines.append("")
    lines.append("        HashMap<String, Integer> k2i = new HashMap<>(KEY_COUNT * 2);")
    lines.append("        for (int i = 0; i < KEY_NAMES.length; i++) {")
    lines.append("            k2i.put(KEY_NAMES[i], i);")
    lines.append("        }")
    lines.append("        KEY_TO_ID = Collections.unmodifiableMap(k2i);")
    lines.append("    }")
    lines.append("")
    lines.append("    public static LocaleInfo[] supportedLocales() {")
    lines.append("        LocaleInfo[] copy = new LocaleInfo[LOCALES.length];")
    lines.append("        System.arraycopy(LOCALES, 0, copy, 0, LOCALES.length);")
    lines.append("        return copy;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static LocaleInfo findLocale(String code) {")
    lines.append("        String canon = canonicalize(code);")
    lines.append("        Integer idx = canon != null ? CODE_TO_INDEX.get(canon) : null;")
    lines.append("        return idx != null ? LOCALES[idx] : LOCALES[0];")
    lines.append("    }")
    lines.append("")
    lines.append("    /** Normalizes a raw BCP-47 tag or legacy alias to a verified canonical code, or null if unsupported. */")
    lines.append("    public static String canonicalize(String raw) {")
    lines.append("        if (raw == null) return null;")
    lines.append("        String s = raw.trim().replace('_', '-').toLowerCase(Locale.ROOT);")
    lines.append("        if (s.isEmpty() || \"auto\".equals(s) || s.length() > 35) return null;")
    lines.append("        if (!s.matches(\"^[a-z]{2,3}(-[a-z0-9]{2,8}){0,3}$\")) return null;")
    lines.append("        String exact = ALIAS_TO_CODE.get(s);")
    lines.append("        if (exact != null) return exact;")
    lines.append("        // Try progressively stripping trailing subtags while avoiding incompatible script fallback")
    lines.append("        int lastDash = s.lastIndexOf('-');")
    lines.append("        while (lastDash > 0) {")
    lines.append("            s = s.substring(0, lastDash);")
    lines.append("            String hit = ALIAS_TO_CODE.get(s);")
    lines.append("            if (hit != null) return hit;")
    lines.append("            lastDash = s.lastIndexOf('-');")
    lines.append("        }")
    lines.append("        return null;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static boolean isRtlCode(String code) {")
    lines.append("        LocaleInfo info = findLocale(code);")
    lines.append("        return info != null && info.rtl;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static String get(String langCode, int keyId) {")
    lines.append("        if (keyId < 0 || keyId >= KEY_COUNT) return \"\";")
    lines.append("        String packVal = AuroraLanguagePackManager.getOverride(langCode, keyId);")
    lines.append("        if (packVal != null && !packVal.isEmpty()) return packVal;")
    lines.append("        String canon = canonicalize(langCode);")
    lines.append("        int locIdx = 0;")
    lines.append("        if (canon != null) {")
    lines.append("            Integer idx = CODE_TO_INDEX.get(canon);")
    lines.append("            if (idx != null) locIdx = idx;")
    lines.append("        }")
    lines.append("        String[] arr = tableForIndex(locIdx);")
    lines.append("        String val = (arr != null && keyId < arr.length) ? arr[keyId] : null;")
    lines.append("        if (val != null && !val.isEmpty()) return val;")
    lines.append("        String[] en = tableForIndex(0);")
    lines.append("        return (en != null && keyId < en.length) ? en[keyId] : \"\";")
    lines.append("    }")
    lines.append("")
    lines.append("    public static int keyIndex(String key) {")
    lines.append("        Integer id = key != null ? KEY_TO_ID.get(key) : null;")
    lines.append("        return id != null ? id : -1;")
    lines.append("    }")
    lines.append("")
    lines.append("    public static String getByKey(String langCode, String key) {")
    lines.append("        Integer id = key != null ? KEY_TO_ID.get(key) : null;")
    lines.append("        return id != null ? get(langCode, id) : (key != null ? key : \"\");")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String[] tableForIndex(int idx) {")
    lines.append("        if (idx < 0 || idx >= LOCALE_COUNT) idx = 0;")
    lines.append("        String[] cached = CACHE.get(idx);")
    lines.append("        if (cached != null) return cached;")
    lines.append("        decodeGroup(idx / GROUP_SIZE);")
    lines.append("        String[] after = CACHE.get(idx);")
    lines.append("        return after != null ? after : new String[KEY_COUNT];")
    lines.append("    }")
    lines.append("")
    lines.append("    private static void decodeGroup(int groupIdx) {")
    lines.append("        String[] chunks = groupChunks(groupIdx);")
    lines.append("        if (chunks == null || chunks.length == 0) return;")
    lines.append("        StringBuilder sb = new StringBuilder();")
    lines.append("        for (String c : chunks) sb.append(c);")
    lines.append("        byte[] gz = decodeBase64(sb.toString());")
    lines.append("        if (gz.length == 0) return;")
    lines.append("        int base = groupIdx * GROUP_SIZE;")
    lines.append("        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));")
    lines.append("             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {")
    lines.append("            String line;")
    lines.append("            int offset = 0;")
    lines.append("            while ((line = br.readLine()) != null) {")
    lines.append("                int locIdx = base + offset;")
    lines.append("                if (locIdx >= LOCALE_COUNT) break;")
    lines.append("                String[] cols = line.split(\"\\t\", -1);")
    lines.append("                String[] row = new String[KEY_COUNT];")
    lines.append("                int limit = Math.min(cols.length, KEY_COUNT);")
    lines.append("                for (int k = 0; k < limit; k++) {")
    lines.append("                    row[k] = unescapeTsv(cols[k]);")
    lines.append("                }")
    lines.append("                CACHE.compareAndSet(locIdx, null, row);")
    lines.append("                offset++;")
    lines.append("            }")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("    }")
    lines.append("")
    lines.append("    private static LocaleInfo[] decodeMeta() {")
    lines.append("        StringBuilder sb = new StringBuilder();")
    lines.append("        for (String c : META_CHUNKS) sb.append(c);")
    lines.append("        byte[] gz = decodeBase64(sb.toString());")
    lines.append("        LocaleInfo[] out = new LocaleInfo[LOCALE_COUNT];")
    lines.append("        int idx = 0;")
    lines.append("        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));")
    lines.append("             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {")
    lines.append("            String line;")
    lines.append("            while ((line = br.readLine()) != null && idx < LOCALE_COUNT) {")
    lines.append("                if (line.isEmpty()) continue;")
    lines.append("                String[] cols = line.split(\"\\t\", -1);")
    lines.append("                if (cols.length < 10) continue;")
    lines.append("                out[idx++] = new LocaleInfo(")
    lines.append("                    unescapeTsv(cols[0]), unescapeTsv(cols[1]), unescapeTsv(cols[2]), unescapeTsv(cols[3]),")
    lines.append("                    \"1\".equals(cols[4]), unescapeTsv(cols[5]), \"1\".equals(cols[6]),")
    lines.append("                    unescapeTsv(cols[7]), unescapeTsv(cols[8]), unescapeTsv(cols[9]));")
    lines.append("            }")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        for (int i = idx; i < LOCALE_COUNT; i++) {")
    lines.append("            out[i] = new LocaleInfo(\"en\", \"English\", \"English\", \"Global\", false, \"en\", false, \"Ti\\u1ebfng Anh\", \"Global\", \"\");")
    lines.append("        }")
    lines.append("        return out;")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String unescapeTsv(String s) {")
    lines.append("        if (s == null || s.indexOf('\\\\') < 0) return s != null ? s : \"\";")
    lines.append("        StringBuilder sb = new StringBuilder(s.length());")
    lines.append("        int len = s.length();")
    lines.append("        for (int i = 0; i < len; i++) {")
    lines.append("            char c = s.charAt(i);")
    lines.append("            if (c == '\\\\' && i + 1 < len) {")
    lines.append("                char n = s.charAt(++i);")
    lines.append("                if (n == 'n') sb.append('\\n');")
    lines.append("                else if (n == 'r') sb.append('\\r');")
    lines.append("                else if (n == 't') sb.append('\\t');")
    lines.append("                else sb.append(n);")
    lines.append("            } else {")
    lines.append("                sb.append(c);")
    lines.append("            }")
    lines.append("        }")
    lines.append("        return sb.toString();")
    lines.append("    }")
    lines.append("")
    lines.append("    private static byte[] decodeBase64(String b64) {")
    lines.append("        try {")
    lines.append("            byte[] out = Base64.decode(b64, Base64.DEFAULT);")
    lines.append("            if (out != null && out.length > 0) return out;")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        try {")
    lines.append("            Class<?> cls = Class.forName(\"java.util.Base64\");")
    lines.append("            Object dec = cls.getMethod(\"getDecoder\").invoke(null);")
    lines.append("            byte[] out = (byte[]) dec.getClass().getMethod(\"decode\", String.class).invoke(dec, b64);")
    lines.append("            if (out != null) return out;")
    lines.append("        } catch (Throwable ignored) { }")
    lines.append("        return new byte[0];")
    lines.append("    }")
    lines.append("")
    lines.append("    private static String[] groupChunks(int groupIdx) {")
    lines.append("        switch (groupIdx) {")
    for g_idx in range(len(group_chunks)):
        lines.append(f"            case {g_idx}: return grp_{g_idx}();")
    lines.append("            default: return grp_0();")
    lines.append("        }")
    lines.append("    }")
    lines.append("")
    for g_idx, chunks in enumerate(group_chunks):
        lines.append(f"    private static String[] grp_{g_idx}() {{")
        lines.append("        return new String[] {")
        for ch in chunks:
            lines.append(f"            \"{ch}\",")
        lines.append("        };")
        lines.append("    }")
        lines.append("")

    lines.append("}")
    lines.append("")
    return "\n".join(lines)


def build_registry_java_source() -> str:
    entries: List[Dict] = []
    if GLOBAL_LOCALE_REGISTRY.is_file():
        reg = json.loads(GLOBAL_LOCALE_REGISTRY.read_text(encoding="utf-8"))
        entries = reg.get("locales", [])

    tsv_lines: List[str] = []
    for e in entries:
        bcp47 = str(e.get("bcp47", "")).replace("\t", " ").replace("\n", " ")
        native = str(e.get("nativeName", bcp47)).replace("\t", " ").replace("\n", " ")
        eng = str(e.get("englishName", bcp47)).replace("\t", " ").replace("\n", " ")
        script = str(e.get("script", "Latn")).replace("\t", " ").replace("\n", " ")
        script_name = str(e.get("scriptName", script)).replace("\t", " ").replace("\n", " ")
        region = str(e.get("regionName", "Global")).replace("\t", " ").replace("\n", " ")
        rtl = "1" if e.get("textDirection") == "rtl" else "0"
        parent = str(e.get("parentLocale", "en")).replace("\t", " ").replace("\n", " ")
        status = str(e.get("status", "DISCOVERED")).replace("\t", " ").replace("\n", " ")
        pct = str(int(round(float(e.get("translationCompleteness", 0.0)) * 100)))
        tsv_lines.append("\t".join([bcp47, native, eng, script, script_name, region, rtl, parent, status, pct]))

    b64 = gzip_b64("\n".join(tsv_lines).encode("utf-8"))
    chunks = [b64[i:i + 120] for i in range(0, len(b64), 120)]

    lines: List[str] = [
        "// AUTO-GENERATED by scripts/gen_aurora_l10n.py from docs/l10n/global-locale-registry.json.",
        "// DO NOT EDIT DIRECTLY — re-run scripts/universal_language_discovery.py and scripts/gen_aurora_l10n.py.",
        "package app.zaxor.aurora;",
        "",
        "import android.util.Base64;",
        "import java.io.BufferedReader;",
        "import java.io.ByteArrayInputStream;",
        "import java.io.InputStreamReader;",
        "import java.nio.charset.StandardCharsets;",
        "import java.util.ArrayList;",
        "import java.util.Collections;",
        "import java.util.HashMap;",
        "import java.util.HashSet;",
        "import java.util.List;",
        "import java.util.Locale;",
        "import java.util.Map;",
        "import java.util.Set;",
        "import java.util.zip.GZIPInputStream;",
        "",
        "/**",
        f" * Scalable gzipped global locale registry ({len(entries)} documented CLDR/XOR locales).",
        " * Decoded lazily on first access; supports parent-locale inheritance and full RTL script detection.",
        " */",
        "public final class AuroraLocaleRegistry {",
        "    private AuroraLocaleRegistry() { }",
        "",
        "    public static final class GlobalLocaleEntry {",
        "        public final String bcp47;",
        "        public final String nativeName;",
        "        public final String englishName;",
        "        public final String script;",
        "        public final String scriptName;",
        "        public final String regionName;",
        "        public final boolean rtl;",
        "        public final String parentLocale;",
        "        public final String status;",
        "        public final int completenessPct;",
        "",
        "        GlobalLocaleEntry(String bcp47, String nativeName, String englishName, String script,",
        "                String scriptName, String regionName, boolean rtl, String parentLocale,",
        "                String status, int completenessPct) {",
        "            this.bcp47 = bcp47;",
        "            this.nativeName = nativeName;",
        "            this.englishName = englishName;",
        "            this.script = script;",
        "            this.scriptName = scriptName;",
        "            this.regionName = regionName;",
        "            this.rtl = rtl;",
        "            this.parentLocale = parentLocale;",
        "            this.status = status;",
        "            this.completenessPct = completenessPct;",
        "        }",
        "    }",
        "",
        f"    public static final int TOTAL_DISCOVERED_LOCALES = {len(entries)};",
        "    private static final Set<String> RTL_SCRIPTS;",
        "    static {",
        "        HashSet<String> s = new HashSet<>();",
        "        for (String r : new String[] { \"Arab\", \"Hebr\", \"Syrc\", \"Thaa\", \"Nkoo\", \"Adlm\", \"Mand\", \"Samr\", \"Mend\", \"Rohg\", \"Yezi\" }) {",
        "            s.add(r.toLowerCase(Locale.ROOT));",
        "        }",
        "        RTL_SCRIPTS = Collections.unmodifiableSet(s);",
        "    }",
        "",
        "    private static final String[] PACKED_CHUNKS = new String[] {",
    ]
    for ch in chunks:
        lines.append(f"        \"{ch}\",")
    lines.extend([
        "    };",
        "",
        "    private static volatile List<GlobalLocaleEntry> cachedEntries;",
        "    private static volatile Map<String, GlobalLocaleEntry> cachedByTag;",
        "",
        "    public static List<GlobalLocaleEntry> allLocales() {",
        "        List<GlobalLocaleEntry> cur = cachedEntries;",
        "        if (cur != null) return cur;",
        "        synchronized (AuroraLocaleRegistry.class) {",
        "            if (cachedEntries != null) return cachedEntries;",
        "            List<GlobalLocaleEntry> list = decodeAll();",
        "            HashMap<String, GlobalLocaleEntry> map = new HashMap<>(list.size() * 2);",
        "            for (GlobalLocaleEntry e : list) {",
        "                map.put(e.bcp47.toLowerCase(Locale.ROOT), e);",
        "            }",
        "            cachedByTag = Collections.unmodifiableMap(map);",
        "            cachedEntries = Collections.unmodifiableList(list);",
        "            return cachedEntries;",
        "        }",
        "    }",
        "",
        "    public static GlobalLocaleEntry find(String bcp47) {",
        "        if (bcp47 == null || bcp47.trim().isEmpty()) return null;",
        "        allLocales();",
        "        return cachedByTag.get(bcp47.trim().replace('_', '-').toLowerCase(Locale.ROOT));",
        "    }",
        "",
        "    public static boolean isRtlLocale(String bcp47) {",
        "        if (bcp47 == null || bcp47.trim().isEmpty()) return false;",
        "        GlobalLocaleEntry e = find(bcp47);",
        "        if (e != null) return e.rtl;",
        "        String[] parts = bcp47.trim().replace('_', '-').split(\"-\");",
        "        for (int i = 1; i < parts.length; i++) {",
        "            if (parts[i].length() == 4 && RTL_SCRIPTS.contains(parts[i].toLowerCase(Locale.ROOT))) return true;",
        "        }",
        "        return false;",
        "    }",
        "",
        "    public static String resolveParentLocale(String bcp47) {",
        "        GlobalLocaleEntry e = find(bcp47);",
        "        return e != null ? e.parentLocale : \"en\";",
        "    }",
        "",
        "    private static byte[] decodeBase64(String b64) {",
        "        try {",
        "            byte[] out = Base64.decode(b64, Base64.DEFAULT);",
        "            if (out != null && out.length > 0) return out;",
        "        } catch (Throwable ignored) { }",
        "        try {",
        "            Class<?> cls = Class.forName(\"java.util.Base64\");",
        "            Object dec = cls.getMethod(\"getDecoder\").invoke(null);",
        "            byte[] out = (byte[]) dec.getClass().getMethod(\"decode\", String.class).invoke(dec, b64);",
        "            if (out != null) return out;",
        "        } catch (Throwable ignored) { }",
        "        return new byte[0];",
        "    }",
        "",
        "    private static List<GlobalLocaleEntry> decodeAll() {",
        "        if (PACKED_CHUNKS.length == 0) return Collections.emptyList();",
        "        StringBuilder sb = new StringBuilder();",
        "        for (String c : PACKED_CHUNKS) sb.append(c);",
        "        byte[] gz = decodeBase64(sb.toString());",
        "        if (gz.length == 0) return Collections.emptyList();",
        "        ArrayList<GlobalLocaleEntry> out = new ArrayList<>(TOTAL_DISCOVERED_LOCALES);",
        "        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz));",
        "             BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {",
        "            String line;",
        "            while ((line = br.readLine()) != null) {",
        "                if (line.isEmpty()) continue;",
        "                String[] cols = line.split(\"\\t\", -1);",
        "                if (cols.length < 10) continue;",
        "                int pct = 0;",
        "                try { pct = Integer.parseInt(cols[9]); } catch (NumberFormatException ignored) { }",
        "                out.add(new GlobalLocaleEntry(",
        "                    cols[0], cols[1], cols[2], cols[3], cols[4], cols[5],",
        "                    \"1\".equals(cols[6]), cols[7], cols[8], pct));",
        "            }",
        "        } catch (Throwable ignored) { }",
        "        return out;",
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def main() -> int:
    check_only = "--check" in sys.argv
    src = build_java_source()
    reg_src = build_registry_java_source()
    targets = [(OUT_JAVA, src), (OUT_REGISTRY_JAVA, reg_src)]
    if check_only:
        for path, expected in targets:
            if not path.exists():
                print(f"MISSING generated file: {path}", file=sys.stderr)
                return 1
            cur = path.read_text(encoding="utf-8")
            if cur != expected:
                print(f"DRIFT detected in {path}; re-run scripts/gen_aurora_l10n.py", file=sys.stderr)
                return 1
            print(f"OK: {path.relative_to(ROOT)} is in sync.")
        return 0
    for path, content in targets:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        print(f"Generated {path.relative_to(ROOT)} ({len(content):,} chars)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
