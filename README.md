# Lab 9 — VLSC Smart OCR Scanner

Ứng dụng Android nhận diện văn bản thời gian thực (On-device OCR) sử dụng **CameraX** và **Google ML Kit Text Recognition v2 (bundled)**.

- **Sinh viên:** Vũ Nguyễn Đức Trí
- **MSSV:** 2500115657
- **Package:** `vn.edu.vlsc.lab9`

## Mục đích

Xây dựng đường ống xử lý khung hình thời gian thực `CameraX ImageAnalysis → InputImage → TextRecognizer → Text` theo kiến trúc MVVM, đảm bảo chạy hoàn toàn offline, không rò rỉ bộ nhớ và hạn chế nhấp nháy văn bản trên giao diện.

## Tính năng chính

- **Quét chữ trực tiếp (Live OCR):** Hiển thị camera preview và nhận diện văn bản liên tục trên từng khung hình (`STRATEGY_KEEP_ONLY_LATEST`), độ phân giải phân tích `1920×1080`.
- **Chống nhảy chữ:** So khớp văn bản ổn định giữa các khung liên tiếp (`STABLE_FRAMES_REQUIRED = 1`, có hàm `isSimilarText()` hạn chế nhấp nháy UI khi rung tay).
- **Throttle 1000 ms:** Bỏ qua khung hình nếu chưa đủ `1000 ms` kể từ lần phân tích trước để tiết kiệm CPU và pin.
- **Quét 1 lần:** Xử lý đúng một khung hình tiếp theo rồi tự động tạm dừng để người dùng dễ đọc và sao chép.
- **Tạm dừng / Tiếp tục & Sao chép:** Dừng/tiếp tục luồng phân tích và sao chép văn bản đã nhận diện vào Clipboard.
- **Quản lý vòng đời an toàn:** Đóng `ImageProxy` trong `addOnCompleteListener` ở mọi nhánh, gọi `clearAnalyzer()` → `unbindAll()` → `shutdown()` trong `onDestroy()`, và `repository.close()` trong `onCleared()`.

## Cấu trúc mã nguồn

```text
app/src/main/
├── AndroidManifest.xml
├── java/vn/edu/vlsc/lab9/
│   ├── MainActivity.kt        # Xin quyền CAMERA, gắn CameraX Preview & ImageAnalysis, quan sát StateFlow
│   ├── OcrViewModel.kt        # Quản lý StateFlow, ổn định 3 khung, throttle 1000 ms, Quét 1 lần
│   ├── OcrAnalyzer.kt         # ImageAnalysis.Analyzer chuyển ImageProxy -> InputImage và đóng ImageProxy
│   └── OcrRepository.kt       # Bọc ML Kit TextRecognizer (bundled)
└── res/
    ├── layout/activity_main.xml
    └── values/
        ├── strings.xml
        └── themes.xml
gradle/libs.versions.toml
app/build.gradle.kts
```

## Yêu cầu môi trường

- Android Gradle Plugin: `9.4.1`
- `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`
- CameraX: `1.6.2` (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`)
- ML Kit Text Recognition (bundled): `com.google.mlkit:text-recognition:16.0.1`
- Ngôn ngữ / UI: Kotlin, XML + ViewBinding, Material 3, MVVM (`ViewModel` + `StateFlow`)

## Các bước chạy thử

1. Mở project trong Android Studio (hoặc build bằng Gradle Wrapper: `.\gradlew.bat assembleDebug`).
2. Kết nối thiết bị thật (khuyến nghị) hoặc Emulator có camera (`Pixel_7a`), cài đặt và chạy ứng dụng.
3. Cấp quyền `CAMERA` khi được yêu cầu.
4. Đưa thẻ sinh viên, hóa đơn hoặc văn bản vào khung camera để xem kết quả OCR.
5. Dùng **Quét 1 lần** để chụp và giữ cố định một khung kết quả, **Tạm dừng quét / Tiếp tục quét** để dừng/tiếp tục, và **Sao chép văn bản** để copy kết quả.

## Ảnh chụp màn hình

| Quét trực tiếp (`scan_live.png`) | Quét 1 lần (`scan_one_shot.png`) |
|---|---|
| ![Quét trực tiếp](screenshots/scan_live.png) | ![Quét 1 lần](screenshots/scan_one_shot.png) |

## Giới hạn đã biết

- Mô hình Latin bundled (`16.0.1`) không được huấn luyện riêng cho dấu tiếng Việt chồng: các ký tự như `ệ`, `ữ`, `đ`, `ổ`, `ơ`, `ư` có thể bị nhận nhầm khi chữ nhỏ hoặc thiếu sáng.
- Đường kẻ bảng trên hóa đơn đôi khi bị nhận diện thành ký tự nhiễu.
- Chữ viết tay, chữ quá nhỏ hoặc ảnh bị mờ có thể trả về chuỗi rỗng hoặc sai ký tự.
- Để đạt độ chính xác ngữ nghĩa cao hơn cho tiếng Việt có dấu hoặc hóa đơn phức tạp, cần kết hợp kiến trúc Hybrid (gửi chuỗi văn bản đã trích xuất lên Gemini API để chuẩn hóa).
