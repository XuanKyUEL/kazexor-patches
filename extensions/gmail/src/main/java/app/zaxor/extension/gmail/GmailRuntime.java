// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailRuntime.java
// Java / Android API 26+ / Non-root Activity lifecycle, Deep-Link Hub, Bottom-Tab & Confirm-Guard Controller

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class GmailRuntime {

    private static final int MENU_ID_SETTINGS = 0x5A584701;
    private static final int MENU_ID_ACCOUNTS = 0x5A584702;
    private static final int TAG_CONFIRM_GUARD = 0x5A584722;

    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static final WeakHashMap<Activity, Long> ACCOUNT_REVISIONS = new WeakHashMap<>();
    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile int startedActivities;

    private GmailRuntime() {
    }

    /** Called from Application.onCreate() hooked by GmailSettingsMenuPatch. */
    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        GmailSettings.init(app);
        GmailLogger.installCrashGuard(app);
        if (!INSTALLED.compareAndSet(false, true)) return;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                GmailSettings.init(activity);
                ACCOUNT_REVISIONS.put(activity, GmailAccountVisibility.getRevision(activity));
                GmailWindowController.applyToActivity(activity);
                maybeHandleSettingsDeepLink(activity, activity.getIntent());
            }

            @Override
            public void onActivityStarted(Activity activity) {
                startedActivities++;
                activeActivityRef = new WeakReference<>(activity);
                GmailWindowController.applyToActivity(activity);
                GmailAppLock.enforceIfNeeded(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                activeActivityRef = new WeakReference<>(activity);
                GmailWindowController.applyToActivity(activity);
                scheduleViewTreeSync(activity);
                Long prevRev = ACCOUNT_REVISIONS.put(activity, GmailAccountVisibility.getRevision(activity));
                if (prevRev != null && prevRev != GmailAccountVisibility.getRevision(activity)
                        && !(activity instanceof GmailSettingsActivity)
                        && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.recreate();
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                startedActivities = Math.max(0, startedActivities - 1);
                if (startedActivities == 0) {
                    GmailAppLock.onAppBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
                ACCOUNT_REVISIONS.remove(activity);
            }
        });
    }

    /** Called from Gmail launcher activities' onNewIntent(Intent). */
    public static void onActivityNewIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        maybeHandleSettingsDeepLink(activity, intent);
    }

    private static void maybeHandleSettingsDeepLink(Activity activity, Intent intent) {
        if (activity == null || intent == null || activity instanceof GmailSettingsActivity) return;
        Uri data = intent.getData();
        if (data != null && "zaxor-gmail".equalsIgnoreCase(data.getScheme())) {
            openSettingsHub(activity);
        }
    }

    /** Called from SelectedAccountDisc constructor so long-pressing the avatar opens Gmail X0R Hub. */
    public static void attachAvatarLongPress(View avatarView) {
        if (avatarView == null) return;
        GmailSettings.init(avatarView.getContext());
        avatarView.setLongClickable(true);
        avatarView.setOnLongClickListener(v -> {
            Activity act = resolveActivity(v.getContext());
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            openSettingsHub(act);
            return true;
        });
    }

    /** Called from HubPreferenceActivity.onPrepareOptionsMenu(Menu). */
    public static void onPrepareSettingsMenu(Menu menu) {
        if (menu == null) return;
        if (menu.findItem(MENU_ID_SETTINGS) == null) {
            MenuItem item = menu.add(Menu.NONE, MENU_ID_SETTINGS, 0,
                    GmailI18n.t("Gmail X0R Settings", "Cài đặt Gmail X0R"));
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);
        }
        if (GmailSettings.isApplied(GmailPatchFeature.ACCOUNT_SWITCHER_VISIBILITY)
                && menu.findItem(MENU_ID_ACCOUNTS) == null) {
            MenuItem acc = menu.add(Menu.NONE, MENU_ID_ACCOUNTS, 1,
                    GmailI18n.t("Account visibility", "Ẩn/hiện tài khoản"));
            acc.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
    }

    /** Called from HubPreferenceActivity.onOptionsItemSelected(MenuItem). */
    public static boolean onSettingsMenuSelected(Activity activity, MenuItem item) {
        if (activity == null || item == null) return false;
        int id = item.getItemId();
        if (id == MENU_ID_SETTINGS) {
            openSettingsHub(activity);
            return true;
        }
        if (id == MENU_ID_ACCOUNTS) {
            GmailAccountVisibility.showDialog(activity);
            return true;
        }
        return false;
    }

    public static void openSettingsHub(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        GmailSettings.init(activity);
        try {
            if (!(activity instanceof GmailSettingsActivity)) {
                Intent i = new Intent(activity, GmailSettingsActivity.class);
                activity.startActivity(i);
                return;
            }
            new GmailSettingsDialog(activity).show();
        } catch (Throwable t) {
            try {
                new GmailSettingsDialog(activity).show();
            } catch (Throwable inner) {
                GmailLogger.warn("Failed to open Gmail X0R Hub", inner);
            }
        }
    }

    public static Activity getActiveActivity() {
        Activity a = activeActivityRef.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            return a;
        }
        return null;
    }

    public static void refreshActiveWindow() {
        Activity act = getActiveActivity();
        if (act == null) return;
        act.runOnUiThread(() -> {
            GmailWindowController.applyToActivity(act);
            scheduleViewTreeSync(act);
        });
    }

    public static Activity resolveActivity(Context context) {
        Context cur = context;
        int hops = 0;
        while (cur instanceof ContextWrapper && !(cur instanceof Activity) && hops++ < 10) {
            Context next = ((ContextWrapper) cur).getBaseContext();
            if (next == cur) break;
            cur = next;
        }
        return cur instanceof Activity ? (Activity) cur : getActiveActivity();
    }

    public static void copySensitiveToClipboard(Context ctx, String label, String text) {
        if (ctx == null || text == null) return;
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText(label == null ? "Gmail X0R" : label, text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {
        }
    }

    /** Hides/restores Gmail's bottom Mail/Chat/Spaces/Meet navigation bar cleanly inside its view tree. */
    public static void applyMeetChatTabVisibility(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        final boolean hide = GmailSettings.isFeatureActive(GmailPatchFeature.HIDE_MEET_CHAT_TABS);
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            syncBottomNavigationVisibility(decor, hide);
        });
    }

    static void syncBottomNavigationVisibility(View root, boolean hide) {
        if (!(root instanceof ViewGroup)) return;
        walkViews((ViewGroup) root, 0, v -> {
            String cls = v.getClass().getName();
            if (cls.contains("BottomNavigationView")
                    || cls.contains("NavigationBarView")
                    || cls.contains("HubBottomNavigation")) {
                int target = hide ? View.GONE : View.VISIBLE;
                if (v.getVisibility() != target) {
                    v.setVisibility(target);
                }
            }
        });
    }

    private static void scheduleViewTreeSync(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (GmailSettings.isFeatureActive(GmailPatchFeature.CONFIRM_SEND_DELETE)) {
                installActionConfirmGuards(activity, decor);
            }
        });
    }

    private static void installActionConfirmGuards(Activity activity, View root) {
        if (!(root instanceof ViewGroup)) return;
        walkViews((ViewGroup) root, 0, v -> {
            if (!v.isClickable()) return;
            String idName = resolveViewIdName(v);
            if (!"send".equals(idName) && !"delete".equals(idName)) return;
            if (Boolean.TRUE.equals(v.getTag(TAG_CONFIRM_GUARD))) return;
            v.setTag(TAG_CONFIRM_GUARD, Boolean.TRUE);
            final View.OnClickListener original = extractOnClickListener(v);
            if (original == null) return;
            final boolean isSend = "send".equals(idName);
            v.setOnClickListener(clicked -> {
                if (!GmailSettings.isFeatureActive(GmailPatchFeature.CONFIRM_SEND_DELETE)) {
                    original.onClick(clicked);
                    return;
                }
                boolean vi = GmailI18n.isVietnamese();
                new AlertDialog.Builder(activity)
                        .setTitle(isSend
                                ? (vi ? "Xác nhận gửi thư?" : "Confirm send email?")
                                : (vi ? "Xác nhận xóa thư?" : "Confirm delete?"))
                        .setMessage(isSend
                                ? (vi ? "Kiểm tra lại người nhận và tệp đính kèm trước khi gửi."
                                        : "Double-check recipients and attachments before sending.")
                                : (vi ? "Thư sẽ được chuyển vào Thùng rác."
                                        : "This conversation will be moved to Trash."))
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(isSend
                                ? (vi ? "Gửi ngay" : "Send")
                                : (vi ? "Xóa" : "Delete"), (d, w) -> original.onClick(clicked))
                        .show();
            });
        });
    }

    private static String resolveViewIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static View.OnClickListener extractOnClickListener(View v) {
        try {
            java.lang.reflect.Field infoField = View.class.getDeclaredField("mListenerInfo");
            infoField.setAccessible(true);
            Object info = infoField.get(v);
            if (info == null) return null;
            java.lang.reflect.Field clickField = info.getClass().getDeclaredField("mOnClickListener");
            clickField.setAccessible(true);
            Object listener = clickField.get(info);
            return listener instanceof View.OnClickListener ? (View.OnClickListener) listener : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private interface ViewVisitor {
        void visit(View view);
    }

    private static void walkViews(ViewGroup group, int depth, ViewVisitor visitor) {
        if (group == null || depth > 10) return;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            visitor.visit(child);
            if (child instanceof ViewGroup) {
                walkViews((ViewGroup) child, depth + 1, visitor);
            }
        }
    }
}
