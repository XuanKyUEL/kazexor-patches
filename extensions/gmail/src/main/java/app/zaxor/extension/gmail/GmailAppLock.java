// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailAppLock.java
// Java / Android API 26+ / Non-root local Biometric / Device-Credential App Lock for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.SystemClock;

import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class GmailAppLock {

    public static final int REQ_DEVICE_CREDENTIAL = 7811;

    private static volatile long lastUnlockedElapsedMs = -1L;
    private static volatile long lastBackgroundElapsedMs = -1L;
    private static final AtomicBoolean PROMPT_ACTIVE = new AtomicBoolean(false);

    private GmailAppLock() {
    }

    /** Pure policy check: returns true if app lock is required based on elapsed background duration. */
    public static boolean shouldRequireUnlock(
            boolean featureActive,
            boolean deviceSecure,
            long lastUnlockedMs,
            long lastBackgroundMs,
            long nowMs,
            int graceSeconds
    ) {
        if (!featureActive || !deviceSecure) return false;
        if (lastUnlockedMs < 0L) return true;
        if (lastBackgroundMs < 0L) return false;
        long awayMs = Math.max(0L, nowMs - lastBackgroundMs);
        return awayMs >= Math.max(0L, graceSeconds * 1000L);
    }

    public static void onAppBackgrounded() {
        lastBackgroundElapsedMs = SystemClock.elapsedRealtime();
    }

    public static void markUnlockedNow() {
        lastUnlockedElapsedMs = SystemClock.elapsedRealtime();
        lastBackgroundElapsedMs = -1L;
        PROMPT_ACTIVE.set(false);
    }

    public static void resetForTests() {
        lastUnlockedElapsedMs = -1L;
        lastBackgroundElapsedMs = -1L;
        PROMPT_ACTIVE.set(false);
    }

    public static boolean isDeviceSecure(Context ctx) {
        if (ctx == null) return false;
        try {
            KeyguardManager km = (KeyguardManager) ctx.getSystemService(Context.KEYGUARD_SERVICE);
            return km != null && km.isDeviceSecure();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void enforceIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof GmailNeedsMicrogActivity) return;
        boolean active = GmailSettings.isFeatureActive(GmailPatchFeature.BIOMETRIC_APP_LOCK);
        boolean secure = isDeviceSecure(activity);
        long now = SystemClock.elapsedRealtime();
        if (!shouldRequireUnlock(
                active,
                secure,
                lastUnlockedElapsedMs,
                lastBackgroundElapsedMs,
                now,
                GmailSettings.getLockGraceSeconds())) {
            return;
        }
        if (!PROMPT_ACTIVE.compareAndSet(false, true)) return;

        try {
            if (Build.VERSION.SDK_INT >= 30) {
                showBiometricPromptApi30(activity);
            } else {
                launchKeyguardCredentialLegacy(activity);
            }
        } catch (Throwable t) {
            PROMPT_ACTIVE.set(false);
            GmailLogger.warn("App lock prompt error", t);
        }
    }

    @SuppressWarnings("NewApi")
    private static void showBiometricPromptApi30(Activity activity) {
        int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
                | BiometricManager.Authenticators.BIOMETRIC_WEAK
                | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
        BiometricPrompt prompt = new BiometricPrompt.Builder(activity)
                .setTitle(GmailI18n.t("Unlock Gmail X0R", "Mở khóa Gmail X0R"))
                .setSubtitle(GmailI18n.t("Authenticate to view your mail", "Xác thực để xem hộp thư của bạn"))
                .setAllowedAuthenticators(authenticators)
                .build();
        CancellationSignal signal = new CancellationSignal();
        prompt.authenticate(signal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                markUnlockedNow();
            }

            @Override
            public void onAuthenticationError(int errorCode, CharSequence errString) {
                PROMPT_ACTIVE.set(false);
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    activity.moveTaskToBack(true);
                }
            }
        });
    }

    @SuppressWarnings("deprecation")
    private static void launchKeyguardCredentialLegacy(Activity activity) {
        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km == null) {
            PROMPT_ACTIVE.set(false);
            return;
        }
        Intent intent = km.createConfirmDeviceCredentialIntent(
                GmailI18n.t("Unlock Gmail X0R", "Mở khóa Gmail X0R"),
                GmailI18n.t("Authenticate to view your mail", "Xác thực để xem hộp thư của bạn")
        );
        if (intent == null) {
            PROMPT_ACTIVE.set(false);
            return;
        }
        activity.startActivityForResult(intent, REQ_DEVICE_CREDENTIAL);
    }

    public static void handleLegacyActivityResult(Activity activity, int requestCode, int resultCode) {
        if (requestCode != REQ_DEVICE_CREDENTIAL) return;
        if (resultCode == Activity.RESULT_OK) {
            markUnlockedNow();
        } else {
            PROMPT_ACTIVE.set(false);
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                activity.moveTaskToBack(true);
            }
        }
    }
}
