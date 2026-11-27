# Kelompok 8 UAS Praktikum PBO

<p align="center">
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge">
  <img src="https://img.shields.io/badge/Framework-Java%20Swing-blue?style=for-the-badge">
  <img src="https://img.shields.io/badge/Project-Academic-gold?style=for-the-badge">
  <img src="https://img.shields.io/badge/Platform-Desktop%20Application-darkgreen?style=for-the-badge">
</p>

## Judul Project
 **GameRent - Sistem Rental Perangkat Gaming**
 
## Deskripsi Program

**GameRent** merupakan aplikasi sistem penyewaan perangkat gaming berbasis Java yang dikembangkan menggunakan Java Swing sebagai antarmuka pengguna (Graphical User Interface/GUI).

Aplikasi ini menyediakan dua jenis hak akses pengguna, yaitu Admin dan Penyewa.

Admin dapat mengelola data barang, menambahkan, mengedit, dan menghapus barang, menerima atau menolak transaksi penyewaan, serta mengonfirmasi pengembalian barang dan menghitung denda keterlambatan.

Penyewa dapat melihat daftar perangkat gaming yang tersedia, memilih barang yang ingin disewa, menentukan durasi penyewaan, memilih metode pembayaran, serta melihat riwayat transaksi dan invoice penyewaan.

GameRent menyediakan tiga kategori barang dengan skema perhitungan biaya yang berbeda, yaitu Konsol Game, Laptop Gaming, dan Aksesori Gaming.

Program ini dikembangkan untuk memenuhi tugas Ujian Akhir Semester Praktikum Pemrograman Berorientasi Objek (PBO) dengan menerapkan konsep Object-Oriented Programming (OOP) dalam Java.

## Fitur Utama

- Login dengan dua hak akses: Admin dan Penyewa.
- Pengelolaan data barang (Tambah, Edit, dan Hapus).
- Menampilkan daftar barang dan status ketersediaan.
- Menambahkan beberapa barang ke daftar sewa.
- Menentukan durasi penyewaan.
- Memilih metode pembayaran.
- Penerimaan dan penolakan transaksi oleh Admin.
- Pembuatan dan penampilan invoice penyewaan.
- Riwayat transaksi penyewaan.
- Konfirmasi pengembalian barang.
- Perhitungan denda keterlambatan.

## Teknologi dan Konsep OOP

- **Bahasa Pemrograman:** Java
- **GUI:** Java Swing
- **Abstraction:** Menggunakan abstract class `Barang`.
- **Inheritance:** Menggunakan subclass `KonsolGame`, `LaptopGaming`, dan `AksesoriGaming`.
- **Polymorphism:** Perbedaan implementasi perhitungan biaya pada setiap kategori barang.
- **Encapsulation:** Penggunaan atribut private dan getter/setter.
- **Interface:** Menggunakan interface `Disewakan` dan `Pembayaran`.
- **Collection:** Menggunakan `ArrayList`, `HashMap`, dan `LinkedHashMap`.
- **Exception Handling:** Menggunakan `RentalException` dan `BarangTidakTersediaException`.

## Akun dan Role Sistem

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Penyewa | `penyewa` | `penyewa123` |

## Anggota Kelompok

| No. | Nama | NPM |
|:---:|------|-----|
| 1 | Fauzana Izzati | 250810701100091 |
| 2 | Rayhan Fitra | 250810701100102 |
| 3 | Asliddin | 250810701100117 |

---

**Mata Kuliah:** Praktikum Pemrograman Berorientasi Objek  
**Program Studi:** Informatika  
**Universitas:** Universitas Syiah Kuala
