-- Perubahan database KlinikPro untuk fitur lanjutan.
-- Jalankan sekali di phpMyAdmin: pilih database klinikpro, tab SQL, tempel, lalu klik Kirim.

-- Pembayaran: simpan nama bank / e-wallet yang dipilih (BCA, Mandiri, GoPay, DANA, ...)
ALTER TABLE `pembayaran` ADD COLUMN `penyedia` VARCHAR(30) NULL AFTER `metode`;

-- Akun admin klinik: password "admin123" diubah ke bentuk BCrypt agar bisa login di aplikasi
UPDATE `pengguna` SET `password` = '$2a$10$dnRKH3UHxWQ79lsbtQOIze1qG9k4CFGSBs4grkd54/LXDPfuMgKEO'
WHERE `email` = 'admin@klinik.com';

-- Artikel kesehatan: lihat file database/artikel.sql (membuat tabel artikel + 6 artikel awal)
