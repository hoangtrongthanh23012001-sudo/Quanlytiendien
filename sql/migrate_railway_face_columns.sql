USE `railway`;

ALTER TABLE `taikhoan`
    ADD COLUMN `face_descriptor` text DEFAULT NULL,
    ADD COLUMN `face_registered_at` datetime DEFAULT NULL;