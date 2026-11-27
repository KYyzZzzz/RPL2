-- Tabel artikel kesehatan KlinikPro beserta 6 artikel awal.
-- Jalankan sekali di phpMyAdmin: pilih database klinikpro, tab SQL, tempel, lalu klik Kirim.

CREATE TABLE `artikel` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `judul` varchar(150) NOT NULL,
  `kategori` varchar(50) NOT NULL,
  `ringkasan` varchar(255) DEFAULT NULL,
  `isi` text NOT NULL,
  `dokter_id` int(11) DEFAULT NULL,
  `menit_baca` int(11) NOT NULL DEFAULT 3,
  `tanggal` date NOT NULL,
  `unggulan` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `dokter_id` (`dokter_id`),
  CONSTRAINT `artikel_ibfk_1` FOREIGN KEY (`dokter_id`) REFERENCES `dokter` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `artikel` (`judul`, `kategori`, `ringkasan`, `isi`, `dokter_id`, `menit_baca`, `tanggal`, `unggulan`) VALUES
('Menjaga daya tahan tubuh di musim hujan', 'Pola Hidup',
 'Langkah sederhana yang bisa dilakukan sekeluarga agar tidak mudah terserang flu dan demam.',
 'Musim hujan sering diikuti naiknya kasus flu, batuk, dan demam. Udara yang lembap dan perubahan suhu membuat tubuh lebih mudah lelah, sementara virus lebih mudah menyebar di ruangan tertutup.\n\nAda beberapa kebiasaan sederhana yang membantu menjaga daya tahan tubuh: tidur cukup 7 sampai 8 jam setiap malam, makan sayur dan buah setiap hari, minum air putih yang cukup, serta tetap bergerak aktif minimal 30 menit sehari walaupun di dalam rumah.\n\nCuci tangan dengan sabun sebelum makan dan setelah bepergian, dan segera ganti pakaian yang basah karena hujan. Jika demam tinggi tidak turun lebih dari tiga hari, atau disertai sesak napas, segera periksakan diri ke dokter.',
 1, 4, '2026-11-20', 1),
('Kapan demam pada anak perlu dibawa ke dokter?', 'Kesehatan Anak',
 'Kenali tanda bahaya demam pada anak agar orang tua tahu kapan harus segera ke dokter.',
 'Demam adalah cara tubuh melawan infeksi dan pada sebagian besar anak akan membaik dalam beberapa hari. Yang terpenting adalah memperhatikan kondisi anak secara keseluruhan, bukan hanya angka pada termometer.\n\nBawa anak ke dokter bila usianya di bawah 3 bulan dan suhunya 38 derajat Celsius atau lebih, demam berlangsung lebih dari tiga hari, anak tampak sangat lemas atau sulit dibangunkan, tidak mau minum, jarang buang air kecil, muncul kejang, ruam yang tidak memudar saat ditekan, atau sesak napas.\n\nDi rumah, berikan anak minum yang cukup, kenakan pakaian tipis, dan biarkan anak beristirahat. Gunakan obat penurun panas sesuai dosis pada kemasan atau anjuran dokter, dan jangan memberikan obat orang dewasa kepada anak.',
 2, 5, '2026-11-18', 0),
('Cara mudah memantau tekanan darah di rumah', 'Lansia',
 'Tips mengukur tekanan darah sendiri dengan benar agar hasilnya bisa dipercaya.',
 'Tekanan darah tinggi sering tidak menimbulkan gejala, sehingga pemeriksaan rutin sangat penting, terutama bagi lansia. Mengukur sendiri di rumah membantu dokter melihat perubahan dari hari ke hari.\n\nUkur tekanan darah di waktu yang sama setiap hari, misalnya pagi sebelum minum obat. Duduk tenang selama 5 menit, punggung bersandar, kaki menapak di lantai, dan lengan diletakkan setinggi jantung. Hindari kopi, rokok, dan olahraga 30 menit sebelum pengukuran.\n\nCatat hasilnya beserta tanggal dan jam, lalu bawa catatan tersebut saat kontrol ke dokter. Jika hasil berulang kali di atas 140/90 mmHg, atau Anda merasakan sakit kepala hebat dan nyeri dada, segera hubungi dokter.',
 3, 6, '2026-11-15', 0),
('Mengapa antibiotik harus diminum sampai habis', 'Obat',
 'Antibiotik yang dihentikan terlalu cepat bisa membuat infeksi kambuh dan bakteri menjadi kebal.',
 'Antibiotik bekerja membunuh bakteri penyebab infeksi. Gejala biasanya membaik setelah beberapa hari, tetapi saat itu belum semua bakteri mati.\n\nJika antibiotik dihentikan sebelum waktunya, bakteri yang tersisa dapat berkembang lagi dan sebagian menjadi kebal terhadap obat tersebut. Akibatnya infeksi bisa kambuh dan lebih sulit diobati.\n\nMinumlah antibiotik sesuai resep dan aturan pakai dari dokter, pada jam yang sama setiap hari. Jangan membeli antibiotik tanpa resep, jangan berbagi antibiotik dengan orang lain, dan ingat bahwa antibiotik tidak bekerja untuk flu yang disebabkan virus.',
 1, 3, '2026-11-12', 0),
('Sarapan sehat untuk anak sekolah', 'Kesehatan Anak',
 'Sarapan bergizi membantu anak lebih fokus dan berenergi selama belajar.',
 'Sarapan memberi energi setelah tubuh berpuasa semalaman. Anak yang sarapan cenderung lebih mudah berkonsentrasi dan tidak cepat lapar di sekolah.\n\nSarapan yang baik berisi karbohidrat seperti nasi, roti gandum, atau ubi, ditambah protein seperti telur, tempe, tahu, atau susu, serta buah. Tidak perlu porsi besar, yang penting gizinya seimbang.\n\nBatasi minuman manis dan makanan tinggi gula di pagi hari. Jika anak sulit makan pagi, biasakan bangun lebih awal dan siapkan menu sederhana yang disukai anak.',
 2, 4, '2026-11-08', 0),
('Mengenal gejala maag dan cara mencegahnya', 'Pola Hidup',
 'Nyeri ulu hati, perut kembung, dan mual bisa jadi tanda maag. Begini cara mencegahnya.',
 'Maag atau dispepsia ditandai dengan nyeri atau perih di ulu hati, perut terasa penuh dan kembung, sering bersendawa, serta mual. Keluhan ini sering muncul karena pola makan yang tidak teratur.\n\nUntuk mencegahnya, makanlah tepat waktu dengan porsi kecil tetapi sering, kurangi makanan pedas, asam, dan berlemak, batasi kopi dan minuman bersoda, serta jangan langsung berbaring setelah makan. Kelola stres dan tidur yang cukup juga membantu.\n\nSegera periksakan diri ke dokter jika keluhan tidak membaik dengan obat maag biasa, disertai muntah darah, BAB berwarna hitam, berat badan turun tanpa sebab, atau sulit menelan.',
 3, 5, '2026-11-05', 0);
