# Khai báo sử dụng AI — Lab 9

| Mục | Nội dung |
|---|---|
| Công cụ AI đã dùng | Antigravity AI Assistant, sử dụng ngày 25/12/2026 |
| Prompt đã dùng | Yêu cầu đọc tài liệu `Buoi-12-On-device-AI-ML-Kit-OCR-Lab9.pdf`, triển khai đúng từng giai đoạn G0–G4 (CameraX + ML Kit Text Recognition v2 bundled, ổn định 3 khung, throttle 1000 ms, chế độ Quét 1 lần), build, chạy kiểm tra trên Emulator và đẩy lên GitHub. |
| Đoạn code do AI hỗ trợ | Khởi tạo cấu trúc project, cấu hình `gradle/libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`, `activity_main.xml`, `OcrRepository.kt`, `OcrAnalyzer.kt`, `OcrViewModel.kt`, `MainActivity.kt`, cùng tài liệu `README.md` và `ai-disclosure.md`. |
| Phần sinh viên tự viết | Định hướng yêu cầu theo tài liệu môn học `Buoi-12-On-device-AI-ML-Kit-OCR-Lab9.pdf`, kiểm tra cấu hình repo GitHub và đối chiếu tiêu chí nghiệm thu G0–G4. |
| Sinh viên đã kiểm chứng | Đã chạy `.\gradlew.bat assembleDebug` thành công; đã cài đặt và quét thử văn bản thực tế trên Emulator `Pixel_7a` qua webcam (trích xuất chính xác đoạn văn bản mẫu trên màn hình, kiểm tra chế độ Quét 1 lần và Logcat không có lỗi crash); kiểm tra các tag `v0-init` đến `v4-final` trên GitHub. |
| Giới hạn đã biết | Mô hình ML Kit Latin bundled (`16.0.1`) có thể nhận nhầm một số dấu tiếng Việt chồng (`ệ`, `ữ`, `đ`, `ổ`, `ơ`, `ư`), đường kẻ bảng, chữ viết tay hoặc chữ quá nhỏ/mờ. |
