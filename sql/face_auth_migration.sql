-- Run once after selecting the same database used by the application.
ALTER TABLE taikhoan
  ADD COLUMN face_descriptor TEXT NULL,
  ADD COLUMN face_registered_at DATETIME NULL;