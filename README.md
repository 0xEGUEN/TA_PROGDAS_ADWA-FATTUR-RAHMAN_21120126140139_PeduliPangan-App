# PeduliPangan — Sistem Evaluasi Pemborosan Makanan Kantin

> **Judul Tugas Akhir:**  
> *"Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi"*

**PeduliPangan** adalah aplikasi desktop berbasis **Java Swing** dan **SQLite** yang dirancang untuk membantu petugas serta pengelola kantin kampus dalam mencatat, memantau, dan mengevaluasi pemborosan makanan (*food waste*) berdasarkan jenis makanan, kategori, berat sisa makanan (dalam satuan **gram**), serta penyebab makanan tidak habis dikonsumsi.

---

## Daftar Isi
1. [Tujuan Aplikasi](#1-tujuan-aplikasi)
2. [Teknologi yang Digunakan](#2-teknologi-yang-digunakan)
3. [Fitur Utama](#3-fitur-utama)
4. [Penerapan Materi Pemrograman & OOP](#4-penerapan-materi-pemrograman--oop)
5. [Arsitektur & Diagram Sistem](#5-arsitektur--diagram-sistem)
6. [Struktur Direktori Proyek](#6-struktur-direktori-proyek)
7. [Cara Menjalankan Aplikasi](#7-cara-menjalankan-aplikasi)
8. [Akun Login Bawaan](#8-akun-login-bawaan)
9. [Pengujian Sistem (Tahap 4)](#9-pengujian-sistem-tahap-4)

---

## 1. Tujuan Aplikasi
- Mempermudah pencatatan harian sisa makanan di kantin kampus secara cepat dan terstruktur.
- Mengetahui jenis dan kategori makanan yang paling banyak terbuang.
- Mengidentifikasi penyebab utama pemborosan makanan (*porsi terlalu banyak*, *tidak sesuai selera*, *makanan kurang disukai*, *kualitas menurun*, dll.).
- Menyajikan hasil evaluasi dalam bentuk grafik statistik, matriks perbandingan periode, dan laporan berkala.
- Membantu pengelola kantin mengambil keputusan berbasis data untuk mengurangi pemborosan makanan.

---

## 2. Teknologi yang Digunakan
- **Bahasa Pemrograman**: Java (JDK 8+)
- **Paradigma**: Object-Oriented Programming (OOP)
- **Antarmuka Grafis (GUI)**: Java Swing (Custom Modern Minimalist Green-White Theme)
- **Database**: SQLite (`sqlite-jdbc`) dengan `PreparedStatement`
- **Arsitektur**: Modular (`database`, `model`, `service`, `view`)

---

## 3. Fitur Utama

### A. Autentikasi & Hak Akses (`LoginFrame`)
- Login untuk **Pengelola Kantin** (`PENGELOLA`) dan **Petugas Kantin** (`PETUGAS`).
- Validasi kredensial menggunakan hash **SHA-256** dan mekanisme *logout* aman.

### B. Dashboard Statistik (`DashboardFrame`)
- **4 Kartu Indikator Utama (KPI)**: Total Berat Sisa (gram & kg), Jumlah Pencatatan & Rata-rata, Makanan dengan Sisa Terbanyak, serta Penyebab Pemborosan Paling Dominan.
- **Grafik Batang Visual**: Distribusi pemborosan per kategori makanan dan per penyebab sisa konsumsi.
- **Ringkasan Evaluasi Harian**: Status tingkat pemborosan hari ini beserta rekomendasi tindakan.

### C. Pencatatan Cepat Sisa Makanan (`InputFrame`)
- Input nama makanan (dilengkapi tombol *preset* menu cepat), pilihan kategori (`Nasi`, `Lauk`, `Sayuran`, `Buah`, `Lainnya`), berat sisa (gram), pilihan penyebab, dan tanggal pencatatan.
- Tabel riwayat pencatatan terbaru hari ini yang langsung tersinkronisasi.

### D. Manajemen Data & Pencarian (`DataMakananFrame`)
- Operasi **CRUD** lengkap (Tambah, Tampil, Edit, Hapus catatan sisa makanan).
- Pencarian multi-kriteria (*Linear Search*) berdasarkan nama makanan, kategori, penyebab, dan rentang tanggal.
- Pencarian cepat berdasarkan ID catatan menggunakan algoritma **Binary Search**.

### E. Analisis Pemborosan (`AnalisisFrame`)
- Pengurutan data (*Selection Sort*) berdasarkan:
  1. Berat sisa makanan terbesar ke terkecil.
  2. Jumlah pencatatan terbanyak (frekuensi).
  3. Kategori dengan tingkat pemborosan tertinggi.
- Perhitungan persentase per kategori dan per penyebab.
- **Matriks Rekapitulasi Array 2 Dimensi (`double[][]`)**: Perbandingan berat sisa makanan berdasarkan Kategori $\times$ 7 Hari Terakhir.
- Kesimpulan status evaluasi dan rekomendasi kebijakan kantin.

### F. Laporan Berkala & Ekspor (`LaporanFrame`)
- Pembuatan laporan **Harian**, **Mingguan**, dan **Bulanan**.
- Fitur **Cetak Laporan (*Print*)**, **Ekspor ke CSV (Excel)**, dan **Simpan Dokumen TXT**.

### G. Panel Administrasi & Pengaturan Akun (`adminpanel`)
- **Manajemen Akun Pengguna**: Tambah akun baru (`PENGELOLA` / `PETUGAS`), edit profil & role, serta hapus akun dengan proteksi akun aktif dan admin terakhir.
- **Pengaturan & Reset Password Login**: Ganti password cepat untuk akun yang sedang login (dengan verifikasi password lama) serta fitur *Atur / Reset Password* oleh Pengelola (otomatis di-*hash* dengan **SHA-256**).
- **Master Kategori & Pemeliharaan Database**: Tambah/ubah/hapus kategori makanan serta fitur muat ulang data contoh 7 hari atau pengosongan catatan database.

---

## 4. Penerapan Materi Pemrograman & OOP

| Konsep / Materi | Implementasi Nyata pada Kode | Class Terkait |
| :--- | :--- | :--- |
| **Variabel & Tipe Data** | `String` (nama, penyebab), `int` (ID, frekuensi), `double` (berat gram, rata-rata, persentase), `boolean` (status login/validasi), `LocalDate` & `LocalDateTime`. | `CatatanSisa`, `Makanan`, `AnalisisService` |
| **Array 1D, Array 2D & Collection** | `String[]` untuk kategori & penyebab; `ArrayList<CatatanSisa>` & `ArrayList<Makanan>` untuk koleksi data; `double[][]` untuk matriks rekapitulasi Kategori $\times$ Periode Hari. | `DatabaseConnection`, `MakananService`, `AnalisisService` |
| **Percabangan (`if-else` & `switch`)** | Validasi input form, klasifikasi status evaluasi (`RENDAH`, `SEDANG`, `TINGGI`), pemetaan kategori, rekomendasi solusi penyebab, dan filter periode laporan. | `MakananService`, `AnalisisService`, `LaporanService` |
| **Perulangan (`for`, `while`, `for-each`)** | Pembacaan `ResultSet` SQLite (`while`), penjumlahan total berat (`for-each`), algoritma *searching*, *sorting*, dan pengisian matriks 2D (`indexed for`). | `MakananService`, `SearchingService`, `SortingService`, `AnalisisService` |
| **Searching (Linear & Binary Search)** | Pencarian multi-filter (`cariMakanan`) dan *Binary Search* berdasarkan ID (`cariBerdasarkanIdBinarySearch`). | `SearchingService` |
| **Sorting (Selection Sort)** | Pengurutan catatan dan rekap makanan berdasarkan berat terbesar, frekuensi terbanyak, serta pengurutan paralel Array kategori tertinggi. | `SortingService` |
| **Operasi Aritmatika** | Total berat ($\sum w_i$), rata-rata ($\bar{w} = \frac{\sum w_i}{n}$), persentase kategori, dan persentase penyebab. | `AnalisisService` |
| **OOP (Encapsulation, Inheritance, Polymorphism)** | Atribut `private`/`protected` dengan getter/setter, `CatatanSisa extends Makanan`, constructor overloading, dan *method overriding* `getRingkasanInfo()`. | `Makanan`, `CatatanSisa`, `Kategori`, `Pengguna` |

> **Dokumentasi Lengkap Pemetaan Modul Praktikum (Modul 1 s/d Modul 8):**  
> Lihat **[`PEMETAAN_MODUL_PRAKTIKUM.md`](PEMETAAN_MODUL_PRAKTIKUM.md)** untuk penjelasan detail dan bukti potongan kode setiap modul.

---

## 5. Arsitektur & Diagram Sistem

### A. Entity Relationship Diagram (ERD)
```mermaid
erDiagram
    PENGGUNA {
        INTEGER id PK
        TEXT username UK
        TEXT password_hash
        TEXT nama
        TEXT role
    }
    KATEGORI {
        INTEGER id PK
        TEXT nama_kategori UK
    }
    CATATAN_SISA {
        INTEGER id PK
        TEXT nama_makanan
        INTEGER kategori_id FK
        REAL berat_sisa
        TEXT penyebab
        TEXT tanggal_pencatatan
    }
    KATEGORI ||--o{ CATATAN_SISA : "mengelompokkan"
```

### B. Class Diagram
```mermaid
classDiagram
    class Makanan {
        #String namaMakanan
        #int kategoriId
        #String namaKategori
        #double totalBeratSisa
        #int jumlahPencatatan
        +tambahAkumulasiBerat(double berat)
        +hitungRataRataBerat() double
        +getRingkasanInfo() String
    }
    class CatatanSisa {
        -int id
        -double beratSisa
        -String penyebab
        -LocalDate tanggalPencatatan
        +getRingkasanInfo() String
    }
    class Kategori {
        -int id
        -String namaKategori
    }
    class Pengguna {
        -int id
        -String username
        -String nama
        -String role
        +isPengelola() boolean
    }
    Makanan <|-- CatatanSisa : Inheritance
    Kategori "1" <-- "*" CatatanSisa : kategoriId
```

> Dokumentasi lengkap tersedia di dalam folder **[`docs/`](docs/)**:
> - **[`docs/CARA_MENJALANKAN.md`](docs/CARA_MENJALANKAN.md)**: Panduan langkah demi langkah menjalankan aplikasi lewat `jalankan.bat`, Terminal, IntelliJ IDEA, NetBeans, dan VS Code.
> - **[`docs/PANDUAN_PENGGUNA.md`](docs/PANDUAN_PENGGUNA.md)**: Panduan penggunaan setiap menu dan fitur aplikasi bagi Petugas dan Pengelola Kantin.
> - **[`docs/RANCANGAN_SISTEM.md`](docs/RANCANGAN_SISTEM.md)** & **[`DOKUMENTASI_SISTEM.md`](DOKUMENTASI_SISTEM.md)**: Dokumentasi Flowchart, Use Case Diagram, Activity Diagram, ERD, Class Diagram, dan Hasil Pengujian.

---

## 6. Struktur Direktori Proyek

```text
PeduliPangan-App/
├── docs/
│   ├── CARA_MENJALANKAN.md              # Panduan instalasi & cara menjalankan aplikasi
│   ├── PANDUAN_PENGGUNA.md              # Panduan pemakaian fitur aplikasi
│   └── RANCANGAN_SISTEM.md              # Diagram arsitektur, ERD, Flowchart & Class Diagram
├── lib/
│   └── sqlite-jdbc.jar                  # Driver SQLite JDBC
├── src/
│   └── pedulipangan/
│       ├── Main.java                    # Entry point aplikasi GUI
│       ├── PengujianSistem.java         # Suite pengujian otomatis (Tahap 4)
│       ├── database/
│       │   └── DatabaseConnection.java  # Koneksi SQLite, pembuatan tabel & seeding
│       ├── model/
│       │   ├── Kategori.java
│       │   ├── Makanan.java
│       │   ├── CatatanSisa.java
│       │   └── Pengguna.java
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── MakananService.java
│       │   ├── SearchingService.java
│       │   ├── SortingService.java
│       │   ├── AnalisisService.java
│       │   └── LaporanService.java
│       └── view/
│           ├── UIStyle.java
│           ├── LoginFrame.java
│           ├── DashboardFrame.java
│           ├── InputFrame.java
│           ├── DataMakananFrame.java
│           ├── AnalisisFrame.java
│           ├── LaporanFrame.java
│           └── adminpanel.java
├── scripts/
│   └── live_reload.ps1                  # Watcher kompilasi & auto-reload UI/fitur otomatis
├── jalankan.bat                         # Script kompilasi & restart cepat aplikasi (Windows)
├── jalankan_live.bat                    # Script Mode Live Reload (auto-update saat edit UI/fitur)
├── PEMETAAN_MODUL_PRAKTIKUM.md          # Pemetaan lengkap Modul 1 s/d Modul 8 beserta bukti kode
├── DOKUMENTASI_SISTEM.md                # Dokumentasi analisis, perancangan & pengujian lengkap
└── README.md
```

---

## 7. Cara Menjalankan Aplikasi

### Opsi 1: Menggunakan Script Batch (Windows)
- **Jalankan / Refresh Cepat (Normal):**  
  Klik dua kali `jalankan.bat` atau jalankan lewat PowerShell / CMD (otomatis menutup jendela lama jika masih terbuka, mengompilasi ulang kode terbaru, lalu membuka jendela baru tanpa mengunci terminal):
  ```powershell
  .\jalankan.bat
  ```
- **Mode Live Reload (Otomatis Update saat Edit UI / Fitur):**  
  Klik dua kali `jalankan_live.bat` atau jalankan perintah berikut. Setiap kali ada file `.java` yang disimpan/diubah, aplikasi otomatis dikompilasi ulang dan dimuat ulang langsung ke halaman/menu terakhir yang sedang Anda buka:
  ```powershell
  .\jalankan_live.bat
  # atau:
  .\jalankan.bat live
  ```
- **Jalankan Pengujian Otomatis via `.bat`:**
  ```powershell
  .\jalankan.bat test
  ```

### Opsi 2: Kompilasi & Jalankan Manual via Terminal
```powershell
mkdir build
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
java -cp "build;lib/sqlite-jdbc.jar" pedulipangan.Main
```
*(Untuk Linux/macOS, ganti pemisah classpath `;` menjadi `:` pada perintah `java -cp "build:lib/sqlite-jdbc.jar" pedulipangan.Main`)*

### Opsi 3: Melalui NetBeans atau IntelliJ IDEA
1. Buka folder proyek di **NetBeans** atau **IntelliJ IDEA**.
2. Tambahkan `lib/sqlite-jdbc.jar` ke dalam **Libraries / Classpath** proyek.
3. Jalankan class `pedulipangan.Main`.

---

## 8. Akun Login Bawaan

Saat pertama kali dijalankan, aplikasi otomatis membuat file database `pedulipangan.db` beserta dua akun berikut:

| Peran | Username | Password | Keterangan |
| :--- | :--- | :--- | :--- |
| **Pengelola Kantin** | `admin` | `admin123` | Akses penuh evaluasi, CRUD, analisis, dan laporan |
| **Petugas Kantin** | `petugas` | `petugas123` | Akses operasional pencatatan dan pemantauan data |

---

## 9. Pengujian Sistem (Tahap 4)

Untuk menjalankan pengujian otomatis terhadap seluruh fitur (Login, Validasi Input, CRUD SQLite, Linear & Binary Search, Selection Sort, Perhitungan Total/Rata-rata/Persentase, Matriks 2D, serta Laporan CSV/TXT):

```powershell
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
java -cp "build;lib/sqlite-jdbc.jar" pedulipangan.PengujianSistem
```
