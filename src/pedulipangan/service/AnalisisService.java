package pedulipangan.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Makanan;

/**
 * Layanan analisis statistik pemborosan makanan.
 * Menerapkan operasi aritmatika, perulangan, percabangan, Array 1D, Array 2D, dan ArrayList.
 */
public class AnalisisService {

    private final SortingService sortingService;

    public AnalisisService() {
        this.sortingService = new SortingService();
    }

    /**
     * Menghitung total seluruh berat sisa makanan (dalam gram) menggunakan enhanced-for loop.
     */
    public double hitungTotalSisa(ArrayList<CatatanSisa> daftarCatatan) {
        if (daftarCatatan == null || daftarCatatan.isEmpty()) {
            return 0.0;
        }
        double totalBerat = 0.0;
        for (CatatanSisa catatan : daftarCatatan) {
            totalBerat += catatan.getBeratSisa();
        }
        return totalBerat;
    }

    /**
     * Menghitung rata-rata berat sisa makanan per pencatatan (operasi aritmatika).
     */
    public double hitungRataRataSisa(ArrayList<CatatanSisa> daftarCatatan) {
        if (daftarCatatan == null || daftarCatatan.isEmpty()) {
            return 0.0;
        }
        double total = hitungTotalSisa(daftarCatatan);
        return total / daftarCatatan.size();
    }

    /**
     * Menghitung persentase suatu nilai terhadap nilai total (operasi aritmatika).
     */
    public double hitungPersentase(double nilaiBagian, double nilaiTotal) {
        if (nilaiTotal <= 0.0) {
            return 0.0;
        }
        return (nilaiBagian / nilaiTotal) * 100.0;
    }

    /**
     * Mengelompokkan catatan sisa makanan berdasarkan nama makanan ke dalam ArrayList<Makanan>.
     */
    public ArrayList<Makanan> kelompokkanPerJenisMakanan(ArrayList<CatatanSisa> daftarCatatan) {
        ArrayList<Makanan> daftarRekap = new ArrayList<>();
        if (daftarCatatan == null || daftarCatatan.isEmpty()) {
            return daftarRekap;
        }

        for (CatatanSisa catatan : daftarCatatan) {
            String nama = catatan.getNamaMakanan() != null ? catatan.getNamaMakanan().trim() : "Tanpa Nama";
            Makanan ditemukan = null;

            for (int i = 0; i < daftarRekap.size(); i++) {
                if (daftarRekap.get(i).getNamaMakanan().equalsIgnoreCase(nama)) {
                    ditemukan = daftarRekap.get(i);
                    break;
                }
            }

            if (ditemukan == null) {
                Makanan baru = new Makanan(
                        nama,
                        catatan.getKategoriId(),
                        catatan.getNamaKategori(),
                        catatan.getBeratSisa(),
                        1
                );
                daftarRekap.add(baru);
            } else {
                ditemukan.tambahAkumulasiBerat(catatan.getBeratSisa());
            }
        }
        return daftarRekap;
    }

    /**
     * Mengidentifikasi jenis makanan dengan total berat sisa tertinggi.
     */
    public Makanan identifikasiMakananSisaTertinggi(ArrayList<CatatanSisa> daftarCatatan) {
        ArrayList<Makanan> rekap = kelompokkanPerJenisMakanan(daftarCatatan);
        if (rekap.isEmpty()) {
            return null;
        }
        ArrayList<Makanan> terurut = sortingService.urutkanMakananBerdasarkanTotalBerat(rekap);
        return terurut.get(0);
    }

    /**
     * Menghitung total berat sisa makanan untuk setiap kategori.
     */
    public Map<String, Double> hitungBeratPerKategori(ArrayList<CatatanSisa> daftarCatatan) {
        Map<String, Double> petaKategori = new LinkedHashMap<>();
        for (int i = 0; i < DatabaseConnection.KATEGORI_DEFAULT.length; i++) {
            petaKategori.put(DatabaseConnection.KATEGORI_DEFAULT[i], 0.0);
        }

        if (daftarCatatan != null) {
            for (CatatanSisa catatan : daftarCatatan) {
                String kat = catatan.getNamaKategori() != null ? catatan.getNamaKategori() : "Lainnya";
                double saatIni = petaKategori.containsKey(kat) ? petaKategori.get(kat) : 0.0;
                petaKategori.put(kat, saatIni + catatan.getBeratSisa());
            }
        }
        return petaKategori;
    }

    /**
     * Menghitung persentase pemborosan untuk setiap kategori makanan.
     */
    public Map<String, Double> hitungPersentasePerKategori(ArrayList<CatatanSisa> daftarCatatan) {
        Map<String, Double> beratPerKat = hitungBeratPerKategori(daftarCatatan);
        double totalSeluruh = hitungTotalSisa(daftarCatatan);
        Map<String, Double> persenPerKat = new LinkedHashMap<>();

        for (Map.Entry<String, Double> entry : beratPerKat.entrySet()) {
            double persen = hitungPersentase(entry.getValue(), totalSeluruh);
            persenPerKat.put(entry.getKey(), persen);
        }
        return persenPerKat;
    }

    /**
     * Menghitung total berat sisa makanan untuk setiap penyebab pemborosan.
     */
    public Map<String, Double> hitungBeratPerPenyebab(ArrayList<CatatanSisa> daftarCatatan) {
        Map<String, Double> petaPenyebab = new LinkedHashMap<>();
        for (int i = 0; i < DatabaseConnection.PENYEBAB_DEFAULT.length; i++) {
            petaPenyebab.put(DatabaseConnection.PENYEBAB_DEFAULT[i], 0.0);
        }

        if (daftarCatatan != null) {
            for (CatatanSisa catatan : daftarCatatan) {
                String sebab = catatan.getPenyebab() != null ? catatan.getPenyebab() : "Tidak diketahui";
                double saatIni = petaPenyebab.containsKey(sebab) ? petaPenyebab.get(sebab) : 0.0;
                petaPenyebab.put(sebab, saatIni + catatan.getBeratSisa());
            }
        }
        return petaPenyebab;
    }

    /**
     * Menghitung persentase untuk setiap penyebab pemborosan makanan.
     */
    public Map<String, Double> hitungPersentasePerPenyebab(ArrayList<CatatanSisa> daftarCatatan) {
        Map<String, Double> beratPerSebab = hitungBeratPerPenyebab(daftarCatatan);
        double totalSeluruh = hitungTotalSisa(daftarCatatan);
        Map<String, Double> persenPerSebab = new LinkedHashMap<>();

        for (Map.Entry<String, Double> entry : beratPerSebab.entrySet()) {
            double persen = hitungPersentase(entry.getValue(), totalSeluruh);
            persenPerSebab.put(entry.getKey(), persen);
        }
        return persenPerSebab;
    }

    /**
     * Mengidentifikasi penyebab pemborosan paling dominan berdasarkan total berat sisa.
     */
    public String identifikasiPenyebabDominan(ArrayList<CatatanSisa> daftarCatatan) {
        if (daftarCatatan == null || daftarCatatan.isEmpty()) {
            return "-";
        }
        Map<String, Double> beratPerSebab = hitungBeratPerPenyebab(daftarCatatan);
        String penyebabDominan = "-";
        double beratMaks = -1.0;

        for (Map.Entry<String, Double> entry : beratPerSebab.entrySet()) {
            if (entry.getValue() > beratMaks && entry.getValue() > 0) {
                beratMaks = entry.getValue();
                penyebabDominan = entry.getKey();
            }
        }
        return penyebabDominan;
    }

    /**
     * Menghasilkan matriks Array 2 Dimensi (double[][]) untuk rekapitulasi berat sisa makanan
     * berdasarkan Kategori (baris) dan Periode Hari (kolom).
     *
     * Baris i = indeks kategori pada DatabaseConnection.KATEGORI_DEFAULT (0..4)
     * Kolom j = hari ke-j dari (tanggalAcuan - (jumlahHari - 1)) s/d tanggalAcuan
     */
    public double[][] buatMatriksRekapKategoriPeriode(ArrayList<CatatanSisa> daftarCatatan,
                                                      LocalDate tanggalAcuan,
                                                      int jumlahHari) {
        int jmlKategori = DatabaseConnection.KATEGORI_DEFAULT.length;
        int kolomHari = Math.max(1, jumlahHari);
        double[][] matriks2D = new double[jmlKategori][kolomHari];

        if (daftarCatatan == null || tanggalAcuan == null) {
            return matriks2D;
        }

        LocalDate tanggalAwal = tanggalAcuan.minusDays(kolomHari - 1);

        for (int idx = 0; idx < daftarCatatan.size(); idx++) {
            CatatanSisa c = daftarCatatan.get(idx);
            LocalDate tgl = c.getTanggalPencatatan();
            if (tgl == null || tgl.isBefore(tanggalAwal) || tgl.isAfter(tanggalAcuan)) {
                continue;
            }

            // Hitung indeks kolom periode hari
            int indeksHari = (int) (tgl.toEpochDay() - tanggalAwal.toEpochDay());
            if (indeksHari < 0 || indeksHari >= kolomHari) {
                continue;
            }

            // Hitung indeks baris kategori
            int indeksKat = -1;
            for (int k = 0; k < jmlKategori; k++) {
                if (DatabaseConnection.KATEGORI_DEFAULT[k].equalsIgnoreCase(c.getNamaKategori())) {
                    indeksKat = k;
                    break;
                }
            }
            if (indeksKat == -1) {
                indeksKat = jmlKategori - 1; // Lainnya
            }

            matriks2D[indeksKat][indeksHari] += c.getBeratSisa();
        }

        return matriks2D;
    }

    /**
     * Menentukan kondisi status evaluasi pemborosan menggunakan percabangan if-else.
     */
    public String tentukanStatusEvaluasi(double totalBeratGram) {
        if (totalBeratGram <= 0) {
            return "TIDAK ADA SISA (Sangat Baik)";
        } else if (totalBeratGram < 1000.0) {
            return "RENDAH (Terkendali)";
        } else if (totalBeratGram <= 2500.0) {
            return "SEDANG (Perlu Pemantauan)";
        } else {
            return "TINGGI (Kritis - Perlu Evaluasi Menu/Porsi)";
        }
    }

    /**
     * Menghasilkan rekomendasi tindakan pengelola kantin berdasarkan penyebab dominan
     * menggunakan percabangan switch-case.
     */
    public String berikanRekomendasiTindakan(String penyebabDominan, String makananTertinggi) {
        String namaMakanan = (makananTertinggi != null && !makananTertinggi.isEmpty())
                ? makananTertinggi : "menu utama";

        if (penyebabDominan == null) {
            return "Lakukan pemantauan rutin terhadap porsi dan kualitas sajian kantin.";
        }

        switch (penyebabDominan) {
            case "Porsi terlalu banyak":
                return "Sediakan opsi porsi setengah (1/2 porsi) atau kurangi takaran saji standar untuk "
                        + namaMakanan + " sebesar 15-20%.";
            case "Tidak sesuai selera":
                return "Evaluasi bumbu dan resep " + namaMakanan
                        + " serta lakukan survei singkat preferensi rasa mahasiswa.";
            case "Makanan kurang disukai":
                return "Kurangi jumlah produksi harian " + namaMakanan
                        + " atau ganti dengan variasi menu alternatif yang lebih diminati.";
            case "Kualitas makanan menurun":
                return "Periksa suhu penyimpanan, waktu masak, dan kesegaran bahan untuk "
                        + namaMakanan + " agar tetap layak hingga jam makan siang berakhir.";
            case "Penyebab lainnya":
                return "Lakukan observasi langsung di area pengembalian piring untuk mengetahui kendala spesifik pada "
                        + namaMakanan + ".";
            case "Tidak diketahui":
            default:
                return "Arahkan petugas kantin untuk menanyakan alasan singkat kepada konsumen saat mengembalikan sisa "
                        + namaMakanan + ".";
        }
    }
}
