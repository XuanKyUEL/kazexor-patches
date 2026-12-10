package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.input.InputManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

public final class ChatHeadAction {
    static final String ZALO_CAMERA_VIEW_CLASS = "com.zing.zalo.camera.ZaloCameraView";
    static final int[] DEFAULT_EDITOR_MODES = { 4, 5 };
    private static final String EXTRA_INPUT_PARAMS = "extra_input_params";
    /** How long after launching the redirected camera its activity start keeps Mini Chat open. */
    static final long CAMERA_START_WINDOW_MS = 10_000L;
    /** How long after the camera starts closing Mini Chat's frame may still hide it. */
    static final long CAMERA_HIDE_WINDOW_MS = 1_000L;
    private static final String TAG = "ChatHeadAction";

    static final float DEFAULT_MAX_OBSCURING_OPACITY = 0.8f;
    static final int FLAG_DIM_BEHIND = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
    static final int FLAG_NOT_FOCUSABLE = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
    static final int FLAG_NOT_TOUCHABLE = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
    static final int FLAG_NOT_TOUCH_MODAL = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
    static final int TYPE_APPLICATION_OVERLAY = 2038;
    // App-scoped View tag key (prefix 0x5A satisfies Android View.setTag key >>> 24 >= 2, zero 0x7f... IDs)
    static final int TAG_SAVED_PROXY_SIZE = 0x5A434850;

    @SuppressWarnings("deprecation")
    static boolean isOverlayWindowType(int type) {
        return type == TYPE_APPLICATION_OVERLAY
            || type == WindowManager.LayoutParams.TYPE_PHONE
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
            || type == WindowManager.LayoutParams.TYPE_PRIORITY_PHONE
            || type == WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;
    }
    private static final int CUTOUT_SHORT_EDGES = 1;
    private static final int CUTOUT_ALWAYS = 3;

    private static final class SavedOverlayState {
        final int flags;
        final int width;
        final int height;
        final int appliedHiddenFlags;
        final boolean fromHidden;
        final int addedFlagsMask;
        final int clearedFlagsMask;

        SavedOverlayState(int flags, int width, int height, int appliedHiddenFlags, boolean fromHidden) {
            this.flags = flags;
            this.width = width;
            this.height = height;
            this.appliedHiddenFlags = appliedHiddenFlags;
            this.fromHidden = fromHidden;
            this.addedFlagsMask = appliedHiddenFlags & ~flags;
            this.clearedFlagsMask = flags & ~appliedHiddenFlags;
        }
    }

    private static final WeakHashMap<Object, SavedOverlayState> SAVED_VISIBLE_STATES = new WeakHashMap<>();
    private static final WeakHashMap<Object, Boolean> ACTIVE_PASSTHROUGH_OVERLAYS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> DETACH_CLEANUP_REGISTERED = new WeakHashMap<>();

    private static volatile Field cachedCameraModeField;
    private static volatile boolean cameraModeFieldResolved;
    private static volatile int[] cachedEditorModes;
    /** Uptime when Mini Chat last launched the redirected camera, or 0. */
    private static volatile long cameraRedirectAt;
    /** Set while Mini Chat is open, only hidden, behind the camera it redirected to the main activity. */
    private static volatile boolean miniChatBehindCamera;
    /** Replaces waiting for real frames in tests; {@code null} otherwise. */
    private static volatile FrameWaiter frameWaiterForTest;

    private ChatHeadAction() { }

    /**
     * Resolves Android 12+ (API 31+) maximum obscuring opacity permitted for passthrough
     * {@code TYPE_APPLICATION_OVERLAY} windows without triggering {@code InputDispatcher}'s
     * untrusted-touch block on surrounding controls.
     */
    static float resolveMaxObscuringOpacity(Context context) {
        float cached = sCachedMaxObscuringOpacity;
        if (!Float.isNaN(cached)) {
            return cached;
        }
        if (Build.VERSION.SDK_INT >= 31 && context != null) {
            try {
                float sysMax = Api31InputManager.getMaxObscuringOpacity(context);
                if (sysMax > 0.0f && sysMax <= 1.0f) {
                    float resolved = Math.min(sysMax, DEFAULT_MAX_OBSCURING_OPACITY);
                    sCachedMaxObscuringOpacity = resolved;
                    return resolved;
                }
            } catch (Throwable ignored) { }
        }
        return DEFAULT_MAX_OBSCURING_OPACITY;
    }

    /** System maximum obscuring opacity, read once: the overlay guard asks for it on every frame. */
    private static volatile float sCachedMaxObscuringOpacity = Float.NaN;

    /**
     * Computes the per-overlay opacity cap when {@code overlayCount} passthrough overlays are
     * stacked simultaneously on Android 12–18, matching AOSP {@code InputDispatcher}'s combined
     * obscuring formula {@code 1 - prod(1 - alpha_i) <= maxObscuringOpacity}.
     */
    static float computeStackedOverlayOpacityCap(float maxObscuringOpacity, int overlayCount) {
        float clampedMax = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
            ? maxObscuringOpacity
            : DEFAULT_MAX_OBSCURING_OPACITY;
        if (overlayCount <= 1) {
            return clampedMax;
        }
        double perWindow = 1.0d - Math.pow(Math.max(0.0d, 1.0d - clampedMax), 1.0d / overlayCount);
        float cap = (float) Math.max(0.01d, Math.min(clampedMax, perWindow - 0.005d));
        return Float.isNaN(cap) ? clampedMax : cap;
    }

    private static boolean isFullyTransparentDrawable(Drawable bg) {
        if (bg == null) return true;
        try {
            if (bg instanceof ColorDrawable) {
                return (((ColorDrawable) bg).getColor() >>> 24) == 0;
            }
            @SuppressWarnings("deprecation")
            int opacity = bg.getOpacity();
            return opacity == PixelFormat.TRANSPARENT;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Returns {@code true} strictly for leaf plain transparent touch-proxy {@link View}s
     * ({@code view.getClass() == View.class} with a transparent background), so empty
     * {@link ViewGroup} containers awaiting child inflation are never permanently collapsed to 0x0.
     */
    static boolean isTransparentEmptyProxyView(View view) {
        if (view == null) return false;
        if (view.getClass() != View.class) return false;
        return isFullyTransparentDrawable(view.getBackground());
    }

    /**
     * Computes safe {@link WindowManager.LayoutParams#flags} for Mini Chat / Chat Head overlay
     * windows so surrounding controls remain interactive and hidden windows never steal input.
     */
    static int computeSafeOverlayFlags(int flags, int width, int height, boolean isVisible) {
        if (!isVisible) {
            return (flags | FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE)
                & ~(FLAG_NOT_TOUCH_MODAL | FLAG_DIM_BEHIND);
        }
        boolean notTouchable = (flags & FLAG_NOT_TOUCHABLE) != 0;
        if (notTouchable) {
            // Passthrough overlays must never hold input focus or dim behind surrounding UI.
            return (flags | FLAG_NOT_FOCUSABLE) & ~FLAG_DIM_BEHIND;
        }
        boolean focusable = (flags & FLAG_NOT_FOCUSABLE) == 0;
        boolean fullScreen = (width == ViewGroup.LayoutParams.MATCH_PARENT
            && height == ViewGroup.LayoutParams.MATCH_PARENT);
        if (focusable && !fullScreen) {
            // Non-fullscreen focusable floating chats must stay non-touch-modal so taps outside
            // reach surrounding interface controls while keyboard input still works inside.
            return flags | FLAG_NOT_TOUCH_MODAL;
        }
        return flags;
    }

    /**
     * Computes safe {@link WindowManager.LayoutParams#alpha} so Android 12–18's untrusted-touch
     * filter never blocks taps to surrounding UI controls behind passthrough Mini Chat overlays.
     */
    static float computeSafeOverlayAlpha(
            int sdkInt,
            float currentAlpha,
            float maxObscuringOpacity,
            boolean isNotTouchable,
            boolean isVisible,
            boolean isEmptyTouchProxy
    ) {
        if (!isVisible) {
            return 0.0f;
        }
        float clampedMax = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
            ? maxObscuringOpacity
            : DEFAULT_MAX_OBSCURING_OPACITY;
        if (isNotTouchable) {
            if (isEmptyTouchProxy) {
                return 0.0f;
            }
            float base = (currentAlpha <= 0.0f || Float.isNaN(currentAlpha)) ? 1.0f : currentAlpha;
            if (sdkInt >= 31) {
                return Math.min(base, clampedMax);
            }
            return base;
        }
        // Active touchable Mini Chat window: restore crisp 1.0f alpha if previously zeroed or capped.
        if ((currentAlpha <= clampedMax + 0.01f && currentAlpha >= 0.0f) || Float.isNaN(currentAlpha)) {
            return 1.0f;
        }
        return currentAlpha;
    }

    /**
     * Core Hide->Show state-preserving overlay sanitizer shared by runtime hooks and JVM unit tests.
     * {@code inoutFlagsWH} is {@code [flags, width, height]}; {@code inoutAlpha} is {@code [alpha]}.
     */
    static void applyOverlaySanitization(
            Object viewToken,
            int sdkInt,
            float maxOpacity,
            boolean isVisible,
            boolean isPlainViewClass,
            int[] inoutFlagsWH,
            float[] inoutAlpha
    ) {
        int origFlags = inoutFlagsWH[0];
        int origWidth = inoutFlagsWH[1];
        int origHeight = inoutFlagsWH[2];

        if (isVisible && viewToken != null) {
            SavedOverlayState saved;
            synchronized (SAVED_VISIBLE_STATES) {
                saved = SAVED_VISIBLE_STATES.remove(viewToken);
            }
            if (saved != null) {
                if (saved.fromHidden && origFlags == saved.appliedHiddenFlags) {
                    origFlags = saved.flags;
                } else {
                    // Issue #22 / #30 fix: undo ONLY the flag bits we mutated while preserving unrelated
                    // drag/keyboard/IM/watch-outside flags Zalo updated during hide/camera/collapse.
                    origFlags &= ~saved.addedFlagsMask;
                    if ((origFlags & FLAG_NOT_FOCUSABLE) == 0) {
                        origFlags |= saved.clearedFlagsMask;
                    } else if ((origFlags & FLAG_NOT_TOUCHABLE) == 0) {
                        origFlags |= (saved.clearedFlagsMask & FLAG_DIM_BEHIND);
                    }
                }
                if (origWidth == 0 && origHeight == 0 && (saved.width != 0 || saved.height != 0)) {
                    origWidth = saved.width;
                    origHeight = saved.height;
                }
            }
            if (origWidth == 0 && origHeight == 0 && viewToken instanceof View) {
                int[] taggedSize = readSavedProxySizeTag((View) viewToken);
                if (taggedSize != null && (taggedSize[0] != 0 || taggedSize[1] != 0)) {
                    origWidth = taggedSize[0];
                    origHeight = taggedSize[1];
                }
            }
        }

        int safeFlags = computeSafeOverlayFlags(origFlags, origWidth, origHeight, isVisible);
        boolean notTouchable = (safeFlags & FLAG_NOT_TOUCHABLE) != 0;
        boolean isEmptyTouchProxy = (isPlainViewClass && notTouchable);

        if (viewToken != null && (!isVisible || (isEmptyTouchProxy && (origWidth != 0 || origHeight != 0)))) {
            synchronized (SAVED_VISIBLE_STATES) {
                if (!SAVED_VISIBLE_STATES.containsKey(viewToken)) {
                    SAVED_VISIBLE_STATES.put(
                        viewToken,
                        new SavedOverlayState(origFlags, origWidth, origHeight, safeFlags, !isVisible)
                    );
                }
            }
            if (isVisible && isEmptyTouchProxy && (origWidth != 0 || origHeight != 0) && viewToken instanceof View) {
                saveProxySizeTag((View) viewToken, origWidth, origHeight);
            }
        } else if (isVisible && !isEmptyTouchProxy && viewToken instanceof View) {
            clearProxySizeTag((View) viewToken);
        }
        inoutFlagsWH[0] = safeFlags;
        inoutFlagsWH[1] = isEmptyTouchProxy ? 0 : origWidth;
        inoutFlagsWH[2] = isEmptyTouchProxy ? 0 : origHeight;
        inoutAlpha[0] = computeSafeOverlayAlpha(
            sdkInt, inoutAlpha[0], maxOpacity, notTouchable, isVisible, isEmptyTouchProxy
        );
    }

    private static int[] readSavedProxySizeTag(View view) {
        if (view == null) return null;
        try {
            Object tag = view.getTag(TAG_SAVED_PROXY_SIZE);
            if (tag instanceof int[]) {
                int[] arr = (int[]) tag;
                if (arr.length == 2) return arr;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static void saveProxySizeTag(View view, int width, int height) {
        if (view == null) return;
        try {
            if (readSavedProxySizeTag(view) == null) {
                view.setTag(TAG_SAVED_PROXY_SIZE, new int[]{ width, height });
            }
        } catch (Throwable ignored) { }
    }

    private static void clearProxySizeTag(View view) {
        if (view == null) return;
        try {
            view.setTag(TAG_SAVED_PROXY_SIZE, null);
        } catch (Throwable ignored) { }
    }

    static void restoreSavedProxySize(View view) {
        if (view == null) return;
        SavedOverlayState saved;
        synchronized (SAVED_VISIBLE_STATES) {
            saved = SAVED_VISIBLE_STATES.remove(view);
        }
        int[] tagged = readSavedProxySizeTag(view);
        int restoreW = tagged != null ? tagged[0] : (saved != null ? saved.width : 0);
        int restoreH = tagged != null ? tagged[1] : (saved != null ? saved.height : 0);
        clearProxySizeTag(view);
        if (restoreW != 0 || restoreH != 0) {
            try {
                ViewGroup.LayoutParams lp = view.getLayoutParams();
                if (lp != null && lp.width == 0 && lp.height == 0) {
                    lp.width = restoreW;
                    lp.height = restoreH;
                }
            } catch (Throwable ignored) { }
        }
    }

    static void clearSavedOverlayState(Object viewToken) {
        if (viewToken == null) return;
        synchronized (ACTIVE_PASSTHROUGH_OVERLAYS) {
            ACTIVE_PASSTHROUGH_OVERLAYS.remove(viewToken);
        }
        if (viewToken instanceof View) {
            restoreSavedProxySize((View) viewToken);
            return;
        }
        synchronized (SAVED_VISIBLE_STATES) {
            SAVED_VISIBLE_STATES.remove(viewToken);
        }
    }

    static boolean hasSavedOverlayStateForTest(Object viewToken) {
        if (viewToken == null) return false;
        synchronized (SAVED_VISIBLE_STATES) {
            return SAVED_VISIBLE_STATES.containsKey(viewToken);
        }
    }

    /**
     * Opacity kept in reserve below the system maximum. InputDispatcher blocks a touch when the
     * combined opacity is strictly greater than the maximum, but SurfaceFlinger keeps layer alpha at
     * reduced precision, so landing exactly on the maximum is not reliable.
     */
    static final float OBSCURING_OPACITY_MARGIN = 0.05f;
    private static final float ALPHA_EPSILON = 0.002f;

    /**
     * Largest alpha each of {@code passthroughWindows} {@code FLAG_NOT_TOUCHABLE} overlay windows may
     * use. Android 12+ combines the opacity of every passthrough window of one app above a touch as
     * {@code 1 - (1 - a1)(1 - a2)...} and drops the touch when the total exceeds the maximum
     * obscuring opacity, so capping each window to the maximum on its own still blocks taps as soon
     * as two Mini Chat windows (bubble host plus a drag/dismiss layer, for example) are stacked.
     */
    static float passthroughAlphaBudget(float maxObscuringOpacity, int passthroughWindows) {
        float max = (maxObscuringOpacity > 0.0f && maxObscuringOpacity <= 1.0f)
            ? maxObscuringOpacity
            : DEFAULT_MAX_OBSCURING_OPACITY;
        float total = Math.max(0.0f, max - OBSCURING_OPACITY_MARGIN);
        if (passthroughWindows <= 1) {
            return total;
        }
        return (float) (1.0 - Math.pow(1.0 - total, 1.0 / passthroughWindows));
    }

    /** Clamps an alpha requested by Zalo into {@code [0, 1]}; {@code NaN} means fully opaque. */
    static float sanitizeRequestedAlpha(float alpha) {
        if (Float.isNaN(alpha) || alpha > 1.0f) return 1.0f;
        return Math.max(0.0f, alpha);
    }

    /**
     * Window alpha for one Zalo overlay window. Touchable windows receive their own touches and never
     * occlude, so they keep Zalo's alpha. A passthrough window that draws nothing gets alpha 0, which
     * InputDispatcher never counts as occluding. Any other passthrough window shares {@code budget}.
     */
    static float resolveOverlayWindowAlpha(
            int sdkInt,
            float requestedAlpha,
            boolean notTouchable,
            boolean drawsNothing,
            float budget
    ) {
        float requested = sanitizeRequestedAlpha(requestedAlpha);
        if (!notTouchable) {
            return requested;
        }
        if (drawsNothing) {
            return 0.0f;
        }
        if (sdkInt < 31) {
            return requested;
        }
        return Math.min(requested, budget);
    }

    /** Overlay windows Zalo has added in this process, with the alpha Zalo asked for. */
    private static final class OverlayWindow {
        final WeakReference<View> view;
        WeakReference<ViewManager> manager = new WeakReference<>(null);
        float requestedAlpha;
        float appliedAlpha;
        /** View visibility the WindowManager last got this window's params for; -1 before the first. */
        int sentVisibility = -1;
        ViewTreeObserver.OnPreDrawListener guard;

        OverlayWindow(View view, float requestedAlpha, float appliedAlpha) {
            this.view = new WeakReference<>(view);
            this.requestedAlpha = requestedAlpha;
            this.appliedAlpha = appliedAlpha;
        }
    }

    private static final WeakHashMap<View, OverlayWindow> OVERLAY_WINDOWS = new WeakHashMap<>();
    /** Alpha Zalo set on LayoutParams that the initial helper hook already sanitized, keyed by instance. */
    private static final WeakHashMap<WindowManager.LayoutParams, Float> PENDING_REQUESTED_ALPHA = new WeakHashMap<>();

    private static boolean isOverlayParams(ViewGroup.LayoutParams rawLp) {
        return rawLp instanceof WindowManager.LayoutParams
            && isOverlayWindowType(((WindowManager.LayoutParams) rawLp).type);
    }

    /**
     * True when {@code view} puts no pixels on screen: hidden, fully transparent, or an empty
     * container without a visible background or foreground and without drawing code of its own.
     * A fully transparent color background (Zalo's {@code HostFrameLayout} sets one) draws nothing.
     * Conservative: any view that might draw (an {@code ImageView}, a custom view) counts.
     */
    static boolean drawsNothing(View view) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.0f) return true;
        if (MiniChatRestMode.drawsOwnContent(view)) return false;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                if (!drawsNothing(group.getChildAt(i))) return false;
            }
            return true;
        }
        return true;
    }

    /**
     * What {@link #applyWindowPolicy} changed in Zalo's {@link WindowManager.LayoutParams} for one
     * WindowManager call, so {@link #restoreZaloParams} can give Zalo its own values back.
     */
    private static final class SentParams {
        final int addedFlags;
        final int clearedFlags;
        final int sentWidth;
        final int sentHeight;
        final int zaloWidth;
        final int zaloHeight;

        SentParams(int zaloFlags, int sentFlags, int zaloWidth, int zaloHeight, int sentWidth, int sentHeight) {
            this.addedFlags = sentFlags & ~zaloFlags;
            this.clearedFlags = zaloFlags & ~sentFlags;
            this.zaloWidth = zaloWidth;
            this.zaloHeight = zaloHeight;
            this.sentWidth = sentWidth;
            this.sentHeight = sentHeight;
        }
    }

    /** Flags the window really gets for Zalo's {@code lp}: what {@link #applyWindowPolicy} sends. */
    private static int effectiveOverlayFlags(View view, WindowManager.LayoutParams lp) {
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        return computeSafeOverlayFlags(lp.flags, lp.width, lp.height, isVisible);
    }

    /**
     * Writes the flag and size rules for Mini Chat overlay windows into {@code lp} for one
     * WindowManager call; alpha is left to {@link #reconcileOverlayWindows}. The window copies the
     * params during the call, so the caller hands Zalo its own flags and size back with
     * {@link #restoreZaloParams} right after it. Zalo changes its flags with bit operations
     * ({@code flags |= ...}, {@code flags &= ~...}); if a hidden window's passthrough flags stayed in
     * Zalo's params, a chat Zalo opens while it is hidden (the Zalo app in front) would come back
     * passthrough: see-through, with taps reaching the app below. Keeping Zalo's params as Zalo
     * wrote them also means there is nothing to save and restore when the window is shown again.
     */
    private static SentParams applyWindowPolicy(View view, WindowManager.LayoutParams lp) {
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        boolean isPlainViewClass = (view != null && view.getClass() == View.class);
        int zaloFlags = lp.flags;
        int zaloWidth = lp.width;
        int zaloHeight = lp.height;
        int[] fwh = { zaloFlags, zaloWidth, zaloHeight };
        float[] unusedAlpha = { lp.alpha };
        applyOverlaySanitization(
            null, Build.VERSION.SDK_INT, DEFAULT_MAX_OBSCURING_OPACITY, isVisible, isPlainViewClass, fwh, unusedAlpha);
        lp.flags = fwh[0];
        lp.width = fwh[1];
        lp.height = fwh[2];
        if (Build.VERSION.SDK_INT >= 30) {
            Api30Cutout.upgradeShortEdgesToAlways(lp);
        }
        guardOverlayBounds(view != null ? view.getContext() : null, isVisible, lp);
        return new SentParams(zaloFlags, fwh[0], zaloWidth, zaloHeight, fwh[1], fwh[2]);
    }

    /**
     * Undoes {@link #applyWindowPolicy} on Zalo's params after the WindowManager call. Only the
     * flag bits the policy changed are undone, so a flag the system adds during the call stays.
     */
    private static void restoreZaloParams(WindowManager.LayoutParams lp, SentParams sent) {
        if (lp == null || sent == null) return;
        lp.flags = (lp.flags & ~sent.addedFlags) | sent.clearedFlags;
        if (lp.width == sent.sentWidth && lp.height == sent.sentHeight) {
            lp.width = sent.zaloWidth;
            lp.height = sent.zaloHeight;
        }
    }

    /** Sends {@code lp} with the window policy for an attached tracked window, then restores Zalo's values. */
    private static void sendWindowUpdate(OverlayWindow window, View view, WindowManager.LayoutParams lp) {
        ViewManager manager = window.manager.get();
        if (manager == null) {
            Context ctx = view.getContext();
            manager = ctx != null ? (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE) : null;
        }
        if (manager == null) return;
        SentParams sent = applyWindowPolicy(view, lp);
        window.sentVisibility = view.getVisibility();
        try {
            manager.updateViewLayout(view, lp);
        } catch (Throwable ignored) {
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    private static OverlayWindow trackOverlayWindow(View view, ViewManager manager, WindowManager.LayoutParams lp) {
        OverlayWindow window;
        synchronized (OVERLAY_WINDOWS) {
            window = OVERLAY_WINDOWS.get(view);
            if (window == null) {
                Float pending = PENDING_REQUESTED_ALPHA.remove(lp);
                window = new OverlayWindow(
                    view, sanitizeRequestedAlpha(pending != null ? pending : lp.alpha), lp.alpha);
                OVERLAY_WINDOWS.put(view, window);
            }
            if (manager != null) {
                window.manager = new WeakReference<>(manager);
            }
        }
        installOverlayGuard(window, view);
        MiniChatRestMode.onWindowTracked(view);
        return window;
    }

    private static void untrackOverlayWindow(View view) {
        OverlayWindow window;
        synchronized (OVERLAY_WINDOWS) {
            window = OVERLAY_WINDOWS.remove(view);
        }
        if (window != null && window.guard != null) {
            try {
                ViewTreeObserver observer = view.getViewTreeObserver();
                if (observer.isAlive()) observer.removeOnPreDrawListener(window.guard);
            } catch (Throwable ignored) { }
            window.guard = null;
        }
        MiniChatRestMode.onWindowReleased(view);
    }

    /** Views of the attached overlay windows that receive their own touches. */
    static java.util.List<View> touchableOverlayViews() {
        java.util.List<View> views = new java.util.ArrayList<>();
        synchronized (OVERLAY_WINDOWS) {
            for (View view : OVERLAY_WINDOWS.keySet()) {
                if (view == null || !view.isAttachedToWindow() || view.getVisibility() != View.VISIBLE) continue;
                ViewGroup.LayoutParams rawLp = view.getLayoutParams();
                if (isOverlayParams(rawLp) && (((WindowManager.LayoutParams) rawLp).flags & FLAG_NOT_TOUCHABLE) == 0) {
                    views.add(view);
                }
            }
        }
        return views;
    }

    /**
     * Hook at the start of {@code HostFrameLayout.dispatchTouchEvent}: Mini Chat edge-swipe back.
     * Returns true to keep the event from Zalo: the rest of an edge swipe taken from the chat.
     */
    public static boolean onHostTouchEvent(View host, android.view.MotionEvent event) {
        if (host == null || event == null) return false;
        try {
            return MiniChatEdgeBack.onTouch(host, event);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe tracking failed", error);
            return false;
        }
    }

    /**
     * Hook at the start of {@code HostFrameLayout.dispatchKeyEvent}. Returns true to drop the event:
     * only a late system back after {@link MiniChatEdgeBack} already sent one.
     */
    public static boolean onHostKeyEvent(View host, android.view.KeyEvent event) {
        if (host == null || event == null) return false;
        try {
            return MiniChatEdgeBack.onKey(host, event);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe key check failed", error);
            return false;
        }
    }

    /** Last keyboard height {@link #miniChatKeyboardHeight} logged, so a steady height is logged once. */
    private static int sLoggedMiniChatKeyboard = -1;

    /**
     * Hook after Zalo computes the soft keyboard height for a chat screen ({@code zaloHeight}, in
     * pixels above the bottom of {@code root}'s content). Zalo measures the keyboard from the top of
     * the navigation bar, where an activity's content ends. The Mini Chat window reaches the bottom
     * of the screen, so its composer stayed the navigation bar's height under the keyboard. For the
     * Mini Chat window the keyboard height is that window's IME inset. Any other window, a window
     * without an IME inset, and Android 10 and older keep Zalo's height.
     */
    public static int miniChatKeyboardHeight(View root, int zaloHeight) {
        if (root == null || Build.VERSION.SDK_INT < 30) return zaloHeight;
        try {
            if (!MiniChatRestMode.isHost(root)) return zaloHeight;
            int ime = Api30Insets.imeBottom(root);
            if (ime <= 0 || ime > root.getHeight() * 0.8f) return zaloHeight;
            if (ime != zaloHeight && ime != sLoggedMiniChatKeyboard) {
                sLoggedMiniChatKeyboard = ime;
                ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                    "Mini Chat keyboard height " + ime + " px (Zalo measured " + zaloHeight + ")");
            }
            return ime;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat keyboard height failed", error);
            return zaloHeight;
        }
    }

    /** {@link MiniChatRestMode} started or stopped holding {@code view}'s window at alpha 0. */
    static void onRestModeChanged(View view) {
        reconcileOverlayWindows(view.getContext(), null, null);
    }

    /**
     * Re-checks the windows before every frame, so the opacity budget follows what the windows
     * actually draw, and a window whose visibility changed through a path no hook covers gets the
     * flags for its new visibility.
     */
    private static void installOverlayGuard(OverlayWindow window, View view) {
        if (window.guard != null) return;
        final WeakReference<View> viewRef = new WeakReference<>(view);
        window.guard = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                View current = viewRef.get();
                if (current != null) {
                    try {
                        reconcileOverlayWindows(current.getContext(), null, null);
                    } catch (Throwable error) {
                        ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                            "Mini Chat overlay guard failed", error);
                    }
                }
                return true;
            }
        };
        try {
            view.getViewTreeObserver().addOnPreDrawListener(window.guard);
        } catch (Throwable ignored) {
            window.guard = null;
        }
    }

    /**
     * Applies the alpha policy to every tracked overlay window. {@code pendingView} is the window a
     * hooked add/update call is about to send to the WindowManager with {@code pendingLp}: it counts
     * as present and {@code pendingLp} is edited in place, but it is not updated here. Other windows
     * are updated only when their alpha has to change or their view's visibility is not the one the
     * window was last sent with.
     */
    static void reconcileOverlayWindows(Context context, View pendingView, WindowManager.LayoutParams pendingLp) {
        java.util.List<OverlayWindow> windows;
        synchronized (OVERLAY_WINDOWS) {
            windows = new java.util.ArrayList<>(OVERLAY_WINDOWS.values());
        }
        int count = windows.size();
        View[] views = new View[count];
        WindowManager.LayoutParams[] params = new WindowManager.LayoutParams[count];
        boolean[] notTouchable = new boolean[count];
        boolean[] empty = new boolean[count];
        int passthroughWindows = 0;
        for (int i = 0; i < count; i++) {
            OverlayWindow window = windows.get(i);
            View view = window.view.get();
            if (view == null) continue;
            ViewGroup.LayoutParams rawLp = (view == pendingView && pendingLp != null) ? pendingLp : view.getLayoutParams();
            if (!isOverlayParams(rawLp)) continue;
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
            if (Math.abs(lp.alpha - window.appliedAlpha) > ALPHA_EPSILON) {
                // Zalo changed the alpha itself since we last set it: follow its request.
                window.requestedAlpha = sanitizeRequestedAlpha(lp.alpha);
            }
            boolean present = view == pendingView || view.isAttachedToWindow();
            views[i] = view;
            params[i] = lp;
            notTouchable[i] = (effectiveOverlayFlags(view, lp) & FLAG_NOT_TOUCHABLE) != 0;
            // A resting bubble window shows nothing itself: its copy is in the touch window.
            empty[i] = notTouchable[i] && (MiniChatRestMode.keepsTransparent(view) || drawsNothing(view));
            if (present && notTouchable[i] && !empty[i] && window.requestedAlpha > 0.0f) {
                passthroughWindows++;
            }
        }
        float budget = passthroughAlphaBudget(resolveMaxObscuringOpacity(context), passthroughWindows);
        int sdkInt = Build.VERSION.SDK_INT;
        for (int i = 0; i < count; i++) {
            View view = views[i];
            if (view == null) continue;
            OverlayWindow window = windows.get(i);
            WindowManager.LayoutParams lp = params[i];
            float target = resolveOverlayWindowAlpha(sdkInt, window.requestedAlpha, notTouchable[i], empty[i], budget);
            boolean attached = view != pendingView && view.isAttachedToWindow();
            boolean visibilityChanged = attached && window.sentVisibility != view.getVisibility();
            if (Math.abs(lp.alpha - target) <= ALPHA_EPSILON) {
                window.appliedAlpha = lp.alpha;
                if (!visibilityChanged) continue;
            } else {
                lp.alpha = target;
                window.appliedAlpha = target;
            }
            if (attached) {
                sendWindowUpdate(window, view, lp);
            }
        }
    }

    /** Sanitizes a Mini Chat overlay {@link WindowManager.LayoutParams} in-place. */
    public static void sanitizeOverlayLayoutParams(Context context, View view, WindowManager.LayoutParams lp) {
        if (lp == null || !isOverlayWindowType(lp.type)) return;
        if (view == null) {
            // Remember Zalo's own alpha before the cap below, so the window can return to it later.
            synchronized (OVERLAY_WINDOWS) {
                if (!PENDING_REQUESTED_ALPHA.containsKey(lp)) {
                    PENDING_REQUESTED_ALPHA.put(lp, lp.alpha);
                }
            }
        }
        boolean isVisible = (view == null || view.getVisibility() == View.VISIBLE);
        boolean isEmptyProxy = isTransparentEmptyProxyView(view);
        float maxOpacity = resolveMaxObscuringOpacity(context);
        int[] fwh = { lp.flags, lp.width, lp.height };
        float[] alphaArr = { lp.alpha };
        // Restore/compute safeFlags BEFORE updating ACTIVE_PASSTHROUGH_OVERLAYS so a touchable
        // floating chat transitioning Hide->Show does not pollute the stacked passthrough counter.
        applyOverlaySanitization(view, Build.VERSION.SDK_INT, maxOpacity, isVisible, isEmptyProxy, fwh, alphaArr);
        boolean isPassthrough = isVisible && !isEmptyProxy && (fwh[0] & FLAG_NOT_TOUCHABLE) != 0;
        int passthroughCount = 1;
        if (view != null) {
            synchronized (ACTIVE_PASSTHROUGH_OVERLAYS) {
                if (isPassthrough) {
                    ACTIVE_PASSTHROUGH_OVERLAYS.put(view, Boolean.TRUE);
                    passthroughCount = Math.max(1, ACTIVE_PASSTHROUGH_OVERLAYS.size());
                } else {
                    ACTIVE_PASSTHROUGH_OVERLAYS.remove(view);
                }
            }
        }
        if (isPassthrough && passthroughCount > 1) {
            float effectiveOpacityCap = computeStackedOverlayOpacityCap(maxOpacity, passthroughCount);
            alphaArr[0] = computeSafeOverlayAlpha(
                Build.VERSION.SDK_INT, alphaArr[0], effectiveOpacityCap, true, true, false
            );
        }
        lp.flags = fwh[0];
        lp.width = fwh[1];
        lp.height = fwh[2];
        lp.alpha = (view == null)
            ? resolveOverlayWindowAlpha(Build.VERSION.SDK_INT, alphaArr[0], (lp.flags & FLAG_NOT_TOUCHABLE) != 0,
                false, passthroughAlphaBudget(maxOpacity, 1))
            : alphaArr[0];
        if (Build.VERSION.SDK_INT >= 30) {
            Api30Cutout.upgradeShortEdgesToAlways(lp);
        }
        guardOverlayBounds(context, isVisible, lp);
    }

    /** Keeps a visible overlay on screen when the Mini Chat bounds guard is on. */
    private static void guardOverlayBounds(Context context, boolean isVisible, WindowManager.LayoutParams lp) {
        if (isVisible && context != null && WaveVZaloSuite.isMiniChatBoundsGuardEnabled(context)) {
            try {
                android.util.DisplayMetrics dm = context.getResources().getDisplayMetrics();
                if (dm != null && dm.widthPixels > 0 && dm.heightPixels > 0) {
                    int minVisiblePx = Math.max(24, Math.round(48f * dm.density));
                    int[] clamped = WaveVZaloSuite.clampOverlayCoordinates(
                        lp.x, lp.y, lp.width, lp.height, dm.widthPixels, dm.heightPixels, minVisiblePx, lp.gravity
                    );
                    lp.x = clamped[0];
                    lp.y = clamped[1];
                }
            } catch (Throwable ignored) { }
        }
    }

    private static volatile WeakReference<Context> sOverlayContextRef = new WeakReference<>(null);

    /** Captures application context at entry of Zalo's overlay LayoutParams helper before D8 reuses p0. */
    public static void rememberOverlayContext(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        sOverlayContextRef = new WeakReference<>(app != null ? app : context);
    }

    /** Hook invoked after Zalo's initial overlay LayoutParams helper finishes (D8-p0-reuse safe). */
    public static void sanitizeInitialOverlayParams(WindowManager.LayoutParams lp) {
        WeakReference<Context> ref = sOverlayContextRef;
        sanitizeOverlayLayoutParams(ref != null ? ref.get() : null, null, lp);
    }

    /** Hook invoked after Zalo's initial overlay LayoutParams helper finishes. */
    public static void sanitizeInitialOverlayParams(Context context, WindowManager.LayoutParams lp) {
        rememberOverlayContext(context);
        sanitizeOverlayLayoutParams(context, null, lp);
    }

    /**
     * Applies flags, tracking and the shared opacity budget to {@code view} before a WindowManager
     * call. A failure here is logged and never stops Zalo's own call. The caller passes the result
     * to {@link #restoreZaloParams} once the call returns.
     */
    private static SentParams prepareOverlayWindow(ViewManager manager, View view, WindowManager.LayoutParams lp) {
        SentParams sent = null;
        try {
            attachDetachCleanupListener(view);
            sent = applyWindowPolicy(view, lp);
            OverlayWindow window = trackOverlayWindow(view, manager, lp);
            window.sentVisibility = view.getVisibility();
            reconcileOverlayWindows(view.getContext(), view, lp);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay policy failed", error);
        }
        return sent;
    }

    /** Stops tracking {@code view}; call before its window goes away, then {@link #rebalanceAfterRemoval}. */
    private static void releaseOverlayWindow(View view) {
        try {
            clearSavedOverlayState(view);
            untrackOverlayWindow(view);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay release failed", error);
        }
    }

    /**
     * Undoes the tracking of a failed add. A view that still has a parent is a live window from an
     * earlier add (Zalo added it twice) and stays tracked.
     */
    private static void forgetFailedAdd(View view) {
        if (view.getParent() != null) return;
        releaseOverlayWindow(view);
        rebalanceAfterRemoval(view);
    }

    /** Gives the remaining overlay windows the opacity budget {@code view}'s window no longer uses. */
    private static void rebalanceAfterRemoval(View view) {
        try {
            reconcileOverlayWindows(view.getContext(), null, null);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay rebalance failed", error);
        }
    }

    /**
     * Replaces {@link ViewManager#addView} in classes known to manage Mini Chat windows. Non-overlay
     * windows pass straight through, errors included; overlay windows get the Mini Chat policy and
     * a failed add is logged instead of crashing Zalo.
     */
    public static void safeAddOverlayView(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (!isOverlayParams(rawLp)) {
            vm.addView(view, rawLp);
            return;
        }
        if (vm == null || view == null) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        SentParams sent = prepareOverlayWindow(vm, view, lp);
        try {
            vm.addView(view, rawLp);
        } catch (Throwable error) {
            forgetFailedAdd(view);
            ZaxorLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "safeAddOverlayView failed", error);
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    private static void attachDetachCleanupListener(View view) {
        if (view == null) return;
        synchronized (DETACH_CLEANUP_REGISTERED) {
            if (Boolean.TRUE.equals(DETACH_CLEANUP_REGISTERED.get(view))) return;
            DETACH_CLEANUP_REGISTERED.put(view, Boolean.TRUE);
        }
        try {
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) { }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    clearSavedOverlayState(v);
                }
            });
        } catch (Throwable ignored) { }
    }

    /** Replaces {@link ViewManager#updateViewLayout} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeUpdateOverlayLayout(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        if (!isOverlayParams(rawLp)) {
            vm.updateViewLayout(view, rawLp);
            return;
        }
        if (vm == null || view == null) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        SentParams sent = prepareOverlayWindow(vm, view, lp);
        try {
            vm.updateViewLayout(view, rawLp);
        } catch (IllegalArgumentException detached) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored updateViewLayout on detached Mini Chat overlay", detached);
        } catch (Throwable error) {
            ZaxorLog.w(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "safeUpdateOverlayLayout failed", error);
        } finally {
            restoreZaloParams(lp, sent);
        }
    }

    /** Replaces {@link ViewManager#removeView} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeRemoveOverlayView(ViewManager vm, View view) {
        if (view == null || !isOverlayParams(view.getLayoutParams())) {
            vm.removeView(view);
            return;
        }
        if (vm == null) return;
        releaseOverlayWindow(view);
        try {
            vm.removeView(view);
        } catch (IllegalArgumentException ignored) {
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored removeView error on Mini Chat overlay", error);
        }
        rebalanceAfterRemoval(view);
    }

    /** Replaces {@link WindowManager#removeViewImmediate} in known Mini Chat managers; see {@link #safeAddOverlayView}. */
    public static void safeRemoveOverlayViewImmediate(WindowManager wm, View view) {
        if (view == null || !isOverlayParams(view.getLayoutParams())) {
            wm.removeViewImmediate(view);
            return;
        }
        if (wm == null) return;
        releaseOverlayWindow(view);
        try {
            wm.removeViewImmediate(view);
        } catch (IllegalArgumentException ignored) {
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Ignored removeViewImmediate error on Mini Chat overlay", error);
        }
        rebalanceAfterRemoval(view);
    }

    /**
     * Replaces {@link ViewManager#addView} in every other Zalo class. Overlay windows get the same
     * policy as {@link #safeAddOverlayView}, but every error reaches Zalo exactly as without the patch,
     * so code that catches a failed add (for example a missing overlay permission) still sees it.
     */
    public static void addOverlayWindow(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        boolean overlay = vm != null && view != null && isOverlayParams(rawLp);
        SentParams sent = overlay ? prepareOverlayWindow(vm, view, (WindowManager.LayoutParams) rawLp) : null;
        try {
            vm.addView(view, rawLp);
        } catch (RuntimeException | Error error) {
            if (overlay) forgetFailedAdd(view);
            throw error;
        } finally {
            if (overlay) restoreZaloParams((WindowManager.LayoutParams) rawLp, sent);
        }
    }

    /** Replaces {@link ViewManager#updateViewLayout} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void updateOverlayWindow(ViewManager vm, View view, ViewGroup.LayoutParams rawLp) {
        boolean overlay = vm != null && view != null && isOverlayParams(rawLp);
        SentParams sent = overlay ? prepareOverlayWindow(vm, view, (WindowManager.LayoutParams) rawLp) : null;
        try {
            vm.updateViewLayout(view, rawLp);
        } finally {
            if (overlay) restoreZaloParams((WindowManager.LayoutParams) rawLp, sent);
        }
    }

    /** Replaces {@link ViewManager#removeView} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void removeOverlayWindow(ViewManager vm, View view) {
        boolean overlay = vm != null && view != null && isOverlayParams(view.getLayoutParams());
        if (overlay) releaseOverlayWindow(view);
        try {
            vm.removeView(view);
        } finally {
            if (overlay) rebalanceAfterRemoval(view);
        }
    }

    /** Replaces {@link WindowManager#removeViewImmediate} in every other Zalo class; see {@link #addOverlayWindow}. */
    public static void removeOverlayWindowImmediate(WindowManager wm, View view) {
        boolean overlay = wm != null && view != null && isOverlayParams(view.getLayoutParams());
        if (overlay) releaseOverlayWindow(view);
        try {
            wm.removeViewImmediate(view);
        } finally {
            if (overlay) rebalanceAfterRemoval(view);
        }
    }

    /**
     * Drop-in replacement for {@link View#setVisibility(int)} on Mini Chat overlay roots so hiding
     * the floating chat immediately enforces passthrough flags and zero alpha on WindowManager.
     */
    public static void setOverlayVisibilityAndSync(View view, int visibility) {
        if (view == null) return;
        view.setVisibility(visibility);
        ViewGroup.LayoutParams rawLp = view.getLayoutParams();
        if (!isOverlayParams(rawLp)) return;
        WindowManager.LayoutParams lp = (WindowManager.LayoutParams) rawLp;
        Context ctx = view.getContext();
        try {
            OverlayWindow window = trackOverlayWindow(view, null, lp);
            reconcileOverlayWindows(ctx, view, lp);
            if (ctx != null && view.isAttachedToWindow()) {
                sendWindowUpdate(window, view, lp);
            }
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat overlay visibility sync failed", error);
        }
    }

    private static final class Api31InputManager {
        static float getMaxObscuringOpacity(Context context) {
            InputManager im = (InputManager) context.getSystemService(Context.INPUT_SERVICE);
            return im != null ? im.getMaximumObscuringOpacityForTouch() : DEFAULT_MAX_OBSCURING_OPACITY;
        }
    }

    private static final class Api30Insets {
        /** Height of the soft keyboard over the bottom of {@code view}'s window, or 0. */
        static int imeBottom(View view) {
            android.view.WindowInsets insets = view.getRootWindowInsets();
            return insets != null ? insets.getInsets(android.view.WindowInsets.Type.ime()).bottom : 0;
        }
    }

    private static final class Api30Cutout {
        static void upgradeShortEdgesToAlways(WindowManager.LayoutParams lp) {
            if (lp.layoutInDisplayCutoutMode == CUTOUT_SHORT_EDGES) {
                lp.layoutInDisplayCutoutMode = CUTOUT_ALWAYS;
            }
        }
    }

    /** Replaced at patch time with the mode field name on {@code CameraInputParams}. */
    private static String cameraModeFieldName() {
        return "";
    }

    /** Replaced at patch time with the editor-only mode array field name on {@code ZaloCameraView}. */
    private static String editorModesFieldName() {
        return "";
    }

    public static void registerMiniChatReceiver(Context context, BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            context.registerReceiver(receiver, filter);
        }
    }

    public static boolean canObservePosture(Context context) {
        boolean allowed = Build.VERSION.SDK_INT < 31 || context.isUiContext();
        if (!allowed) ZaxorLog.i(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, "Skipping posture listener for non-UI context");
        return allowed;
    }

    /**
     * Android 11+ restricts live camera hardware access from background overlay services
     * ({@code MiniChatService}) when the app has no top-resumed foreground Activity. Gallery
     * photo/video editor modes ({@code editorModes}, normally 4 and 5) do not open the camera
     * hardware and should stay inside the mini chat overlay.
     */
    static boolean shouldRedirectCamera(int sdkInt, String viewClassName, int cameraMode, int[] editorModes) {
        if (sdkInt < 30 || !ZALO_CAMERA_VIEW_CLASS.equals(viewClassName)) return false;
        if (editorModes != null) {
            for (int editorMode : editorModes) {
                if (editorMode == cameraMode) return false;
            }
        }
        return true;
    }

    /**
     * Called from mini chat's view router before opening a view. Returns a cloned {@link Bundle}
     * when a live {@code ZaloCameraView} capture/video request should be redirected to the main
     * foreground Activity, or {@code null} to let the overlay handle the view itself.
     */
    public static Bundle prepareCameraRedirectBundle(Class<?> viewClass, Bundle bundle) {
        if (Build.VERSION.SDK_INT < 30 || viewClass == null) return null;
        String viewClassName = viewClass.getName();
        if (!ZALO_CAMERA_VIEW_CLASS.equals(viewClassName)) return null;

        int cameraMode = readCameraMode(bundle);
        int[] editorModes = readEditorModes(viewClass);
        if (!shouldRedirectCamera(Build.VERSION.SDK_INT, viewClassName, cameraMode, editorModes)) {
            return null;
        }
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Redirecting mini chat camera to main activity mode=" + cameraMode
        );
        return bundle != null ? new Bundle(bundle) : new Bundle();
    }

    /**
     * Launches the redirected camera Intent from the mini chat context with
     * {@link Intent#FLAG_ACTIVITY_NEW_TASK}. That context is Zalo's application, whose
     * {@code startActivity} also collapses Mini Chat, so the Intent goes through its base context:
     * Mini Chat stays open and Zalo only hides it once the camera activity starts. Returns
     * {@code false} if launching fails so the caller can fall back without crashing.
     */
    public static boolean launchRedirectIntent(Context context, Intent intent) {
        if (context == null || intent == null) return false;
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            starterContext(context).startActivity(intent);
            cameraRedirectAt = SystemClock.uptimeMillis();
            return true;
        } catch (Throwable error) {
            ZaxorLog.w(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Failed to redirect mini chat camera to main activity",
                error
            );
            return false;
        }
    }

    /**
     * Called in Zalo's "activity started" tracker, right before it collapses Mini Chat to its bubble.
     * The tracker first hides Mini Chat, then collapses it, whenever a Zalo activity starts. Returns
     * {@code true} once for the start of the camera that Mini Chat just redirected to the main
     * activity, so Mini Chat is only hidden behind the camera and comes back on the same chat.
     */
    public static boolean keepMiniChatOpenBehindCamera() {
        // Any other activity start collapses Mini Chat again.
        miniChatBehindCamera = false;
        long launchedAt = cameraRedirectAt;
        if (launchedAt == 0L) return false;
        cameraRedirectAt = 0L;
        if (SystemClock.uptimeMillis() - launchedAt > CAMERA_START_WINDOW_MS) return false;
        miniChatBehindCamera = true;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Keeping Mini Chat open behind the camera"
        );
        return true;
    }

    /**
     * Called from Zalo's "activity stopped" tracker when its own check finds the app still in the
     * foreground. That check uses {@code getRunningTasks(1)}, which returns only Zalo's own tasks
     * that still have an activity that is not finishing. Closing the camera that Mini Chat
     * redirected to the main activity finishes Zalo's last task, so the list is empty and Zalo
     * takes the app for still in the foreground: it never marks the app stopped and never shows
     * Mini Chat again. Returns {@code true} in exactly that case, so the tracker does everything it
     * does when the app leaves the foreground.
     */
    public static boolean leftForegroundByClosingLastTask(Activity activity) {
        if (activity == null || !activity.isFinishing() || !closesLastTask(activity)) return false;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Zalo's last task closed: the app left the foreground"
        );
        return true;
    }

    /**
     * Called first in Zalo's activity {@code onPause()}. Zalo shows Mini Chat again only once the
     * closed camera has stopped, after its close animation, so the home screen shows in between.
     * Returns {@code true} once, when the camera Mini Chat is open behind starts closing Zalo's last
     * task, so the patch shows Mini Chat right away and the camera closes underneath it. Zalo's
     * "activity stopped" tracker still marks the app stopped once the camera has stopped.
     */
    public static boolean showMiniChatAsCameraCloses(Activity activity) {
        if (!miniChatBehindCamera || activity == null || !activity.isFinishing()) return false;
        miniChatBehindCamera = false;
        if (!closesLastTask(activity)) return false;
        ZaxorLog.i(
            Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
            TAG,
            "Camera closing: showing Mini Chat"
        );
        hideCameraOnceMiniChatDraws(activity);
        return true;
    }

    /**
     * The launcher's close animation shrinks the camera into Zalo's icon under Mini Chat, and it shows
     * through the parts of Mini Chat's full-screen window that are transparent: the status bar and the
     * row of chat heads. Once Mini Chat has drawn over the closing camera, make the camera's window
     * transparent, so the home screen shows there instead. Waiting for Mini Chat's second frame keeps
     * the camera until Mini Chat is on screen; the launcher draws under it by then.
     */
    private static void hideCameraOnceMiniChatDraws(Activity camera) {
        try {
            if (Build.VERSION.SDK_INT < 29 || camera.isInMultiWindowMode()) return;
            View host = attachedMiniChatHost();
            if (host == null) return;
            long closingAt = SystemClock.uptimeMillis();
            WeakReference<Activity> cameraRef = new WeakReference<>(camera);
            WeakReference<View> hostRef = new WeakReference<>(host);
            afterNextFrame(host, () -> {
                View drawn = hostRef.get();
                if (drawn == null) return;
                afterNextFrame(drawn, () -> hideClosingCamera(cameraRef.get(), hostRef.get(), closingAt));
                drawn.invalidate();
            });
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not wait for Mini Chat to hide the closing camera",
                error
            );
        }
    }

    /**
     * Makes the closing {@code camera}'s window transparent while Mini Chat's window {@code host} is
     * shown over it. Returns whether it did.
     */
    static boolean hideClosingCamera(Activity camera, View host, long closingAt) {
        try {
            if (camera == null || host == null) return false;
            if (!camera.isFinishing() || camera.isDestroyed()) return false;
            long sinceClosing = SystemClock.uptimeMillis() - closingAt;
            if (sinceClosing > CAMERA_HIDE_WINDOW_MS) return false;
            if (!host.isAttachedToWindow() || !host.isShown()) return false;
            ViewGroup.LayoutParams hostParams = host.getLayoutParams();
            if (!(hostParams instanceof WindowManager.LayoutParams)
                || ((WindowManager.LayoutParams) hostParams).alpha <= 0.0f) {
                return false;
            }
            Window window = camera.getWindow();
            if (window == null) return false;
            WindowManager.LayoutParams params = window.getAttributes();
            if (params.alpha <= 0.0f) return false;
            params.alpha = 0.0f;
            window.setAttributes(params);
            ZaxorLog.i(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Camera hidden behind Mini Chat " + sinceClosing + " ms after it started closing"
            );
            return true;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not hide the closing camera",
                error
            );
            return false;
        }
    }

    /** Mini Chat's full-screen window, if Zalo has added it. */
    private static View attachedMiniChatHost() {
        synchronized (OVERLAY_WINDOWS) {
            for (View view : OVERLAY_WINDOWS.keySet()) {
                if (view != null && view.isAttachedToWindow() && MiniChatRestMode.isHost(view)) return view;
            }
        }
        return null;
    }

    /** Waits for a window's next frame; replaced in tests. */
    interface FrameWaiter {
        /** Runs {@code action} on the main thread once {@code view}'s window has submitted its next frame. */
        void afterNextFrame(View view, Runnable action);
    }

    static void setFrameWaiterForTest(FrameWaiter waiter) {
        frameWaiterForTest = waiter;
    }

    private static void afterNextFrame(View view, Runnable action) {
        FrameWaiter waiter = frameWaiterForTest;
        if (waiter != null) {
            waiter.afterNextFrame(view, action);
        } else {
            Api29FrameCommit.afterNextFrame(view, action);
        }
    }

    /** Android 10+ frame callbacks, kept apart so older devices never load them. */
    private static final class Api29FrameCommit {
        static void afterNextFrame(View view, Runnable action) {
            view.getViewTreeObserver().registerFrameCommitCallback(() -> {
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    action.run();
                } else {
                    view.post(action);
                }
            });
        }
    }

    /** Whether no task of Zalo's is left once {@code activity}, which is finishing, is gone. */
    private static boolean closesLastTask(Activity activity) {
        try {
            ActivityManager manager = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return false;
            @SuppressWarnings("deprecation")
            List<ActivityManager.RunningTaskInfo> tasks = manager.getRunningTasks(1);
            return lastTaskClosed(true, tasks);
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not check Zalo's running tasks",
                error
            );
            return false;
        }
    }

    static Context starterContext(Context context) {
        if (context instanceof ContextWrapper) {
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base != null) return base;
        }
        return context;
    }

    static boolean lastTaskClosed(boolean finishing, List<?> runningTasks) {
        return finishing && (runningTasks == null || runningTasks.isEmpty());
    }

    @SuppressWarnings("deprecation")
    private static int readCameraMode(Bundle bundle) {
        if (bundle == null) return 0;
        String fieldName = cameraModeFieldName();
        if (fieldName.isEmpty()) return 0;
        try {
            Parcelable params = bundle.getParcelable(EXTRA_INPUT_PARAMS);
            if (params == null) return 0;
            Field field;
            if (!cameraModeFieldResolved) {
                Field resolved = params.getClass().getDeclaredField(fieldName);
                resolved.setAccessible(true);
                cachedCameraModeField = resolved;
                cameraModeFieldResolved = true;
                field = resolved;
            } else {
                field = cachedCameraModeField;
            }
            return field != null ? field.getInt(params) : 0;
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(
                Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                TAG,
                "Could not read mini chat camera mode",
                error
            );
            return 0;
        }
    }

    private static int[] readEditorModes(Class<?> viewClass) {
        int[] modes = cachedEditorModes;
        if (modes != null) return modes;
        String fieldName = editorModesFieldName();
        if (!fieldName.isEmpty()) {
            try {
                Field field = viewClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(null);
                if (value instanceof int[]) {
                    int[] resolved = (int[]) value;
                    cachedEditorModes = resolved;
                    return resolved;
                }
            } catch (Throwable error) {
                ZaxorLog.swallowedOnce(
                    Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES,
                    TAG,
                    "Could not read camera editor modes",
                    error
                );
            }
        }
        cachedEditorModes = DEFAULT_EDITOR_MODES;
        return DEFAULT_EDITOR_MODES;
    }
}
