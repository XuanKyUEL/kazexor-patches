package app.zaxor.extension.messenger;

/**
 * Curated Messenger X0R flagship feature catalog (85 modular patches),
 * synced 1:1 with Kotlin {@code MessengerFeatureId}.
 *
 * <p>Every feature carries polished 100% Vietnamese ({@code titleVi}/{@code descVi}) and
 * 100% English ({@code titleEn}/{@code descEn}) copy.
 */
public enum MessengerPatchFeature {
    // ── 1. Setup & Coexistence (7) ──────────────────────────────────────────
    INSTALL_BESIDE_META_APPS(
            "install_beside_meta_apps", null, true, Section.SETUP, true,
            "Cài song song với ứng dụng Meta", "Install beside Meta apps",
            "Đổi tên quyền chữ ký trùng lặp để cài mượt cùng Facebook và Instagram.",
            "Namespaces shared signature permissions so Messenger installs alongside Facebook/Instagram."
    ),
    RESTORE_TRUST(
            "restore_trust", null, true, Section.SETUP, true,
            "Khôi phục tin cậy bản ký lại", "Restore screens on re-signed builds",
            "Sửa lỗi màn hình trắng, thông báo đẩy FBNS và mở liên kết Threads/Instagram trên bản APK đã ký lại.",
            "Fixes blank internal screens, FBNS push checks, and patched Threads/Instagram hand-offs."
    ),
    SKIP_PASSKEY_LOGIN(
            "skip_passkey_login", "msg_skip_passkey_login", false, Section.SETUP, false,
            "Bỏ qua đăng nhập Passkey", "Skip passkey sign-in",
            "Tắt lời nhắc Passkey khi đăng nhập để tránh vòng lặp xác thực trên bản APK ký lại, chuyển sang duyệt thiết bị hoặc mật khẩu.",
            "Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval."
    ),
    KEEP_CHAT_POPUPS(
            "keep_chat_popups", "msg_keep_chat_popups", true, Section.SETUP, false,
            "Giữ thông báo bật lên của đoạn chat", "Keep chat pop-ups",
            "Ngăn Messenger tự hạ mức ưu tiên kênh thông báo tin nhắn xuống im lặng và tự nâng lại nếu chưa bị chỉnh thủ công.",
            "Prevents Messenger from demoting the chat notification channel importance and restores pop-ups automatically."
    ),
    CLONE_COMPAT(
            "clone_compat", null, true, Section.SETUP, true,
            "Giữ bản sao đổi tên gói chạy ổn định", "Keep a renamed copy working",
            "Sửa đường dẫn bộ nhớ sao lưu mã hóa, tệp đính kèm TAM và nhà cung cấp đẩy để bản sao đổi gói ứng dụng không bị treo.",
            "Fixes encrypted backup prefs, TAM attachment checks, and push dedup URIs so renamed/cloned Messenger packages run properly."
    ),
    CLONE_INSTALL(
            "clone_install", null, false, Section.SETUP, true,
            "Nhân bản cài dưới tên gói khác", "Clone install under another package name",
            "Cài bản Messenger thứ hai song song với bản gốc dưới tên gói riêng và tên ứng dụng riêng.",
            "Installs a second copy of Messenger beside the original under a separate package name and app label."
    ),
    OPEN_SETTINGS_FROM_MENU(
            "open_settings_from_menu", "msg_open_settings_from_menu", true, Section.SETUP, false,
            "Mở cài đặt từ Menu & nhấn giữ biểu trưng", "Open settings from menu & logo long-press",
            "Thêm lối vào Messenger X0R vào mục Menu và cho phép nhấn giữ dòng chữ Messenger đầu hộp thư để mở nhanh cài đặt.",
            "Adds a Messenger X0R entry to the Menu tab and opens settings when long-pressing the Messenger header wordmark."
    ),

    // ── 2. Privacy, Ghost Mode & Security (19) ──────────────────────────────
    HIDE_READ_RECEIPTS(
            "hide_read_receipts", "msg_hide_read_receipts", true, Section.PRIVACY, false,
            "Ẩn trạng thái đã xem", "Hide read receipts",
            "Chặn gửi báo đã xem ở cả trò chuyện thường, ModularSync lẫn trò chuyện mã hóa E2EE.",
            "Blocks read receipt reports across standard, ModularSync, and E2EE MSYS conversations."
    ),
    LOCAL_READ_STATE(
            "local_read_state", "msg_local_read_state", true, Section.PRIVACY, false,
            "Đánh dấu đã đọc chỉ trên máy này", "Mark as read stays on this phone",
            "Bấm Đánh dấu đã đọc ngoài danh sách chat chỉ xóa in đậm và số chưa đọc trên máy mà không gửi báo Đã xem lên máy chủ.",
            "Pressing Mark as read in the chat list clears unread styling and badge counts locally without notifying the sender."
    ),
    MARK_CHATS_READ_LOCALLY(
            "mark_chats_read_locally", "msg_mark_chats_read_locally", true, Section.PRIVACY, false,
            "Tự đánh dấu đã đọc cục bộ khi mở chat", "Mark chats read locally when opened",
            "Tự động đánh dấu đoạn chat đã đọc ngay trên máy (xóa chữ in đậm và giảm số chưa đọc) khi mở xem mà không gửi báo Đã xem lên máy chủ.",
            "Automatically marks conversations read locally on this phone (clearing bold text and badge counts) when opened, without sending Seen."
    ),
    MARK_READ_BUTTON(
            "mark_read_button", "msg_mark_read_button", true, Section.PRIVACY, false,
            "Nút dấu tích xanh đánh dấu đã đọc cục bộ", "Mark as read button in chat",
            "Thêm nút dấu tích xanh nổi trong đoạn chat: bấm để đánh dấu đã đọc cục bộ không gửi Đã xem, hoặc nhấn giữ để xác nhận gửi Đã xem lên máy chủ.",
            "Adds a floating blue checkmark button in chat: tap to mark read locally without sending Seen, or long-press to confirm sending a remote Seen receipt."
    ),
    HIDE_TYPING_INDICATOR(
            "hide_typing_indicator", "msg_hide_typing", true, Section.PRIVACY, false,
            "Ẩn trạng thái đang gõ", "Hide typing indicator",
            "Chặn báo đang soạn tin ở cả trò chuyện thường lẫn trò chuyện mã hóa E2EE.",
            "Blocks outgoing typing indicators across both regular and E2EE MSYS chats."
    ),
    HIDE_DELIVERY_RECEIPTS(
            "hide_delivery_receipts", "msg_hide_delivery_receipts", false, Section.PRIVACY, false,
            "Ẩn trạng thái đã nhận tin", "Hide delivery receipts",
            "Chặn gửi báo đã nhận tin nhắn an toàn sau khi xả hàng đợi, không tích tụ gói tin.",
            "Drops outbound /t_dr_batch delivery receipts cleanly after holder drain without queuing backlog."
    ),
    APPEAR_OFFLINE(
            "appear_offline", "msg_appear_offline", false, Section.PRIVACY, false,
            "Ẩn trạng thái trực tuyến (Vẫn thấy người khác)", "Appear offline (Keep others' active dots)",
            "Chặn báo trực tuyến chiều gửi đi ở cả 4 kênh nhưng vẫn nhìn thấy chấm xanh của bạn bè.",
            "Suppresses all 4 outbound presence channels while keeping other people's green active dots visible."
    ),
    ANONYMOUS_STORIES(
            "anonymous_stories", "msg_anonymous_stories", true, Section.PRIVACY, false,
            "Xem Tin (Story) ẩn danh", "View stories anonymously",
            "Xem Tin mà không gửi lượt đã xem về máy chủ Meta.",
            "Prevents Messenger from marking stories as seen on Meta servers."
    ),
    KEEP_UNSENT_MESSAGES(
            "keep_unsent_messages", "msg_keep_unsent", true, Section.PRIVACY, false,
            "Chống thu hồi tin nhắn", "Keep unsent messages",
            "Chặn lệnh xóa tin nhắn thu hồi và tự động đánh dấu tin bị gỡ trong Nhật ký tin nhắn.",
            "Blocks message revocation intents and flags recalled messages in Message Log."
    ),
    MESSAGE_LOG(
            "message_log", "msg_message_log", true, Section.PRIVACY, false,
            "Nhật ký tin nhắn (Cả chat tắt thông báo)", "Message log (Including muted chats)",
            "Lưu bản sao cục bộ tin nhắn đến (kể cả cuộc trò chuyện đã tắt chuông) để xem lại trong Messenger X0R.",
            "Records incoming messages locally (including muted chats) for viewing inside Messenger X0R."
    ),
    MESSAGE_LOG_EXPORT(
            "message_log_export", "msg_message_log_export", true, Section.PRIVACY, false,
            "Xuất Nhật ký tin nhắn & Tin thu hồi (TXT / JSON)", "Export message log (TXT & JSON)",
            "Thêm nút xuất nhanh toàn bộ hoặc kết quả lọc Nhật ký tin nhắn ra định dạng văn bản TXT và lưu trữ JSON ngoại tuyến.",
            "Adds 1-tap TXT and JSON archive export buttons inside the local Message & Unsent Log modal."
    ),
    MESSENGER_APP_LOCK(
            "messenger_app_lock", "msg_app_lock", false, Section.PRIVACY, false,
            "Khóa ứng dụng Sinh trắc học & Mã PIN", "Biometric & PIN app lock",
            "Bảo vệ Messenger bằng vân tay, khuôn mặt hoặc mã PIN thiết bị kèm lá chắn chống chụp màn hình tự khóa khi rời ứng dụng (không bị tắt bởi Tạm dừng tổng).",
            "Protects Messenger with BiometricPrompt or device PIN behind a fail-closed FLAG_SECURE shield on resume (immune to Master Pause)."
    ),
    SECURE_CHAT(
            "secure_chat", "msg_secure_chat", false, Section.PRIVACY, false,
            "Khóa riêng tư & ẩn xem trước đa nhiệm", "Secure chat & hide in Recents",
            "Che nội dung Messenger trong màn hình ứng dụng gần đây để bảo vệ tin nhắn riêng tư.",
            "Applies FLAG_SECURE to hide Messenger chat previews in Android Recents."
    ),
    CONFIRM_BEFORE_CALL(
            "confirm_before_call", "msg_confirm_before_call", false, Section.PRIVACY, false,
            "Hỏi xác nhận trước khi gọi", "Ask before a call",
            "Hiện hộp thoại xác nhận trước khi đổ chuông mỗi khi bấm nút gọi thoại hoặc gọi video.",
            "Shows a confirmation dialog before starting an audio or video call so stray taps never ring anyone."
    ),
    RECORD_CALLS(
            "record_calls", "msg_record_calls", false, Section.PRIVACY, true,
            "Ghi âm cuộc gọi thoại & video", "Record calls",
            "Thêm nút Ghi âm nổi trong cuộc gọi để lưu cả hai chiều vào thư mục Recordings/Messenger Calls (không cần root).",
            "Adds a floating Record pill during calls saving dual-side audio to Recordings/Messenger Calls via non-root MediaStore."
    ),
    CLEAN_TRACKING_URLS(
            "clean_tracking_urls", "msg_clean_tracking_urls", true, Section.PRIVACY, false,
            "Làm sạch mã theo dõi liên kết (fbclid / utm)", "Clean tracking URLs",
            "Tự giải nén liên kết chuyển hướng l.facebook.com và xóa sạch fbclid, utm_*, igsh, si trước khi mở trình duyệt.",
            "Unwraps l.facebook.com link shims and strips fbclid, utm_*, igsh, si, and referral parameters before opening links."
    ),
    BLOCK_META_AI_CHATS(
            "block_meta_ai_chats", "msg_block_meta_ai_chats", false, Section.PRIVACY, false,
            "Chặn mở đoạn chat với Meta AI", "Block Meta AI chats",
            "Ngăn mở khung trò chuyện riêng với Meta AI và bot AI từ tìm kiếm, liên kết hoặc danh sách đoạn chat.",
            "Blocks opening direct threads with Meta AI and AI bots from search, links, or the chat list."
    ),
    SHOW_RECOVERY_CODE(
            "show_recovery_code", "msg_show_recovery_code", true, Section.PRIVACY, false,
            "Hiện mã khôi phục E2EE 40 ký tự", "Show 40-character recovery code",
            "Luôn hiển thị tùy chọn tạo mã khôi phục 40 ký tự trong cài đặt Bộ nhớ tin nhắn mã hóa đầu cuối.",
            "Restores the 40-character recovery code option inside end-to-end encrypted Message Storage settings."
    ),
    PRE_SEND_EXIF_SCRUBBER(
            "pre_send_exif_scrubber", "msg_pre_send_exif_scrubber", false, Section.PRIVACY, false,
            "Xóa tọa độ GPS & EXIF ảnh trước khi gửi", "Strip photo GPS & EXIF before send",
            "Tự động gột sạch tọa độ GPS, tên máy ảnh, số sê-ri và dữ liệu XMP/IPTC khỏi ảnh JPEG mà không nén lại chất lượng ảnh (giữ nguyên góc xoay).",
            "Losslessly removes GPS coordinates, camera model, serial, IPTC, and XMP metadata from JPEG uploads while preserving image pixels and orientation."
    ),

    // ── 3. Ads & Meta AI (8) ────────────────────────────────────────────────
    HIDE_INBOX_ADS(
            "hide_inbox_ads", "msg_hide_inbox_ads", true, Section.ADS_AI, false,
            "Chặn quảng cáo trong hộp thư", "Hide inbox ads",
            "Lọc sạch các dòng quảng cáo tài trợ hiển thị ngay trong danh sách cuộc trò chuyện.",
            "Filters sponsored ad thread rows (AdContextData) directly from the Messenger inbox."
    ),
    REMOVE_META_AI(
            "remove_meta_ai", "msg_remove_meta_ai", true, Section.ADS_AI, true,
            "Gỡ toàn diện Meta AI", "Remove Meta AI",
            "Ẩn nút nổi AI, mục AI/MUSE, nút thanh công cụ, gợi ý @Meta AI và toàn bộ cờ cấu hình Meta AI.",
            "Removes Meta AI FAB, AI/MUSE tabs, toolbar buttons, @Meta AI suggestions, and Meta AI MobileConfig flags."
    ),
    HIDE_AI_SUMMARIES(
            "hide_ai_summaries", "msg_hide_ai_summaries", true, Section.ADS_AI, false,
            "Ẩn tóm tắt tin chưa đọc bằng AI", "Hide AI unread summaries",
            "Ẩn nút 'Tóm tắt tin nhắn chưa đọc' của Meta AI trong khung trò chuyện.",
            "Hides the in-chat 'Summarize unread messages' Meta AI pill."
    ),
    HIDE_AI_STICKERS(
            "hide_ai_stickers", "msg_hide_ai_stickers", true, Section.ADS_AI, true,
            "Ẩn công cụ nhãn dán AI", "Hide AI sticker tools",
            "Ẩn mục tạo nhãn dán bằng AI và hàng gợi ý AI trong khay nhãn dán.",
            "Hides AI sticker generation tabs and GenAI suggested rows in the sticker tray."
    ),
    HIDE_INBOX_PROMOTIONS(
            "hide_inbox_promotions", "msg_hide_inbox_promotions", true, Section.ADS_AI, true,
            "Ẩn bảng khuyến mãi trong hộp thư", "Hide inbox promotions",
            "Chặn các bảng quảng bá nhanh hiển thị ngay trên danh sách đoạn chat.",
            "Blocks QuickPromotion banners displayed inside the inbox chat list."
    ),
    HIDE_CHAT_PROMOTIONS(
            "hide_chat_promotions", "msg_hide_chat_promotions", true, Section.ADS_AI, true,
            "Ẩn bảng khuyến mãi trong khung chat", "Hide chat promotions",
            "Chặn các biểu ngữ quảng bá chen ngang bên trong cuộc trò chuyện.",
            "Blocks promotion banners displayed inside conversations."
    ),
    HIDE_GROWTH_PROMPTS(
            "hide_growth_prompts", "msg_hide_growth_prompts", true, Section.ADS_AI, true,
            "Ẩn bảng mời dùng thử & mẹo Ghi chú", "Hide growth & notes upsell prompts",
            "Chặn thẻ quảng bá tính năng mới và bảng hướng dẫn Ghi chú gây phiền.",
            "Blocks growth promotion units and repetitive Notes tip sheets."
    ),
    DISABLE_AUDIENCE_NETWORK(
            "disable_audience_network", null, true, Section.ADS_AI, false,
            "Vô hiệu hóa SDK quảng cáo Audience Network", "Disable Audience Network",
            "Tắt hoạt động AudienceNetworkActivity trong tệp kê khai để chặn SDK quảng cáo bên thứ ba tự khởi chạy.",
            "Disables AudienceNetworkActivity in AndroidManifest.xml so Meta Audience Network ad activities cannot launch."
    ),

    // ── 4. Inbox & Search Declutter (10) ────────────────────────────────────
    HIDE_FACEBOOK_BUTTONS(
            "hide_facebook_buttons", "msg_hide_facebook_buttons", true, Section.DECLUTTER, true,
            "Ẩn các nút & lối tắt Facebook", "Hide Facebook buttons & shortcuts",
            "Ẩn nút nhảy sang Facebook trên thanh công cụ, menu, trang cá nhân và nút chia sẻ Facebook.",
            "Hides Facebook toolbar shortcuts, drawer links, profile links, and share-to-Facebook buttons."
    ),
    HIDE_PYMK(
            "hide_pymk", "msg_hide_pymk", true, Section.DECLUTTER, true,
            "Ẩn gợi ý Những người bạn có thể biết", "Hide People You May Know",
            "Ẩn mục gợi ý kết bạn ở đầu/cuối danh sách chat và trong kết quả tìm kiếm.",
            "Hides People You May Know inbox sections, end-of-list cards, and search suggestions."
    ),
    HIDE_FRIEND_REQUESTS(
            "hide_friend_requests", "msg_hide_friend_requests", true, Section.DECLUTTER, true,
            "Ẩn thẻ lời mời kết bạn trong hộp thư", "Hide friend request cards",
            "Ẩn các thẻ lời mời kết bạn chiếm chỗ trong danh sách trò chuyện (không tự từ chối ai).",
            "Hides friend request cards from the inbox chat list without declining anyone."
    ),
    HIDE_STORIES_TRAY(
            "hide_stories_tray", "msg_hide_stories_tray", false, Section.DECLUTTER, true,
            "Ẩn hàng Tin & Ghi chú", "Hide stories and notes tray",
            "Ẩn hàng bong bóng Tin và Ghi chú phía trên cùng danh sách đoạn chat và thu gọn khoảng trắng thừa.",
            "Hides the horizontal Stories and Notes tray at the top of the Chats tab and collapses empty spacing."
    ),
    HIDE_CREATE_STORY_TILE(
            "hide_create_story_tile", "msg_hide_create_story_tile", false, Section.DECLUTTER, false,
            "Ẩn ô Tạo tin ở đầu hàng Tin", "Hide Create story tile",
            "Gỡ bỏ ô Tạo tin ở đầu hàng Tin & Ghi chú phía trên danh sách đoạn chat.",
            "Removes the Create story tile at the start of the stories and notes row."
    ),
    HIDE_INSTANTS_BUTTON(
            "hide_instants_button", "msg_hide_instants_button", false, Section.DECLUTTER, false,
            "Ẩn nút nổi + Instants", "Hide Instants + button",
            "Ẩn nút dấu cộng trượt ở cạnh phải danh sách đoạn chat và nút Instants dưới bong bóng chat.",
            "Hides the floating Instants/Quicksnap + button on the right edge of the inbox and under chat heads."
    ),
    HIDE_CHOSEN_CHATS(
            "hide_chosen_chats", "msg_hide_chosen_chats", false, Section.DECLUTTER, false,
            "Ẩn các đoạn chat đã chọn khỏi hộp thư", "Hide chosen chats",
            "Thêm mục Ẩn khỏi danh sách chat khi nhấn giữ đoạn chat; đoạn chat ẩn sẽ không tự hiện lại khi có tin mới.",
            "Adds Hide from chat list to the chat long-press menu; hidden chats stay off your main inbox even on new messages."
    ),
    HIDE_SEARCH_SUGGESTED(
            "hide_search_suggested", "msg_hide_search_suggested", false, Section.DECLUTTER, false,
            "Ẩn mục Gợi ý trong Tìm kiếm", "Hide Suggested in search",
            "Ẩn danh sách người được gợi ý trên cùng khi bấm vào ô Tìm kiếm trước lúc gõ.",
            "Hides suggested people shown at the top of Search before you type."
    ),
    HIDE_SEARCH_STRANGERS(
            "hide_search_strangers", "msg_hide_search_strangers", false, Section.DECLUTTER, false,
            "Ẩn người lạ chưa kết bạn trong Tìm kiếm", "Hide people you don't know in search",
            "Chỉ hiện bạn bè và nhóm của bạn khi gõ Tìm kiếm, lọc bỏ tài khoản người lạ để tránh nhắn nhầm.",
            "Filters non-friends and strangers out of Search results while keeping friends and groups."
    ),
    KEEP_SEARCH_BAR(
            "keep_search_bar", "msg_keep_search_bar", false, Section.DECLUTTER, true,
            "Giữ thanh tìm kiếm dạng dài", "Keep the search bar",
            "Giữ nguyên thanh tìm kiếm rộng ở đầu danh sách đoạn chat thay vì bị thu gọn thành một biểu tượng nhỏ.",
            "Keeps the full search bar at the top of the chat list instead of collapsing it into a toolbar icon."
    ),

    // ── 5. Media, Quality & Voice (8) ───────────────────────────────────────
    ORIGINAL_PHOTO_QUALITY(
            "original_photo_quality", "msg_original_photo", true, Section.MEDIA, false,
            "Gửi ảnh chất lượng gốc (Không nén)", "Send photos at original quality",
            "Giữ nguyên ảnh JPEG độ phân giải gốc (tối đa 20MB, giữ đúng góc xoay) thay vì bị nén mờ.",
            "Sends original JPEG image data (up to 20MB, preserving EXIF rotation) instead of re-encoding."
    ),
    ORIGINAL_VIDEO_PASSTHROUGH(
            "original_video_passthrough", "msg_original_video", true, Section.MEDIA, false,
            "Gửi video chất lượng gốc", "Send videos without re-encoding",
            "Bỏ qua bước nén giảm chất lượng video (trong giới hạn 25MB của Messenger) để giữ nguyên độ nét.",
            "Bypasses bitrate-driven video re-encoding (within Messenger's 25MB cap) to keep original quality."
    ),
    FIX_XHE_AUDIO_VIDEO(
            "fix_xhe_audio_video", "msg_fix_xhe_audio", true, Section.MEDIA, false,
            "Sửa lỗi không gửi được video (xHE-AAC)", "Fix videos that won't send (xHE-AAC)",
            "Tự động chuyển luồng âm thanh xHE-AAC sang AAC-LC chuẩn Android khi gửi hoặc chia sẻ video.",
            "Automatically converts xHE-AAC audio tracks to AAC-LC using Android MediaCodec when sharing/sending."
    ),
    FIX_CHAT_HEAD_VIDEO(
            "fix_chat_head_video", "msg_fix_chat_head_video", true, Section.MEDIA, false,
            "Sửa lỗi đen màn hình video bong bóng chat", "Fix videos in chat heads",
            "Khắc phục tình trạng video bị đen hoặc đứng khung hình khi mở trong bong bóng chat.",
            "Draws videos in chat heads on an inline view layer instead of a broken overlay box."
    ),
    FIX_PHOTOS_PICKER(
            "fix_photos_picker", null, true, Section.MEDIA, true,
            "Sửa lỗi bấm nút Google Photos không mở", "Fix Photos picker button not opening",
            "Khắc phục lỗi chặn trình chọn ảnh bên ngoài trên cả khung soạn tin mới và cũ.",
            "Bypasses Meta's fail-closed external media picker filter on both new and legacy composers."
    ),
    SAVE_ANY_STORY(
            "save_any_story", "msg_save_any_story", true, Section.MEDIA, false,
            "Lưu mọi Tin (Story) của người khác", "Save any story",
            "Thêm tùy chọn Lưu vào menu dấu ba chấm (⋮) khi xem Tin ảnh hoặc video của bạn bè để tải thẳng về máy.",
            "Adds Messenger's native Save action to the More options menu on other people's photo and video stories."
    ),
    SAVE_VOICE_BUTTON(
            "save_voice_button", "msg_save_voice_button", true, Section.MEDIA, false,
            "Nút Lưu khi nhấn giữ tin nhắn thoại", "Save button for voice messages",
            "Thêm tùy chọn Lưu tin nhắn thoại ngay trong menu nhấn giữ tin nhắn thoại để tải riêng từng đoạn.",
            "Adds a Save voice message action directly to the voice message long-press menu."
    ),
    SAVE_VOICE_MESSAGES(
            "save_voice_messages", "msg_save_voice_messages", false, Section.MEDIA, false,
            "Tự động lưu tin nhắn thoại khi phát", "Save voice messages you play",
            "Tự động lưu mỗi tin nhắn thoại bạn bấm nghe vào thư mục Recordings/Messenger (chống lưu trùng).",
            "Automatically saves played voice messages to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated)."
    ),

    // ── 6. Conversations & UX (10) ──────────────────────────────────────────
    CHAT_PREVIEW_LONG_PRESS(
            "chat_preview_long_press", "msg_chat_preview_long_press", true, Section.CONVERSATIONS, true,
            "Xem trước đoạn chat khi nhấn giữ", "Preview chats on long press",
            "Bật khung xem trước khi nhấn giữ đoạn chat để đọc trộm mà không gửi báo Đã xem.",
            "Enables long-press chat peeking so you can read conversations without sending Seen."
    ),
    BIGGER_CHAT_PREVIEW(
            "bigger_chat_preview", "msg_bigger_chat_preview", true, Section.CONVERSATIONS, false,
            "Mở rộng khung xem trước đoạn chat (65% + cuộn)", "Bigger chat preview",
            "Tăng chiều cao khung xem trước lên 65% màn hình và cho phép vuốt cuộn đọc lại các tin phía trên.",
            "Expands the long-press chat preview to 65% height and allows dragging to scroll back through messages."
    ),
    KEEP_TAPS_IN_CHAT_PREVIEW(
            "keep_taps_in_chat_preview", "msg_keep_taps_in_chat_preview", false, Section.CONVERSATIONS, false,
            "Giữ thao tác chạm bên trong khung xem trước", "Keep taps in the chat preview",
            "Chạm vào khung xem trước sẽ không tự mở đoạn chat mà gửi thao tác trực tiếp vào khung xem trước (thêm mục Mở đoạn chat bên dưới).",
            "Routes taps inside the long-press preview directly to the previewed chat and adds an Open chat action row."
    ),
    PIN_MORE_CHATS(
            "pin_more_chats", "msg_pin_more_chats", true, Section.CONVERSATIONS, false,
            "Ghim không giới hạn đoạn chat lên đầu", "Pin more chats",
            "Mở rộng giới hạn ghim đoạn chat và lưu thêm các đoạn chat ghim ngay trên máy (tới 20 đoạn chat).",
            "Raises the pinned chat cap and stores overflow pinned conversations locally (up to 20 pinned chats)."
    ),
    TYPING_IN_CHAT_LIST(
            "typing_in_chat_list", "msg_typing_in_chat_list", true, Section.CONVERSATIONS, true,
            "Hiện trạng thái đang nhập ngoài danh sách chat", "Typing indicator in chat list",
            "Bật hiển thị chữ đang nhập ngay trên dòng tin cuối ở danh sách đoạn chat mà không cần bấm mở khung chat.",
            "Enables Messenger's native typing indicator directly on conversation previews in the inbox list."
    ),
    UNSEND_SEVERAL_MESSAGES(
            "unsend_several_messages", "msg_unsend_several_messages", true, Section.CONVERSATIONS, false,
            "Thu hồi hàng loạt nhiều tin nhắn cùng lúc", "Unsend several messages",
            "Thêm nút Chọn thêm vào hộp thoại Thu hồi để tích chọn và gỡ hàng loạt tin nhắn bạn đã gửi.",
            "Adds a Pick more button to the Unsend dialog for batch-unsending multiple sent messages."
    ),
    WRITE_LONGER_NOTES(
            "write_longer_notes", "msg_longer_notes", true, Section.CONVERSATIONS, false,
            "Viết Ghi chú dài hơn (Tới 500 ký tự)", "Write longer notes (Up to 500 chars)",
            "Mở rộng giới hạn 60 ký tự mặc định của Ghi chú lên 120 / 250 / 500 ký tự.",
            "Raises the default 60-character Messenger Notes cap to 120 / 250 / 500 characters."
    ),
    OPEN_LINKS_EXTERNALLY(
            "open_links_externally", "msg_open_links_externally", true, Section.CONVERSATIONS, false,
            "Mở liên kết bằng trình duyệt ngoài", "Open links externally",
            "Luôn mở liên kết web bằng trình duyệt mặc định của máy thay vì trình duyệt tích hợp trong Messenger.",
            "Always opens web links in your system default browser instead of Messenger's in-app browser."
    ),
    DISABLE_DISAPPEARING_SWIPE(
            "disable_disappearing_swipe", "msg_disable_disappearing_swipe", true, Section.CONVERSATIONS, false,
            "Chặn vuốt lên bật tin nhắn tự hủy", "Disable disappearing messages swipe-up",
            "Ngăn việc vô tình vuốt mạnh lên trong khung chat làm bật chế độ tin nhắn tự hủy.",
            "Prevents accidental upward overscroll gestures from activating disappearing messages."
    ),
    BOLD_ITALIC_TEXT(
            "bold_italic_text", "msg_bold_italic_text", true, Section.CONVERSATIONS, false,
            "Chữ đậm & chữ nghiêng trong khung chat", "Bold and italic text",
            "Thêm nút Đậm và Nghiêng vào thanh công cụ khi bôi đen chữ đang soạn (dùng ký tự Unicode hiển thị trên mọi thiết bị).",
            "Adds Bold and Italic formatting actions to the text selection menu using universal Unicode characters."
    ),

    // ── 7. Appearance, iOS 27.3 RC Liquid Glass & Chat Heads (19) ───────────
    LIQUID_GLASS_TAB_BAR(
            "liquid_glass_tab_bar", "msg_liquid_glass_bar", true, Section.APPEARANCE, false,
            "Thanh điều hướng kính lỏng iOS 27.3 RC (X0R)", "iOS 27.3 RC Liquid Glass floating tab bar",
            "Biến thanh điều hướng đáy và ô tìm kiếm đầu hộp thư thành kính lỏng nổi khúc xạ GPU thời gian thực trên Android 12+ với giọt kính trượt, độ nảy lò xo và tự khôi phục khi tắt.",
            "Transforms the bottom navigation dock and top inbox search bar into live GPU-refractive iOS 27.3 RC Liquid Glass with a gliding active drop, spring bounce, and clean stock restore."
    ),
    TRANSLUCENT_CHAT_BARS(
            "translucent_chat_bars", "msg_translucent_chat_bars", true, Section.APPEARANCE, false,
            "Thanh tiêu đề & ô soạn tin kính lỏng iOS 27.3 RC", "iOS 27.3 RC Liquid Glass chat bars",
            "Nâng cấp thanh tiêu đề và ô soạn tin trong khung chat thành lớp kính lỏng khúc xạ GPU thời gian thực trên Android 12+, để tin nhắn cuộn mượt xuyên qua phía sau.",
            "Upgrades the chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with specular frosted fallback on Android 8-11."
    ),
    FLOATING_TAB_BAR(
            "floating_tab_bar", "msg_floating_tab_bar", true, Section.APPEARANCE, true,
            "Thanh điều hướng nổi gốc của Messenger", "Floating tab bar",
            "Bật thanh điều hướng dạng viên thuốc nổi phía trên danh sách trò chuyện.",
            "Switches the bottom bar to Messenger's floating pill layout hovering over your chat list."
    ),
    SEE_THROUGH_TAB_BAR(
            "see_through_tab_bar", "msg_see_through_tab_bar", true, Section.APPEARANCE, false,
            "Thanh điều hướng nổi trong suốt", "See-through tab bar",
            "Chỉnh độ trong suốt của thanh điều hướng nổi để thấy đoạn chat cuộn mượt bên dưới.",
            "Adjusts the opacity of the floating bottom tab bar so chats show smoothly underneath."
    ),
    BLUR_BEHIND_MENUS(
            "blur_behind_menus", "msg_blur_behind_menus", false, Section.APPEARANCE, false,
            "Làm mờ nền phía sau menu (Android 12+)", "Blur behind menus (Android 12+)",
            "Tạo hiệu ứng làm mờ kính kiểu iPhone phía sau menu nhấn giữ tin nhắn, đoạn chat và các hộp thoại nổi.",
            "Adds native GPU backdrop blur behind long-press message/chat menus and popup sheets on Android 12+."
    ),
    ENABLE_CHAT_HEADS_SPLIT(
            "enable_chat_heads_split", "msg_enable_chat_heads", true, Section.APPEARANCE, true,
            "Bật Bong bóng chat & Chia đôi màn hình", "Enable chat heads & split screen",
            "Chọn chế độ Bong bóng chat, Bong bóng Android hoặc Mặc định gốc, đồng thời bật đầy đủ chia đôi màn hình.",
            "Lets you pick Chat Heads, Android Bubbles, or Stock floating mode and unlocks full split-screen resizing."
    ),
    MINICHAT_BOUNDS_ROTATION_GUARD(
            "minichat_bounds_rotation_guard", "msg_minichat_bounds_guard", true, Section.APPEARANCE, false,
            "Chống lệch bong bóng Mini Chat khi xoay màn hình", "Mini Chat rotation & detach guard",
            "Tự khóa tọa độ bong bóng chat trong khung màn hình hiện tại sau khi xoay ngang/dọc hoặc gập màn hình, và dọn sạch trạng thái khi gỡ cửa sổ.",
            "Clamps floating Chat Head coordinates inside active display bounds after rotation or foldable resize and cleans saved state on detach."
    ),
    AMOLED_DARK_THEME(
            "amoled_dark_theme", "msg_amoled_theme", false, Section.APPEARANCE, false,
            "Giao diện đen tuyền AMOLED (Tiết kiệm pin)", "AMOLED pure black theme",
            "Phủ nền đen tuyệt đối #000000 ở Chế độ tối ngay tầng cửa sổ, không gây nóng máy hay hao CPU.",
            "Applies pure #000000 backgrounds in Dark Mode at the Activity window layer with zero CPU spin."
    ),
    MATERIAL_YOU_THEME(
            "material_you_theme", "msg_material_you_theme", false, Section.APPEARANCE, true,
            "Giao diện động Material You (theo hình nền)", "Material You theme",
            "Nhuộm Chế độ tối Messenger theo bảng màu hình nền động Android 12+ (hoặc bảng màu chọn sẵn trên Android 11).",
            "Colors Messenger Dark Mode dynamically using Android 12+ wallpaper Material You palettes."
    ),
    SCREEN_REFRESH_RATE(
            "screen_refresh_rate", "msg_screen_refresh_rate", false, Section.APPEARANCE, false,
            "Tùy chỉnh tần số quét màn hình (60/90/120Hz)", "Screen refresh rate",
            "Yêu cầu màn hình chạy đúng tần số quét đã chọn (60Hz, 90Hz, 120Hz hoặc Tối đa) khi mở Messenger.",
            "Requests your preferred display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows."
    ),
    SLIDE_CHAT_TRANSITIONS(
            "slide_chat_transitions", "msg_slide_chat_transitions", false, Section.APPEARANCE, false,
            "Hiệu ứng trượt ngang khi mở/đóng đoạn chat", "Slide chats in and out",
            "Tạo chuyển động trượt ngang mượt mà kiểu iOS mỗi khi mở đoạn chat hoặc vuốt quay về danh sách.",
            "Applies smooth iOS-style horizontal slide animations when opening and closing conversations."
    ),
    SWIPE_BETWEEN_TABS(
            "swipe_between_tabs", "msg_swipe_between_tabs", false, Section.APPEARANCE, true,
            "Vuốt ngang để chuyển mục thanh điều hướng", "Swipe between tabs",
            "Vuốt trái/phải ngay trên màn hình hộp thư để chuyển nhanh giữa các mục ở thanh điều hướng dưới.",
            "Lets you swipe horizontally across the inbox to switch bottom navigation tabs."
    ),
    HIDE_TAB_BAR_SCROLLING(
            "hide_tab_bar_scrolling", "msg_hide_tab_bar_scrolling", false, Section.APPEARANCE, true,
            "Tự ẩn thanh điều hướng khi cuộn xuống", "Hide the tab bar while scrolling",
            "Tự động trượt ẩn thanh điều hướng dưới cùng khi cuộn danh sách chat xuống và hiện lại khi cuộn lên.",
            "Slides the bottom navigation bar away while scrolling down and reveals it on scroll up."
    ),
    HIDE_TAB_LABELS(
            "hide_tab_labels", "msg_hide_tab_labels", false, Section.APPEARANCE, true,
            "Ẩn chữ dưới biểu tượng thanh điều hướng", "Hide tab labels",
            "Gỡ dòng chữ mô tả dưới thanh điều hướng dưới, chỉ giữ biểu tượng gọn gàng (vẫn giữ trợ năng đọc màn hình).",
            "Removes text labels under bottom bar icons for a cleaner minimal look while keeping accessibility descriptions."
    ),
    HIDE_TAB_BADGES(
            "hide_tab_badges", "msg_hide_tab_badges", false, Section.APPEARANCE, true,
            "Ẩn chấm đỏ & số đếm trên thanh điều hướng", "Hide tab badges",
            "Ẩn các chấm thông báo đỏ và số đếm trên thanh điều hướng dưới cùng và nút Facebook ở góc trên.",
            "Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button."
    ),
    HIDE_STORIES_TAB(
            "hide_stories_tab", "msg_hide_stories_tab", false, Section.APPEARANCE, true,
            "Ẩn mục Tin ở thanh điều hướng dưới", "Hide Stories tab",
            "Gỡ bỏ mục Tin khỏi thanh điều hướng dưới cùng.",
            "Removes the Stories tab from the bottom navigation bar."
    ),
    CUSTOM_HOME_HEADER(
            "custom_home_header", "msg_custom_home_header", false, Section.APPEARANCE, false,
            "Tùy chỉnh tiêu đề Trang chủ", "Custom home header",
            "Thay dòng chữ biểu trưng Messenger ở đầu danh sách đoạn chat bằng tên hoặc dòng chữ riêng của bạn.",
            "Replaces the Messenger wordmark at the top of the inbox with your own custom text and optional centering."
    ),
    USE_SYSTEM_EMOJI(
            "use_system_emoji", "msg_use_system_emoji", false, Section.APPEARANCE, true,
            "Dùng bộ Emoji gốc của điện thoại", "Use system emoji",
            "Hiển thị biểu tượng cảm xúc theo bộ phông Emoji của hệ thống thay vì bộ Emoji của Meta (giữ nguyên biểu tượng Thích).",
            "Renders emoji using your device's native system emoji font instead of Meta's bundled emoji."
    ),
    USE_OWN_FONT(
            "use_own_font", "msg_use_own_font", false, Section.APPEARANCE, true,
            "Dùng phông chữ hệ thống hoặc tệp .ttf/.otf riêng", "Use your own font",
            "Hiển thị văn bản Messenger theo phông chữ của điện thoại hoặc tệp phông .ttf/.otf bạn chọn (giữ nguyên Emoji).",
            "Renders Messenger text in your device's system font or a custom .ttf/.otf file while preserving emoji."
    ),

    // ── 8. Tracking & System (4) ────────────────────────────────────────────
    BLOCK_ANALYTICS(
            "block_analytics", "msg_block_analytics", true, Section.TRACKING, false,
            "Chặn tải lên dữ liệu phân tích hành vi", "Stop analytics uploads",
            "Chặn toàn bộ dịch vụ nền tải lên thống kê sử dụng, lịch trình Google Play và bộ xả XAnalytics (giải phóng wakelock an toàn).",
            "Blocks Analytics2 upload services, bound tasks, in-process upload starters, and XAnalytics flush timers safely."
    ),
    STOP_MQTT_TELEMETRY(
            "stop_mqtt_telemetry", "msg_stop_mqtt_telemetry", true, Section.TRACKING, false,
            "Chặn đo đạc kết nối trực tiếp MQTT", "Stop live connection logging",
            "Thay các gói báo cáo sức khỏe MQTT và nhật ký đẩy thử nghiệm bằng gói ping thuần siêu nhẹ.",
            "Drops MQTT health stats, RTC logs, and experimental push telemetry, falling back to plain pings."
    ),
    STOP_PHONEID_SYNC(
            "stop_phoneid_sync", "msg_stop_phoneid_sync", true, Section.TRACKING, false,
            "Chặn quét danh sách ứng dụng & đồng bộ mã thiết bị", "Stop app list and device ID sharing",
            "Chặn Messenger quét các ứng dụng Meta khác trên máy và chặn phát sóng chia sẻ mã thiết bị PhoneID.",
            "Stops Messenger from enumerating installed Meta apps and broadcasting cross-app PhoneID sync requests."
    ),
    SPOOF_PACKAGE_VERSION(
            "spoof_package_version", null, false, Section.TRACKING, true,
            "Chống Google Play tự cập nhật ghi đè", "Spoof package version",
            "Nâng mã phiên bản lên mức tối đa để chặn Google Play ghi đè (giữ nguyên mã gốc khi ứng dụng tự đọc để tránh lỗi).",
            "Raises android:versionCode to block Play Store overwrites while preserving self-reads of the original version code."
    );

    public enum Section {
        SETUP("Nền tảng & Tương thích", "Setup & Coexistence"),
        PRIVACY("Quyền riêng tư, Tàng hình & Cuộc gọi", "Privacy, Ghost Mode & Calls"),
        ADS_AI("Chặn Quảng cáo & Meta AI", "Ads & Meta AI"),
        DECLUTTER("Dọn dẹp Hộp thư & Thanh điều hướng", "Inbox & Tab Declutter"),
        MEDIA("Ảnh, Video & Tin nhắn thoại", "Media & Voice"),
        CONVERSATIONS("Trò chuyện & Công cụ tinh gọn", "Conversations & Tools"),
        APPEARANCE("Giao diện, Kính lỏng & Chủ đề", "Appearance, Glass & Themes"),
        TRACKING("Chặn Theo dõi & Hệ thống", "Tracking & System");

        public final String titleVi;
        public final String titleEn;

        Section(String titleVi, String titleEn) {
            this.titleVi = titleVi;
            this.titleEn = titleEn;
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

    MessengerPatchFeature(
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

    public boolean isToggleable() {
        return prefKey != null;
    }

    public static MessengerPatchFeature byId(String id) {
        if (id == null) return null;
        for (MessengerPatchFeature f : values()) {
            if (f.id.equals(id)) return f;
        }
        return null;
    }
}
