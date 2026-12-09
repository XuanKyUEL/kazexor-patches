// extensions/gmail/src/test/java/app/zaxor/extension/gmail/GmailExtensionTest.java
// Java / JUnit 4 (JVM) / Pure-JVM unit tests for Gmail X0R extension engines

package app.zaxor.extension.gmail;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GmailExtensionTest {

    @Test
    public void linksUnwrapsGoogleRedirectsStripsTrackersAndPreservesPhishingWarnings() {
        String wrapped = "https://www.google.com/url?q=https%3A%2F%2Fexample.com%2Farticle%3Fid%3D42%26utm_source%3Dnewsletter%26fbclid%3Dabc123&sa=D";
        assertEquals("https://example.com/article?id=42", GmailLinks.cleanUnconditional(wrapped));

        String directTracked = "https://shop.example.org/item?sku=99&gclid=xyz&mc_eid=deadbeef&_hsmi=123#reviews";
        assertEquals("https://shop.example.org/item?sku=99#reviews", GmailLinks.cleanUnconditional(directTracked));

        String gmailSafe = "gmail-link://?url=https%3A%2F%2Fexample.com%2Fpage%3Futm_medium%3Demail&safeRedirectUrl=https%3A%2F%2Fwww.google.com%2Furl%3Fq%3Dhttps%3A%2F%2Fexample.com&msgId=1";
        String cleaned = GmailLinks.cleanUnconditional(gmailSafe);
        assertFalse("safeRedirectUrl must be stripped when no phishing warning is present",
                cleaned.contains("safeRedirectUrl="));
        assertTrue(cleaned.contains("msgId=1"));
        assertFalse(cleaned.contains("utm_medium"));
        assertFalse(GmailLinks.hasPhishingWarning(gmailSafe));
        assertEquals("https://example.com/page", GmailLinks.extractCleanPreviewUrl(gmailSafe));

        // Phishing / suspicious-link warning MUST stay untouched!
        String phishing = "gmail-link://?url=https%3A%2F%2Fevil.test&safeRedirectUrl=https%3A%2F%2Fgoogle.com%2Fwarn&safeRedirectReason=PHISHING";
        assertTrue(GmailLinks.hasPhishingWarning(phishing));
        String keptWarning = GmailLinks.cleanUnconditional(phishing);
        assertTrue("Suspicious-link safeRedirectUrl must be preserved when safeRedirectReason is set",
                keptWarning.contains("safeRedirectUrl="));
        assertNull("Preview extraction must NOT bypass suspicious-link warning",
                GmailLinks.extractCleanPreviewUrl(phishing));
    }

    @Test
    public void safeCharAtNeverThrowsOnEmptyOrOutOfBoundsShortcutStrings() {
        assertEquals((char) 0, GmailSafe.charAt(null, 0));
        assertEquals((char) 0, GmailSafe.charAt("", 0));
        assertEquals((char) 0, GmailSafe.charAt("a", -1));
        assertEquals((char) 0, GmailSafe.charAt("a", 5));
        assertEquals('d', GmailSafe.charAt("del", 0));
    }

    @Test
    public void doneFuturesReturnImmediateCompletedEmptyValues() throws Exception {
        assertTrue(GmailDone.noAds().isDone());
        assertFalse(GmailDone.noAds().isCancelled());
        assertEquals(Collections.emptyList(), GmailDone.noAds().get());
        assertNull(GmailDone.nothing().get());

        AtomicBoolean ran = new AtomicBoolean(false);
        GmailDone.noAds().addListener(() -> ran.set(true), Runnable::run);
        assertTrue(ran.get());
    }

    @Test
    public void featureRegistryHasUniqueIdsAndCompleteBilingualCopy() {
        assertEquals(21, GmailPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            assertTrue("Duplicate feature ID: " + f.id, ids.add(f.id));
            assertNotNull(f.titleEn);
            assertNotNull(f.titleVi);
            assertNotNull(f.descEn);
            assertNotNull(f.descVi);
            assertFalse(f.titleEn.trim().isEmpty());
            assertFalse(f.titleVi.trim().isEmpty());
            assertNotNull(f.section);
        }
    }

    @Test
    public void appLockPolicyRespectsGracePeriodAndDeviceSecurity() {
        assertFalse(GmailAppLock.shouldRequireUnlock(false, true, -1L, -1L, 1000L, 60));
        assertFalse(GmailAppLock.shouldRequireUnlock(true, false, -1L, -1L, 1000L, 60));
        assertTrue(GmailAppLock.shouldRequireUnlock(true, true, -1L, -1L, 1000L, 60));
        assertFalse(GmailAppLock.shouldRequireUnlock(true, true, 1000L, -1L, 5000L, 60));
        assertFalse(GmailAppLock.shouldRequireUnlock(true, true, 1000L, 2000L, 30000L, 60));
        assertTrue(GmailAppLock.shouldRequireUnlock(true, true, 1000L, 2000L, 65000L, 60));
    }

    @Test
    public void accountVisibilityPreservesUnknownItemsAndExtractsViaAdapter() {
        GmailAccountVisibility.Adapter adapter = new GmailAccountVisibility.Adapter() {
            @Override public String id(Object value) { return "id:" + value; }
            @Override public String email(Object value) { return String.valueOf(value); }
        };
        List<String> source = Arrays.asList("alice@gmail.com", "work@company.com");
        List<?> result = GmailAccountVisibility.filterSwitcherAccounts(source, "alice@gmail.com", adapter);
        assertEquals(source, result);
        assertEquals("id:alice@gmail.com", adapter.id("alice@gmail.com"));
        assertEquals("alice@gmail.com", adapter.email("alice@gmail.com"));
    }

    @Test
    public void nonSensitiveExportJsonNeverIncludesCredentialsOrAppLock() {
        String json = GmailSettings.exportJson();
        assertTrue(json.contains("gmail-x0r-settings/v1"));
        assertTrue(json.contains("\"hide_ads\""));
        assertTrue(json.contains("\"strip_link_trackers\""));
        assertFalse("Biometric app lock must be excluded from JSON backup", json.contains("biometric_app_lock"));
        assertFalse(json.contains("password"));
        assertFalse(json.contains("token"));
    }
}
