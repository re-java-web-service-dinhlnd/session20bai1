# Employee Management System - Module Xác Thực và Bảo Mật API

## Báo cáo tích hợp

### 1. Phân tích sự khác biệt giữa Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
|---|---|---|
| **Mục đích** | Cấp quyền truy cập trực tiếp vào các API nghiệp vụ. Được gửi kèm trong mỗi request để xác thực danh tính người dùng | Dùng để xin cấp lại Access Token mới khi Access Token cũ hết hạn, giúp duy trì phiên làm việc liên tục |
| **Vòng đời** | Ngắn (15 phút). Thời gian sống ngắn giúp giảm thiểu rủi ro nếu bị đánh cắp | Dài (7 ngày). Cho phép người dùng không cần đăng nhập lại trong thời gian dài |
| **Lưu trữ phía Client** | Lưu trong bộ nhớ ứng dụng (memory/variable). Tránh lưu vào localStorage vì dễ bị tấn công XSS | Lưu trong HttpOnly Cookie hoặc secure storage. HttpOnly Cookie không thể bị truy cập bởi JavaScript, giúp chống XSS hiệu quả |

### 2. Phân tích rủi ro và cơ chế phòng ngự

**Rủi ro khi bị lộ Access Token:**
- Kẻ tấn công có thể mạo danh người dùng để truy cập các API nghiệp vụ trong thời gian token còn hiệu lực
- Tuy nhiên, do Access Token có thời gian sống ngắn (15 phút), cửa sổ tấn công bị giới hạn đáng kể

**Rủi ro khi bị lộ Refresh Token:**
- Nghiêm trọng hơn vì kẻ tấn công có thể liên tục xin cấp Access Token mới trong suốt vòng đời của Refresh Token (7 ngày)
- Điều này cho phép duy trì quyền truy cập trái phép trong thời gian dài

**Cách cờ `revoked` trong CSDL giúp phòng ngự:**
- Khi phát hiện token bị lộ hoặc khi người dùng đăng xuất, hệ thống cập nhật cờ `revoked = true` và `expired = true` cho tất cả token liên quan trong bảng Token
- Bộ lọc JWT (JwtAuthenticationFilter) không chỉ kiểm tra chữ ký và thời hạn của JWT mà còn truy vấn cơ sở dữ liệu để xác nhận token chưa bị thu hồi. Nếu token đã bị revoke, request sẽ bị từ chối ngay lập tức với lỗi 401
- Cơ chế này cho phép vô hiệu hóa token ngay tức thì (server-side revocation), khắc phục điểm yếu cố hữu của JWT là không thể thu hồi sau khi đã phát hành
- Không xóa cứng (hard delete) token mà chỉ đánh dấu trạng thái, giúp lưu giữ lịch sử cho mục đích audit log và truy vết bảo mật

## Hướng dẫn chạy

1. Cấu hình MySQL: tạo database `employee_management` hoặc để Hibernate tự tạo
2. Cập nhật `application.properties` với thông tin kết nối MySQL của bạn
3. Chạy ứng dụng: `./gradlew bootRun`
4. Dữ liệu mẫu sẽ được tự động khởi tạo:
   - Admin: username=`admin`, password=`admin123` (ROLE_ADMIN, ROLE_USER)
   - User: username=`user`, password=`user123` (ROLE_USER)
5. Sử dụng file `api-test.http` để test các API theo kịch bản nghiệp vụ

## Công nghệ sử dụng
- Spring Boot, Spring Security, Spring Data JPA
- JWT (jjwt 0.12.6)
- MySQL
- Lombok
- Java Stream API
