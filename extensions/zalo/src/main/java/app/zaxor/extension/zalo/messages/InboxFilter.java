package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.ChatScreenGlass;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Horizontal quick-filter chip bar at the top of Zalo's Messages tab
 * (All, Unread, Direct, Groups, Strangers, OA + dynamic local custom Chat Tags "Tem chat")
 * with live unread counters, quick "+ Tag" manager trigger, and real-time Liquid Glass backdrop.
 */
public final class InboxFilter {
    private InboxFilter() { }

    private static final String TAG = "InboxFilter";
    private static final String BAR_TAG = "zaxor-inbox-filter-bar";
    private static final String MY_CLOUD_UID = "204278670";
    private static final String ZALO_SYSTEM_UID = "68386082";

    public enum Mode {
        ALL,
        UNREAD,
        DIRECT,
        GROUPS,
        STRANGERS,
        OA;

        public String label(boolean vietnamese) {
            switch (this) {
                case ALL: return vietnamese ? "T\u1ea5t c\u1ea3" : "All";
                case UNREAD: return vietnamese ? "Ch\u01b0a \u0111\u1ecdc" : "Unread";
                case DIRECT: return vietnamese ? "C\u00e1 nh\u00e2n" : "Direct";
                case GROUPS: return vietnamese ? "Nh\u00f3m" : "Groups";
                case STRANGERS: return vietnamese ? "Ng\u01b0\u1eddi l\u1ea1" : "Strangers";
                case OA: return "OA";
                default: return name();
            }
        }
    }

    /** Immutable snapshot of unread conversation counts across built-in tabs and custom tags. */
    public static final class CountSnapshot {
        public final int[] modeUnread;
        public final Map<String, Integer> tagUnread;

        public CountSnapshot(int[] modeUnread, Map<String, Integer> tagUnread) {
            this.modeUnread = modeUnread;
            this.tagUnread = tagUnread;
        }

        public int unreadFor(Mode mode) {
            if (mode == null || mode == Mode.ALL) return 0;
            int idx = mode.ordinal();
            return idx >= 0 && idx < modeUnread.length ? modeUnread[idx] : 0;
        }

        public int unreadForTag(String tagId) {
            if (tagId == null || tagUnread == null) return 0;
            Integer v = tagUnread.get(tagId);
            return v != null ? v : 0;
        }

        public boolean sameAs(CountSnapshot other) {
            if (other == null) return false;
            return Arrays.equals(this.modeUnread, other.modeUnread)
                && this.tagUnread.equals(other.tagUnread);
        }

        static CountSnapshot empty() {
            return new CountSnapshot(new int[Mode.values().length], Collections.emptyMap());
        }
    }

    private static final Object LOCK = new Object();
    /**
     * Store WeakReference values so BarHandle's strong reference to rootView never pins the
     * WeakHashMap key in memory across Activity / MessagesView recreations.
     */
    private static final WeakHashMap<View, WeakReference<BarHandle>> BARS = new WeakHashMap<>();
    private static volatile Mode activeMode = Mode.ALL;
    private static volatile String activeTagId;
    private static volatile boolean defaultApplied;
    private static volatile CountSnapshot lastCounts = CountSnapshot.empty();

    private static volatile Class<?> g74Class;
    private static volatile Field g74ConvField;
    private static volatile Method g74UnreadMethod;
    private static volatile Field g74UnreadField;
    private static volatile Field g74PinnedField;
    private static volatile Method g74PinnedMethod;
    private static volatile Field convUidField;
    private static volatile Method convStrangerMethod;
    private static volatile Field convTimestampField;
    private static volatile Method pinStoreLookupMethod;
    private static volatile Object cachedPinStore;
    private static volatile boolean pinStoreLookupFailed;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_CHIPS, true);
    }

    public static boolean isShowCountsEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, true);
    }

    public static void setShowCountsEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, enabled).apply();
        refreshAllBars(false);
    }

    public static boolean isGlassBarEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_GLASS, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true);
    }

    public static void setGlassBarEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_GLASS, enabled).apply();
        refreshAllBars(false);
    }

    public static Mode activeMode() {
        return activeMode;
    }

    public static String activeTagId() {
        return activeTagId;
    }

    /** Formats a filter chip label with optional compact unread count (e.g. "Nhóm · 3" or "Nhóm · 99+"). */
    public static String formatChipLabel(String baseLabel, int unreadCount, boolean showCounts) {
        String safe = baseLabel == null ? "" : baseLabel;
        if (!showCounts || unreadCount <= 0) return safe;
        String suffix = unreadCount > 99 ? "99+" : String.valueOf(unreadCount);
        return safe + " \u00b7 " + suffix;
    }

    /** Parses a persisted mode name into a valid {@link Mode}, defaulting to {@link Mode#ALL}. */
    public static Mode parseMode(String name) {
        if (name == null || name.trim().isEmpty()) return Mode.ALL;
        String clean = name.trim().toUpperCase(Locale.ROOT);
        for (Mode m : Mode.values()) {
            if (m.name().equals(clean)) return m;
        }
        return Mode.ALL;
    }

    public static Mode defaultMode(Context context) {
        if (context == null) return Mode.ALL;
        return parseMode(ZaxorPrefs.of(context).getString(ZaxorPrefs.DEFAULT_INBOX_FILTER, "ALL"));
    }

    public static void setDefaultMode(Context context, Mode mode) {
        if (context == null) return;
        Mode next = mode == null ? Mode.ALL : mode;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.DEFAULT_INBOX_FILTER, next.name()).apply();
        defaultApplied = true;
        setActiveMode(next);
    }

    public static void resetSessionDefault() {
        boolean changed = activeMode != Mode.ALL || activeTagId != null;
        activeMode = Mode.ALL;
        activeTagId = null;
        defaultApplied = false;
        if (changed) {
            refreshAllBars(true);
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
    }

    public static void setActiveMode(Mode mode) {
        Mode next = mode == null ? Mode.ALL : mode;
        defaultApplied = true;
        if (activeMode == next && activeTagId == null) return;
        activeMode = next;
        activeTagId = null;
        refreshAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void setActiveTagId(String tagId) {
        String clean = ChatTags.sanitizeTagId(tagId);
        if (clean.isEmpty()) {
            setActiveMode(Mode.ALL);
            return;
        }
        defaultApplied = true;
        if (clean.equals(activeTagId)) {
            // Tapping the already-active tag chip toggles cleanly back to All.
            activeTagId = null;
            activeMode = Mode.ALL;
        } else {
            activeTagId = clean;
            activeMode = Mode.ALL;
        }
        refreshAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void clearActiveTagIfSet() {
        if (activeTagId != null) {
            activeTagId = null;
            activeMode = Mode.ALL;
            refreshAllBars(true);
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
    }

    public static void validateActiveTag(Context context) {
        String current = activeTagId;
        if (current != null && ChatTags.findTagById(context, current) == null) {
            activeTagId = null;
            activeMode = Mode.ALL;
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_CHIPS, enabled).apply();
        if (!enabled && (activeMode != Mode.ALL || activeTagId != null)) {
            activeMode = Mode.ALL;
            activeTagId = null;
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        } else if (enabled && !defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode != def && activeTagId == null) {
                activeMode = def;
                MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
            }
        }
        refreshAllBars(false);
    }

    /** Called by LiquidGlassNav.applyConfig / Master Pause to refresh glass styling live. */
    public static void refreshGlassTheme(Context context) {
        refreshAllBars(false);
    }

    /** Pure filter predicate for unit tests and runtime list filtering. */
    public static boolean matches(Mode mode, boolean unread, boolean group, boolean stranger, boolean official) {
        if (mode == null || mode == Mode.ALL) return true;
        switch (mode) {
            case UNREAD: return unread;
            case GROUPS: return group;
            case OA: return official;
            case STRANGERS: return !group && !official && stranger;
            case DIRECT: return !group && !official && !stranger;
            default: return true;
        }
    }

    /** Pure unread-count accumulator for JVM unit tests and runtime list scans. */
    public static void recordUnreadRow(int[] modeUnread, Map<String, Integer> tagUnread,
            boolean unread, boolean group, boolean stranger, boolean official, List<String> assignedTagIds) {
        if (!unread) return;
        modeUnread[Mode.UNREAD.ordinal()]++;
        if (group) {
            modeUnread[Mode.GROUPS.ordinal()]++;
        } else if (official) {
            modeUnread[Mode.OA.ordinal()]++;
        } else if (stranger) {
            modeUnread[Mode.STRANGERS.ordinal()]++;
        } else {
            modeUnread[Mode.DIRECT.ordinal()]++;
        }
        if (tagUnread != null && assignedTagIds != null && !assignedTagIds.isEmpty()) {
            for (String tagId : assignedTagIds) {
                if (tagId == null || tagId.isEmpty()) continue;
                Integer cur = tagUnread.get(tagId);
                tagUnread.put(tagId, cur == null ? 1 : cur + 1);
            }
        }
    }

    /** Pure comparator keeping filtered tab & custom tag rows sorted pinned-first, newest-first, stable index tie-break. */
    public static int compareRowEntries(boolean aPinned, long aTimestamp, int aIndex,
            boolean bPinned, long bTimestamp, int bIndex) {
        if (aPinned != bPinned) return aPinned ? -1 : 1;
        int byTime = Long.compare(bTimestamp, aTimestamp);
        return byTime != 0 ? byTime : Integer.compare(aIndex, bIndex);
    }

    /** Hooked at MessagesListFingerprint (gng.u) to compute unread counts and filter conversations. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static List filterList(List items) {
        if (items == null || items.isEmpty()) {
            if (!lastCounts.sameAs(CountSnapshot.empty())) {
                lastCounts = CountSnapshot.empty();
                refreshAllBars(false);
            }
            return items;
        }
        Context context = ZaloEnv.appContext(Patch.INBOX_FILTER_CHIPS);
        if (context == null || !isEnabled(context)) return items;
        if (!defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode == Mode.ALL && activeTagId == null) {
                activeMode = def;
                refreshAllBars(false);
            }
        }
        boolean tagsEnabled = ChatTags.isEnabled(context);
        String tagFilter = tagsEnabled ? activeTagId : null;
        if (tagFilter != null && ChatTags.findTagById(context, tagFilter) == null) {
            activeTagId = null;
            tagFilter = null;
        }
        Mode mode = activeMode;
        boolean showCounts = isShowCountsEnabled(context);
        boolean needFilter = tagFilter != null || mode != Mode.ALL;

        if (!needFilter && !showCounts) {
            return items;
        }

        int[] modeUnread = showCounts ? new int[Mode.values().length] : null;
        Map<String, Integer> tagUnread = (showCounts && tagsEnabled) ? new LinkedHashMap<>() : null;
        ArrayList filtered = needFilter ? new ArrayList(items.size()) : null;

        for (Object item : items) {
            try {
                if (item == null || !isConversationRow(item)) continue;
                Object conv = conversationOf(item);
                if (conv == null) continue;
                String uid = conversationUid(conv);
                boolean group = uid != null && uid.startsWith("group_");
                boolean official = !group && (ZALO_SYSTEM_UID.equals(uid)
                    || OfficialAccounts.isOfficialAccount(context, uid, conv));
                boolean unread = isUnread(item);
                boolean stranger = !group && !official && !MY_CLOUD_UID.equals(uid) && isStranger(conv);
                List<String> rowTags = tagsEnabled ? ChatTags.getAssignedTagIds(context, uid) : Collections.emptyList();

                if (showCounts) {
                    recordUnreadRow(modeUnread, tagUnread, unread, group, stranger, official, rowTags);
                }
                if (needFilter) {
                    boolean keep = tagFilter != null
                        ? rowTags.contains(tagFilter)
                        : matches(mode, unread, group, stranger, official);
                    if (keep) {
                        filtered.add(item);
                    }
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "filterList item check failed", failure);
                if (filtered != null) filtered.add(item);
            }
        }

        if (showCounts) {
            CountSnapshot nextCounts = new CountSnapshot(
                modeUnread, tagUnread != null ? tagUnread : Collections.emptyMap());
            if (!nextCounts.sameAs(lastCounts)) {
                lastCounts = nextCounts;
                refreshAllBars(false);
            }
        }
        if (!needFilter) return items;
        if (filtered.size() > 1) {
            sortFilteredPinnedFirst(filtered);
        }
        return filtered;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void sortFilteredPinnedFirst(ArrayList filtered) {
        try {
            int n = filtered.size();
            boolean[] pinned = new boolean[n];
            long[] timestamps = new long[n];
            Integer[] order = new Integer[n];
            ClassLoader loader = filtered.get(0).getClass().getClassLoader();
            Object pinStore = resolvePinStore(loader);
            for (int i = 0; i < n; i++) {
                Object item = filtered.get(i);
                order[i] = i;
                Object conv = null;
                String uid = null;
                try {
                    conv = conversationOf(item);
                    if (conv != null) uid = conversationUid(conv);
                } catch (ReflectiveOperationException | RuntimeException ignored) { }
                pinned[i] = isRowPinned(item, uid, pinStore);
                timestamps[i] = readRowTimestamp(conv);
            }
            Arrays.sort(order, (a, b) -> compareRowEntries(pinned[a], timestamps[a], a, pinned[b], timestamps[b], b));
            ArrayList reordered = new ArrayList(n);
            for (int i = 0; i < n; i++) reordered.add(filtered.get(order[i]));
            filtered.clear();
            filtered.addAll(reordered);
        } catch (Throwable ignored) {
            // Preserve Zalo's existing order on any reflective mismatch.
        }
    }

    /** Hooked at the end of MessagesView.o5(...) to attach the horizontal filter & tag bar. */
    public static void attachFilterBar(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (context == null) return;
            if (root.findViewWithTag(BAR_TAG) != null) return;

            int rvId = context.getResources().getIdentifier(
                "recycler_view_msgList", "id", context.getPackageName());
            View listView = rvId == 0 ? null : root.findViewById(rvId);
            if (listView == null || !(listView.getParent() instanceof ViewGroup)) {
                ZaxorLog.w(Patch.INBOX_FILTER_CHIPS, TAG, "recycler_view_msgList unavailable");
                return;
            }
            ViewGroup parent = (ViewGroup) listView.getParent();
            boolean dark = ZaloUi.isDarkMode(context, root);
            int barHeightPx = ZaloUi.px(context, 46);

            boolean overlayMode = !(parent instanceof LinearLayout
                && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL);

            BarHandle handle = buildBar(context, dark, listView, barHeightPx, overlayMode);
            if (!overlayMode) {
                int idx = parent.indexOfChild(listView);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                parent.addView(handle.rootView, Math.max(0, idx), lp);
            } else {
                handle.baseTopPadding = listView.getPaddingTop();
                ViewGroup.LayoutParams lp;
                if (parent instanceof FrameLayout) {
                    FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                    flp.gravity = Gravity.TOP;
                    lp = flp;
                } else if (parent instanceof RelativeLayout) {
                    RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                    rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                    lp = rlp;
                } else {
                    lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                }
                parent.addView(handle.rootView, lp);
                if (listView instanceof ViewGroup) {
                    ((ViewGroup) listView).setClipToPadding(false);
                }
            }
            synchronized (LOCK) {
                BARS.put(handle.rootView, new WeakReference<>(handle));
            }
            handle.rootView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    synchronized (LOCK) {
                        BARS.put(v, new WeakReference<>(handle));
                    }
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    synchronized (LOCK) {
                        BARS.remove(v);
                    }
                }
            });
            boolean enabled = isEnabled(context);
            if (enabled && !defaultApplied) {
                defaultApplied = true;
                Mode def = defaultMode(context);
                if (def != Mode.ALL && activeMode == Mode.ALL && activeTagId == null) {
                    activeMode = def;
                    MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
                }
            }
            applyBarState(handle, enabled);
            ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG, "filter bar attached overlay=" + handle.overlayMode);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "attachFilterBar failed", failure);
        }
    }

    private static BarHandle buildBar(Context context, boolean dark, View listView, int heightPx, boolean overlayMode) {
        FrameLayout rootView = new FrameLayout(context);
        rootView.setTag(BAR_TAG);
        rootView.setClickable(true);
        rootView.setFocusable(false);

        // Live GPU Liquid Glass backdrop (only used in overlay mode on Android 12+ where listView is a sibling).
        LiquidGlassView glassBackdrop = null;
        if (overlayMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            glassBackdrop = new LiquidGlassView(context);
            glassBackdrop.setCornerRadius(0f);
            glassBackdrop.setClickable(false);
            glassBackdrop.setFocusable(false);
            glassBackdrop.setPressEffect(false);
            glassBackdrop.setSampleNearestSourceEdge(true);
            glassBackdrop.setBackdropSource(listView);
            glassBackdrop.setBackdropBaseColor(LiquidGlassNav.resolveBackdropBaseColor(listView, context));
            glassBackdrop.setDynamicBackground(true);
            rootView.addView(glassBackdrop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);

        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = ZaloUi.px(context, 12);
        row.setPadding(padH, ZaloUi.px(context, 6), padH, ZaloUi.px(context, 6));

        scroll.addView(row, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View divider = new View(context);
        divider.setBackgroundColor(ZaloUi.divider(context, dark));
        content.addView(divider, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.5f))));

        rootView.addView(content, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        return new BarHandle(rootView, content, row, divider, glassBackdrop, listView, heightPx, overlayMode);
    }

    public static void refreshAllBars(boolean scrollToTop) {
        List<BarHandle> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            for (WeakReference<BarHandle> ref : BARS.values()) {
                BarHandle h = ref != null ? ref.get() : null;
                if (h != null) snapshot.add(h);
            }
        }
        if (snapshot.isEmpty()) return;
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            for (BarHandle handle : snapshot) {
                Context context = handle.rootView.getContext();
                applyBarState(handle, isEnabled(context));
                if (scrollToTop && handle.listView != null) {
                    try {
                        handle.listView.getClass().getMethod("scrollToPosition", int.class)
                            .invoke(handle.listView, 0);
                    } catch (ReflectiveOperationException | RuntimeException ignored) { }
                }
            }
        });
    }

    private static void applyBarState(BarHandle handle, boolean visible) {
        try {
            handle.rootView.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (handle.overlayMode && handle.listView != null) {
                int targetTop = visible ? handle.baseTopPadding + handle.heightPx : handle.baseTopPadding;
                if (handle.listView.getPaddingTop() != targetTop) {
                    handle.listView.setPadding(
                        handle.listView.getPaddingLeft(),
                        targetTop,
                        handle.listView.getPaddingRight(),
                        handle.listView.getPaddingBottom());
                }
            }
            if (!visible) return;

            Context context = handle.rootView.getContext();
            boolean dark = ZaloUi.isDarkMode(context, handle.rootView);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
            boolean glassOn = isGlassBarEnabled(context);
            boolean softBlur = ChatScreenGlass.isSoftBlurEnabled(context);
            boolean showCounts = isShowCountsEnabled(context);
            boolean tagsEnabled = ChatTags.isEnabled(context);

            // Apply bar background: live LiquidGlassView backdrop (API 31+ overlay) or specular glass or flat surface.
            if (glassOn && handle.glassBackdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                handle.glassBackdrop.setVisibility(View.VISIBLE);
                handle.glassBackdrop.setBackdropBaseColor(
                    LiquidGlassNav.resolveBackdropBaseColor(handle.listView, context));
                LiquidGlassNav.styleSurface(handle.glassBackdrop, context, dark, softBlur);
                handle.rootView.setBackground(null);
                handle.divider.setBackgroundColor(ChatScreenGlass.resolveHairlineColor(dark, softBlur));
            } else {
                if (handle.glassBackdrop != null) {
                    handle.glassBackdrop.setVisibility(View.GONE);
                }
                if (glassOn) {
                    LiquidGlassNav.GlassConfig config = LiquidGlassNav.GlassConfig.fromPrefs(context);
                    handle.rootView.setBackground(
                        ChatScreenGlass.createSurfaceDrawable(context, dark, softBlur, config, 0f, false));
                    handle.divider.setBackgroundColor(ChatScreenGlass.resolveHairlineColor(dark, softBlur));
                } else {
                    handle.rootView.setBackgroundColor(ZaloUi.surface(context, dark));
                    handle.divider.setBackgroundColor(ZaloUi.divider(context, dark));
                }
            }

            CountSnapshot counts = lastCounts;
            Mode selectedMode = activeMode;
            String selectedTag = tagsEnabled ? activeTagId : null;
            int accent = ZaloUi.accentColor(dark);
            int onAccent = ZaloUi.onAccentColor(dark);
            int inactiveBg = glassOn
                ? (dark ? 0x2AFFFFFF : 0xA8FFFFFF)
                : (dark ? 0xFF23262C : 0xFFF0F2F5);
            int inactiveBorder = glassOn
                ? (dark ? 0x38FFFFFF : 0x24000000)
                : (dark ? 0xFF353A44 : 0xFFE1E5EB);
            int inactiveText = dark ? 0xFFE2E6EE : 0xFF2B3240;
            int radius = ZaloUi.px(context, 16);
            int stroke = Math.max(1, ZaloUi.px(context, 0.75f));
            int gap = ZaloUi.px(context, 7);

            handle.row.removeAllViews();

            // 1. Built-in classification tabs
            Mode[] modes = Mode.values();
            for (int i = 0; i < modes.length; i++) {
                Mode mode = modes[i];
                String label = formatChipLabel(mode.label(vietnamese), counts.unreadFor(mode), showCounts);
                boolean active = selectedTag == null && mode == selectedMode;
                TextView chip = createChipView(context, label, active, accent, onAccent,
                    inactiveBg, inactiveBorder, inactiveText, radius, stroke, dark, glassOn);
                chip.setOnClickListener(v -> {
                    try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                    setActiveMode(mode);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) lp.setMarginStart(gap);
                handle.row.addView(chip, lp);
            }

            // 2. Local custom Chat Tags ("Tem chat") + quick manager button
            if (tagsEnabled) {
                List<ChatTags.Tag> tags = ChatTags.getTags(context);
                View sep = new View(context);
                sep.setBackgroundColor(inactiveBorder);
                LinearLayout.LayoutParams sepLp = new LinearLayout.LayoutParams(
                    Math.max(1, ZaloUi.px(context, 1)), ZaloUi.px(context, 18));
                sepLp.setMarginStart(ZaloUi.px(context, 9));
                sepLp.setMarginEnd(ZaloUi.px(context, 2));
                handle.row.addView(sep, sepLp);

                for (ChatTags.Tag tag : tags) {
                    boolean active = tag.id.equals(selectedTag);
                    int tagUnread = counts.unreadForTag(tag.id);
                    String base = active ? tag.name : ("\u25cf " + tag.name);
                    String label = formatChipLabel(base, tagUnread, showCounts);
                    int tagTextOnActive = ChatTags.contrastTextColor(tag.color);
                    int tagBorder = active ? tag.color : ((tag.color & 0x00FFFFFF) | (dark ? 0x66000000 : 0x55000000));
                    int tagInactiveBg = glassOn
                        ? ((tag.color & 0x00FFFFFF) | (dark ? 0x26000000 : 0x1A000000))
                        : ((tag.color & 0x00FFFFFF) | (dark ? 0x22000000 : 0x16000000));
                    TextView chip = createChipView(context, label, active, tag.color, tagTextOnActive,
                        tagInactiveBg, tagBorder, active ? tagTextOnActive : inactiveText, radius, stroke, dark, glassOn);
                    chip.setOnClickListener(v -> {
                        try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        setActiveTagId(tag.id);
                    });
                    chip.setOnLongClickListener(v -> {
                        ChatTags.showManagerDialog(context, dark, vietnamese, () -> refreshAllBars(false));
                        return true;
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.setMarginStart(gap);
                    handle.row.addView(chip, lp);
                }

                // Compact "+ Tem" / "+ Tag" quick manager chip
                String addLabel = vietnamese ? "+ Tem" : "+ Tag";
                TextView manageChip = createChipView(context, addLabel, false, accent, onAccent,
                    inactiveBg, inactiveBorder, accent, radius, stroke, dark, glassOn);
                manageChip.setTypeface(Typeface.DEFAULT_BOLD);
                manageChip.setOnClickListener(v ->
                    ChatTags.showManagerDialog(context, dark, vietnamese, () -> refreshAllBars(false)));
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.setMarginStart(gap);
                handle.row.addView(manageChip, mlp);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "applyBarState failed", failure);
        }
    }

    private static TextView createChipView(Context context, String label, boolean active,
            int activeBg, int activeText, int inactiveBg, int inactiveBorder, int inactiveText,
            int radius, int stroke, boolean dark, boolean glassOn) {
        TextView chip = ZaloUi.text(context, label, dark);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 5),
            ZaloUi.px(context, 12), ZaloUi.px(context, 5));
        chip.setClickable(true);
        chip.setFocusable(true);
        GradientDrawable bg;
        if (active) {
            if (glassOn) {
                int topHighlight = Color.argb(
                    Math.min(255, Color.alpha(activeBg)),
                    Math.min(255, Color.red(activeBg) + 22),
                    Math.min(255, Color.green(activeBg) + 22),
                    Math.min(255, Color.blue(activeBg) + 22));
                bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] { topHighlight, activeBg });
                bg.setStroke(stroke, dark ? 0x66FFFFFF : 0x7AFFFFFF);
            } else {
                bg = new GradientDrawable();
                bg.setColor(activeBg);
            }
            chip.setTextColor(activeText);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
        } else {
            if (glassOn) {
                int topAlpha = Math.min(255, Color.alpha(inactiveBg) + (dark ? 16 : 22));
                int topTint = (topAlpha << 24) | (inactiveBg & 0x00FFFFFF);
                bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] { topTint, inactiveBg });
            } else {
                bg = new GradientDrawable();
                bg.setColor(inactiveBg);
            }
            bg.setStroke(stroke, inactiveBorder);
            chip.setTextColor(inactiveText);
            chip.setTypeface(Typeface.DEFAULT);
        }
        bg.setCornerRadius(radius);
        chip.setBackground(bg);
        if (glassOn) {
            AuroraMotion.attachSpringPress(chip, null);
        }
        return chip;
    }

    private static boolean isConversationRow(Object item) throws ClassNotFoundException {
        Class<?> cls = g74Class;
        if (cls == null) {
            cls = Class.forName("g74", false, item.getClass().getClassLoader());
            g74Class = cls;
        }
        return cls.isInstance(item);
    }

    private static Object conversationOf(Object item) throws ReflectiveOperationException {
        Field field = g74ConvField;
        if (field == null) {
            field = item.getClass().getField("f");
            g74ConvField = field;
        }
        return field.get(item);
    }

    private static String conversationUid(Object conv) throws ReflectiveOperationException {
        Field field = convUidField;
        if (field == null) {
            field = conv.getClass().getField("b");
            convUidField = field;
        }
        Object value = field.get(conv);
        return value instanceof String ? (String) value : null;
    }

    private static boolean isUnread(Object item) {
        try {
            Method m = g74UnreadMethod;
            if (m == null) {
                m = item.getClass().getMethod("h");
                g74UnreadMethod = m;
            }
            if (Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Field f = g74UnreadField;
            if (f == null) {
                f = item.getClass().getField("h");
                g74UnreadField = f;
            }
            return f.getBoolean(item);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isStranger(Object conv) {
        try {
            Method m = convStrangerMethod;
            if (m == null) {
                m = conv.getClass().getMethod("u0");
                convStrangerMethod = m;
            }
            return Boolean.TRUE.equals(m.invoke(conv));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static Object resolvePinStore(ClassLoader loader) {
        if (pinStoreLookupFailed) return null;
        Object cur = cachedPinStore;
        if (cur != null) return cur;
        try {
            Class<?> storeCls = Class.forName("vfj", false, loader);
            Object companion = storeCls.getField("Companion").get(null);
            Object store = companion.getClass().getMethod("a").invoke(companion);
            if (store != null) {
                pinStoreLookupMethod = store.getClass().getMethod("c", String.class);
                cachedPinStore = store;
            }
            return store;
        } catch (Throwable ignored) {
            pinStoreLookupFailed = true;
            return null;
        }
    }

    private static boolean isRowPinned(Object item, String uid, Object pinStore) {
        if (item == null) return false;
        try {
            Field f = g74PinnedField;
            if (f == null) {
                f = item.getClass().getField("e");
                g74PinnedField = f;
            }
            if (f.getType() == boolean.class && f.getBoolean(item)) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Method m = g74PinnedMethod;
            if (m == null) {
                m = item.getClass().getMethod("r");
                g74PinnedMethod = m;
            }
            if (Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        if (pinStore != null && pinStoreLookupMethod != null && uid != null && !uid.isEmpty()) {
            try {
                return Boolean.TRUE.equals(pinStoreLookupMethod.invoke(pinStore, uid));
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return false;
    }

    private static long readRowTimestamp(Object conv) {
        if (conv == null) return 0L;
        try {
            Field f = convTimestampField;
            if (f != null && f.getDeclaringClass().isInstance(conv)) {
                return f.getLong(conv);
            }
            for (String candidate : new String[] { "lastMessageTime", "timestamp", "time", "g", "j", "k" }) {
                try {
                    Field field = conv.getClass().getField(candidate);
                    if (field.getType() == long.class) {
                        long v = field.getLong(conv);
                        if (v > 1_000_000_000_000L) {
                            convTimestampField = field;
                            return v;
                        }
                    }
                } catch (NoSuchFieldException ignored) { }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return 0L;
    }

    private static final class BarHandle {
        final FrameLayout rootView;
        final LinearLayout content;
        final LinearLayout row;
        final View divider;
        final LiquidGlassView glassBackdrop;
        final View listView;
        final int heightPx;
        final boolean overlayMode;
        int baseTopPadding;

        BarHandle(FrameLayout rootView, LinearLayout content, LinearLayout row, View divider,
                LiquidGlassView glassBackdrop, View listView, int heightPx, boolean overlayMode) {
            this.rootView = rootView;
            this.content = content;
            this.row = row;
            this.divider = divider;
            this.glassBackdrop = glassBackdrop;
            this.listView = listView;
            this.heightPx = heightPx;
            this.overlayMode = overlayMode;
        }
    }
}
