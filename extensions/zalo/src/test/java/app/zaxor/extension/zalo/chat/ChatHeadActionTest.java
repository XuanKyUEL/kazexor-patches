package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.ViewGroup;
import org.junit.Test;

public class ChatHeadActionTest {
    @Test
    public void redirectsLivePhotoAndVideoCameraOnAndroid11Plus() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            30, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 1, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 2, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 3, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 7, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void keepsGalleryPhotoAndVideoEditorInsideMiniChat() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 4, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 5, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 9, new int[] { 4, 5, 9 }));
    }

    @Test
    public void ignoresPreAndroid11AndNonCameraViews() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            29, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, "com.zing.zalo.ui.chat.ChatView", 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, null, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void handlesNullEditorModesDefensively() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, null));
    }

    @Test
    public void passthroughMiniChatOverlayCapsAlphaOnAndroid12PlusSoSurroundingControlsStayInteractive() {
        // Minimized floating chat head: HostFrameLayout is FLAG_NOT_TOUCHABLE full-screen.
        // Android 12+ (API 31+) blocks underlying taps when alpha > maxObscuringOpacity (0.8f).
        float alphaA15 = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, true, true, false);
        assertEquals(0.8f, alphaA15, 0.001f);

        // Respects stricter OEM/system max obscuring opacity if < 0.8f
        float strictAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.6f, true, true, false);
        assertEquals(0.6f, strictAlpha, 0.001f);

        // Pre-Android 12 (API 30) retains 1.0f
        float alphaA11 = ChatHeadAction.computeSafeOverlayAlpha(
            30, 1.0f, 0.8f, true, true, false);
        assertEquals(1.0f, alphaA11, 0.001f);

        // Invisible empty touch-proxy view (sdVar when maximized) gets 0.0f alpha
        float proxyAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, true, true, true);
        assertEquals(0.0f, proxyAlpha, 0.001f);

        // Maximized active Mini Chat restores crisp 1.0f alpha when touchable again
        float activeAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 0.8f, 0.8f, false, true, false);
        assertEquals(1.0f, activeAlpha, 0.001f);

        // Hidden Mini Chat overlay drops to 0.0f alpha
        float hiddenAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, false, false, false);
        assertEquals(0.0f, hiddenAlpha, 0.001f);

        // Hidden-then-shown overlay (0.0f -> visible) restores visible opacity cleanly
        assertEquals(0.8f, ChatHeadAction.computeSafeOverlayAlpha(35, 0.0f, 0.8f, true, true, false), 0.001f);
        assertEquals(1.0f, ChatHeadAction.computeSafeOverlayAlpha(30, 0.0f, 0.8f, true, true, false), 0.001f);
        assertEquals(1.0f, ChatHeadAction.computeSafeOverlayAlpha(35, 0.0f, 0.8f, false, true, false), 0.001f);
    }

    @Test
    public void overlayFlagsEnforceNonTouchModalAndHiddenPassthrough() {
        // Hidden overlay MUST become NOT_TOUCHABLE | NOT_FOCUSABLE
        int hiddenFlags = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_NOT_TOUCH_MODAL, ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT, false);
        assertTrue((hiddenFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((hiddenFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);

        // Non-fullscreen focusable floating chat MUST include FLAG_NOT_TOUCH_MODAL so outside taps pass through
        int floatingFlags = ChatHeadAction.computeSafeOverlayFlags(0, 600, 800, true);
        assertTrue((floatingFlags & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(0, floatingFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);

        // Passthrough (NOT_TOUCHABLE) overlay must also be NOT_FOCUSABLE
        int passthroughFlags = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_NOT_TOUCHABLE, ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT, true);
        assertTrue((passthroughFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
    }

    @Test
    public void hideThenShowRestoresTouchableFlagsAndDimensionsCleanly() {
        Object viewToken = new Object();
        int[] fwh = { ChatHeadAction.FLAG_NOT_TOUCH_MODAL, 720, 960 };
        float[] alpha = { 1.0f };

        // 1) Hide active touchable Mini Chat overlay -> becomes NOT_TOUCHABLE | NOT_FOCUSABLE, alpha 0.0f
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, false, false, fwh, alpha);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
        assertEquals(0.0f, alpha[0], 0.001f);
        assertEquals(720, fwh[1]);
        assertEquals(960, fwh[2]);

        // 2) Repeated hide does NOT overwrite saved pre-hidden flags
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, false, false, fwh, alpha);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);

        // 3) Show again -> restores original touchable + focusable + NOT_TOUCH_MODAL flags, dimensions, and 1.0f alpha
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, true, false, fwh, alpha);
        assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(720, fwh[1]);
        assertEquals(960, fwh[2]);
        assertEquals(1.0f, alpha[0], 0.001f);

        // 4) Plain View touch-proxy collapses to 0x0 while hidden/not-touchable and restores on show
        Object proxyToken = new Object();
        int[] pfwh = { 0, 1080, 2400 };
        float[] palpha = { 1.0f };
        ChatHeadAction.applyOverlaySanitization(proxyToken, 35, 0.8f, false, true, pfwh, palpha);
        assertEquals(0, pfwh[1]);
        assertEquals(0, pfwh[2]);
        ChatHeadAction.applyOverlaySanitization(proxyToken, 35, 0.8f, true, true, pfwh, palpha);
        assertEquals(1080, pfwh[1]);
        assertEquals(2400, pfwh[2]);
        assertEquals(0, pfwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertEquals(1.0f, palpha[0], 0.001f);
    }

    @Test
    public void passthroughBudgetKeepsCombinedOpacityBelowTheSystemMaximum() {
        // Android 12+ combines every passthrough window of one app above a touch as
        // 1 - (1 - a1)(1 - a2)... and drops the touch when that exceeds the maximum (0.8 by default).
        for (int windows = 1; windows <= 5; windows++) {
            float alpha = ChatHeadAction.passthroughAlphaBudget(0.8f, windows);
            double combined = 1.0 - Math.pow(1.0 - alpha, windows);
            assertTrue("combined opacity " + combined + " for " + windows + " windows", combined <= 0.75 + 1e-6);
            assertTrue(alpha > 0.0f);
        }
        // A single bubble window stays clearly visible.
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(0.8f, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(0.8f, 0), 0.001f);
        // Two stacked windows (the case a per-window 0.8 cap still blocks: 1 - 0.2 * 0.2 = 0.96).
        assertEquals(0.5f, ChatHeadAction.passthroughAlphaBudget(0.8f, 2), 0.001f);
        // Stricter OEM maximum and invalid values.
        assertEquals(0.55f, ChatHeadAction.passthroughAlphaBudget(0.6f, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(Float.NaN, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(1.5f, 1), 0.001f);
    }

    @Test
    public void overlayWindowAlphaOnlyLimitsPassthroughWindowsThatDraw() {
        float budget = ChatHeadAction.passthroughAlphaBudget(0.8f, 2);
        // Touchable windows receive their own touches and keep Zalo's alpha.
        assertEquals(1.0f, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, false, false, budget), 0.001f);
        assertEquals(0.4f, ChatHeadAction.resolveOverlayWindowAlpha(37, 0.4f, false, false, budget), 0.001f);
        // Passthrough window that draws: shares the budget, never exceeds Zalo's own alpha.
        assertEquals(budget, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, true, false, budget), 0.001f);
        assertEquals(0.3f, ChatHeadAction.resolveOverlayWindowAlpha(37, 0.3f, true, false, budget), 0.001f);
        assertEquals(budget, ChatHeadAction.resolveOverlayWindowAlpha(37, Float.NaN, true, false, budget), 0.001f);
        // Passthrough window that draws nothing: alpha 0 never counts as occluding.
        assertEquals(0.0f, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, true, true, budget), 0.001f);
        // Before Android 12 there is no occlusion rule.
        assertEquals(1.0f, ChatHeadAction.resolveOverlayWindowAlpha(30, 1.0f, true, false, budget), 0.001f);
    }

    @Test
    public void requestedAlphaIsClampedToValidRange() {
        assertEquals(1.0f, ChatHeadAction.sanitizeRequestedAlpha(Float.NaN), 0.0f);
        assertEquals(1.0f, ChatHeadAction.sanitizeRequestedAlpha(3.0f), 0.0f);
        assertEquals(0.0f, ChatHeadAction.sanitizeRequestedAlpha(-1.0f), 0.0f);
        assertEquals(0.6f, ChatHeadAction.sanitizeRequestedAlpha(0.6f), 0.0f);
    }
}
