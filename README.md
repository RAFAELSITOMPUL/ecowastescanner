# 🌿 EcoWaste Scanner

EcoWaste Scanner adalah aplikasi Android inovatif yang dirancang untuk membantu pengelolaan sampah melalui pemindaian QR Code. Aplikasi ini bertujuan untuk mendorong kesadaran lingkungan dengan sistem poin, pelacakan lokasi pembuangan, dan laporan statistik yang mendalam.

## 🚀 Fitur Utama (Level Pro 🔥)

Aplikasi ini telah dilengkapi dengan berbagai fitur canggih untuk mendukung keperluan tugas akhir atau skripsi:

1.  **🔍 Smart QR Scanner**: Memindai produk sampah dan secara otomatis mengkategorikannya (Plastik, Organik, Kertas, dll).
2.  **📍 Auto History & Geolocation**: Setiap aktivitas scan akan mencatat lokasi GPS dan waktu secara otomatis ke dalam riwayat.
3.  **📊 Statistik & Visualisasi**: Menampilkan grafik distribusi sampah menggunakan *PieChart* interaktif.
4.  **📄 Export Laporan PDF**: Fitur pro untuk mengekspor statistik sampah (total berat, kategori terbanyak, dan grafik) ke dalam dokumen PDF resmi.
5.  **🏆 Sistem Poin & Reward**: Gamifikasi berupa poin (+10 per scan) dan Badge **"Eco Hero"** jika mencapai 100 poin untuk meningkatkan keterlibatan pengguna.
6.  **🔔 Notifikasi Pengingat**: Alarm otomatis setiap jam 19:00 malam untuk mengingatkan pengguna memilah sampah.
7.  **🔐 Validasi & Keamanan**: 
    *   Hashing Password menggunakan algoritma **SHA-256**.
    *   Validasi format email menggunakan Regex.
    *   Dialog konfirmasi sebelum menghapus data.
    *   Pesan error *real-time* berwarna merah pada halaman Login & Register.

## 🛠 Tech Stack

*   **Language**: Java
*   **Database**: SQLite (Local Database)
*   **UI Framework**: Material Design Components
*   **Libraries**:
    *   `MPAndroidChart`: Untuk visualisasi data grafik.
    *   `iText7`: Untuk pembuatan dokumen PDF.
    *   `ZXing Android Embedded`: Untuk pemindaian QR Code.
    *   `Google Play Services Maps & Location`: Untuk fitur peta dan koordinat.

## 📂 Struktur Proyek

*   `activities/`: Menangani alur utama aplikasi (Login, Register, Main).
*   `fragments/`: Modul fitur (Dashboard, Scan, History, Statistics, Profile).
*   `database/`: Dao dan SQLite Open Helper untuk manajemen data.
*   `model/`: Objek data (User, Waste, History).
*   `utils/`: Helper untuk keamanan, sesi, dan notifikasi.

## 📝 Instalasi

1. Clone repositori ini.
2. Buka di **Android Studio**.
3. Pastikan Gradle Sync berhasil.
4. Jalankan pada Emulator atau Perangkat Android fisik (Min SDK 24).

---
**EcoWaste Scanner** - *Pilah Sampahmu, Selamatkan Bumimu!* 🌱