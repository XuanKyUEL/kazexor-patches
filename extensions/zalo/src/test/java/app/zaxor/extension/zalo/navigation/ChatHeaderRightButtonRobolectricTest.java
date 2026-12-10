package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.zing.zalo.ui.chat.actionbar.ChatViewActionBarButton;

import java.util.HashMap;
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
 * The chat glass anchors the header's right circle, and lines up the composer's right button,
 * on the rightmost header action. Zalo's {@code ZdsActionBar.getTrailingButton()} is lazy: its
 * first call creates an empty button and puts it first in the header's trailing row, and the chat
 * screen never uses that button (it appends its own {@code ChatViewActionBarButton}s). Asking for
 * it from the glass made the empty button the anchor from the next frame on, so the right circle
 * sat empty left of the real actions and the composer's gallery button was pulled onto its
 * neighbours. The fake header below creates its trailing button 1 the same way.
 *
 * <p>Zalo's view ids do not exist in a test, so the views are built with a context whose
 * resources resolve the handful of id names the glass looks up.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w400dp-h800dp-xxhdpi")
public class ChatHeaderRightButtonRobolectricTest {
    private static final Map<String, Integer> IDS = new HashMap<>();
    /** How often each id name has been resolved through {@link ZaloIds}. */
    private static final Map<String, Integer> LOOKUPS = new HashMap<>();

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

        @SuppressWarnings("deprecation")
        ZaloIds(Context base) {
            super(base);
            Resources real = base.getResources();
            resources = new Resources(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration()) {
                @Override
                public int getIdentifier(String name, String defType, String defPackage) {
                    Integer known = "id".equals(defType) ? IDS.get(name) : null;
                    if (known != null) {
                        Integer count = LOOKUPS.get(name);
                        LOOKUPS.put(name, count == null ? 1 : count + 1);
                    }
                    return known != null ? known : super.getIdentifier(name, defType, defPackage);
                }
            };
        }

        @Override
        public Resources getResources() {
            return resources;
        }
    }

    /**
     * Copies the parts of Zalo's header the glass reads. Like Zalo's, the title sits on top of a
     * vertical middle column with the subtitle (hidden until set) below it. Trailing button 1 is
     * created on the first {@link #getTrailingButton()} call and inserted first in the trailing
     * row, with the empty-text padding Zalo gives it; chat actions are appended after it.
     */
    public static final class ZdsActionBar extends LinearLayout {
        final ImageView leading;
        final TextView title;
        final TextView subtitle;
        final LinearLayout trailing;
        Button trailing1;

        public ZdsActionBar(Context context) {
            super(context);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            leading = new ImageView(context);
            addView(leading, new LayoutParams(dp(this, 48), dp(this, 48)));
            LinearLayout middle = new LinearLayout(context);
            middle.setOrientation(VERTICAL);
            title = new TextView(context);
            title.setText("My Documents");
            title.setTextSize(17f);
            middle.addView(title, new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            subtitle = new TextView(context);
            subtitle.setTextSize(13f);
            subtitle.setVisibility(GONE);
            middle.addView(subtitle, new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            addView(middle, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            trailing = new LinearLayout(context);
            trailing.setOrientation(HORIZONTAL);
            trailing.setGravity(Gravity.CENTER_VERTICAL);
            addView(trailing, new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        public View getLeadingButton() {
            return leading;
        }

        public View getMiddleTitleItem() {
            return title;
        }

        public View getMiddleSubTitleItem() {
            return subtitle;
        }

        public Button getTrailingButton() {
            if (trailing1 == null) {
                trailing1 = new Button(getContext());
                trailing1.setId(id("actionbar_btn_trailing_1"));
                trailing1.setMinWidth(0);
                trailing1.setMinimumWidth(0);
                trailing1.setPadding(dp(this, 12), 0, dp(this, 12), 0);
                trailing.addView(trailing1, 0);
            }
            return trailing1;
        }

        public void setCustomTrailingItem(View item) {
            trailing.addView(item);
        }

        ChatViewActionBarButton addChatAction() {
            ChatViewActionBarButton action = new ChatViewActionBarButton(getContext());
            action.setLayoutParams(new LinearLayout.LayoutParams(dp(this, 44), dp(this, 48)));
            setCustomTrailingItem(action);
            return action;
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private Context zalo;
    private float density;

    private FrameLayout root;
    private ZdsActionBar header;
    private ImageView gallery;

    @Before
    public void setUp() {
        // Zalo's resources always know this id name, whether or not the button exists yet. Make
        // it known here too, so a test that never creates the button still sees its lookups.
        id("actionbar_btn_trailing_1");
        LOOKUPS.clear();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        zalo = new ZaloIds(activity);
        density = activity.getResources().getDisplayMetrics().density;
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    private static int dp(View view, float value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    /** Puts a lone header, in its own wrapper, on screen. */
    private ZdsActionBar showHeader() {
        FrameLayout wrapper = new FrameLayout(zalo);
        ZdsActionBar bar = new ZdsActionBar(zalo);
        bar.setId(id("zds_action_bar"));
        wrapper.addView(bar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        activity.setContentView(wrapper);
        frame();
        return bar;
    }

    /** A chat like Zalo's: message list, header in its own wrapper, composer at the bottom. */
    private void buildChat() {
        root = new FrameLayout(zalo);
        ScrollView list = new ScrollView(zalo);
        list.setId(id("chatlinelist"));
        root.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        FrameLayout headerWrapper = new FrameLayout(zalo);
        header = new ZdsActionBar(zalo);
        header.setId(id("zds_action_bar"));
        headerWrapper.addView(header, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        root.addView(headerWrapper, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        FrameLayout composer = new FrameLayout(zalo);
        composer.setId(id("chat_input_bar_container"));
        LinearLayout row = new LinearLayout(zalo);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView emoji = new ImageView(zalo);
        emoji.setId(id("new_chat_input_btn_chat_emoji"));
        row.addView(emoji, new LinearLayout.LayoutParams(dp(42), dp(48)));
        EditText input = new EditText(zalo);
        input.setId(id("chatinput_text"));
        row.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // Zalo's right functions: first and last 42dp wide, the middle one 58dp.
        LinearLayout functions = new LinearLayout(zalo);
        functions.setOrientation(LinearLayout.HORIZONTAL);
        ImageView attach = new ImageView(zalo);
        attach.setId(id("new_chat_input_btn_attach"));
        functions.addView(attach, new LinearLayout.LayoutParams(dp(42), dp(48)));
        ImageView voice = new ImageView(zalo);
        voice.setId(id("new_chat_input_btn_show_voice"));
        functions.addView(voice, new LinearLayout.LayoutParams(dp(58), dp(48)));
        gallery = new ImageView(zalo);
        gallery.setId(id("new_chat_input_btn_show_gallery"));
        functions.addView(gallery, new LinearLayout.LayoutParams(dp(42), dp(48)));
        row.addView(functions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        composer.addView(row, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(composer, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(56), Gravity.BOTTOM));

        activity.setContentView(root);
    }

    /** Installs the glass on the chat and draws a few frames, each one re-running its pre-draw. */
    private void attachChatAndDraw() {
        ChatScreenGlass.attachChat(root);
        ShadowLooper.idleMainLooper();
        assertNotNull("the chat glass strips should be installed",
            ((View) header.getParent()).findViewWithTag(ChatScreenGlass.TAG_CHAT_HEADER_GLASS));
        for (int i = 0; i < 4; i++) frame();
    }

    /** One real layout pass of the whole window, then the window's pre-draw, like a frame. */
    private void frame() {
        ShadowLooper.idleMainLooper();
        View decor = activity.getWindow().getDecorView();
        int width = activity.getResources().getDisplayMetrics().widthPixels;
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, width, height);
        decor.getViewTreeObserver().dispatchOnPreDraw();
    }

    private static int centerX(View view) {
        int[] loc = new int[2];
        view.getLocationInWindow(loc);
        return loc[0] + view.getWidth() / 2;
    }

    private static int centerY(View view) {
        int[] loc = new int[2];
        view.getLocationInWindow(loc);
        return loc[1] + view.getHeight() / 2;
    }

    private static ViewGroup headerStrip(View header) {
        return (ViewGroup) ((View) header.getParent()).findViewWithTag(ChatScreenGlass.TAG_CHAT_HEADER_GLASS);
    }

    @Test
    public void headerRightButtonIsTheMenuAndNoTrailingButtonIsCreated() {
        header = showHeader();
        header.addChatAction();
        View menu = header.addChatAction();

        for (int i = 0; i < 3; i++) {
            frame();
            assertSame("frame " + i, menu, ChatScreenGlass.findHeaderRightButton(header));
            assertNull("frame " + i + ": the lookup must not create trailing button 1", header.trailing1);
            assertEquals("frame " + i, 2, header.trailing.getChildCount());
        }
    }

    @Test
    public void headerRightButtonFallsBackToATrailingButtonZaloShows() {
        header = showHeader();
        // A header that uses trailing button 1 itself and has no chat actions.
        Button own = header.getTrailingButton();
        own.setText("OK");
        frame();

        assertSame(own, ChatScreenGlass.findHeaderRightButton(header));
        frame();
        assertSame(own, ChatScreenGlass.findHeaderRightButton(header));
        assertEquals(1, header.trailing.getChildCount());

        own.setVisibility(View.GONE);
        frame();
        assertNull(ChatScreenGlass.findHeaderRightButton(header));
    }

    @Test
    public void chatActionsWinOverAnExistingTrailingButton() {
        header = showHeader();
        header.getTrailingButton();
        header.addChatAction();
        View menu = header.addChatAction();
        frame();

        assertTrue(header.trailing1.getWidth() > 0);
        assertSame(menu, ChatScreenGlass.findHeaderRightButton(header));
    }

    @Test
    public void headerCircleAndComposerRightButtonLineUpOnTheMenu() {
        buildChat();
        header.addChatAction();
        View menu = header.addChatAction();
        attachChatAndDraw();

        assertNull("the glass must not create trailing button 1", header.trailing1);
        assertEquals(2, header.trailing.getChildCount());
        View rightCircle = headerStrip(header).getChildAt(2);
        assertEquals(View.VISIBLE, rightCircle.getVisibility());
        assertEquals("the header's right circle must sit on the menu",
            centerX(menu), centerX(rightCircle), 1);
        // The gallery button moves only the few pixels it takes to sit under the menu.
        assertEquals("the gallery must sit under the menu", centerX(menu), centerX(gallery), 1);
        assertTrue("shift " + gallery.getTranslationX(), Math.abs(gallery.getTranslationX()) <= dp(48));
    }

    @Test
    public void composerKeepsItsDefaultShiftWhenTheHeaderAnchorIsFarFromIt() {
        buildChat();
        // Something that ends the header's actions well left of the composer's right slot.
        header.setPadding(0, 0, dp(120), 0);
        header.addChatAction();
        View menu = header.addChatAction();
        attachChatAndDraw();

        int gallerySlotX = centerX(gallery) - Math.round(gallery.getTranslationX());
        assertTrue("the menu must be more than one button away from the gallery's slot",
            gallerySlotX - centerX(menu) > dp(48));
        assertEquals("the gallery must keep its default 4dp shift",
            Math.round(4f * density), gallery.getTranslationX(), 0f);
    }

    @Test
    public void chatWithNoHeaderActionKeepsItsTitlePill() {
        buildChat();
        attachChatAndDraw();

        assertNull("the glass must not create trailing button 1", header.trailing1);
        assertEquals(0, header.trailing.getChildCount());
        ViewGroup strip = headerStrip(header);
        assertEquals(View.VISIBLE, strip.getChildAt(1).getVisibility());
        assertEquals(View.INVISIBLE, strip.getChildAt(2).getVisibility());
        assertEquals(Math.round(4f * density), gallery.getTranslationX(), 0f);
        Integer lookups = LOOKUPS.get("actionbar_btn_trailing_1");
        assertTrue("trailing button 1's id must be resolved once, not on every frame, was " + lookups,
            lookups != null && lookups == 1);
    }

    @Test
    public void headerPillWithoutABackButtonIsCentredOnTheTitleColumn() {
        header = showHeader();
        // No back button, and a subtitle under the title: the title is then above the centre of
        // its column, and the pill must be centred on the column, not on the title.
        header.leading.setVisibility(View.GONE);
        header.subtitle.setText("Last seen recently");
        header.subtitle.setVisibility(View.VISIBLE);
        FrameLayout wrapper = (FrameLayout) header.getParent();
        ChatScreenGlass.GlassStrip strip =
            new ChatScreenGlass.GlassStrip(wrapper, new View(zalo), ChatScreenGlass.TAG_CHAT_HEADER_GLASS);
        frame();

        strip.header(null, header.title, null);

        View pill = strip.getChildAt(1);
        View column = (View) header.title.getParent();
        int[] stripLoc = new int[2];
        strip.getLocationInWindow(stripLoc);
        int[] titleLoc = new int[2];
        header.title.getLocationInWindow(titleLoc);
        assertEquals(View.INVISIBLE, strip.getChildAt(0).getVisibility());
        assertEquals(View.INVISIBLE, strip.getChildAt(2).getVisibility());
        assertEquals("the title pill must stay visible", View.VISIBLE, pill.getVisibility());
        assertEquals("the pill must start just left of the title",
            titleLoc[0] - stripLoc[0] - dp(6), pill.getLeft(), 1);
        assertEquals(strip.getWidth() - dp(8), pill.getRight());
        assertTrue("the fixture's title must sit above its column's centre",
            centerY(column) - centerY(header.title) > dp(3));
        assertEquals("the pill must be centred on the title's column, not the title",
            centerY(column), centerY(pill), 1);
    }

    @Test
    public void headerPillIsKeptWhenThereIsNoRightButton() {
        header = showHeader();
        // A subtitle under the title, as in a chat that shows a status line: the title is then
        // above the header's centre, and the pill must still line up with the back circle.
        header.subtitle.setText("Last seen recently");
        header.subtitle.setVisibility(View.VISIBLE);
        FrameLayout wrapper = (FrameLayout) header.getParent();
        ChatScreenGlass.GlassStrip strip =
            new ChatScreenGlass.GlassStrip(wrapper, new View(zalo), ChatScreenGlass.TAG_CHAT_HEADER_GLASS);
        frame();

        strip.header(header.leading, header.title, null);

        View back = strip.getChildAt(0);
        View pill = strip.getChildAt(1);
        View right = strip.getChildAt(2);
        assertEquals(View.VISIBLE, back.getVisibility());
        assertEquals(View.INVISIBLE, right.getVisibility());
        assertEquals("the title pill must stay visible", View.VISIBLE, pill.getVisibility());
        assertEquals(back.getRight() + dp(5), pill.getLeft());
        assertEquals(strip.getWidth() - dp(8), pill.getRight());
        assertTrue("the fixture's title must sit above the header's centre",
            centerY(back) - centerY(header.title) > dp(3));
        assertEquals("the pill must line up with the back circle, not the title",
            centerY(back), centerY(pill), 1);
    }
}
