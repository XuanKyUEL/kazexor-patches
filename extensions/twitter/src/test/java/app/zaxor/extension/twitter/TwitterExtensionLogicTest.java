// extensions/twitter/src/test/java/app/zaxor/extension/twitter/TwitterExtensionLogicTest.java
package app.zaxor.extension.twitter;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TwitterExtensionLogicTest {

    @Before
    public void setUp() { TwitterCore.clearForTests(); }

    @After
    public void tearDown() { TwitterCore.clearForTests(); }

    private static final class FakeTimelineTweet {
        Object promotedMetadata;
    }

    @Test
    public void featureSwitchOverridesAndLinkCleaner() {
        TwitterCore.markApplied(TwitterCore.Feature.REMOVE_ADS.featureId);
        TwitterCore.markApplied(TwitterCore.Feature.CLEAR_TRACKING_PARAMS.featureId);
        TwitterCore.markApplied(TwitterCore.Feature.DISABLE_TELEMETRY.featureId);
        TwitterCore.markApplied(TwitterCore.Feature.HIDE_FULLSCREEN_STATUS_BAR.featureId);

        assertFalse(TwitterCore.overrideFeatureSwitch("ssp_ads_dsp_client_context_enabled", true));
        assertFalse(TwitterCore.overrideFeatureSwitch("home_timeline_ad_prefetch_enabled", true));
        assertFalse(TwitterCore.overrideFeatureSwitch("immersive_video_ads_enabled", true));
        assertFalse(TwitterCore.overrideFeatureSwitch("promoted_trend_spotlight_enabled", true));
        assertFalse(TwitterCore.overrideFeatureSwitch("feature_switches_configs_crashlytics_enabled", true));
        assertTrue(TwitterCore.overrideFeatureSwitch("unrelated_feature", true));

        // Issue #56: promoted timeline model dropped when REMOVE_ADS is active, organic kept
        FakeTimelineTweet organic = new FakeTimelineTweet();
        FakeTimelineTweet promoted = new FakeTimelineTweet();
        promoted.promotedMetadata = new Object();
        assertFalse(TwitterCore.shouldDropPromotedJsonModel(organic));
        assertTrue(TwitterCore.shouldDropPromotedJsonModel(promoted));

        // Issue #55: fullscreen media activity detection never hides status bar on MainActivity/Settings
        assertTrue(TwitterCore.isFullscreenMediaActivityName("com.twitter.android.av.video.VideoActivity"));
        assertTrue(TwitterCore.isFullscreenMediaActivityName("com.twitter.app.gallery.GalleryActivity"));
        assertTrue(TwitterCore.isFullscreenMediaActivityName("com.x.android.media.FullscreenMediaViewerActivity"));
        assertFalse(TwitterCore.isFullscreenMediaActivityName("com.twitter.app.main.MainActivity"));
        assertFalse(TwitterCore.isFullscreenMediaActivityName("app.zaxor.extension.twitter.TwitterSettingsActivity"));

        assertEquals("https://x.com/user/status/12345",
                TwitterCore.transformShareUrl("https://x.com/user/status/12345?s=20&t=abc123&utm_source=share"));
    }
}
