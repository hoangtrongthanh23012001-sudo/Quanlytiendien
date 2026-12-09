# Ứng dụng Android - Quản lý tiền điện

Đây là ứng dụng Android dùng WebView toàn màn hình để mở chính website Quản lý tiền điện. Đăng nhập, session và phân quyền do PHP xử lý, vì vậy khách hàng và admin dùng được cùng các trang/nghiệp vụ như trên web.

## Mở và chạy

1. Cài Android Studio, Android SDK Platform 35 và JDK 17.
2. Mở thư mục `android-app` bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Tạo emulator Android hoặc kết nối điện thoại bật USB debugging.
5. Bật Apache/MySQL trong XAMPP.
6. App tự dùng `http://10.0.2.2/quanlytiendien/` trên emulator và `http://192.168.1.102/quanlytiendien/` trên điện thoại thật. Nếu IP máy tính đổi, cập nhật `WEBSITE_URL` trong `MainActivity.java` rồi build lại. Có thể xem IP bằng lệnh `ipconfig` trên Windows.
7. Nhấn Run để cài APK hoặc cài file `app/build/outputs/apk/debug/app-debug.apk`.

## Chức năng

- Đăng nhập bằng mã khách hàng hoặc số điện thoại; PHP chuyển người dùng đến trang theo quyền khách hàng/admin.
- Khách hàng: trang chủ, tra cứu hóa đơn, biểu đồ tiêu thụ, thanh toán, lịch sử thanh toán và cài đặt bảo mật.
- Admin: dashboard, quản lý khách hàng, nhập chỉ số điện, giá điện, hóa đơn/thanh toán, thống kê, anomalies và các công cụ admin đang có trên website.
- Các trang PHP đang được bảo vệ bằng session/role tiếp tục dùng guard hiện tại; WebView bật cookie để giữ session xuyên suốt điều hướng.
- Hỗ trợ tải tệp từ biểu mẫu web, nút Back Android và yêu cầu quyền camera của trang.

## Lưu ý

XAMPP nội bộ dùng HTTP và bật `usesCleartextTraffic`. Trên điện thoại thật, máy tính và điện thoại phải cùng mạng; Apache cần được Windows Firewall cho phép qua cổng 80.

Đăng nhập khuôn mặt dùng `getUserMedia`; Android chỉ cho phép camera trên secure origin. Để dùng chức năng này trên điện thoại thật, cấu hình HTTPS cho website. Upload tệp hoạt động qua bộ chọn tệp của Android.

Các tính năng mà website cần dịch vụ ngoài (ví dụ CDN, bản đồ hoặc xử lý Spark) vẫn phụ thuộc vào dịch vụ đó và kết nối Internet.
