package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

/**
 * The bottom dock's glass pill must sit on the selected icon. Zalo's CustomMainTab gives the
 * selected TabMainView about 1.6x the width of the others ({@code c = (int) (q / 5.6)} for each
 * other tab and {@code d = q - 4c} for the selected one), but the icon-only dock moves every icon
 * group into an equal slot. The pill used to follow Zalo's widened tab at rest, so it was about
 * 1.44 slots wide and off-centre from its icon (except on the middle tab), and taps near the edge
 * of an icon next to the selected tab hit the selected tab's wide box.
 *
 * <p>The bar below copies the parts of Zalo's dock the indicator reads: an 810 px row of five
 * TabMainViews (144 px, and 234 px for the selected one, as Zalo sizes them for the 75% dock on a
 * 1080 px screen), each with the public fields {@code a} (label) and {@code b} (icon group holding
 * the centred {@code icon} and {@code iconActive}). Zalo's ids do not exist in a test, so Zalo's
 * views are built with a context whose resources resolve those two id names. No draw pass runs:
 * each frame is a layout pass plus the window's pre-draw.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w360dp-h800dp-xxhdpi")
public class GlassTabIndicatorDockGeometryRobolectricTest {
    private static final int TABS = 5;
    private static final int DOCK = 810;
    /** Zalo's width for a tab that is not selected. */
    private static final int NARROW = (int) (DOCK / 5.6f);
    /** Zalo's width for the selected tab. */
    private static final int WIDE = DOCK - (TABS - 1) * NARROW;
    private static final float SLOT = DOCK / (float) TABS;
    private static final int FRAME_MS = 16;

    private static final int ICON_ID = View.generateViewId();
    private static final int ICON_ACTIVE_ID = View.generateViewId();

    /**
     * Stands in for Zalo's context: its resources resolve the "icon" and "iconActive" id names,
     * and the app supports RTL like Zalo's manifest says.
     */
    private static final class ZaloContext extends ContextWrapper {
        private final Resources resources;
        private final ApplicationInfo info;

        @SuppressWarnings("deprecation")
        ZaloContext(Context base) {
            super(base);
            Resources real = base.getResources();
            resources = new Resources(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration()) {
                @Override
                public int getIdentifier(String name, String defType, String defPackage) {
                    if ("id".equals(defType) && "icon".equals(name)) return ICON_ID;
                    if ("id".equals(defType) && "iconActive".equals(name)) return ICON_ACTIVE_ID;
                    return super.getIdentifier(name, defType, defPackage);
                }
            };
            info = new ApplicationInfo(base.getApplicationInfo());
            info.flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        }

        @Override
        public Resources getResources() {
            return resources;
        }

        @Override
        public ApplicationInfo getApplicationInfo() {
            return info;
        }
    }

    /** The fields of Zalo's CustomMainTab.TabMainView the indicator reads, by name. */
    public static final class TabMainView extends FrameLayout {
        /** Zalo's label. */
        public final TextView a;
        /** Zalo's icon group. */
        public final View b;
        final ImageView icon;
        final ImageView iconActive;

        TabMainView(Context context, String label) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            RelativeLayout group = new RelativeLayout(context);
            icon = new ImageView(context);
            icon.setId(ICON_ID);
            RelativeLayout.LayoutParams iconParams =
                new RelativeLayout.LayoutParams(Math.round(28 * density), Math.round(28 * density));
            iconParams.addRule(RelativeLayout.CENTER_IN_PARENT);
            group.addView(icon, iconParams);
            iconActive = new ImageView(context);
            iconActive.setId(ICON_ACTIVE_ID);
            RelativeLayout.LayoutParams activeParams =
                new RelativeLayout.LayoutParams(Math.round(35 * density), Math.round(35 * density));
            activeParams.addRule(RelativeLayout.CENTER_IN_PARENT);
            group.addView(iconActive, activeParams);
            addView(group, new FrameLayout.LayoutParams(
                Math.round(35 * density), Math.round(35 * density), Gravity.CENTER_HORIZONTAL | Gravity.TOP));
            b = group;
            a = new TextView(context);
            a.setText(label);
            a.setTextSize(10f);
            addView(a, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM));
        }

        /** Zalo hides the plain icon of the selected tab and shows its active icon. */
        void showSelected(boolean selected) {
            icon.setVisibility(selected ? View.INVISIBLE : View.VISIBLE);
            iconActive.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
    }

    /** Only what the indicator asks the pager for. */
    public static final class Pager extends View {
        int current;

        Pager(Context context) {
            super(context);
        }

        public int getCurrentItem() {
            return current;
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private float density;

    private Pager pager;
    private LiquidGlassView pill;
    private LinearLayout row;
    private View[] tabs;
    private final List<Integer> clicks = new ArrayList<>();

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        density = activity.getResources().getDisplayMetrics().density;
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private float padX() {
        return 6f * density;
    }

    // ==================== building the dock ====================

    /** Zalo's dock: TabMainViews in a plain LinearLayout, the selected one wider. */
    private void showZaloDock(Context context, int selected, boolean rtl) {
        pager = new Pager(context);
        LinearLayout tabsRow = new LinearLayout(context);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabs = new View[TABS];
        for (int index = 0; index < TABS; index++) {
            int tab = index;
            TabMainView view = new TabMainView(context, "Tab " + index);
            view.setOnClickListener(clicked -> {
                clicks.add(tab);
                select(tab);
            });
            tabs[index] = view;
            tabsRow.addView(view, new LinearLayout.LayoutParams(NARROW, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        show(context, tabsRow, rtl);
        select(selected);
        frames(1);
    }

    /**
     * The customize dialog's preview shape: plain-View tabs with no icon group, the selected one
     * wider. Sized like Zalo's tabs so the expected bounds are exact.
     */
    private void showPreviewBar(Context context, int selected) {
        pager = new Pager(context);
        LinearLayout tabsRow = new LinearLayout(context);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabs = new View[TABS];
        for (int index = 0; index < TABS; index++) {
            View view = new View(context);
            view.setClickable(true);
            tabs[index] = view;
            tabsRow.addView(view, new LinearLayout.LayoutParams(NARROW, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        show(context, tabsRow, false);
        select(selected);
        frames(1);
    }

    private void show(Context context, LinearLayout tabsRow, boolean rtl) {
        row = tabsRow;
        FrameLayout root = new FrameLayout(context);
        if (rtl) root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.addView(pager, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        FrameLayout bar = new FrameLayout(context);
        bar.addView(tabsRow, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill = new LiquidGlassView(context);
        pill.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));
        assertNotNull(GlassTabIndicator.attach(pill, bar, pager, Color.BLACK, true));
        root.addView(pill, new FrameLayout.LayoutParams(DOCK, dp(52), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL));
        activity.setContentView(root);
    }

    /** What Zalo does when a tab is selected: that tab gets the wide width and its active icon. */
    private void select(int selected) {
        for (int index = 0; index < TABS; index++) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) tabs[index].getLayoutParams();
            params.width = index == selected ? WIDE : NARROW;
            if (tabs[index] instanceof TabMainView) ((TabMainView) tabs[index]).showSelected(index == selected);
        }
        pager.current = selected;
        row.requestLayout();
    }

    // ==================== frames and touches ====================

    /** One layout pass of the whole window, then the window's pre-draw, like a frame. */
    private void frame() {
        View decor = activity.getWindow().getDecorView();
        int width = activity.getResources().getDisplayMetrics().widthPixels;
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, width, height);
        decor.getViewTreeObserver().dispatchOnPreDraw();
    }

    /** Runs {@code count} frames 16 ms apart. */
    private void frames(int count) {
        for (int i = 0; i < count; i++) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(FRAME_MS));
            frame();
        }
    }

    /** Lets two seconds pass, longer than any settle or release hold. */
    private void settle() {
        frames(2000 / FRAME_MS);
    }

    private void touch(int action, float x) {
        long now = SystemClock.uptimeMillis();
        MotionEvent event = MotionEvent.obtain(now, now, action, x, pill.getHeight() / 2f, 0);
        pill.dispatchTouchEvent(event);
        event.recycle();
    }

    private void tap(float x) {
        touch(MotionEvent.ACTION_DOWN, x);
        ShadowSystemClock.advanceBy(Duration.ofMillis(60));
        touch(MotionEvent.ACTION_UP, x);
    }

    // ==================== geometry ====================

    private static int windowX(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        return location[0];
    }

    private View drop() {
        return ((ViewGroup) pill.getChildAt(0)).getChildAt(0);
    }

    private float dropCenter() {
        View drop = drop();
        return windowX(drop) + drop.getWidth() / 2f;
    }

    private float iconCenter(int tab) {
        View icon = ((TabMainView) tabs[tab]).icon;
        return windowX(icon) + icon.getWidth() / 2f;
    }

    /** Where the icon is, as an x in the pill, for touches. */
    private float iconCenterInPill(int tab) {
        return iconCenter(tab) - windowX(pill);
    }

    private float iconLeftInPill(int tab) {
        return windowX(((TabMainView) tabs[tab]).icon) - windowX(pill);
    }

    private float iconRightInPill(int tab) {
        View icon = ((TabMainView) tabs[tab]).icon;
        return windowX(icon) + icon.getWidth() - windowX(pill);
    }

    private float slotCenter(int slot) {
        return windowX(row) + (slot + 0.5f) * SLOT;
    }

    private void assertPillOnSelectedIcon(String what, int selected) {
        assertEquals(what + ": the icon must sit in its equal slot", slotCenter(selected), iconCenter(selected), 1f);
        assertEquals(what + ": the pill must be centred on the selected icon",
            iconCenter(selected), dropCenter(), 1f);
        assertEquals(what + ": the pill must be one slot wide", SLOT - 2f * padX(), drop().getWidth(), 1f);
    }

    // ==================== tests ====================

    @Test
    public void restingPillIsSlotWideAndCentredOnAnEdgeTab() {
        for (int selected : new int[] {0, TABS - 1}) {
            showZaloDock(new ZaloContext(activity), selected, false);
            settle();
            assertEquals(WIDE, tabs[selected].getWidth());
            assertPillOnSelectedIcon("tab " + selected, selected);
        }
    }

    @Test
    public void restingPillIsSlotWideAndCentredOnTheMiddleTab() {
        showZaloDock(new ZaloContext(activity), 2, false);
        settle();
        assertEquals(WIDE, tabs[2].getWidth());
        assertPillOnSelectedIcon("tab 2", 2);
    }

    @Test
    public void pillFollowsAPagerSwipeBetweenSlots() {
        showZaloDock(new ZaloContext(activity), 1, false);
        settle();
        // A quarter of the way from tab 1 to tab 2: Zalo sizes each tab c + (d - c) * progress.
        ((LinearLayout.LayoutParams) tabs[1].getLayoutParams()).width = (int) (NARROW + (WIDE - NARROW) * 0.75f);
        ((LinearLayout.LayoutParams) tabs[2].getLayoutParams()).width = (int) (NARROW + (WIDE - NARROW) * 0.25f);
        row.requestLayout();
        settle();

        float extra1 = tabs[1].getWidth() - NARROW;
        float extra2 = tabs[2].getWidth() - NARROW;
        float position = (extra1 * 1 + extra2 * 2) / (extra1 + extra2);
        assertTrue("position " + position, position > 1.2f && position < 1.3f);
        assertEquals(windowX(row) + (position + 0.5f) * SLOT, dropCenter(), 1f);
        assertEquals(SLOT - 2f * padX(), drop().getWidth(), 1f);
    }

    @Test
    public void pillDoesNotWidenAfterATapLands() {
        showZaloDock(new ZaloContext(activity), 1, false);
        settle();

        tap(iconCenterInPill(3));
        assertEquals(Arrays.asList(3), clicks);
        settle();

        assertEquals(WIDE, tabs[3].getWidth());
        assertPillOnSelectedIcon("after the tap", 3);
    }

    @Test
    public void tapNearAnIconEdgeSelectsThatIconsTab() {
        showZaloDock(new ZaloContext(activity), 0, false);
        settle();
        float x = iconLeftInPill(1) + dp(2);
        float inRow = x + windowX(pill) - windowX(row);
        assertTrue("the tap must be inside Zalo's wide box of tab 0", inRow < tabs[0].getRight());
        tap(x);
        assertEquals("a tap on icon 1 must select tab 1", Arrays.asList(1), clicks);

        clicks.clear();
        showZaloDock(new ZaloContext(activity), TABS - 1, false);
        settle();
        x = iconRightInPill(TABS - 2) - dp(2);
        inRow = x + windowX(pill) - windowX(row);
        assertTrue("the tap must be inside Zalo's wide box of tab 4", inRow >= tabs[TABS - 1].getLeft());
        tap(x);
        assertEquals("a tap on icon 3 must select tab 3", Arrays.asList(TABS - 2), clicks);
    }

    @Test
    public void dragOverTheSelectedTabKeepsThePillSlotWide() {
        Context zalo = new ZaloContext(activity);
        showZaloDock(zalo, 2, false);
        settle();
        float start = iconCenterInPill(2);
        touch(MotionEvent.ACTION_DOWN, start);
        frames(1);
        touch(MotionEvent.ACTION_MOVE, start + ViewConfiguration.get(zalo).getScaledTouchSlop() + dp(2));
        frames(60);

        // Held still while lifted: no stretch, and at most 1.25dp of growth on each side.
        float slotDrop = SLOT - 2f * padX();
        int width = drop().getWidth();
        assertTrue("the dragged pill must stay one slot wide, was " + width,
            width >= slotDrop - 1f && width <= slotDrop + 2f * 1.25f * density + 1f);
        touch(MotionEvent.ACTION_UP, start);
    }

    @Test
    public void rtlPillAndTapsFollowTheMovedIcons() {
        showZaloDock(new ZaloContext(activity), 0, true);
        settle();
        assertTrue("Zalo's tab 0 must be laid out on the right in RTL",
            tabs[0].getLeft() > tabs[TABS - 1].getLeft());
        assertPillOnSelectedIcon("RTL tab 0", 0);

        tap(iconCenterInPill(1));
        assertEquals("a tap on icon 1 must select tab 1", Arrays.asList(1), clicks);
        settle();
        assertPillOnSelectedIcon("RTL tab 1", 1);
    }

    @Test
    public void weightedGeometryIsKeptWhenZaloIdsDoNotResolve() {
        // A Clone build: Zalo's ids are not found under the package name, so the icons stay in
        // Zalo's own tabs and the pill must keep covering the selected (wider) tab.
        showZaloDock(activity, 1, false);
        settle();
        for (View tab : tabs) assertEquals(0f, ((TabMainView) tab).b.getTranslationX(), 0f);
        assertEquals(WIDE - 2f * padX(), drop().getWidth(), 1f);
        assertEquals(windowX(tabs[1]) + WIDE / 2f, dropCenter(), 1f);
    }

    @Test
    public void weightedGeometryIsKeptForTheCustomizePreview() {
        showPreviewBar(new ZaloContext(activity), 3);
        settle();
        assertEquals(WIDE, tabs[3].getWidth());
        assertEquals(WIDE - 2f * padX(), drop().getWidth(), 1f);
        assertEquals(windowX(tabs[3]) + WIDE / 2f, dropCenter(), 1f);
    }
}
