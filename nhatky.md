# Nhật ký thực hiện ứng dụng "Chi Tiêu Sinh Viên"

Sinh viên: Nguyễn Hữu Doan - K235480106008 - Lớp K59KTP.K01

## 1. Ý tưởng ban đầu và yêu cầu

- Ứng dụng Android giúp sinh viên ghi lại thu chi hằng ngày, chạy hoàn toàn offline, viết bằng Kotlin và Jetpack Compose.
- Thêm, sửa, xóa giao dịch; xem tổng thu, tổng chi, số dư theo tháng; thống kê chi tiêu theo danh mục.

Em đưa đề bài cho Claude và được gợi ý ý tưởng cùng prompt dưới đây:

```
Tạo ứng dụng Android "Chi Tiêu Sinh Viên" bằng Kotlin và Jetpack Compose, giao diện tiếng Việt, Material 3.
Chức năng:
1. Thêm khoản thu/chi: số tiền, danh mục (Ăn uống, Đi lại, Học tập, Giải trí, Khác), ghi chú, ngày.
2. Danh sách giao dịch, mới nhất ở trên; sửa và xóa được (hỏi lại trước khi xóa).
3. Màn hình chính hiện tổng thu, tổng chi, số dư của tháng hiện tại.
4. Thống kê chi tiêu theo danh mục.
Lưu dữ liệu trên máy bằng Room. Không đăng nhập, không Firebase, không gọi API.
Kiểm tra dữ liệu nhập: số tiền phải lớn hơn 0.
Tạo README.md gồm tên app, ý tưởng, chức năng chính,
tác giả: Nguyễn Hữu Doan, MSSV K235480106008, lớp 59KMT.
```

<img src="images/01-y-tuong-prompt.png" width="600">

## 2. Sinh mã nguồn bằng Google AI Studio

Em dán prompt vào Google AI Studio để sinh mã nguồn dự án Android và chạy xem trước trên máy ảo của AI Studio.

<img src="images/02-aistudio-sinh-code.png" width="600">

## 3. Đưa mã nguồn lên GitHub

Em đưa mã nguồn lên repository: [dán link repo của bạn]

<img src="images/03-push-github.png" width="600">

## 4. Biên dịch trong Android Studio

Em mở dự án trong Android Studio và chờ Gradle Sync. Em xóa dòng `signingConfig = signingConfigs.getByName("debugConfig")` trong `app/build.gradle.kts` vì dự án tải về không có file `debug.keystore`. Gradle build hoàn tất sau khoảng 3 phút 27 giây.

<img src="images/04-android-studio-build.png" width="600">

## 5. Chạy thử ứng dụng

Lần chạy đầu báo lỗi "Device is offline" do máy ảo chưa sẵn sàng. [Ghi cách bạn đã sửa và kết quả chạy, trên máy ảo hay LDPlayer]

<img src="images/05-app-chay-tren-dien-thoai.png" width="600">
