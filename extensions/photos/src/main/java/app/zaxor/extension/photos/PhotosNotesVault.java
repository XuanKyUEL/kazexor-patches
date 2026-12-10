/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosNotesVault.java
// Java / Android API 26+ / Unified 100% Offline Sanitized Photo Journal & Album Notes Vault (Search + JSON/TXT Export)

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosNotesVault {

    public static final String KEY_NOTES_JSON = "photos_offline_notes_vault_v1";
    private static final String LEGACY_JOURNAL_KEY = "photos_journal_vault_json";
    public static final int MAX_NOTES = 100;
    public static final int MAX_TITLE_LEN = 80;
    public static final int MAX_BODY_LEN = 600;

    public static final class PhotoNote {
        public final long id;
        public final String title;
        public final String body;
        public final long createdAtMs;

        public PhotoNote(long id, String title, String body) {
            this(id, title, body, id > 1_000_000_000_000L ? id : 0L);
        }

        public PhotoNote(long id, String title, String body, long createdAtMs) {
            this.id = id;
            this.title = title;
            this.body = body;
            this.createdAtMs = createdAtMs;
        }
    }

    private PhotosNotesVault() {
    }

    public static String sanitizeText(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t') continue;
            if (c == 0x7F) continue;
            if ((c >= '\u202A' && c <= '\u202E') || (c >= '\u2066' && c <= '\u2069')) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static List<PhotoNote> listNotes() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return Collections.emptyList();
        migrateLegacyJournalIfPresent(sp);
        String raw = sp.getString(KEY_NOTES_JSON, "[]");
        return parseJsonNotes(raw);
    }

    private static List<PhotoNote> parseJsonNotes(String raw) {
        List<PhotoNote> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                long id = o.optLong("id", i + 1L);
                String title = sanitizeText(o.optString("title", ""), MAX_TITLE_LEN);
                String body = sanitizeText(o.optString("body", ""), MAX_BODY_LEN);
                long ts = o.optLong("ts", id > 1_000_000_000_000L ? id : 0L);
                if (!title.isEmpty()) {
                    out.add(new PhotoNote(id, title, body, ts));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void migrateLegacyJournalIfPresent(SharedPreferences sp) {
        String legacyRaw = sp.getString(LEGACY_JOURNAL_KEY, null);
        if (legacyRaw == null || legacyRaw.isEmpty()) return;
        List<PhotoNote> existing = parseJsonNotes(sp.getString(KEY_NOTES_JSON, "[]"));
        List<PhotoNote> legacy = parseJsonNotes(legacyRaw);
        if (!legacy.isEmpty()) {
            List<PhotoNote> merged = new ArrayList<>(existing);
            for (PhotoNote entry : legacy) {
                if (merged.size() >= MAX_NOTES) break;
                boolean duplicate = false;
                for (PhotoNote cur : merged) {
                    if (cur.title.equals(entry.title) && cur.body.equals(entry.body)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) {
                    merged.add(entry);
                }
            }
            saveNotes(sp, merged);
        }
        sp.edit().remove(LEGACY_JOURNAL_KEY).apply();
    }

    public static List<PhotoNote> searchNotes(String query) {
        List<PhotoNote> all = listNotes();
        if (query == null || query.trim().isEmpty()) return all;
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<PhotoNote> hits = new ArrayList<>();
        for (PhotoNote e : all) {
            if (e.title.toLowerCase(Locale.ROOT).contains(needle)
                    || e.body.toLowerCase(Locale.ROOT).contains(needle)) {
                hits.add(e);
            }
        }
        return hits;
    }

    public static boolean addNote(String rawTitle, String rawBody) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        String title = sanitizeText(rawTitle, MAX_TITLE_LEN);
        if (title.isEmpty()) return false;
        String body = sanitizeText(rawBody, MAX_BODY_LEN);
        List<PhotoNote> notes = new ArrayList<>(listNotes());
        long now = System.currentTimeMillis();
        long nextId = now;
        for (PhotoNote n : notes) {
            if (n.id >= nextId) nextId = n.id + 1L;
        }
        notes.add(0, new PhotoNote(nextId, title, body, now));
        while (notes.size() > MAX_NOTES) {
            notes.remove(notes.size() - 1);
        }
        saveNotes(sp, notes);
        PhotosHooks.recordHit("local_photo_notes_vault");
        return true;
    }

    public static boolean deleteNote(long id) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return false;
        List<PhotoNote> notes = new ArrayList<>(listNotes());
        boolean removed = false;
        for (int i = notes.size() - 1; i >= 0; i--) {
            if (notes.get(i).id == id) {
                notes.remove(i);
                removed = true;
            }
        }
        if (removed) saveNotes(sp, notes);
        return removed;
    }

    public static void clearAll() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().remove(KEY_NOTES_JSON).remove(LEGACY_JOURNAL_KEY).apply();
        }
    }

    public static String exportJson() {
        JSONArray arr = new JSONArray();
        for (PhotoNote n : listNotes()) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("body", n.body);
                o.put("ts", n.createdAtMs);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        return arr.toString();
    }

    public static String exportPlainText() {
        List<PhotoNote> all = listNotes();
        if (all.isEmpty()) return "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        StringBuilder sb = new StringBuilder();
        sb.append("# Photos X0R Offline Photo Notes Vault (").append(all.size()).append(" notes)\n\n");
        for (PhotoNote e : all) {
            sb.append("## ").append(e.title);
            if (e.createdAtMs > 0L) {
                sb.append(" [").append(fmt.format(new Date(e.createdAtMs))).append("]");
            }
            sb.append('\n');
            if (!e.body.isEmpty()) {
                sb.append(e.body).append('\n');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static void saveNotes(SharedPreferences sp, List<PhotoNote> notes) {
        JSONArray arr = new JSONArray();
        for (PhotoNote n : notes) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("body", n.body);
                o.put("ts", n.createdAtMs);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        sp.edit().putString(KEY_NOTES_JSON, arr.toString()).apply();
    }
}
