# Ứng dụng Android - Quản lý tiền điện

Ứng dụng Android có màn hình đăng nhập và tra cứu hóa đơn viết native bằng Java. Các nghiệp vụ đầy đủ khác vẫn mở website bên trong WebView, nên ứng dụng PHP hiện có không bị thay thế.

## Mở và chạy

1. Cài Android Studio, Android SDK Platform 35 và JDK 17.
2. Mở thư mục `android-app` bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Tạo emulator Android hoặc kết nối điện thoại bật USB debugging.
5. Bật Apache/MySQL trong XAMPP.
6. Emulator dùng `http://10.0.2.2/quanlytiendien/`. Điện thoại thật phải dùng IPv4 của máy tính trong cùng mạng Wi-Fi, không dùng `localhost` hay `10.0.2.2`. Xem địa chỉ IPv4 bằng `ipconfig`, rồi kiểm tra URL `http://<IPv4-máy-tính>/quanlytiendien/` trên trình duyệt điện thoại.
7. Trong PowerShell tại thư mục `android-app`, build APK với địa chỉ đó (ví dụ máy tính có IPv4 `192.168.1.25`):

   ```powershell
   .\gradlew.bat assembleDebug "-PwebsiteUrl=http://192.168.1.25/quanlytiendien/"
   ```

8. Cài file `app/build/outputs/apk/debug/app-debug.apk`. Nếu điện thoại không mở được URL ở bước 6, kiểm tra Apache đang chạy, cho phép Apache/cổng 80 qua Windows Firewall trên mạng Private, và đảm bảo router không bật cô lập thiết bị Wi-Fi.

## Chức năng native Java

- Màn hình đăng nhập Android gọi `mobile-api.php`, giữ phiên PHP bằng cookie dùng chung với WebView.
- Khách hàng tra cứu hóa đơn theo tháng/năm ngay trong giao diện native.
- Admin có thể mở khu vực quản trị website; khách hàng có thể mở đầy đủ các chức năng web.
- Màn hình native tự khôi phục phiên còn hiệu lực và đăng xuất qua API.
- `InvoicePeriod` gom quy tắc miền cho kỳ hóa đơn; `MobileApiClient` đảm nhiệm giao tiếp HTTP và ánh xạ dữ liệu; các model Java giữ dữ liệu phiên/hóa đơn.

## Kiểm thử Java

Chạy kiểm thử đơn vị từ thư mục `android-app`:

```powershell
.\gradlew.bat testDebugUnitTest
```

Các bài test hiện xác nhận kỳ hóa đơn hợp lệ được định dạng nhất quán cho API/giao diện và từ chối tháng/năm ngoài phạm vi. Có thể kiểm tra biên dịch APK bằng `.\gradlew.bat assembleDebug`. Kiểm thử API với tài khoản thật cần Apache/MySQL đang chạy và emulator/thiết bị Android; chưa tự động hóa kiểm thử đầu-cuối.

## Chức năng WebView giữ nguyên

- Đăng nhập bằng mã khách hàng hoặc số điện thoại; PHP chuyển người dùng đến trang theo quyền khách hàng/admin.
- Khách hàng: trang chủ, tra cứu hóa đơn, biểu đồ tiêu thụ, thanh toán, lịch sử thanh toán và cài đặt bảo mật.
- Admin: dashboard, quản lý khách hàng, nhập chỉ số điện, giá điện, hóa đơn/thanh toán, thống kê, anomalies và các công cụ admin đang có trên website.
- Các trang PHP đang được bảo vệ bằng session/role tiếp tục dùng guard hiện tại; WebView bật cookie để giữ session xuyên suốt điều hướng.
- Hỗ trợ tải tệp từ biểu mẫu web, nút Back Android và yêu cầu quyền camera của trang.

Native API sử dụng cùng các biến database PHP hiện có. Không cấu hình thông tin MySQL trực tiếp trong ứng dụng Android.

## Lưu ý

XAMPP nội bộ dùng HTTP và bật `usesCleartextTraffic`. Trên điện thoại thật, máy tính và điện thoại phải cùng mạng; Apache cần được Windows Firewall cho phép qua cổng 80.

Đăng nhập khuôn mặt dùng `getUserMedia`; Android chỉ cho phép camera trên secure origin. Để dùng chức năng này trên điện thoại thật, cấu hình HTTPS cho website. Upload tệp hoạt động qua bộ chọn tệp của Android.

Các tính năng mà website cần dịch vụ ngoài (ví dụ CDN, bản đồ hoặc xử lý Spark) vẫn phụ thuộc vào dịch vụ đó và kết nối Internet.
