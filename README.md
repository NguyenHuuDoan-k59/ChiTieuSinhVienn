# Chi Tiêu Sinh Viên

Ứng dụng Android quản lý thu chi cá nhân cho sinh viên, hoạt động hoàn toàn offline, viết bằng Kotlin và Jetpack Compose (Material 3). Không cần đăng nhập, không dùng Firebase, không gọi API.

## 1. Ý tưởng ứng dụng

Sinh viên có nhiều khoản chi nhỏ hằng ngày như ăn uống, đi lại, học tập và giải trí nên khó biết tiền đã đi đâu. **Chi Tiêu Sinh Viên** là cuốn sổ thu chi gọn nhẹ trên điện thoại, giúp ghi chép nhanh, theo dõi số dư theo tháng và nhận ra danh mục tốn tiền nhất.

## 2. Chức năng chính

- **Thêm khoản thu / chi:** nhập số tiền, chọn danh mục (Ăn uống, Đi lại, Học tập, Giải trí, Khác), ghi chú và ngày.
- **Kiểm tra dữ liệu nhập:** số tiền phải lớn hơn 0 mới được lưu.
- **Danh sách giao dịch:** mới nhất ở trên, nhóm theo ngày, có tìm kiếm và lọc theo thu/chi.
- **Sửa và xóa:** chỉnh sửa giao dịch đã nhập, hỏi xác nhận trước khi xóa.
- **Tổng quan tháng:** hiển thị tổng thu, tổng chi, số dư và chuyển qua lại giữa các tháng.
- **Thống kê:** biểu đồ vòng và bảng chi tiêu theo từng danh mục.
- **Lưu trữ cục bộ:** dữ liệu lưu trên máy bằng Room, tắt app mở lại vẫn còn.

## 3. Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose + Material 3
- **Kiến trúc:** MVVM (ViewModel, StateFlow, Repository)
- **Lưu trữ:** Room
- **Phiên bản SDK:** minSdk 24 (Android 7.0 trở lên), compileSdk 37, targetSdk 37

## 4. Hướng dẫn mở project và build APK bằng Android Studio

1. Clone repo về máy (hoặc tải ZIP rồi giải nén).
2. Mở Android Studio bản mới, chọn **File → Open** và trỏ đến thư mục dự án.
3. Chờ **Gradle Sync** hoàn tất, tải thêm SDK 37 nếu được yêu cầu.
4. Chọn máy ảo hoặc điện thoại thật đã bật USB debugging, bấm **Run**.
5. Xuất APK: chọn **Build → Build APK(s)** (tên menu có thể khác tùy phiên bản).
6. File APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## 5. Thông tin tác giả

- **Họ và tên:** Nguyễn Hữu Doan
- **Mã sinh viên:** K235480106008
- **Lớp:** K59KTP.01
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android) - Mã TEE0419
