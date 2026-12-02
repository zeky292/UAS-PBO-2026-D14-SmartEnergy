# Smart Energy Consumption Management (Tema D14)

Proyek Ujian Akhir Semester (UAS) Mata Kuliah **Pemrograman Berorientasi Objek**  
Program Studi Informatika, Fakultas Teknik, Universitas Siliwangi (2026/2027)

## Deskripsi Aplikasi
Aplikasi berbasis Java untuk mencatat penggunaan energi listrik perangkat elektronik, menghitung estimasi tagihan bulanan berdasarkan golongan tarif, mengidentifikasi perangkat paling boros, serta mensimulasikan kebijakan penghematan energi.

## Anggota Kelompok (Kelas XX)
1. **Zaky Khoirullah** 257006111028 - OOA, OOD & GitHub
2. **Moch Rafly Abdillah** 267006111032 - Implementasi Kode OOP & Laporan
3. **Muhammad Nasikha Rahman** 257006111058  - Pengujian & Video Demonstrasi

## Penerapan Konsep PBO
- **Abstraction & Encapsulation:** *Abstract class* `ElectronicDevice` dengan atribut `private` dan validasi input.
- **Inheritance & Polymorphism:** *Subclass* `CoolingDevice` dan `StandardDevice` yang meng-*override* method `calculateDailyKwh()`.
- **Interface:** `SavingPolicy` untuk kontrak logika simulasi penghematan.
- **Collection & Exception Handling:** Penggunaan `ArrayList` serta blok `try-catch` untuk penanganan *error* input pengguna dan penyimpanan file `.txt`.

## Cara Menjalankan Program
1. Buka proyek di **NetBeans IDE**.
2. Jalankan file utama `MainApp.java` (tekan `F6`).
3. Pilih menu `1` sampai `6` pada konsol sesuai kebutuhan.
