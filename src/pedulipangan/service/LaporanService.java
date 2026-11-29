package pedulipangan.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Makanan;

/**
 * Layanan pembuatan dan ekspor laporan evaluasi pemborosan makanan
 * (Laporan Harian, Mingguan, dan Bulanan).
 */
public class LaporanService {

    private final AnalisisService analisisService;
    private final SortingService sortingService;

    public LaporanService() {
        this.analisisService = new AnalisisService();
        this.sortingService = new SortingService();
    }

    /**
     * Memfilter daftar catatan sisa makanan berdasarkan jenis periode laporan
     * ("HARIAN", "MINGGUAN", "BULANAN") dan tanggal acuan menggunakan switch-case.
     */
    public ArrayList<CatatanSisa> filterBerdasarkanPeriode(
            ArrayList<CatatanSisa> semuaCatatan,
            String jenisPeriode,
            LocalDate tanggalAcuan) {

        ArrayList<CatatanSisa> hasilFilter = new ArrayList<>();
        if (semuaCatatan == null || semuaCatatan.isEmpty()) {
            return hasilFilter;
        }

        LocalDate acuan = (tanggalAcuan != null) ? tanggalAcuan : LocalDate.now();
        String mode = (jenisPeriode != null) ? jenisPeriode.trim().toUpperCase() : "HARIAN";

        LocalDate tanggalMulai;
        LocalDate tanggalAkhir = acuan;

        switch (mode) {
            case "HARIAN":
                tanggalMulai = acuan;
                break;
            case "MINGGUAN":
                tanggalMulai = acuan.minusDays(6);
                break;
            case "BULANAN":
                tanggalMulai = acuan.withDayOfMonth(1);
                tanggalAkhir = acuan.withDayOfMonth(acuan.lengthOfMonth());
                break;
            default:
                tanggalMulai = acuan;
                break;
        }

        for (CatatanSisa catatan : semuaCatatan) {
            LocalDate tgl = catatan.getTanggalPencatatan();
            if (tgl != null && !tgl.isBefore(tanggalMulai) && !tgl.isAfter(tanggalAkhir)) {
                hasilFilter.add(catatan);
            }
        }
        return hasilFilter;
    }

    /**
     * Menghasilkan keterangan rentang tanggal periode laporan.
     */
    public String getDeskripsiRentangPeriode(String jenisPeriode, LocalDate tanggalAcuan) {
        LocalDate acuan = (tanggalAcuan != null) ? tanggalAcuan : LocalDate.now();
        String mode = (jenisPeriode != null) ? jenisPeriode.trim().toUpperCase() : "HARIAN";

        switch (mode) {
            case "HARIAN":
                return "Harian (" + acuan.toString() + ")";
            case "MINGGUAN":
                return "Mingguan (" + acuan.minusDays(6).toString() + " s/d " + acuan.toString() + ")";
            case "BULANAN":
                LocalDate awalBulan = acuan.withDayOfMonth(1);
                LocalDate akhirBulan = acuan.withDayOfMonth(acuan.lengthOfMonth());
                return "Bulanan (" + awalBulan.toString() + " s/d " + akhirBulan.toString() + ")";
            default:
                return mode + " (" + acuan.toString() + ")";
        }
    }

    /**
     * Menyusun teks laporan evaluasi pemborosan makanan secara lengkap dan terstruktur.
     */
    public String buatLaporan(ArrayList<CatatanSisa> dataPeriode, String jenisPeriode, LocalDate tanggalAcuan) {
        StringBuilder sb = new StringBuilder();
        String deskripsiPeriode = getDeskripsiRentangPeriode(jenisPeriode, tanggalAcuan);
        String waktuCetak = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        double totalBerat = analisisService.hitungTotalSisa(dataPeriode);
        double rataRata = analisisService.hitungRataRataSisa(dataPeriode);
        int jumlahCatatan = (dataPeriode != null) ? dataPeriode.size() : 0;
        Makanan makananTertinggi = analisisService.identifikasiMakananSisaTertinggi(dataPeriode);
        String penyebabDominan = analisisService.identifikasiPenyebabDominan(dataPeriode);
        String statusEvaluasi = analisisService.tentukanStatusEvaluasi(totalBerat);
        String namaMakananTertinggi = (makananTertinggi != null)
                ? String.format("%s (%.1f g / %d kali)",
                        makananTertinggi.getNamaMakanan(),
                        makananTertinggi.getTotalBeratSisa(),
                        makananTertinggi.getJumlahPencatatan())
                : "-";
        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );

        sb.append("============================================================================\n");
        sb.append("                     LAPORAN EVALUASI PEMBOROSAN MAKANAN                    \n");
        sb.append("                        SISTEM PEDULIPANGAN - KANTIN                        \n");
        sb.append("============================================================================\n");
        sb.append(String.format("Periode Laporan      : %s\n", deskripsiPeriode));
        sb.append(String.format("Waktu Pembuatan      : %s\n", waktuCetak));
        sb.append("----------------------------------------------------------------------------\n");
        sb.append("1. RINGKASAN STATISTIK UTAMA\n");
        sb.append(String.format("   - Total Berat Sisa Makanan : %,.2f gram (%,.2f kg)\n", totalBerat, totalBerat / 1000.0));
        sb.append(String.format("   - Jumlah Pencatatan        : %d catatan\n", jumlahCatatan));
        sb.append(String.format("   - Rata-rata Berat / Catatan: %,.2f gram\n", rataRata));
        sb.append(String.format("   - Makanan Sisa Terbanyak   : %s\n", namaMakananTertinggi));
        sb.append(String.format("   - Penyebab Paling Dominan  : %s\n", penyebabDominan));
        sb.append(String.format("   - Status Evaluasi          : %s\n", statusEvaluasi));
        sb.append("----------------------------------------------------------------------------\n");

        sb.append("2. DISTRIBUSI PEMBOROSAN BERDASARKAN KATEGORI MAKANAN\n");
        Map<String, Double> beratKategori = analisisService.hitungBeratPerKategori(dataPeriode);
        Map<String, Double> persenKategori = analisisService.hitungPersentasePerKategori(dataPeriode);
        for (Map.Entry<String, Double> entry : beratKategori.entrySet()) {
            String kat = entry.getKey();
            double berat = entry.getValue();
            double persen = persenKategori.getOrDefault(kat, 0.0);
            sb.append(String.format("   - %-15s : %8.2f gram (%6.2f%%)\n", kat, berat, persen));
        }
        sb.append("----------------------------------------------------------------------------\n");

        sb.append("3. DISTRIBUSI BERDASARKAN PENYEBAB SISA KONSUMSI\n");
        Map<String, Double> beratPenyebab = analisisService.hitungBeratPerPenyebab(dataPeriode);
        Map<String, Double> persenPenyebab = analisisService.hitungPersentasePerPenyebab(dataPeriode);
        for (Map.Entry<String, Double> entry : beratPenyebab.entrySet()) {
            String sebab = entry.getKey();
            double berat = entry.getValue();
            double persen = persenPenyebab.getOrDefault(sebab, 0.0);
            sb.append(String.format("   - %-26s : %8.2f gram (%6.2f%%)\n", sebab, berat, persen));
        }
        sb.append("----------------------------------------------------------------------------\n");

        sb.append("4. REKOMENDASI KEPUTUSAN PENGELOLA KANTIN\n");
        sb.append("   ").append(rekomendasi).append("\n");
        sb.append("----------------------------------------------------------------------------\n");

        sb.append("5. RINCIAN CATATAN SISA MAKANAN (TERURUT BERAT TERBESAR KE TERKECIL)\n");
        sb.append(String.format("   %-4s | %-10s | %-20s | %-9s | %-9s | %s\n",
                "ID", "Tanggal", "Nama Makanan", "Kategori", "Berat(g)", "Penyebab"));
        sb.append("   -----+------------+----------------------+-----------+-----------+-----------------------\n");

        ArrayList<CatatanSisa> terurut = sortingService.urutkanPemborosan(dataPeriode);
        if (terurut.isEmpty()) {
            sb.append("   (Tidak ada catatan sisa makanan pada periode ini)\n");
        } else {
            for (CatatanSisa c : terurut) {
                String namaPotong = c.getNamaMakanan();
                if (namaPotong.length() > 20) {
                    namaPotong = namaPotong.substring(0, 17) + "...";
                }
                sb.append(String.format("   %-4d | %-10s | %-20s | %-9s | %9.1f | %s\n",
                        c.getId(),
                        c.getTanggalPencatatan().toString(),
                        namaPotong,
                        c.getNamaKategori(),
                        c.getBeratSisa(),
                        c.getPenyebab()));
            }
        }
        sb.append("============================================================================\n");
        return sb.toString();
    }

    /**
     * Mengekspor data catatan sisa makanan pada periode laporan ke file CSV.
     */
    public boolean eksporKeCSV(ArrayList<CatatanSisa> dataPeriode, File fileTujuan) {
        if (fileTujuan == null) {
            return false;
        }
        ArrayList<CatatanSisa> terurut = sortingService.urutkanPemborosan(dataPeriode);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileTujuan), StandardCharsets.UTF_8))) {

            writer.write("ID,Tanggal Pencatatan,Nama Makanan,Kategori,Berat Sisa (Gram),Penyebab Sisa");
            writer.newLine();

            for (CatatanSisa c : terurut) {
                String line = String.format("%d,%s,\"%s\",\"%s\",%.2f,\"%s\"",
                        c.getId(),
                        c.getTanggalPencatatan().toString(),
                        c.getNamaMakanan().replace("\"", "\"\""),
                        c.getNamaKategori(),
                        c.getBeratSisa(),
                        c.getPenyebab().replace("\"", "\"\""));
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Gagal mengekspor laporan CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengekspor teks laporan lengkap ke file TXT.
     */
    public boolean eksporKeTXT(String isiLaporan, File fileTujuan) {
        if (fileTujuan == null || isiLaporan == null) {
            return false;
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileTujuan), StandardCharsets.UTF_8))) {
            writer.write(isiLaporan);
            return true;
        } catch (IOException e) {
            System.err.println("Gagal mengekspor laporan TXT: " + e.getMessage());
            return false;
        }
    }
}
