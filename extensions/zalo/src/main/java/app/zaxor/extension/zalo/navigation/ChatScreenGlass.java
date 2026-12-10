package app.zaxor.extension.zalo.navigation;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;
import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Full Liquid Glass surface engine for Zalo's Chat screen header & composer bar, Global Search
 * bar, Main top bar, Inbox filter bar fallback, and Zaxor Glass dialogs.
 *
 * <p>On Android 12+ (API 31+), eligible FrameLayout/RelativeLayout bars with a non-ancestor
 * scroller backdrop receive a live GPU {@link LiquidGlassView} underlay synced to
 * {@link LiquidGlassNav.GlassConfig}; all other layouts and API levels receive a multi-layer
 * specular {@link LiquidGlassSurfaceDrawable} that preserves every native button and layout ID.
 */
public final class ChatScreenGlass {
    private static final String TAG = "ChatScreenGlass";
    private static final String TAG_GLASS_UNDERLAY = "zaxor-chat-glass-underlay";
    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, SurfaceRecord> SURFACES = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Boolean> CHAT_LISTS = new WeakHashMap<>();
    private static final WeakHashMap<Window, Integer> STATUS_BAR_STATE = new WeakHashMap<>();

    private ChatScreenGlass() { }

    public static boolean isChatScreenGlassEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_SCREEN_GLASS, true)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true);
    }

    public static boolean isSoftBlurEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_SOFT_BLUR, false);
    }

    public static boolean isStatusBarGlassEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_STATUS_BAR, true)
            && isChatScreenGlassEnabled(context);
    }

    /** Pure translucent surface color helper for unit tests and glass header/composer surfaces. */
    public static int resolveSurfaceColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0xC4161A22 : 0xD912161E;
        }
        return softBlur ? 0xCCF7F9FC : 0xE2FFFFFF;
    }

    /**
     * Pure GlassConfig-aware translucent surface color: maps the user's Liquid Glass tint slider
     * (0..80%) into a legible frosted surface alpha while preserving Soft Blur transparency.
     */
    public static int resolveSurfaceColor(boolean dark, boolean softBlur, GlassConfig config) {
        if (config == null) return resolveSurfaceColor(dark, softBlur);
        int baseRgb = dark ? (softBlur ? 0x161A22 : 0x12161E) : (softBlur ? 0xF7F9FC : 0xFFFFFF);
        int pct = dark ? config.tintDark : config.tintLight;
        int minAlpha = softBlur ? (dark ? 0x9E : 0xAE) : (dark ? 0xB8 : 0xC6);
        int maxAlpha = softBlur ? (dark ? 0xD8 : 0xE2) : (dark ? 0xEC : 0xF2);
        int clampedPct = Math.max(0, Math.min(GlassConfig.MAX_TINT, pct));
        int alpha = minAlpha + Math.round((maxAlpha - minAlpha) * (clampedPct / (float) GlassConfig.MAX_TINT));
        return (alpha << 24) | baseRgb;
    }

    /** Pure hairline stroke color helper for unit tests and glass borders. */
    public static int resolveHairlineColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0x2EFFFFFF : 0x20FFFFFF;
        }
        return softBlur ? 0x24000000 : 0x16000000;
    }

    /** Pure top specular rim highlight color for Liquid Glass sheen. */
    public static int resolveSpecularTopColor(boolean dark, boolean softBlur) {
        if (dark) {
            return softBlur ? 0x30FFFFFF : 0x24FFFFFF;
        }
        return softBlur ? 0x78FFFFFF : 0x5CFFFFFF;
    }

    /** Pure dialog blur radius (dp) for Android 12+ Window background & behind blur. */
    public static int resolveWindowBlurRadiusDp(GlassConfig config, boolean softBlur) {
        int base = config != null ? config.blurDp : GlassConfig.DEFAULT_BLUR_DP;
        int scaled = 12 + (base * 2) + (softBlur ? 4 : 0);
        return Math.max(10, Math.min(28, scaled));
    }

    /** Creates a multi-layer specular Liquid Glass drawable usable on bars, chips, and sheets. */
    public static Drawable createSurfaceDrawable(Context context, boolean dark, boolean softBlur,
            GlassConfig config, float cornerRadiusDp, boolean highLegibility) {
        int surfaceColor = resolveSurfaceColor(dark, softBlur, config);
        if (highLegibility) {
            int minA = dark ? 0xDC : 0xE8;
            int a = Math.max(minA, Color.alpha(surfaceColor));
            surfaceColor = (a << 24) | (surfaceColor & 0x00FFFFFF);
        }
        int hairlineColor = resolveHairlineColor(dark, softBlur);
        int specularTop = resolveSpecularTopColor(dark, softBlur);
        int dispersionPct = config != null ? config.dispersion : GlassConfig.DEFAULT_DISPERSION;
        float radiusPx = cornerRadiusDp > 0f ? ZaloUi.px(context, cornerRadiusDp) : 0f;
        float strokePx = Math.max(1f, ZaloUi.px(context, 0.9f));
        return new LiquidGlassSurfaceDrawable(surfaceColor, hairlineColor, specularTop,
            dispersionPct, radiusPx, strokePx, dark);
    }

    /**
     * Applies glossy Liquid Glass styling and Android 12+ hardware window blur-behind to a Zaxor
     * dialog container while preserving crisp readability on every Android version.
     */
    public static void applyDialogGlass(Dialog dialog, View box, Context context, boolean dark) {
        if (dialog == null || box == null || context == null) return;
        if (!ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true)) return;
        try {
            GlassConfig config = GlassConfig.fromPrefs(context);
            boolean softBlur = isSoftBlurEnabled(context);
            box.setBackground(createSurfaceDrawable(context, dark, softBlur, config, 18f, true));
            if (Build.VERSION.SDK_INT >= 21) {
                box.setClipToOutline(true);
                box.setElevation(ZaloUi.px(context, 10));
            }
            Window window = dialog.getWindow();
            if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                int blurPx = ZaloUi.px(context, resolveWindowBlurRadiusDp(config, softBlur));
                try {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp != null) {
                        lp.setBlurBehindRadius(blurPx);
                        window.setAttributes(lp);
                    }
                    window.setBackgroundBlurRadius(blurPx);
                } catch (RuntimeException | LinkageError ignored) {
                    // OEM disabled cross-window hardware blur; specular drawable still renders cleanly.
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "applyDialogGlass failed", failure);
        }
    }

    /** Hooked on {@code ChatView.o5} root view return. */
    public static void attachChat(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (!isChatScreenGlassEnabled(context) && !ChatBubbleGlass.isEnabled(context)) return;
            root.post(() -> styleChatRoot(root));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachChat failed", failure);
        }
    }

    /** Hooked on {@code SearchGlobalView.o5} & {@code GlobalSearchViewV3.o5} root view return. */
    public static void attachSearch(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            root.post(() -> styleSearchRoot(root));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachSearch failed", failure);
        }
    }

    /** Called by {@link LiquidGlassNav} to extend Liquid Glass to the main top bar without shifting layout heights. */
    public static void attachMainTopBar(View mainFrame, View pager) {
        if (mainFrame == null) return;
        try {
            Context context = mainFrame.getContext();
            if (!isChatScreenGlassEnabled(context)) return;
            mainFrame.post(() -> {
                if (!mainFrame.isAttachedToWindow()) return;
                View actionBar = findViewByClassSuffix(mainFrame, "ZdsActionBar");
                if (actionBar != null) {
                    applyGlassToTarget(actionBar, pager, false);
                }
                applyTransparentStatusBar(mainFrame);
            });
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "attachMainTopBar failed", failure);
        }
    }

    /** Live-refreshes every active glass surface, glass chat bubbles, and status bar after settings changes. */
    public static void refreshAll(Context context) {
        if (context == null) return;
        List<SurfaceRecord> snapshot = new ArrayList<>();
        List<ViewGroup> chatLists = new ArrayList<>();
        synchronized (LOCK) {
            for (SurfaceRecord record : SURFACES.values()) {
                if (record != null && record.target.get() != null) {
                    snapshot.add(record);
                }
            }
            for (ViewGroup vg : CHAT_LISTS.keySet()) {
                if (vg != null) chatLists.add(vg);
            }
        }
        if (snapshot.isEmpty() && chatLists.isEmpty()) return;
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            boolean enabled = isChatScreenGlassEnabled(context);
            for (SurfaceRecord record : snapshot) {
                View target = record.target.get();
                if (target == null || !target.isAttachedToWindow()) continue;
                try {
                    if (!enabled) {
                        revertSurface(target, record);
                    } else {
                        View backdrop = record.backdrop != null ? record.backdrop.get() : null;
                        applyGlassToTarget(target, backdrop, record.rounded);
                        applyTransparentStatusBar(target);
                    }
                } catch (Throwable failure) {
                    ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "refreshAll surface failed", failure);
                }
            }
            boolean bubbleOn = ChatBubbleGlass.isEnabled(context);
            for (ViewGroup list : chatLists) {
                if (list == null || !list.isAttachedToWindow()) continue;
                if (bubbleOn) {
                    ChatBubbleGlass.apply(list, ZaloUi.isDarkMode(list.getContext(), list));
                } else {
                    ChatBubbleGlass.restore(list);
                }
            }
        });
    }

    /**
     * Applies a flicker-free transparent status bar matching the active Light/Dark theme
     * when Liquid Glass is enabled, eliminating solid-bar seams above glass headers.
     */
    public static void applyTransparentStatusBar(View anchor) {
        if (anchor == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        Context context = anchor.getContext();
        if (!isStatusBarGlassEnabled(context)) return;
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        boolean dark = ZaloUi.isDarkMode(context, anchor);
        int desiredState = dark ? 1 : 2;
        synchronized (LOCK) {
            Integer prev = STATUS_BAR_STATE.get(window);
            if (prev != null && prev == desiredState && window.getStatusBarColor() == Color.TRANSPARENT) {
                return;
            }
            STATUS_BAR_STATE.put(window, desiredState);
        }
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int lightFlag = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                    controller.setSystemBarsAppearance(dark ? 0 : lightFlag, lightFlag);
                }
            } else {
                View decor = window.getDecorView();
                int flags = decor.getSystemUiVisibility();
                if (dark) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (RuntimeException | LinkageError ignored) { }
    }

    private static void styleChatRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        Context context = root.getContext();
        View scroller = findFirstScroller(root);
        if (isChatScreenGlassEnabled(context)) {
            View actionBar = findViewByClassSuffix(root, "ZdsActionBar");
            View composer = findViewByClassSuffix(root, "ChatInputBar");
            if (actionBar != null) {
                View backdrop = isValidBackdrop(actionBar, scroller) ? scroller : null;
                applyGlassToTarget(actionBar, backdrop, false);
            }
            if (composer != null) {
                View backdrop = isValidBackdrop(composer, scroller) ? scroller : null;
                applyGlassToTarget(composer, backdrop, true);
            }
            applyTransparentStatusBar(root);
        }
        if (scroller instanceof ViewGroup) {
            attachBubbleGlassObserver((ViewGroup) scroller);
        }
    }

    private static void attachBubbleGlassObserver(ViewGroup messageList) {
        if (messageList == null) return;
        boolean newlyRegistered;
        synchronized (LOCK) {
            newlyRegistered = !CHAT_LISTS.containsKey(messageList);
            CHAT_LISTS.put(messageList, Boolean.TRUE);
        }
        Context context = messageList.getContext();
        if (ChatBubbleGlass.isEnabled(context)) {
            ChatBubbleGlass.apply(messageList, ZaloUi.isDarkMode(context, messageList));
        }
        if (!newlyRegistered) return;
        Runnable pass = () -> {
            if (!messageList.isAttachedToWindow()) return;
            Context ctx = messageList.getContext();
            if (ChatBubbleGlass.isEnabled(ctx)) {
                ChatBubbleGlass.apply(messageList, ZaloUi.isDarkMode(ctx, messageList));
            }
        };
        messageList.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (ChatBubbleGlass.isEnabled(v.getContext())) v.post(pass);
        });
        final android.view.ViewTreeObserver.OnScrollChangedListener scrollObserver = () -> {
            if (ChatBubbleGlass.isEnabled(messageList.getContext())) pass.run();
        };
        android.view.ViewTreeObserver vto = messageList.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnScrollChangedListener(scrollObserver);
        }
        messageList.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                android.view.ViewTreeObserver cur = v.getViewTreeObserver();
                if (cur != null && cur.isAlive()) cur.addOnScrollChangedListener(scrollObserver);
            }

            @Override public void onViewDetachedFromWindow(View v) {
                android.view.ViewTreeObserver cur = v.getViewTreeObserver();
                if (cur != null && cur.isAlive()) cur.removeOnScrollChangedListener(scrollObserver);
            }
        });
    }

    private static void styleSearchRoot(View root) {
        if (root == null || !root.isAttachedToWindow()) return;
        View bar = findViewByIdName(root, "search_bar_container");
        if (bar == null) bar = findViewByClassSuffix(root, "ZdsActionBar");
        if (bar != null) {
            View scroller = findFirstScroller(root);
            View backdrop = isValidBackdrop(bar, scroller) ? scroller : null;
            applyGlassToTarget(bar, backdrop, true);
        }
    }

    private static void applyGlassToTarget(View target, View backdropSource, boolean rounded) {
        if (target == null) return;
        Context context = target.getContext();
        if (context == null) return;
        boolean dark = ZaloUi.isDarkMode(context, target);
        boolean softBlur = isSoftBlurEnabled(context);
        GlassConfig config = GlassConfig.fromPrefs(context);

        SurfaceRecord record;
        synchronized (LOCK) {
            record = SURFACES.get(target);
            if (record == null) {
                record = new SurfaceRecord(target, backdropSource, target.getBackground(), rounded);
                SURFACES.put(target, record);
            } else if (backdropSource != null && (record.backdrop == null || record.backdrop.get() == null)) {
                record.backdrop = new WeakReference<>(backdropSource);
            }
        }

        boolean canUseLiveUnderlay = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && (target instanceof FrameLayout || target instanceof RelativeLayout)
            && isValidBackdrop(target, backdropSource);

        if (canUseLiveUnderlay) {
            ViewGroup vg = (ViewGroup) target;
            LiquidGlassView underlay = findUnderlay(vg);
            if (underlay == null) {
                underlay = new LiquidGlassView(context);
                underlay.setTag(TAG_GLASS_UNDERLAY);
                underlay.setClickable(false);
                underlay.setFocusable(false);
                underlay.setPressEffect(false);
                underlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ViewGroup.LayoutParams lp = target instanceof RelativeLayout
                    ? buildRelativeMatchParams()
                    : new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                vg.addView(underlay, 0, lp);
            }
            underlay.setCornerRadius(rounded ? ZaloUi.px(context, 18) : 0f);
            underlay.setBackdropSource(backdropSource);
            underlay.setBackdropBaseColor(LiquidGlassNav.resolveBackdropBaseColor(target, context));
            underlay.setDynamicBackground(true);
            LiquidGlassNav.styleSurface(underlay, context, dark, softBlur);
            target.setBackground(null);
            if (Build.VERSION.SDK_INT >= 21) {
                target.setElevation(ZaloUi.px(context, softBlur ? 6 : 3));
            }
            return;
        }

        // Fallback: multi-layer specular Liquid Glass drawable synced to user's GlassConfig.
        removeUnderlayIfPresent(target);
        Drawable surface = createSurfaceDrawable(context, dark, softBlur, config, rounded ? 18f : 0f, false);
        target.setBackground(surface);
        if (Build.VERSION.SDK_INT >= 21) {
            target.setElevation(ZaloUi.px(context, softBlur ? 6 : 3));
        }
    }

    private static void revertSurface(View target, SurfaceRecord record) {
        removeUnderlayIfPresent(target);
        target.setBackground(record.originalBackground);
        if (Build.VERSION.SDK_INT >= 21) {
            target.setElevation(0f);
        }
    }

    private static LiquidGlassView findUnderlay(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof LiquidGlassView && TAG_GLASS_UNDERLAY.equals(child.getTag())) {
                return (LiquidGlassView) child;
            }
        }
        return null;
    }

    private static void removeUnderlayIfPresent(View target) {
        if (!(target instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) target;
        LiquidGlassView existing = findUnderlay(vg);
        if (existing != null) {
            existing.setBackdropSource(null);
            vg.removeView(existing);
        }
    }

    private static RelativeLayout.LayoutParams buildRelativeMatchParams() {
        RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_START);
        rlp.addRule(RelativeLayout.ALIGN_PARENT_END);
        return rlp;
    }

    /** Ensures backdropSource is neither an ancestor nor descendant of target (prevents draw loops). */
    private static boolean isValidBackdrop(View target, View backdropSource) {
        if (target == null || backdropSource == null || target == backdropSource) return false;
        return !isAncestorOf(backdropSource, target) && !isAncestorOf(target, backdropSource);
    }

    private static boolean isAncestorOf(View maybeAncestor, View node) {
        ViewParent cur = node.getParent();
        while (cur != null) {
            if (cur == maybeAncestor) return true;
            cur = cur.getParent();
        }
        return false;
    }

    private static View findFirstScroller(View node) {
        if (node == null) return null;
        if (isScrollableView(node)) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findFirstScroller(vg.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static boolean isScrollableView(View view) {
        if (view instanceof AbsListView || view instanceof ScrollView) return true;
        for (Class<?> c = view.getClass(); c != null && c != View.class; c = c.getSuperclass()) {
            String name = c.getName();
            if ("androidx.recyclerview.widget.RecyclerView".equals(name)
                    || "androidx.core.widget.NestedScrollView".equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static View findViewByClassSuffix(View node, String suffix) {
        if (node == null) return null;
        if (node.getClass().getName().endsWith(suffix)) return node;
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findViewByClassSuffix(vg.getChildAt(i), suffix);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static View findViewByIdName(View root, String idName) {
        int id = root.getResources().getIdentifier(idName, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static final class SurfaceRecord {
        final WeakReference<View> target;
        WeakReference<View> backdrop;
        final Drawable originalBackground;
        final boolean rounded;

        SurfaceRecord(View target, View backdrop, Drawable originalBackground, boolean rounded) {
            this.target = new WeakReference<>(target);
            this.backdrop = backdrop != null ? new WeakReference<>(backdrop) : null;
            this.originalBackground = originalBackground;
            this.rounded = rounded;
        }
    }

    /**
     * Multi-layer specular glass drawable: translucent tint + top bevel light sheen + subtle
     * chromatic dispersion rim + crisp 1dp border. Zero allocations on draw after bounds layout.
     */
    static final class LiquidGlassSurfaceDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF fillRect = new RectF();
        private final RectF strokeRect = new RectF();
        private final int specularTopColor;
        private final int dispersionPct;
        private final float cornerRadius;
        private final float strokeWidth;
        private final boolean dark;

        LiquidGlassSurfaceDrawable(int surfaceColor, int hairlineColor, int specularTopColor,
                int dispersionPct, float cornerRadius, float strokeWidth, boolean dark) {
            this.specularTopColor = specularTopColor;
            this.dispersionPct = Math.max(0, Math.min(100, dispersionPct));
            this.cornerRadius = Math.max(0f, cornerRadius);
            this.strokeWidth = Math.max(1f, strokeWidth);
            this.dark = dark;

            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(surfaceColor);

            sheenPaint.setStyle(Paint.Style.FILL);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(this.strokeWidth);
            borderPaint.setColor(hairlineColor);

            topHighlightPaint.setStyle(Paint.Style.STROKE);
            topHighlightPaint.setStrokeWidth(this.strokeWidth);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            fillRect.set(bounds);
            float inset = strokeWidth * 0.5f;
            strokeRect.set(bounds.left + inset, bounds.top + inset,
                bounds.right - inset, bounds.bottom - inset);
            if (bounds.height() > 0) {
                int midTint = 0x00FFFFFF;
                int bottomTint = dispersionPct > 15
                    ? ((Math.round((dark ? 0x16 : 0x10) * (dispersionPct / 100f)) << 24) | (dark ? 0x60A5FA : 0x38BDF8))
                    : 0x00000000;
                sheenPaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.left, bounds.bottom,
                    new int[] { specularTopColor, midTint, bottomTint },
                    new float[] { 0f, 0.42f, 1f },
                    Shader.TileMode.CLAMP));
                int topEdge = dark ? 0x42FFFFFF : 0x90FFFFFF;
                topHighlightPaint.setShader(new LinearGradient(
                    bounds.left, bounds.top, bounds.right, bounds.bottom,
                    new int[] { topEdge, 0x00FFFFFF, topEdge & 0x22FFFFFF },
                    new float[] { 0f, 0.5f, 1f },
                    Shader.TileMode.CLAMP));
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (fillRect.isEmpty()) return;
            float r = Math.min(cornerRadius, Math.min(fillRect.width(), fillRect.height()) * 0.5f);
            float sr = Math.max(0f, r - strokeWidth * 0.5f);
            if (r > 0f) {
                canvas.drawRoundRect(fillRect, r, r, fillPaint);
                canvas.drawRoundRect(fillRect, r, r, sheenPaint);
                canvas.drawRoundRect(strokeRect, sr, sr, borderPaint);
                canvas.drawRoundRect(strokeRect, sr, sr, topHighlightPaint);
            } else {
                canvas.drawRect(fillRect, fillPaint);
                canvas.drawRect(fillRect, sheenPaint);
                canvas.drawLine(strokeRect.left, strokeRect.top, strokeRect.right, strokeRect.top, topHighlightPaint);
                canvas.drawLine(strokeRect.left, strokeRect.bottom, strokeRect.right, strokeRect.bottom, borderPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            sheenPaint.setAlpha(alpha);
            borderPaint.setAlpha(alpha);
            topHighlightPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            sheenPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
