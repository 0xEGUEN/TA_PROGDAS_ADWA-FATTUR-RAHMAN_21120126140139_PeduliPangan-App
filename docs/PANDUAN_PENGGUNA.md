# Panduan Penggunaan Aplikasi PeduliPangan

Panduan ini menjelaskan langkah demi langkah cara menggunakan setiap menu dan fitur di dalam aplikasi **PeduliPangan** bagi **Petugas Kantin** maupun **Pengelola Kantin**.

---

## 1. Login ke Dalam Sistem (`LoginFrame`)

1. Saat aplikasi dibuka, jendela **Masuk ke Sistem** akan tampil.
2. Masukkan **Username** dan **Password**:
   - Pengelola Kantin: `admin` / `admin123`
   - Petugas Kantin: `petugas` / `petugas123`
3. Klik tombol **MASUK KE APLIKASI** (atau tekan `Enter`).
4. Jika kredensial benar, jendela utama **Dashboard PeduliPangan** akan terbuka.

---

## 2. Membaca Dashboard Utama (`DashboardFrame`)

Halaman **Dashboard Utama** menampilkan ringkasan eksekutif kondisi pemborosan makanan di kantin:
- **4 Kartu Indikator (KPI)** di bagian atas:
  1. **Total Berat Sisa**: Akumulasi seluruh berat sisa makanan dalam satuan gram dan kilogram.
  2. **Jumlah Pencatatan**: Total transaksi pencatatan beserta nilai rata-rata berat sisa per catatan.
  3. **Sisa Makanan Terbanyak**: Nama makanan yang paling banyak terbuang beserta total berat dan frekuensinya.
  4. **Penyebab Paling Dominan**: Alasan utama mengapa makanan tidak habis dikonsumsi beserta persentase kontribusinya.
- **2 Grafik Batang Visual** di bagian tengah:
  1. **Grafik Pemborosan Berdasarkan Kategori Makanan** (`Nasi`, `Lauk`, `Sayuran`, `Buah`, `Lainnya`).
  2. **Grafik Pemborosan Berdasarkan Penyebab Sisa**.
- **Ringkasan Pemborosan Hari Ini** di bagian bawah:
  - Menampilkan total berat sisa hari ini, status evaluasi (`RENDAH`, `SEDANG`, atau `TINGGI`), rekomendasi keputusan, serta tombol pintas **`+ Catat Sisa Makanan Baru`**.

---

## 3. Mencatat Sisa Makanan Harian (`InputFrame`)

Menu **Input Sisa Makanan** dirancang agar petugas kantin dapat mencatat sisa makanan dengan cepat:
1. Klik menu **Input Sisa Makanan** pada sidebar kiri.
2. Isi **Nama Makanan** (atau klik salah satu tombol **Isi Cepat Menu**: `Nasi Putih`, `Sayur Sop`, `Capcay`, `Ayam Goreng` untuk mengisi nama dan kategori secara otomatis).
3. Pilih **Kategori Makanan** (`Nasi`, `Lauk`, `Sayuran`, `Buah`, `Lainnya`).
4. Masukkan **Berat Sisa (Gram)** hasil penimbangan (harus berupa angka $> 0$, contoh: `450`).
5. Pilih **Penyebab Sisa**:
   - `Porsi terlalu banyak`
   - `Tidak sesuai selera`
   - `Makanan kurang disukai`
   - `Kualitas makanan menurun`
   - `Penyebab lainnya`
   - `Tidak diketahui`
6. Pastikan **Tanggal (YYYY-MM-DD)** sesuai (klik tombol **Hari Ini** untuk mengisi tanggal hari ini secara otomatis).
7. Klik tombol **`+ SIMPAN CATATAN SISA`**.
8. Data yang baru disimpan akan langsung muncul pada tabel **Riwayat Pencatatan Terbaru** di bagian bawah halaman dan memperbarui total sisa hari ini.

---

## 4. Mengelola, Mencari, dan Memfilter Data (`DataMakananFrame`)

Klik menu **Manajemen Data** pada sidebar kiri untuk mengelola seluruh catatan sisa makanan:
- **Pencarian & Penyaringan (Searching & Filtering)**:
  - Ketik kata kunci pada kolom **Cari Makanan** (misal: `Nasi` atau `Sayur`).
  - Pilih filter **Kategori** dan/atau **Penyebab**.
  - Isi rentang tanggal **Tanggal Dari** dan **Sampai** (format `YYYY-MM-DD`) bila ingin membatasi periode.
  - Klik **Terapkan Filter / Cari** untuk menampilkan hasil, atau klik **Reset Filter** untuk menampilkan seluruh data kembali.
- **Pencarian Cepat ID dengan Binary Search**:
  - Klik tombol **Cari ID (Binary Search)**, masukkan nomor ID catatan (misal: `12`), maka sistem akan mencari catatan tersebut menggunakan algoritma *Binary Search*.
- **Menambah, Mengedit, dan Menghapus Data (CRUD)**:
  - Klik **`+ Tambah Data`** untuk menambah catatan baru melalui dialog.
  - Pilih satu baris pada tabel lalu klik **Edit Data Terpilih** untuk mengubah nama, kategori, berat, penyebab, atau tanggal.
  - Pilih satu baris pada tabel lalu klik **Hapus Data Terpilih** untuk menghapus catatan setelah konfirmasi.

---

## 5. Mengevaluasi Analisis & Pengurutan Pemborosan (`AnalisisFrame`)

Klik menu **Analisis Pemborosan** pada sidebar kiri untuk melihat evaluasi mendalam:
1. **Pilihan Kriteria Pengurutan (Algoritma Sorting)**:
   - Pilih mode pengurutan pada dropdown di bagian atas:
     1. *Berat Sisa Makanan Terbesar ke Terkecil*
     2. *Jumlah Pencatatan Terbanyak (Frekuensi)*
     3. *Kategori dengan Tingkat Pemborosan Tertinggi*
   - Tabel peringkat di sebelah kiri akan langsung diurutkan ulang sesuai algoritma *sorting*.
2. **Grafik Persentase Kategori & Penyebab**:
   - Menampilkan perbandingan visual kontribusi setiap kategori dan setiap penyebab pemborosan.
3. **Tabel Perbandingan Matriks Array 2 Dimensi (`Kategori x 7 Hari Terakhir`)**:
   - Menampilkan rincian berat sisa makanan untuk masing-masing kategori dari $H-6$ hingga hari ini beserta total 7 harinya.
4. **Kotak Kesimpulan Evaluasi & Rekomendasi**:
   - Memberikan status tingkat pemborosan dan saran kebijakan konkret bagi pengelola kantin (misalnya menyediakan opsi porsi setengah atau mengevaluasi bumbu/resep).

---

## 6. Membuat, Mencetak, dan Mengekspor Laporan (`LaporanFrame`)

Klik menu **Laporan Evaluasi** pada sidebar kiri untuk menghasilkan laporan resmi:
1. Pilih **Jenis Periode Laporan**:
   - **Laporan Harian** (data pada tanggal acuan).
   - **Laporan Mingguan** (data 7 hari terakhir hingga tanggal acuan).
   - **Laporan Bulanan** (data 1 bulan penuh pada bulan tanggal acuan).
2. Masukkan **Tanggal Acuan (`YYYY-MM-DD`)** lalu klik **Tampilkan Laporan**.
3. Pratinjau dokumen laporan lengkap (Ringkasan Statistik, Distribusi Kategori, Distribusi Penyebab, Rekomendasi Keputusan, dan Tabel Rincian Terurut) akan ditampilkan.
4. Gunakan tombol aksi di bagian bawah:
   - **Cetak Laporan (Print)**: Mencetak laporan ke printer atau menyimpannya sebagai PDF melalui dialog cetak sistem operasi.
   - **Ekspor ke CSV (Excel)**: Menyimpan rincian data laporan ke file `.csv` yang dapat dibuka di Microsoft Excel / Google Sheets.
   - **Simpan Laporan (.txt)**: Menyimpan dokumen laporan lengkap ke file teks `.txt`.

---

## 7. Keluar dari Aplikasi (Logout)

Klik tombol merah **Keluar / Logout** di bagian kiri bawah sidebar, lalu konfirmasi **Yes** untuk menghapus sesi aktif dan kembali ke halaman Login.
