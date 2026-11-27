-- =============================================================================
-- SisaRasa Database Schema & Realistic Surabaya-Sidoarjo Seed Data
-- Course: Native Mobile Programming (1604C052) - Gasal 2026/2027
-- =============================================================================

DROP DATABASE IF EXISTS sisarasa_db;
CREATE DATABASE sisarasa_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sisarasa_db;

-- 1. Tabel Users (Customer & Mitra Merchant)
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(25) NOT NULL,
    role ENUM('customer', 'merchant') NOT NULL DEFAULT 'customer',
    merchant_id INT NULL,
    saved_meals_count INT NOT NULL DEFAULT 0,
    saved_food_kg DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    saved_plastic_count INT NOT NULL DEFAULT 0,
    saved_money_idr INT NOT NULL DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Tabel Merchants (Mitra Kuliner Surabaya & Sidoarjo)
CREATE TABLE merchants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    category ENUM('Bakery & Pastry', 'Hotel Buffet', 'Rice Bowl & Resto', 'Katering & Prasmanan', 'Coffee & Snacks') NOT NULL,
    city ENUM('Surabaya Timur', 'Surabaya Pusat', 'Surabaya Selatan', 'Surabaya Barat', 'Sidoarjo') NOT NULL,
    district VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    phone_store VARCHAR(30) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    is_halal TINYINT(1) NOT NULL DEFAULT 1,
    allows_byoc TINYINT(1) NOT NULL DEFAULT 1,
    byoc_discount_idr INT NOT NULL DEFAULT 2000,
    closing_time VARCHAR(10) NOT NULL,
    rating DECIMAL(3,1) NOT NULL DEFAULT 4.8,
    story TEXT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Tabel Rescue Bags (Relasi 1-to-Many dengan Merchants -> Nested JSON Week 11)
CREATE TABLE rescue_bags (
    id INT AUTO_INCREMENT PRIMARY KEY,
    merchant_id INT NOT NULL,
    bag_name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    original_value_idr INT NOT NULL,
    rescue_price_idr INT NOT NULL,
    weight_kg DECIMAL(4,2) NOT NULL DEFAULT 0.60,
    quota_available INT NOT NULL DEFAULT 3,
    production_time VARCHAR(60) NOT NULL,
    consume_before VARCHAR(60) NOT NULL,
    pickup_window VARCHAR(50) NOT NULL,
    allergens VARCHAR(150) NOT NULL,
    hygiene_verified TINYINT(1) NOT NULL DEFAULT 1,
    bag_image_url VARCHAR(500) NOT NULL,
    CONSTRAINT fk_bag_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Tabel Reservations (Tiket Klaim & Penghematan)
CREATE TABLE reservations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pickup_code VARCHAR(16) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    merchant_id INT NOT NULL,
    bag_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    payment_method ENUM('QRIS_PREPAY', 'CASH_AT_STORE') NOT NULL,
    pickup_eta VARCHAR(40) NOT NULL,
    use_own_container TINYINT(1) NOT NULL DEFAULT 0,
    allergy_note VARCHAR(255) NOT NULL DEFAULT '-',
    total_paid_idr INT NOT NULL,
    money_saved_idr INT NOT NULL,
    food_saved_kg DECIMAL(6,2) NOT NULL,
    status ENUM('RESERVED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'RESERVED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_res_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_merchant FOREIGN KEY (merchant_id) REFERENCES merchants(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_bag FOREIGN KEY (bag_id) REFERENCES rescue_bags(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================================
-- SEED DATA: 11 Mitra Kuliner Surabaya & Sidoarjo
-- =============================================================================
INSERT INTO merchants (id, name, category, city, district, address, latitude, longitude, phone_store, image_url, is_halal, allows_byoc, byoc_discount_idr, closing_time, rating, story) VALUES
(1, 'Maison Tenggilis Artisan Bakery', 'Bakery & Pastry', 'Surabaya Timur', 'Tenggilis Mejoyo', 'Jl. Raya Tenggilis Mejoyo No. 48, Surabaya (200m dari UBAYA)', -7.3204, 112.7681, '081234567801', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800&auto=format&fit=crop', 1, 1, 2000, '21:30', 4.9, 'Kami memanggang roti artisan dan croissant segar setiap pagi dan sore tanpa bahan pengawet. Produk yang tidak habis terjual hingga sore hari kami kemas higienis ke dalam Surprise Rescue Bag agar tetap dinikmati mahasiswa dan warga Tenggilis dengan harga terjangkau.'),
(2, 'Rungkut Green Bowl Kitchen', 'Rice Bowl & Resto', 'Surabaya Timur', 'Rungkut', 'Jl. Rungkut Madya No. 112, Surabaya', -7.3265, 112.7852, '081234567802', 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800&auto=format&fit=crop', 1, 1, 2500, '21:00', 4.8, 'Dapur rice bowl sehat dengan bahan lauk segar harian. Setiap malam kami menyisihkan porsi lauk matang yang belum pernah tersentuh pelanggan untuk diselamatkan sebelum jam tutup.'),
(3, 'Hotel Cendana Grand Buffet', 'Hotel Buffet', 'Surabaya Pusat', 'Tegalsari', 'Jl. Cendana Raya No. 12, Surabaya', -7.2858, 112.7395, '081234567803', 'https://images.unsplash.com/photo-1555244162-803834f70033?w=800&auto=format&fit=crop', 1, 1, 3000, '22:00', 4.9, 'Program Zero-Waste Hotel Surabaya: hidangan buffet berlebih yang masih tersimpan aman di kitchen chafing dish dikemas ulang dengan standar keamanan pangan hotel bintang empat.'),
(4, 'Gubeng Kopi & Croissant Bar', 'Coffee & Snacks', 'Surabaya Pusat', 'Gubeng', 'Jl. Sumatra No. 31, Gubeng, Surabaya', -7.2698, 112.7488, '081234567804', 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=800&auto=format&fit=crop', 1, 1, 2000, '22:00', 4.7, 'Kafe favorit mahasiswa dan pekerja kreatif area Gubeng. Setiap malam pastry display dan cold-brew botol harian yang masih segar kami tawarkan dengan diskon hingga 60%.'),
(5, 'Dapur Prasmanan Bu Hartini', 'Katering & Prasmanan', 'Surabaya Selatan', 'Jemursari', 'Jl. Raya Jemursari No. 94, Wonocolo, Surabaya', -7.3239, 112.7420, '081234567805', 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800&auto=format&fit=crop', 1, 1, 2000, '20:30', 4.8, 'Katering korporat dan acara kampus di Surabaya Selatan. Kelebihan porsi prasmanan higienis dari dapur produksi kami buka untuk masyarakat agar tidak ada makanan bergizi yang terbuang.'),
(6, 'MERR Bakehouse & Brioche', 'Bakery & Pastry', 'Surabaya Timur', 'Mulyorejo', 'Jl. Dr. Ir. H. Soekarno (MERR) No. 188, Surabaya', -7.2791, 112.7811, '081234567806', 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=800&auto=format&fit=crop', 1, 1, 2000, '21:00', 4.8, 'Spesialis brioche, cinnamon roll, dan roti tawar gandum tanpa pengawet. Setiap pukul 19.00 kami membuka Rescue Bag supaya rak toko kosong bersih setiap malam.'),
(7, 'Basra Bento & Teriyaki Express', 'Rice Bowl & Resto', 'Surabaya Pusat', 'Genteng', 'Jl. Basuki Rahmat No. 55, Surabaya', -7.2662, 112.7418, '081234567807', 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800&auto=format&fit=crop', 1, 0, 0, '21:30', 4.6, 'Resto bento cepat saji untuk pekerja kantoran Pusat Kota. Kelebihan paket bento ayam dan beef teriyaki siap ambil mulai pukul 20.00 WIB.'),
(8, 'Citraland Artisan Patisserie', 'Bakery & Pastry', 'Surabaya Barat', 'Lakarsantri', 'G-Walk Taman Gapura Blok J-12, Citraland, Surabaya', -7.2896, 112.6531, '081234567808', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800&auto=format&fit=crop', 0, 1, 2500, '21:30', 4.9, 'Patisserie modern bergaya Eropa dengan bahan premium butter dan cokelat Belgia. Membantu mengurangi food waste kue tart slice & danish setiap akhir hari.'),
(9, 'Waru Nusantara Bento & Catering', 'Katering & Prasmanan', 'Sidoarjo', 'Waru', 'Jl. Brigjen Katamso No. 27, Waru, Sidoarjo', -7.3562, 112.7294, '081234567809', 'https://images.unsplash.com/photo-1512058564366-18510be2db19?w=800&auto=format&fit=crop', 1, 1, 2000, '20:30', 4.7, 'Menyediakan nasi kotak dan paket lauk rumahan untuk pabrik serta perkantoran area Waru. Sisa kuota produksi harian selalu dikemas rapi per sore.'),
(10, 'Sidoarjo Heritage Hotel Kitchen', 'Hotel Buffet', 'Sidoarjo', 'Sidoarjo Kota', 'Jl. Pahlawan No. 1, Sidoarjo', -7.4478, 112.7183, '081234567810', 'https://images.unsplash.com/photo-1544025162-d76694265947?w=800&auto=format&fit=crop', 1, 1, 3000, '22:00', 4.8, 'Komitmen hotel ramah lingkungan di Sidoarjo untuk menyalurkan hidangan dinner buffet yang belum tersaji ke tamu dengan potongan harga 60%.'),
(11, 'Darmo Vegan & Salad Bar', 'Coffee & Snacks', 'Surabaya Selatan', 'Wonokromo', 'Jl. Diponegoro No. 102, Surabaya', -7.2912, 112.7347, '081234567811', 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800&auto=format&fit=crop', 1, 1, 2500, '21:00', 4.9, 'Salad bowl organik, cold-pressed juice, dan overnight oats segar. Bawa tumbler/kotak makan sendiri untuk penghematan ekstra sekaligus nol sampah plastik!');

-- =============================================================================
-- SEED DATA: 18 Rescue Bags (Relasi 1-to-Many untuk Nested JSON Week 11)
-- =============================================================================
INSERT INTO rescue_bags (id, merchant_id, bag_name, description, original_value_idr, rescue_price_idr, weight_kg, quota_available, production_time, consume_before, pickup_window, allergens, hygiene_verified, bag_image_url) VALUES
(1, 1, 'Paket Roti & Croissant Malam', 'Berisi 3-4 item acak pilihan baker: Butter Croissant, Pain au Chocolat, atau Cheese Bun. Dijamin fresh batch sore.', 52000, 18000, 0.55, 5, 'Dipanggang 15:00 WIB', 'Besok 10:00 WIB', '19:30 - 21:20 WIB', 'Gluten, Susu, Telur', 1, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=600&auto=format&fit=crop'),
(2, 1, 'Surprise Sweet Pastry Box', 'Gabungan 2 Danish Fruit & 2 Cinnamon Roll hangat sisa etalase sore. Cocok untuk sarapan anak kos besok pagi.', 60000, 22000, 0.65, 3, 'Dipanggang 14:30 WIB', 'Besok 09:00 WIB', '20:00 - 21:20 WIB', 'Gluten, Susu, Kacang Almond', 1, 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600&auto=format&fit=crop'),
(3, 2, 'Chicken Teriyaki Surplus Bowl', '2 Porsi Rice Bowl Chicken Teriyaki + Salad Mayo segar yang disiapkan pada batch makan malam dapur.', 56000, 24000, 0.70, 4, 'Dimasak 17:30 WIB', 'Hari ini 23:30 WIB', '19:45 - 20:50 WIB', 'Kedelai, Wijen, Telur', 1, 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600&auto=format&fit=crop'),
(4, 2, 'Healthy Veggie & Dori Box', 'Paket 1 Dori Sambal Matah + 1 Crispy Tofu Bowl. Higienis langsung dari kitchen warmer.', 50000, 20000, 0.65, 0, 'Dimasak 17:00 WIB', 'Hari ini 23:00 WIB', '19:30 - 20:50 WIB', 'Ikan, Kedelai', 1, 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop'),
(5, 3, 'Grand Buffet Savory Rescue Box', 'Kotak besar 800gr aneka menu utama buffet hotel (Beef Blackpepper, Nasi Butter, & Tumis Sayur) dari dapur bersih.', 145000, 52000, 0.85, 3, 'Dimasak 18:00 WIB', 'Hari ini 23:59 WIB', '21:00 - 21:50 WIB', 'Susu, Gluten, Kecap', 1, 'https://images.unsplash.com/photo-1555244162-803834f70033?w=600&auto=format&fit=crop'),
(6, 3, 'Hotel Dessert & Cake Platter', '4 potong cake & pudding premium sisa jamuan makan malam hotel. Disimpan di chiller 4 derajat C.', 110000, 40000, 0.60, 2, 'Disajikan 16:00 WIB', 'Besok 12:00 WIB', '21:00 - 21:50 WIB', 'Susu, Telur, Gluten', 1, 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=600&auto=format&fit=crop'),
(7, 4, 'Coffee & Pastry Closing Bundle', '2 Botol Es Kopi Susu Gula Aren + 2 Butter Croissant/Muffin yang tidak habis terjual hari ini.', 72000, 28000, 0.75, 4, 'Dibuat 15:00 WIB', 'Besok 08:00 WIB', '20:30 - 21:50 WIB', 'Kafein, Susu, Gluten', 1, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=600&auto=format&fit=crop'),
(8, 4, 'Artisan Sandwich & Bagel Bag', '2 Smoked Beef Bagel / Tuna Mayo Sandwich dalam kemasan kedap udara dari lemari pendingin.', 64000, 25000, 0.50, 2, 'Dibuat 13:00 WIB', 'Besok 07:00 WIB', '20:00 - 21:45 WIB', 'Gluten, Ikan, Susu', 1, 'https://images.unsplash.com/photo-1528735602780-2552fd46c7af?w=600&auto=format&fit=crop'),
(9, 5, 'Paket Lauk Prasmanan Keluarga', '3 porsi lauk lengkap (Ayam Goreng Kremes, Oseng Tempe, Sayur Sop/Asem) berlebih dari pesanan katering sore.', 65000, 26000, 0.90, 5, 'Dimasak 16:00 WIB', 'Hari ini 23:00 WIB', '19:00 - 20:20 WIB', 'Kacang Tanah, Kedelai', 1, 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&auto=format&fit=crop'),
(10, 5, 'Snack Box Kue Basah Tradisional', 'Isi 6 kue basah pilihan (Lemper, Risoles Mayo, Pastel, Kue Lumpur) sisa acara seminar.', 42000, 15000, 0.50, 4, 'Dibuat 13:30 WIB', 'Hari ini 22:30 WIB', '18:30 - 20:20 WIB', 'Gluten, Telur, Santan', 1, 'https://images.unsplash.com/photo-1551024601-bec78aea704b?w=600&auto=format&fit=crop'),
(11, 6, 'MERR Brioche & Toast Rescue', '1 Loaf Roti Tawar Gandum Utuh + 2 Cinnamon Roll hangat tanpa pengawet.', 58000, 21000, 0.70, 3, 'Dipanggang 15:00 WIB', 'Besok 12:00 WIB', '19:30 - 20:50 WIB', 'Gluten, Susu, Telur', 1, 'https://images.unsplash.com/photo-1586444248902-2f64eddc13df?w=600&auto=format&fit=crop'),
(12, 7, 'Double Bento Katsu & Salad', '2 Box Chicken Katsu Curry + Coleslaw yang belum sempat terjual sebelum tutup mall/area Basra.', 76000, 30000, 0.80, 3, 'Dimasak 18:00 WIB', 'Hari ini 23:30 WIB', '20:15 - 21:20 WIB', 'Gluten, Telur, Kedelai', 1, 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=600&auto=format&fit=crop'),
(13, 8, 'Artisan Entremet & Slice Cake', '2 Slice Cake Premium (Tiramisu / Mille Crepes / Opera) yang harus habis hari ini demi standar kesegaran.', 96000, 38000, 0.45, 2, 'Dibuat 10:00 WIB', 'Besok 10:00 WIB', '20:00 - 21:20 WIB', 'Susu, Telur, Rum Essence (Non-Halal)', 1, 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=600&auto=format&fit=crop'),
(14, 8, 'G-Walk Butter Croissant 4-Pack', '4 pcs Croissant & Kouign-Amann siap panggang ulang di rumah dengan air-fryer.', 88000, 32000, 0.55, 3, 'Dipanggang 14:00 WIB', 'Besok 11:00 WIB', '20:00 - 21:20 WIB', 'Gluten, Susu', 1, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=600&auto=format&fit=crop'),
(15, 9, 'Nasi Kotak Nusantara Surplus', '2 Nasi Kotak lengkap (Rendang/Empal, Telur Balado, Sambal & Lalapan) sisa produksi katering pabrik.', 60000, 22000, 0.85, 6, 'Dimasak 16:30 WIB', 'Hari ini 22:30 WIB', '19:00 - 20:20 WIB', 'Cabai, Kacang, Santan', 1, 'https://images.unsplash.com/photo-1512058564366-18510be2db19?w=600&auto=format&fit=crop'),
(16, 10, 'Sidoarjo Dinner Buffet Box', 'Paket 750gr menu Nusantara & Western dari dinner buffet hotel sebelum penutupan layanan.', 130000, 48000, 0.75, 3, 'Dimasak 18:00 WIB', 'Hari ini 23:59 WIB', '21:00 - 21:50 WIB', 'Susu, Udang, Gluten', 1, 'https://images.unsplash.com/photo-1544025162-d76694265947?w=600&auto=format&fit=crop'),
(17, 11, 'Fresh Salad & Cold-Pressed Duo', '1 Caesar/Quinoa Salad Bowl + 1 Botol Green Detox Cold-Pressed Juice.', 68000, 25000, 0.65, 4, 'Disiapkan 15:00 WIB', 'Besok 09:00 WIB', '19:30 - 20:50 WIB', 'Kacang Mete, Wijen', 1, 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600&auto=format&fit=crop'),
(18, 11, 'Overnight Oats & Chia Parfait', '2 Jar Overnight Oats Berry & Granola siap santap besok pagi.', 54000, 20000, 0.50, 3, 'Dibuat 16:00 WIB', 'Besok 12:00 WIB', '19:30 - 20:50 WIB', 'Oat, Susu Almond', 1, 'https://images.unsplash.com/photo-1490645935967-10de6ba17061?w=600&auto=format&fit=crop');

-- =============================================================================
-- SEED DATA: Akun Demo Customer & Mitra Toko (Password semua: 123456)
-- =============================================================================
INSERT INTO users (id, name, email, password, phone, role, merchant_id, saved_meals_count, saved_food_kg, saved_plastic_count, saved_money_idr) VALUES
(1, 'Iori (Mahasiswa UBAYA)', 'iori@ubaya.ac.id', '123456', '081234567890', 'customer', NULL, 3, 2.10, 2, 108000),
(2, 'Mai', 'mai@gmail.com', '123456', '081298765432', 'customer', NULL, 0, 0.00, 0, 0),
(3, 'Terry (Maison Tenggilis Bakery)', 'terry@tenggilisbakery.id', '123456', '081234567801', 'merchant', 1, 0, 0.00, 0, 0),
(4, 'Kyo (Mahasiswa UNAIR)', 'kyo@unair.ac.id', '123456', '081355442211', 'customer', NULL, 2, 1.30, 1, 68000);

-- =============================================================================
-- SEED DATA: Riwayat & Tiket Aktif untuk Mahasiswa (agar langsung bisa didemokan)
-- =============================================================================
INSERT INTO reservations (pickup_code, user_id, merchant_id, bag_id, quantity, payment_method, pickup_eta, use_own_container, allergy_note, total_paid_idr, money_saved_idr, food_saved_kg, status) VALUES
('SR-5501', 1, 1, 2, 1, 'QRIS_PREPAY', '20:15 WIB', 1, 'Tanpa topping kacang jika ada', 20000, 40000, 0.65, 'COMPLETED'),
('SR-6104', 1, 5, 9, 2, 'QRIS_PREPAY', '19:30 WIB', 1, 'Sambal dipisah', 48000, 82000, 1.80, 'COMPLETED'),
('SR-7721', 1, 1, 1, 1, 'QRIS_PREPAY', '20:30 WIB', 1, 'Bawa kotak makan sendiri warna hijau', 16000, 36000, 0.55, 'RESERVED'),
('SR-8412', 4, 1, 2, 1, 'CASH_AT_STORE', '20:45 WIB', 1, 'Bawa kotak makan sendiri (UNAIR)', 20000, 40000, 0.65, 'RESERVED');
