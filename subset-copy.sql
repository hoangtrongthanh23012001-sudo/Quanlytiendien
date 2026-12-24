USE qltiendien_subset_3000;

SET FOREIGN_KEY_CHECKS = 0;

DROP TRIGGER IF EXISTS trg_tao_hoadon;
DROP TRIGGER IF EXISTS trg_tao_thanhtoan;
DROP TRIGGER IF EXISTS trg_thongke_tiendien;

CREATE TEMPORARY TABLE selected_customer_ids (
    maKH varchar(15) PRIMARY KEY
);

-- Chọn 3000 khách hàng có dữ liệu chỉ số để các bảng liên quan không bị rỗng.
INSERT INTO selected_customer_ids (maKH)
SELECT DISTINCT c.maKH
FROM qltiendien.chisodien c
JOIN qltiendien.taikhoan t ON t.maKH = c.maKH
WHERE t.quyen IN ('khachhang', 'nguoidung')
ORDER BY c.maKH
LIMIT 3000;

-- Copy tài khoản khách hàng + tất cả admin
INSERT INTO qltiendien_subset_3000.taikhoan
(
    maKH, hovaten, email, sodienthoai, matkhau,
    quyen, trangthai, diachi, ngaytao,
    face_descriptor, face_registered_at
)
SELECT
    t.maKH, t.hovaten, t.email, t.sodienthoai, t.matkhau,
    CASE WHEN t.quyen = 'admin' THEN 'admin' ELSE 'khachhang' END,
    t.trangthai, t.diachi, t.ngaytao,
    t.face_descriptor, t.face_registered_at
FROM qltiendien.taikhoan t
WHERE t.quyen = 'admin'
   OR t.maKH IN (SELECT maKH FROM selected_customer_ids);

-- Copy bảng giá
INSERT INTO qltiendien_subset_3000.giadien
(maGD, bac, sanluong, dongia, ngayapdung, ngaytao)
SELECT maGD, bac, sanluong, dongia, ngayapdung, ngaytao
FROM qltiendien.giadien;

-- Copy chỉ chỉ số của 3000 khách hàng
INSERT INTO qltiendien_subset_3000.chisodien
(maCSD, maKH, chisocu, chisomoi, thang, nam,
 ngaynhap, created_at, updated_at)
SELECT
    c.maCSD, c.maKH, c.chisocu, c.chisomoi,
    c.thang, c.nam, c.ngaynhap, c.created_at, c.updated_at
FROM qltiendien.chisodien c
JOIN selected_customer_ids s ON s.maKH = c.maKH;

-- Copy blockchain chỉ số
INSERT INTO qltiendien_subset_3000.blockchain_chisodien
(id, maCSD, maKH, chisocu, chisomoi, thang, nam,
 created_at, previous_hash, current_hash, signature, signer)
SELECT
    b.id, b.maCSD, b.maKH, b.chisocu, b.chisomoi,
    b.thang, b.nam, b.created_at, b.previous_hash,
    b.current_hash, b.signature, b.signer
FROM qltiendien.blockchain_chisodien b
JOIN qltiendien_subset_3000.chisodien c
  ON c.maCSD = b.maCSD;

-- Copy hóa đơn
INSERT INTO qltiendien_subset_3000.hoadon
(maHD, maKH, maCSD, sodiendatieuthu, tongtien,
 trangthai, hansudung, ngaytao)
SELECT
    h.maHD, h.maKH, h.maCSD, h.sodiendatieuthu,
    h.tongtien, h.trangthai, h.hansudung, h.ngaytao
FROM qltiendien.hoadon h
JOIN qltiendien_subset_3000.chisodien c
  ON c.maCSD = h.maCSD;

-- Copy thanh toán
INSERT INTO qltiendien_subset_3000.thanhtoan
(maTT, maKH, maHD, phuongthuc, sotien, trangthai,
 ngaytao, ngaythanhtoan)
SELECT
    p.maTT, p.maKH, p.maHD, p.phuongthuc, p.sotien,
    p.trangthai, p.ngaytao, p.ngaythanhtoan
FROM qltiendien.thanhtoan p
JOIN qltiendien_subset_3000.hoadon h
  ON h.maHD = p.maHD;

-- Copy thống kê tiền điện
INSERT INTO qltiendien_subset_3000.thongketiendien
(maTK, maKH, maCSD, bacthang, dongia, sanluong, thanhtien)
SELECT
    k.maTK, k.maKH, k.maCSD, k.bacthang,
    k.dongia, k.sanluong, k.thanhtien
FROM qltiendien.thongketiendien k
JOIN qltiendien_subset_3000.chisodien c
  ON c.maCSD = k.maCSD;

SET FOREIGN_KEY_CHECKS = 1;