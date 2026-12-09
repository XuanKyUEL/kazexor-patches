package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Futuristic searchable native-script Universal Language & Region Center for Aurora X0R v4.0.
 *
 * <p>Part 15 compliant:
 * <ul>
 *   <li>Pinned 1-tap {@code Tiếng Việt} and {@code English} primary quick switches at the top
 *       (zero confirmation dialog, zero Apply/Save button, offline, strictly Patch Settings only).</li>
 *   <li>Expandable all-languages selector collapsed by default below primary controls & Follow System,
 *       auto-expanding instantly when searching or tapping a filter chip.</li>
 *   <li>Ranked instant offline search supporting native scripts, English/Vietnamese names,
 *       countries/territories, ISO/BCP-47 codes, aliases, diacritic-free Vietnamese ({@code đ/Đ}),
 *       and conservative typo tolerance across 200+ distinct verified languages + regional variants.</li>
 * </ul>
 */
public final class AuroraLanguagePickerDialog {
    private static final int PAGE_SIZE = 80;
    private static final int FILTER_VERIFIED = 0;
    private static final int FILTER_REGIONAL = 1;
    private static final int FILTER_RTL = 2;
    private static final int FILTER_FAVORITES = 3;
    private static final int FILTER_RECENT = 4;
    private static final int FILTER_ALL_GLOBAL = 5;

    private AuroraLanguagePickerDialog() { }

    public interface OnLanguageSelected {
        void onSelected(String languageMode);
    }

    public static Dialog show(Activity activity, AuroraTokens.BrandSpec brand,
            String currentMode, OnLanguageSelected listener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;

        AuroraLanguagePackManager.init(activity);
        final String initialMode = AuroraI18n.normalizeMode(
            currentMode != null ? currentMode : AuroraConfig.getLanguageMode(activity));
        final String uiLang = AuroraI18n.resolveEffective(initialMode);
        final boolean viUi = AuroraI18n.LANG_VI.equalsIgnoreCase(uiLang);
        AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, uiLang);
        dialog.setContentView(host);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(root, uiLang);
        AuroraMotion.applySafeSystemBarInsets(root, 16, 12, 12, 680);

        // --- Header ---
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 10));

        AuroraGraphics.IconMedallionView globe = new AuroraGraphics.IconMedallionView(
            activity, AuroraGraphics.Icon.GLOBE, p.accent, p);
        int gSz = AuroraMotion.dp(activity, 38);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(gSz, gSz);
        glp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(globe, glp);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_TITLE));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(p.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        titleCol.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_SUBTITLE,
            AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT)
            + " • " + AuroraI18n.bidiIsolate("+" + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT + " variants"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setTextColor(p.textSecondary);
        sub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        sub.setMaxLines(2);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(sub);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = AuroraComponents.makeIconButton(
            activity, p, AuroraGraphics.Icon.CLOSE, p.textPrimary,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), v -> dialog.dismiss());
        header.addView(closeBtn);
        root.addView(header);

        final OnLanguageSelected commitSelection = chosen -> {
            String norm = AuroraI18n.normalizeMode(chosen);
            AuroraConfig.setLanguageMode(activity, norm);
            AuroraI18n.syncActiveLanguageMode(norm);
            String targetLang = AuroraI18n.resolveEffective(norm);
            String label = AuroraI18n.displayLabel(norm);
            try {
                Toast.makeText(activity,
                    AuroraI18n.sf(targetLang, AuroraGlobalStrings.K_LANG_APPLIED_TOAST, label),
                    Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) { }
            dialog.dismiss();
            if (listener != null) listener.onSelected(norm);
        };

        // --- Pinned Primary 1-Tap Quick Switch: Tiếng Việt & English (Part 15.4) ---
        LinearLayout pinnedRow = new LinearLayout(activity);
        pinnedRow.setOrientation(LinearLayout.HORIZONTAL);
        pinnedRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.bottomMargin = AuroraMotion.dp(activity, 8);

        boolean viSelected = AuroraI18n.LANG_VI.equalsIgnoreCase(initialMode);
        boolean enSelected = AuroraI18n.LANG_EN.equalsIgnoreCase(initialMode);
        View viCard = buildQuickPrimaryCard(activity, p, "Tiếng Việt", "Vietnamese • VI",
            viSelected, v -> commitSelection.onSelected(AuroraI18n.LANG_VI));
        View enCard = buildQuickPrimaryCard(activity, p, "English", "Tiếng Anh • EN",
            enSelected, v -> commitSelection.onSelected(AuroraI18n.LANG_EN));

        LinearLayout.LayoutParams qLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        qLp1.setMarginEnd(AuroraMotion.dp(activity, 8));
        pinnedRow.addView(viCard, qLp1);
        pinnedRow.addView(enCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(pinnedRow, prLp);

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, AuroraMotion.dp(activity, 4), 0, AuroraMotion.dp(activity, 20));

        final Runnable[] renderList = new Runnable[1];
        final String[] queryHolder = { "" };
        final int[] filterHolder = { FILTER_VERIFIED };
        final int[] limitHolder = { PAGE_SIZE };
        // Part 15.5: Full language list starts COLLAPSED by default below Vietnamese & English quick switches!
        final boolean[] expandedHolder = { false };

        // --- Live Offline Search Bar (Part 15.6) ---
        LinearLayout searchBar = AuroraComponents.makeSearchBar(
            activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_SEARCH_HINT),
            "",
            new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    queryHolder[0] = s != null ? s.toString() : "";
                    if (!queryHolder[0].trim().isEmpty()) {
                        expandedHolder[0] = true;
                    }
                    limitHolder[0] = PAGE_SIZE;
                    if (renderList[0] != null) renderList[0].run();
                }
                @Override public void afterTextChanged(Editable s) { }
            });
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(searchBar, sblp);

        // --- Filter Chips Bar ---
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams cslp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cslp.bottomMargin = AuroraMotion.dp(activity, 8);
        root.addView(chipScroll, cslp);

        final String[] filterLabels = new String[] {
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_ACTIVE) + " (" + AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + ")",
            "Regional (" + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT + ")",
            "RTL",
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_FILTER_FAVORITES),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_FILTER_RECENT),
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_ALL) + " (" + AuroraLocaleRegistry.TOTAL_DISCOVERED_LOCALES + " CLDR)",
        };

        final TextView[] filterChips = new TextView[filterLabels.length];
        final Runnable updateChipStates = () -> {
            for (int i = 0; i < filterChips.length; i++) {
                TextView chip = filterChips[i];
                if (chip == null) continue;
                boolean active = filterHolder[0] == i;
                chip.setSelected(active);
                chip.setTextColor(active ? AuroraTokens.pickOnAccent(p.chipSelectedBg) : p.textSecondary);
                chip.setBackground(AuroraGraphics.makePill(activity, p, active, true, 0));
            }
        };
        for (int i = 0; i < filterLabels.length; i++) {
            final int idx = i;
            boolean active = filterHolder[0] == idx;
            TextView chip = AuroraComponents.makeChip(activity, p, filterLabels[i], active, 0, v -> {
                filterHolder[0] = idx;
                expandedHolder[0] = true;
                limitHolder[0] = PAGE_SIZE;
                updateChipStates.run();
                if (renderList[0] != null) renderList[0].run();
            });
            filterChips[i] = chip;
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd(AuroraMotion.dp(activity, 6));
            chipRow.addView(chip, clp);
        }

        final TextView liveCountBanner = new TextView(activity);
        liveCountBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        liveCountBanner.setTextColor(p.textSecondary);
        liveCountBanner.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        liveCountBanner.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams lclp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lclp.bottomMargin = AuroraMotion.dp(activity, 4);
        root.addView(liveCountBanner, lclp);

        renderList[0] = () -> {
            listContainer.removeAllViews();
            String rawQ = queryHolder[0];
            String q = AuroraI18n.foldForSearch(rawQ);
            int gap = AuroraMotion.dp(activity, 8);
            String sysCode = AuroraI18n.resolveSystemLanguage();
            AuroraGlobalStrings.LocaleInfo sysInfo = AuroraGlobalStrings.findLocale(sysCode);
            Set<String> favs = AuroraConfig.getFavoriteLanguages(activity);
            List<String> recents = AuroraConfig.getRecentLanguages(activity);

            // 1. Follow System Card
            boolean showAuto = (filterHolder[0] == FILTER_VERIFIED || filterHolder[0] == FILTER_ALL_GLOBAL)
                && (q.isEmpty()
                    || AuroraI18n.foldForSearch(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM)).contains(q)
                    || "auto".contains(q) || "system".contains(q));
            if (showAuto) {
                boolean isAutoSel = AuroraI18n.LANG_AUTO.equals(initialMode);
                View autoRow = buildLocaleRow(
                    activity, p, uiLang,
                    AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM),
                    AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_FOLLOW_SYSTEM_DESC,
                        AuroraI18n.bidiIsolate(sysInfo.nativeName) + " " + AuroraI18n.bidiIsolate("(" + sysInfo.code + ")")),
                    "AUTO", "100%", sysInfo.rtl, isAutoSel, false, null,
                    v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(autoRow, lp);
            }

            // 2. Expandable All Languages Accordion Toggle Bar (Part 15.5 — collapsed by default)
            if (q.isEmpty()) {
                boolean isExp = expandedHolder[0];
                String expandLabel = isExp
                    ? AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_COLLAPSE_ALL) + "  ▲"
                    : AuroraI18n.sf(uiLang, AuroraGlobalStrings.K_LANG_BROWSE_ALL,
                        AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT,
                        AuroraGlobalStrings.REGIONAL_VARIANT_COUNT) + "  ▼";
                TextView expandBtn = AuroraComponents.makeButton(activity, p, expandLabel, isExp ? 0 : 1, v -> {
                    expandedHolder[0] = !expandedHolder[0];
                    renderList[0].run();
                });
                LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                elp.bottomMargin = gap;
                listContainer.addView(expandBtn, elp);

                if (!isExp) {
                    // When collapsed, optionally show up to 3 recently used languages for convenience
                    int shownRec = 0;
                    for (String rc : recents) {
                        if (shownRec >= 3) break;
                        if (AuroraI18n.LANG_VI.equalsIgnoreCase(rc) || AuroraI18n.LANG_EN.equalsIgnoreCase(rc)) continue;
                        AuroraGlobalStrings.LocaleInfo ri = AuroraGlobalStrings.findLocale(rc);
                        if (ri == null || !ri.code.equalsIgnoreCase(rc)) continue;
                        String subTxt = (viUi && !ri.vietnameseName.isEmpty() ? ri.vietnameseName + " • " : "")
                            + ri.englishName + " • " + ri.region;
                        View row = buildLocaleRow(
                            activity, p, uiLang, ri.nativeName, subTxt,
                            ri.code.toUpperCase(Locale.ROOT), "100%", ri.rtl,
                            ri.code.equalsIgnoreCase(initialMode), favs.contains(ri.code),
                            v -> AuroraConfig.toggleFavoriteLanguage(activity, ri.code),
                            v -> commitSelection.onSelected(ri.code));
                        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        rlp.bottomMargin = gap;
                        listContainer.addView(row, rlp);
                        shownRec++;
                    }
                    liveCountBanner.setText(AuroraI18n.bidiIsolate(
                        AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + " languages • "
                            + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT + " variants • 100% offline"));
                    return;
                }
            }

            // 3. Expanded / Searching list: use ranked offline search across all bundled locales
            int filter = filterHolder[0];
            if (filter != FILTER_ALL_GLOBAL) {
                List<AuroraGlobalStrings.LocaleInfo> candidates = AuroraI18n.searchSupportedLocales(rawQ);
                List<AuroraGlobalStrings.LocaleInfo> filtered = new ArrayList<>();
                for (AuroraGlobalStrings.LocaleInfo info : candidates) {
                    if (filter == FILTER_REGIONAL && !info.isVariant) continue;
                    if (filter == FILTER_RTL && !info.rtl) continue;
                    if (filter == FILTER_FAVORITES && !favs.contains(info.code)) continue;
                    if (filter == FILTER_RECENT && !recents.contains(info.code)) continue;
                    filtered.add(info);
                }

                int totalMatched = filtered.size();
                int toRender = Math.min(totalMatched, limitHolder[0]);
                liveCountBanner.setText(AuroraI18n.bidiIsolate(toRender + " / " + totalMatched)
                    + " • " + filterLabels[filter]);

                for (int i = 0; i < toRender; i++) {
                    final AuroraGlobalStrings.LocaleInfo info = filtered.get(i);
                    boolean selected = info.code.equalsIgnoreCase(initialMode);
                    boolean isFav = favs.contains(info.code);
                    StringBuilder subSb = new StringBuilder();
                    if (viUi && info.vietnameseName != null && !info.vietnameseName.isEmpty()
                            && !info.vietnameseName.equalsIgnoreCase(info.nativeName)) {
                        subSb.append(info.vietnameseName).append(" • ");
                    }
                    subSb.append(info.englishName).append(" • ").append(info.region);
                    if (info.isVariant) subSb.append(" • Variant");

                    View row = buildLocaleRow(
                        activity, p, uiLang,
                        info.nativeName,
                        subSb.toString(),
                        info.code.toUpperCase(Locale.ROOT),
                        "100%",
                        info.rtl,
                        selected,
                        isFav,
                        v -> {
                            AuroraConfig.toggleFavoriteLanguage(activity, info.code);
                            if (filterHolder[0] == FILTER_FAVORITES) renderList[0].run();
                        },
                        v -> commitSelection.onSelected(info.code));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.bottomMargin = gap;
                    listContainer.addView(row, lp);
                }

                if (totalMatched > toRender) {
                    int remaining = totalMatched - toRender;
                    TextView moreBtn = AuroraComponents.makeButton(activity, p,
                        AuroraI18n.bidiIsolate("+" + Math.min(PAGE_SIZE, remaining) + " / " + remaining), 0,
                        v -> {
                            limitHolder[0] += PAGE_SIZE;
                            renderList[0].run();
                        });
                    listContainer.addView(moreBtn);
                }
                if (totalMatched == 0 && !showAuto) {
                    addEmptyState(activity, p, uiLang, listContainer);
                }
                return;
            }

            // 4. Full CLDR Catalog view (657+ global locales with parent inheritance)
            List<AuroraLocaleRegistry.GlobalLocaleEntry> matched = new ArrayList<>();
            for (AuroraLocaleRegistry.GlobalLocaleEntry entry : AuroraLocaleRegistry.allLocales()) {
                if (!q.isEmpty()) {
                    String hay = AuroraI18n.foldForSearch(
                        entry.nativeName + " " + entry.englishName + " " + entry.bcp47
                            + " " + entry.regionName + " " + entry.script + " " + entry.scriptName);
                    if (!hay.contains(q)) continue;
                }
                matched.add(entry);
            }
            int totalMatched = matched.size();
            int toRender = Math.min(totalMatched, limitHolder[0]);
            liveCountBanner.setText(AuroraI18n.bidiIsolate(toRender + " / " + totalMatched)
                + " • " + filterLabels[filter]);
            for (int i = 0; i < toRender; i++) {
                final AuroraLocaleRegistry.GlobalLocaleEntry entry = matched.get(i);
                final boolean selectable = "VERIFIED".equals(entry.status)
                    || "PARTIALLY_SUPPORTED".equals(entry.status)
                    || AuroraGlobalStrings.canonicalize(entry.parentLocale) != null;
                boolean selected = entry.bcp47.equalsIgnoreCase(initialMode);
                boolean isFav = favs.contains(entry.bcp47);
                String subtitle = entry.englishName + " • " + entry.regionName
                    + (entry.scriptName.isEmpty() ? "" : " • " + entry.scriptName);
                String statusBadge = entry.completenessPct > 0
                    ? entry.completenessPct + "%"
                    : ("PARTIALLY_SUPPORTED".equals(entry.status) ? "INHERITED" : "PENDING");

                View row = buildLocaleRow(
                    activity, p, uiLang,
                    entry.nativeName,
                    subtitle,
                    entry.bcp47.toUpperCase(Locale.ROOT),
                    statusBadge,
                    entry.rtl,
                    selected,
                    isFav,
                    v -> AuroraConfig.toggleFavoriteLanguage(activity, entry.bcp47),
                    v -> {
                        if (selectable) {
                            commitSelection.onSelected(entry.bcp47);
                        } else {
                            Toast.makeText(activity,
                                entry.englishName + " (" + entry.bcp47 + "): " + entry.status,
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = gap;
                listContainer.addView(row, lp);
            }
            if (totalMatched > toRender) {
                int remaining = totalMatched - toRender;
                TextView moreBtn = AuroraComponents.makeButton(activity, p,
                    AuroraI18n.bidiIsolate("+" + Math.min(PAGE_SIZE, remaining) + " / " + remaining), 0,
                    v -> {
                        limitHolder[0] += PAGE_SIZE;
                        renderList[0].run();
                    });
                listContainer.addView(moreBtn);
            }
            if (totalMatched == 0 && !showAuto) {
                addEmptyState(activity, p, uiLang, listContainer);
            }
        };

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(listContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // --- Bottom Bar: Report Translation Issue + Restore System + Close ---
        boolean stackedFooter = activity.getResources().getConfiguration().fontScale >= 1.5f;
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(stackedFooter ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        footer.setPadding(0, AuroraMotion.dp(activity, 10), 0, AuroraMotion.dp(activity, 6));

        TextView reportBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CAT_TRANSLATION), 0,
            v -> {
                dialog.dismiss();
                AuroraSupportCenterDialog.show(activity, brand, 0, 0, uiLang,
                    "Locale=" + uiLang + ", System=" + AuroraI18n.resolveSystemLanguage(), null);
            });
        LinearLayout.LayoutParams repLp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (stackedFooter) repLp.bottomMargin = AuroraMotion.dp(activity, 6);
        else repLp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(reportBtn, repLp);

        TextView resetBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_RESET_SYSTEM), 1,
            v -> commitSelection.onSelected(AuroraI18n.LANG_AUTO));
        LinearLayout.LayoutParams rlp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (stackedFooter) rlp.bottomMargin = AuroraMotion.dp(activity, 6);
        else rlp.setMarginEnd(AuroraMotion.dp(activity, 6));
        footer.addView(resetBtn, rlp);

        TextView closeFooterBtn = AuroraComponents.makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> dialog.dismiss());
        LinearLayout.LayoutParams cflp = stackedFooter
            ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f);
        footer.addView(closeFooterBtn, cflp);
        root.addView(footer);

        renderList[0].run();
        host.addView(root, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        return dialog;
    }

    private static void addEmptyState(Activity activity, AuroraTokens.AuroraPalette p,
            String uiLang, LinearLayout listContainer) {
        TextView empty = new TextView(activity);
        empty.setText(AuroraI18n.s(uiLang, AuroraGlobalStrings.K_LANG_NO_RESULTS));
        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        empty.setTextColor(p.textSecondary);
        empty.setGravity(Gravity.CENTER);
        empty.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        empty.setPadding(0, AuroraMotion.dp(activity, 32), 0, AuroraMotion.dp(activity, 32));
        listContainer.addView(empty);
    }

    private static View buildQuickPrimaryCard(Activity activity, AuroraTokens.AuroraPalette p,
            String titleText, String subtitleText, boolean selected, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(AuroraMotion.dp(activity, 56));
        int hPad = AuroraMotion.dp(activity, 12);
        int vPad = AuroraMotion.dp(activity, 10);
        card.setPaddingRelative(hPad, vPad, hPad, vPad);
        card.setBackground(AuroraGraphics.makeGlassCard(
            activity, p, selected, true, selected ? p.accent : 0));
        card.setSelected(selected);
        card.setClickable(true);
        card.setFocusable(true);
        AuroraComponents.setButtonRole(card);

        TextView title = new TextView(activity);
        title.setText((selected ? "✓ " : "") + titleText);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(selected ? p.accentInk : p.textPrimary);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(subtitleText);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        sub.setTextColor(p.textSecondary);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(sub);

        AuroraMotion.attachSpringPress(card, p);
        card.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return card;
    }

    private static View buildLocaleRow(Activity activity, AuroraTokens.AuroraPalette p,
            String uiLang,
            String primaryLabel, String secondaryLabel, String codeBadge, String statusBadge,
            boolean isRtl, boolean selected, boolean isFavorite,
            View.OnClickListener onFavClick, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AuroraMotion.dp(activity, 56));
        int hPad = AuroraMotion.dp(activity, 14);
        int vPad = AuroraMotion.dp(activity, 10);
        row.setPaddingRelative(hPad, vPad, hPad, vPad);
        row.setBackground(AuroraGraphics.makeGlassCard(
            activity, p, selected, true, selected ? p.accent : 0));
        row.setSelected(selected);
        row.setClickable(true);
        row.setFocusable(true);
        AuroraComponents.setButtonRole(row);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView primary = new TextView(activity);
        primary.setText(primaryLabel);
        primary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        primary.setTypeface(Typeface.DEFAULT_BOLD);
        primary.setTextColor(selected ? p.accentInk : p.textPrimary);
        primary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        primary.setMaxLines(2);
        primary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(primary);

        TextView secondary = new TextView(activity);
        secondary.setText(secondaryLabel);
        secondary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        secondary.setTextColor(p.textSecondary);
        secondary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        secondary.setMaxLines(2);
        secondary.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(secondary);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginEnd(AuroraMotion.dp(activity, 8));
        row.addView(textCol, tlp);

        if (isRtl) {
            TextView rtlBadge = makeSmallBadge(activity, p, "RTL", p.warning);
            LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rblp.setMarginEnd(AuroraMotion.dp(activity, 4));
            row.addView(rtlBadge, rblp);
        }

        if (statusBadge != null && !statusBadge.isEmpty()) {
            int stColor = "PENDING".equals(statusBadge) ? p.textSecondary : p.success;
            TextView stPill = makeSmallBadge(activity, p, statusBadge, stColor);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.setMarginEnd(AuroraMotion.dp(activity, 4));
            row.addView(stPill, slp);
        }

        TextView codePill = makeSmallBadge(activity, p, codeBadge, selected ? p.accent : p.info);
        row.addView(codePill);

        if (onFavClick != null) {
            final boolean[] favState = { isFavorite };
            final int starInk = AuroraTokens.ensureReadableInk(p.warning, p.cardBase, 4.6);
            TextView star = new TextView(activity);
            star.setText(isFavorite ? "★" : "☆");
            star.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            star.setGravity(Gravity.CENTER);
            star.setTextColor(isFavorite ? starInk : p.textSecondary);
            int sz48 = AuroraMotion.dp(activity, 48);
            star.setMinimumWidth(sz48);
            star.setMinimumHeight(sz48);
            star.setClickable(true);
            star.setFocusable(true);
            star.setSelected(isFavorite);
            star.setBackground(AuroraGraphics.makePill(activity, p, false, true, 0));
            AuroraComponents.setButtonRole(star);
            star.setContentDescription(AuroraI18n.s(uiLang,
                isFavorite ? AuroraGlobalStrings.K_REMOVE_FAVORITE : AuroraGlobalStrings.K_ADD_FAVORITE)
                + ": " + primaryLabel);
            star.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                favState[0] = !favState[0];
                star.setText(favState[0] ? "★" : "☆");
                star.setTextColor(favState[0] ? starInk : p.textSecondary);
                star.setSelected(favState[0]);
                star.setContentDescription(AuroraI18n.s(uiLang,
                    favState[0] ? AuroraGlobalStrings.K_REMOVE_FAVORITE : AuroraGlobalStrings.K_ADD_FAVORITE)
                    + ": " + primaryLabel);
                onFavClick.onClick(v);
            });
            LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(sz48, sz48);
            starLp.setMarginStart(AuroraMotion.dp(activity, 4));
            row.addView(star, starLp);
        }

        if (selected) {
            TextView check = new TextView(activity);
            check.setText("✓");
            check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            check.setTypeface(Typeface.DEFAULT_BOLD);
            check.setTextColor(p.accentInk);
            check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams ckLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ckLp.setMarginStart(AuroraMotion.dp(activity, 6));
            row.addView(check, ckLp);
        }

        AuroraMotion.attachSpringPress(row, p);
        row.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return row;
    }

    private static TextView makeSmallBadge(Activity activity, AuroraTokens.AuroraPalette p,
            String text, int tint) {
        TextView badge = new TextView(activity);
        badge.setText(text);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        int badgeBgColor = AuroraTokens.blend(p.cardBase, tint, p.dark ? 0.16f : 0.10f);
        badge.setTextColor(AuroraTokens.ensureReadableInk(tint, badgeBgColor, 4.6));
        badge.setPadding(AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3),
            AuroraMotion.dp(activity, 7), AuroraMotion.dp(activity, 3));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(AuroraTokens.withAlpha(tint, p.dark ? 42 : 26));
        gd.setCornerRadius(AuroraMotion.dp(activity, 8));
        badge.setBackground(gd);
        return badge;
    }
}
