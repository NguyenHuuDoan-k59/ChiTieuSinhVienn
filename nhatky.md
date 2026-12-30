# Nhật ký thực hiện ứng dụng "Chi Tiêu Sinh Viên"

Sinh viên: Nguyễn Hữu Doan - K235480106008 - Lớp K59KTP.K01

## 1. Ý tưởng ban đầu và yêu cầu

- Ứng dụng Android giúp sinh viên ghi lại thu chi hằng ngày, chạy hoàn toàn offline, viết bằng Kotlin và Jetpack Compose.
- Thêm, sửa, xóa giao dịch; xem tổng thu, tổng chi, số dư theo tháng; thống kê chi tiêu theo danh mục.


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
tác giả: Nguyễn Hữu Doan, MSSV K235480106008, lớp K59KTP.K01.
```

<img width="911" height="822" alt="{70F72965-8EA4-469A-B841-9713E1D27433}" src="https://github.com/user-attachments/assets/864243ec-4dfc-4573-a374-e08bad320aec" />


## 2. Sinh mã nguồn bằng Google AI Studio

Em dán prompt vào Google AI Studio để sinh mã nguồn dự án Android và chạy xem trước trên máy ảo của AI Studio.

<img width="1918" height="884" alt="{E17FDAD4-0757-411F-9B00-7C3878154CE8}" src="https://github.com/user-attachments/assets/5da24987-13c9-4368-9fc5-e7b745e7264f" />


## 3. Đưa mã nguồn lên GitHub

Em đưa mã nguồn lên repository: https://github.com/NguyenHuuDoan-k59/ChiTieuSinhVienn

<img width="1920" height="1080" alt="{30FA0FFD-7EEE-4955-93F9-D6D7D24F29F1}" src="https://github.com/user-attachments/assets/9ecab745-824a-42c1-8787-ef05fa2e695f" />


## 4. Biên dịch trong Android Studio

Em clone repo từ GitHub về Android Studio, chờ Gradle Sync và xuất file APK thành công.
<img width="383" height="308" alt="{77C362FA-6C34-45F0-9CA3-72EB9FE8EE91}" src="https://github.com/user-attachments/assets/03453161-23ea-436e-91e7-473f08fa0ad4" />
<img width="343" height="701" alt="{771D5182-3820-498B-BAFD-33060DD692BB}" src="https://github.com/user-attachments/assets/7e34013d-0c42-4de6-a294-e2338cf07752" />



## 5. Chạy thử ứng dụng

Ứng dụng chạy mượt trên máy ảo Medium Phone API 37.0

<img width="1920" height="1080" alt="{2B90F8A6-4F3C-4081-92E0-5EC6E0AEECB0}" src="https://github.com/user-attachments/assets/38db4813-2ad0-4ede-99fd-b3cbad007f08" />

