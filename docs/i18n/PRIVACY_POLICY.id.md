# Kebijakan Privasi ShotDial

**Tanggal Efektif:** Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**Telepon:** +447821354276

## 1. Penyimpanan Lokal & Berorientasi Offline
ShotDial dibangun dengan arsitektur offline-first. Brankas biji kopi, catatan ekstraksi, perhitungan TDS/EY, kalibrasi burr grinder, dan preferensi Anda disimpan secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Fitur inti tidak memerlukan akun atau koneksi internet.

## 2. Sinkronisasi Cloud Opsional & Autentikasi Google
Jika Anda secara eksplisit memilih untuk masuk dengan Google di Pengaturan Studio (`OPTIONAL CLOUD VAULT SYNC`), ShotDial mengautentikasi menggunakan Google Credential Manager dan platform identitas Firebase terisolasi (`shot-dial-8qdbo`). Hanya profil biji, kalibrasi gilingan, dan log shot Anda yang disinkronkan ke dokumen pengguna pribadi Anda di Cloud Firestore (`shot-dial`). Anda dapat keluar kapan saja dan terus menggunakan ShotDial 100% secara lokal.

## 3. Pemindai Label Kantong Kopi AI
Saat Anda mengetuk **Pindai Foto Kemasan** pada buka kunci Pro, gambar yang dipilih dikirimkan secara aman ke Firebase AI Logic (Gemini 2.5 Flash) semata-mata untuk mengekstrak roaster, asal, proses, tanggal sangrai, dan catatan rasa. Tidak ada akses kamera latar belakang atau pengumpulan berkelanjutan yang terjadi.

## 4. Pembayaran & Google Play Billing
Langganan dan pembukaan kunci Pro seumur hidup diproses secara eksklusif oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 5. Ekspor & Kontrol Pengguna
Anda dapat mengekspor catatan shot dan brankas biji Anda kapan saja sebagai CSV, cadangan JSON, kartu resep Markdown, atau lembar SOP PDF, atau menghapus item satu per satu di dalam aplikasi.

## 6. Kontak
Untuk pertanyaan privasi atau permintaan penghapusan data, hubungi **maanindersinghsidhu@gmail.com**.