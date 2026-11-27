-- Perubahan database KlinikPro untuk fitur lanjutan.
-- Jalankan sekali di phpMyAdmin: pilih database klinikpro, tab SQL, tempel, lalu klik Kirim.

-- Pembayaran: simpan nama bank / e-wallet yang dipilih (BCA, Mandiri, GoPay, DANA, ...)
ALTER TABLE `pembayaran` ADD COLUMN `penyedia` VARCHAR(30) NULL AFTER `metode`;
