/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;

import app.zaxor.extension.zalo.chat.ZaloBillSplitterStudio;
import app.zaxor.extension.zalo.chat.ZaloCalendarMeetingExtractor;
import app.zaxor.extension.zalo.chat.ZaloVietQrStudio;
import app.zaxor.extension.zalo.media.ZaloPrivacyMosaicStudio;
import app.zaxor.extension.zalo.media.ZaloSmartCacheSweeper;
import app.zaxor.extension.zalo.messages.SmartAutoReply;
import app.zaxor.extension.zalo.messages.ZaloWorkQuietSchedule;
import app.zaxor.extension.zalo.vault.ZaloLocalKxvVault;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Unit tests for KazeXor's 4 exclusive Zalo Studios (VietQR, WorkQuiet, PrivacyMosaic, LocalKxvVault). */
public final class ZaloExclusiveStudiosTest {

    @Test
    public void vietQrGeneratesValidEmvCrcAndDetectsTampering() {
        assertTrue("Expected >= 45 VN bank BINs", ZaloVietQrStudio.bankRegistrySize() >= 45);
        assertEquals("970436", ZaloVietQrStudio.resolveBinFromBankLabel("Vietcombank"));
        assertEquals("970422", ZaloVietQrStudio.resolveBinFromBankLabel("MBBank"));
        assertEquals("Vietcombank", ZaloVietQrStudio.lookupBankName("970436"));

        String payload = ZaloVietQrStudio.buildVietQrPayload("970436", "1012345678", 500000L, "Tiền cà phê");
        assertTrue(payload.startsWith("000201010212"));
        ZaloVietQrStudio.VietQrAuditResult ok = ZaloVietQrStudio.parseAndVerifyVietQr(payload);
        assertTrue(ok.validEmv);
        assertTrue(ok.crcValid);
        assertEquals("970436", ok.bankBin);
        assertEquals("Vietcombank", ok.bankName);
        assertEquals("1012345678", ok.accountNumber);
        assertEquals("500000", ok.amountVnd);
        assertEquals("Tien ca phe", ok.memo);
        assertEquals("", ok.warning);

        // Tamper 1 digit in the account number -> CRC-16 must fail
        String tampered = payload.replace("1012345678", "1012345679");
        ZaloVietQrStudio.VietQrAuditResult bad = ZaloVietQrStudio.parseAndVerifyVietQr(tampered);
        assertTrue(bad.validEmv);
        assertFalse(bad.crcValid);
        assertFalse(bad.warning.isEmpty());
    }

    @Test
    public void workQuietScheduleRespectsOvernightWindowWeekendsVipsAndCalls() {
        ZaloWorkQuietSchedule.ScheduleConfig cfg = new ZaloWorkQuietSchedule.ScheduleConfig(
            true, 19 * 60, 7 * 60 + 30, true, true, Arrays.asList("Mẹ yêu", "Vợ"));

        // Overnight weekday: 21:30 group chat silenced, 14:00 allowed
        assertTrue(ZaloWorkQuietSchedule.shouldSilence("Nhóm Dự Án X", true, false, 21, 30, Calendar.WEDNESDAY, cfg));
        assertTrue(ZaloWorkQuietSchedule.shouldSilence("Nhóm Dự Án X", true, false, 6, 45, Calendar.THURSDAY, cfg));
        assertFalse(ZaloWorkQuietSchedule.shouldSilence("Nhóm Dự Án X", true, false, 14, 0, Calendar.WEDNESDAY, cfg));

        // Weekend all-day quiet mode
        assertTrue(ZaloWorkQuietSchedule.shouldSilence("Nhóm Sales", true, false, 11, 0, Calendar.SUNDAY, cfg));

        // Groups-only scope preserves 1:1 DMs
        assertFalse(ZaloWorkQuietSchedule.shouldSilence("Bạn thân", false, false, 22, 0, Calendar.WEDNESDAY, cfg));

        // VIP diacritic-insensitive bypass + active calls NEVER silenced
        assertFalse(ZaloWorkQuietSchedule.shouldSilence("Me yeu", true, false, 22, 0, Calendar.SUNDAY, cfg));
        assertFalse(ZaloWorkQuietSchedule.shouldSilence("Nhóm Dự Án X", true, true, 22, 0, Calendar.SUNDAY, cfg));

        // JSON round-trip
        ZaloWorkQuietSchedule.ScheduleConfig round = ZaloWorkQuietSchedule.fromJson(ZaloWorkQuietSchedule.toJson(cfg));
        assertEquals(cfg.enabled, round.enabled);
        assertEquals(cfg.startMinutes, round.startMinutes);
        assertEquals(cfg.endMinutes, round.endMinutes);
        assertEquals(cfg.weekendsAllDay, round.weekendsAllDay);
        assertEquals(cfg.groupsOnly, round.groupsOnly);
        assertEquals(cfg.vipSenders, round.vipSenders);
    }

    @Test
    public void privacyMosaicAndBlackoutRedactPixelsDeterministically() {
        int w = 32, h = 32;
        int[] px = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            px[i] = (i % 2 == 0) ? 0xFFFF0000 : 0xFF0000FF;
        }
        ZaloPrivacyMosaicStudio.applyMosaicRegion(px, w, h,
            new ZaloPrivacyMosaicStudio.RedactRegion(0f, 0f, 0.5f, 0.5f, false), 8);
        // Inside top-left mosaic block, alternating red/blue averaged to purple ~0xFF7F007F
        int sample = px[2 * w + 2];
        assertNotEquals(0xFFFF0000, sample);
        assertNotEquals(0xFF0000FF, sample);
        assertEquals(sample, px[2 * w + 3]);

        // Blackout bottom-right quadrant
        ZaloPrivacyMosaicStudio.applyBlackoutRegion(px, w, h,
            new ZaloPrivacyMosaicStudio.RedactRegion(0.5f, 0.5f, 1f, 1f, true));
        assertEquals(0xFF000000, px[20 * w + 20]);

        String stamp = ZaloPrivacyMosaicStudio.formatCccdStamp("", true, 1735689600000L);
        assertTrue(stamp.contains("XÁC MINH"));
    }

    @Test
    public void localKxvVaultEncryptsDecryptsAndRejectsWrongPinOrTamper() throws Exception {
        byte[] secret = "VCB 1012345678 - Secret Note".getBytes(StandardCharsets.UTF_8);
        char[] pin = "2468".toCharArray();
        byte[] blob = ZaloLocalKxvVault.encryptKxv2(secret, pin, "BankNote");

        assertEquals('K', (char) blob[0]);
        assertEquals('X', (char) blob[1]);
        assertEquals('V', (char) blob[2]);
        assertEquals('2', (char) blob[3]);

        byte[] decrypted = ZaloLocalKxvVault.decryptKxv2(blob, pin, "BankNote");
        assertArrayEquals(secret, decrypted);

        try {
            ZaloLocalKxvVault.decryptKxv2(blob, "9999".toCharArray(), "BankNote");
            fail("Expected GeneralSecurityException on wrong PIN");
        } catch (GeneralSecurityException expected) {
            // expected
        }

        byte[] tampered = Arrays.copyOf(blob, blob.length);
        tampered[tampered.length - 1] ^= 0x01;
        try {
            ZaloLocalKxvVault.decryptKxv2(tampered, pin, "BankNote");
            fail("Expected GeneralSecurityException on tampered ciphertext");
        } catch (GeneralSecurityException expected) {
            // expected
        }

        byte[] salt = new byte[16];
        String h1 = ZaloLocalKxvVault.hashPinWithSalt("2468".toCharArray(), salt);
        String h2 = ZaloLocalKxvVault.hashPinWithSalt("0000".toCharArray(), salt);
        assertTrue(ZaloLocalKxvVault.constantTimeEquals(h1, h1));
        assertFalse(ZaloLocalKxvVault.constantTimeEquals(h1, h2));
        assertEquals(Collections.emptyList(), ZaloLocalKxvVault.listEntries(null, false));
    }

    @Test
    public void groupBillSplitterBalancesExactDongAndEmbedsVerifiedVietQr() {
        assertEquals(600_000L, ZaloBillSplitterStudio.parseVndAmount("600k"));
        assertEquals(1_250_000L, ZaloBillSplitterStudio.parseVndAmount("1.25m"));
        ZaloBillSplitterStudio.SplitSummary s = ZaloBillSplitterStudio.buildEvenSplit(
            "An trua", 100_000L, 3, Arrays.asList("An", "Binh", "Chi"), "VCB", "1012345678", true);
        assertEquals(3, s.shares.size());
        long sum = 0L;
        for (ZaloBillSplitterStudio.SplitShare sh : s.shares) sum += sh.amountVnd;
        assertEquals(100_000L, sum);
        assertEquals(33_334L, s.shares.get(0).amountVnd);
        assertEquals(33_333L, s.shares.get(1).amountVnd);
        assertTrue(ZaloVietQrStudio.parseAndVerifyVietQr(s.shares.get(0).vietQrPayload).crcValid);
        assertTrue(s.groupText.contains("Vietcombank"));
    }

    @Test
    public void calendarMeetingExtractorParsesVietnameseDateTimeAndMeetUrl() {
        Calendar base = Calendar.getInstance();
        base.set(2026, Calendar.DECEMBER, 11, 8, 0, 0);
        ZaloCalendarMeetingExtractor.ExtractedMeeting m = ZaloCalendarMeetingExtractor.parseMeeting(
            "Họp dự án KazeXor lúc 14h30 ngày 15/12/2026 https://meet.google.com/abc-defg-hij",
            base.getTimeInMillis());
        assertTrue(m != null && m.hasExplicitTime);
        assertEquals("https://meet.google.com/abc-defg-hij", m.meetingUrl);
        Calendar out = Calendar.getInstance();
        out.setTimeInMillis(m.startMillis);
        assertEquals(2026, out.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, out.get(Calendar.MONTH));
        assertEquals(15, out.get(Calendar.DAY_OF_MONTH));
        assertEquals(14, out.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, out.get(Calendar.MINUTE));
        assertEquals(60L * 60_000L, m.endMillis - m.startMillis);
    }

    @Test
    public void contextAwareAutoReplyProfilesFollowQuietScheduleAndProfiles() {
        String driving = SmartAutoReply.resolveContextReplyText("", SmartAutoReply.PROFILE_DRIVING, false, false, true);
        assertTrue(driving.contains("lái xe"));
        String afterWork = SmartAutoReply.resolveContextReplyText("", SmartAutoReply.PROFILE_CUSTOM, true, false, true);
        assertTrue(afterWork.contains("ngoài giờ"));
        String weekend = SmartAutoReply.resolveContextReplyText("", SmartAutoReply.PROFILE_CUSTOM, true, true, false);
        assertTrue(weekend.toLowerCase(java.util.Locale.ROOT).contains("weekend"));
    }

    @Test
    public void smartCacheSweeperProtectsDatabasesAndSweepsDisposableCacheSafely() throws Exception {
        assertTrue(ZaloSmartCacheSweeper.isProtectedPath("/data/data/com.zing.zalo/databases/msg.db"));
        assertTrue(ZaloSmartCacheSweeper.isProtectedPath("/data/data/com.zing.zalo/files/zalo_local_kxv_vault/sec.kxv"));
        assertFalse(ZaloSmartCacheSweeper.isProtectedPath("/data/data/com.zing.zalo/cache/stickers/cat.webp"));

        java.io.File tmpRoot = java.nio.file.Files.createTempDirectory("zalo-cache-test").toFile();
        try {
            java.io.File stickers = new java.io.File(tmpRoot, "stickers");
            stickers.mkdirs();
            java.io.File f1 = new java.io.File(stickers, "pack1.webp");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(f1)) {
                fos.write(new byte[2048]);
            }
            java.io.File dbProtected = new java.io.File(tmpRoot, "chat.db");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dbProtected)) {
                fos.write(new byte[1024]);
            }
            ZaloSmartCacheSweeper.CacheScanReport rep = ZaloSmartCacheSweeper.scanRoots(Collections.singletonList(tmpRoot));
            assertEquals(2048L, rep.stickerBytes);
            assertEquals(2048L, rep.totalBytes());
            long freed = ZaloSmartCacheSweeper.sweepRoots(Collections.singletonList(tmpRoot));
            assertEquals(2048L, freed);
            assertFalse(f1.exists());
            assertTrue("Protected .db file must never be deleted", dbProtected.exists());
        } finally {
            for (java.io.File c : tmpRoot.listFiles()) {
                if (c.isDirectory()) {
                    for (java.io.File sub : c.listFiles()) sub.delete();
                }
                c.delete();
            }
            tmpRoot.delete();
        }
    }
}
