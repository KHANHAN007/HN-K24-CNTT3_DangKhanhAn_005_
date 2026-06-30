## Phần 1 - Tái cấu trúc TransferService

### Prompt chain

1. "Hãy phân tích đoạn `TransferService` đang có nhiều if-else để tính phí, gửi OTP và sync core banking. Chỉ ra các vi phạm SOLID và đề xuất hướng tách module."
2. "Hãy refactor logic tính phí bằng `FeeStrategy` cho `INTERNAL`, `NAPAS_247`, `SWIFT`. Code cần dễ mở rộng khi thêm loại chuyển khoản mới."
3. "Hãy tách gửi OTP và sync core banking ra khỏi logic trừ tiền cốt lõi. Đề xuất interface để xử lý các tác vụ sau giao dịch."
4. "Hãy review lại code vừa sinh, ưu tiên tính đúng đắn của tiền tệ và khả năng test đơn vị."

### Giải pháp

Code nằm trong `src/main/java/refactoring`:

- `FeeStrategy`: hợp đồng chung cho các cách tính phí.
- `InternalFeeStrategy`, `Napas247FeeStrategy`, `SwiftFeeStrategy`: các chiến lược tính phí riêng.
- `FeeStrategyFactory`: chọn strategy phù hợp theo `TransferType`.
- `TransferTask`: hợp đồng cho các tác vụ phụ sau giao dịch.
- `OtpNotificationTask`, `CoreBankingSyncTask`: tác vụ gửi OTP và đồng bộ core banking.
- `TransferService`: chỉ còn nhiệm vụ điều phối giao dịch, trừ tiền, cộng tiền, tạo `Transaction`, sau đó gọi các task phụ.

Lợi ích:

- Khi thêm loại phí mới, chỉ cần tạo class mới implements `FeeStrategy`, không phải sửa if-else trong service.
- OTP/core banking có thể thay bằng email service, Kafka queue hoặc retry job mà không ảnh hưởng logic chuyển tiền.
- Dùng `BigDecimal` thay vì `double` để tránh sai số tiền tệ.

### Phân tích lỗi AI và cách khắc phục

Ở lần sinh code đầu tiên, AI đề xuất dùng `double` vì bám sát đoạn code mẫu trong đề. Cách này không tối ưu cho nghiệp vụ ngân hàng vì số thực dấu phẩy động có thể gây sai số khi tính tiền. Tôi đã sửa sang `BigDecimal`, thêm validate số tiền phải dương và viết test cho phí NAPAS/SWIFT để chứng minh kết quả tính phí đúng.

## Phần 2 - Debugging bảo mật và xử lý lỗi

### Prompt chain

1. "Hãy giải thích vì sao `throw AccessDeniedException` trong `JwtAuthenticationFilter` có thể làm API trả 500 thay vì 403 JSON."
2. "Hãy đề xuất cách xử lý tập trung lỗi 401/403 trong Spring Security bằng `AuthenticationEntryPoint` và `AccessDeniedHandler`."
3. "Hãy refactor `JwtAuthenticationFilter` để filter chỉ làm nhiệm vụ xác thực token, không tự xử lý authorization cho `/api/admin`."
4. "Hãy viết code `SecurityFilterChain` trả JSON đồng nhất cho lỗi `FORBIDDEN` và `UNAUTHORIZED`."

### Nguyên nhân gốc rễ

`JwtAuthenticationFilter` là custom filter chạy trong security filter chain. Khi filter tự kiểm tra role và ném `AccessDeniedException`, exception có thể không đi qua đúng cơ chế `ExceptionTranslationFilter`/handler của Spring Security. Vì vậy lỗi bị servlet container xử lý như exception chung và có thể trả về HTTP 500 thay vì HTTP 403.

Không nên chỉ bọc `try-catch` trong filter vì:

- Mỗi filter sẽ tự viết response lỗi riêng, làm API mất tính đồng nhất.
- Logic authorization bị trộn vào authentication filter, vi phạm Single Responsibility.
- Khó mở rộng cho nhiều endpoint khác, khó audit và khó test.

### Giải pháp

Code nằm trong `src/main/java/security`:

- `JwtAuthenticationFilter`: chỉ đọc Bearer token, parse JWT và set `Authentication` vào `SecurityContext`.
- `SecurityConfig`: khai báo `/api/admin/**` cần `ROLE_ADMIN`.
- `JsonAccessDeniedHandler`: trả HTTP 403 với JSON `{"error":"FORBIDDEN","message":"..."}`.
- `JsonAuthenticationEntryPoint`: trả HTTP 401 với JSON `{"error":"UNAUTHORIZED","message":"..."}`.
- `JwtTokenService`: parse token và lấy `subject`/`roles`.

Với cách này, authorization được khai báo tập trung trong Spring Security, còn response lỗi được chuẩn hóa tại một nơi.

## Phần 3 - Phân tích và thiết kế hệ thống

### Nhiệm vụ 1 - Đề xuất Tech Stack

Prompt đã dùng:

```text
Với vai trò Solution Architect, hãy đề xuất tech stack cho ngân hàng số Rikkei Digital Bank.
Hệ thống cần quản lý khách hàng cá nhân/doanh nghiệp/giao dịch viên, hạn mức KYC, tiết kiệm,
phí giao dịch theo số dư bình quân và cảnh báo gian lận realtime khi login từ vị trí mới
và chuyển tiền lớn. Hãy nêu lý do, tính consistency, khả năng realtime và rủi ro vận hành.
```

Tóm tắt đề xuất:

- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA.
- Database giao dịch: PostgreSQL để đảm bảo ACID cho tài khoản, giao dịch và hạn mức.
- Cache/rate limit: Redis cho hạn mức ngày, OTP và token blacklist.
- Message broker: Kafka để phát sự kiện transaction/login cho fraud detection và notification.
- Realtime notification: WebSocket/SSE kết hợp Firebase Cloud Messaging cho mobile.
- Search/log/monitoring: OpenSearch/ELK, Prometheus, Grafana.
- Deploy: Docker, Kubernetes, CI/CD bằng GitHub Actions.

Nhận xét phản biện: Tôi đồng ý với stack này vì hệ thống ngân hàng cần ưu tiên consistency cho dữ liệu tiền tệ, trong khi Kafka giúp tách luồng realtime như cảnh báo gian lận và thông báo người dùng. Điểm cần cân nhắc là Kafka/Kubernetes có chi phí vận hành khá cao với MVP; nếu dự án bắt đầu nhỏ, có thể dùng managed services hoặc queue nhẹ hơn trước, sau đó mở rộng.

### Nhiệm vụ 2 - Entity Analysis

Prompt đã dùng:

```text
Hãy bóc tách nghiệp vụ Rikkei Digital Bank thành các entity database cốt lõi.
Cần bao gồm user types, KYC, tài khoản ngân hàng, giao dịch, hạn mức chuyển tiền,
tiết kiệm, login event, fraud alert và notification. Liệt kê thuộc tính quan trọng.
```

Danh sách entities:

- `User`: thông tin người dùng, loại người dùng `PERSONAL`, `BUSINESS`, `TELLER`, trạng thái.
- `KycProfile`: trạng thái KYC, loại giấy tờ, số giấy tờ, thời điểm xác minh.
- `BankAccount`: số tài khoản, số dư, số dư bình quân tháng, loại tài khoản.
- `Transaction`: tài khoản nguồn/đích, số tiền, phí, loại chuyển khoản, trạng thái.
- `TransferLimit`: hạn mức theo trạng thái KYC, ví dụ chưa KYC 2 triệu/ngày, đã KYC 500 triệu/ngày.
- `SavingAccount`: tiền gốc, kỳ hạn, lãi suất, ngày đáo hạn, trạng thái.
- `LoginEvent`: thiết bị, IP, vị trí, cờ đánh dấu có phải vị trí mới hay không.
- `FraudAlert`: giao dịch liên quan, lý do, điểm rủi ro, trạng thái tạm giữ.
- `Notification`: người nhận, kênh gửi, tiêu đề, nội dung, trạng thái gửi.

### Nhiệm vụ 3 - Thiết kế ERD

Prompt đã dùng:

```text
Từ danh sách entity đã chốt, hãy tạo ERD bằng Mermaid erDiagram cho Rikkei Digital Bank.
Thể hiện quan hệ User - BankAccount - Transaction - KYC - SavingAccount - FraudAlert - LoginEvent - Notification.
```

Mã Mermaid nằm tại `docs/erd_diagram.mmd`.

Ảnh ERD hoàn chỉnh:

![ERD](docs/erd_diagram.png)
