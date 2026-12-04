# SisaRasa — Surplus Food Rescue & Zero-Waste Marketplace

Aplikasi Android **SisaRasa** (*Surabaya–Sidoarjo Surplus Food Rescue*) untuk tugas akhir mata kuliah **Native Mobile Programming (1604C052)** Gasal 2026/2027.

## Struktur Folder
- `SisaRasa/` — Proyek Android Studio (Kotlin + XML Views + ViewBinding + `Serializable` + Volley + Gson + Picasso + Material Design 3)
- `sisarasa_api/` — Backend REST API PHP Native (9 endpoint + `config.php`)
- `sisarasa_db.sql` — Skema database MySQL + data dummy 11 mitra Surabaya–Sidoarjo & 18 Rescue Bag
- `SisaRasa.apk` — File APK hasil build (`targetSdk = 34`) siap install
- `setup_xampp.ps1` — Script otomatis deploy `sisarasa_api` & import `sisarasa_db.sql` ke XAMPP
- `PANDUAN_DEMO_DAN_PITCHING_LOMBA.md` — Panduan setup, pembagian tugas tim, skrip video demo, & Q&A lomba

## Cara Setup untuk Anggota Tim
1. Jalankan **Apache** & **MySQL** di **XAMPP Control Panel**.
2. Jalankan `.\setup_xampp.ps1` di PowerShell (atau copy folder `sisarasa_api/` ke `C:\xampp\htdocs\sisarasa_api` dan import `sisarasa_db.sql` via `http://localhost/phpmyadmin`).
3. Buka folder `SisaRasa/` di **Android Studio**, tunggu Gradle sync selesai, lalu klik **Run** di Emulator atau HP Android.
4. Di halaman Login, gunakan tombol **Demo Pembeli (Budi)** (`budi@ubaya.ac.id` / `123456`) atau **Demo Mitra Toko** (`mitra@tenggilisbakery.id` / `123456`).

## Deklarasi Penggunaan AI (Ketentuan Akademik)
Sesuai aturan penggunaan kecerdasan buatan pada panduan proyek NMP 1604C052, tim menggunakan AI generatif sebagai asisten pengembangan dengan batasan materi perkuliahan Week 1–14:
- **Tools AI yang digunakan:** Gemini / ChatGPT / Antigravity Assistant.
- **Bagian yang dibantu:**
  - Brainstorming struktur fitur *Surplus Food Rescue* dan penyusunan skema data dummy Surabaya–Sidoarjo (`sisarasa_db.sql`).
  - Merapikan layout XML berbasis Material Design 3 dan mode gelap (`res/layout/*.xml`, `res/values-night/colors.xml`), termasuk perbaikan clipping `CardView` dan preview foto paket.
  - Audit kesesuaian kode Kotlin & XML dengan materi Week 1–14 (penyesuaian `Serializable`, `FormatUtils`, `OnBackPressedCallback` pada drawer, serta pengecekan respons JSON Volley dan debugging build APK).
