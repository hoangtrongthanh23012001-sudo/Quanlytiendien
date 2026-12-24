# 🏠 QUẢN LÝ TIỀN ĐIỆN

## ⚡ Hệ Thống Quản Lý Hóa Đơn Tiền Điện Điện Tử

Ứng dụng web giúp khách hàng tra cứu hóa đơn, thanh toán trực tuyến, và xem lịch sử thanh toán.

---

## 🚀 KHỞI ĐỘNG NHANH

### Bước 1: Chuẩn bị
```bash
✓ Docker Desktop hoặc XAMPP + MySQL
✓ Web browser sẵn sàng
✓ Port 8081 khả dụng khi chạy Docker
```

### Bước 2: Chạy bằng Docker (khuyến nghị cho demo/PaaS)
```
1. Copy `.env.example` thành `.env`
2. Đảm bảo MySQL/XAMPP đang chạy
3. Chọn database `qltiendien` rồi import `sql/schema.sql`. Đây là schema nền để cài mới/reset demo và sẽ xóa các bảng hiện có trong database đã chọn.
4. Chạy `docker compose up -d --build`
```

Truy cập:

```
http://localhost:8081
```

### Triển khai lên Railway bằng Docker

1. Đẩy mã nguồn lên GitHub và tạo một Railway service từ repository đó. Railway sẽ tự dùng `Dockerfile` và `railway.toml`.
2. Tạo thêm MySQL service trên Railway. Trong service ứng dụng, liên kết các biến `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` (hoặc tạo các biến `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` tương ứng).
3. Trong MySQL query tool, chọn database ứng dụng sử dụng và xác nhận bằng `SELECT DATABASE();`. `DB_NAME` ghi đè `MYSQLDATABASE`; nếu không cần đổi database mặc định thì bỏ `DB_NAME`.
4. Chỉ khi cài mới/reset demo, import [sql/schema.sql](sql/schema.sql), sau đó có thể import `sql/normalize-demo-data.sql` để tạo hai tài khoản demo. Schema sẽ xóa các bảng hiện có trong database đã chọn; không chạy lại mỗi lần deploy và không trộn với dump cũ `quanlytiendien.sql`.
5. Tạo Volume Railway và mount tại `/var/www/html/storage` nếu cần giữ khóa blockchain, log hoặc file upload sau mỗi lần deploy.
6. Deploy lại service và kiểm tra `https://<domain-cua-ban>/health.php`. Railway sẽ dùng endpoint này làm healthcheck.

Không đặt mật khẩu database, khóa blockchain hoặc `FACE_DESCRIPTOR_KEY` trong Git. Hãy thêm chúng bằng Variables/Secrets của Railway. Railway tự cấp `PORT`; container đã được cấu hình để Apache lắng nghe đúng cổng đó.

Các thay đổi schema sau này cần migration mới; không chỉnh sửa schema nền để dùng như migration cập nhật database đang chạy.

### Bước 3: Tạo khóa blockchain cho chữ ký số
```bash
php scripts/generate_blockchain_keys.php
```

### Bước 4: Khởi tạo blockchain từ dữ liệu lịch sử
```bash
php scripts/init_blockchain_from_history.php
```

Nếu cần làm lại toàn bộ blockchain từ đầu, dùng:
```bash
php scripts/init_blockchain_from_history.php --force
```

---

## 📖 HƯỚNG DẪN CHI TIẾT

**👉 ĐỌC FILE NÀY TRƯỚC:**

| File | Mô tả | Dùng cho |
|------|-------|---------|
| **[SUMMARY.md](SUMMARY.md)** | 📌 Tóng tắt kết quả kiểm tra | 👤 Tất cả |
| **[SETUP_GUIDE.md](SETUP_GUIDE.md)** | 📋 Hướng dẫn cài đặt từng bước | 👤 Nhà phát triển |
| **[DIAGNOSTIC_REPORT.md](DIAGNOSTIC_REPORT.md)** | 🔍 Báo cáo chi tiết các vấn đề | 👤 QA/Tech Lead |
| **[FIXES_APPLIED.md](FIXES_APPLIED.md)** | ✅ Chi tiết sửa chữa được thực hiện | 👤 Lập trình viên |

---

## 🎯 TÍNH NĂNG CHÍNH

### 📱 Ứng dụng Android
- ✅ Project Android Studio độc lập tại [android-app](android-app)
- ✅ Android WebView hiển thị website responsive và giữ phiên đăng nhập PHP
- ✅ Khách hàng và admin dùng các trang, biểu mẫu và chức năng theo quyền tài khoản
- ✅ Hỗ trợ điều hướng web, tải tệp và quyền camera trên Android
- ✅ Có thể chạy trên Android Emulator hoặc điện thoại thật qua mạng LAN

Xem hướng dẫn chạy chi tiết tại [android-app/README.md](android-app/README.md).

### 👥 Khách Hàng
- ✅ **Đăng nhập** - Dùng mã KH hoặc số điện thoại
- ✅ **Tra cứu hóa đơn** - Xem chi tiết kỳ cước
- ✅ **Thanh toán** - Xem hóa đơn chưa thanh toán
- ✅ **Lịch sử thanh toán** - Xem các lần thanh toán trước

### 👨‍💼 Quản Trị
- ✅ **Quản lý tài khoản** - Thêm/sửa/xóa khách hàng
- ✅ **Nhập chỉ số điện** - Tạo hóa đơn mới
- ✅ **Ghi dữ liệu nhập chỉ số vào blockchain nội bộ MySQL** - Lưu hash, hash trước, chữ ký số và người nhập
- ✅ **Quản lý giá điện** - Cập nhật bảng giá
- ✅ **Thống kê doanh thu** - Báo cáo tài chính

---

## 📁 CẤU TRÚC THƯ MỤC

```
QLtiendien/
├── 📄 index.html                 # Trang chủ
├── 📄 login.html/php             # Đăng nhập
├── 📄 admin.html                 # Trang Admin
├── 📄 customer.html              # Trang khách hàng
│
├── 🔍 INVOICE (Hóa đơn)
│   ├── invoice-search.html/php   # Tra cứu
│   └── payment-list.html/php  # Thanh toán
│
├── 💳 PAYMENT (Thanh toán)
│   └── payment-history.html/php  # Lịch sử
│
├── 🗂️ assets/
│   ├── css/style.css             # CSS chính
│   └── img/                      # Logo + hình ảnh
│
├── 🔧 scripts/
│   └── rebuild_thongke.php       # Script rebuild dữ liệu
│
├── 📊 config.php                 # Cấu hình Database
├── 📊 data.sql                   # SQL script khởi tạo
│
└── 📚 Tài liệu
    ├── SUMMARY.md                # 📌 BẮT ĐẦU TỪ ĐÂY
    ├── SETUP_GUIDE.md            # Cài đặt chi tiết
    ├── DIAGNOSTIC_REPORT.md      # Báo cáo vấn đề
    └── FIXES_APPLIED.md          # Sửa chữa đã làm
```

---

## 🔌 TECH STACK

| Layer | Tech |
|-------|------|
| **Frontend** | HTML5, CSS3, JavaScript |
| **Backend** | PHP 7.4+ |
| **Database** | MySQL 5.7+ |
| **Server** | Apache (XAMPP) |
| **Charset** | UTF-8 / UTF-8MB4 |

---

## 📊 DATABASE SCHEMA

### 6 Bảng Chính
1. **taikhoan** - Tài khoản khách hàng + admin
2. **giadien** - Bảng giá điện theo bậc
3. **chisodien** - Chỉ số điện tháng/năm
4. **hoadon** - Hóa đơn (được tạo tự động)
5. **thanhtoan** - Ghi nhận thanh toán
6. **thongketiendien** - Thống kê chi tiết tiền

### 4 Triggers Tự Động
- `trg_tao_hoadon` - Tạo HĐ khi nhập chỉ số
- `trg_thongke_tiendien` - Tính chi tiết theo bậc
- `trg_tao_thanhtoan` - Tạo phiếu thanh toán
- `trg_capnhat_thanhtoan` - Cập nhật trạng thái

---

## 🧪 TEST CREDENTIALS

Sau khi setup database, dùng để test:

```
Tài khoản 1 (Khách hàng):
  Mã KH: KH000001
  Mật khẩu: 123456
  Quyền: nguoidung

Tài khoản 2 (Admin):
  Mã KH: KH000002
  Mật khẩu: 123456
  Quyền: admin
```

> ⚠️ **LƯU Ý:** Đây chỉ là dữ liệu test. Mật khẩu không mã hóa!

---

## ⚠️ LƯU Ý BẢOMAT

🔴 **DEVELOPMENT ONLY**

Hệ thống này **KHÔNG** được sử dụng trên production vì:
- ❌ Mật khẩu không mã hóa
- ❌ Không có CSRF protection
- ❌ Không có rate limiting
- ❌ Không có HTTPS

**Cần cải thiện trước khi deploy production!**

---

## 🐛 TROUBLESHOOTING

### Không kết nối được database?
```
✓ Kiểm tra MySQL đang chạy trong XAMPP
✓ Kiểm tra config.php (host, user, password, database)
✓ Kiểm tra database "quanlytiendien" đã tạo chưa
```

### Lỗi "Tên đăng nhập không đúng"?
```
✓ Kiểm tra dữ liệu trong bảng taikhoan
✓ Kiểm tra trạng thái: trangthai = 'hoatdong'
✓ Kiểm tra mật khẩu (plain text trong DB)
```

### Không thấy hóa đơn?
```
✓ Kiểm tra bảng chisodien có dữ liệu không
✓ Chạy: http://localhost/QLtiendien/scripts/rebuild_thongke.php
✓ Kiểm tra tháng/năm có dữ liệu không
```

👉 **Xem chi tiết trong [SETUP_GUIDE.md](SETUP_GUIDE.md) → Troubleshooting**

---

## 📞 LIÊN HỆ HỖ TRỢ

| Vấn đề | Giải pháp |
|-------|---------|
| Cài đặt | → SETUP_GUIDE.md |
| Lỗi lập trình | → DIAGNOSTIC_REPORT.md |
| Những gì được sửa | → FIXES_APPLIED.md |
| Tóng quát | → SUMMARY.md |

---

## 📋 CHECKLIST CÀI ĐẶT

- [ ] XAMPP + Apache + MySQL chạy
- [ ] Database "quanlytiendien" được tạo
- [ ] Tất cả 6 bảng có dữ liệu
- [ ] Tài khoản mẫu được tạo
- [ ] Có thể truy cập http://localhost/QLtiendien/
- [ ] Có thể đăng nhập thành công
- [ ] Có thể tra cứu hóa đơn

---

## 🔄 NEXT STEPS

1. **Đọc:** [SUMMARY.md](SUMMARY.md) (5 phút)
2. **Làm theo:** [SETUP_GUIDE.md](SETUP_GUIDE.md) (20 phút)
3. **Test:** Thử các chức năng (10 phút)
4. **Phát triển:** Thêm tính năng mới

---

## 📝 LICENSE

Private Project - EVN

---

## 🎉 SẴN SÀNG!

**Hệ thống Quản Lý Tiền Điện đã sẵn sàng để cài đặt.**

👉 **Bắt đầu từ: [SUMMARY.md](SUMMARY.md)**

---

*Cập nhật lần cuối: 28/05/2026*
