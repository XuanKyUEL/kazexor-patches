package app.zaxor.extension.instagram;

import java.util.HashMap;
import java.util.Map;

/**
 * Canonical 57-feature curated catalog for Instagram X0R, synced 1:1 with Kotlin {@code InstagramFeatureId}
 * (strictly enforced by {@code InstagramExtensionSyncTest}).
 *
 * Every single feature listed here is backed by a verified bytecode hook or real runtime engine
 * (zero unbacked stubs). Every Vietnamese and English string is written natively with zero cross-language leaks.
 */
public enum InstagramPatchFeature {
    RESTORE_TRUST(
            "restore_trust", null, true, Section.SETUP, false,
            "Khôi phục tin cậy bản ký lại",
            "Restore trust on re-signed builds",
            "Giúp kiểm tra chứng chỉ nội bộ và liên kết sâu chạy mượt khi cài bản đã vá mà vẫn giữ an toàn chữ ký.",
            "Lets internal certificate checks and deep links pass for this re-signed build while protecting signature scope."
    ),
    INSTALL_BESIDE_META_APPS(
            "install_beside_meta_apps", null, true, Section.SETUP, false,
            "Cài song song ứng dụng Meta",
            "Install beside Meta apps",
            "Tách không gian quyền chữ ký Meta để cài mượt cùng Messenger, Facebook và Threads.",
            "Namespaces shared Meta signature permissions to prevent install conflicts beside Messenger, Facebook, and Threads."
    ),
    REMOVE_BUILD_EXPIRED_POPUP(
            "remove_build_expired_popup", "ig_remove_build_expired", true, Section.SETUP, false,
            "Tắt cảnh báo bản dựng hết hạn",
            "Remove build expired popup",
            "Chặn hộp thoại nhắc bản dựng cũ hoặc yêu cầu nâng cấp bắt buộc.",
            "Suppresses build-age lockout dialogs and forced upgrade banners."
    ),
    DISABLE_PLAY_AUTO_UPDATES(
            "disable_play_auto_updates", null, false, Section.SETUP, false,
            "Chặn CH Play tự cập nhật đè",
            "Disable Play Store auto-updates",
            "Nâng mã phiên bản gói lên mức tối đa và trả về mã gốc nội bộ để CH Play không ghi đè bản vá.",
            "Raises manifest version code to maximum while spoofing internal version reads to stop Play Store overwrites."
    ),
    CLONE_INSTAGRAM(
            "clone_instagram", null, false, Section.SETUP, false,
            "Nhân bản cài song song bản gốc",
            "Clone Instagram side-by-side",
            "Đổi tên gói và nhà cung cấp nội dung để cài độc lập song song Instagram gốc.",
            "Renames package, providers, permissions, and safe package literals for side-by-side installation."
    ),
    GMSCORE_SUPPORT(
            "gmscore_support", null, false, Section.SETUP, false,
            "Hỗ trợ microG không cần Google",
            "microG and GmsCore support",
            "Chuyển luồng dịch vụ Google sang microG trên thiết bị không cài dịch vụ Google.",
            "Redirects Google services and cloud messaging namespaces to microG on de-Googled Android devices."
    ),
    TRANSLATED_START_X86(
            "translated_start_x86", null, true, Section.SETUP, false,
            "Khởi chạy ổn định trên thiết bị x86",
            "Start cleanly on x86 devices",
            "Tự động bỏ qua bước bảo vệ trang mã ARM khi chạy qua trình dịch trên Chromebook hoặc giả lập x86, giữ nguyên trên điện thoại ARM.",
            "Skips ARM code-page mprotect on x86 binary-translated hosts while leaving native ARM phones untouched."
    ),
    UNLOCK_DEVELOPER_OPTIONS(
            "unlock_developer_options", "ig_unlock_dev_options", true, Section.TOOLS, true,
            "Mở khóa Tùy chọn nhà phát triển nội bộ",
            "Unlock internal Developer Options",
            "Mở trình đơn thí nghiệm nội bộ của ứng dụng để xem và tinh chỉnh tham số gốc.",
            "Unlocks the hidden internal QuickExperiment and Developer Options menu."
    ),
    MOBILECONFIG_OVERRIDE_ENGINE(
            "mobileconfig_override_engine", "ig_mc_overrides", true, Section.TOOLS, false,
            "Bộ ghi đè cờ cấu hình thời gian thực",
            "Runtime MobileConfig override engine",
            "Ghi đè trực tiếp các cờ đúng/sai, số nguyên, số thực và chuỗi cấu hình cục bộ không cần quyền gốc.",
            "Intercepts runtime boolean, long, double, and string configuration lookups with local JSON overrides."
    ),
    GHOST_STORIES(
            "ghost_stories", "ig_ghost_stories", false, Section.PRIVACY, false,
            "Xem Tin ẩn danh",
            "View stories anonymously",
            "Ngăn gửi trạng thái đã xem Tin tới máy chủ để tên bạn không hiện trong danh sách người xem.",
            "Blocks story seen-state requests so your account never appears in the viewer list."
    ),
    GHOST_LIVE(
            "ghost_live", "ig_ghost_live", false, Section.PRIVACY, false,
            "Xem phát trực tiếp ẩn danh",
            "View live streams anonymously",
            "Chặn tín hiệu tham gia và nhịp tim đếm người xem khi vào phòng phát trực tiếp.",
            "Blocks live viewer heartbeat and join beacons when watching broadcasts."
    ),
    GHOST_DM_SEEN(
            "ghost_dm_seen", "ig_ghost_dm_seen", false, Section.PRIVACY, false,
            "Ẩn trạng thái đã xem tin nhắn",
            "Hide DM read receipts",
            "Chặn gửi biên nhận đã đọc tin nhắn nhưng vẫn tự đồng bộ đã đọc trên màn hình của bạn.",
            "Suppresses outbound read-receipt mutations while reconciling read state locally on your device."
    ),
    MARK_READ_AFTER_REPLY(
            "mark_read_after_reply", "ig_mark_read_after_reply", false, Section.PRIVACY, false,
            "Tự đánh dấu đã xem sau khi trả lời",
            "Auto-mark DM read after reply",
            "Khi đang ẩn đã xem, tạm mở một nhịp để đánh dấu đã đọc ngay lúc bạn thực sự gửi tin phản hồi.",
            "Allows a single read-receipt window immediately after you send a reply inside a thread."
    ),
    GHOST_TYPING(
            "ghost_typing", "ig_ghost_typing", false, Section.PRIVACY, false,
            "Ẩn trạng thái đang nhập tin",
            "Hide typing indicator",
            "Chặn gói tin báo đang soạn tin nhắn gửi tới đối phương trong hội thoại.",
            "Blocks outbound typing-activity indicators while composing messages."
    ),
    GHOST_ONLINE_STATUS(
            "ghost_online_status", "ig_ghost_online_status", false, Section.PRIVACY, false,
            "Ẩn trạng thái đang hoạt động",
            "Hide active online status",
            "Chặn các yêu cầu cập nhật chấm xanh hoạt động trực tuyến của tài khoản.",
            "Suppresses presence heartbeat endpoints that broadcast online availability."
    ),
    GHOST_FEED_HISTORY(
            "ghost_feed_history", "ig_ghost_feed_history", false, Section.PRIVACY, false,
            "Không gửi lịch sử xem bảng tin",
            "Block feed and Reels watch history",
            "Chặn gửi nhật ký thời lượng dừng xem bài viết và thước phim về máy chủ gợi ý.",
            "Drops outbound feed and Reels watch-duration impression beacons."
    ),
    SANITIZE_SHARE_LINKS(
            "sanitize_share_links", "ig_sanitize_share_links", true, Section.PRIVACY, false,
            "Làm sạch mã theo dõi liên kết chia sẻ",
            "Sanitize sharing links",
            "Tự động xóa tham số theo dõi tài khoản khi sao chép hoặc chia sẻ liên kết bài viết.",
            "Strips tracking parameters such as igsh and utm tags from copied and shared links."
    ),
    OPEN_LINKS_EXTERNALLY(
            "open_links_externally", "ig_open_links_externally", false, Section.PRIVACY, false,
            "Mở liên kết bằng trình duyệt ngoài",
            "Open links in external browser",
            "Bỏ qua trình duyệt nội bộ, gỡ chuyển hướng trung gian an toàn và chỉ cho phép liên kết web hợp lệ.",
            "Bypasses the in-app browser, strictly unwraps redirectors, and restricts external launches to http/https."
    ),
    HIDE_GALLERY_LOCATIONS(
            "hide_gallery_locations", "ig_hide_gallery_locations", false, Section.PRIVACY, false,
            "Giấu vị trí ảnh và video thư viện",
            "Keep photo locations from Instagram",
            "Ngăn Instagram đọc tọa độ GPS từ ảnh và video trong thư viện qua MediaStore và siêu dữ liệu EXIF.",
            "Blocks Instagram from reading gallery GPS locations via MediaStore setRequireOriginal, gallery items, and EXIF tags."
    ),
    HIDE_FEED_ADS(
            "hide_feed_ads", "ig_hide_feed_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo trên bảng tin",
            "Hide Feed and inline sponsored ads",
            "Lọc sạch bài đăng tài trợ ngay từ tầng phân tích dữ liệu và tầng mạng mà không làm trống dòng thời gian.",
            "Drops sponsored feed posts at both the JSON-parse and Tigon network layers without blank gaps."
    ),
    HIDE_REELS_STORIES_ADS(
            "hide_reels_stories_ads", "ig_hide_reels_stories_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo Thước phim và Tin",
            "Hide Reels, Stories, and Explore ads",
            "Ngắt bộ chèn quảng cáo vào luồng Thước phim, Tin và Khám phá ngay trước khi hiển thị.",
            "Stops the client ad-pod injection engine across Reels, Stories, and Explore surfaces."
    ),
    HIDE_SUGGESTED_POSTS(
            "hide_suggested_posts", "ig_hide_suggested_posts", true, Section.ADS_AI, false,
            "Ẩn bài viết gợi ý trên bảng tin",
            "Hide suggested posts and netego units",
            "Loại bỏ bài gợi ý từ tài khoản chưa theo dõi, khảo sát và thẻ chèn giữa bảng tin.",
            "Filters suggested posts, netego carousels, and end-of-feed recommendations from Home."
    ),
    HIDE_PAID_PARTNERSHIPS(
            "hide_paid_partnerships", "ig_hide_paid_partnerships", false, Section.ADS_AI, false,
            "Ẩn bài hợp tác trả phí",
            "Hide paid partnership posts",
            "Lọc các bài viết và thước phim gắn nhãn hợp tác thương hiệu trả phí.",
            "Filters branded content and paid-partnership sponsored units from feeds."
    ),
    HIDE_META_AI(
            "hide_meta_ai", "ig_hide_meta_ai", true, Section.ADS_AI, false,
            "Gỡ bỏ trí tuệ nhân tạo Meta khắp nơi",
            "Remove Meta AI and Muse everywhere",
            "Ẩn thẻ bảng tin trí tuệ nhân tạo, nút chia sẻ và các biểu ngữ mời gọi Meta AI.",
            "Removes Meta AI and Muse feed units, share targets, network calls, and quick promotions."
    ),
    HIDE_SHOPPING_AND_PROMOS(
            "hide_shopping_and_promos", "ig_hide_shopping_promos", false, Section.ADS_AI, false,
            "Ẩn thẻ mua sắm và biểu ngữ quảng bá",
            "Hide shopping tags and promos",
            "Dọn sạch biểu ngữ nhắc nhở, thẻ sản phẩm và khu vực quảng bá trên ứng dụng.",
            "Hides promotional megaphones and shopping product overlays."
    ),
    DISABLE_DOUBLE_TAP_LIKE(
            "disable_double_tap_like", "ig_disable_double_tap_like", false, Section.FEED, false,
            "Tắt chạm đúp để thả tim",
            "Disable double-tap to like",
            "Ngăn thả tim nhầm khi chạm đúp vào bài viết, Thước phim, bình luận hoặc tin nhắn.",
            "Blocks accidental double-tap likes across Feed posts, Reels, comments, and chat messages."
    ),
    DISABLE_REELS_COMPLETELY(
            "disable_reels_completely", "ig_disable_reels", false, Section.REELS, false,
            "Khóa hoàn toàn Thước phim",
            "Disable Reels completely",
            "Chặn luồng tải Thước phim và ẩn thẻ Thước phim để chống cuốn vào video ngắn.",
            "Blocks Reels discovery streams and hides Reels surfaces for distraction-free focus."
    ),
    STOP_VIDEO_LOOPING(
            "stop_video_looping", "ig_stop_video_looping", false, Section.REELS, false,
            "Tắt tự động lặp lại video",
            "Stop video looping",
            "Ngăn Thước phim và video trên bảng tin lặp vô hạn sau khi phát xong một lượt.",
            "Prevents Reels and feed videos from looping endlessly after finishing playback."
    ),
    DISABLE_VIDEO_AUTOPLAY(
            "disable_video_autoplay", "ig_disable_video_autoplay", false, Section.REELS, false,
            "Tắt tự động phát video (chạm để phát)",
            "Disable video autoplay",
            "Giữ video đứng yên khi lướt bảng tin và chỉ phát khi bạn chủ động chạm vào.",
            "Stops videos from autoplaying as you scroll and plays only when you tap."
    ),
    START_MEDIA_WITH_SOUND(
            "start_media_with_sound", "ig_start_media_with_sound", false, Section.REELS, false,
            "Tự mở âm thanh khi xem Thước phim và Tin",
            "Start Reels and Stories with sound",
            "Tự bật tiếng khi mở Thước phim hoặc Tin nếu điện thoại đang bật âm lượng, và tự tắt lại khi thoát.",
            "Automatically unmutes Reels and Stories when media volume is up and restores mute on exit."
    ),
    STORY_MENTION_INDICATOR(
            "story_mention_indicator", "ig_story_mentions", true, Section.STORIES, false,
            "Ghi nhận thẻ nhắc ẩn trên Tin",
            "Inspect hidden Story mentions",
            "Phát hiện các tài khoản bị thu nhỏ hoặc giấu kín trong nhãn gắn thẻ của Tin và lưu nhật ký cục bộ.",
            "Inspects hidden or shrunken account mentions on bound Story items in local diagnostics."
    ),
    STOP_STORY_AUTO_ADVANCE(
            "stop_story_auto_advance", "ig_stop_story_auto_advance", false, Section.STORIES, false,
            "Chặn Tin tự động chuyển tiếp",
            "Stop Story auto-advance",
            "Giữ nguyên Tin hiện tại khi thanh thời gian chạy hết để bạn đọc kỹ hơn trước khi chạm chuyển.",
            "Holds the current Story when its timer finishes instead of automatically advancing to the next item."
    ),
    KEEP_STORIES_PLAYING_ON_ZOOM(
            "keep_stories_playing_on_zoom", "ig_keep_story_zoom_play", false, Section.STORIES, false,
            "Giữ Tin tiếp tục phát khi phóng to",
            "Keep stories playing while zooming",
            "Ngăn việc chụm hai ngón phóng to làm tạm dừng Tin video, nhưng vẫn giữ nguyên tạm dừng khi bạn nhấn giữ trước đó.",
            "Keeps video Stories playing while pinching to zoom while preserving manual long-press pauses."
    ),
    KEEP_DM_SCROLL_POSITION(
            "keep_dm_scroll_position", "ig_keep_dm_scroll", true, Section.DM, false,
            "Giữ nguyên vị trí cuộn khi trả lời tin nhắn",
            "Keep DM scroll position on reply",
            "Ngăn đoạn chat tự giật xuống cuối trang khi bạn đang đọc lại tin cũ và trả lời.",
            "Prevents the Direct thread from snapping to the bottom when replying to older messages."
    ),
    HIDE_NOTES_TRAY(
            "hide_notes_tray", "ig_hide_notes_tray", false, Section.DM, false,
            "Ẩn hàng Ghi chú trong hộp thư",
            "Hide Notes tray in Direct inbox",
            "Dọn sạch bong bóng ghi chú phía trên danh sách tin nhắn ở cả giao diện mới và cũ.",
            "Removes the Notes bubble tray from the Direct inbox across View and Compose layouts."
    ),
    DISABLE_DISAPPEARING_SWIPE(
            "disable_disappearing_swipe", "ig_disable_vanish_swipe", false, Section.DM, false,
            "Chặn vuốt bật chế độ tin nhắn tự hủy",
            "Disable Vanish Mode swipe-up",
            "Vô hiệu hóa thao tác vuốt từ đáy màn hình làm bật nhầm chế độ trò chuyện tự xóa.",
            "Blocks the bottom pull-up gesture that accidentally enters Vanish Mode."
    ),
    DOWNLOAD_MEDIA_HD(
            "download_media_hd", "ig_download_media_hd", true, Section.MEDIA, false,
            "Tải ảnh, Thước phim và Tin chất lượng gốc",
            "Download Posts, Reels, and Stories HD",
            "Tải thẳng tệp độ phân giải cao về thư viện qua MediaStore chuẩn không dính hình mờ.",
            "Downloads full-resolution photos, Reels, carousels, and Stories cleanly via Scoped Storage MediaStore."
    ),
    SAVE_PROFILE_PICTURE(
            "save_profile_picture", "ig_save_profile_pic", true, Section.MEDIA, false,
            "Xem và lưu ảnh đại diện siêu nét",
            "View and save HD profile pictures",
            "Nhấn giữ ảnh đại diện trên bất kỳ trang cá nhân nào để tải ngay bản chất lượng cao.",
            "Long-press any profile avatar to download the full-resolution HD profile picture."
    ),
    FULL_RESOLUTION_UPLOADS(
            "full_resolution_uploads", "ig_full_res_uploads", false, Section.MEDIA, false,
            "Tải lên ảnh và Tin giữ nguyên chất lượng",
            "High-quality photo and Story uploads",
            "Nâng chất lượng nén JPEG cục bộ lên mức tối đa để ảnh đăng bớt vỡ hạt và nhòe màu.",
            "Boosts local JPEG compression quality to 100% before upload to minimize blur and banding."
    ),
    PRESERVE_POST_CAPTION(
            "preserve_post_caption", "ig_preserve_caption", true, Section.MEDIA, false,
            "Sửa lỗi mất nội dung chú thích khi đăng bài",
            "Preserve post caption draft fix",
            "Giữ nguyên văn bản chú thích vừa gõ khi chuyển bước chỉnh sửa bài viết mới.",
            "Fixes the upstream draft bug that wipes typed captions when advancing publish steps."
    ),
    DOWNLOAD_DM_VOICE_AND_MEDIA(
            "download_dm_voice_and_media", "ig_download_dm_voice_media", true, Section.MEDIA, false,
            "Tải tin nhắn thoại và phương tiện trong chat",
            "Download DM voice notes and media",
            "Mở nút Lưu trong thực đơn tin nhắn để tải ghi âm về thư mục Nhạc và lưu ảnh hoặc video trong chat.",
            "Enables Save in chat message menus to download voice notes to Music and save chat media."
    ),
    STRIP_UPLOAD_EXIF_GPS(
            "strip_upload_exif_gps", "ig_strip_upload_exif_gps", true, Section.MEDIA, false,
            "Xóa siêu dữ liệu EXIF và vị trí GPS khi tải ảnh lên",
            "Strip photo EXIF and GPS on upload",
            "Tự động gỡ toàn bộ thông tin máy ảnh, thời gian và tọa độ vị trí khỏi ảnh JPEG trước khi đăng.",
            "Losslessly scrubs camera EXIF, GPS coordinates, IPTC, and comments from uploaded JPEG photos."
    ),
    AMOLED_PURE_BLACK(
            "amoled_pure_black", "ig_amoled_pure_black", false, Section.APPEARANCE, true,
            "Giao diện đen tuyền tiết kiệm màn hình OLED",
            "True AMOLED pure-black theme",
            "Chuyển nền xám tối sang đen tuyền ở cả tài nguyên và giao diện Compose (khởi động lại để áp dụng hoàn toàn).",
            "Switches dark surfaces to true pure black across XML and Compose themes (restart for full effect)."
    ),
    CUSTOMIZE_NAV_TABS(
            "customize_nav_tabs", "ig_customize_nav_tabs", false, Section.APPEARANCE, true,
            "Tùy chỉnh ẩn hiện thẻ thanh điều hướng",
            "Customize bottom navigation tabs",
            "Ẩn các thẻ không dùng như Thước phim, Khám phá hoặc Đăng mới và chọn thẻ mở mặc định.",
            "Hides unwanted bottom tabs such as Reels, Explore, or Create and overrides the startup tab."
    ),
    HIDE_PROFILE_THREADS_BUTTON(
            "hide_profile_threads_button", "ig_hide_profile_threads", false, Section.APPEARANCE, false,
            "Ẩn nút và thẻ quảng bá Threads trên hồ sơ",
            "Hide Threads button on profiles",
            "Loại bỏ biểu tượng Threads trên thanh đầu trang cá nhân và thẻ liên kết Threads dưới tiểu sử.",
            "Removes the Threads icon from the profile action bar and hides the Threads bio badge."
    ),
    SHOW_FOLLOWS_YOU_BADGE(
            "show_follows_you_badge", "ig_show_follows_you_badge", true, Section.APPEARANCE, false,
            "Hiện nhãn đang theo dõi bạn trên hồ sơ",
            "Show if a profile follows you",
            "Hiển thị trực tiếp trạng thái Theo dõi bạn, Theo dõi lẫn nhau hoặc Không theo dõi bạn ngay cạnh tên hồ sơ.",
            "Displays Follows you, Mutual, or Doesn't follow you directly beside the profile header name."
    ),
    REMOVE_BOTTOM_SPACE(
            "remove_bottom_space", "ig_remove_bottom_space", false, Section.APPEARANCE, true,
            "Xóa khoảng trống thừa dưới thanh điều hướng",
            "Remove empty space under bottom bar",
            "Loại bỏ khoảng đệm đoán chiều cao thanh điều hướng bị thừa trên máy ẩn thanh cử chỉ hoặc cửa sổ nổi.",
            "Removes the guessed navigation bar gap under the tab bar when the gesture hint is hidden or in pop-up view."
    ),
    BLOCK_TELEMETRY_TRACKERS(
            "block_telemetry_trackers", "ig_block_telemetry", true, Section.SYSTEM, false,
            "Chặn thu thập nhật ký và mã quảng cáo",
            "Block Analytics2 and AD_ID trackers",
            "Cắt đứt các luồng gửi thống kê hành vi, quảng cáo và đồng bộ danh bạ ngầm về máy chủ.",
            "Blocks background Analytics2 telemetry uploads, ad-tracking beacons, and silent data pings."
    ),
    FIX_NOTIFICATION_REGISTRATION_CRASH(
            "fix_notification_registration_crash", null, true, Section.SYSTEM, false,
            "Sửa lỗi văng khi đăng ký thông báo đẩy (Android 12+)",
            "Fix push notification registration crash (Android 12+)",
            "Bổ sung cờ PendingIntent.FLAG_IMMUTABLE khi đăng ký mã thông báo để tránh văng ứng dụng lúc mở trên Android 12 trở lên.",
            "Ensures PendingIntent.FLAG_IMMUTABLE on IID token registration broadcasts to prevent Android 12+ startup crashes."
    ),
    COPY_AND_SAVE_COMMENTS(
            "copy_and_save_comments", "ig_wo_copy_save_comments", true, Section.FEED, false,
            "Sao chép, lưu ảnh và tìm kiếm trong bình luận",
            "Copy comments, save comment photos and search",
            "Sao chép nội dung bình luận và tên người viết một chạm, lưu ảnh bình luận sắc nét và tìm theo từ khóa.",
            "Adds one-tap comment text copy, full-res comment photo saving, and keyword search across comments."
    ),
    REEL_SEEK_BAR_ALWAYS(
            "reel_seek_bar_always", "ig_wo_reel_seek_bar_always", true, Section.REELS, true,
            "Luôn hiển thị thanh tua trên mọi Thước phim",
            "Always show Reel seek bar",
            "Hiển thị thanh kéo tua thời gian trên tất cả Thước phim bất kể ngắn hay dài.",
            "Shows the scrubbing bar on every Reel regardless of video duration by lifting the length gate."
    ),
    BACKGROUND_PLAY_AND_PIP(
            "background_play_and_pip", "ig_wo_bg_play_and_pip", false, Section.MEDIA, false,
            "Phát nhạc nền và cửa sổ nổi Picture-in-Picture",
            "Background audio play and Picture-in-Picture",
            "Tiếp tục phát âm thanh Thước phim, video và Tin dưới nền hoặc thu nhỏ cửa sổ nổi khi chuyển ứng dụng.",
            "Keeps Reels, feed videos, and Stories playing in the background or floating Picture-in-Picture window."
    ),
    UPLOAD_FULL_QUALITY_VIDEO(
            "upload_full_quality_video", "ig_wo_upload_full_quality_video", true, Section.MEDIA, false,
            "Tải lên Tin và video chất lượng gốc tối đa",
            "Upload Stories and videos at full quality",
            "Nâng trần bitrate, độ phân giải và tốc độ khung hình khi đăng Tin và Thước phim sắc nét.",
            "Lifts Instagram Story and Reel upload bitrate, resolution, and frame-rate ceilings for crisp uploads."
    ),
    RUN_WITHOUT_PLAY_SERVICES(
            "run_without_play_services", "ig_wt_without_play_services", true, Section.SETUP, true,
            "Chạy ổn định không cần Google Play Services",
            "Run without Google Play Services",
            "Gắn cờ bất biến cho PendingIntent Firebase để Instagram không văng khi đăng nhập trên máy không cài Google Play hoặc dùng microG.",
            "Marks Firebase token PendingIntents immutable so Instagram stays stable on Android 12+ devices without Google Play Services."
    ),
    SAVE_DELETED_DM_MESSAGES(
            "save_deleted_dm_messages", "ig_wt_save_deleted_dm", false, Section.DM, false,
            "Lưu cục bộ tin nhắn trực tiếp bị thu hồi",
            "Save deleted and unsent DM messages",
            "Ghi lại cục bộ trên máy nội dung tin nhắn đã nhận trước khi người gửi thu hồi, có thể xem và xóa bất cứ lúc nào.",
            "Archives received Direct Messages locally on-device when a sender unsends them, with one-tap clear in X0R Hub."
    ),
    HIDE_THREADS_CROSSPOSTS(
            "hide_threads_crossposts", "ig_wt_hide_threads_crossposts", true, Section.FEED, false,
            "Ẩn bài chéo Threads và thẻ Barcelona trên Bảng tin",
            "Hide Threads cross-posts and Barcelona cards",
            "Lọc sạch băng chuyền quảng bá bài viết từ Threads xen ngang trong Bảng tin chính của Instagram.",
            "Filters Threads cross-post teaser carousels and Barcelona promo units from your Home feed."
    ),
    HIDE_BOOST_PROMOTE_UPSELLS(
            "hide_boost_promote_upsells", "ig_wt_hide_boost_promote", true, Section.ADS_AI, false,
            "Ẩn nút Quảng cáo bài viết và lời mời chạy Boost",
            "Hide Boost Post and Ad Promote upsells",
            "Ẩn biểu ngữ mời trả tiền chạy quảng cáo và nút Quảng cáo bài viết cho tài khoản Sáng tạo và Doanh nghiệp.",
            "Suppresses Boost Post and Promote Reel ad-spend upsell banners and endpoints for creator accounts."
    );

    public enum Section {
        PRIVACY("Quyền riêng tư & Ẩn danh", "Privacy & Ghost Mode", 0xFFF43F5E),
        ADS_AI("Quảng cáo & Trí tuệ nhân tạo", "Ads & Meta AI", 0xFFFB923C),
        FEED("Bảng tin & Tập trung", "Feed & Focus", 0xFF34D399),
        REELS("Điều khiển Thước phim", "Reels Controls", 0xFFA78BFA),
        STORIES("Điều khiển Tin", "Stories Controls", 0xFF38BDF8),
        DM("Tin nhắn trực tiếp", "Direct Messages", 0xFF60A5FA),
        MEDIA("Tải phương tiện & Sáng tạo", "Media & Creation", 0xFF2DD4BF),
        APPEARANCE("Giao diện & Hiển thị", "Appearance & Display", 0xFFE879F9),
        TOOLS("Công cụ chuyên sâu", "Power Tools", 0xFFFBBF24),
        SYSTEM("Hệ thống & Tiết kiệm pin", "Telemetry & System", 0xFF94A3B8),
        SETUP("Cài đặt gốc & Tương thích", "Setup & Compatibility", 0xFF818CF8);

        public final String titleVi;
        public final String titleEn;
        public final int accentColor;

        Section(String titleVi, String titleEn, int accentColor) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
            this.accentColor = accentColor;
        }

        public String localizedTitle() {
            return InstagramI18n.t(titleVi, titleEn);
        }
    }

    public final String id;
    public final String prefKey;
    public final boolean defaultEnabled;
    public final Section section;
    public final boolean restartRequired;
    public final String titleVi;
    public final String titleEn;
    public final String descVi;
    public final String descEn;

    private static final Map<String, InstagramPatchFeature> BY_ID = new HashMap<>();

    static {
        for (InstagramPatchFeature f : values()) {
            BY_ID.put(f.id, f);
        }
    }

    InstagramPatchFeature(
            String id,
            String prefKey,
            boolean defaultEnabled,
            Section section,
            boolean restartRequired,
            String titleVi,
            String titleEn,
            String descVi,
            String descEn
    ) {
        this.id = id;
        this.prefKey = prefKey;
        this.defaultEnabled = defaultEnabled;
        this.section = section;
        this.restartRequired = restartRequired;
        this.titleVi = titleVi;
        this.titleEn = titleEn;
        this.descVi = descVi;
        this.descEn = descEn;
    }

    public static InstagramPatchFeature byId(String id) {
        return id != null ? BY_ID.get(id) : null;
    }

    public boolean isToggleable() {
        return prefKey != null;
    }

    public String localizedTitle() {
        return InstagramI18n.t(titleVi, titleEn);
    }

    public String localizedDesc() {
        return InstagramI18n.t(descVi, descEn);
    }
}
