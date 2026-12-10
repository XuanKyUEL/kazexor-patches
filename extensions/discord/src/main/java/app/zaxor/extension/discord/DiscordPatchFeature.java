// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordPatchFeature.java
// Java / Android API 26+ / Canonical 59-Feature Registry for Discord X0R (1:1 synced with 60 curated patches, 100% Non-Root)

package app.zaxor.extension.discord;

public enum DiscordPatchFeature {

    // 1. Privacy & Telemetry (11)
    BLOCK_ANALYTICS("block_analytics", Section.PRIVACY, true,
            "Chặn phân tích & theo dõi Discord", "Block Discord analytics & tracking",
            "Chặn TouchEventAnalytics, MetricMonitor và các sự kiện telemetry gửi về /science và /track.",
            "Blocks TouchEventAnalytics, MetricMonitor, and client telemetry events sent to /science and /track."),
    BLOCK_CRASH_REPORTING("block_crash_reporting", Section.PRIVACY, true,
            "Chặn Sentry & báo cáo sự cố", "Block crash reporting & Sentry",
            "Vô hiệu hóa CrashReportingModule, WebrtcCrashReporting, SentryInitProvider và RNSentryModule.",
            "Disables CrashReportingModule, WebrtcCrashReporting, SentryInitProvider, and RNSentryModule."),
    BLOCK_JANK_TTI_TELEMETRY("block_jank_tti_telemetry", Section.PRIVACY, true,
            "Chặn đo khung hình JankStats & TTI", "Block JankStats & TTI telemetry",
            "Tắt JankStats, JankSession, TelemetryRing và TTI profiling chạy nền gây tốn pin.",
            "Disables background JankStats, JankSession, TelemetryRing, and TTI startup profiling."),
    BLOCK_ADS_ATTRIBUTION("block_ads_attribution", Section.PRIVACY, true,
            "Chặn Advertising ID & AppsFlyer", "Disable Advertising ID & AppsFlyer",
            "Trả về Limit-Ad-Tracking trên AdsModule, chặn InstallReferrer và vô hiệu hóa AppsFlyer SDK.",
            "Returns Limit-Ad-Tracking on AdsModule, nulls InstallReferrer, and neutralizes AppsFlyer SDK."),
    CLEAN_TRACKING_LINKS("clean_tracking_links", Section.PRIVACY, true,
            "Làm sạch tham số theo dõi URL", "Clean tracking links",
            "Tự động gỡ utm_*, fbclid, gclid, igsh, si, ref_src khi gửi, sao chép hoặc mở liên kết.",
            "Strips utm_*, fbclid, gclid, igsh, si, and ref_src trackers when sending, copying, or opening links."),
    REVEAL_MASKED_LINKS("reveal_masked_links", Section.PRIVACY, true,
            "Hiển thị tên miền thật của link ẩn", "Reveal masked & suspicious links",
            "Phơi bày đích thật đằng sau liên kết Markdown [tên](url) để tránh link giả mạo.",
            "Exposes real target domains behind Markdown [label](url) masked links to prevent phishing."),
    OPEN_LINKS_EXTERNALLY("open_links_externally", Section.PRIVACY, false,
            "Mở liên kết bằng trình duyệt ngoài", "Always open links externally",
            "Mở trực tiếp liên kết web bằng trình duyệt mặc định thay vì trình duyệt nội bộ của Discord.",
            "Opens web URLs directly in Android's default browser instead of Discord's in-app browser."),
    ANONYMOUS_FILE_NAMES("anonymous_file_names", Section.PRIVACY, false,
            "Ẩn danh tên tệp tải lên", "Anonymous upload file names",
            "Đổi tên tệp đính kèm gửi đi thành chuỗi ngẫu nhiên để không lộ ngày chụp hay tên thiết bị.",
            "Randomizes outgoing attachment filenames locally so camera dates and device names are not exposed."),
    INVITE_GUARD("invite_guard", Section.PRIVACY, true,
            "Cảnh báo gửi nhầm link mời server", "Invite link send guard",
            "Chặn chạm nhầm lần đầu khi tin nhắn chứa liên kết discord.gg/ hoặc discord.com/invite/ (bấm gửi lần 2 để xác nhận).",
            "Guards accidental sends containing discord.gg or discord.com/invite links (confirm with a second tap within 4s)."),
    MENTION_GUARD("mention_guard", Section.PRIVACY, true,
            "Cảnh báo tag hàng loạt @everyone / @here", "Mass mention & role ping guard",
            "Chặn bấm nhầm tin nhắn chứa @everyone, @here hoặc thẻ vai trò ngoài khối code (bấm lại để xác nhận).",
            "Guards accidental @everyone, @here, or role pings outside code blocks (confirm with a second tap within 4s)."),
    CLEAN_COPIED_LINKS("clean_copied_links", Section.PRIVACY, true,
            "Làm sạch tham số theo dõi khi sao chép link", "Strip trackers from copied links",
            "Gỡ tham số theo dõi utm_*, fbclid, gclid, si, igsh ngay khi sao chép liên kết vào khay nhớ tạm.",
            "Strips utm_*, fbclid, gclid, si, and igsh tracking parameters whenever copying links to the clipboard."),

    // 2. Clean UI & Anti-Upsell (9)
    HIDE_NITRO_UPSELLS("hide_nitro_upsells", Section.CLEAN_UI, true,
            "Ẩn quảng cáo Nitro & Shop", "Hide Nitro upsells & Shop clutter",
            "Ẩn banner mời mua Nitro, gợi ý Shop và lời nhắc mua hiệu ứng hồ sơ (thuần dọn UI).",
            "Hides Nitro upsell banners, Shop nags, and profile-effect purchase prompts (UI cleanup only)."),
    HIDE_QUEST_BANNER("hide_quest_banner", Section.CLEAN_UI, true,
            "Ẩn thanh quảng cáo Quest", "Hide Quest promo banner",
            "Vô hiệu hóa thanh QUEST_BAR_MOBILE trên danh sách kênh máy chủ.",
            "Hides the QUEST_BAR_MOBILE promotional bar at the top of the server channel list."),
    HIDE_COSMETICS_FLAIR("hide_cosmetics_flair", Section.CLEAN_UI, false,
            "Ẩn viền avatar & thẻ Clan rối mắt", "Hide decorative cosmetics & clan flair",
            "Ẩn khung avatar động, hiệu ứng hồ sơ và thẻ Clan giúp dòng chat gọn gàng hơn.",
            "Hides animated avatar decorations, profile effects, and noisy clan/server tags in chat."),
    HIDE_BLOCKED_MESSAGES("hide_blocked_messages", Section.CLEAN_UI, true,
            "Ẩn hoàn toàn tin nhắn đã chặn", "Hide blocked & ignored messages",
            "Xóa bỏ thanh thông báo 'N tin nhắn đã chặn' trong các kênh chat.",
            "Completely removes 'N blocked messages' placeholder dividers from chat timelines."),
    HIDE_SYSTEM_MESSAGES("hide_system_messages", Section.CLEAN_UI, false,
            "Ẩn thông báo tham gia & Boost", "Hide system join & boost notices",
            "Lọc bớt các dòng thông báo hệ thống 'đã tham gia máy chủ' và 'đã nâng cấp máy chủ'.",
            "Filters noisy member-join and server-boost system notices in busy channels."),
    ALWAYS_EXPAND_BIOS("always_expand_bios", Section.CLEAN_UI, true,
            "Luôn mở rộng tiểu sử hồ sơ", "Always expand profile bios",
            "Gỡ giới hạn số dòng trong mục Giới thiệu (About Me) để đọc trọn vẹn không cần bấm thêm.",
            "Removes line clamping on user About Me bios so full profile text is immediately readable."),
    COLLAPSE_FOLDERS_ON_LAUNCH("collapse_folders_on_launch", Section.CLEAN_UI, false,
            "Thu gọn thư mục máy chủ khi mở app", "Auto-collapse server folders on launch",
            "Tự động đóng mọi thư mục máy chủ mỗi lần khởi động để thanh bên luôn gọn.",
            "Starts with all server folders collapsed on launch so the guild rail stays tidy."),
    MESSAGE_HIGHLIGHT_GUTTER("message_highlight_gutter", Section.CLEAN_UI, false,
            "Tùy chỉnh thanh viền nổi bật tin nhắn", "Message highlight gutter styling",
            "Tùy biến độ dày (0-8dp) và màu thanh nhấn bên trái cho tin trả lời, nhắc tên và từ khóa.",
            "Customizes left highlight bar width (0-8dp) and colors on replies, mentions, and keyword alerts."),
    CLEAN_USERNAME_FLAIR("clean_username_flair", Section.CLEAN_UI, false,
            "Gỡ thẻ Clan & chữ tên hiệu ứng màu mè", "Clean username flair & clan tags",
            "Ẩn riêng thẻ [TAG] Clan và kiểu chữ gradient/phông trang trí rối mắt trên tên người dùng.",
            "Independently strips [TAG] clan badges and decorative gradient/font username styles."),

    // 3. Chat & Productivity (8)
    FIX_SOCIAL_EMBEDS("fix_social_embeds", Section.CHAT, false,
            "Tự sửa nhúng X/IG/TikTok/Reddit (Proxy bên thứ 3)", "Fix social media embeds (3rd-party vx/fx/dd)",
            "Tùy chọn đổi link X/IG/TikTok/Reddit sang fxtwitter/ddinstagram/vxtiktok/rxddit (bỏ qua khối code).",
            "Opt-in rewrite of outgoing X, Instagram, TikTok, and Reddit URLs to fx/dd/vx/rx embed mirrors (skips code blocks)."),
    SPLIT_LONG_MESSAGES("split_long_messages", Section.CHAT, true,
            "Tự chia nhỏ tin nhắn dài (>2000 ký tự)", "Split long messages automatically",
            "Tự tách văn bản dài vượt giới hạn 2000 ký tự thành nhiều tin nhắn liên tiếp theo ranh giới từ.",
            "Splits outgoing messages over 2000 characters on clean word/line boundaries into sequential posts."),
    SEND_SAFETY_GUARD("send_safety_guard", Section.CHAT, true,
            "Cảnh báo rò rỉ token / thẻ / @everyone", "Send safety & secret guard",
            "Cảnh báo trước khi gửi tin nhắn chứa token Discord, số thẻ thanh toán, khóa riêng hoặc @everyone.",
            "Warns before sending accidental Discord tokens, credit-card numbers, private keys, or @everyone pings."),
    QUICK_DELETE_MESSAGES("quick_delete_messages", Section.CHAT, false,
            "Xóa nhanh tin nhắn không cần hỏi lại", "Quick delete without confirmation",
            "Bỏ qua hộp thoại xác nhận lặp lại khi xóa tin nhắn của chính bạn.",
            "Skips the redundant delete confirmation prompt when deleting your own messages."),
    QUIET_REPLIES_DEFAULT("quiet_replies_default", Section.CHAT, true,
            "Trả lời im lặng (mặc định tắt @Ping)", "Quiet replies (default ping OFF)",
            "Đặt mặc định tắt nút @Mention khi trả lời tin nhắn để tránh làm phiền không cần thiết.",
            "Defaults the reply @Mention ping switch to OFF so replies stay quiet unless enabled."),
    SNOWFLAKE_CREATION_DATES("snowflake_creation_dates", Section.CHAT, true,
            "Giải mã ngày tạo tài khoản & máy chủ", "Account & server creation dates",
            "Giải mã Discord Snowflake ID trực tiếp trên máy để xem ngày lập tài khoản và server.",
            "Decodes Discord Snowflake IDs locally to show exact account and server creation dates."),
    PERSISTENT_DRAFTS("persistent_drafts", Section.CHAT, true,
            "Giữ bản nháp tin nhắn sau khi khởi động lại", "Persistent unsent drafts",
            "Lưu cục bộ tin nhắn đang gõ dở theo từng kênh để không mất khi tắt ứng dụng.",
            "Persists unsent per-channel composer drafts locally across app restarts."),
    LOCAL_BOOKMARKS_FILTER("local_bookmarks_filter", Section.CHAT, true,
            "Đánh dấu cục bộ & lọc từ khóa spoiler", "Local message bookmarks & word filter",
            "Lưu tin nhắn yêu thích trên máy và tự che spoiler các từ khóa tùy chọn phía client.",
            "Bookmarks messages locally on-device and auto-spoilers custom keywords client-side."),

    // 4. Voice, Media & Performance (17)
    PAUSE_GIF_PICKER("pause_gif_picker", Section.VOICE_MEDIA, true,
            "Tạm dừng GIF trong lưới chọn GIF", "Pause GIFs in the GIF picker",
            "Giữ tĩnh hàng loạt ảnh GIF trong lưới tìm kiếm để mượt máy & tiết kiệm pin (nhấn giữ để xem động).",
            "Pauses GIF tiles in picker grids for smooth scrolling & battery savings (long-press preview stays animated)."),
    KEEP_MEDIA_PLAYING("keep_media_playing", Section.VOICE_MEDIA, true,
            "Giữ tin nhắn thoại & âm thanh chạy nền", "Keep media & voice playing in background",
            "Ngăn Discord tự dừng AudioPlayerModule khi thu nhỏ ứng dụng hoặc tắt màn hình.",
            "Prevents AudioPlayerModule from pausing voice messages and audio files when backgrounded."),
    FULL_RES_IMAGES("full_res_images", Section.VOICE_MEDIA, true,
            "Tải ảnh gốc độ phân giải đầy đủ", "Full-resolution image loading",
            "Gỡ tham số nén ?width=&height=&format=webp khỏi URL CDN khi xem và lưu ảnh chat.",
            "Strips lossy CDN ?width=&height=&format=webp downscaling parameters when loading chat images."),
    AUTO_MUTE_VOICE_JOIN("auto_mute_voice_join", Section.VOICE_MEDIA, false,
            "Tự tắt mic khi vừa vào phòng thoại", "Auto-mute / deafen on voice join",
            "Tự động tắt micro ngay lúc tham gia kênh Voice để tránh lọt tiếng ồn ngoài ý muốn.",
            "Automatically mutes your microphone upon joining a voice channel to prevent hot-mic accidents."),
    VOICE_CALL_TIMER_ALERT("voice_call_timer_alert", Section.VOICE_MEDIA, true,
            "Đồng hồ cuộc gọi & báo khi còn một mình", "Voice call timer & alone alert",
            "Hiển thị thời lượng đang gọi thoại và nhắc khi mọi người đã rời phòng.",
            "Tracks active voice call duration and notifies you when everyone else leaves the channel."),
    PREVENT_AFK_DISCONNECT("prevent_afk_disconnect", Section.VOICE_MEDIA, false,
            "Chống tự ngắt kênh thoại khi ở một mình", "Prevent AFK voice disconnect",
            "Vô hiệu hóa bộ đếm tự thoát kênh thoại sau 3 phút chỉ còn một mình.",
            "Suppresses the local 3-minute solo voice auto-disconnect timer."),
    ANIMATION_SPEED_BOOST("animation_speed_boost", Section.VOICE_MEDIA, false,
            "Tăng tốc & làm mượt hoạt ảnh giao diện", "Native animation speed & smoothness",
            "Rút gọn thời lượng hoạt ảnh Android native (an toàn >= 1ms, không lỗi giữ view).",
            "Scales native Android View/Animator transitions cleanly (clamped >= 1ms to prevent view leaks)."),
    HIGH_REFRESH_RATE("high_refresh_rate", Section.VOICE_MEDIA, true,
            "Tần số quét tối đa 120Hz", "120Hz high refresh rate",
            "Ưu tiên chế độ hiển thị tần số quét cao nhất trên MainActivity cho cuộn chat siêu mượt.",
            "Requests the highest supported display refresh mode on MainActivity for ultra-smooth scrolling."),
    KEEP_SCREEN_AWAKE("keep_screen_awake", Section.VOICE_MEDIA, true,
            "Giữ sáng màn hình khi gọi & xem media", "Keep screen awake in calls & viewer",
            "Tự động giữ FLAG_KEEP_SCREEN_ON có sở hữu khi mở media hoặc gọi thoại.",
            "Holds an extension-owned FLAG_KEEP_SCREEN_ON during media viewing and voice sessions."),
    AUTO_MUTE_NEW_SERVERS("auto_mute_new_servers", Section.VOICE_MEDIA, false,
            "Tự tắt thông báo máy chủ mới tham gia", "Auto-mute newly joined servers",
            "Tự động tắt thông báo và chặn @everyone cho máy chủ vừa mới tham gia sau khi khởi động xong.",
            "Automatically mutes notifications and suppresses @everyone on newly joined guilds after launch."),
    LEAVE_EMPTY_VOICE("leave_empty_voice", Section.VOICE_MEDIA, false,
            "Tự rời phòng thoại khi còn một mình", "Auto-leave empty voice calls",
            "Tự ngắt kết nối khỏi kênh thoại sau 90 giây khi mọi người khác đều đã rời phòng.",
            "Automatically disconnects from a voice channel after a 90-second grace window when everyone else leaves."),
    LEAVE_WHEN_DEAFENED("leave_when_deafened", Section.VOICE_MEDIA, false,
            "Tự rời kênh thoại khi tắt loa quá 15 phút", "Auto-leave voice after long deafen",
            "Tự động rời phòng thoại nếu bạn tắt loa liên tục quá 15 phút giúp tiết kiệm pin và dữ liệu.",
            "Automatically disconnects from voice if you remain self-deafened for 15 continuous minutes."),
    QUIET_CALL_NOTIFICATIONS("quiet_call_notifications", Section.VOICE_MEDIA, false,
            "Tắt banner thông báo khi đang gọi thoại", "Quiet notification banners in calls",
            "Tạm ẩn các thanh thông báo nổi trong ứng dụng khi bạn đang tham gia cuộc gọi thoại.",
            "Suppresses distracting in-app notification banners while you are connected to a voice channel."),
    BLUETOOTH_A2DP_CLARITY("bluetooth_a2dp_clarity", Section.VOICE_MEDIA, true,
            "Giữ âm thanh Bluetooth A2DP trong trẻo khi gọi", "Bluetooth A2DP call clarity",
            "Ngăn Discord ép tai nghe Bluetooth xuống chế độ SCO đàm thoại rè; giữ stereo A2DP và dùng mic điện thoại.",
            "Prevents AudioManager SCO downgrade during calls so Bluetooth headphones keep stereo A2DP using phone mic."),
    BACKGROUND_MEDIA_PIP("background_media_pip", Section.VOICE_MEDIA, true,
            "Cửa sổ nổi Video PiP & điều khiển nền", "Video PiP & media playback controls",
            "Hỗ trợ thu nhỏ video chat thành Picture-in-Picture trên Android và giữ ổn định trình phát khi xoay màn hình.",
            "Adds Android Picture-in-Picture support and orientation-safe background video/audio playback controls."),
    SCREENSHARE_FGS_COMPAT_FIX("screenshare_fgs_compat_fix", Section.VOICE_MEDIA, true,
            "Sửa lỗi văng chia sẻ màn hình Android 14-17", "Android 14-17 screenshare FGS fix",
            "Gỡ kiểm tra trùng lặp RECORD_AUDIO trên ForegroundService khi chia sẻ màn hình chuẩn Android 14-17.",
            "Fixes the Android 14-17 ForegroundService permission crash during standard screensharing (zero paid bypass)."),
    HARDWARE_KEY_VOICE_MUTE("hardware_key_voice_mute", Section.VOICE_MEDIA, false,
            "Nhấn đúp nút Giảm âm lượng để tắt/mở mic", "Volume-key push-to-mute in calls",
            "Chỉ hoạt động khi đang ở trong cuộc gọi thoại: bấm nhanh 2 lần nút Giảm âm lượng để tắt/mở mic tức thì.",
            "Active only during voice calls: double-press Volume Down to toggle microphone mute immediately."),

    // 5. Display, Security & System (14)
    AMOLED_DARK_THEME("amoled_dark_theme", Section.SYSTEM, true,
            "Giao diện AMOLED Đen Tuyền (#000000)", "AMOLED pure black dark theme",
            "Chuyển các lớp nền tối sang đen thuần #000000 tiết kiệm pin OLED mà giữ nguyên Light Mode.",
            "Turns dark theme surfaces pure #000000 for OLED battery savings while keeping Light Mode intact."),
    OLED_NIGHT_DIMMER("oled_night_dimmer", Section.SYSTEM, true,
            "Lọc dịu mắt & giảm sáng đêm OLED", "OLED night comfort dimmer",
            "Lớp phủ dịu mắt trong cửa sổ ứng dụng (tùy chỉnh cường độ + tự bật đêm, không cần quyền overlay).",
            "In-window warm/dim OLED comfort scrim with custom intensity & dusk-to-dawn schedule (zero overlay perm)."),
    BIOMETRIC_APP_LOCK("biometric_app_lock", Section.SYSTEM, false,
            "Khóa ứng dụng Vân tay & Mã PIN", "Biometric & PIN app lock",
            "Bảo vệ Discord bằng BIOMETRIC_STRONG + PIN PBKDF2-100k, chống brute-force và dọn hộp thoại khi khóa.",
            "Locks Discord with BIOMETRIC_STRONG + PBKDF2-100k PIN, lockout persistence, and dialog sweep."),
    PRIVACY_RECENTS_SHIELD("privacy_recents_shield", Section.SYSTEM, false,
            "Lá chắn Đa nhiệm & Chống chụp màn hình", "Privacy recents shield",
            "Bật FLAG_SECURE có sở hữu để làm đen bản xem trước trong màn hình Đa nhiệm.",
            "Applies an extension-owned FLAG_SECURE shield to hide chat previews in Android Recents."),
    DOUBLE_BACK_EXIT("double_back_exit", Section.SYSTEM, true,
            "Nhấn Back 2 lần để thoát", "Double-back exit guard",
            "Yêu cầu bấm nút Quay lại hai lần ở màn hình chính để tránh thoát nhầm cuộc trò chuyện.",
            "Requires double-pressing Back on MainActivity to prevent accidental app exits."),
    FLOATING_SETTINGS_PILL("floating_settings_pill", Section.SYSTEM, true,
            "Nút nổi nhanh X0R trong ứng dụng", "Floating X0R quick-access pill",
            "Hiển thị nút nổi 'X0R' kéo thả lưu vị trí để mở nhanh Aurora Hub (không cần quyền vẽ đè).",
            "Draggable in-window frosted 'X0R' pill with persisted coordinates (zero overlay permission)."),
    PIN_BUILTIN_BUNDLE("pin_builtin_bundle", Section.SYSTEM, true,
            "Ghim gói Hermes nội bộ (Chặn OTA)", "Pin built-in Hermes bundle (disable OTA)",
            "Khóa Discord luôn chạy assets/index.android.bundle đã vá và chặn OTA tự ghi đè mất patch.",
            "Forces Discord to always run the patched built-in APK bundle and blocks silent OTA overwrites."),
    PASSKEY_RESIGN_HINT("passkey_resign_hint", Section.SYSTEM, true,
            "Gợi ý đăng nhập Passkey bản ký lại", "Passkey re-sign compatibility hint",
            "Thay mã lỗi Google Play 50152 khó hiểu bằng hướng dẫn dùng TOTP/SMS/Mã dự phòng.",
            "Replaces cryptic Play Services 50152 RP-ID error with clear TOTP/SMS/backup-code login guidance."),
    CHANGE_PACKAGE_NAME("change_package_name", Section.SYSTEM, false,
            "Cài song song Discord gốc (Clone)", "Install beside stock Discord (Clone)",
            "Đổi tên gói (mặc định com.discord.x0r), quyền và 11 authority để cài cùng Discord Play Store.",
            "Renames package (default com.discord.x0r), permissions, and all 11 authorities for side-by-side install."),
    CUSTOM_BRANDING("custom_branding", Section.SYSTEM, false,
            "Đổi tên ứng dụng & màu thông báo", "Custom app name & notification accent",
            "Tùy biến nhãn launcher (mặc định Discord X0R) và màu nhấn thông báo đẩy.",
            "Customizes the launcher app label (default Discord X0R) and notification accent color."),
    CRASH_GUARD_CLEANER("crash_guard_cleaner", Section.SYSTEM, true,
            "Lá chắn CrashGuard & Dọn bộ nhớ đệm", "CrashGuard & storage cache cleaner",
            "Tự bảo vệ Chế độ An toàn, nhật ký ẩn mật khẩu/token và dọn cache NIO chống symlink.",
            "Uncaught-exception CrashGuard with Safe Mode, token-redacted logs, and symlink-safe cache cleaner."),
    CUSTOM_FONT_OVERRIDE("custom_font_override", Section.SYSTEM, false,
            "Dùng phông chữ hệ thống hoặc tệp .ttf/.otf", "System & custom font override",
            "Thay phông gg sans bằng phông hệ thống hoặc tệp .ttf/.otf nhập từ Phông chữ & Emoji trong X0R Hub.",
            "Replaces Discord's gg sans family with your system font or a .ttf/.otf imported via the Font & Emoji Studio in X0R Hub."),
    SYSTEM_EMOJI_OVERRIDE("system_emoji_override", Section.SYSTEM, false,
            "Dùng bộ Emoji hệ thống hoặc gói Emoji riêng", "System & custom emoji pack",
            "Vẽ Emoji Unicode bằng phông hệ thống hoặc gói phông màu nhập từ Phông chữ & Emoji trong X0R Hub (giữ nguyên emoji máy chủ).",
            "Renders Unicode emojis with your system or imported color-emoji font via the Font & Emoji Studio in X0R Hub (server emojis untouched)."),
    OLED_BURNIN_GUARD("oled_burnin_guard", Section.SYSTEM, false,
            "Chống lưu ảnh OLED & tự giảm sáng thanh tĩnh", "Adaptive OLED burn-in micro-shift",
            "Dịch chuyển vi mô 1-2px theo chu kỳ khi gọi dài và làm dịu thanh điều hướng tĩnh khi rảnh để bảo vệ màn hình.",
            "Applies subtle periodic 1-2px micro-shifting during long sessions and dims static chrome when idle.");

    public enum Section {
        PRIVACY("Quyền riêng tư & Telemetry", "Privacy & Telemetry"),
        CLEAN_UI("Dọn giao diện & Chống Upsell", "Clean UI & Anti-Upsell"),
        CHAT("Trò chuyện & Tiện ích", "Chat & Productivity"),
        VOICE_MEDIA("Thoại, Media & Hiệu năng", "Voice, Media & Performance"),
        SYSTEM("Hiển thị, Bảo mật & Hệ thống", "Display, Security & System");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
        }

        public String title(boolean vi) {
            return vi ? titleVi : titleEn;
        }
    }

    public final String id;
    public final Section section;
    public final boolean defaultEnabled;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    DiscordPatchFeature(String id, Section section, boolean defaultEnabled,
                        String titleVi, String titleEn, String descVi, String descEn) {
        this.id = id;
        this.section = section;
        this.defaultEnabled = defaultEnabled;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public String title(boolean vi) {
        return vi ? titleVi : titleEn;
    }

    public String description(boolean vi) {
        return vi ? descVi : descEn;
    }

    public static DiscordPatchFeature fromId(String id) {
        if (id == null) return null;
        for (DiscordPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
