package app.zaxor.extension.zalo.messages;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.chat.ConversationMenuRegistry;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Local custom Chat Tags ("Tem chat") engine:
 * - User-created colored tags (up to 16) that work 100% locally on any Zalo account without
 *   depending on server-gated Business/Comm4Work entitlements.
 * - Multi-tag assignment per conversation via the shared conversation long-press menu.
 * - High-contrast rounded colored {@link TagPillSpan} pills rendered at 120Hz on conversation rows.
 * - Live tag filter chips integrated directly into {@link InboxFilter} with unread counts.
 */
public final class ChatTags {
    private static final String TAG = "ChatTags";
    public static final int MENU_ITEM_ID = 0x5A585447; // "ZXTG"
    public static final int MAX_TAGS = 16;
    public static final int MAX_TAGS_PER_CHAT = 4;
    public static final int MAX_TAG_NAME_LENGTH = 24;
    public static final int MAX_ASSIGNED_CHATS = 1000;
    public static final int MAX_ROW_PILLS = 2;

    /** Curated 10-color vibrant tag palette (opaque ARGB). */
    public static final int[] PALETTE = {
        0xFFFF3B5C, // 0: Crimson Red
        0xFF0068FF, // 1: Zalo Electric Blue
        0xFF10B981, // 2: Emerald Green
        0xFFF59E0B, // 3: Amber Gold
        0xFF8B5CF6, // 4: Royal Violet
        0xFF06B6D4, // 5: Bright Cyan
        0xFFEC4899, // 6: Rose Pink
        0xFFF97316, // 7: Sunset Orange
        0xFF6366F1, // 8: Indigo
        0xFF64748B, // 9: Steel Slate
    };

    public static final class Tag {
        public final String id;
        public final String name;
        public final int color;

        public Tag(String id, String name, int color) {
            this.id = id;
            this.name = name;
            this.color = normalizeColor(color);
        }
    }

    private static final Object CACHE_LOCK = new Object();
    private static volatile Boolean cachedEnabled;
    private static volatile Boolean cachedShowRowBadge;
    private static volatile List<Tag> cachedTags;
    private static volatile String cachedAccount;
    private static volatile Map<String, List<String>> cachedAssignments;

    private ChatTags() { }

    public static void invalidateCache() {
        synchronized (CACHE_LOCK) {
            cachedEnabled = null;
            cachedShowRowBadge = null;
            cachedTags = null;
            cachedAccount = null;
            cachedAssignments = null;
        }
    }

    public static boolean isEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedEnabled;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_TAGS_ENABLED, true);
        cachedEnabled = loaded;
        return loaded;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.CHAT_TAGS_ENABLED, enabled).apply();
        invalidateCache();
        if (!enabled) {
            InboxFilter.clearActiveTagIfSet();
        }
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static boolean isRowBadgeEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        Boolean v = cachedShowRowBadge;
        if (v != null) return v;
        boolean loaded = ZaxorPrefs.rawBool(context, ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, true);
        cachedShowRowBadge = loaded;
        return loaded;
    }

    public static void setRowBadgeEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, enabled).apply();
        invalidateCache();
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    // ==================== pure data / serialization ====================

    /** Built-in starter tags used until the user customizes or resets their tag list. */
    public static List<Tag> defaultTags(boolean vietnamese) {
        List<Tag> list = new ArrayList<>(4);
        list.add(new Tag("vip", vietnamese ? "Quan tr\u1ecdng" : "Important", PALETTE[0]));
        list.add(new Tag("work", vietnamese ? "C\u00f4ng vi\u1ec7c" : "Work", PALETTE[1]));
        list.add(new Tag("family", vietnamese ? "Gia \u0111\u00ecnh" : "Family", PALETTE[2]));
        list.add(new Tag("clients", vietnamese ? "Kh\u00e1ch h\u00e0ng" : "Clients", PALETTE[3]));
        return list;
    }

    /** Strips control, Bidi override/isolate, zero-width, and tag chars, clamping cleanly. */
    public static String sanitizeTagName(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < raw.length()) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isISOControl(cp)
                    || cp == 0x061C || cp == 0xFEFF
                    || (cp >= 0x200B && cp <= 0x200F)
                    || cp == 0x2028 || cp == 0x2029
                    || (cp >= 0x202A && cp <= 0x202E)
                    || (cp >= 0x2066 && cp <= 0x2069)
                    || (cp >= 0xE0000 && cp <= 0xE007F)) {
                continue;
            }
            if (sb.length() + Character.charCount(cp) > MAX_TAG_NAME_LENGTH) break;
            sb.appendCodePoint(cp);
        }
        return sb.toString().trim();
    }

    /** Normalizes a tag id into a safe lowercase slug ([a-z0-9_-], max 32 chars). */
    public static String sanitizeTagId(String raw) {
        if (raw == null) return "";
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(Math.min(32, lower.length()));
        for (int i = 0; i < lower.length() && sb.length() < 32; i++) {
            char c = lower.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static int normalizeColor(int rawColor) {
        if (rawColor == 0) return PALETTE[1];
        return 0xFF000000 | rawColor;
    }

    /** Returns crisp black or white foreground ink with WCAG contrast over {@code bgArgb}. */
    public static int contrastTextColor(int bgArgb) {
        int r = (bgArgb >> 16) & 0xFF;
        int g = (bgArgb >> 8) & 0xFF;
        int b = bgArgb & 0xFF;
        // Relative luminance approximation (Rec. 709)
        int luma = (2126 * r + 7152 * g + 722 * b) / 10000;
        return luma >= 168 ? 0xFF111827 : 0xFFFFFFFF;
    }

    public static String generateUniqueTagId(String name, List<Tag> existing) {
        Set<String> used = new LinkedHashSet<>();
        if (existing != null) {
            for (Tag t : existing) used.add(t.id);
        }
        StringBuilder slug = new StringBuilder("t_");
        if (name != null) {
            String lower = name.toLowerCase(Locale.ROOT);
            for (int i = 0; i < lower.length() && slug.length() < 16; i++) {
                char c = lower.charAt(i);
                if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                    slug.append(c);
                }
            }
        }
        if (slug.length() <= 2) slug.append("tag");
        String base = slug.toString();
        if (!used.contains(base)) return base;
        for (int n = 2; n < 1000; n++) {
            String candidate = base + "_" + n;
            if (!used.contains(candidate)) return candidate;
        }
        return "t_" + System.currentTimeMillis();
    }

    public static String serializeTags(List<Tag> tags) {
        List<Object> arr = new ArrayList<>();
        if (tags != null) {
            Set<String> seenIds = new LinkedHashSet<>();
            for (Tag tag : tags) {
                if (tag == null || arr.size() >= MAX_TAGS) break;
                String id = sanitizeTagId(tag.id);
                String name = sanitizeTagName(tag.name);
                if (id.isEmpty() || name.isEmpty() || !seenIds.add(id)) continue;
                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("id", id);
                obj.put("name", name);
                obj.put("color", normalizeColor(tag.color));
                arr.add(obj);
            }
        }
        return SimpleJson.stringify(arr, false);
    }

    @SuppressWarnings("unchecked")
    public static List<Tag> parseTags(String json) {
        List<Tag> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            List<Object> arr = SimpleJson.parseArray(json);
            Set<String> seen = new LinkedHashSet<>();
            for (Object elem : arr) {
                if (out.size() >= MAX_TAGS) break;
                if (!(elem instanceof Map)) continue;
                Map<String, Object> obj = (Map<String, Object>) elem;
                Object rawId = obj.get("id");
                Object rawName = obj.get("name");
                Object rawColor = obj.get("color");
                if (!(rawId instanceof String) || !(rawName instanceof String)) continue;
                String id = sanitizeTagId((String) rawId);
                String name = sanitizeTagName((String) rawName);
                if (id.isEmpty() || name.isEmpty() || !seen.add(id)) continue;
                int color = rawColor instanceof Number ? ((Number) rawColor).intValue() : PALETTE[out.size() % PALETTE.length];
                out.add(new Tag(id, name, color));
            }
        } catch (SimpleJson.ParseException | RuntimeException ignored) { }
        return out;
    }

    /** Strict sanitizer used by SettingsBackup when importing {@code CHAT_TAGS_DEFINITIONS_JSON}. */
    public static String sanitizeDefinitionsJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) return "";
        List<Tag> parsed = parseTags(rawJson);
        return parsed.isEmpty() ? "" : serializeTags(parsed);
    }

    public static String serializeAssignments(Map<String, List<String>> map) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (map != null) {
            for (Map.Entry<String, List<String>> e : map.entrySet()) {
                if (out.size() >= MAX_ASSIGNED_CHATS) break;
                String convId = e.getKey();
                List<String> tagIds = e.getValue();
                if (convId == null || convId.isEmpty() || tagIds == null || tagIds.isEmpty()) continue;
                List<String> clean = new ArrayList<>();
                for (String id : tagIds) {
                    String safe = sanitizeTagId(id);
                    if (!safe.isEmpty() && !clean.contains(safe) && clean.size() < MAX_TAGS_PER_CHAT) {
                        clean.add(safe);
                    }
                }
                if (!clean.isEmpty()) out.put(convId, clean);
            }
        }
        return SimpleJson.stringify(out, false);
    }

    @SuppressWarnings("unchecked")
    public static Map<String, List<String>> parseAssignments(String json, Set<String> validTagIds) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            Map<String, Object> parsed = SimpleJson.parseObject(json);
            for (Map.Entry<String, Object> e : parsed.entrySet()) {
                if (out.size() >= MAX_ASSIGNED_CHATS) break;
                String convId = e.getKey();
                if (convId == null || convId.isEmpty() || !(e.getValue() instanceof List)) continue;
                List<Object> rawIds = (List<Object>) e.getValue();
                List<String> clean = new ArrayList<>();
                for (Object rawId : rawIds) {
                    if (!(rawId instanceof String)) continue;
                    String safe = sanitizeTagId((String) rawId);
                    if (safe.isEmpty() || clean.contains(safe)) continue;
                    if (validTagIds != null && !validTagIds.contains(safe)) continue;
                    clean.add(safe);
                    if (clean.size() >= MAX_TAGS_PER_CHAT) break;
                }
                if (!clean.isEmpty()) out.put(convId, clean);
            }
        } catch (SimpleJson.ParseException | RuntimeException ignored) { }
        return out;
    }

    /** Plain-text prefix format used as graceful fallback when a TextModule strips spans. */
    public static String formatRowBadgePrefix(List<Tag> tags) {
        if (tags == null || tags.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int shown = Math.min(MAX_ROW_PILLS, tags.size());
        for (int i = 0; i < shown; i++) {
            sb.append('[').append(tags.get(i).name).append("] ");
        }
        if (tags.size() > shown) {
            sb.append('+').append(tags.size() - shown).append(' ');
        }
        return sb.toString();
    }

    // ==================== storage & 120Hz cache ====================

    private static String acctSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.INBOX_FILTER_CHIPS);
        return (acct == null || acct.isEmpty()) ? "default" : acct;
    }

    public static List<Tag> getTags(Context context) {
        if (context == null) return Collections.emptyList();
        synchronized (CACHE_LOCK) {
            if (cachedTags != null) return cachedTags;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            String raw = prefs.getString(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON, "");
            List<Tag> loaded;
            if (raw != null && !raw.trim().isEmpty()) {
                loaded = parseTags(raw);
            } else {
                boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                loaded = defaultTags(vi);
            }
            cachedTags = Collections.unmodifiableList(loaded);
            return cachedTags;
        }
    }

    public static Tag findTagById(Context context, String tagId) {
        if (context == null || tagId == null || tagId.isEmpty()) return null;
        for (Tag tag : getTags(context)) {
            if (tag.id.equals(tagId)) return tag;
        }
        return null;
    }

    public static void saveTags(Context context, List<Tag> tags) {
        if (context == null) return;
        String serialized = serializeTags(tags);
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON, serialized).apply();
        // Prune orphan assignments for removed tags.
        Set<String> validIds = new LinkedHashSet<>();
        for (Tag t : parseTags(serialized)) validIds.add(t.id);
        pruneOrphanAssignments(context, validIds);
        invalidateCache();
        InboxFilter.validateActiveTag(context);
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void resetDefaultTags(Context context) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().remove(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON).apply();
        invalidateCache();
        InboxFilter.validateActiveTag(context);
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    private static void ensureAssignmentsLoadedLocked(Context context, String suffix) {
        if (suffix.equals(cachedAccount) && cachedAssignments != null) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String raw = prefs.getString(ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix, "");
        cachedAssignments = parseAssignments(raw, null);
        cachedAccount = suffix;
    }

    private static void pruneOrphanAssignments(Context context, Set<String> validIds) {
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        String key = ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix;
        String raw = prefs.getString(key, "");
        if (raw == null || raw.trim().isEmpty()) return;
        Map<String, List<String>> cleaned = parseAssignments(raw, validIds);
        prefs.edit().putString(key, serializeAssignments(cleaned)).apply();
    }

    public static List<String> getAssignedTagIds(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return Collections.emptyList();
        String suffix = acctSuffix();
        synchronized (CACHE_LOCK) {
            ensureAssignmentsLoadedLocked(context, suffix);
            List<String> ids = cachedAssignments.get(convId);
            return ids == null || ids.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(ids);
        }
    }

    public static List<Tag> getTagsForConversation(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty() || !isEnabled(context)) {
            return Collections.emptyList();
        }
        List<String> assigned = getAssignedTagIds(context, convId);
        if (assigned.isEmpty()) return Collections.emptyList();
        List<Tag> all = getTags(context);
        List<Tag> result = new ArrayList<>(assigned.size());
        for (String id : assigned) {
            for (Tag tag : all) {
                if (tag.id.equals(id)) {
                    result.add(tag);
                    break;
                }
            }
        }
        return result;
    }

    public static boolean hasTag(Context context, String convId, String tagId) {
        if (context == null || convId == null || convId.isEmpty() || tagId == null || tagId.isEmpty()) {
            return false;
        }
        List<String> ids = getAssignedTagIds(context, convId);
        return ids.contains(tagId);
    }

    public static void setConversationTags(Context context, String convId, List<String> tagIds) {
        if (context == null || convId == null || convId.isEmpty()) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        String suffix = acctSuffix();
        String key = ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + suffix;
        Map<String, List<String>> map = parseAssignments(prefs.getString(key, ""), null);
        List<String> clean = new ArrayList<>();
        if (tagIds != null) {
            for (String id : tagIds) {
                String safe = sanitizeTagId(id);
                if (!safe.isEmpty() && !clean.contains(safe) && clean.size() < MAX_TAGS_PER_CHAT) {
                    clean.add(safe);
                }
            }
        }
        if (clean.isEmpty()) {
            map.remove(convId);
        } else {
            if (!map.containsKey(convId) && map.size() >= MAX_ASSIGNED_CHATS) {
                String oldest = map.keySet().iterator().next();
                map.remove(oldest);
            }
            map.put(convId, clean);
        }
        prefs.edit().putString(key, serializeAssignments(map)).apply();
        invalidateCache();
        InboxFilter.refreshAllBars(false);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    // ==================== 120Hz conversation row badge span ====================

    /**
     * Prepends rounded colored {@link TagPillSpan} badges to a conversation preview CharSequence.
     * Prevents double-prepending on repeated binds and degrades cleanly if spans are stripped.
     */
    public static CharSequence decoratePreviewWithTags(Context context, String convId, CharSequence preview, boolean dark) {
        if (context == null || convId == null || convId.isEmpty()
                || !isEnabled(context) || !isRowBadgeEnabled(context)) {
            return preview;
        }
        List<Tag> tags = getTagsForConversation(context, convId);
        if (tags.isEmpty()) return preview;
        if (preview instanceof Spanned) {
            TagPillSpan[] existing = ((Spanned) preview).getSpans(0, preview.length(), TagPillSpan.class);
            if (existing != null && existing.length > 0) return preview;
        }
        float density = context.getResources().getDisplayMetrics().density;
        SpannableStringBuilder sb = new SpannableStringBuilder();
        int shown = Math.min(MAX_ROW_PILLS, tags.size());
        for (int i = 0; i < shown; i++) {
            Tag tag = tags.get(i);
            int start = sb.length();
            String token = "[" + tag.name + "]";
            sb.append(token);
            sb.setSpan(new TagPillSpan(tag.name, tag.color, density),
                start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(' ');
        }
        if (tags.size() > shown) {
            int overflow = tags.size() - shown;
            int start = sb.length();
            String more = "+" + overflow;
            sb.append(more);
            sb.setSpan(new TagPillSpan(more, dark ? 0xFF475569 : 0xFF64748B, density),
                start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            sb.append(' ');
        }
        if (preview != null && preview.length() > 0) {
            sb.append(preview);
        }
        return sb;
    }

    /** Compact high-contrast rounded pill badge rendered inline via ReplacementSpan (zero extra Views). */
    public static final class TagPillSpan extends ReplacementSpan {
        private final String label;
        private final int bgColor;
        private final int textColor;
        private final float padH;
        private final float padV;
        private final float radius;
        private final float textScale;
        private final RectF rect = new RectF();

        public TagPillSpan(String label, int bgColor, float density) {
            this.label = label == null ? "" : label;
            this.bgColor = normalizeColor(bgColor);
            this.textColor = contrastTextColor(this.bgColor);
            this.padH = 5.5f * density;
            this.padV = 1.5f * density;
            this.radius = 4.5f * density;
            this.textScale = 0.80f;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            float origSize = paint.getTextSize();
            Typeface origTf = paint.getTypeface();
            paint.setTextSize(origSize * textScale);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            float width = paint.measureText(label) + padH * 2f;
            paint.setTextSize(origSize);
            paint.setTypeface(origTf);
            return Math.round(width);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x,
                int top, int y, int bottom, Paint paint) {
            float origSize = paint.getTextSize();
            int origColor = paint.getColor();
            Paint.Style origStyle = paint.getStyle();
            Typeface origTf = paint.getTypeface();

            paint.setTextSize(origSize * textScale);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            Paint.FontMetrics fm = paint.getFontMetrics();
            float textWidth = paint.measureText(label);
            float pillHeight = (fm.descent - fm.ascent) + padV * 2f;
            float centerY = y + (fm.ascent + fm.descent) * 0.5f;
            float pillTop = centerY - pillHeight * 0.5f;
            float pillBottom = centerY + pillHeight * 0.5f;
            rect.set(x, pillTop, x + textWidth + padH * 2f, pillBottom);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(bgColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            paint.setColor(textColor);
            float baseline = centerY - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, x + padH, baseline, paint);

            paint.setTextSize(origSize);
            paint.setColor(origColor);
            paint.setStyle(origStyle);
            paint.setTypeface(origTf);
        }
    }

    // ==================== conversation long-press menu ====================

    public static void registerMenuContributor() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object conversationRow) {
                try {
                    if (!isEnabled(context)) return;
                    boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
                    boolean dark = ZaloUi.isDarkMode(context);
                    List<Tag> assigned = getTagsForConversation(context, convId);
                    String baseTitle = vi ? "G\u1eafn tem chat" : "Assign chat tags";
                    String title = assigned.isEmpty() ? baseTitle : baseTitle + " (" + assigned.size() + ")";
                    Drawable icon = ZaloUi.zdsIcon(context, "grid_view", dark);
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "menu append failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object conversationRow) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null && convId != null && !convId.isEmpty()) {
                    showAssignDialog(context, convId);
                }
                return true;
            }
        });
    }

    // ==================== Glass UI dialogs ====================

    /** Opens a Liquid-Glass multi-select tag picker for a single conversation. */
    public static void showAssignDialog(Context context, String convId) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, activity);
        boolean dark = ZaloUi.isDarkMode(activity);
        List<Tag> tags = getTags(activity);
        Set<String> selected = new LinkedHashSet<>(getAssignedTagIds(activity, convId));

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = buildGlassDialogShell(dialog, activity, dark,
            vi ? "G\u1eafn tem ph\u00e2n lo\u1ea1i chat" : "Assign chat tags");

        TextView subtitle = ZaloUi.text(activity,
            vi ? "Ch\u1ecdn t\u1ed1i \u0111a " + MAX_TAGS_PER_CHAT + " tem cho h\u1ed9i tho\u1ea1i n\u00e0y"
               : "Pick up to " + MAX_TAGS_PER_CHAT + " tags for this conversation", dark);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(subtitle, subLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        List<CheckBox> boxes = new ArrayList<>();
        for (Tag tag : tags) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 7),
                ZaloUi.px(activity, 4), ZaloUi.px(activity, 7));

            CheckBox cb = new CheckBox(activity);
            cb.setChecked(selected.contains(tag.id));
            cb.setTag(tag.id);
            cb.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) {
                    if (selected.size() >= MAX_TAGS_PER_CHAT) {
                        btn.setChecked(false);
                        Toast.makeText(activity,
                            vi ? "T\u1ed1i \u0111a " + MAX_TAGS_PER_CHAT + " tem m\u1ed7i h\u1ed9i tho\u1ea1i"
                               : "Maximum " + MAX_TAGS_PER_CHAT + " tags per chat",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }
                    selected.add(tag.id);
                } else {
                    selected.remove(tag.id);
                }
            });
            row.addView(cb);
            boxes.add(cb);

            TextView pill = buildTagPillView(activity, tag);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.setMarginStart(ZaloUi.px(activity, 8));
            row.addView(pill, pillLp);
            row.setOnClickListener(v -> cb.setChecked(!cb.isChecked()));
            list.addView(row);
        }

        if (tags.isEmpty()) {
            TextView empty = ZaloUi.text(activity,
                vi ? "Ch\u01b0a c\u00f3 tem n\u00e0o. B\u1ea5m \"+ T\u1ea1o tem\" b\u00ean d\u01b0\u1edbi."
                   : "No tags yet. Tap \"+ New tag\" below.", dark);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTextColor(ZaloUi.secondaryText(dark));
            empty.setPadding(0, ZaloUi.px(activity, 8), 0, ZaloUi.px(activity, 8));
            list.addView(empty);
        }

        int maxListH = ZaloUi.px(activity, 280);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(scroll, scrollLp);
        scroll.post(() -> {
            if (scroll.getHeight() > maxListH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxListH;
                scroll.setLayoutParams(lp);
            }
        });

        // Action row: "+ Tạo tem" / "Xóa hết" on left, "Hủy" + "Lưu" on right
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView newBtn = ZaloUi.text(activity, vi ? "+ T\u1ea1o tem" : "+ New tag", dark);
        newBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        newBtn.setTextColor(ZaloUi.accentColor(dark));
        newBtn.setTypeface(Typeface.DEFAULT_BOLD);
        newBtn.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        newBtn.setOnClickListener(v -> {
            dialog.dismiss();
            showTagEditorDialog(activity, dark, vi, null, () -> showAssignDialog(activity, convId));
        });
        actions.addView(newBtn);

        TextView clearBtn = ZaloUi.text(activity, vi ? "B\u1ecf h\u1ebft" : "Clear", dark);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        clearBtn.setTextColor(ZaloUi.secondaryText(dark));
        clearBtn.setPadding(ZaloUi.px(activity, 6), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 6), ZaloUi.px(activity, 8));
        clearBtn.setOnClickListener(v -> {
            selected.clear();
            for (CheckBox cb : boxes) cb.setChecked(false);
        });
        actions.addView(clearBtn);

        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView cancel = ZaloUi.button(activity, vi ? "H\u1ee7y" : "Cancel", false, dark);
        cancel.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancel);

        TextView save = ZaloUi.button(activity, vi ? "L\u01b0u" : "Save", true, dark);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.setMarginStart(ZaloUi.px(activity, 8));
        save.setOnClickListener(v -> {
            setConversationTags(activity, convId, new ArrayList<>(selected));
            dialog.dismiss();
            Toast.makeText(activity,
                selected.isEmpty()
                    ? (vi ? "\u0110\u00e3 g\u1ee1 h\u1ebft tem chat" : "Removed chat tags")
                    : (vi ? "\u0110\u00e3 l\u01b0u " + selected.size() + " tem chat"
                          : "Saved " + selected.size() + " chat tag(s)"),
                Toast.LENGTH_SHORT).show();
        });
        actions.addView(save, saveLp);

        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassDialog(dialog, box, activity, dark);
    }

    /** Opens the full Tag Manager dialog (create, edit, recolor, delete, reset defaults). */
    public static void showManagerDialog(Context context, boolean dark, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        List<Tag> tags = new ArrayList<>(getTags(activity));

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = buildGlassDialogShell(dialog, activity, dark,
            vi ? "Qu\u1ea3n l\u00fd tem chat (Ph\u00e2n lo\u1ea1i)" : "Manage chat tags");

        TextView hint = ZaloUi.text(activity,
            vi ? "T\u1ea1o tem m\u00e0u \u0111\u1ec3 g\u1eafn v\u00e0o h\u1ed9i tho\u1ea1i (nh\u1ea5n gi\u1eef chat) v\u00e0 l\u1ecdc nhanh tr\u00ean thanh tab."
               : "Create colored tags to assign on chat long-press and filter directly on the Messages tab bar.", dark);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hint.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(hint, hintLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < tags.size(); i++) {
            Tag tag = tags.get(i);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(ZaloUi.px(activity, 2), ZaloUi.px(activity, 6),
                ZaloUi.px(activity, 2), ZaloUi.px(activity, 6));

            TextView pill = buildTagPillView(activity, tag);
            row.addView(pill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

            TextView editBtn = ZaloUi.text(activity, vi ? "S\u1eeda" : "Edit", dark);
            editBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            editBtn.setTextColor(ZaloUi.accentColor(dark));
            editBtn.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 6),
                ZaloUi.px(activity, 10), ZaloUi.px(activity, 6));
            editBtn.setOnClickListener(v -> {
                dialog.dismiss();
                showTagEditorDialog(activity, dark, vi, tag, () -> {
                    if (onChanged != null) onChanged.run();
                    showManagerDialog(activity, dark, vi, onChanged);
                });
            });
            row.addView(editBtn);

            TextView delBtn = ZaloUi.text(activity, vi ? "X\u00f3a" : "Delete", dark);
            delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            delBtn.setTextColor(0xFFFF4D67);
            delBtn.setPadding(ZaloUi.px(activity, 8), ZaloUi.px(activity, 6),
                ZaloUi.px(activity, 4), ZaloUi.px(activity, 6));
            delBtn.setOnClickListener(v -> {
                List<Tag> updated = new ArrayList<>();
                for (Tag cur : getTags(activity)) {
                    if (!cur.id.equals(tag.id)) updated.add(cur);
                }
                saveTags(activity, updated);
                if (onChanged != null) onChanged.run();
                dialog.dismiss();
                showManagerDialog(activity, dark, vi, onChanged);
            });
            row.addView(delBtn);

            list.addView(row);
        }

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(scroll, scrollLp);
        int maxListH = ZaloUi.px(activity, 290);
        scroll.post(() -> {
            if (scroll.getHeight() > maxListH) {
                ViewGroup.LayoutParams lp = scroll.getLayoutParams();
                lp.height = maxListH;
                scroll.setLayoutParams(lp);
            }
        });

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView resetBtn = ZaloUi.text(activity, vi ? "M\u1eb7c \u0111\u1ecbnh" : "Defaults", dark);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        resetBtn.setTextColor(ZaloUi.secondaryText(dark));
        resetBtn.setPadding(ZaloUi.px(activity, 4), ZaloUi.px(activity, 8),
            ZaloUi.px(activity, 8), ZaloUi.px(activity, 8));
        resetBtn.setOnClickListener(v -> {
            resetDefaultTags(activity);
            if (onChanged != null) onChanged.run();
            dialog.dismiss();
            showManagerDialog(activity, dark, vi, onChanged);
        });
        actions.addView(resetBtn);

        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView closeBtn = ZaloUi.button(activity, vi ? "\u0110\u00f3ng" : "Close", false, dark);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        actions.addView(closeBtn);

        if (tags.size() < MAX_TAGS) {
            TextView addBtn = ZaloUi.button(activity, vi ? "+ T\u1ea1o tem" : "+ New tag", true, dark);
            LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            addLp.setMarginStart(ZaloUi.px(activity, 8));
            addBtn.setOnClickListener(v -> {
                dialog.dismiss();
                showTagEditorDialog(activity, dark, vi, null, () -> {
                    if (onChanged != null) onChanged.run();
                    showManagerDialog(activity, dark, vi, onChanged);
                });
            });
            actions.addView(addBtn, addLp);
        }

        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassDialog(dialog, box, activity, dark);
    }

    private static void showTagEditorDialog(Activity activity, boolean dark, boolean vi,
            Tag editing, Runnable onSaved) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        boolean isEdit = editing != null;
        LinearLayout box = buildGlassDialogShell(dialog, activity, dark,
            isEdit ? (vi ? "S\u1eeda tem chat" : "Edit chat tag")
                   : (vi ? "T\u1ea1o tem chat m\u1edbi" : "New chat tag"));

        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setTextColor(ZaloUi.primaryText(activity, dark));
        input.setHintTextColor(ZaloUi.secondaryText(dark));
        input.setHint(vi ? "T\u00ean tem (VD: VIP, C\u00f4ng vi\u1ec7c, \u0110\u01a1n h\u00e0ng...)"
                         : "Tag name (e.g. VIP, Work, Orders...)");
        if (isEdit) {
            input.setText(editing.name);
            input.setSelection(editing.name.length());
        }
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(input, inLp);

        TextView colorTitle = ZaloUi.text(activity, vi ? "M\u00e0u tem" : "Tag color", dark);
        colorTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        colorTitle.setTextColor(ZaloUi.secondaryText(dark));
        LinearLayout.LayoutParams ctLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp.bottomMargin = ZaloUi.px(activity, 8);
        box.addView(colorTitle, ctLp);

        int[] selectedColor = { isEdit ? editing.color : PALETTE[0] };
        HorizontalScrollView swatchScroll = new HorizontalScrollView(activity);
        swatchScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout swatchRow = new LinearLayout(activity);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        View[] swatches = new View[PALETTE.length];
        int swatchSize = ZaloUi.px(activity, 32);
        int ringStroke = ZaloUi.px(activity, 2.5f);

        Runnable refreshSwatches = () -> {
            for (int i = 0; i < PALETTE.length; i++) {
                GradientDrawable dot = new GradientDrawable();
                dot.setShape(GradientDrawable.OVAL);
                dot.setColor(PALETTE[i]);
                if (PALETTE[i] == selectedColor[0]) {
                    dot.setStroke(ringStroke, dark ? Color.WHITE : 0xFF111827);
                }
                swatches[i].setBackground(dot);
            }
        };

        for (int i = 0; i < PALETTE.length; i++) {
            final int color = PALETTE[i];
            View dot = new View(activity);
            dot.setClickable(true);
            dot.setOnClickListener(v -> {
                selectedColor[0] = color;
                refreshSwatches.run();
            });
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
            if (i > 0) dlp.setMarginStart(ZaloUi.px(activity, 8));
            swatchRow.addView(dot, dlp);
            swatches[i] = dot;
        }
        refreshSwatches.run();
        swatchScroll.addView(swatchRow);
        LinearLayout.LayoutParams ssLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ssLp.bottomMargin = ZaloUi.px(activity, 16);
        box.addView(swatchScroll, ssLp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        TextView cancel = ZaloUi.button(activity, vi ? "H\u1ee7y" : "Cancel", false, dark);
        cancel.setOnClickListener(v -> dialog.dismiss());
        actions.addView(cancel);

        TextView save = ZaloUi.button(activity, vi ? "L\u01b0u" : "Save", true, dark);
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.setMarginStart(ZaloUi.px(activity, 8));
        save.setOnClickListener(v -> {
            String cleanName = sanitizeTagName(input.getText() == null ? "" : input.getText().toString());
            if (cleanName.isEmpty()) {
                Toast.makeText(activity,
                    vi ? "Vui l\u00f2ng nh\u1eadp t\u00ean tem" : "Please enter a tag name",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            List<Tag> current = new ArrayList<>(getTags(activity));
            if (isEdit) {
                for (int i = 0; i < current.size(); i++) {
                    if (current.get(i).id.equals(editing.id)) {
                        current.set(i, new Tag(editing.id, cleanName, selectedColor[0]));
                        break;
                    }
                }
            } else {
                if (current.size() >= MAX_TAGS) {
                    Toast.makeText(activity,
                        vi ? "\u0110\u00e3 \u0111\u1ea1t t\u1ed1i \u0111a " + MAX_TAGS + " tem"
                           : "Maximum " + MAX_TAGS + " tags reached",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                String id = generateUniqueTagId(cleanName, current);
                current.add(new Tag(id, cleanName, selectedColor[0]));
            }
            saveTags(activity, current);
            dialog.dismiss();
            if (onSaved != null) onSaved.run();
        });
        actions.addView(save, saveLp);
        box.addView(actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        showGlassDialog(dialog, box, activity, dark);
    }

    private static TextView buildTagPillView(Context context, Tag tag) {
        TextView tv = new TextView(context);
        tv.setText(tag.name);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setTextColor(contrastTextColor(tag.color));
        tv.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 4),
            ZaloUi.px(context, 10), ZaloUi.px(context, 4));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(tag.color);
        bg.setCornerRadius(ZaloUi.px(context, 12));
        tv.setBackground(bg);
        return tv;
    }

    private static LinearLayout buildGlassDialogShell(Dialog dialog, Context context, boolean dark, String titleText) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(context, 18), ZaloUi.px(context, 18),
            ZaloUi.px(context, 18), ZaloUi.px(context, 14));
        GradientDrawable fallback = new GradientDrawable();
        fallback.setColor(ZaloUi.dialogColor(context, dark));
        fallback.setCornerRadius(ZaloUi.px(context, 18));
        box.setBackground(fallback);

        TextView title = ZaloUi.text(context, titleText, dark);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.create(title.getTypeface(), Typeface.BOLD));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = ZaloUi.px(context, 6);
        box.addView(title, tlp);
        return box;
    }

    private static void showGlassDialog(Dialog dialog, View box, Context context, boolean dark) {
        dialog.setContentView(box);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
        }
        ChatScreenGlass.applyDialogGlass(dialog, box, context, dark);
        dialog.show();
        if (window != null) {
            int width = Math.min(
                context.getResources().getDisplayMetrics().widthPixels - ZaloUi.px(context, 32),
                ZaloUi.px(context, 360));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
