# Panduan Lengkap Cara Menjalankan Aplikasi PeduliPangan

Dokumen ini menjelaskan langkah-langkah lengkap untuk mengompilasi dan menjalankan aplikasi desktop **PeduliPangan** menggunakan berbagai cara: **Script Otomatis (`.bat`)**, **Terminal (CMD / PowerShell)**, **IntelliJ IDEA**, **Apache NetBeans**, maupun **Visual Studio Code**.

---

## 1. Prasyarat Sistem (Requirements)

1. **Java Development Kit (JDK)**: Minimal **JDK 8** (kompatibel penuh dengan JDK 8, 11, 17, 21, dst.).
   - Untuk memeriksa apakah Java sudah terinstal, buka terminal (CMD/PowerShell) lalu jalankan:
     ```powershell
     java -version
     javac -version
     ```
2. **Driver SQLite JDBC**: Sudah disediakan langsung di dalam folder proyek pada `lib/sqlite-jdbc.jar` (tidak perlu mengunduh atau menginstal server database tambahan).
3. **Database SQLite (`pedulipangan.db`)**: Akan dibuat dan diisi data awal (*seeding*) secara otomatis saat aplikasi dijalankan.

---

## 2. Cara 1: Menggunakan Script Otomatis `jalankan.bat` & `jalankan_live.bat` (Windows)

### A. Mode Normal & Refresh Cepat (`jalankan.bat`)
1. Buka folder proyek `PeduliPangan-App` (atau `tugas akhir`).
2. Klik dua kali (*double-click*) file **`jalankan.bat`**, atau jalankan lewat PowerShell / CMD:
   ```powershell
   .\jalankan.bat
   ```
3. Script ini dapat dijalankan **kapan saja** (termasuk saat aplikasi sedang terbuka setelah Anda mengupdate fitur/UI) karena otomatis:
   - Mengompilasi seluruh file `.java` ke folder staging secara aman (jika ada *error* sintaks, jendela lama tidak ikut tertutup).
   - Menutup jendela `PeduliPangan` lama yang masih berjalan agar tidak menumpuk.
   - Membuka jendela aplikasi versi terbaru tanpa mengunci (*blocking*) terminal.

### B. Mode Live Auto-Reload saat Update UI / Fitur (`jalankan_live.bat`)
Jika Anda sedang mengubah desain UI atau menambahkan fitur baru dan ingin tampilan aplikasi ter-update otomatis setiap kali file `.java` disimpan:
1. Klik dua kali **`jalankan_live.bat`** atau jalankan di terminal:
   ```powershell
   .\jalankan_live.bat
   ```
   *(Atau `.\jalankan.bat live`)*
2. Aplikasi akan langsung masuk ke `DashboardFrame` dengan indikator **`LIVE RELOAD`**, memantau folder `src/`, dan setiap ada perubahan file `.java` akan otomatis mengompilasi ulang serta me-*reload* jendela tepat di menu & posisi layar terakhir yang sedang Anda lihat.

---

## 3. Cara 2: Menggunakan Terminal (PowerShell / Command Prompt / Linux / macOS)

### A. Di Windows (PowerShell / CMD)
1. Buka terminal dan arahkan ke folder proyek:
   ```powershell
   cd "c:\New folder\tugas akhir"
   ```
2. Buat folder `build` dan kompilasi seluruh kode sumber:
   ```powershell
   mkdir build -Force
   javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
   ```
3. Jalankan aplikasi utama GUI:
   ```powershell
   java -cp "build;lib/sqlite-jdbc.jar" pedulipangan.Main
   ```

### B. Di Linux / macOS
Gunakan tanda titik dua (`:`) sebagai pemisah `-cp` (*classpath*):
```bash
mkdir -p build
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
java -cp "build:lib/sqlite-jdbc.jar" pedulipangan.Main
```

---

## 4. Cara 3: Menjalankan melalui IntelliJ IDEA (Sudah Terkonfigurasi Otomatis)

Proyek ini sudah dilengkapi dengan konfigurasi native **IntelliJ IDEA** (`PeduliPangan.iml` dan folder `.idea/`) sehingga folder `src/`, library `lib/sqlite-jdbc.jar`, serta konfigurasi *Run* langsung dikenali secara otomatis:

1. Buka **IntelliJ IDEA**, klik **File -> Open...**, lalu pilih folder proyek **`PeduliPangan-App`** (`tugas akhir`).
2. Jika muncul notifikasi kuning *"Project JDK is not defined"* di bagian atas editor, klik **Setup SDK** di pojok kanan atas dan pilih JDK yang terpasang di komputer Anda (misal JDK 1.8 / 11 / 17 / 21).
3. Di pojok kanan atas toolbar IntelliJ IDEA, sudah tersedia **2 Run Configuration** siap pakai:
   - **`Jalankan PeduliPangan`** — untuk membuka aplikasi utama GUI (`pedulipangan.Main`).
   - **`Pengujian Sistem (Tahap 4)`** — untuk menjalankan 33 pengujian otomatis (`pedulipangan.PengujianSistem`).
4. Pilih **`Jalankan PeduliPangan`** lalu klik tombol hijau **Run (`▶`)** atau tekan `Shift + F10`.

*(Catatan: Jika Anda ingin memeriksa atau menambahkan library secara manual, buka **File -> Project Structure (`Ctrl + Alt + Shift + S`) -> Libraries**, di mana `sqlite-jdbc` sudah terhubung ke `lib/sqlite-jdbc.jar`).*

---

## 5. Cara 4: Menjalankan melalui Apache NetBeans

1. Buka **Apache NetBeans**, klik **File -> New Project...**.
2. Pada kategori **Java with Ant**, pilih **Java Project with Existing Sources** -> klik **Next**.
3. Isi **Project Name** (misal: `PeduliPangan`) dan tentukan folder proyek -> klik **Next**.
4. Pada bagian **Source Package Folders**, klik **Add Folder...** lalu pilih folder **`src`** -> klik **Finish**.
5. Tambahkan driver SQLite JDBC ke proyek:
   - Pada panel **Projects** di sebelah kiri, klik kanan folder **Libraries** -> pilih **Add JAR/Folder...**.
   - Pilih file **`lib/sqlite-jdbc.jar`** -> klik **Open**.
6. Klik kanan pada file **`pedulipangan.Main`** -> pilih **Run File** (`Shift + F6`).

---

## 6. Cara 5: Menjalankan melalui Visual Studio Code (VS Code)

1. Pastikan ekstensi **Extension Pack for Java** sudah terpasang di VS Code.
2. Buka folder proyek di VS Code (**File -> Open Folder...**).
3. Pada panel **Java Projects** di sidebar kiri, pastikan `lib/sqlite-jdbc.jar` terdaftar pada bagian **Referenced Libraries** (jika belum, klik ikon **`+`** pada *Referenced Libraries* dan pilih `lib/sqlite-jdbc.jar`).
4. Buka file **`src/pedulipangan/Main.java`** lalu klik tombol **Run** di atas method `main`.

---

## 7. Akun Login Aplikasi

Setelah jendela Login muncul, gunakan salah satu akun bawaan berikut:

| Peran Pengguna | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Pengelola Kantin** | `admin` | `admin123` | Akses penuh (Dashboard, Input, Edit/Hapus Data, Analisis, Laporan) |
| **Petugas Kantin** | `petugas` | `petugas123` | Akses operasional pencatatan dan pemantauan data |

---

## 8. Cara Menjalankan Pengujian Otomatis (Tahap 4)

Proyek ini dilengkapi dengan suite pengujian otomatis (`PengujianSistem.java`) yang menguji 33 skenario fungsional (Login, Validasi Input, CRUD SQLite, Linear Search, Binary Search, Selection Sort, Perhitungan Aritmatika, Matriks 2D, dan Ekspor Laporan):

```powershell
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d build src/pedulipangan/*.java src/pedulipangan/database/*.java src/pedulipangan/model/*.java src/pedulipangan/service/*.java src/pedulipangan/view/*.java
java -cp "build;lib/sqlite-jdbc.jar" pedulipangan.PengujianSistem
```

---

## 9. Solusi Kendala Umum (Troubleshooting)

1. **Pesan Error `Driver SQLite JDBC tidak ditemukan` / `ClassNotFoundException: org.sqlite.JDBC`**:
   - Pastikan parameter `-cp "build;lib/sqlite-jdbc.jar"` disertakan saat menjalankan perintah `java`, atau pastikan `lib/sqlite-jdbc.jar` sudah ditambahkan ke bagian **Libraries** di NetBeans/IntelliJ.
2. **Pesan Error `'javac' is not recognized as an internal or external command`**:
   - Pastikan lokasi folder `bin` JDK Anda sudah terdaftar di variabel `PATH` Windows, atau jalankan dari terminal bawaan IDE (IntelliJ/NetBeans/VS Code).
3. **Ingin Mereset Data ke Kondisi Awal (Seeding Default)**:
   - Tutup aplikasi, hapus file `pedulipangan.db` di folder proyek, lalu jalankan kembali aplikasi. Sistem akan otomatis membuat ulang `pedulipangan.db` beserta data contoh 7 hari terakhir.
