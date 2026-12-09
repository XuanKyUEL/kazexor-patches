// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v4.0 Futuristic Control Hub for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailSettingsDialog extends Dialog {

    private static final int ACCENT_RED = Color.parseColor("#EA4335");
    private static final int ACCENT_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_GOLD = Color.parseColor("#FBBC04");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private LinearLayout featureListContainer;
    private String searchQuery = "";
    private String activeFilter = "ALL";

    public GmailSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec gmailBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Gmail X0R",
                "Privacy-First Mail, Anti-Ad, Zero-AI & MicroG Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_RED,
                ACCENT_BLUE,
                ACCENT_GOLD,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 Adaptive UI Engine (5 Modes, 5 Rendering Profiles, 200+ Languages + RTL & Diagnostics)",
                        "20 non-root patches for Gmail: Hide Ads, Hide AI/Gemini, Hide Upsells, Remove Telemetry, Block Remote Images, Strip Link Trackers, External Link Guard, Account Visibility, Smart Compose Off, Mark-as-Read, Compact List, Square Avatars, Black AMOLED, MicroG-RE, Display Comfort & App Lock",
                        "GPL-3.0 credits: bearinmindcat/morphe-patches, Mlkem/Morphe & MorpheApp"
                }
        );
    }

    private boolean isViUi() {
        return GmailI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        GmailSettings.init(host);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, gmailBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            if (GmailSettings.isActive(GmailPatchFeature.PRIVACY_RECENTS_SHIELD)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
        }
        rootContainer = new LinearLayout(host);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        AuroraMotion.applySafeSystemBarInsets(rootContainer, 0, 0, 0, 680);
        setContentView(rootContainer);
        rebuildUi();
    }

    public void rebuildUi() {
        if (rootContainer == null) return;
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, gmailBrandSpec());
        AuroraComponents.registerSecureHost(host, GmailSettings.isActive(GmailPatchFeature.PRIVACY_RECENTS_SHIELD));
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(GmailSettings.getLanguage())) {
                GmailSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer,
                AuroraI18n.resolveForAurora(host, isViUi()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        body.setPadding(pad, dp(10), pad, dp(28));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        if (GmailLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }
        body.addView(buildMasterPauseCard());
        body.addView(buildQuickActionsRow());
        body.addView(buildSearchBar());

        chipStripHolder = new FrameLayout(host);
        refreshCategoryChips();
        body.addView(chipStripHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        featureListContainer = new LinearLayout(host);
        featureListContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(featureListContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFeatureList();

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, gmailBrandSpec(), auroraConfig, aurora,
                GmailSettings.getActiveFeatureCount(), GmailSettings.getAppliedCount(),
                isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(GmailI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng ứng dụng. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView exitBtn = AuroraComponents.makeButton(host, aurora,
                GmailI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    GmailLogger.clearSafeMode();
                    rebuildUi();
                    GmailRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        card.addView(exitBtn, lp);
        return card;
    }

    private View buildMasterPauseCard() {
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(host);
        title.setText(GmailI18n.t("Master Pause (Bypass non-security hooks)", "Tạm dừng toàn bộ (Giữ bảo mật)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(GmailI18n.t(
                "Temporarily restore stock Gmail behavior without losing toggles. App Lock & Recents Shield stay active.",
                "Tạm trả về hành vi Gmail gốc mà không mất cấu hình. Khóa ứng dụng & Khiên đa nhiệm vẫn hoạt động."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, GmailSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((btn, checked) -> {
            GmailSettings.setMasterPaused(checked);
            rebuildUi();
            GmailRuntime.refreshActiveWindow();
        });
        card.addView(sw);
        return card;
    }

    private View buildQuickActionsRow() {
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(8));

        addQuickAction(row, GmailI18n.t("Accounts", "Tài khoản"), v -> GmailAccountVisibility.showDialog(host));
        addQuickAction(row, GmailI18n.t("Display", "Hiển thị"), v -> showDisplayComfortDialog());
        addQuickAction(row, GmailI18n.t("Export JSON", "Xuất cấu hình"), v -> {
            if (host instanceof GmailSettingsActivity) {
                ((GmailSettingsActivity) host).launchSafExportJson();
                return;
            }
            String json = GmailSettings.exportJson();
            ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Gmail X0R Settings", json));
            }
            Toast.makeText(host,
                    GmailI18n.t("Copied non-sensitive settings JSON to clipboard",
                            "Đã sao chép cấu hình JSON (không chứa dữ liệu nhạy cảm)"),
                    Toast.LENGTH_SHORT).show();
        });
        if (host instanceof GmailSettingsActivity) {
            addQuickAction(row, GmailI18n.t("Import JSON", "Nhập cấu hình"),
                    v -> ((GmailSettingsActivity) host).launchSafImportJson());
        }
        addQuickAction(row, GmailI18n.t("Reset Defaults", "Đặt lại mặc định"), v -> {
            new AlertDialog.Builder(host)
                    .setTitle(GmailI18n.t("Reset Gmail X0R settings?", "Đặt lại cài đặt Gmail X0R?"))
                    .setMessage(GmailI18n.t(
                            "Restores all feature toggles to defaults. Your mail and accounts are untouched.",
                            "Khôi phục toàn bộ công tắc về mặc định. Email và tài khoản của bạn không bị ảnh hưởng."))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(GmailI18n.t("Reset", "Đặt lại"), (d, w) -> {
                        GmailSettings.resetDefaults();
                        rebuildUi();
                        GmailRuntime.refreshActiveWindow();
                    })
                    .show();
        });

        hsv.addView(row);
        return hsv;
    }

    private void addQuickAction(LinearLayout row, String label, View.OnClickListener click) {
        TextView btn = AuroraComponents.makeButton(host, aurora, label, 1, click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        row.addView(btn, lp);
    }

    private View buildSearchBar() {
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                GmailI18n.t("Search Gmail X0R patches...", "Tìm bản vá Gmail X0R..."),
                searchQuery,
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        searchQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                        renderFeatureList();
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        bar.setLayoutParams(lp);
        return bar;
    }

    private void refreshCategoryChips() {
        if (chipStripHolder == null) return;
        chipStripHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(host);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding(0, dp(2), 0, dp(10));

        addChip(strip, "ALL", GmailI18n.t("All", "Tất cả"));
        for (GmailPatchFeature.Section sec : GmailPatchFeature.Section.values()) {
            addChip(strip, sec.name(), GmailI18n.sectionTitle(sec));
        }
        hsv.addView(strip);
        chipStripHolder.addView(hsv);
    }

    private void addChip(LinearLayout strip, String key, String label) {
        boolean selected = key.equals(activeFilter);
        TextView chip = AuroraComponents.makeChip(host, aurora, label, selected, 0, v -> {
            activeFilter = key;
            refreshCategoryChips();
            renderFeatureList();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(8));
        strip.addView(chip, lp);
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        int shown = 0;
        for (GmailPatchFeature.Section section : GmailPatchFeature.Section.values()) {
            if (!"ALL".equals(activeFilter) && !section.name().equals(activeFilter)) {
                continue;
            }
            LinearLayout group = new LinearLayout(host);
            group.setOrientation(LinearLayout.VERTICAL);
            int groupMatches = 0;
            for (GmailPatchFeature f : GmailPatchFeature.values()) {
                if (f.section != section) continue;
                String title = GmailI18n.featureTitle(f);
                String desc = GmailI18n.featureDesc(f);
                if (!searchQuery.isEmpty()) {
                    String hay = (title + " " + desc + " " + f.id).toLowerCase(Locale.ROOT);
                    if (!hay.contains(searchQuery)) continue;
                }
                group.addView(buildFeatureCard(f));
                groupMatches++;
                shown++;
            }
            if (groupMatches > 0) {
                TextView header = new TextView(host);
                header.setText(GmailI18n.sectionTitle(section).toUpperCase(Locale.ROOT));
                header.setTextColor(aurora.accentInk);
                header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                header.setTypeface(Typeface.DEFAULT_BOLD);
                header.setPadding(dp(4), dp(8), dp(4), dp(6));
                featureListContainer.addView(header);
                featureListContainer.addView(group);
            }
        }
        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(GmailI18n.t("No matching patches found.", "Không tìm thấy bản vá phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(24), dp(16), dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureCard(GmailPatchFeature feature) {
        boolean applied = GmailSettings.getAppliedCount() == 0 || GmailSettings.isApplied(feature);
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        String badge = feature.live
                ? GmailI18n.t(" · Live", " · Tức thì")
                : GmailI18n.t(" · Restart", " · Khởi động lại");
        title.setText(GmailI18n.featureTitle(feature) + (applied ? badge : GmailI18n.t(" · Not Patched", " · Chưa vá")));
        title.setTextColor(applied ? aurora.textPrimary : aurora.textMuted);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(GmailI18n.featureDesc(feature));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(
                host, aurora, applied && GmailSettings.isFeatureEnabled(feature));
        sw.setEnabled(applied);
        sw.setAlpha(applied ? 1f : 0.45f);
        sw.setOnCheckedChangeListener((btn, checked) -> {
            GmailSettings.setFeatureEnabled(feature, checked);
            rebuildHeroDashboard();
            GmailRuntime.refreshActiveWindow();
        });
        card.addView(sw);
        return card;
    }

    private void showDisplayComfortDialog() {
        final String[] items = new String[]{
                GmailI18n.t("Keep Screen Awake", "Giữ màn hình luôn sáng") + (GmailSettings.isKeepAwakeEnabled() ? " [ON]" : " [OFF]"),
                GmailI18n.t("Preferred Max Refresh Rate (120Hz+)", "Ưu tiên tần số quét tối đa (120Hz+)") + (GmailSettings.isMaxRefreshEnabled() ? " [ON]" : " [OFF]"),
                GmailI18n.t("OLED Dimmer: Off (0%)", "Lọc sáng OLED: Tắt (0%)"),
                GmailI18n.t("OLED Dimmer: Soft (20%)", "Lọc sáng OLED: Nhẹ (20%)"),
                GmailI18n.t("OLED Dimmer: Night (38%)", "Lọc sáng OLED: Đêm (38%)"),
                GmailI18n.t("OLED Dimmer Tint: ", "Tông lọc sáng: ")
                        + (GmailSettings.isDimmerWarm()
                        ? GmailI18n.t("Warm Amber", "Vàng dịu mắt")
                        : GmailI18n.t("Pure Dark", "Đen trung tính")),
        };
        new AlertDialog.Builder(host)
                .setTitle(GmailI18n.t("Display Comfort & OLED Dimmer", "Hiển thị & Lọc sáng OLED"))
                .setItems(items, (d, which) -> {
                    switch (which) {
                        case 0:
                            GmailSettings.setKeepAwakeEnabled(!GmailSettings.isKeepAwakeEnabled());
                            break;
                        case 1:
                            GmailSettings.setMaxRefreshEnabled(!GmailSettings.isMaxRefreshEnabled());
                            break;
                        case 2:
                            GmailSettings.setDimmerLevel(0);
                            break;
                        case 3:
                            GmailSettings.setDimmerLevel(20);
                            break;
                        case 4:
                            GmailSettings.setDimmerLevel(38);
                            break;
                        case 5:
                            GmailSettings.setDimmerWarm(!GmailSettings.isDimmerWarm());
                            break;
                        default:
                            break;
                    }
                    GmailRuntime.refreshActiveWindow();
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }

    private LinearLayout makeCard(int borderAccent) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, borderAccent));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics()));
    }
}
