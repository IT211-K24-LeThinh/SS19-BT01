# BT01: Phân tích Token hết hạn sớm

## Phần 1 - Phân tích logic

### Vấn đề
Người dùng phải đăng nhập lại sau 30 giây thay vì 15 phút.

### Nguyên nhân gốc rễ
Dòng code gây lỗi:
```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```
Hằng số được đặt là 30 **giây** (`TimeUnit.SECONDS.toMillis(30)`) thay vì 15 **phút** (`TimeUnit.MINUTES.toMillis(15)`). Điều này khiến Access Token chỉ có thời gian sống 30 giây. Sau 30 giây, token hết hạn, mọi request của người dùng đều bị từ chối, buộc họ phải đăng nhập lại.

### Cách khắc phục
```java
private final long ACCESS_TOKEN_EXP_MS = TimeUnit.MINUTES.toMillis(15);
```
Sử dụng `TimeUnit.MINUTES` để chuyển đổi 15 phút sang mili giây (900,000 ms).

## Phần 2 - Kết quả
Main method trong TokenService.java chạy và xác nhận:
- ACCESS_TOKEN_EXP_MS = 900,000 ms = 15 phút
- Token được tạo ra hợp lệ ngay sau khi tạo
- Token vẫn hợp lệ sau 1 giây
- Token sẽ hết hạn sau đúng 15 phút
