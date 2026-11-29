# Dokumentasi Pemetaan Modul Praktikum — Aplikasi PeduliPangan

> **Judul Tugas Akhir:**  
> *"Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi"*

Dokumen ini merangkum penerapan materi **Modul Praktikum Pemrograman (Modul 1 s/d Modul 8)** di dalam kode program aplikasi **PeduliPangan** (termasuk fitur **Panel Admin**). Syarat minimal penerapan adalah **3 modul**, sedangkan proyek ini menerapkan **8 modul lengkap**.

---

## Ringkasan Tabel Pemetaan Modul

| Modul | Materi Praktikum | Status | Implementasi Utama pada Aplikasi | File / Class Terkait |
| :---: | :--- | :---: | :--- | :--- |
| **Modul 1** | Variabel, Tipe Data & Array (1D, 2D, Collection) | ✅ Diterapkan | Tipe data primitif & objek, Array 1D (`String[]`, `double[]`), Array 2D (`String[][]`, `double[][]`), serta `ArrayList<T>` dan `Map<K,V>`. | `DatabaseConnection.java`, `DashboardFrame.java`, `AnalisisService.java`, `adminpanel.java` |
| **Modul 2** | Pengkondisian (`if-else` & `switch-case`) | ✅ Diterapkan | Validasi input form, validasi password & username, pengecekan role `isPengelola()`, klasifikasi tingkat pemborosan (`RENDAH`/`SEDANG`/`TINGGI`), dan pemetaan kategori (`switch-case`). | `AuthService.java`, `MakananService.java`, `AnalisisService.java`, `adminpanel.java` |
| **Modul 3** | Perulangan (`for`, `while`, `for-each`) | ✅ Diterapkan | Pembacaan `ResultSet` SQLite (`while`), pengisian tabel GUI & perhitungan statistik (`for`), pencarian/filter & agregasi data (`for-each`), serta pengisian matriks 2D (*nested `for`*). | `MakananService.java`, `AuthService.java`, `SearchingService.java`, `SortingService.java`, `AnalisisService.java`, `adminpanel.java` |
| **Modul 4** | Function & Method (Return Type, Void, Parameter) | ✅ Diterapkan | Pemisahan fungsi ber-nilai balik (*non-void/return*) untuk perhitungan, validasi, hashing SHA-256, dan prosedur (*void*) untuk pembaruan antarmuka GUI. | `AuthService.java`, `MakananService.java`, `AnalisisService.java`, `LaporanService.java`, `adminpanel.java` |
| **Modul 5** | OOP I: Class, Object, Constructor & Encapsulation | ✅ Diterapkan | Pemisahan layer `model`, `service`, `view`, `database`; atribut `private`/`protected` dengan *Getter & Setter*; serta *Constructor Overloading*. | `Pengguna.java`, `Kategori.java`, `Makanan.java`, `CatatanSisa.java` |
| **Modul 6** | OOP II: Inheritance & Polymorphism | ✅ Diterapkan | Pewarisan class (`CatatanSisa extends Makanan`, `adminpanel extends JPanel`, `ModernButton extends JButton`) dan *Method Overriding* (`@Override getRingkasanInfo()`, `@Override paintComponent()`). | `Makanan.java`, `CatatanSisa.java`, `UIStyle.java`, `adminpanel.java`, `DashboardFrame.java` |
| **Modul 7** | Algoritma Searching & Sorting | ✅ Diterapkan | *Linear Search* multi-kriteria, *Binary Search* pencarian ID catatan, dan *Selection Sort* berdasarkan berat sisa, frekuensi pencatatan, serta kategori tertinggi. | `SearchingService.java`, `SortingService.java`, `DataMakananFrame.java`, `AnalisisFrame.java` |
| **Modul 8** | GUI (Java Swing) & Database SQLite | ✅ Diterapkan | Antarmuka desktop berbasis Java Swing (`JFrame`, `JPanel`, `JTable`, `JPasswordField`, `CardLayout`, `Graphics2D`) terhubung dengan database relasional SQLite (`PreparedStatement`). | `LoginFrame.java`, `DashboardFrame.java`, `InputFrame.java`, `DataMakananFrame.java`, `AnalisisFrame.java`, `LaporanFrame.java`, `adminpanel.java`, `DatabaseConnection.java` |

---

## Penjelasan Detail & Bukti Kode per Modul

### 1. Modul 1: Variabel, Tipe Data, dan Array (1D & 2D)
- **Tipe Data:**
  - `int` untuk ID catatan, ID pengguna, ID kategori, dan jumlah frekuensi pencatatan.
  - `double` untuk berat sisa makanan (gram), rata-rata, dan persentase pemborosan.
  - `boolean` untuk status sesi login, hasil operasi CRUD database, dan pemeriksaan hak akses (`isPengelola()`).
  - `char` untuk pengaturan karakter sensor password (`echoChar`) di `adminpanel.java`.
  - `String` dan `LocalDate` untuk nama makanan, username, password hash, serta tanggal pencatatan.
- **Array 1 Dimensi (`String[]` & `SidebarMenuButton[]`):**
  - Konstanta kategori dan penyebab default pada `DatabaseConnection.java`:
    ```java
    public static final String[] KATEGORI_DEFAULT = {
        "Nasi", "Lauk", "Sayuran", "Buah", "Lainnya"
    };
    ```
  - Definisi kolom tabel pada `adminpanel.java`:
    ```java
    String[] kolom = {"ID", "Username", "Nama Lengkap", "Role", "Status Sesi"};
    ```
- **Array 2 Dimensi (`String[][]` & `double[][]`):**
  - Definisi konfigurasi 6 menu navigasi sidebar pada `DashboardFrame.java`:
    ```java
    final String[][] definisiMenu = {
        {"01", "Dashboard Utama", "DASHBOARD", ...},
        {"02", "Input Sisa Makanan", "INPUT", ...},
        {"03", "Manajemen Data", "DATA", ...},
        {"04", "Analisis Pemborosan", "ANALISIS", ...},
        {"05", "Laporan Evaluasi", "LAPORAN", ...},
        {"06", "Panel Admin", "ADMIN", ...}
    };
    ```
  - Matriks evaluasi pemborosan 2 dimensi (**Kategori $\times$ 7 Hari Terakhir**) pada `AnalisisService.java`:
    ```java
    double[][] matriks = new double[daftarKategori.length][jumlahHari];
    ```

---

### 2. Modul 2: Pengkondisian / Percabangan (`if-else` & `switch-case`)
- **Percabangan `if - else if - else`:**
  - **Validasi Akun & Password di `AuthService.java` dan `adminpanel.java`:**
    Memeriksa apakah password lama cocok, panjang password minimal 4 karakter, konfirmasi password sesuai, serta pembatasan hak akses khusus `PENGELOLA` (dan proteksi agar akun `PENGELOLA` terakhir tidak terhapus).
  - **Klasifikasi Status Evaluasi di `AnalisisService.java`:**
    ```java
    if (totalBeratGram <= 0) {
        return "BELUM ADA DATA";
    } else if (totalBeratGram < 1000.0) {
        return "RENDAH (Terkendali)";
    } else if (totalBeratGram <= 2500.0) {
        return "SEDANG (Perlu Perhatian)";
    } else {
        return "TINGGI (Perlu Evaluasi Segera)";
    }
    ```
- **Percabangan `switch-case`:**
  - Pemetaan ID kategori ke nama kategori standar pada `MakananService.java` (`tentukanNamaKategori` dan `tentukanIdKategori`):
    ```java
    switch (kategoriId) {
        case 1: return "Nasi";
        case 2: return "Lauk";
        case 3: return "Sayuran";
        case 4: return "Buah";
        case 5: return "Lainnya";
        default: return "Lainnya";
    }
    ```

---

### 3. Modul 3: Perulangan (`for`, `while`, `for-each`)
- **Perulangan `while`:**
  - Membaca baris hasil query database SQLite (`ResultSet`) pada `AuthService.ambilSemuaPengguna()` dan `MakananService.ambilSemuaCatatan()`:
    ```java
    while (rs.next()) {
        daftar.add(new Pengguna(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("nama"),
            rs.getString("role")
        ));
    }
    ```
- **Perulangan `for` terindeks & *Nested Loop*:**
  - Memuat baris data pengguna dan kategori ke dalam `JTable` serta menghitung jumlah `PENGELOLA` vs `PETUGAS` di `adminpanel.muatDataAdmin()`.
  - Melakukan *hashing* byte SHA-256 ke heksadesimal pada `DatabaseConnection.hashPassword()`.
  - Mengisi matriks 2D Kategori $\times$ 7 Hari pada `AnalisisService.buatMatriksRekapKategoriPeriode()`.
- **Perulangan `for-each`:**
  - Mencari akun target sebelum penghapusan di `AuthService.hapusPengguna()` dan menjumlahkan total berat sisa makanan di `AnalisisService.hitungTotalSisa()`.

---

### 4. Modul 4: Function & Method
Program dibagi ke dalam method-method modular sesuai tanggung jawabnya:
1. **Function (Mengembalikan Nilai / Non-Void):**
   - `AuthService.login(String username, String password)` $\rightarrow$ mengembalikan objek `Pengguna`.
   - `AuthService.gantiPasswordDenganVerifikasi(int id, String passwordLama, String passwordBaru)` $\rightarrow$ mengembalikan `boolean`.
   - `AuthService.ubahPasswordPengguna(int id, String passwordBaru)` $\rightarrow$ mengembalikan `boolean`.
   - `AuthService.validasiProfilPengguna(...)` & `validasiPassword(...)` $\rightarrow$ mengembalikan pesan validasi `String`.
   - `DatabaseConnection.hashPassword(String password)` $\rightarrow$ mengembalikan hash SHA-256 `String`.
   - `AnalisisService.hitungTotalSisa(...)`, `hitungRataRataSisa(...)`, `hitungPersentasePerKategori(...)`.
2. **Procedure / Method `void`:**
   - `adminpanel.muatDataAdmin()`, `simpanPasswordAkunSendiri()`, `tampilkanDialogAturPassword()`, `tampilkanDialogTambahPengguna()`.
   - `DashboardFrame.segarkanSeluruhHalaman()` dan `pindahHalaman(...)`.

---

### 5. Modul 5: Object-Oriented Programming I (Class, Object, Constructor & Encapsulation)
- **Encapsulation (Enkapsulasi):**
  - Seluruh atribut pada class model (`Pengguna`, `Kategori`, `Makanan`, `CatatanSisa`) dideklarasikan dengan modifier `private` atau `protected` dan diakses melalui method **Getter** dan **Setter** publik.
  - Contoh pada `Pengguna.java`:
    ```java
    private int id;
    private String username;
    private String passwordHash;
    private String nama;
    private String role;
    ```
- **Constructor & Constructor Overloading:**
  - Class `Makanan` dan `CatatanSisa` memiliki beberapa konstruktor (*default constructor*, konstruktor input baru tanpa ID, dan konstruktor lengkap dengan ID dari database).

---

### 6. Modul 6: Object-Oriented Programming II (Inheritance & Polymorphism)
- **Inheritance (Pewarisan):**
  - `public class CatatanSisa extends Makanan` — `CatatanSisa` mewarisi atribut dan perilaku dari superclass `Makanan` (`namaMakanan`, `kategoriId`, `namaKategori`, `totalBeratSisa`).
  - `public class adminpanel extends JPanel`, `public class DashboardFrame extends JFrame`, dan `public static class GrafikBarPanel extends RoundedCardPanel`.
- **Polymorphism (*Method Overriding*):**
  - `CatatanSisa` melakukan `@Override` terhadap method `getRingkasanInfo()` milik superclass `Makanan`:
    ```java
    // Di superclass Makanan.java:
    public String getRingkasanInfo() {
        return String.format("%s [%s] - Total: %.1f g (%d pencatatan)", ...);
    }

    // Di subclass CatatanSisa.java:
    @Override
    public String getRingkasanInfo() {
        return String.format("#%d | %s | %s (%s) | %.1f gram | Penyebab: %s", ...);
    }
    ```
  - Komponen kustom di `UIStyle.java` dan `DashboardFrame.java` melakukan `@Override protected void paintComponent(Graphics g)` untuk menggambar kartu bersudut membulat dan grafik batang horizontal dengan `Graphics2D`.

---

### 7. Modul 7: Algoritma Searching & Sorting
- **Searching (`SearchingService.java`):**
  1. **Linear Search Multi-Kriteria** (`cariMakanan`): Mencari catatan berdasarkan kombinasi kata kunci nama makanan, kategori, penyebab, dan rentang tanggal.
  2. **Binary Search** (`cariBerdasarkanIdBinarySearch`): Mencari catatan sisa makanan secara cepat berdasarkan `ID` setelah data diurutkan menaik.
- **Sorting (`SortingService.java`):**
  - Menggunakan algoritma **Selection Sort** untuk mengurutkan:
    1. Catatan sisa berdasarkan berat sisa terbesar ke terkecil (`urutkanPemborosan`).
    2. Jenis makanan berdasarkan frekuensi pencatatan terbanyak (`urutkanBerdasarkanJumlahPencatatan`).
    3. Array paralel kategori dengan tingkat pemborosan tertinggi (`urutkanKategoriTertinggi`).

---

### 8. Modul 8: Graphical User Interface (GUI Java Swing) & Database SQLite
- **GUI Java Swing Modern:**
  - Menggunakan `CardLayout` pada `DashboardFrame` untuk berpindah antar 6 halaman (**Dashboard Utama**, **Input Sisa Makanan**, **Manajemen Data**, **Analisis Pemborosan**, **Laporan Evaluasi**, dan **Panel Admin**) tanpa membuka banyak jendela terpisah.
  - Menggunakan komponen `JTable`, `DefaultTableModel`, `JPasswordField`, `JTextField`, `JComboBox`, `JCheckBox`, `JRadioButton`, dan custom `Graphics2D` chart.
- **Persistensi Database SQLite (`DatabaseConnection.java`):**
  - Menyimpan data secara permanen pada file `pedulipangan.db` menggunakan 3 tabel berelasi (`pengguna`, `kategori`, `catatan_sisa`) dengan `FOREIGN KEY` dan `PreparedStatement` untuk mencegah SQL Injection.
