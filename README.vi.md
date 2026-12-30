<p align="center">
  <img src="docs/icon.png" width="128" height="128" alt="Cicada icon">
</p>

<h1 align="center">Cicada · 知了</h1>

<p align="center">
  Mọi cuộc gọi. Mọi livestream. Không rào cản ngôn ngữ.<br>
  Nghe hiểu, nói lại và lưu trữ mọi nội dung. Ghi chú cuộc họp trực tiếp, bản chép lời song ngữ, phụ đề và phiên dịch trên Mac, Windows, Linux, Android, iPhone và iPad.
</p>

<p align="center">
  <a href="https://cicada.indaloop.app"><img src="https://img.shields.io/badge/Website-cicada.indaloop.app-E8552B?style=for-the-badge" alt="Website: cicada.indaloop.app" height="36"></a>
  &nbsp;
  <a href="https://cicada.indaloop.app/en/download/"><img src="https://img.shields.io/badge/Download-Mac%20·%20Windows%20·%20Linux%20·%20Android%20·%20iPhone%20·%20iPad-15171C?style=for-the-badge" alt="Download" height="36"></a>
</p>

<p align="center">
  <a href="README.md">English</a> · <a href="README.zh-CN.md">简体中文</a> · <a href="README.ja.md">日本語</a> · <a href="README.ko.md">한국어</a> · <a href="README.vi.md">Tiếng Việt</a>
</p>

> [!WARNING]
> **Lưu ý:** Cicada không liên quan đến bất kỳ tiền mã hóa, token hay NFT nào.

Trong các cuộc họp hoặc livestream, Cicada hiển thị phụ đề song ngữ theo thời gian thực và tự động tổ chức ghi chú cuộc họp trong lúc nghe. Khi đến lượt bạn phát biểu, chỉ cần giữ phím nói (hoặc dùng màn hình hội thoại 2 chiều trên điện thoại) — đầu bên kia sẽ nghe thấy giọng nói đã được dịch sang ngôn ngữ của họ.

## Nền tảng hỗ trợ

| Nền tảng | Yêu cầu | Ghi chú |
|---|---|---|
| **Mac** | macOS 14.4+, Apple silicon / Intel | Đầy đủ tính năng. Apple silicon nhận diện giọng nói trực tiếp trên máy (không cần key); Intel dùng AI key (Ling / Ming). |
| **Android** | Android 10+ (`minSdk 29`) | Hỗ trợ **nhận diện giọng nói offline bằng Whisper Small (`sherpa-onnx`) + dịch qua Google Translate miễn phí (không cần AI key)**, màn hình hội thoại 2 nút **Việt ↔ Trung**, và tùy chọn dùng AI key (Ling, OpenRouter, ZenMux, server tự host). |
| **iPhone / iPad** | iOS / iPadOS 26+ | Nhận diện giọng nói on-device (không cần key); hỗ trợ nghe phòng họp, hội thoại trực tiếp và nghe app khác qua Screen Broadcast. |
| **Windows** | Windows 10 2004+, x64 / ARM64 | Cần AI service key (Ling, OpenRouter, ZenMux…); xem [windows/](windows/README.md). |
| **Linux** | Ubuntu 22.04 / 24.04 desktop | Cần AI service key; xem [linux/](linux/README.md). |

## Tính năng chính

### 1. Hội thoại 2 chiều trên Android (Việt ↔ Trung, không cần API key)
* **Nhận diện offline bằng `whisper-small` (`sherpa-onnx`):** Model được tải lần đầu trong app (~358 MB) về bộ nhớ riêng của ứng dụng.
* **Màn hình Dịch trực tiếp (Mặt đối mặt):** Mở trực tiếp từ màn hình chính với **2 nút giữ để nói riêng biệt**:
  * **Giữ nói Tiếng Việt:** Ép Whisper nhận diện Tiếng Việt → dịch sang Tiếng Trung → hiển thị cả bản gốc lẫn bản dịch và đọc to Tiếng Trung ra loa.
  * **Giữ nói Tiếng Trung:** Ép Whisper nhận diện Tiếng Trung → dịch sang Tiếng Việt → hiển thị cả bản gốc lẫn bản dịch và đọc to Tiếng Việt ra loa.
* **Đa ngôn ngữ giao diện:** Hỗ trợ **5 ngôn ngữ giao diện** (`Tiếng Việt`, `English`, `简体中文`, `日本語`, `한국어`), đổi trực tiếp trong **Cài đặt › Ngôn ngữ giao diện**.

### 2. Phụ đề trực tiếp & Nhận diện ngôn ngữ
* Tự động nhận diện ngôn ngữ nói và dịch sang ngôn ngữ đích qua AI service hoặc Google Translate (`translate.googleapis.com`).
* Thanh phụ đề nổi (`Overlay`) chỉ hiện khi có người nói và mặc định ẩn khỏi ảnh chụp màn hình / chia sẻ màn hình.

### 3. Ghi chú cuộc họp & Lưu trữ biên bản
* Tổ chức tóm tắt, các chủ đề chính, kết luận, danh sách việc cần làm (to-dos), sơ đồ xương cá và bảng thuật ngữ (khi kết nối AI service).
* Lưu bản ghi âm, bản chép lời song ngữ và phân tách người nói cục bộ trên thiết bị; hỗ trợ tìm kiếm, xuất Markdown / Word / SRT hoặc chia sẻ qua link có mật khẩu.

## Quyền riêng tư & API Key

* **Mac Apple silicon & iOS 26+:** Nhận diện giọng nói chạy hoàn toàn trên thiết bị (*on-device*); chỉ văn bản được gửi đi dịch. Không cần key cho phụ đề, dịch và lưu biên bản cơ bản.
* **Android (chế độ Offline Whisper):** Âm thanh được nhận diện trực tiếp trên điện thoại bằng `whisper-small`; chỉ văn bản đã nhận diện được gửi qua Google Translate để dịch, không bắt buộc AI key hay server ngoài.
* **Windows, Linux, Mac Intel (hoặc khi bật AI service):** Âm thanh được gửi theo từng đoạn tới dịch vụ AI đã cấu hình (Ling, OpenRouter, ZenMux hoặc server tự host chuẩn OpenAI).

## Build bản Android (trên macOS)

```bash
# 1. Khởi tạo môi trường SDK / JDK / Gradle / NDK (lần đầu)
cd android
./scripts/install-sdk.sh

# 2. Chạy unit test
./scripts/test.sh

# 3. Build APK dev (build/Cicada-dev.apk)
./scripts/build.sh

# 4. Tạo keystore (lần đầu) và build APK release (build/Cicada-<version>-Android.apk)
./scripts/keystore.sh
RELEASE=1 ./scripts/build.sh
```
