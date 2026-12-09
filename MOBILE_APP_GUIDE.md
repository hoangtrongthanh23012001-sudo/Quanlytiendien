# Hướng dẫn phần điện toán di động

## Mục tiêu

Hệ thống quản lý tiền điện được triển khai theo mô hình **Progressive Web App (PWA)**. Người dùng có thể mở hệ thống trên điện thoại, cài ứng dụng lên màn hình chính và tiếp tục xem giao diện khung khi mất kết nối.

## Thành phần đã triển khai

- `manifest.webmanifest`: tên ứng dụng, biểu tượng, màu giao diện, chế độ standalone và màn hình dọc.
- `sw.js`: service worker. Chỉ cache tài nguyên tĩnh và `offline.html`; không cache API, session hoặc dữ liệu hóa đơn cá nhân.
- `assets/js/pwa.js`: đăng ký service worker và hiển thị nút cài ứng dụng khi trình duyệt hỗ trợ.
- `offline.html`: màn hình phản hồi khi thiết bị không có mạng.
- `assets/css/style.css`: thanh điều hướng có thể cuộn ngang, vùng chạm tối thiểu 44px và nút cài đặt phù hợp màn hình nhỏ.

## Cách chạy demo trên điện thoại

1. Khởi động Apache và MySQL bằng XAMPP.
2. Truy cập hệ thống qua địa chỉ mạng LAN của máy chủ, ví dụ `http://192.168.1.10/quanlytiendien/`.
3. Điện thoại và máy tính phải cùng mạng Wi-Fi.
4. Đăng nhập trên Chrome Android hoặc Safari iOS.
5. Chọn `Cài ứng dụng` hoặc thao tác `Add to Home Screen` của trình duyệt.
6. Tắt mạng để kiểm tra màn hình offline. Các API tra cứu và thanh toán vẫn yêu cầu kết nối máy chủ.

Đăng nhập bằng khuôn mặt cần HTTPS vì Android/Chrome không cung cấp camera cho website mở bằng địa chỉ HTTP trong mạng LAN. APK Android debug đã cấu hình HTTPS cho XAMPP tại `192.168.1.102`; certificate CA phát triển được giới hạn trong APK cho IP LAN và emulator. Khóa riêng CA chỉ nằm trong `C:\xampp\apache\conf\ssl.key`, không đưa vào repository.

Build APK Android cho XAMPP bằng lệnh:

```powershell
cd android-app
.\gradlew.bat :app:assembleDebug
```

APK đầu ra: `android-app/app/build/outputs/apk/debug/app-debug.apk`. Cài lại APK sau mỗi lần build. Để dùng deployment HTTPS khác, truyền URL thật bằng `-PwebsiteUrl=https://<ten-mien>/`; HTTP bị từ chối khi build.

CA cục bộ chỉ được tin cậy bên trong APK Android. Chrome/PWA trên điện thoại cần một chứng chỉ công khai hợp lệ hoặc cài CA phát triển vào thiết bị trước khi mở website HTTPS. Chứng chỉ phát triển này chỉ dành cho kiểm thử mạng LAN, không dùng cho production.

## Tiêu chí trình bày đồ án

- **Tính di động:** giao diện responsive và chạy ở chế độ standalone.
- **Tính thích nghi mạng:** service worker cung cấp cache tài nguyên tĩnh và phản hồi offline.
- **Tính an toàn:** dữ liệu động, session, hóa đơn và thanh toán không được lưu vào cache trình duyệt.
- **Khả năng mở rộng:** có thể bổ sung Web Push, camera đọc QR và đồng bộ nền ở các phiên bản sau.

## Lưu ý khi triển khai thật

PWA cần HTTPS để hoạt động đầy đủ trên thiết bị thật. Ngoại lệ phổ biến là `localhost`; môi trường XAMPP trong mạng LAN nên dùng HTTPS nếu cần kiểm thử service worker trên điện thoại.