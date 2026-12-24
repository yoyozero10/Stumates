# StudyLoop

Android Kotlin/Compose + Room + WorkManager; Spring Boot 3 + 9router (`ag/gemini-3.8-flash-medium`).

## Backend

Java 17, Spring Boot 3.5.16 (Web, Lombok). Gọi API Chat Completions của 9router bằng `RestClient`, yêu cầu JSON Schema và kiểm tra phản hồi trước khi trả về Android. Backend là Gradle project riêng trong `backend/`, dùng chung wrapper ở thư mục gốc; build backend không cần Android SDK.

```powershell
Copy-Item .env.example .env
# Điền AI_API_KEY (key của 9router) trong .env, không dùng key Gemini trực tiếp
# Đặt JAVA_HOME trỏ đến JDK 17
.\gradlew.bat -p backend bootRun
```

Các giá trị trong `.env` (không đặt dấu nháy quanh key):

```dotenv
AI_API_KEY=your_9router_api_key
AI_BASE_URL=http://127.0.0.1:20128/v1
AI_MODEL=ag/gemini-3.8-flash-medium
HOST=127.0.0.1
PORT=3000
```

Nếu đã có `.env`, cập nhật các trường `AI_*`; `GEMINI_API_KEY` cũ không còn được dùng. `AI_BASE_URL` phải bao gồm `/v1`, không thêm `/chat/completions`. Mẫu trên dùng 9router local; thay bằng URL HTTPS của bạn nếu chạy 9router từ xa. Máy chạy backend phải truy cập được URL này; nếu URL chỉ mở trong tailnet thì máy cần kết nối Tailscale tương ứng. Android chỉ gọi backend, không cần chứa key hoặc kết nối trực tiếp tới 9router.

Build và kiểm thử (9router được giả lập, không tốn quota):

```powershell
.\gradlew.bat -p backend test bootJar
java -jar backend/build/libs/studyloop-backend-1.0.0.jar
```

Ứng dụng đọc `.env` khi chạy từ thư mục gốc hoặc `backend/`; biến môi trường thật được ưu tiên. `HOST` mặc định `127.0.0.1`, `PORT` mặc định `3000`. Key gửi trong header `Authorization: Bearer ...`, không nằm trong URL hay phản hồi lỗi. Timeout kết nối 10 giây, phản hồi AI 120 giây. JSON request tối đa 7.500.000 bytes; lỗi đầu vào trả 400, quá dung lượng 413, thiếu key 503, AI lỗi/phản hồi không hợp lệ 502, dạng `{ "error": "..." }`.

Trong Android, nhập kỹ năng hoặc mục tiêu, trình độ, số ngày và số phút học mỗi ngày. Tài liệu là tùy chọn. Lộ trình tăng dần độ khó, mỗi ngày có mục tiêu, bài thực hành, tiêu chí tự kiểm tra và quiz.

POST `/api/generate` nhận `goal` và `timeframe` (`"1 days"` đến `"90 days"`). `level` và `minutesPerDay` là tùy chọn (mặc định “Mới bắt đầu”, 25 phút; giới hạn 1–240 phút). Response vẫn gồm `plan` và `quizzes`. POST `/api/explain` giữ nguyên.

Text gửi qua `material` (tối đa 100.000 ký tự), PDF qua `pdfBase64` (tối đa 5 MB, không có data URL prefix). PDF được gửi đến 9router dưới dạng `file` với `data:application/pdf;base64,...`; cần phiên bản 9router và model/provider hỗ trợ PDF. Không ghi API key vào Android.

Request upstream: `POST {AI_BASE_URL}/chat/completions`, `stream: false`, `max_tokens: 65536`, `response_format.type: json_schema`. Một số adapter 9router bỏ qua `response_format`, nên schema cũng nằm trong system prompt; backend luôn kiểm tra JSON và độ đầy đủ của roadmap. Phản hồi bị cắt, từ chối, sai schema đều trả 502, giữ lộ trình cũ trên Android. Không tự chuyển sang provider khác hoặc gọi Gemini trực tiếp.

## Android

Mở thư mục này trong Android Studio, dùng JDK 17 và Android SDK 35. Gradle 8.11.1. Chạy `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` sau khi cài SDK. Source Kotlin nằm trong `app/src/main/java/com/aistudyloop/`, chia theo tầng DDD; xem [ARCHITECTURE.md](ARCHITECTURE.md) để biết file nào đặt ở đâu.

Debug mặc định gọi `http://127.0.0.1:3000/` trên điện thoại qua USB: chạy `adb reverse tcp:3000 tcp:3000` trước khi dùng app. Khi chạy Android Emulator, đổi debug API_BASE_URL thành `http://10.0.2.2:3000/` rồi build lại. Release cần thay `https://example.invalid/` bằng backend HTTPS thực; release không bật cleartext.

1. Nhập mục tiêu, số ngày; dán text hoặc chọn PDF/text UTF-8 bằng trình chọn file Android.
2. Tạo lộ trình. Chỉ có một mục tiêu đang học. Thay thế cần xác nhận; chỉ xóa lộ trình cũ trong transaction sau khi kết quả mới đã được kiểm tra.
3. Học bài đầu tiên chưa hoàn thành. Khi hoàn thành, bài kế tiếp mở ngay để bạn học vượt. Streak chỉ tăng một lần mỗi ngày thực tế. Quiz lưu ngay từng đáp án, mỗi câu được trả lời một lần, đúng nhận 10 điểm.
4. Sai gọi AI giải thích; mất mạng dùng giải thích đã lưu. Bấm Tiếp tục rồi Hoàn thành ngày để cập nhật tiến độ và streak. Nhiều ngày học bù trong một ngày chỉ tăng streak một lần. Bỏ một ngày làm streak bắt đầu lại.
5. Bật nhắc học và cấp quyền trên Android 13+. WorkManager nhắc khoảng 20:00; Android có thể trì hoãn vì tiết kiệm pin. Không nhắc khi đã hoàn thành hôm nay hoặc xong toàn bộ lộ trình.

Lộ trình và quiz hoạt động offline sau khi sinh. Không có đáp án chưa lưu nào được gửi lại khi mở app. Room migration 1 → 2 giữ bảng `study_sessions` cũ; không dùng destructive migration.

Backend mặc định chỉ bind loopback, phục vụ phát triển cá nhân. Trước khi public: thêm xác thực, giới hạn tần suất/chi phí AI, HTTPS. Tài liệu được gửi qua 9router tới provider được cấu hình khi tạo lộ trình; câu hỏi/tóm tắt được gửi khi giải thích.

Database server để giai đoạn nối Web: Spring Data JPA + PostgreSQL hoặc MySQL. Hiện dữ liệu học lưu ở Room trên Android; backend không cần database để khởi động.

Skipped: Spring Security, microservices, Eureka; OAuth, leaderboard, SM-2. Chỉ thêm khi có nhu cầu production/multi-user.
