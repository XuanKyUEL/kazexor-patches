// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderPrivacyBridge.java
// Java / Android API 26+ / Zero-scratch-register call-site wrappers for Privacy, Ads, Haptics & Link Sanitization

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

@SuppressWarnings("unused")
public final class TinderPrivacyBridge {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private TinderPrivacyBridge() {
    }

    // ---- Ghost Typing Indicator (Scarlet WebSocket interface) ----

    public static void sendTypingIndicator(Object service, Object indicator) {
        if (service == null || indicator == null) return;
        if (TinderHooks.shouldBlockTypingIndicator()) return;
        try {
            Method m = service.getClass().getMethod("sendTypingIndicator", indicator.getClass());
            m.invoke(service, indicator);
        } catch (Throwable e) {
            invokeByNameSingleArg(service, "sendTypingIndicator", indicator);
        }
    }

    public static void sendRoomTypingIndicator(Object service, Object indicator) {
        if (service == null || indicator == null) return;
        if (TinderHooks.shouldBlockTypingIndicator()) return;
        try {
            Method m = service.getClass().getMethod("sendRoomTypingIndicator", indicator.getClass());
            m.invoke(service, indicator);
        } catch (Throwable e) {
            invokeByNameSingleArg(service, "sendRoomTypingIndicator", indicator);
        }
    }

    public static boolean sendTypingIndicatorBool(Object service, Object indicator) {
        if (service == null || indicator == null) return false;
        if (TinderHooks.shouldBlockTypingIndicator()) return true;
        return invokeByNameSingleArgBool(service, "sendTypingIndicator", indicator);
    }

    public static boolean sendRoomTypingIndicatorBool(Object service, Object indicator) {
        if (service == null || indicator == null) return false;
        if (TinderHooks.shouldBlockTypingIndicator()) return true;
        return invokeByNameSingleArgBool(service, "sendRoomTypingIndicator", indicator);
    }

    private static boolean invokeByNameSingleArgBool(Object target, String name, Object arg) {
        try {
            Method m = target.getClass().getMethod(name, arg.getClass());
            Object res = m.invoke(target, arg);
            return (res instanceof Boolean) && (Boolean) res;
        } catch (Throwable ignored) {
        }
        try {
            for (Method m : target.getClass().getMethods()) {
                if (name.equals(m.getName()) && m.getParameterTypes().length == 1) {
                    Object res = m.invoke(target, arg);
                    return (res instanceof Boolean) && (Boolean) res;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void invokeByNameSingleArg(Object target, String name, Object arg) {
        try {
            for (Method m : target.getClass().getMethods()) {
                if (name.equals(m.getName()) && m.getParameterTypes().length == 1) {
                    m.invoke(target, arg);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Likes You Gold Upsell Modal Guard (Zero-scratch call-site wrapper) ----

    public static void showLikesYouSheetIfAllowed(Object dialogFragment, Object fragmentManager, String tag) {
        if (dialogFragment == null || fragmentManager == null) return;
        if ("likes_you_gold_upsell_bottom_sheet".equals(tag) && TinderHooks.shouldBlockLikesYouUpsell()) {
            return;
        }
        try {
            for (Method m : dialogFragment.getClass().getMethods()) {
                if ("show".equals(m.getName()) && m.getParameterTypes().length == 2
                        && m.getParameterTypes()[1] == String.class
                        && m.getParameterTypes()[0].isInstance(fragmentManager)) {
                    m.invoke(dialogFragment, fragmentManager, tag);
                    return;
                }
            }
        } catch (Throwable e) {
            TinderLogger.warn("showLikesYouSheetIfAllowed dispatch failed", e);
        }
    }

    // ---- Zero-Scratch DialogFragment Dismiss & CMP Activity Guards ----

    public static void dismissUpsellDialogIfBlocked(Object dialogFragment) {
        if (dialogFragment != null && TinderHooks.shouldBlockUpsellDialogs()) {
            dismissDialogQuietly(dialogFragment);
        }
    }

    public static void dismissRewardedVideoIfBlocked(Object dialogFragment) {
        if (dialogFragment != null && TinderHooks.shouldBlockRewardedVideo()) {
            dismissDialogQuietly(dialogFragment);
        }
    }

    public static void finishUpsellActivityIfBlocked(Activity activity) {
        if (activity == null) return;
        if (TinderHooks.shouldBlockUpsellDialogs()) {
            try {
                activity.finish();
                activity.overridePendingTransition(0, 0);
            } catch (Throwable e) {
                TinderLogger.warn("finishUpsellActivityIfBlocked failed", e);
            }
        }
    }

    private static void dismissDialogQuietly(Object dialogFragment) {
        if (dialogFragment == null) return;
        MAIN_HANDLER.post(() -> {
            try {
                Method m = dialogFragment.getClass().getMethod("dismissAllowingStateLoss");
                m.invoke(dialogFragment);
            } catch (Throwable e) {
                TinderLogger.warn("dismissDialogQuietly failed", e);
            }
        });
    }

    public static void startConsentActivityIfAllowed(Context context, Intent intent) {
        if (context == null || intent == null) return;
        boolean isFromSettings = false;
        try {
            isFromSettings = intent.getBooleanExtra("EXTRA_IS_FROM_SETTING", false);
        } catch (Throwable ignored) {
        }
        if (TinderHooks.shouldBlockConsentPrompt(isFromSettings)) {
            return;
        }
        context.startActivity(intent);
    }

    // ---- Sanitize Sharing & Copied Links (Zero-scratch call-site wrappers) ----

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        CharSequence cleaned = TinderUrlCleaner.sanitizeClipboardText(text);
        return ClipData.newPlainText(label, cleaned);
    }

    public static Intent putExtraString(Intent intent, String name, String value) {
        if (intent == null) return null;
        return intent.putExtra(name, TinderUrlCleaner.sanitizeIntentExtraString(name, value));
    }

    public static Intent putExtraCharSequence(Intent intent, String name, CharSequence value) {
        if (intent == null) return null;
        return intent.putExtra(name, TinderUrlCleaner.sanitizeIntentExtraCharSequence(name, value));
    }

    // ---- Disable Haptic Feedback (Zero-scratch call-site wrappers) ----

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null || TinderHooks.shouldBlockHaptics()) return false;
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (view == null || TinderHooks.shouldBlockHaptics()) return false;
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long milliseconds) {
        if (vibrator == null || TinderHooks.shouldBlockHaptics()) return;
        vibrator.vibrate(milliseconds);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, long[] pattern, int repeat) {
        if (vibrator == null || TinderHooks.shouldBlockHaptics()) return;
        vibrator.vibrate(pattern, repeat);
    }

    public static void vibrate(Vibrator vibrator, VibrationEffect vibe) {
        if (vibrator == null || vibe == null || TinderHooks.shouldBlockHaptics()) return;
        vibrator.vibrate(vibe);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(Vibrator vibrator, VibrationEffect vibe, AudioAttributes attributes) {
        if (vibrator == null || vibe == null || TinderHooks.shouldBlockHaptics()) return;
        vibrator.vibrate(vibe, attributes);
    }
}
