# KazeXor Patches

> **Ngôn ngữ / Language:** 🇻🇳 **Tiếng Việt** *(bên dưới)* · 🇬🇧 [**English**](#english)

Gói bản vá Android không cần root tương thích với [Morphe](https://morphe.software), tập trung chuyên sâu vào **4 ứng dụng Android** (**Zalo**, **Locket Widget**, **Netflix** và **Google Photos** — `378` bản vá clean-room, tinh gọn không bloat).

[Thêm vào Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [Hướng dẫn bản vá](docs/PATCHES.md) · [Danh mục bản vá đầy đủ](PATCHES.md) · [Nguồn gốc & Tính nguyên bản](docs/PROVENANCE.md) · [Gói Upstream](docs/UPSTREAM.md) · [Thông báo bên thứ ba](THIRD_PARTY_NOTICES.md)

## Tổng Quan

KazeXor Patches là bộ bản vá Morphe chuyên sâu theo giấy phép GPL-3.0, được xây dựng trên nền tảng mở rộng Android không cần root nguyên bản của dự án (`shared-ui/`). Để tránh trùng lặp hoặc thổi phồng số lượng bản vá so với các kho cộng đồng chuyên biệt từng ứng dụng, toàn bộ 15 bộ ứng dụng bên thứ ba bị chồng chéo (Facebook, Messenger, Instagram, Threads, TikTok, Discord, Google Maps, SoundCloud, Spotify, Chess.com, CapCut, Tinder, Gmail, Duolingo và Facebook Lite) đã được gỡ bỏ vĩnh viễn. Gói bản vá hiện tập trung tuyệt đối vào:

- **Các mô-đun nền tảng KazeXor phát triển độc lập (`shared-ui/`):** Giao diện thích ứng **Aurora X0R v4.0** & Theme Studio, bộ máy bản địa hóa Cài đặt Bản vá ngoại tuyến **222 ngôn ngữ (248 locale / 17 RTL)**, Trung tâm Hỗ trợ & Chẩn đoán Thông minh tự ẩn danh PII tuyến tính `O(N)`, và các lớp bảo vệ an toàn bytecode D8 `RETURN_VOID` dùng chung (`patches/.../shared/`).
- **Bộ bản vá chuyên sâu cho 4 ứng dụng (Zalo, Locket Widget, Netflix và Google Photos):** Kết hợp kỹ thuật nguyên bản của KazeXor (Zalo: bảo vệ chống lừa đảo/OCR/VietQR/giảm sáng OLED ngay trên thiết bị & ghi âm cuộc gọi thuần Java; Locket: Camera Studio Pro với 3D LUT `.cube`, Photobooth, Dual-Cam PiP, chuyển mã AVC & Wrapped ngoại tuyến; Netflix: cử chỉ vuốt kiểu MX an toàn Widevine-L1, lặp A-B, bộ máy phụ đề tùy biến, Cinema Audio DSP & bộ điều tiết tần số quét theo nhiệt độ; Google Photos: bộ xóa EXIF JPEG chuẩn ITU-T T.81 không suy hao, hook ART không dùng thanh ghi tạm & Khóa ứng dụng PBKDF2-100k) cùng các nền tảng GPL-3.0 cộng đồng được ghi nhận nguồn đầy đủ.
- **Tái sử dụng hạ tầng khung Morphe:** `MorpheApp/morphe-patcher`, các mẫu thiết kế từ `MorpheApp/morphe-patches` và tích hợp `MorpheApp/MicroG-RE`.

Xem danh sách chi tiết từng bản vá tại [`PATCHES.md`](PATCHES.md); phân loại nguồn gốc ở mức mã nguồn tại [`docs/PROVENANCE.md`](docs/PROVENANCE.md); và sổ cái ghi công kho nguồn đầy đủ tại [`docs/UPSTREAM.md`](docs/UPSTREAM.md).

## Điểm Khác Biệt Của KazeXor

1. **Nền Tảng Dùng Chung Thống Nhất (`shared-ui/`, 20 mô-đun Java / ~20,5 nghìn dòng mã):** Cả 4 ứng dụng dùng chung bộ máy cài đặt **Aurora X0R v4.0** phát triển độc lập: hiệu ứng giao diện AGSL `RuntimeShader` độ phân giải một phần tư (`0.25x`) có cơ chế dự phòng không cấp phát bộ nhớ trên Android 8–12 (`AuroraGraphics.java`), bộ điều tiết theo nhiệt độ và ngân sách khung hình (`AuroraPerformanceGovernor.java`), mã chia sẻ giao diện `X0R1` kiểm lỗi CRC32, bộ máy bản địa hóa Cài đặt Bản vá ngoại tuyến **222 ngôn ngữ (+26 biến thể vùng = 248 locale, 17 RTL)** (`AuroraGlobalStrings.java`, `AuroraLocaleSearchEngine.java`), và **Trung tâm Hỗ trợ & Chẩn đoán Thông minh** tích hợp ngay trong ứng dụng với bộ lọc PII/token tuyến tính `O(N)` (`AuroraRedactor.java`).
2. **Tính Năng Nguyên Bản Theo Từng Ứng Dụng:**
   - **Zalo:** Khiên chống lừa đảo/Punycode chỉ dùng `HEAD` chống SSRF, bộ trích xuất thực thể ngân hàng/số điện thoại/mã vận đơn ngoại tuyến, bộ nhận diện chữ OCR & giải mã VietQR ngay trên máy, chế độ giảm sáng ban đêm OLED không cần quyền vẽ đè cửa sổ, thanh điều hướng hiệu ứng KazeXor PrismGlass AGSL clean-room (`PrismOpticsRenderer`), cầu nối microG Drive/Maps clean-room và ghi âm cuộc gọi thuần Java (`#6`).
   - **Locket Widget:** 22 studio tương tác nguyên bản gồm Camera Studio Pro (15 bộ lọc GPU, nạp 3D LUT `.cube`, Burst Photobooth, Đèn vòng RGB, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), dịch vụ hợp nhất Đang phát nhạc (`LocketMediaListenerService`), Bộ máy màu nhấn chuẩn tương phản WCAG, bộ phân giải tên người dùng qua cây JSON có bộ nhớ đệm TTL, chuyển mã tải lên HEVC sang AVC dựa trên đo đạc thực nghiệm, Wrapped/Bản đồ nhiệt Kỷ niệm ngoại tuyến, Story Card Studio 9:16 và bộ máy HBC v96 một lượt không phụ thuộc offset.
   - **Netflix:** Cử chỉ vuốt kiểu MX-Player an toàn Widevine-L1, lặp đoạn A-B, nền phụ đề tùy chỉnh chuẩn WCAG, Cinema Audio DSP (hợp nhất với Night DRC), `NetflixPolicyBinder` clean-room & danh mục 263 thể loại dạng JSON (`kazexor_genre_catalog.json`), `NetflixAutoSkipper` có bộ đệm reflection, bộ điều tiết tần số quét thông minh 120Hz khi duyệt / 60Hz khi phát phim theo nhiệt độ, proxy SOCKS5/HTTP riêng theo ứng dụng và thư viện `libnfkill.so` đã kiểm chứng căn chỉnh ELF 16 KB.
   - **Google Photos:** Bộ 34 bản vá tinh gọn không bloat với `PhotosPatchKernel` clean-room, bộ máy cấu hình thiết bị không khóa (`volatile` wait-free) `PhotosDeviceProfileEngine` (mặc định `Auto -> Pixel XL 4K Unlimited Original` + `Pixel 5` / `Pixel 9 Pro XL` / `Stock` xuyên suốt `Build` và cả 3 API `PackageManager`, có cô lập codec phần cứng cho `Media3`/`ExoPlayer`/`CameraX`/`WorkManager` + nâng mặc định giới hạn video 4K lên 10 GiB), bộ phân tích từ vựng SQLite máy trạng thái hữu hạn `PhotosTimelineSqlRewriter`, bộ xóa EXIF/GPS JPEG chuẩn ITU-T T.81 không suy hao chất lượng, 120Hz kèm bảo vệ nhiệt bộ đệm 30 giây, Khóa ứng dụng PBKDF2-100k và tương thích MicroG-RE.
3. **Gia Cố Cấu Trúc Zero-R8 & An Toàn Bytecode:** Các lớp bảo vệ dùng chung `ReturnVoidSafety.kt` và `ReturnHookSafety.kt` ngăn lỗi `VerifyError` do D8 ghi đè thanh ghi trước các hook `RETURN_VOID`; `ExtensionBridgeVerificationTest` xác thực mọi lời gọi cầu nối DEX từ Kotlin sang `.mpe`; và `AnimalSniffer` kiểm soát nghiêm ngặt khả năng tương thích Android API 26 trên toàn bộ gói `.mpp` sau biên dịch.
4. **Ranh Giới Không Root & An Toàn Nghiêm Ngặt:** Không sử dụng root (`su`, Magisk, KernelSU, LSPosed/Xposed), không xin quyền xâm lấn (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), và không vượt Widevine DRM hay Google Play Billing.

## Các Bản Vá Nguyên Bản & Cải Tiến

| Ứng dụng | Tính năng | Nguồn gốc | Đóng góp riêng biệt |
| :--- | :--- | :--- | :--- |
| **Cả 4 Ứng Dụng (`shared-ui`)** | Trung tâm Aurora X0R v4.0, giao diện ngoại tuyến 222 ngôn ngữ (248 locale / 17 RTL), chẩn đoán `AuroraRedactor` & bảo vệ `ReturnVoidSafety` / `ReturnHookSafety` | **Nguyên bản (KazeXor)** | Giao diện liên ứng dụng phát triển độc lập, bộ kết xuất AGSL `0.25x`, bộ điều tiết nhiệt, tìm kiếm ngôn ngữ ngoại tuyến, bộ lọc PII và khiên bảo vệ thanh ghi hook trả về cho D8 (`shared-ui/`, `patches/.../shared/`). |
| **Zalo** | Khiên chống lừa đảo/Punycode (`HEAD`-only chống SSRF), trích xuất thực thể ngoại tuyến, OCR ảnh + giải mã VietQR, giảm sáng OLED không quyền overlay, phân loại chat nổi Liquid Glass, ghi âm cuộc gọi thuần Java | **Nguyên bản (KazeXor)** + **Cải tiến từ nguồn mở** | Các bộ công cụ bảo mật/OCR/giảm sáng/phân loại phát triển độc lập; tái cấu trúc các hook Zalo cốt lõi từ `Nezumi-2711/morphe-patches` & `zeldrisho/morphe-patches` với ghi âm thuần Java (`#6`), sửa chạm Mini Chat theo delta bitmask (`#22`/`#30`), trình chọn ảnh 4 góc nhìn (`#20`) và phục hồi OAuth microG tiền cảnh (`#27`). |
| **Locket Widget** | Camera Studio Pro (15 bộ lọc GPU, 3D LUT `.cube`, Burst Photobooth, Đèn vòng RGB, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), chuyển mã tải lên AVC, Wrapped & Bản đồ nhiệt ngoại tuyến | **Nguyên bản (KazeXor)** + **Cải tiến từ nguồn mở** | Các mô-đun camera/studio/thống kê phát triển độc lập; nâng cấp nền tảng từ `RyuuseiAkira/locket-patches` & `toidicakhia/morphe-app-patches` thành bộ máy HBC v96 một lượt không phụ thuộc offset với công tắc bật/tắt trực tiếp và hơn 35 bộ kiểm thử JUnit. |
| **Netflix** | Cử chỉ vuốt kiểu MX-Player an toàn Widevine-L1, lặp A-B, bộ máy phụ đề tùy biến, Cinema Audio DSP, điều tiết thông minh 120Hz Duyệt / 60Hz Phát, proxy SOCKS5/HTTP theo ứng dụng | **Nguyên bản (KazeXor)** + **Cải tiến từ nguồn mở** | Bộ công cụ tối ưu phát lại, studio phụ đề/âm thanh và bộ điều tiết tần số quét theo nhiệt phát triển độc lập trên nền kiểm soát toàn vẹn/phát lại của `semicoloncolonel/mobile-morphe-patches`, kèm `libnfkill.so` đã xác thực căn chỉnh ELF 16 KB. |
| **Google Photos** | `PhotosDeviceProfileEngine` không khóa (`Auto 4K XL` + cô lập `Media3`/`ExoPlayer`/`WorkManager`), nâng giới hạn 4K 10 GiB, xóa EXIF/GPS JPEG ITU-T T.81 không suy hao, `PhotosTimelineSqlRewriter` v8.3, Khóa ứng dụng PBKDF2-100k, trung tâm Aurora X0R v4.0 | **Nguyên bản (KazeXor)** + **Cải tiến từ nguồn mở** | Bộ 34 bản vá không bloat (đã loại bỏ `21` bản vá trùng lặp/heuristic rủi ro): `PhotosDeviceProfileEngine` không khóa với cơ chế tự cô lập cờ thế hệ 2016–2099 và bảo vệ codec phần cứng, bộ tiện ích EXIF/quyền riêng tư/khóa của KazeXor và bộ viết lại SQLite bằng tokenizer. |

<a id="ung-dung-ho-tro"></a>

## Ứng Dụng Hỗ Trợ

Bảng dưới đây phản ánh **4 ứng dụng** hiện đang được phân phối trong `patches-list.json` và tự động đồng bộ mỗi khi phát hành. Xem mô tả chi tiết từng bản vá và tùy chọn tại [`PATCHES.md`](PATCHES.md) hoặc hướng dẫn phân nhóm tại [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START_VI -->
> **[v1.97.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.97.0-dev.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**378 bản vá** trên **4 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 34 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 132 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 71 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 141 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

## Hướng Dẫn Cài Đặt

1. Mở **Morphe Manager → Sources → `+`** và thêm `https://github.com/k4z3x0r/kazexor-patches` (hoặc nhấn trực tiếp [Thêm vào Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Tải tệp APK gốc chưa chỉnh sửa khớp với phiên bản đã công bố tại mục [Ứng Dụng Hỗ Trợ](#ung-dung-ho-tro) (ví dụ từ Google Play hoặc APKMirror).
3. Chọn ứng dụng trong Morphe Manager, tích chọn các bản vá mong muốn, nhấn **Patch** và cài đặt tệp APK đầu ra (không cần root). Các tính năng tùy chọn có thể bật/tắt trực tiếp trong màn hình cài đặt **Aurora X0R** ngay trong ứng dụng.
4. *(Tùy chọn)* Xác thực nguồn gốc gói phát hành bằng GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## Kênh Phát Hành

- **`main` (Ổn định / Stable):** Các bản phát hành `.mpp` chính thức, được xuất bản từ các pull request `dev -> main` đã qua kiểm duyệt.
- **`dev` (Phát triển / Thử nghiệm):** Nhánh tích hợp đang hoạt động, nơi tiếp nhận trước mọi thay đổi mới, cập nhật tài liệu, bản sửa lỗi và các bản dựng thử nghiệm (`v*-dev.N`). Các commit chưa phát hành trên `dev` sẽ **chưa** có trong gói `.mpp` ổn định mới nhất cho đến khi pull request `dev -> main` được hợp nhất.

## Quy Trình Phát Triển

Mọi thay đổi phát triển đều nhắm vào nhánh **`dev`** (hoặc các nhánh ngắn hạn `feature/*`, `fix/*`, `docs/*` gộp vào `dev`). Cấm commit phát triển trực tiếp hoặc force push lên `main`. Khi đẩy thay đổi lên `dev`, hệ thống tự động mở hoặc cập nhật pull request `dev -> main` thông qua `.github/workflows/open_pull_request.yml`. Bản phát hành ổn định được nâng cấp bằng cách hợp nhất pull request đó vào `main`, ưu tiên sau giai đoạn kiểm chứng 24–48 giờ trên `dev` (chỉ rút ngắn cho các bản vá lỗi khẩn cấp có lý do rõ ràng).

## Kiểm Thử & Khả Năng Tương Thích

Mọi thay đổi đều được xác thực qua biên dịch Gradle, kiểm thử đơn vị JUnit/Robolectric (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `ExtensionBridgeVerificationTest`, kiểm tra Android API 26 bằng `AnimalSniffer`, cùng các cổng CI tự động về phân tích tĩnh/bảo mật/bản địa hóa/bytecode. Khi có sẵn APK gốc chính thức tại máy cục bộ, các bản vá còn được kiểm chứng thêm bằng Morphe CLI `--validate`, `dexdump -c`, `apksigner` và chạy thử trực tiếp trên ART Android 15 ARM64 thực tế (`scripts/art_verify_gate.py`).

**Giới hạn:** Không thể kiểm thử phần cứng mọi tổ hợp ứng dụng/phiên bản/Android-API trên từng commit; các bảng tương thích phản ánh phiên bản mục tiêu đã khai báo, và các cơ chế dự phòng thử nghiệm không khóa phiên bản có thể bị gián đoạn khi ứng dụng gốc thay đổi cách làm rối mã nguồn hoặc kiểm tra phía máy chủ. Các cơ chế kiểm tra toàn vẹn phía máy chủ (như kiểm tra SHA-1 của Google OAuth) được tôn trọng giữ nguyên thay vì vượt qua.

## Đóng Góp & Phản Hồi

- **Báo lỗi & đề xuất tính năng:** Sử dụng [Mẫu Issue của kho](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) hoặc xuất gói chẩn đoán đã ẩn danh thông tin cá nhân từ mục **Aurora X0R → Support Center** ngay trong ứng dụng.
- **Vấn đề bảo mật:** Báo cáo riêng tư qua [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) (xem [`.github/SECURITY.md`](.github/SECURITY.md)).
- **Pull request:** Gửi vào nhánh `dev` và tuân thủ [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) cùng [`AGENTS.md`](AGENTS.md). Khi sửa lỗi hoặc cải tiến bản vá có nguồn gốc từ một gói Morphe upstream, ưu tiên đóng góp ngược lên upstream qua pull request nếu việc duy trì độc lập gây phân mảnh không cần thiết.

## Giấy Phép

Bản quyền © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Phát hành theo giấy phép **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) kèm các điều khoản ghi nhận nguồn và bảo hộ thương hiệu bổ sung theo **GPL-3.0 §7(b) & §7(c)** tại [`NOTICE`](NOTICE).

Nếu bạn sử dụng, fork, trích xuất mã nguồn hoặc phân phối lại bất kỳ phần nào của kho lưu trữ này, bạn **bắt buộc phải**:

1. **Ghi nhận nguồn rõ ràng:** Ghi công dễ thấy và gắn liên kết ngược về **`KazeXor Patches` (`https://github.com/k4z3x0r/kazexor-patches`)** trong `README`, `NOTICE`, trang phân phối/phát hành và mục Giới thiệu/Pháp lý trong ứng dụng (`GPL-3.0 §5(d), §7(b)`).
2. **Giữ nguyên mọi thông báo pháp lý & tiêu đề tệp:** Bảo toàn nguyên vẹn [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) và toàn bộ tiêu đề `Copyright` / `SPDX` ở từng tệp mã nguồn (`GPL-3.0 §4, §7(b)`).
3. **Công khai chỉnh sửa & duy trì GPL-3.0:** Đánh dấu rõ các tệp đã chỉnh sửa (`GPL-3.0 §5(a)`) và công bố đầy đủ mã nguồn tương ứng theo **GNU GPL-3.0** (`GPL-3.0 §5(c), §6`).
4. **Tôn trọng thương hiệu dự án:** Không sử dụng `KazeXor`, `KazeXor Patches`, `Aurora X0R` hay `Morphe` làm tên hoặc thương hiệu cho các bản fork hay sản phẩm phái sinh (`GPL-3.0 §7(c)`).

Việc không tuân thủ các điều khoản trên sẽ tự động chấm dứt quyền sử dụng giấy phép theo **GPL-3.0 §8**.

---

<a id="english"></a>

# KazeXor Patches (English)

> **Language / Ngôn ngữ:** 🇻🇳 [**Tiếng Việt**](#kazexor-patches) · 🇬🇧 **English**

Non-root Android patch bundle compatible with [Morphe](https://morphe.software), focused on **4 Android applications** (**Zalo**, **Locket Widget**, **Netflix**, and **Google Photos** — `378` clean-room, zero-bloat patches).

[Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [Patch Guide](docs/PATCHES.md) · [Full Patch Catalog](PATCHES.md) · [Provenance & Originality](docs/PROVENANCE.md) · [Upstream Bundles](docs/UPSTREAM.md) · [Third-Party Notices](THIRD_PARTY_NOTICES.md)

## Overview

KazeXor Patches is a focused GPL-3.0 Morphe patch suite built on top of our original non-root Android extension platform (`shared-ui/`). To avoid duplicating or inflating patch counts over single-app community repositories, all 15 overlapping third-party app suites (Facebook, Messenger, Instagram, Threads, TikTok, Discord, Google Maps, SoundCloud, Spotify, Chess.com, CapCut, Tinder, Gmail, Duolingo, and Facebook Lite) were permanently removed. The bundle now focuses strictly on:

- **Independently developed KazeXor platform modules (`shared-ui/`):** Aurora X0R v4.0 adaptive UI & Theme Studio, offline **222-language (248-locale / 17-RTL)** Patch Settings localization engine, linear `O(N)` PII-redacting Smart Support & Diagnostics Center, and shared D8 `RETURN_VOID` bytecode safety guards (`patches/.../shared/`).
- **Deep KazeXor application suites (Zalo, Locket Widget, Netflix, and Google Photos):** Combining original KazeXor engineering (on-device Zalo security/OCR/VietQR/OLED dimmer & pure-Java call audio capture; Locket Camera Studio Pro with 3D LUT `.cube`, Photobooth, Dual-Cam PiP, AVC transcoding & offline Wrapped; Netflix Widevine-L1-safe MX gestures, A-B loop, custom subtitle engine, Cinema Audio DSP & thermal refresh governor; Google Photos lossless ITU-T T.81 JPEG EXIF scrubber, zero-scratch ART hooks & PBKDF2-100k App Lock) with credited GPL-3.0 community foundations.
- **Reused Morphe framework infrastructure:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches` patterns, and `MorpheApp/MicroG-RE` integration.

For complete per-patch entries see [`PATCHES.md`](PATCHES.md); for code-level provenance classification see [`docs/PROVENANCE.md`](docs/PROVENANCE.md); for the full repository attribution ledger see [`docs/UPSTREAM.md`](docs/UPSTREAM.md).

## What Makes KazeXor Different

1. **Unified Shared Platform (`shared-ui/`, 20 Java modules / ~20.5k LOC):** All 4 apps share the independently developed **Aurora X0R v4.0** settings engine: quarter-resolution (`0.25x`) AGSL `RuntimeShader` chrome with zero-allocation fallback on Android 8–12 (`AuroraGraphics.java`), thermal/frame-budget throttling (`AuroraPerformanceGovernor.java`), `X0R1` CRC32 theme share codes, an offline **222-language (+26 regional variants = 248 locales, 17 RTL)** Patch Settings localization engine (`AuroraGlobalStrings.java`, `AuroraLocaleSearchEngine.java`), and an in-app **Smart Support & Diagnostics Center** with linear `O(N)` PII/token scrubbing (`AuroraRedactor.java`).
2. **Original Per-App Capabilities:**
   - **Zalo:** SSRF-hardened `HEAD`-only phishing/Punycode guard, offline bank/phone/tracking entity extractor, on-device OCR & VietQR decoder, zero-overlay-permission OLED Night Dimmer, clean-room KazeXor PrismGlass AGSL navigation chrome (`PrismOpticsRenderer`), clean-room microG Drive/Maps bridges, and pure-Java call audio capture (`#6`).
   - **Locket Widget:** 22 original interactive studios including Camera Studio Pro (15 GPU filters, 3D LUT `.cube` loader, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), unified single-service Now Playing (`LocketMediaListenerService`), WCAG-contrast Accent Engine, TTL-cached JSON-tree username resolver, empirical HEVC-to-AVC upload transcoding, offline Wrapped/Memories Heatmap, 9:16 Story Card Studio, and single-pass offset-free HBC v96 engine.
   - **Netflix:** Widevine-L1-safe MX-Player swipe gestures, A-B loop, WCAG custom subtitle backdrop, Cinema Audio DSP (unified with Night DRC), clean-room `NetflixPolicyBinder` & 263-genre JSON catalog (`kazexor_genre_catalog.json`), cached-reflection `NetflixAutoSkipper`, Smart 120Hz Browse / 60Hz Playback thermal governor, per-app SOCKS5/HTTP proxy, and verified 16 KB ELF-aligned `libnfkill.so`.
   - **Google Photos:** Lean 34-patch zero-bloat suite with clean-room `PhotosPatchKernel`, wait-free `volatile` `PhotosDeviceProfileEngine` (`Auto -> Pixel XL 4K Unlimited Original` default + `Pixel 5` / `Pixel 9 Pro XL` / `Stock` across `Build` & all 3 `PackageManager` APIs with `Media3`/`ExoPlayer`/`CameraX`/`WorkManager` hardware codec isolation + default 10 GiB 4K video cap raise), finite-state SQLite lexical `PhotosTimelineSqlRewriter`, lossless ITU-T T.81 JPEG EXIF/GPS scrubber, 120Hz with 30s-cached thermal guard, PBKDF2-100k App Lock, and MicroG-RE compatibility.
3. **Zero-R8 Structural Hardening & Bytecode Safety:** Shared `ReturnVoidSafety.kt` and `ReturnHookSafety.kt` guards prevent D8 register-clobber `VerifyError`s before `RETURN_VOID` hooks; `ExtensionBridgeVerificationTest` validates every Kotlin-to-`.mpe` DEX bridge call; and `AnimalSniffer` enforces Android API 26 compatibility across the compiled `.mpp` bundle.
4. **Strict Non-Root & Safety Boundaries:** No root (`su`, Magisk, KernelSU, LSPosed/Xposed), no invasive permissions (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), and no Widevine DRM or Play Billing bypasses.

## Original and Improved Patches

| Application | Feature | Origin | Unique contribution |
| :--- | :--- | :--- | :--- |
| **All 4 Apps (`shared-ui`)** | Aurora X0R v4.0 Hub, 222-language (248-locale / 17-RTL) offline UI, `AuroraRedactor` diagnostics & `ReturnVoidSafety` / `ReturnHookSafety` | **Original (KazeXor)** | Independently built cross-app UI, `0.25x` AGSL renderer, thermal governor, offline locale search, PII scrubber, and D8 return-hook register guards (`shared-ui/`, `patches/.../shared/`). |
| **Zalo** | Phishing/Punycode guard (`HEAD`-only SSRF-safe), offline entity extractor, image OCR + VietQR decoder, zero-overlay OLED Night Dimmer, floating Liquid Glass chat classifier, pure-Java call capture | **Original (KazeXor)** + **Improved derivative** | Independently developed security/OCR/dimmer/classifier suites; refactored core Zalo hooks from `Nezumi-2711/morphe-patches` & `zeldrisho/morphe-patches` with pure-Java audio capture (`#6`), Mini Chat bitmask-delta touch fix (`#22`/`#30`), 4-view photo picker (`#20`), and foreground microG OAuth recovery (`#27`). |
| **Locket Widget** | Camera Studio Pro (15 GPU filters, 3D LUT `.cube`, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), AVC upload transcoding, offline Wrapped & Heatmap | **Original (KazeXor)** + **Improved derivative** | Independently developed camera/studio/analytics extensions; upgraded `RyuuseiAkira/locket-patches` & `toidicakhia/morphe-app-patches` into a single-pass offset-free HBC v96 engine with live toggles and 35+ JUnit suites. |
| **Netflix** | Widevine-L1-safe MX-Player swipe gestures, A-B loop, custom subtitle engine, Cinema Audio DSP, Smart 120Hz Browse / 60Hz Playback governor, per-app SOCKS5/HTTP proxy | **Original (KazeXor)** + **Improved derivative** | Independently developed playback ergonomics, subtitle/audio studios, and thermal refresh governor atop `semicoloncolonel/mobile-morphe-patches` tamper/playback base, with verified 16 KB ELF-aligned `libnfkill.so`. |
| **Google Photos** | Wait-free `PhotosDeviceProfileEngine` (`Auto 4K XL` + `Media3`/`ExoPlayer`/`WorkManager` isolation), 10 GiB 4K cap, lossless ITU-T T.81 JPEG EXIF/GPS scrubber, v8.3 `PhotosTimelineSqlRewriter`, PBKDF2-100k App Lock, Aurora X0R v4.0 hub | **Original (KazeXor)** + **Improved derivative** | Zero-bloat 34-patch suite (`21` redundant/risky-heuristic patches pruned): wait-free `PhotosDeviceProfileEngine` with automatic 2016–2099 generation-flag isolation and hardware codec protection, KazeXor EXIF/privacy/lock utilities, and SQLite tokenizer rewriter. |

## Supported Applications

The table below reflects the **4 applications** currently distributed in `patches-list.json` and is automatically synced on release. Browse full patch descriptions and options in [`PATCHES.md`](PATCHES.md) or the categorized guide in [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START -->
> **[v1.97.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.97.0-dev.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**378 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 34 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 132 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 71 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 141 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

## Installation

1. Open **Morphe Manager → Sources → `+`** and add `https://github.com/k4z3x0r/kazexor-patches` (or tap [Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Obtain an unmodified stock APK matching the declared version in [Supported Applications](#supported-applications) (e.g., from Google Play or APKMirror).
3. Select the app in Morphe Manager, choose your desired patches, tap **Patch**, and install the output APK (no root required). Optional features can be toggled live inside the in-app **Aurora X0R** settings screen.
4. *(Optional)* Verify release bundle provenance with GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## Release Channels

- **`main` (Stable):** Production `.mpp` releases published from reviewed `dev -> main` pull requests.
- **`dev` (Development / Pre-Release):** Active integration branch where all new changes, documentation updates, bug fixes, and pre-release (`v*-dev.N`) builds land first. Unreleased commits on `dev` are **not** included in the latest stable `.mpp` bundle until the `dev -> main` pull request is merged.

## Development Workflow

All development changes target the **`dev`** branch (or short-lived `feature/*`, `fix/*`, `docs/*` branches merged into `dev`). Direct development commits and force pushes to `main` are prohibited. Pushing changes to `dev` automatically opens or updates a `dev -> main` pull request via `.github/workflows/open_pull_request.yml`. Stable releases are promoted by merging that pull request into `main`, preferentially after a 24–48 hour validation window on `dev` (shorter only for justified urgent bug fixes).

## Testing and Compatibility

Every change is validated through Gradle compilation, JUnit/Robolectric unit tests (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `ExtensionBridgeVerificationTest`, `AnimalSniffer` Android API 26 verification, and automated CI static/security/localization/bytecode gates. When official stock APKs are available locally, patches are additionally validated with Morphe CLI `--validate`, `dexdump -c`, `apksigner`, and physical ARM64 Android 15 ART testing (`scripts/art_verify_gate.py`).

**Limitations:** Not every app/version/Android-API combination can be hardware-tested on every commit; compatibility tables report declared targets, and unversioned experimental fallbacks may break when upstream apps change obfuscation or server checks. Server-side integrity checks (such as Google OAuth SHA-1 checks) are preserved rather than bypassed.

## Contributions and Feedback

- **Bug reports & feature requests:** Use the repository [Issue templates](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) or export a redacted diagnostic bundle from the in-app **Aurora X0R → Support Center**.
- **Security issues:** Report privately via [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) (see [`.github/SECURITY.md`](.github/SECURITY.md)).
- **Pull requests:** Target `dev` and follow [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) and [`AGENTS.md`](AGENTS.md). When fixing or improving a patch that originated in an upstream Morphe bundle, prefer contributing improvements upstream via pull request whenever independent maintenance would cause unnecessary fragmentation.

## License

Copyright © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) with additional **GPL-3.0 §7(b) & §7(c)** attribution and branding terms in [`NOTICE`](NOTICE).

If you use, fork, extract code from, or redistribute any part of this repository, you **must**:

1. **Credit the source:** Visibly attribute and link back to **`KazeXor Patches` (`https://github.com/k4z3x0r/kazexor-patches`)** in your `README`, `NOTICE`, distribution/release page, and in-app About/Legal notices (`GPL-3.0 §5(d), §7(b)`).
2. **Preserve all legal notices & headers:** Keep [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md), and every file-level `Copyright` / `SPDX` header intact (`GPL-3.0 §4, §7(b)`).
3. **Disclose modifications & keep it GPL-3.0:** Clearly mark modified files (`GPL-3.0 §5(a)`) and publish the complete corresponding source code under **GNU GPL-3.0** (`GPL-3.0 §5(c), §6`).
4. **Respect project branding:** Do not use `KazeXor`, `KazeXor Patches`, `Aurora X0R`, or `Morphe` as the name/branding of forks or derivative works (`GPL-3.0 §7(c)`).

Failure to comply with these terms automatically terminates license rights under **GPL-3.0 §8**.
