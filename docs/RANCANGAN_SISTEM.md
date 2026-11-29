# Rancangan Sistem, Arsitektur, dan Hasil Pengujian PeduliPangan

> **Judul Tugas Akhir:**  
> *"Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi"*

Dokumen ini memuat rancangan teknis lengkap aplikasi **PeduliPangan** mulai dari **Tahap 1 (Analisis)**, **Tahap 2 (Perancangan Diagram & UI)**, **Tahap 3 (Pemetaan Implementasi Kode)**, hingga **Tahap 4 (Hasil Pengujian Sistem)**.

---

## 1. Flowchart Sistem Utama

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

## 2. Use Case Diagram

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

## 3. Entity Relationship Diagram (ERD)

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

---

## 4. Class Diagram (Arsitektur OOP)

```mermaid
classDiagram
    class Kategori {
        -int id
        -String namaKategori
        +getId() int
        +getNamaKategori() String
    }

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
        +getBeratSisa() double
        +getPenyebab() String
        +getTanggalPencatatan() LocalDate
        +getRingkasanInfo() String
    }

    class Pengguna {
        -int id
        -String username
        -String passwordHash
        -String nama
        -String role
        +isPengelola() boolean
    }

    class DatabaseConnection {
        +getConnection()$ Connection
        +initializeDatabase()$ void
        +hashPassword(String password)$ String
    }

    class MakananService {
        +validasiCatatan(...) String
        +tambahCatatan(CatatanSisa c) boolean
        +perbaruiCatatan(CatatanSisa c) boolean
        +hapusCatatan(int id) boolean
        +ambilSemuaCatatan() ArrayList~CatatanSisa~
        +ambilSemuaKategori() ArrayList~Kategori~
    }

    class SearchingService {
        +cariMakanan(...) ArrayList~CatatanSisa~
        +cariBerdasarkanIdBinarySearch(ArrayList~CatatanSisa~ data, int id) CatatanSisa
    }

    class SortingService {
        +urutkanPemborosan(ArrayList~CatatanSisa~ data) ArrayList~CatatanSisa~
        +urutkanMakananBerdasarkanTotalBerat(ArrayList~Makanan~ data) ArrayList~Makanan~
        +urutkanBerdasarkanJumlahPencatatan(ArrayList~Makanan~ data) ArrayList~Makanan~
        +urutkanKategoriTertinggi(String[] kat, double[] berat) void
    }

    class AnalisisService {
        +hitungTotalSisa(ArrayList~CatatanSisa~ data) double
        +hitungRataRataSisa(ArrayList~CatatanSisa~ data) double
        +hitungPersentase(double bagian, double total) double
        +hitungPersentasePerKategori(ArrayList~CatatanSisa~ data) Map
        +hitungPersentasePerPenyebab(ArrayList~CatatanSisa~ data) Map
        +buatMatriksRekapKategoriPeriode(ArrayList~CatatanSisa~ data, LocalDate acuan, int hari) double[][]
        +tentukanStatusEvaluasi(double totalBerat) String
        +berikanRekomendasiTindakan(String penyebab, String makanan) String
    }

    class LaporanService {
        +filterBerdasarkanPeriode(ArrayList~CatatanSisa~ data, String periode, LocalDate acuan) ArrayList~CatatanSisa~
        +buatLaporan(ArrayList~CatatanSisa~ data, String periode, LocalDate acuan) String
        +eksporKeCSV(ArrayList~CatatanSisa~ data, File tujuan) boolean
        +eksporKeTXT(String isi, File tujuan) boolean
    }

    Makanan <|-- CatatanSisa : Inheritance
    Kategori "1" <-- "*" CatatanSisa : kategoriId
    MakananService ..> DatabaseConnection
    MakananService ..> CatatanSisa
    AnalisisService ..> SortingService
    LaporanService ..> AnalisisService
```
