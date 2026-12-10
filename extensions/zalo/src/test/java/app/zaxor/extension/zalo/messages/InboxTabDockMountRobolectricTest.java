package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.zing.zalo.zdesign.component.tab.ZdsTabBar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * The inbox tab dock ("Tất cả / Ưu tiên / Khác / …") is attached at the end of
 * {@code MessagesView}'s onCreateView. On Zalo 26.12.01 the "Ưu tiên | Khác" row is not built yet
 * at that point: it sits behind {@code ViewStub stub_conversation_label_tab}, which
 * {@code MessagesView.x7()} inflates later (on resume), then brings to the front. Before this fix
 * the dock could never find the row, so it always fell back to a strip at the top of
 * {@code layout_container}; Zalo's opaque row was then drawn over it, and only Zalo's
 * hide-on-scroll animation (which slides that row up) uncovered it.
 *
 * <p>The dock does not take the row's place: Zalo still splits the list by the tab picked in that
 * row and opens its filter from the row's funnel, so the row has to stay usable. The dock's strip
 * sits right under the row instead, and follows it when Zalo slides it away.
 *
 * <p>{@code MessagesView.J7} pads the list for the row on every resume and tab switch, and
 * {@code E7} zeroes that padding when the row goes away. The patch routes both through
 * {@link InboxFilter#zaloSetsListPadding} and {@link InboxFilter#zaloListTopPadding}, which keep
 * the strip's room in the padding; the fake Zalo calls below do the same.
 *
 * <p>The fake views below copy the parts of {@code messageslist.xml} and
 * {@code layout_conversation_label_tab.xml} the dock reads. Zalo's view ids do not exist in a
 * test, so the views are built with a context whose resources resolve the id names it looks up.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w400dp-h800dp-xxhdpi")
public class InboxTabDockMountRobolectricTest {
    private static final String BAR_TAG = "zaxor-inbox-filter-bar";
    private static final Map<String, Integer> IDS = new HashMap<>();

    private static int id(String name) {
        Integer known = IDS.get(name);
        if (known == null) {
            known = View.generateViewId();
            IDS.put(name, known);
        }
        return known;
    }

    /** Resolves Zalo's id names to ids made up for the test, like Zalo's own resources would. */
    private static final class ZaloIds extends ContextWrapper {
        private final Resources resources;
        private final String packageName;

        ZaloIds(Context base) {
            this(base, null);
        }

        /**
         * With a package name, a Clone package build: the app gets that package name, while its
         * resource table keeps {@code com.zing.zalo}, so ids resolve only under Zalo's own name.
         */
        @SuppressWarnings("deprecation")
        ZaloIds(Context base, String packageName) {
            super(base);
            this.packageName = packageName;
            Resources real = base.getResources();
            resources = new Resources(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration()) {
                @Override
                public int getIdentifier(String name, String defType, String defPackage) {
                    boolean zalosTable = packageName == null || "com.zing.zalo".equals(defPackage);
                    Integer known = "id".equals(defType) && zalosTable ? IDS.get(name) : null;
                    return known != null ? known : super.getIdentifier(name, defType, defPackage);
                }
            };
        }

        @Override
        public Resources getResources() {
            return resources;
        }

        @Override
        public String getPackageName() {
            return packageName != null ? packageName : super.getPackageName();
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private Context context;
    private FrameLayout root;
    private FrameLayout container;
    private ViewStub stub;
    private RecyclerView list;
    /** Set when Zalo's row is inflated. */
    private ViewGroup row;
    private ZdsTabBar tabs;

    @Before
    public void setUp() {
        IDS.clear();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        context = new ZaloIds(activity);
    }

    @After
    public void tearDown() {
        if (controller != null) controller.pause().stop().destroy();
    }

    /**
     * Builds {@code messageslist}'s {@code layout_container}: the label-row stub first, then the
     * conversation list, attaches the dock the way the onCreateView hook does, and shows it.
     */
    private void openMessagesTab() {
        root = new FrameLayout(context);
        container = new FrameLayout(context);
        container.setId(id("layout_container"));
        stub = new ViewStub(context);
        stub.setId(id("stub_conversation_label_tab"));
        stub.setLayoutResource(android.R.layout.simple_list_item_1);
        stub.setLayoutInflater(new LayoutInflater(context) {
            @Override
            public LayoutInflater cloneInContext(Context newContext) {
                return this;
            }

            @Override
            public View inflate(int resource, ViewGroup parent, boolean attachToRoot) {
                return buildLabelRow();
            }
        });
        container.addView(stub, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list = new RecyclerView(context);
        list.setId(id("recycler_view_msgList"));
        container.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(container, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        InboxFilter.attachFilterBar(root);
        activity.setContentView(root);
        frame();
    }

    /** {@code layout_conversation_label_tab}: tab bar on the left (weight 6), funnel on the right (weight 4). */
    private ViewGroup buildLabelRow() {
        LinearLayout labelRow = new LinearLayout(context);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setMinimumHeight(dp(44));
        labelRow.setBackground(new ColorDrawable(0xFF1B1C1F));
        FrameLayout left = new FrameLayout(context);
        tabs = new ZdsTabBar(context);
        left.addView(tabs, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        labelRow.addView(left, new LinearLayout.LayoutParams(0, dp(44), 6f));
        LinearLayout right = new LinearLayout(context);
        ImageView funnel = new ImageView(context);
        right.addView(funnel, new LinearLayout.LayoutParams(dp(24), dp(24)));
        labelRow.addView(right, new LinearLayout.LayoutParams(0, dp(44), 4f));
        row = labelRow;
        return labelRow;
    }

    /**
     * {@code MessagesView.J7()} as patched: shows the row and pads the list for it unless Zalo's
     * own padding already matches the row's height.
     */
    private void zaloJ7() {
        row.setVisibility(View.VISIBLE);
        if (InboxFilter.zaloListTopPadding(list) != dp(44)) {
            InboxFilter.zaloSetsListPadding(list, list.getPaddingLeft(), dp(44),
                list.getPaddingRight(), list.getPaddingBottom());
        }
    }

    /** {@code MessagesView.E7()} as patched: hides the row and zeroes Zalo's padding for it. */
    private void zaloE7() {
        row.setVisibility(View.GONE);
        InboxFilter.zaloSetsListPadding(list, list.getPaddingLeft(), 0,
            list.getPaddingRight(), list.getPaddingBottom());
    }

    /** What {@code MessagesView.x7()} and {@code J7()} do when the row is first needed. */
    private void zaloShowsLabelRow() {
        stub.inflate();
        row.bringToFront();
        zaloJ7();
        frame();
    }

    /** What Zalo does when both of its label features are turned off: E7, then back to the top. */
    private void zaloHidesLabelRow() {
        zaloE7();
        list.zaloScrollsToTop();
        frame();
    }

    /** What {@code J7()} does when one of the features is turned back on (the row is reused). */
    private void zaloShowsLabelRowAgain() {
        zaloJ7();
        list.zaloScrollsToTop();
        frame();
    }

    /** What Zalo's hide-on-scroll animation (MessagesView.R6/S6) does to the row. */
    private void zaloSlidesLabelRowBy(int dpUp) {
        row.setTranslationY(-dp(dpUp));
        frame();
    }

    @Test
    public void dockSitsUnderZalosRowOnceZaloBuildsIt() {
        openMessagesTab();
        zaloShowsLabelRow();

        View strip = theOnlyStrip();
        assertSame(container, strip.getParent());
        assertTrue(theOnlyDock().isShown());
        assertEquals("the strip starts where Zalo's row ends", dp(44), top(strip));
        assertEquals("the list is padded for Zalo's row and the strip",
            dp(44) + stripRoom(), list.getPaddingTop());
        assertTrue("Zalo's own tabs stay where they were", tabs.isShown());
        assertTrue(((View) tabs.getParent()).getWidth() > 0);
    }

    @Test
    public void dockFollowsZalosRowWhenZaloSlidesItAway() {
        openMessagesTab();
        zaloShowsLabelRow();

        zaloSlidesLabelRowBy(20);
        assertEquals(dp(24), top(theOnlyStrip()));

        zaloSlidesLabelRowBy(44);
        assertEquals("with the row slid away the strip is at the top", 0, top(theOnlyStrip()));
        assertTrue(theOnlyDock().isShown());

        zaloSlidesLabelRowBy(0);
        assertEquals(dp(44), top(theOnlyStrip()));
    }

    @Test
    public void dockMovesUpWhenZaloHidesItsRowAndBackWhenItShowsIt() {
        openMessagesTab();
        zaloShowsLabelRow();
        zaloHidesLabelRow();

        assertEquals(0, top(theOnlyStrip()));
        assertTrue(theOnlyDock().isShown());
        assertEquals("Zalo zeroes the padding; the strip still needs its own",
            stripRoom(), list.getPaddingTop());

        zaloShowsLabelRowAgain();

        assertEquals(dp(44), top(theOnlyStrip()));
        assertEquals(dp(44) + stripRoom(), list.getPaddingTop());
    }

    @Test
    public void turningTheDockOffLeavesZalosPaddingForItsRow() {
        openMessagesTab();
        zaloShowsLabelRow();

        InboxFilter.setEnabled(context, false);
        frame();

        assertEquals(View.GONE, theOnlyStrip().getVisibility());
        assertEquals("Zalo's own padding for its row", dp(44), list.getPaddingTop());

        InboxFilter.setEnabled(context, true);
        frame();

        assertTrue(theOnlyDock().isShown());
        assertEquals(dp(44), top(theOnlyStrip()));
        assertEquals(dp(44) + stripRoom(), list.getPaddingTop());
    }

    @Test
    public void firstConversationStaysUnderTheStripWhenZaloPadsTheListAgainOnResume() {
        openMessagesTab();
        zaloShowsLabelRow();
        int firstRow = top(theOnlyStrip()) + stripRoom();
        assertEquals("the first conversation starts just under the strip", firstRow, list.firstRowTop());

        // Back from a chat, or a tap on Zalo's Ưu tiên / Khác: X7 runs J7 again, with no scroll.
        zaloJ7();
        layoutOnly();
        assertEquals("not even one layout pass with the first conversation under the strip",
            firstRow, list.firstRowTop());
        frame();

        assertEquals(dp(44) + stripRoom(), list.getPaddingTop());
        assertEquals("the first conversation must not slide under the strip",
            firstRow, list.firstRowTop());
    }

    @Test
    public void firstConversationStaysUnderTheStripWhenTheDockIsTurnedBackOn() {
        openMessagesTab();
        zaloShowsLabelRow();
        InboxFilter.setEnabled(context, false);
        frame();
        assertEquals("without the dock, under Zalo's row", dp(44), list.firstRowTop());

        InboxFilter.setEnabled(context, true);
        frame();

        assertEquals(dp(44) + stripRoom(), list.firstRowTop());
    }

    @Test
    public void listIsNeverLaidOutWithoutTheStripsRoomWhenZaloPadsIt() {
        openMessagesTab();

        stub.inflate();
        row.bringToFront();
        zaloJ7();
        layoutOnly();
        assertEquals("first layout pass after J7", dp(44) + stripRoom(), list.getPaddingTop());
        frame();

        zaloE7();
        layoutOnly();
        assertEquals("first layout pass after E7", stripRoom(), list.getPaddingTop());
        frame();

        zaloJ7();
        layoutOnly();
        assertEquals("first layout pass after J7 again", dp(44) + stripRoom(), list.getPaddingTop());
    }

    @Test
    public void stripKeepsItsRoomWhenTheListIsPaddedOutsideTheHooks() {
        openMessagesTab();
        zaloShowsLabelRow();

        // Zalo hides its row and zeroes the padding through a call the patch does not route.
        row.setVisibility(View.GONE);
        list.setPadding(list.getPaddingLeft(), 0, list.getPaddingRight(), list.getPaddingBottom());
        list.zaloScrollsToTop();
        frame();

        assertEquals(0, top(theOnlyStrip()));
        assertEquals("the strip's room comes back on top of Zalo's 0", stripRoom(), list.getPaddingTop());
        assertEquals(stripRoom(), list.firstRowTop());
        assertEquals("Zalo reads back the value it set", 0, InboxFilter.zaloListTopPadding(list));

        zaloShowsLabelRowAgain();

        assertEquals(dp(44), top(theOnlyStrip()));
        assertEquals(dp(44) + stripRoom(), list.getPaddingTop());
    }

    @Test
    public void stripWaitsForTheLayoutPassToEndBeforePaddingTheList() {
        openMessagesTab();
        zaloShowsLabelRow();

        row.setVisibility(View.GONE);
        list.setPadding(list.getPaddingLeft(), 0, list.getPaddingRight(), list.getPaddingBottom());
        layoutOnly();
        assertEquals("no padding change inside the layout pass", 0, list.getPaddingTop());

        frame();
        assertEquals(stripRoom(), list.getPaddingTop());
        assertEquals(stripRoom(), list.firstRowTop());
    }

    @Test
    public void dockSitsUnderZalosRowInACloneBuild() {
        context = new ZaloIds(activity, "com.zing.zalo.clone");
        openMessagesTab();
        zaloShowsLabelRow();

        assertEquals("the strip starts where Zalo's row ends", dp(44), top(theOnlyStrip()));
        assertTrue(theOnlyDock().isShown());
        assertEquals("the list is padded for Zalo's row and the strip",
            dp(44) + stripRoom(), list.getPaddingTop());
    }

    @Test
    public void dockStaysOnTopOfTheListWhenZaloNeverBuildsTheRow() {
        openMessagesTab();

        View strip = theOnlyStrip();
        assertSame(container, strip.getParent());
        assertEquals(0, top(strip));
        assertTrue(theOnlyDock().isShown());
        assertEquals(stripRoom(), list.getPaddingTop());
        assertNotEquals("the stub must still be there for Zalo", -1, container.indexOfChild(stub));
    }

    /** Where the strip is drawn, relative to {@code layout_container}. */
    private static int top(View view) {
        return Math.round(view.getTop() + view.getTranslationY());
    }

    private View theOnlyStrip() {
        List<View> tagged = new ArrayList<>();
        collectTagged(root, tagged);
        assertEquals("exactly one dock should be mounted", 1, tagged.size());
        return tagged.get(0);
    }

    private InboxTabDock theOnlyDock() {
        List<View> tagged = new ArrayList<>();
        collectTagged(root, tagged);
        assertEquals("exactly one dock should be mounted", 1, tagged.size());
        View bar = tagged.get(0);
        InboxTabDock dock = findDock(bar);
        assertNotNull(dock);
        return dock;
    }

    private static void collectTagged(View view, List<View> out) {
        if (BAR_TAG.equals(view.getTag())) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTagged(group.getChildAt(i), out);
        }
    }

    private static InboxTabDock findDock(View view) {
        if (view instanceof InboxTabDock) return (InboxTabDock) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                InboxTabDock hit = findDock(group.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private void frame() {
        ShadowLooper.idleMainLooper();
        for (int pass = 0; pass < 3; pass++) {
            layoutOnly();
            ShadowLooper.idleMainLooper();
        }
    }

    /** One measure and layout of the window, and its pre-draw, with no posted work run. */
    private void layoutOnly() {
        View decor = activity.getWindow().getDecorView();
        int width = activity.getResources().getDisplayMetrics().widthPixels;
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        RecyclerView.windowInLayout = true;
        try {
            decor.layout(0, 0, width, height);
        } finally {
            RecyclerView.windowInLayout = false;
        }
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
    }

    /** The strip's height plus the gap InboxFilter keeps above the first conversation. */
    private int stripRoom() {
        return dp(InboxTabDock.DOCK_HEIGHT_DP + 8 + InboxFilter.LIST_GAP_DP);
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
