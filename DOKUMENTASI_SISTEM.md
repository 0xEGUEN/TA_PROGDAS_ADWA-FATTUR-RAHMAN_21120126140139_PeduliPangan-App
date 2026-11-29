# Dokumentasi Analisis, Perancangan, Implementasi, dan Pengujian Sistem
## Aplikasi Desktop: PeduliPangan
**Judul Tugas Akhir:** *"Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi"*

---

## Tahap 1: Analisis Sistem

### 1.1 Latar Belakang dan Tujuan Sistem
Kantin kampus setiap harinya menghasilkan sisa makanan (*food waste*) dari porsi makanan yang tidak habis dikonsumsi. Tanpa pencatatan yang terstruktur, pengelola kantin kesulitan mengetahui jenis makanan apa yang paling sering tersisa dan apa penyebab utamanya (apakah karena porsi terlalu besar, rasa tidak sesuai selera, makanan kurang disukai, atau penurunan kualitas).

**PeduliPangan** dirancang sebagai aplikasi desktop berbasis **Java Swing** dan **SQLite** yang ringan, cepat, dan mudah dioperasikan oleh petugas kantin untuk:
1. Mencatat data sisa makanan harian secara cepat (dalam satuan **gram**).
2. Mengidentifikasi jenis dan kategori makanan yang paling banyak terbuang.
3. Mengevaluasi penyebab dominan sisa konsumsi makanan.
4. Menyajikan analisis statistik (total, rata-rata, persentase, peringkat pemborosan, matriks periode 2D) dan rekomendasi evaluasi.
5. Menghasilkan laporan berkala (harian, mingguan, bulanan) yang dapat dicetak atau diekspor.

### 1.2 Identifikasi Pengguna

| Peran Pengguna | Deskripsi & Tanggung Jawab | Hak Akses Fitur |
| :--- | :--- | :--- |
| **Petugas Kantin** (`PETUGAS`) | Staf operasional harian yang bertugas menimbang dan mencatat sisa makanan. | Login/Logout, melihat Dashboard, Input Pencatatan Sisa Makanan, melihat & mencari Data Sisa Makanan. |
| **Pengelola Kantin** (`PENGELOLA`) | Manajer/penanggung jawab kantin yang mengevaluasi pemborosan dan mengambil keputusan menu/porsi. | Seluruh akses Petugas, ditambah Edit/Hapus Catatan Sisa, Analisis Pemborosan mendalam, serta pembuatan & ekspor Laporan. |

### 1.3 Kebutuhan Fungsional & Non-Fungsional

#### A. Kebutuhan Fungsional
1. **Autentikasi Pengguna**: Validasi login (`username` dan `password`), pengelolaan sesi pengguna aktif, dan fitur logout.
2. **Dashboard Statistik**: Menampilkan 4 kartu indikator utama (Total Berat Sisa, Jumlah Pencatatan, Makanan Sisa Terbanyak, Penyebab Dominan), ringkasan harian, serta grafik visual pemborosan per kategori dan penyebab.
3. **Pencatatan Sisa Makanan**: Form input cepat berisi nama makanan, pilihan kategori (`Nasi`, `Lauk`, `Sayuran`, `Buah`, `Lainnya`), berat sisa (gram), pilihan penyebab (`Porsi terlalu banyak`, `Tidak sesuai selera`, `Makanan kurang disukai`, `Kualitas makanan menurun`, `Penyebab lainnya`, `Tidak diketahui`), dan tanggal pencatatan.
4. **Manajemen Data (CRUD, Searching, Filtering)**: Menampilkan seluruh catatan dalam tabel interaktif, tambah, ubah, hapus data, pencarian multi-kriteria, pencarian ID dengan *Binary Search*, serta filter kombinasi berdasarkan rentang tanggal, kategori, dan penyebab.
5. **Analisis Pemborosan**:
   - Perhitungan total berat sisa dan rata-rata berat per pencatatan.
   - Pengelompokan dan perhitungan persentase pemborosan per kategori dan per penyebab.
   - Pengurutan (*sorting*) berdasarkan berat sisa terbesar ke terkecil, frekuensi pencatatan terbanyak, dan kategori tertinggi.
   - Rekapitulasi matriks 2 dimensi (Kategori $\times$ Periode 7 Hari) serta status evaluasi & rekomendasi kebijakan kantin.
6. **Laporan & Ekspor**: Pembuatan laporan Harian, Mingguan, dan Bulanan dilengkapi ringkasan statistik, fitur cetak (*Print*), dan ekspor ke file `.csv` / `.txt`.

#### B. Kebutuhan Non-Fungsional
1. **Antarmuka (UI/UX)**: Desain modern, bersih, minimalis dengan navigasi *sidebar* tetap, palet warna hijau daun (`#1B5E20`, `#2E7D32`), putih (`#FFFFFF`), dan abu-abu terang (`#F4F6F8`), serta responsif terhadap perubahan ukuran jendela.
2. **Persistensi Data**: Database relasional lokal menggunakan **SQLite** (`pedulipangan.db`) yang otomatis dibuat dan diinisialisasi saat aplikasi pertama kali dijalankan.
3. **Keamanan & Keandalan**: Seluruh kueri SQL menggunakan `PreparedStatement`, password disimpan dalam bentuk hash (SHA-256), disertai validasi input dan `try-catch` *exception handling*.

### 1.4 Batasan Sistem
- Hanya berfokus pada pencatatan dan evaluasi sisa makanan kantin dalam satuan **gram (g)**.
- Input data dilakukan secara manual oleh petugas/pengelola kantin.
- Tidak mencakup transaksi kasir/pembayaran, pemesanan makanan, manajemen stok bahan mentah, donasi makanan, multi-cabang, IoT, maupun AI/Machine Learning.

---

## Tahap 2: Perancangan Sistem

### 2.1 Flowchart Sistem Utama

```mermaid
flowchart TD
    Start(["Mulai Aplikasi PeduliPangan"]) --> InitDB["Inisialisasi Koneksi SQLite & Seed Data Awal"]
    InitDB --> LoginView["Tampilkan LoginFrame"]
    LoginView --> InputLogin["Input Username & Password"]
    InputLogin --> AuthCheck{"Validasi Kredensial?"}
    AuthCheck -- "Gagal" --> LoginError["Tampilkan Pesan Error Login"]
    LoginError --> LoginView
    AuthCheck -- "Berhasil" --> DashView["Tampilkan DashboardFrame & Muat Statistik"]

    DashView --> MenuSelect{"Pilih Menu Navigasi Sidebar"}

    MenuSelect -- "1. Dashboard" --> LoadSummary["Hitung Total, Rata-rata, Makanan Tertinggi, Penyebab Dominan & Render Grafik"]
    LoadSummary --> DashView

    MenuSelect -- "2. Input Sisa Makanan" --> InputForm["Tampilkan InputFrame & Isi Form Catatan"]
    InputForm --> ValidateInput{"Input Valid & Berat > 0?"}
    ValidateInput -- "Tidak" --> ShowWarn["Tampilkan Peringatan Validasi"]
    ShowWarn --> InputForm
    ValidateInput -- "Ya" --> SaveDB["Simpan ke Tabel catatan_sisa via PreparedStatement"]
    SaveDB --> DashView

    MenuSelect -- "3. Data Makanan (CRUD)" --> DataView["Tampilkan DataMakananFrame"]
    DataView --> DataAction{"Aksi Pengguna"}
    DataAction -- "Cari / Filter" --> RunSearch["Jalankan SearchingService berdasarkan Nama/Kategori/Tanggal/Penyebab"]
    DataAction -- "Edit Data" --> UpdateDB["Update Data di Tabel catatan_sisa"]
    DataAction -- "Hapus Data" --> DeleteDB["Hapus Data dari Tabel catatan_sisa"]
    RunSearch --> DataView
    UpdateDB --> DataView
    DeleteDB --> DataView

    MenuSelect -- "4. Analisis Pemborosan" --> AnalisisView["Tampilkan AnalisisFrame"]
    AnalisisView --> RunAnalysis["Jalankan AnalisisService & SortingService (Persentase, Ranking, Matriks 2D, Status Evaluasi)"]
    RunAnalysis --> DashView

    MenuSelect -- "5. Laporan" --> LaporanView["Tampilkan LaporanFrame"]
    LaporanView --> SelectPeriod["Pilih Periode: Harian / Mingguan / Bulanan"]
    SelectPeriod --> GenReport["Jalankan LaporanService & Hitung Statistik Periode"]
    GenReport --> ExportCheck{"Cetak / Ekspor?"}
    ExportCheck -- "Ya" --> DoExport["Cetak Laporan atau Ekspor File CSV/TXT"]
    ExportCheck -- "Tidak" --> DashView
    DoExport --> DashView

    MenuSelect -- "6. Logout" --> ConfirmLogout{"Konfirmasi Logout?"}
    ConfirmLogout -- "Batal" --> DashView
    ConfirmLogout -- "Ya" --> ClearSession["Hapus Sesi Pengguna"]
    ClearSession --> LoginView
    LoginView --> ExitApp(["Keluar Aplikasi"])
```

---

### 2.2 Use Case Diagram

```mermaid
flowchart LR
    subgraph Aktor["Aktor Pengguna"]
        P["Petugas Kantin"]
        M["Pengelola Kantin"]
    end

    subgraph Sistem["Sistem Evaluasi Pemborosan Makanan (PeduliPangan)"]
        UC1(["UC01: Login & Logout Sistem"])
        UC2(["UC02: Melihat Dashboard & Grafik Statistik"])
        UC3(["UC03: Mencatat Sisa Makanan Baru"])
        UC4(["UC04: Melihat, Mencari & Memfilter Data Catatan"])
        UC5(["UC05: Mengedit & Menghapus Catatan Sisa"])
        UC6(["UC06: Mengevaluasi Analisis & Pengurutan Pemborosan"])
        UC7(["UC07: Membuat, Mencetak & Mengekspor Laporan"])
    end

    P --> UC1
    P --> UC2
    P --> UC3
    P --> UC4

    M --> UC1
    M --> UC2
    M --> UC3
    M --> UC4
    M --> UC5
    M --> UC6
    M --> UC7
```

---

### 2.3 Activity Diagram

#### A. Activity Diagram: Pencatatan Sisa Makanan
```mermaid
flowchart TD
    subgraph Petugas["Petugas / Pengelola Kantin"]
        A1(["Buka Menu Input Sisa Makanan"]) --> A2["Masukkan Nama Makanan, Kategori, Berat (gram), Penyebab, Tanggal"]
        A2 --> A3["Klik Tombol Simpan Catatan"]
    end

    subgraph GUI["InputFrame (Java Swing)"]
        A3 --> B1["Ambil Nilai dari Komponen Form"]
        B1 --> B2{"Validasi Input Kosong / Format Angka?"}
        B2 -- "Tidak Valid" --> B3["Tampilkan Dialog Error Validasi"]
    end

    subgraph Service["MakananService"]
        B2 -- "Valid" --> C1["Validasi Berat Sisa > 0 & Pemetaan Kategori"]
        C1 --> C2["Bentuk Objek CatatanSisa"]
    end

    subgraph DB["SQLite Database"]
        C2 --> D1["Eksekusi INSERT INTO catatan_sisa (PreparedStatement)"]
        D1 --> D2["Kembalikan Status Berhasil"]
    end

    B3 --> A2
    D2 --> B4["Reset Form & Perbarui Tabel/Dashboard"]
    B4 --> A4(["Selesai"])
```

#### B. Activity Diagram: Analisis, Sorting & Evaluasi Pemborosan
```mermaid
flowchart TD
    subgraph Pengelola["Pengelola Kantin"]
        E1(["Buka Menu Analisis / Laporan"]) --> E2["Pilih Periode & Kriteria Urutan (Berat / Frekuensi / Kategori)"]
    end

    subgraph ServiceAlg["AnalisisService & SortingService"]
        E2 --> F1["Ambil ArrayList<CatatanSisa> dari Database"]
        F1 --> F2["Perulangan: Hitung Total Berat, Rata-rata, dan Kelompokkan Data"]
        F2 --> F3["Hitung Persentase per Kategori & Persentase per Penyebab"]
        F3 --> F4["Susun Matriks Array 2D (Kategori x Periode)"]
        F4 --> F5["Jalankan Algoritma Sorting (Berat Terbesar / Frekuensi / Kategori)"]
        F5 --> F6["Percabangan Evaluasi: Tentukan Tingkat Pemborosan & Rekomendasi"]
    end

    subgraph ViewUI["AnalisisFrame / LaporanFrame"]
        F6 --> G1["Tampilkan Tabel Peringkat, Grafik Persentase & Rekomendasi Keputusan"]
        G1 --> G2(["Selesai"])
    end
```

---

### 2.4 Entity Relationship Diagram (ERD) & Skema Database SQLite

```mermaid
erDiagram
    PENGGUNA {
        INTEGER id PK "AUTOINCREMENT"
        TEXT username UK "NOT NULL"
        TEXT password_hash "NOT NULL"
        TEXT nama "NOT NULL"
        TEXT role "PETUGAS / PENGELOLA"
    }

    KATEGORI {
        INTEGER id PK "AUTOINCREMENT"
        TEXT nama_kategori UK "NOT NULL"
    }

    CATATAN_SISA {
        INTEGER id PK "AUTOINCREMENT"
        TEXT nama_makanan "NOT NULL"
        INTEGER kategori_id FK "NOT NULL"
        REAL berat_sisa "NOT NULL, CHECK > 0 (gram)"
        TEXT penyebab "NOT NULL"
        TEXT tanggal_pencatatan "NOT NULL (YYYY-MM-DD)"
    }

    KATEGORI ||--o{ CATATAN_SISA : "mengelompokkan"
```

#### Skema SQL (`pedulipangan.db`)
```sql
CREATE TABLE IF NOT EXISTS pengguna (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    nama TEXT NOT NULL,
    role TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS kategori (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama_kategori TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS catatan_sisa (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nama_makanan TEXT NOT NULL,
    kategori_id INTEGER NOT NULL,
    berat_sisa REAL NOT NULL CHECK (berat_sisa > 0),
    penyebab TEXT NOT NULL,
    tanggal_pencatatan TEXT NOT NULL,
    FOREIGN KEY (kategori_id) REFERENCES kategori(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);
```

---

## Tahap 3 & 4: Ringkasan Hasil Pengujian Sistem

Pengujian otomatis dilakukan melalui class `pedulipangan.PengujianSistem` terhadap 33 skenario uji:

1. **Inisialisasi Database SQLite**: Pembuatan tabel dan *seeding* data awal berhasil (`LULUS`).
2. **Pengujian Login & Autentikasi (5 Skenario)**: Login `admin`, login `petugas`, penolakan password salah, penolakan input kosong, dan mekanisme `logout` (`LULUS`).
3. **Pengujian Validasi Input (5 Skenario)**: Penolakan nama kosong, berat $0$ gram, berat negatif, tanggal masa depan, dan penerimaan input valid (`LULUS`).
4. **Pengujian CRUD Database SQLite (5 Skenario)**: Pembacaan kategori, pembersihan tabel uji, `INSERT` catatan baru, `UPDATE` catatan, dan `DELETE` catatan (`LULUS`).
5. **Pengujian Algoritma Searching (5 Skenario)**: Pencarian berdasarkan nama makanan, kategori, tanggal, penyebab (*Linear Search*), serta pencarian ID dengan *Binary Search* (`LULUS`).
6. **Pengujian Algoritma Sorting (3 Skenario)**: Pengurutan berat sisa terbesar ke terkecil, frekuensi pencatatan terbanyak, dan kategori tertinggi (`LULUS`).
7. **Pengujian Operasi Aritmatika & Matriks 2D (6 Skenario)**: Perhitungan total berat (`2.000,00 g`), rata-rata (`500,00 g`), persentase kategori (`65%`, `20%`, `15%`), persentase penyebab, identifikasi makanan tertinggi & penyebab dominan, serta verifikasi sel matriks `double[][]` (`LULUS`).
8. **Pengujian Laporan & Ekspor (3 Skenario)**: Filter laporan Harian/Mingguan/Bulanan, pembentukan dokumen teks laporan, serta ekspor ke `.csv` dan `.txt` (`LULUS`).
