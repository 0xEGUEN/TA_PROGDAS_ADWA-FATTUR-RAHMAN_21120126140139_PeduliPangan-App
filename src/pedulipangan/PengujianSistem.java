package pedulipangan;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Kategori;
import pedulipangan.model.Makanan;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AnalisisService;
import pedulipangan.service.AuthService;
import pedulipangan.service.LaporanService;
import pedulipangan.service.MakananService;
import pedulipangan.service.SearchingService;
import pedulipangan.service.SortingService;

/**
 * Suite Pengujian Otomatis Tahap 4 untuk memverifikasi seluruh kebutuhan fungsional,
 * algoritma, operasi aritmatika, database SQLite, dan laporan aplikasi PeduliPangan.
 */
public class PengujianSistem {

    private static int totalUji = 0;
    private static int ujiLulus = 0;

    private static void verifikasi(String namaUji, boolean kondisi, String detail) {
        totalUji++;
        if (kondisi) {
            ujiLulus++;
            System.out.printf("[LULUS] %-48s | %s%n", namaUji, detail);
        } else {
            System.out.printf("[GAGAL] %-48s | %s%n", namaUji, detail);
            throw new AssertionError("Pengujian gagal pada: " + namaUji + " -> " + detail);
        }
    }

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("             TAHAP 4: PENGUJIAN SISTEM EVALUASI PEMBOROSAN PEDULIPANGAN             ");
        System.out.println("====================================================================================");

        // Gunakan database utama untuk memastikan pedulipangan.db terinisialisasi dengan baik,
        // lalu gunakan database uji khusus untuk memverifikasi akurasi perhitungan matematis.
        DatabaseConnection.initializeDatabase();

        File dbUtama = new File("pedulipangan.db");
        verifikasi("0. Inisialisasi Database Utama SQLite", dbUtama.exists() && dbUtama.length() > 0,
                "File pedulipangan.db terbentuk (" + dbUtama.length() + " bytes)");

        // Buat database pengujian terisolasi agar pengujian perhitungan dapat diverifikasi eksak
        File dbTestFile = new File("pedulipangan_test.db");
        if (dbTestFile.exists()) {
            dbTestFile.delete();
        }
        DatabaseConnection.setDatabaseUrl("jdbc:sqlite:pedulipangan_test.db");
        DatabaseConnection.initializeDatabase();

        AuthService authService = new AuthService();
        MakananService makananService = new MakananService();
        SearchingService searchingService = new SearchingService();
        SortingService sortingService = new SortingService();
        AnalisisService analisisService = new AnalisisService();
        LaporanService laporanService = new LaporanService();

        // -------------------------------------------------------------------------
        // 1. UJI LOGIN & AUTENTIKASI
        // -------------------------------------------------------------------------
        System.out.println("\n--- 1. Pengujian Login & Autentikasi ---");
        Pengguna admin = authService.login("admin", "admin123");
        verifikasi("1.1 Login Pengelola Valid (admin)",
                admin != null && admin.isPengelola(),
                "Berhasil login sebagai: " + (admin != null ? admin.getNama() : "null"));

        Pengguna petugas = authService.login("petugas", "petugas123");
        verifikasi("1.2 Login Petugas Valid (petugas)",
                petugas != null && !petugas.isPengelola(),
                "Berhasil login sebagai: " + (petugas != null ? petugas.getNama() : "null"));

        Pengguna gagalPass = authService.login("admin", "salahpassword");
        verifikasi("1.3 Tolak Password Salah", gagalPass == null, "Password salah ditolak dengan benar");

        Pengguna gagalKosong = authService.login("", "");
        verifikasi("1.4 Tolak Username/Password Kosong", gagalKosong == null, "Input kosong ditolak");

        authService.logout();
        verifikasi("1.5 Mekanisme Logout", !AuthService.isSudahLogin(), "Sesi pengguna berhasil dihapus");

        // -------------------------------------------------------------------------
        // 2. UJI VALIDASI INPUT
        // -------------------------------------------------------------------------
        System.out.println("\n--- 2. Pengujian Validasi Input ---");
        LocalDate hariIni = LocalDate.now();
        String errNamaKosong = makananService.validasiCatatan("", 1, 250.0, "Porsi terlalu banyak", hariIni);
        verifikasi("2.1 Validasi Nama Makanan Kosong", errNamaKosong != null, "Pesan: " + errNamaKosong);

        String errBeratNol = makananService.validasiCatatan("Nasi Putih", 1, 0.0, "Porsi terlalu banyak", hariIni);
        verifikasi("2.2 Validasi Berat <= 0 Gram", errBeratNol != null, "Pesan: " + errBeratNol);

        String errBeratNegatif = makananService.validasiCatatan("Nasi Putih", 1, -150.0, "Porsi terlalu banyak", hariIni);
        verifikasi("2.3 Validasi Berat Negatif", errBeratNegatif != null, "Pesan: " + errBeratNegatif);

        String errTanggalMasaDepan = makananService.validasiCatatan("Nasi Putih", 1, 200.0, "Porsi terlalu banyak", hariIni.plusDays(5));
        verifikasi("2.4 Validasi Tanggal Masa Depan", errTanggalMasaDepan != null, "Pesan: " + errTanggalMasaDepan);

        String validOk = makananService.validasiCatatan("Nasi Putih", 1, 350.0, "Porsi terlalu banyak", hariIni);
        verifikasi("2.5 Input Valid Diterima", validOk == null, "Tidak ada pesan kesalahan");

        // -------------------------------------------------------------------------
        // 3. UJI CRUD DATABASE SQLITE
        // -------------------------------------------------------------------------
        System.out.println("\n--- 3. Pengujian CRUD Database SQLite ---");
        ArrayList<Kategori> daftarKategori = makananService.ambilSemuaKategori();
        verifikasi("3.1 Ambil Daftar Kategori", daftarKategori.size() == 5,
                "Jumlah kategori: " + daftarKategori.size());

        // Bersihkan data seeding pada db_test untuk menguji perhitungan eksak dengan dataset terkontrol
        ArrayList<CatatanSisa> dataAwalSeed = makananService.ambilSemuaCatatan();
        for (CatatanSisa c : dataAwalSeed) {
            makananService.hapusCatatan(c.getId());
        }
        verifikasi("3.2 Bersihkan Tabel Uji untuk Dataset Eksak",
                makananService.ambilSemuaCatatan().isEmpty(), "Tabel catatan_sisa kosong");

        // Tambah 4 catatan uji dengan angka eksak:
        // 1) Nasi Putih (Nasi=1): 600 g, Porsi terlalu banyak, Hari Ini
        // 2) Sayur Capcay (Sayuran=3): 400 g, Makanan kurang disukai, Hari Ini
        // 3) Ayam Goreng (Lauk=2): 300 g, Tidak sesuai selera, Kemarin (H-1)
        // 4) Nasi Putih (Nasi=1): 700 g, Porsi terlalu banyak, Kemarin (H-1)
        // Total = 2000.0 gram, Rata-rata = 500.0 gram
        // Kategori: Nasi = 1300g (65.0%), Sayuran = 400g (20.0%), Lauk = 300g (15.0%)
        // Penyebab: Porsi terlalu banyak = 1300g (65.0%), Makanan kurang disukai = 400g (20.0%), Tidak sesuai selera = 300g (15.0%)
        CatatanSisa c1 = new CatatanSisa("Nasi Putih", 1, "Nasi", 600.0, "Porsi terlalu banyak", hariIni);
        CatatanSisa c2 = new CatatanSisa("Sayur Capcay", 3, "Sayuran", 400.0, "Makanan kurang disukai", hariIni);
        CatatanSisa c3 = new CatatanSisa("Ayam Goreng", 2, "Lauk", 300.0, "Tidak sesuai selera", hariIni.minusDays(1));
        CatatanSisa c4 = new CatatanSisa("Nasi Putih", 1, "Nasi", 700.0, "Porsi terlalu banyak", hariIni.minusDays(1));
        CatatanSisa c5Sementara = new CatatanSisa("Semangka", 4, "Buah", 150.0, "Kualitas makanan menurun", hariIni);

        boolean ok1 = makananService.tambahCatatan(c1);
        boolean ok2 = makananService.tambahCatatan(c2);
        boolean ok3 = makananService.tambahCatatan(c3);
        boolean ok4 = makananService.tambahCatatan(c4);
        boolean ok5 = makananService.tambahCatatan(c5Sementara);

        verifikasi("3.3 Tambah Catatan Baru (INSERT)",
                ok1 && ok2 && ok3 && ok4 && ok5 && c1.getId() > 0,
                "5 catatan berhasil disimpan, ID c1=" + c1.getId());

        // Uji Update pada c5Sementara
        c5Sementara.setBeratSisa(250.0);
        c5Sementara.setNamaMakanan("Semangka Merah");
        boolean okUpdate = makananService.perbaruiCatatan(c5Sementara);
        CatatanSisa cekUpdate = searchingService.cariBerdasarkanIdBinarySearch(
                makananService.ambilSemuaCatatan(), c5Sementara.getId());
        verifikasi("3.4 Edit Catatan (UPDATE)",
                okUpdate && cekUpdate != null && Math.abs(cekUpdate.getBeratSisa() - 250.0) < 0.001,
                "Berat diperbarui menjadi " + (cekUpdate != null ? cekUpdate.getBeratSisa() : 0) + " g");

        // Uji Delete pada c5Sementara sehingga tersisa 4 catatan eksak (Total 2000 g)
        boolean okDelete = makananService.hapusCatatan(c5Sementara.getId());
        ArrayList<CatatanSisa> dataUji = makananService.ambilSemuaCatatan();
        verifikasi("3.5 Hapus Catatan (DELETE)",
                okDelete && dataUji.size() == 4,
                "Sisa catatan aktif: " + dataUji.size());

        // -------------------------------------------------------------------------
        // 4. UJI ALGORITMA SEARCHING
        // -------------------------------------------------------------------------
        System.out.println("\n--- 4. Pengujian Algoritma Searching ---");
        ArrayList<CatatanSisa> cariNama = searchingService.cariBerdasarkanNama(dataUji, "nasi");
        verifikasi("4.1 Cari Berdasarkan Nama Makanan ('nasi')",
                cariNama.size() == 2, "Ditemukan " + cariNama.size() + " catatan Nasi Putih");

        ArrayList<CatatanSisa> cariKat = searchingService.cariBerdasarkanKategori(dataUji, "Sayuran");
        verifikasi("4.2 Cari Berdasarkan Kategori ('Sayuran')",
                cariKat.size() == 1 && "Sayur Capcay".equals(cariKat.get(0).getNamaMakanan()),
                "Ditemukan: " + cariKat.get(0).getNamaMakanan());

        ArrayList<CatatanSisa> cariTgl = searchingService.cariBerdasarkanTanggal(dataUji, hariIni);
        verifikasi("4.3 Cari Berdasarkan Tanggal Hari Ini",
                cariTgl.size() == 2, "Ditemukan " + cariTgl.size() + " catatan pada " + hariIni);

        ArrayList<CatatanSisa> cariSebab = searchingService.cariBerdasarkanPenyebab(dataUji, "Tidak sesuai selera");
        verifikasi("4.4 Cari Berdasarkan Penyebab",
                cariSebab.size() == 1 && "Ayam Goreng".equals(cariSebab.get(0).getNamaMakanan()),
                "Ditemukan: " + cariSebab.get(0).getNamaMakanan());

        CatatanSisa hasilBinary = searchingService.cariBerdasarkanIdBinarySearch(dataUji, c3.getId());
        verifikasi("4.5 Binary Search Berdasarkan ID",
                hasilBinary != null && hasilBinary.getId() == c3.getId(),
                "Ditemukan ID #" + c3.getId() + " (" + (hasilBinary != null ? hasilBinary.getNamaMakanan() : "-") + ")");

        ArrayList<CatatanSisa> cariBeratKecilKeBesar = searchingService.cariBerdasarkanBeratTerkecilKeBesar(dataUji, 300.0, 650.0);
        boolean urutKecilKeBesarOk = cariBeratKecilKeBesar.size() == 3
                && cariBeratKecilKeBesar.get(0).getBeratSisa() == 300.0
                && cariBeratKecilKeBesar.get(1).getBeratSisa() == 400.0
                && cariBeratKecilKeBesar.get(2).getBeratSisa() == 600.0;
        verifikasi("4.6 Filter & Search Berat Sisa Terkecil ke Terbesar",
                urutKecilKeBesarOk,
                String.format("Urutan (300-650g): %.0fg -> %.0fg -> %.0fg",
                        cariBeratKecilKeBesar.get(0).getBeratSisa(),
                        cariBeratKecilKeBesar.get(1).getBeratSisa(),
                        cariBeratKecilKeBesar.get(2).getBeratSisa()));

        // -------------------------------------------------------------------------
        // 5. UJI ALGORITMA SORTING
        // -------------------------------------------------------------------------
        System.out.println("\n--- 5. Pengujian Algoritma Sorting ---");
        ArrayList<CatatanSisa> urutBeratDesc = sortingService.urutkanPemborosan(dataUji);
        boolean urutanBeratBenar = urutBeratDesc.size() == 4
                && urutBeratDesc.get(0).getBeratSisa() == 700.0
                && urutBeratDesc.get(1).getBeratSisa() == 600.0
                && urutBeratDesc.get(2).getBeratSisa() == 400.0
                && urutBeratDesc.get(3).getBeratSisa() == 300.0;
        verifikasi("5.1 Sorting Berat Sisa Terbesar ke Terkecil",
                urutanBeratBenar,
                String.format("Urutan: %.0fg > %.0fg > %.0fg > %.0fg",
                        urutBeratDesc.get(0).getBeratSisa(),
                        urutBeratDesc.get(1).getBeratSisa(),
                        urutBeratDesc.get(2).getBeratSisa(),
                        urutBeratDesc.get(3).getBeratSisa()));

        ArrayList<Makanan> rekapMakanan = analisisService.kelompokkanPerJenisMakanan(dataUji);
        ArrayList<Makanan> urutFrekuensi = sortingService.urutkanBerdasarkanJumlahPencatatan(rekapMakanan);
        verifikasi("5.2 Sorting Jumlah Pencatatan Terbanyak",
                !urutFrekuensi.isEmpty()
                && "Nasi Putih".equals(urutFrekuensi.get(0).getNamaMakanan())
                && urutFrekuensi.get(0).getJumlahPencatatan() == 2,
                "Peringkat 1: " + urutFrekuensi.get(0).getRingkasanInfo());

        String[] katArr = {"Lauk", "Nasi", "Sayuran"};
        double[] beratArr = {300.0, 1300.0, 400.0};
        sortingService.urutkanKategoriTertinggi(katArr, beratArr);
        verifikasi("5.3 Sorting Kategori Tingkat Pemborosan Tertinggi",
                "Nasi".equals(katArr[0]) && "Sayuran".equals(katArr[1]) && "Lauk".equals(katArr[2]),
                String.format("Urutan Kategori: %s (%.0fg) > %s (%.0fg) > %s (%.0fg)",
                        katArr[0], beratArr[0], katArr[1], beratArr[1], katArr[2], beratArr[2]));

        // -------------------------------------------------------------------------
        // 6. UJI OPERASI ARITMATIKA, PERSENTASE & MATRIKS 2D
        // -------------------------------------------------------------------------
        System.out.println("\n--- 6. Pengujian Perhitungan Total, Rata-rata, Persentase & Matriks 2D ---");
        double totalBerat = analisisService.hitungTotalSisa(dataUji);
        verifikasi("6.1 Perhitungan Total Berat Sisa",
                Math.abs(totalBerat - 2000.0) < 0.001,
                String.format("Total = %.2f gram (Ekspektasi: 2000.00 gram)", totalBerat));

        double rataRata = analisisService.hitungRataRataSisa(dataUji);
        verifikasi("6.2 Perhitungan Rata-rata Berat Sisa",
                Math.abs(rataRata - 500.0) < 0.001,
                String.format("Rata-rata = %.2f gram (Ekspektasi: 500.00 gram)", rataRata));

        Map<String, Double> persenKat = analisisService.hitungPersentasePerKategori(dataUji);
        verifikasi("6.3 Perhitungan Persentase Kategori",
                Math.abs(persenKat.get("Nasi") - 65.0) < 0.001
                && Math.abs(persenKat.get("Sayuran") - 20.0) < 0.001
                && Math.abs(persenKat.get("Lauk") - 15.0) < 0.001,
                String.format("Nasi=%.1f%%, Sayuran=%.1f%%, Lauk=%.1f%%",
                        persenKat.get("Nasi"), persenKat.get("Sayuran"), persenKat.get("Lauk")));

        Map<String, Double> persenSebab = analisisService.hitungPersentasePerPenyebab(dataUji);
        verifikasi("6.4 Perhitungan Persentase Penyebab",
                Math.abs(persenSebab.get("Porsi terlalu banyak") - 65.0) < 0.001
                && Math.abs(persenSebab.get("Makanan kurang disukai") - 20.0) < 0.001
                && Math.abs(persenSebab.get("Tidak sesuai selera") - 15.0) < 0.001,
                String.format("Porsi=%.1f%%, Kurang disukai=%.1f%%, Selera=%.1f%%",
                        persenSebab.get("Porsi terlalu banyak"),
                        persenSebab.get("Makanan kurang disukai"),
                        persenSebab.get("Tidak sesuai selera")));

        Makanan tertinggi = analisisService.identifikasiMakananSisaTertinggi(dataUji);
        String sebabDominan = analisisService.identifikasiPenyebabDominan(dataUji);
        verifikasi("6.5 Identifikasi Makanan Tertinggi & Penyebab Dominan",
                tertinggi != null && "Nasi Putih".equals(tertinggi.getNamaMakanan())
                && Math.abs(tertinggi.getTotalBeratSisa() - 1300.0) < 0.001
                && "Porsi terlalu banyak".equals(sebabDominan),
                "Tertinggi: " + tertinggi.getNamaMakanan() + " (1300g), Penyebab: " + sebabDominan);

        double[][] matriks2D = analisisService.buatMatriksRekapKategoriPeriode(dataUji, hariIni, 7);
        // Indeks kategori 0 = Nasi; kolom 5 = H-1 (700g), kolom 6 = Hari Ini (600g)
        verifikasi("6.6 Matriks Array 2D (Kategori x 7 Hari)",
                Math.abs(matriks2D[0][5] - 700.0) < 0.001 && Math.abs(matriks2D[0][6] - 600.0) < 0.001,
                String.format("Matriks Nasi[H-1]=%.0fg, Nasi[Hari Ini]=%.0fg", matriks2D[0][5], matriks2D[0][6]));

        // -------------------------------------------------------------------------
        // 7. UJI LAPORAN HARIAN, MINGGUAN, BULANAN & EKSPOR
        // -------------------------------------------------------------------------
        System.out.println("\n--- 7. Pengujian Laporan & Ekspor File ---");
        ArrayList<CatatanSisa> lapHarian = laporanService.filterBerdasarkanPeriode(dataUji, "HARIAN", hariIni);
        ArrayList<CatatanSisa> lapMingguan = laporanService.filterBerdasarkanPeriode(dataUji, "MINGGUAN", hariIni);
        ArrayList<CatatanSisa> lapBulanan = laporanService.filterBerdasarkanPeriode(dataUji, "BULANAN", hariIni);

        verifikasi("7.1 Filter Laporan Harian & Mingguan",
                lapHarian.size() == 2 && lapMingguan.size() == 4 && lapBulanan.size() >= 2,
                String.format("Harian=%d catatan (1000g), Mingguan=%d catatan (2000g)",
                        lapHarian.size(), lapMingguan.size()));

        String teksLaporan = laporanService.buatLaporan(lapMingguan, "MINGGUAN", hariIni);
        verifikasi("7.2 Pembuatan Dokumen Teks Laporan",
                teksLaporan.contains("2,000.00") || teksLaporan.contains("2.000,00") || teksLaporan.contains("Nasi Putih"),
                "Dokumen laporan terbentuk (" + teksLaporan.length() + " karakter)");

        File csvOut = new File("build/test_laporan.csv");
        File txtOut = new File("build/test_laporan.txt");
        boolean csvOk = laporanService.eksporKeCSV(lapMingguan, csvOut);
        boolean txtOk = laporanService.eksporKeTXT(teksLaporan, txtOut);
        verifikasi("7.3 Ekspor Laporan ke CSV dan TXT",
                csvOk && txtOk && csvOut.exists() && txtOut.exists(),
                "CSV (" + csvOut.length() + " B) & TXT (" + txtOut.length() + " B) berhasil diekspor");

        // -------------------------------------------------------------------------
        // 8. UJI PANEL ADMIN: MANAJEMEN AKUN, PASSWORD LOGIN & MASTER KATEGORI
        // -------------------------------------------------------------------------
        System.out.println("\n--- 8. Pengujian Fitur Admin (Akun, Password Login & Kategori) ---");
        boolean tambahUserOk = authService.tambahPengguna("petugas2", "rahasia123", "Andi Wijaya", "PETUGAS");
        Pengguna loginUserBaru = authService.login("petugas2", "rahasia123");
        verifikasi("8.1 Tambah Akun Baru & Login",
                tambahUserOk && loginUserBaru != null && "Andi Wijaya".equals(loginUserBaru.getNama()),
                "Akun baru 'petugas2' berhasil dibuat dan login");

        boolean gantiPassSendiriOk = authService.gantiPasswordDenganVerifikasi(
                loginUserBaru.getId(), "rahasia123", "passbaru456"
        );
        Pengguna loginPassLamaGagal = authService.login("petugas2", "rahasia123");
        Pengguna loginPassBaruSukses = authService.login("petugas2", "passbaru456");
        verifikasi("8.2 Ganti Password Login dengan Verifikasi",
                gantiPassSendiriOk && loginPassLamaGagal == null && loginPassBaruSukses != null,
                "Password lama ditolak & password baru ('passbaru456') diterima");

        boolean resetPassAdminOk = authService.ubahPasswordPengguna(loginUserBaru.getId(), "reset789");
        Pengguna loginResetSukses = authService.login("petugas2", "reset789");
        verifikasi("8.3 Reset Password Login oleh Admin",
                resetPassAdminOk && loginResetSukses != null,
                "Password berhasil di-reset menjadi 'reset789'");

        authService.login("admin", "admin123");
        boolean hapusUserBaruOk = authService.hapusPengguna(loginUserBaru.getId());
        verifikasi("8.4 Hapus Akun Pengguna oleh Admin",
                hapusUserBaruOk && authService.ambilSemuaPengguna().size() == 2,
                "Akun 'petugas2' berhasil dihapus");

        boolean tambahKatOk = makananService.tambahKategori("Minuman");
        verifikasi("8.5 Tambah Master Kategori Makanan",
                tambahKatOk && makananService.ambilSemuaKategori().size() == 6,
                "Kategori 'Minuman' berhasil ditambahkan");

        pedulipangan.service.MusikService musikServiceUji = new pedulipangan.service.MusikService();
        musikServiceUji.setVolumePersen(60);
        pedulipangan.view.InputFrame pInput = new pedulipangan.view.InputFrame(makananService, null);
        pedulipangan.view.DataMakananFrame pData = new pedulipangan.view.DataMakananFrame(makananService, searchingService, analisisService, null);
        pedulipangan.view.AnalisisFrame pAnalisis = new pedulipangan.view.AnalisisFrame(makananService, analisisService, sortingService);
        pedulipangan.view.LaporanFrame pLaporan = new pedulipangan.view.LaporanFrame(makananService, laporanService);
        pedulipangan.view.MusikFrame pMusik = new pedulipangan.view.MusikFrame(musikServiceUji);
        pedulipangan.view.adminpanel pAdmin = new pedulipangan.view.adminpanel(admin, authService, makananService, null);
        verifikasi("8.6 Inisialisasi Seluruh Panel GUI Swing & Musik",
                pInput != null && pData != null && pAnalisis != null && pLaporan != null
                && pMusik != null && pAdmin != null && musikServiceUji.getDaftarPutar().size() >= 5
                && musikServiceUji.getVolumePersen() == 60,
                "6 panel utama & MusikService (" + musikServiceUji.getDaftarPutar().size() + " lagu bawaan) siap");
        pMusik.hentikanTimer();
        musikServiceUji.tutup();

        // Bersihkan file sementara pengujian dan kembalikan koneksi ke pedulipangan.db
        csvOut.delete();
        txtOut.delete();
        dbTestFile.delete();
        DatabaseConnection.setDatabaseUrl("jdbc:sqlite:pedulipangan.db");

        System.out.println("====================================================================================");
        System.out.printf("HASIL AKHIR PENGUJIAN: %d / %d PENGUJIAN LULUS (100%% BERHASIL)%n", ujiLulus, totalUji);
        System.out.println("====================================================================================");
        System.exit(0);
    }
}
