// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailPatchFeature.java
// Java / Android API 26+ / Single-source-of-truth feature registry for Gmail X0R (1:1 with GmailFeatureId.kt)

package app.zaxor.extension.gmail;

public enum GmailPatchFeature {

    // Ads, AI & Declutter (6)
    HIDE_ADS(
            "hide_ads",
            "Hide sponsored ads",
            "Ẩn thư quảng cáo tài trợ",
            "Removes sponsored mail rows from Primary, Promotions, and Social tabs without empty gaps.",
            "Loại bỏ các dòng thư tài trợ khỏi Hộp thư chính, Quảng cáo và Mạng xã hội.",
            true,
            Section.ADS_AI
    ),
    HIDE_AI(
            "hide_ai",
            "Hide AI & Gemini",
            "Ẩn AI & Gemini",
            "Hides Gemini buttons, Help me write, Polish, summaries, AI Inbox, and Meet Ask Gemini prompts.",
            "Ẩn nút Gemini, Giúp tôi viết, Trau chuốt, tóm tắt AI, Hộp thư AI và Gemini trong Meet.",
            true,
            Section.ADS_AI
    ),
    HIDE_UPSELLS(
            "hide_upsells",
            "Hide storage & upgrade upsells",
            "Ẩn quảng cáo nâng cấp & bộ nhớ",
            "Hides dismissible storage nags, Google One / AI Pro banners, and Workspace upgrade offers.",
            "Ẩn biểu ngữ nhắc mua dung lượng có thể đóng, ưu đãi Google One, AI Pro và Workspace.",
            true,
            Section.ADS_AI
    ),
    REMOVE_TELEMETRY(
            "remove_telemetry",
            "Remove telemetry & surveys",
            "Gỡ đo từ xa & khảo sát",
            "Deregisters Clearcut/Primes/Tracing/Surveys, disables Cronet telemetry, link-click logging, and GrowthKit promos.",
            "Gỡ đăng ký Clearcut/Primes/Tracing/Khảo sát, tắt đo từ xa Cronet, ghi vết nhấn liên kết và GrowthKit.",
            true,
            Section.ADS_AI
    ),
    TURN_OFF_SMART_COMPOSE(
            "turn_off_smart_compose",
            "Turn off Smart Compose & Reply",
            "Tắt Soạn thư & Trả lời thông minh",
            "Stops sending draft keystrokes to Google's Smart Compose and Smart Reply suggestion servers.",
            "Ngừng gửi nội dung đang soạn lên máy chủ gợi ý Soạn thư thông minh và Trả lời thông minh.",
            true,
            Section.ADS_AI
    ),
    HIDE_MEET_CHAT_TABS(
            "hide_meet_chat_tabs",
            "Hide bottom Meet & Chat tabs",
            "Ẩn thanh tab Meet & Chat bên dưới",
            "Hides Gmail's bottom navigation bar (Chat / Spaces / Meet) for a clean, distraction-free inbox.",
            "Ẩn thanh điều hướng Meet / Chat / Spaces phía dưới để hộp thư gọn gàng, tập trung hơn.",
            true,
            Section.ADS_AI
    ),

    // Privacy & Security (7)
    BLOCK_REMOTE_IMAGES(
            "block_remote_images",
            "Block remote tracking images",
            "Chặn ảnh theo dõi từ xa",
            "Forces 'Ask before displaying external images' so email tracking pixels never fire automatically.",
            "Bật mặc định 'Hỏi trước khi hiển thị ảnh ngoài' để chặn pixel theo dõi mở email tự động.",
            true,
            Section.PRIVACY_SECURITY
    ),
    STRIP_LINK_TRACKERS(
            "strip_link_trackers",
            "Strip link trackers & redirects",
            "Gỡ tham số theo dõi & chuyển hướng",
            "Unwraps google.com/url click redirects and removes utm_*, fbclid, gclid, and mail trackers while keeping phishing warnings.",
            "Gỡ chuyển hướng google.com/url và xóa tham số theo dõi utm_*, fbclid, gclid mà vẫn giữ cảnh báo lừa đảo.",
            true,
            Section.PRIVACY_SECURITY
    ),
    EXTERNAL_LINK_GUARD(
            "external_link_guard",
            "External link safety guard",
            "Cảnh báo & xem trước liên kết ngoài",
            "Previews cleaned destination hosts before opening external email links while keeping Google phishing warnings intact.",
            "Hiển thị tên miền đích đã làm sạch trước khi mở liên kết ngoài và vẫn giữ cảnh báo lừa đảo của Google.",
            true,
            Section.PRIVACY_SECURITY
    ),
    ACCOUNT_SWITCHER_VISIBILITY(
            "account_switcher_visibility",
            "Account switcher visibility",
            "Ẩn/hiện tài khoản ở menu chuyển đổi",
            "Hide or show individual accounts in Gmail's account switcher without removing accounts or stopping mail sync.",
            "Chọn ẩn hoặc hiện từng tài khoản trong menu chuyển đổi mà không xóa tài khoản hay ngừng đồng bộ thư.",
            true,
            Section.PRIVACY_SECURITY
    ),
    BIOMETRIC_APP_LOCK(
            "biometric_app_lock",
            "Biometric & PIN App Lock",
            "Khóa sinh trắc học & mã PIN",
            "Protects Gmail launch and resume with your device fingerprint, face unlock, or PIN.",
            "Bảo vệ Gmail khi mở hoặc quay lại bằng vân tay, khuôn mặt hoặc mã PIN của thiết bị.",
            true,
            Section.PRIVACY_SECURITY
    ),
    PRIVACY_RECENTS_SHIELD(
            "privacy_recents_shield",
            "Privacy Recents Shield (FLAG_SECURE)",
            "Khiên riêng tư Đa nhiệm (FLAG_SECURE)",
            "Blanks Gmail thumbnails in Android Recents and prevents unintended screenshots of private emails.",
            "Che mờ ảnh thu nhỏ Gmail trong trình đa nhiệm và chặn chụp màn hình email riêng tư.",
            true,
            Section.PRIVACY_SECURITY
    ),
    CONFIRM_SEND_DELETE(
            "confirm_send_delete",
            "Confirm before Send & Delete",
            "Xác nhận trước khi Gửi & Xóa",
            "Shows a quick confirmation dialog when tapping Send or Delete to prevent accidental email mistakes.",
            "Hiện hộp thoại xác nhận nhanh khi chạm Gửi hoặc Xóa để tránh gửi nhầm hoặc xóa nhầm thư.",
            true,
            Section.PRIVACY_SECURITY
    ),

    // Inbox, Appearance & Layout (4)
    MARK_AS_READ_NOTIFICATION(
            "mark_as_read_notification",
            "Mark as read in notifications",
            "Nút Đánh dấu đã đọc trên thông báo",
            "Adds a native Mark as read action button to new-mail notifications for Exchange, IMAP, and POP3 accounts.",
            "Thêm nút Đánh dấu đã đọc vào thông báo thư mới cho các tài khoản Exchange, IMAP và POP3.",
            true,
            Section.INBOX_LAYOUT
    ),
    EXTRA_COMPACT_LIST(
            "extra_compact_list",
            "Extra compact inbox list",
            "Danh sách hộp thư siêu gọn",
            "Tightens row spacing across all inbox densities so more conversations fit on screen.",
            "Thu gọn khoảng cách dòng ở mọi mật độ hộp thư để hiển thị nhiều hội thoại hơn.",
            false,
            Section.INBOX_LAYOUT
    ),
    SQUARE_AVATARS(
            "square_avatars",
            "Square sender pictures",
            "Ảnh đại diện người gửi hình vuông",
            "Renders conversation-list sender pictures as classic rounded squares (live-toggleable).",
            "Hiển thị ảnh đại diện người gửi trong danh sách thư dạng hình vuông bo góc cổ điển (bật/tắt tức thì).",
            true,
            Section.INBOX_LAYOUT
    ),
    BLACK_THEME(
            "black_theme",
            "Pure Black AMOLED dark theme",
            "Chế độ tối đen tuyền AMOLED",
            "Replaces Gmail's dark grey Material 3 surfaces and message WebView CSS with true #000000 OLED black.",
            "Chuyển nền xám tối Material 3 và CSS nội dung thư của Gmail sang đen tuyền #000000 tiết kiệm pin OLED.",
            false,
            Section.INBOX_LAYOUT
    ),

    // microG & System (4)
    MICROG_SUPPORT(
            "microg_support",
            "microG-RE standalone support",
            "Hỗ trợ độc lập qua microG-RE",
            "Installs Gmail X0R side-by-side with stock Gmail using MicroG-RE sign-in, FCM push routing, and background sync.",
            "Cài Gmail X0R song song với Gmail gốc, đăng nhập, nhận thông báo đẩy FCM và đồng bộ nền qua MicroG-RE.",
            false,
            Section.MICROG_SYSTEM
    ),
    CHANGE_APP_NAME(
            "change_app_name",
            "Custom launcher app name",
            "Đổi tên ứng dụng ngoài màn hình chính",
            "Displays a custom launcher and app-switcher name for Gmail X0R.",
            "Hiển thị tên tùy chỉnh cho Gmail X0R ngoài màn hình chính và trình đa nhiệm.",
            false,
            Section.MICROG_SYSTEM
    ),
    DISPLAY_COMFORT(
            "display_comfort",
            "OLED comfort dimmer, Keep Awake & 120Hz+",
            "Dịu mắt OLED, Giữ sáng & 120Hz+",
            "Enables click-through warm/dark OLED dimmer, Keep Screen Awake, and preferred max display refresh rate.",
            "Bật lớp lọc sáng dịu mắt OLED không chặn chạm, Giữ màn hình sáng và tần số quét tối đa 120Hz+.",
            true,
            Section.MICROG_SYSTEM
    ),
    FLOATING_PILL_AND_DIAG(
            "floating_pill_and_diag",
            "Floating X0R pill & CrashGuard diagnostics",
            "Nút X0R nổi & chẩn đoán CrashGuard",
            "Shows a non-blocking draggable X0R Control Hub launcher pill and enables CrashGuard Safe Mode recovery.",
            "Hiển thị nút X0R nổi kéo thả không chặn chạm để mở nhanh cài đặt cùng CrashGuard Chế độ An toàn.",
            true,
            Section.MICROG_SYSTEM
    );

    public enum Section {
        ADS_AI("Ads, AI & Declutter", "Quảng cáo, AI & Gọn gàng"),
        PRIVACY_SECURITY("Privacy & Security", "Riêng tư & Bảo mật"),
        INBOX_LAYOUT("Inbox & Appearance", "Hộp thư & Giao diện"),
        MICROG_SYSTEM("microG & System", "microG & Hệ thống");

        public final String titleEn;
        public final String titleVi;

        Section(String titleEn, String titleVi) {
            this.titleEn = titleEn;
            this.titleVi = titleVi;
        }
    }

    public final String id;
    public final String titleEn;
    public final String titleVi;
    public final String descEn;
    public final String descVi;
    public final boolean live;
    public final Section section;

    GmailPatchFeature(
            String id,
            String titleEn,
            String titleVi,
            String descEn,
            String descVi,
            boolean live,
            Section section
    ) {
        this.id = id;
        this.titleEn = titleEn;
        this.titleVi = titleVi;
        this.descEn = descEn;
        this.descVi = descVi;
        this.live = live;
        this.section = section;
    }

    public static GmailPatchFeature byId(String id) {
        if (id == null) return null;
        for (GmailPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
