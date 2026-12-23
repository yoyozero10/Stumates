# StudyLoop (Stumates) — Ứng dụng Học tập Cá nhân hóa với AI

Ứng dụng di động Android hỗ trợ người học lập lộ trình học tập thích ứng, tạo câu hỏi trắc nghiệm tự động từ tài liệu học tập và theo dõi tiến độ hằng ngày thông qua mô hình học ngắt quãng (Spaced/Daily Learning) và chuỗi học tập (Streak).

---

## 1. Mục tiêu & Vấn đề giải quyết

- **Vấn đề:** Người tự học thường gặp khó khăn trong việc chia nhỏ tài liệu lớn thành kế hoạch học tập khả thi, thiếu động lực duy trì hằng ngày và không có người giải thích khi làm sai bài tập.
- **Giải pháp:** 
  - Tự động phân tích mục tiêu và tài liệu học tập (Text/PDF) để sinh lộ trình học theo từng ngày.
  - Tự động tạo bài kiểm tra trắc nghiệm (Daily Quiz) bám sát nội dung từng ngày.
  - Tích hợp trợ lý AI giải thích cặn kẽ ngữ cảnh khi người học chọn đáp án sai.
  - Duy trì kỷ luật qua hệ thống Streak và thông báo nhắc nhở định kỳ.

---

## 2. Tính năng cốt lõi

### 2.1. Thiết lập mục tiêu & Sinh lộ trình thông minh (AI Roadmap Generation)
- **Đầu vào:**
  - Mục tiêu học tập (tối đa 500 ký tự).
  - Thời lượng học: từ 1 đến 90 ngày.
  - Tài liệu học: Văn bản trực tiếp (tối đa 100.000 ký tự) hoặc tải tệp PDF/Text (tối đa 5 MB).
- **Xử lý:** Backend gọi LLM (qua 9router, model Gemini) phân tích tài liệu và cấu trúc hóa lộ trình JSON:
  - Chủ đề (topic) và tóm tắt công việc (tasks/summary) cho từng ngày.
  - Bộ câu hỏi trắc nghiệm 4 lựa chọn (A, B, C, D) kèm đáp án và giải thích gốc.
- **Tính toàn vẹn:** Chỉ thay thế lộ trình cũ khi dữ liệu lộ trình mới được sinh thành công và xác thực hợp lệ toàn bộ (atomic replacement).

### 2.2. Học tập theo chu kỳ từng ngày (Daily Loop)
- Mở khóa bài học theo ngày lịch thực tế (Calendar Date) tính từ ngày bắt đầu.
- Hỗ trợ học bù nếu người học bỏ lỡ ngày trước đó mà không làm hỏng tiến trình.
- Đánh dấu hoàn thành ngày học sau khi trả lời đủ các câu hỏi trắc nghiệm của ngày đó.

### 2.3. Trắc nghiệm tương tác, Tổng kết ngày & Sổ câu sai (Quiz & Mistake Review)
- Màn hình làm quiz toàn màn hình (`QuizFlowScreen`) theo phong cách **Vở ô li (Notebook Design System)** kèm thanh tiến độ câu hỏi (`MarkerProgressBar`) hỗ trợ TalkBack và `ReduceMotion`.
- Mỗi câu hỏi chỉ được trả lời một lần (có guard chống bấm nhanh hai lần); trả lời đúng cộng 10 điểm.
- **Giải thích AI thời gian thực:** Khi làm sai, app hiện ngay giải thích đã lưu, gọi API `/api/explain` để AI giải thích chi tiết theo ngữ cảnh bài học, và tự fallback ngoại tuyến nếu mất mạng.
- **Tổng kết cuối ngày & Sổ câu sai:** Hiển thị điểm kiếm được trong ngày, % chính xác và danh sách câu làm sai để ôn ngay trước khi hoàn thành ngày; hỗ trợ lọc `Tất cả / Câu sai` trong chi tiết từng ngày ở tab **Lộ trình** và modal **Sổ câu sai** xuyên suốt các ngày trên tab **Tiến độ**.

### 2.4. Động lực học tập, Gợi ý mỗi ngày & Chuỗi Streak (Gamification)
- **Streak:** Tính toán chuỗi ngày học liên tục an toàn theo ngày lịch địa phương (chống gian lận đổi múi giờ / DST-safe) với con dấu Streak trên tab **Hôm nay** và bảng nhiệt tiến độ trên tab **Tiến độ**.
- **Gợi ý theo ngữ cảnh (`TodayInsights`):** Nhắc học bù linh hoạt khi trễ lịch, chúc mừng cột mốc streak (3/7/14/30 ngày) và gợi ý mở Sổ câu sai khi có câu cần ôn lại.
- Bỏ lỡ 1 ngày sẽ reset chuỗi streak về 1 khi học lại; học bù nhiều ngày trong 1 ngày chỉ tính tăng streak 1 lần cho ngày hôm đó.
- Thống kê tổng điểm tích lũy, tỉ lệ chính xác, ngày dự kiến hoàn thành và số ngày đã xong.

### 2.5. Nhắc học tự động (Daily Notifications)
- Tích hợp `WorkManager` lập lịch chạy ngầm chu kỳ 24 giờ.
- Tự động gửi thông báo local nhắc học vào khoảng 20:00 hằng ngày.
- Kiểm tra trạng thái thông minh: Không gửi thông báo nếu người dùng đã hoàn thành bài của ngày hôm đó hoặc đã hoàn thành toàn bộ khóa học.

### 2.6. Khả năng hoạt động Ngoại tuyến (Offline-First)
- Toàn bộ lộ trình, bài học, câu hỏi, câu trả lời và trạng thái học tập được lưu cục bộ trong Room Database.
- Người dùng có thể học, làm quiz và ôn tập bình thường mà không cần kết nối mạng liên tục sau khi đã sinh lộ trình.

---

## 3. Kiến trúc kỹ thuật & Công nghệ

### 3.1. Android Client (`/app`, chi tiết thư mục trong [ARCHITECTURE.md](ARCHITECTURE.md))
- **Ngôn ngữ:** Kotlin 17, Android SDK 35 (Min SDK 26).
- **Giao diện:** Jetpack Compose + Material 3, Animation, Lifecycle Compose.
- **Kiến trúc:** DDD phân tầng (domain / application / data / ui) + MVVM ở tầng UI.
- **Lưu trữ cục bộ:** Room Database (SQLite) với giao dịch (`withTransaction`) đảm bảo tính nhất quán dữ liệu.
- **Tác vụ ngầm:** Android WorkManager (`PeriodicWorkRequest`, `CoroutineWorker`).
- **Mạng:** Retrofit 2 + Gson Converter + OkHttpClient (timeout dài đáp ứng sinh dữ liệu AI).

### 3.2. Backend AI Service (`/backend`)
- **Ngôn ngữ & Framework:** Java 17, Spring Boot 3.5.x (Spring Web, RestClient).
- **Cơ chế AI:** Kết nối API tương thích OpenAI qua **9router** (`http://localhost:20228/v1` hoặc proxy cấu hình).
- **Model tối ưu:** `ag/gemini-3.8-flash-medium` hoặc `ag/gemini-3.8-flash-high`.
- **An toàn dữ liệu:** System prompt kèm định dạng JSON Schema nghiêm ngặt; kiểm tra phản hồi trước khi trả về mobile app; không lưu hay phơi bày API key ra client.

---

## 4. Cấu trúc Thực thể Dữ liệu (Database Schema)

| Bảng | Trường chính | Mô tả |
| :--- | :--- | :--- |
| `goals` | `id`, `aim`, `durationDays`, `startDate`, `streak`, `lastActiveDate` | Quản lý mục tiêu tổng thể và chỉ số streak |
| `roadmap_days` | `dayNumber`, `topic`, `summary`, `isCompleted` | Danh sách các ngày trong lộ trình học |
| `daily_quizzes` | `id`, `dayNumber`, `question`, `options`, `answer`, `explanation`, `userAnswer`, `isCorrect` | Bộ câu hỏi trắc nghiệm kèm câu trả lời của user |
| `study_sessions` | `id`, `title`, `progress` | Bảng lưu phiên học cũ (hỗ trợ migration) |

---

## 5. Hướng dẫn Chạy & Phát triển

1. **Backend:**
   - Cấu hình file `.env` chứa `AI_API_KEY`, `AI_BASE_URL` (9router), `AI_MODEL`.
   - Chạy: `.\gradlew.bat -p backend bootRun`.
2. **Android App:**
   - Mở thư mục gốc trong Android Studio (JDK 17).
   - Kiểm tra API URL trong `app/build.gradle.kts` (mặc định trỏ về `http://10.0.2.2:3000/` trên Emulator hoặc `http://127.0.0.1:3000/` qua ADB reverse).
   - Build & Run: `.\gradlew.bat :app:assembleDebug`.
