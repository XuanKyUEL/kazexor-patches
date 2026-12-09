package app.zaxor.extension.zalo.chat;

import android.graphics.Insets;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;

import java.lang.ref.WeakReference;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Edge-swipe back for the open Mini Chat where the launcher keeps the back gesture.
 *
 * <p>The open Mini Chat is a touchable overlay window, and Zalo minimizes it when the window gets
 * {@code KEYCODE_BACK}. With gesture navigation the system turns an edge swipe into a back event
 * for the focused window, but HyperOS keeps the gesture for its launcher while the home screen (or
 * a home-screen folder) is the top app, so the chat never gets it and cannot be closed by swiping.
 *
 * <p>This watches swipes that start in the system gesture area at the left or right edge of the
 * open chat window. When no back event reaches the window shortly after one, it delivers the back
 * itself: it closes the keyboard if the keyboard was open, otherwise it sends {@code KEYCODE_BACK}
 * to the window. When the system took the swipe over (the window got {@code ACTION_CANCEL}) but
 * its back event comes later than that, the late one is dropped so the chat does not go back twice.
 * Without a gesture area (button navigation) nothing changes.
 */
final class MiniChatEdgeBack {
    private static final String TAG = "ChatHeadAction";

    /** Wait for the system's own back after a swipe the window saw to its end. */
    static final long SYSTEM_BACK_WAIT_MS = 250;
    /** Wait for the system's own back after the system took the swipe over. */
    static final long TAKEN_OVER_BACK_WAIT_MS = 400;
    /** How long a late system back is dropped after this sent one. */
    static final long LATE_BACK_DROP_MS = 1500;
    /** Inward travel that makes a swipe the window saw to its end a back swipe. */
    static final float BACK_SWIPE_DP = 40.0f;
    /** Inward travel a swipe needs before the system took it over. */
    static final float TAKEN_OVER_SWIPE_DP = 12.0f;

    /** Width of the left and right gesture areas and height of the bottom one, in pixels. */
    interface GestureArea {
        int[] of(View window);
    }

    private static final GestureArea SYSTEM_GESTURE_AREA = MiniChatEdgeBack::systemGestureArea;
    private static GestureArea gestureArea = SYSTEM_GESTURE_AREA;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int LEFT = 1;
    private static final int RIGHT = 2;

    private static WeakReference<View> swipeWindow = new WeakReference<>(null);
    private static int swipeEdge;
    private static float downX;
    private static float downY;
    private static float inward;
    private static float sideways;
    private static long swipeStartedAt;
    private static boolean keyboardAtStart;

    private static long lastSystemBackAt = -1;
    private static boolean sending;
    private static boolean dropLateBack;
    private static long dropLateBackUntil;
    private static boolean loggedNoGestureArea;

    private static Runnable pending;

    private MiniChatEdgeBack() { }

    /** Every touch Zalo's Mini Chat window gets, before Zalo handles it. */
    static void onTouch(View window, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startSwipe(window, event);
                break;
            case MotionEvent.ACTION_MOVE:
                if (swipeEdge != 0) track(event);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                swipeEdge = 0;
                break;
            case MotionEvent.ACTION_UP:
                if (swipeEdge != 0) {
                    track(event);
                    endSwipe(window, false);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                if (swipeEdge != 0) endSwipe(window, true);
                break;
            default:
                break;
        }
    }

    /**
     * Every key event Zalo's Mini Chat window gets, before Zalo handles it. Returns true to drop
     * it: only a system back arriving after this already sent one for the same swipe.
     */
    static boolean onKey(View window, KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_BACK || sending) return false;
        if (dropLateBack) {
            if (SystemClock.uptimeMillis() <= dropLateBackUntil) {
                if (event.getAction() == KeyEvent.ACTION_UP) dropLateBack = false;
                log("Mini Chat edge swipe: dropped the system's late back");
                return true;
            }
            dropLateBack = false;
        }
        lastSystemBackAt = SystemClock.uptimeMillis();
        return false;
    }

    private static void startSwipe(View window, MotionEvent event) {
        swipeEdge = 0;
        if (!isOpenChat(window)) return;
        int[] area = gestureArea.of(window);
        if (area == null || (area[0] <= 0 && area[1] <= 0)) {
            if (!loggedNoGestureArea) {
                loggedNoGestureArea = true;
                log("Mini Chat edge swipe: no gesture area reported (button navigation?)");
            }
            return;
        }
        float x = event.getX();
        float y = event.getY();
        if (y >= window.getHeight() - area[2]) return;
        if (area[0] > 0 && x <= area[0]) {
            swipeEdge = LEFT;
        } else if (area[1] > 0 && x >= window.getWidth() - area[1]) {
            swipeEdge = RIGHT;
        } else {
            return;
        }
        swipeWindow = new WeakReference<>(window);
        downX = x;
        downY = y;
        inward = 0;
        sideways = 0;
        swipeStartedAt = SystemClock.uptimeMillis();
        keyboardAtStart = isKeyboardVisible(window);
    }

    private static void track(MotionEvent event) {
        inward = swipeEdge == LEFT ? event.getX() - downX : downX - event.getX();
        sideways = Math.abs(event.getY() - downY);
    }

    private static void endSwipe(View window, boolean takenOver) {
        swipeEdge = 0;
        if (window != swipeWindow.get()) return;
        float density = window.getResources().getDisplayMetrics().density;
        float needed = (takenOver ? TAKEN_OVER_SWIPE_DP : BACK_SWIPE_DP) * density;
        if (inward < needed || inward <= sideways) return;
        final long startedAt = swipeStartedAt;
        final boolean keyboard = keyboardAtStart;
        final WeakReference<View> ref = new WeakReference<>(window);
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = () -> {
            pending = null;
            backIfMissing(ref.get(), startedAt, keyboard, takenOver);
        };
        MAIN.postDelayed(pending, takenOver ? TAKEN_OVER_BACK_WAIT_MS : SYSTEM_BACK_WAIT_MS);
    }

    private static void backIfMissing(View window, long startedAt, boolean keyboard, boolean takenOver) {
        try {
            if (window == null || !isOpenChat(window)) return;
            if (lastSystemBackAt >= startedAt) {
                log("Mini Chat edge swipe: the system's back arrived");
                return;
            }
            if (keyboard) {
                // A system back closes the keyboard first; if it is already gone, something did.
                if (isKeyboardVisible(window)) {
                    InputMethodManager imm = window.getContext().getSystemService(InputMethodManager.class);
                    if (imm != null) imm.hideSoftInputFromWindow(window.getWindowToken(), 0);
                    log("Mini Chat edge swipe: no back from the system, closed the keyboard");
                }
                return;
            }
            if (takenOver) {
                dropLateBack = true;
                dropLateBackUntil = SystemClock.uptimeMillis() + LATE_BACK_DROP_MS;
            }
            sendBack(window);
            log("Mini Chat edge swipe: no back from the system, sent back"
                + (takenOver ? " (swipe taken over by the system)" : ""));
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe back failed", error);
        }
    }

    private static void sendBack(View window) {
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK, 0, 0,
            KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
            KeyEvent.FLAG_FROM_SYSTEM | KeyEvent.FLAG_VIRTUAL_HARD_KEY, InputDevice.SOURCE_KEYBOARD);
        sending = true;
        try {
            window.dispatchKeyEvent(down);
            window.dispatchKeyEvent(KeyEvent.changeTimeRepeat(
                KeyEvent.changeAction(down, KeyEvent.ACTION_UP), SystemClock.uptimeMillis(), 0));
        } finally {
            sending = false;
        }
    }

    /** True while {@code window} is Zalo's Mini Chat window with the chat open (touchable). */
    private static boolean isOpenChat(View window) {
        if (window == null || !window.isAttachedToWindow() || window.getVisibility() != View.VISIBLE) return false;
        if (!MiniChatRestMode.isHost(window)) return false;
        ViewGroup.LayoutParams raw = window.getLayoutParams();
        return raw instanceof WindowManager.LayoutParams
            && (((WindowManager.LayoutParams) raw).flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) == 0;
    }

    private static boolean isKeyboardVisible(View window) {
        if (Build.VERSION.SDK_INT < 30) return false;
        WindowInsets insets = window.getRootWindowInsets();
        return insets != null && insets.isVisible(WindowInsets.Type.ime());
    }

    private static int[] systemGestureArea(View window) {
        if (Build.VERSION.SDK_INT < 30) return null;
        WindowInsets insets = window.getRootWindowInsets();
        if (insets == null) return null;
        Insets sides = insets.getInsets(WindowInsets.Type.systemGestures());
        Insets bottom = insets.getInsets(WindowInsets.Type.mandatorySystemGestures());
        return new int[] { sides.left, sides.right, Math.max(sides.bottom, bottom.bottom) };
    }

    private static void log(String message) {
        ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, message);
    }

    // ---- tests -------------------------------------------------------------------------------

    static void setGestureAreaForTest(GestureArea area) {
        gestureArea = area != null ? area : SYSTEM_GESTURE_AREA;
    }

    static void resetForTest() {
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = null;
        swipeEdge = 0;
        swipeWindow = new WeakReference<>(null);
        lastSystemBackAt = -1;
        sending = false;
        dropLateBack = false;
        loggedNoGestureArea = false;
        gestureArea = SYSTEM_GESTURE_AREA;
    }
}
