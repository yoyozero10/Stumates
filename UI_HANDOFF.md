# StudyLoop Android — bàn giao thiết kế lại giao diện

Đường dẫn file Android tính từ `app/src/main/java/com/aistudyloop/` (xem [ARCHITECTURE.md](ARCHITECTURE.md)).

Mục tiêu: khi mở app, người học biết hôm nay cần học gì, bắt đầu quiz ở đâu và còn bao xa tới mục tiêu. Dùng Jetpack Compose + Material 3 hiện có. Tham khảo [Apple Design Skill](https://github.com/dickwu/apple-design-skill) về thứ bậc nội dung, khoảng trắng, phản hồi và khả năng tiếp cận; giữ thao tác Back, bàn phím và quyền thông báo theo Android.

## Trạng thái hiện tại (13/12/2026)

Nhánh `codex/ui-theme` đã làm xong cả ba phiếu bằng hệ giao diện “Vở ô li”: nền giấy ô li, chữ Fraunces + Be Vietnam Pro, component tự vẽ trong `ui/components/` thay cho nút, trường nhập và thanh điều hướng mặc định của Material 3.

- `ui/study/` sau đó đã được tách theo màn hình (`ui/plan/`, `ui/today/`, `ui/roadmap/`, `ui/review/`, `ui/progress/`, `ui/common/`); vị trí file hiện tại xem [ARCHITECTURE.md](ARCHITECTURE.md).
- Phiếu 2 (`ui/App.kt`, `ui/study/`) và phiếu 3 (`ui/quiz/`) đã nằm trên nhánh này. `StudyOverview.kt` đã bị xóa, thay bằng `TodayScreen`, `RoadmapScreen` và `ProgressScreen`.
- Nhánh `codex/ui-learning` và `codex/ui-quiz` sẽ xung đột với các file trên. Cả nhóm cần thống nhất: rebase những phần còn giá trị lên `codex/ui-theme`, hoặc đóng hai nhánh đó.
- Kịch bản ở mục “Ghép và nghiệm thu” đã chạy trên emulator API 35 với mock backend: sáng/tối, chữ 150%, xoay máy, tắt hiệu ứng, lộ trình 90 ngày, mất mạng khi xem giải thích, từ chối quyền thông báo. Chưa thử trên máy thật.

Phần dưới giữ nguyên như bản bàn giao gốc để tham khảo.

## Trước khi chia nhánh — trưởng nhóm

Cả ba nhánh bắt đầu từ cùng commit chứa form tạo lộ trình từ kỹ năng và giao diện quiz sau:

```kotlin
@Composable
fun QuizScreen(
    question: String,
    options: List<String>,
    feedback: Feedback?,
    enabled: Boolean,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
)
```

Đây là hợp đồng chung cho cả ba nhánh. Giữ kiểu `Feedback` của `ui/quiz/QuizFeedback.kt`. `options` giữ nguyên tiền tố A–D; `onAnswer` trả về một chữ cái. `enabled` cho phép chọn đáp án; nút Tiếp tục dựa trên việc đã có phản hồi, không phụ thuộc vào việc có được chọn đáp án nữa hay không.

Build commit gốc bằng JDK 17: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug`. Chia sẻ cùng mã SHA cho cả nhóm. Mỗi người tạo nhánh riêng từ SHA đó. Không sửa Gradle, backend, Room, ViewModel hay file của thành viên khác trong ba PR. Nếu cần đổi hợp đồng, báo trưởng nhóm trước khi sửa.

## Phiếu 1 — Giao diện chung và khả năng tiếp cận

**Nhánh:** `codex/ui-theme`. **File sở hữu:** `MainActivity.kt`, `ui/theme/StudyTheme.kt`.

1. Định nghĩa hai bảng màu sáng/tối theo cài đặt hệ thống: nền trung tính, bề mặt đọc bài, chữ chính/phụ, một màu nhấn cho hành động chính, màu phản hồi đúng/sai. Công bố bằng các vai trò chuẩn của `MaterialTheme`.
2. Thiết lập kiểu chữ cho tiêu đề màn hình, tên bài, nội dung và nhãn. Dùng đơn vị sp; thống nhất hình dạng nút, trường nhập và nhóm nội dung. Không yêu cầu hai nhóm còn lại gọi component tự tạo.
3. Áp theme ở Activity, bảo đảm biểu tượng thanh trạng thái và thanh điều hướng hệ thống dễ nhìn ở cả hai chế độ. Activity quản lý phần hệ thống; phần đệm nội dung do nhóm 2 xử lý một lần.
4. **Nghiệm thu:** chữ thường có tương phản tối thiểu 4,5:1 với nền; ảnh sáng/tối cùng một màn hình; kiểm tra cỡ chữ hệ thống 150%. Ghi lại lỗi thuộc màn hình khác để chủ file sửa.

**Bàn giao:** một PR, hai ảnh sáng/tối, bảng ngắn chỉ ra vai trò màu và kiểu chữ để nhóm 2–3 đối chiếu. Hai nhóm đó có thể dùng MaterialTheme mặc định ngay từ ngày đầu.

## Phiếu 2 — Điều hướng, tạo mục tiêu và ba màn hình chính

**Nhánh:** `codex/ui-learning`. **File sở hữu:** `ui/App.kt`, `ui/study/` (`GoalForm.kt`, `StudyOverview.kt`, `StudyViewModel.kt`); màn hình mới như `TodayScreen.kt`, `RoadmapScreen.kt`, `ProgressScreen.kt` đặt trong `ui/study/`. Đây là nhóm duy nhất kết nối UI với ViewModel.

1. Khi chưa có mục tiêu, hiện form tạo lộ trình. Giữ kỹ năng, trình độ, số ngày (1–90), phút/ngày (1–240); thu gọn tài liệu tùy chọn. Cho phép tạo khi không có PDF/text. Hiện lỗi cạnh trường nhập sai, báo đang tạo và ngăn gửi lặp. Khi thay mục tiêu, giữ xác nhận hiện có.
2. Khi đã có mục tiêu, mở mặc định **Hôm nay**. Thanh điều hướng dưới có biểu tượng và nhãn cho **Hôm nay / Lộ trình / Tiến độ**. Giữ tab khi xoay máy, tránh để thanh dưới che nội dung hoặc bàn phím che nút trên form.
3. **Hôm nay:** hiển thị chủ đề, mục tiêu buổi học và một hành động chính: Làm quiz, Tiếp tục quiz hoặc Hoàn thành ngày, tùy trạng thái. Hiển thị thông báo phù hợp nếu ngày tiếp theo còn khóa hoặc lộ trình đã xong. Giữ lối vào nhắc học.
4. **Lộ trình:** danh sách ngày theo thứ tự, phân biệt Bài hiện tại / Đã hoàn thành / Chưa mở bằng chữ hoặc biểu tượng có mô tả. **Tiến độ:** trình bày số ngày hoàn thành trên tổng số ngày, điểm và streak theo dữ liệu hiện có; không tính điểm lần thứ hai.
5. Mở quiz từ Hôm nay và ẩn thanh dưới. Nối `onAnswer` với `model.answer`, `onNext` với `model.next`. Back trở về Hôm nay; khi vào lại, dùng đáp án đã lưu. Sau câu cuối, cho phép hoàn thành ngày bằng `model.complete`. Nhóm 2 sở hữu điều hướng và hành động hoàn thành; không vẽ lại nội dung quiz.

**Nghiệm thu PR:** thử tạo mục tiêu trống tài liệu, nhập số phút không hợp lệ, hủy thay mục tiêu, chuyển đủ ba tab, mở quiz rồi Back. Khi chưa ghép PR 3, dùng QuizScreen của commit gốc. Bàn giao ảnh form và ba tab; ghi thiết bị/API đã thử.

## Phiếu 3 — Câu hỏi, đáp án và giải thích

**Nhánh:** `codex/ui-quiz`. **File sở hữu:** `ui/quiz/QuizScreen.kt`, tùy chọn `ui/quiz/QuizFeedback.kt`. Dùng chữ ký đã chốt. Mọi trạng thái đến từ tham số; component không tự gọi mạng, ghi Room, tính điểm hoặc điều hướng.

1. Hiển thị một câu hỏi và bốn lựa chọn theo thứ tự A–D. Mỗi lựa chọn là một vùng chạm ít nhất 48 dp, đọc được bằng TalkBack. Cho phép nội dung dài xuống dòng và cuộn qua màn hình chứa quiz.
2. Chạm một lựa chọn gửi đúng một chữ cái. Khi đã trả lời, khóa lựa chọn; phân biệt “Bạn chọn” và “Đáp án đúng” bằng chữ, không chỉ bằng màu. Không hiển thị đáp án đúng trước khi người học trả lời.
3. Câu đúng: hiện phản hồi và điểm do ứng dụng cung cấp. Câu sai: hiện ngay phần giải thích đã lưu, báo đang lấy giải thích AI khi `feedback.loading`, cập nhật khi nhận kết quả. Mất mạng vẫn đọc và tiếp tục được.
4. **Tiếp tục** chỉ phát `onNext`. Nhóm 3 không sửa thanh dưới, nút Back hoặc tự hoàn thành ngày. Dùng `MaterialTheme` cho màu/chữ để build độc lập với nhóm 1.

**Nghiệm thu PR:** chạy trên màn hình quiz hiện có của commit gốc. Thử trả lời đúng, sai, bấm nhanh hai lần, giải thích chậm/mất mạng và đáp án dài ở cỡ chữ 150%. Bàn giao ảnh trước/sau khi chọn và kết quả từng ca; kiểm tra có phản hồi bằng chữ.

## Ghép và nghiệm thu — trưởng nhóm

Mỗi PR chỉ thay các file được giao. Sau khi ba PR đạt kiểm tra riêng, ghép theo thứ tự **1 → 3 → 2** để kiểm tra điều hướng tổng thể cuối cùng. Chạy lại lệnh Gradle của commit gốc. Dùng mục tiêu thử nghiệm khi kiểm tra thao tác thay lộ trình.

| Kịch bản trên emulator | Kết quả cần thấy |
|---|---|
| Tạo mục tiêu không tài liệu; sau đó thử hủy thay thế bằng mục tiêu khác | Tạo được kế hoạch đầu tiên; hủy không làm mất tiến độ |
| Chuyển ba tab, xoay máy, vào quiz rồi nhấn Back | Tab có nhãn; quiz ẩn thanh dưới; Back về Hôm nay |
| Chọn sai khi mất mạng, thoát và vào lại; chọn đúng câu khác | Có giải thích đã lưu; không làm lại câu đã trả lời, không cộng điểm hai lần |
| Làm hết quiz và hoàn thành ngày | Hôm nay, Lộ trình và Tiến độ thống nhất về ngày hoàn thành, điểm và streak |
| Bật chế độ tối và chữ 150%; mở bàn phím trên form | Đọc được nội dung, bấm được tác vụ chính, không bị thanh hệ thống che |

Hoàn tất khi ba PR, ảnh kiểm tra và kết quả chạy trên emulator đều có; không yêu cầu push hoặc phát hành APK trong phạm vi bàn giao này.
