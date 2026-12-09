// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailSettingsDialog.java
// Java / Android API 26+ / Aurora X0R Control Hub for Gmail X0R (Global Localization + RTL + Support Center)

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class GmailSettingsDialog extends Dialog {

    private static final int ACCENT_GMAIL_RED = Color.parseColor("#EA4335");
    private static final int ACCENT_GMAIL_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_GMAIL_AMBER = Color.parseColor("#FBBC05");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private String searchQuery = "";
    private String activeFilter = "ALL";

    public GmailSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec gmailBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Gmail X0R",
                "Zero-Ad, Privacy, Anti-AI Clutter & MicroG-RE Control Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_GMAIL_RED,
                ACCENT_GMAIL_BLUE,
                ACCENT_GMAIL_AMBER,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R Adaptive Design System (5-Mode Theme Studio, Follow System, Offline Global Localization, RTL & Support Center)",
                        "19 verified non-root patches for Gmail (com.google.android.gm): Ad/Upsell/AI/Telemetry removal, Remote Image & Link Tracker protection, Account Switcher Visibility, Hide Meet & Chat tabs, Mark as Read notification action, Pure Black & Extra Compact UI, MicroG-RE side-by-side sync/push, Biometric App Lock & External Link Guard",
                        "Strict Security Policy: Play Protect / integrity certification checks remain completely untouched (zero bypasses)",
                        "GPL-3.0 credits: bearinmindcat/morphe-patches (Ungoogled Gmail), Mlkem/Morphe (Account Switcher Visibility) & K4Z3X0R/kazexor-patches"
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
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, gmailBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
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
        Window w = getWindow();
        if (w != null) AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(GmailSettings.getLanguage())) {
                GmailSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, GmailI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(10), dp(14), dp(28));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        if (GmailLogger.isSafeModeActive()) body.addView(buildSafeModeBanner());
        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(GmailI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
        body.addView(buildQuickStudiosGrid());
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
                "CrashGuard Safe Mode is active after repeated crashes. All live hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần lỗi. Toàn bộ hook đã tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora, GmailI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
            GmailLogger.clearSafeMode();
            rebuildUi();
        });
        card.addView(btn);
        return card;
    }

    private View buildMasterPauseCard() {
        String activeLang = AuroraI18n.resolveForAurora(host, isViUi());
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(host);
        title.setText(AuroraI18n.s(activeLang, app.zaxor.aurora.AuroraGlobalStrings.K_SUPPORT_SAFE_RECOVERY));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.START);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(AuroraI18n.s(activeLang, app.zaxor.aurora.AuroraGlobalStrings.K_SUPPORT_SAFE_RECOVERY_DESC));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setGravity(Gravity.START);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(desc);

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.setMarginEnd(dp(12));
        card.addView(texts, textLp);
        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, GmailSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((b, checked) -> {
            GmailSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            GmailRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        String[][] items = {
                {"accounts", GmailI18n.t("Hidden Accounts", "Ẩn/hiện tài khoản"), GmailAccountVisibility.getHiddenCount(host) + " " + GmailI18n.t("hidden", "đang ẩn")},
                {"profiles", GmailI18n.t("Quick Profiles", "Hồ sơ nhanh"), GmailI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"applock", GmailI18n.t("App Lock Grace", "Thời gian khóa app"), GmailSettings.getLockGraceSeconds() + "s"},
                {"display", GmailI18n.t("OLED & 120Hz+", "OLED & 120Hz+"), GmailSettings.getDimmerLevel() + "% " + GmailI18n.t("dimmer", "lọc sáng")},
                {"diag", GmailI18n.t("Diagnostics", "Chẩn đoán"), GmailI18n.t("Redacted logs", "Log ẩn danh")},
                {"backup", GmailI18n.t("JSON Backup", "Sao lưu JSON"), GmailI18n.t("Export / Import", "Xuất / Nhập")},
                {"about", GmailI18n.t("About & GPL", "Thông tin & GPL"), "v" + BuildConfig.BUNDLE_VERSION}
        };

        for (int r = 0; r < items.length; r += 2) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (r + c) < items.length; c++) {
                final String id = items[r + c][0];
                LinearLayout tile = new LinearLayout(host);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(12), dp(10), dp(12), dp(10));
                tile.setBackground(AuroraGraphics.makeGlassCard(host, aurora, true, true, 0));

                TextView t = new TextView(host);
                t.setText(items[r + c][1]);
                t.setTextColor(aurora.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                tile.addView(t);

                TextView s = new TextView(host);
                s.setText(items[r + c][2]);
                s.setTextColor(aurora.textSecondary);
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                tile.addView(s);

                tile.setOnClickListener(v -> openQuickStudio(id));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                boolean isSingleOddRow = (c == 0 && (r + 1) >= items.length);
                lp.setMarginStart(c == 0 ? 0 : dp(4));
                lp.setMarginEnd((c == 0 && !isSingleOddRow) ? dp(4) : 0);
                lp.bottomMargin = dp(8);
                t.setGravity(Gravity.START);
                t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                s.setGravity(Gravity.START);
                s.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                row.addView(tile, lp);
            }
            grid.addView(row);
        }
        return grid;
    }

    private void openQuickStudio(String id) {
        if ("accounts".equals(id)) {
            GmailAccountVisibility.showDialog(host);
        } else if ("profiles".equals(id)) {
            showProfilesDialog();
        } else if ("applock".equals(id)) {
            showAppLockGraceDialog();
        } else if ("display".equals(id)) {
            showDisplayDialog();
        } else if ("diag".equals(id)) {
            String dump = GmailLogger.dumpDiagnostics();
            new AlertDialog.Builder(host)
                    .setTitle(GmailI18n.t("Gmail X0R Diagnostics", "Chẩn đoán Gmail X0R"))
                    .setMessage(dump)
                    .setPositiveButton(GmailI18n.t("Copy", "Sao chép"), (d, w) -> {
                        GmailRuntime.copySensitiveToClipboard(host, "Gmail X0R Diagnostics", dump);
                        Toast.makeText(host, GmailI18n.t("Copied redacted diagnostics", "Đã chép nhật ký đã lọc"), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(GmailI18n.t("Close", "Đóng"), null)
                    .show();
        } else if ("backup".equals(id)) {
            showBackupDialog();
        } else if ("about".equals(id)) {
            AuroraAboutDialog.show(host, gmailBrandSpec(),
                    GmailSettings.getActiveFeatureCount(), GmailSettings.getAppliedCount(), isViUi());
        }
    }

    private void showAppLockGraceDialog() {
        final int[] presets = {0, 30, 60, 180, 300};
        String[] labels = {
                GmailI18n.t("Immediately (0s)", "Khóa ngay lập tức (0 giây)"),
                GmailI18n.t("30 seconds", "30 giây"),
                GmailI18n.t("1 minute (Recommended)", "1 phút (Khuyên dùng)"),
                GmailI18n.t("3 minutes", "3 phút"),
                GmailI18n.t("5 minutes", "5 phút")
        };
        new AlertDialog.Builder(host)
                .setTitle(GmailI18n.t("App Lock Grace Period", "Thời gian chờ khóa ứng dụng"))
                .setItems(labels, (d, which) -> {
                    GmailSettings.setLockGraceSeconds(presets[which]);
                    rebuildUi();
                })
                .setNegativeButton(GmailI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private void showProfilesDialog() {
        GmailSettings.QuickProfile[] vals = GmailSettings.QuickProfile.values();
        String[] labels = new String[vals.length + (GmailSettings.canUndoProfile() ? 1 : 0)];
        for (int i = 0; i < vals.length; i++) {
            labels[i] = GmailI18n.t(vals[i].en, vals[i].vi);
        }
        if (GmailSettings.canUndoProfile()) {
            labels[vals.length] = GmailI18n.t("Undo Last Profile", "Hoàn tác hồ sơ vừa chọn");
        }
        new AlertDialog.Builder(host)
                .setTitle(GmailI18n.t("Quick Profiles", "Hồ sơ nhanh"))
                .setItems(labels, (d, which) -> {
                    if (which < vals.length) {
                        GmailSettings.applyProfile(vals[which]);
                    } else {
                        GmailSettings.undoLastProfile();
                    }
                    GmailRuntime.refreshActiveWindow();
                    rebuildUi();
                })
                .setNegativeButton(GmailI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private void showDisplayDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));

        final TextView pctLbl = new TextView(host);
        pctLbl.setText(GmailI18n.t("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + GmailSettings.getDimmerLevel() + "%");
        box.addView(pctLbl);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(GmailSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int p, boolean u) {
                pctLbl.setText(GmailI18n.t("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + p + "%");
                if (u) {
                    GmailSettings.setDimmerLevel(p);
                    GmailRuntime.refreshActiveWindow();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);

        CheckBox warm = new CheckBox(host);
        warm.setText(GmailI18n.t("Warm amber tint", "Tông hổ phách dịu mắt"));
        warm.setChecked(GmailSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setDimmerWarm(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(warm);

        CheckBox awake = new CheckBox(host);
        awake.setText(GmailI18n.t("Keep screen awake", "Giữ màn hình luôn sáng"));
        awake.setChecked(GmailSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setKeepAwakeEnabled(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(awake);

        CheckBox rr = new CheckBox(host);
        rr.setText(GmailI18n.t("Prefer max refresh rate (120Hz+)", "Ưu tiên tần số quét tối đa (120Hz+)"));
        rr.setChecked(GmailSettings.isMaxRefreshEnabled());
        rr.setOnCheckedChangeListener((b, c) -> {
            GmailSettings.setMaxRefreshEnabled(c);
            GmailRuntime.refreshActiveWindow();
        });
        box.addView(rr);

        new AlertDialog.Builder(host)
                .setTitle(GmailI18n.t("Display Comfort & Refresh Rate", "Dịu mắt OLED & Tần số quét"))
                .setView(box)
                .setPositiveButton(GmailI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private void showBackupDialog() {
        String[] opts = {
                GmailI18n.t("Copy JSON to clipboard", "Chép JSON vào bộ nhớ tạm"),
                GmailI18n.t("Export JSON to file (SAF)", "Xuất tệp JSON (SAF)"),
                GmailI18n.t("Import JSON from file (SAF)", "Nhập tệp JSON (SAF)")
        };
        new AlertDialog.Builder(host)
                .setTitle(GmailI18n.t("JSON Backup & Restore", "Sao lưu & Khôi phục JSON"))
                .setItems(opts, (d, which) -> {
                    if (which == 0) {
                        GmailRuntime.copySensitiveToClipboard(host, "Gmail X0R Backup", GmailSettings.exportJson());
                        Toast.makeText(host, GmailI18n.t("Copied JSON backup", "Đã chép bản sao lưu JSON"), Toast.LENGTH_SHORT).show();
                    } else if (which == 1 && host instanceof GmailSettingsActivity) {
                        ((GmailSettingsActivity) host).launchSafExportJson();
                    } else if (which == 2 && host instanceof GmailSettingsActivity) {
                        ((GmailSettingsActivity) host).launchSafImportJson();
                    }
                })
                .setNegativeButton(GmailI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private View buildSearchBar() {
        String activeLang = AuroraI18n.resolveForAurora(host, isViUi());
        EditText et = new EditText(host);
        int applied = GmailSettings.getAppliedCount();
        int count = applied > 0 ? applied : GmailPatchFeature.values().length;
        et.setHint(AuroraI18n.s(activeLang, app.zaxor.aurora.AuroraGlobalStrings.K_SEARCH)
                + " (\u2066" + count + "\u2069)...");
        et.setText(searchQuery);
        et.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        et.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        et.setTextColor(aurora.textPrimary);
        et.setHintTextColor(aurora.textSecondary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        et.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                searchQuery = s == null ? "" : s.toString();
                renderFeatureList();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(8);
        et.setLayoutParams(lp);
        return et;
    }

    private void refreshCategoryChips() {
        if (chipStripHolder == null) return;
        chipStripHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String activeLang = AuroraI18n.resolveForAurora(host, isViUi());
        String[][] cats = {
                {"ALL", AuroraI18n.s(activeLang, app.zaxor.aurora.AuroraGlobalStrings.K_ALL)},
                {"PRIVACY", GmailI18n.t("Privacy", "Riêng tư")},
                {"INBOX", GmailI18n.t("Inbox & AI", "Hộp thư & AI")},
                {"UI", GmailI18n.t("Theme & UI", "Giao diện")},
                {"MICROG", "MicroG-RE"},
                {"SYSTEM", GmailI18n.t("System", "Hệ thống")}
        };
        for (String[] c : cats) {
            boolean sel = c[0].equals(activeFilter);
            TextView chip = new TextView(host);
            chip.setText(c[1]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? Color.WHITE : aurora.textPrimary);
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            if (sel) {
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(ACCENT_GMAIL_RED);
                bg.setCornerRadius(dp(16));
                chip.setBackground(bg);
            } else {
                chip.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
            }
            chip.setOnClickListener(v -> {
                activeFilter = c[0];
                refreshCategoryChips();
                renderFeatureList();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(6));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        chipStripHolder.addView(hsv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        String q = GmailI18n.foldForSearch(searchQuery.trim());
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            if (!"ALL".equals(activeFilter) && !activeFilter.equals(f.category.name())) continue;
            if (!q.isEmpty()) {
                String hay = GmailI18n.foldForSearch(
                        f.titleEn + " " + f.titleVi + " " + f.descEn + " " + f.descVi + " " + f.featureId);
                if (!hay.contains(q)) continue;
            }
            featureListContainer.addView(buildFeatureCard(f));
        }
    }

    private View buildFeatureCard(GmailPatchFeature f) {
        boolean applied = GmailSettings.isApplied(f);
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        String badge = !applied ? " [" + GmailI18n.t("Not Patched", "Chưa vá") + "]"
                : (f.requiresRestart ? " [" + GmailI18n.t("Restart", "Khởi động lại") + "]" : "");
        title.setText(GmailI18n.t(f.titleEn, f.titleVi) + badge);
        title.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.START);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(GmailI18n.t(f.descEn, f.descVi));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setGravity(Gravity.START);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(desc);

        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tLp.setMarginEnd(dp(12));
        card.addView(texts, tLp);

        if (applied) {
            if (f.requiresRestart) {
                TextView statusBadge = new TextView(host);
                statusBadge.setText(GmailI18n.t("Active", "Đang bật"));
                statusBadge.setTextColor(aurora.accentInk);
                statusBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
                statusBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
                statusBadge.setBackground(AuroraGraphics.makePill(host, aurora, false, false, 0));
                card.addView(statusBadge);
            } else {
                AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, GmailSettings.isFeatureToggledOn(f));
                sw.setOnCheckedChangeListener((b, checked) -> {
                    GmailSettings.setFeatureEnabled(f, checked);
                    rebuildHeroDashboard();
                    GmailRuntime.refreshActiveWindow();
                });
                card.setOnClickListener(v -> sw.toggle());
                card.addView(sw);
            }
        }
        return card;
    }

    private View buildSectionLabel(String text) {
        TextView tv = new TextView(host);
        tv.setText(text);
        tv.setTextColor(aurora.textSecondary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.START);
        tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        tv.setPadding(dp(2), dp(8), dp(2), dp(6));
        return tv;
    }

    private LinearLayout makeCard(int borderOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, borderOverride != 0, false, borderOverride));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(4);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int value) {
        return Math.round(value * host.getResources().getDisplayMetrics().density);
    }
}
