# Kiến trúc StudyLoop

Code chia theo Domain-Driven Design. Quy tắc nghiệp vụ nằm ở **domain**, không phụ thuộc framework. Các tầng ngoài gọi vào trong, không bao giờ ngược lại:

```
ui / reminder / api  →  application  →  domain  ←  data / infrastructure
```

`data` (Android) và `infrastructure` (backend) **cài đặt** các interface do domain/application khai báo (`StudyRepository`, `StudyTutor`, `AttachmentReader`, `ReminderScheduler`, `AiGateway`). `ArchitectureTest` ở cả hai project sẽ báo lỗi nếu một file import sai tầng.

## Ngôn ngữ chung

| Thuật ngữ | Nghĩa | Lớp |
|---|---|---|
| Mục tiêu (Goal) | Kỹ năng đang học, ngày bắt đầu, streak. Chỉ có một | `Goal` |
| Lộ trình (Roadmap) | Danh sách ngày học, đánh số từ 1 | `RoadmapDay` |
| Ngày đang học (Active day) | Ngày đầu tiên chưa hoàn thành | `StudyProgress.activeDay` |
| Mở khóa (Unlocked) | Sau khi lộ trình bắt đầu, bài đầu tiên chưa hoàn thành luôn mở | `StudyProgress.isActiveDayUnlocked` |
| Quiz | Câu hỏi 4 lựa chọn A–D, trả lời một lần, đúng được 10 điểm | `Quiz`, `AnswerLabel` |
| Streak | Số ngày lịch liên tiếp có hoàn thành bài; bỏ một ngày thì về 0 | `nextStreak`, `Goal.currentStreak` |
| Kế hoạch mới (Study plan) | Lộ trình AI vừa tạo, phải hợp lệ mới được thay lộ trình cũ | `StudyPlan.validate` |
| Gia sư (Tutor) | AI tạo lộ trình và giải thích câu sai | `StudyTutor` / `AiGateway` |

## Android — `app/src/main/java/com/aistudyloop/`

| Thư mục | Chứa gì | Được import |
|---|---|---|
| `domain/model/` | Model thuần Kotlin và quy tắc của chúng: `Goal`, `RoadmapDay`, `Quiz`, `QuizStats` (nơi duy nhất đếm câu đúng, tính điểm), `AnswerLabel`, `StudyProgress` (aggregate), `StudyPlan`, `StudyPlanRequest`, `StudyAttachment` | `java.time` |
| `domain/` | Quy tắc lịch (`StudyRules.kt`) và các cổng: `StudyRepository`, `StudyTutor` | `domain` |
| `application/` | Use case `StudyLoopService`: tạo lộ trình, đọc tài liệu, trả lời, hoàn thành ngày, giải thích, nhắc học | `domain` |
| `application/port/` | Cổng tới thiết bị: `AttachmentReader`, `ReminderScheduler` | `domain` |
| `data/local/` | Room: entity (`*Entity`), `StudyDao`, `StudyDatabase` + migration, mapper, `RoomStudyRepository` | `domain`, Room |
| `data/remote/` | Retrofit: `StudyApi`, DTO, `RemoteStudyTutor` | `domain`, Retrofit |
| `data/file/` | `ContentAttachmentReader`: đọc PDF/text người dùng chọn | `application/port`, `domain`, Android |
| `reminder/` | `WorkManagerReminderScheduler`, `DailyReminderWorker`. Không đổi tên hay package của worker: WorkManager lưu tên lớp trên máy người dùng (`workers/DailyWorker` giữ tên cũ vì lý do này) | `application`, Android |
| `ui/theme/` | Hệ “Vở ô li”: `NotebookColors` (sáng/tối), `NotebookType` (Fraunces + Be Vietnam Pro trong `res/font`), `LocalReduceMotion`, `StudyTheme` | Compose |
| `ui/components/` | Component tự vẽ dùng chung: `InkButton`, `TagCard`, `TickBox`, `AnswerOption`, `LineField`, `NotebookDock`, `StreakStamp`, `MarkerProgressBar`, `FilterPill`, nền ô li. Không import màn hình nào | `ui/theme` |
| `ui/common/` | Phần nhiều màn hình dùng chung: `dayNodes`, `DayDetailSheet`, định dạng ngày | `domain`, `ui/components` |
| `ui/plan/` | Tạo lộ trình: `GoalForm`, `GoalFormState`, `GenerationVisualizer` | `domain`, `ui/components` |
| `ui/today/`, `ui/roadmap/`, `ui/progress/` | Mỗi tab một thư mục. Hàm thuần `todayStatus`, `shadeLevel`… đổi `StudyProgress` thành trạng thái màn hình | `domain`, `ui/common`, `ui/components` |
| `ui/review/` | Tab ôn tập: `ReviewContent` (chọn câu hỏi, tìm bài), `PracticeState` (lượt luyện tập), `Flashcards`, `PracticeSession` | `domain`, `ui/common`, `ui/quiz`, `ui/components` |
| `ui/quiz/` | `QuizFlowScreen` (quiz toàn màn hình + tổng kết ngày), `QuizScreen`, `QuizFeedbackCard`, `Feedback`: chỉ hiển thị, nhận mọi thứ qua tham số | `domain`, `ui/components` |
| `ui/StudyViewModel.kt` | Nơi duy nhất trong UI gọi `StudyLoopService`; giữ trạng thái bận, lỗi, phản hồi và phát `StudyEvent` | `application`, `domain` |
| `ui/AppNavigation.kt` | Toàn bộ quy tắc điều hướng (tab, quiz, form), không phụ thuộc composable nên có unit test | `domain` |
| `ui/App.kt` | Màn hình gốc: nối `StudyViewModel` và `AppNavigation` vào các màn hình | `ui/*` |
| `di/AppContainer.kt` | Nơi duy nhất tạo các lớp cụ thể và nối chúng lại | mọi tầng |
| `StudyLoopApplication.kt`, `MainActivity.kt` | Điểm vào của app | `di`, `ui` |

Test domain: `app/src/test/java/com/aistudyloop/domain/`; test ánh xạ trạng thái màn hình và tương phản màu: `app/src/test/java/com/aistudyloop/ui/` (JUnit, không cần emulator).

## Backend — `backend/src/main/java/com/aistudyloop/backend/`

| Package | Chứa gì |
|---|---|
| `api/` | `StudyController` (HTTP), `StudyRequestParser` (JSON → domain), `RequestSizeLimit` (7,5 MB), `ApiExceptionHandler` (lỗi → mã HTTP) |
| `application/` | `StudyPlanService` (use case), `StudyPrompts` (prompt + JSON Schema), `StudyResponseParser` (JSON của AI → domain), cổng `AiGateway`, `AiException` |
| `domain/` | `StudyPlanRequest`, `ExplainRequest` (giới hạn đầu vào), `StudyPlan`, `PlanOutline`, `Explanation` (kết quả AI và quy tắc hợp lệ), exception nghiệp vụ. Không dùng Jackson hay Spring |
| `infrastructure/ai/` | `RouterAiGateway` (gọi 9router), `AiClientConfig` (timeout HTTP) |

Mã lỗi: đầu vào sai 400, quá lớn 413, AI lỗi hoặc trả sai 502, thiếu key 503.

## Thêm code mới ở đâu

| Việc cần làm | Đặt ở |
|---|---|
| Quy tắc nghiệp vụ mới (tính điểm, mở khóa, streak…) | `domain/model/` hoặc `domain/StudyRules.kt`, kèm test trong `app/src/test/.../domain/` |
| Hành động mới của người dùng | Một hàm trong `application/StudyLoopService`, gọi từ `StudyViewModel` |
| Bảng hoặc cột Room mới | `data/local/Entities.kt` + tăng `version` + migration trong `StudyDatabase.kt` + mapper |
| Endpoint backend mới | `api/StudyController` → `application/StudyPlanService` → quy tắc trong `domain/` |
| Màn hình mới | `ui/<tên màn>/`; logic chọn trạng thái viết thành hàm thuần cạnh màn hình, kèm test; component dùng lại đặt trong `ui/components/` |
| Đổi màu, chữ, bo góc | Chỉ trong `ui/theme/` (`NotebookColors.kt`, `NotebookType.kt`); cặp màu mới phải thêm vào `NotebookContrastTest` |

Không đặt quy tắc nghiệp vụ trong Composable, ViewModel, DAO hay controller. Không import Room, Retrofit hay Android vào `domain/` hoặc `application/`.
