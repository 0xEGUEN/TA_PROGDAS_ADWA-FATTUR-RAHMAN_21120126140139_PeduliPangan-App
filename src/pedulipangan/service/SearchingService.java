package pedulipangan.service;

import java.time.LocalDate;
import java.util.ArrayList;
import pedulipangan.model.CatatanSisa;

/**
 * [MODUL 7 - Algoritma Searching (Linear Search & Binary Search)]
 * Layanan algoritma pencarian (Searching) catatan sisa makanan
 * berdasarkan nama makanan, kategori, tanggal pencatatan, penyebab, dan ID.
 */
public class SearchingService {

    /**
     * Mencari catatan sisa makanan dengan multi-kriteria menggunakan algoritma Linear Search.
     *
     * @param daftarCatatan Kumpulan data catatan sisa makanan
     * @param keywordNama Kata kunci nama makanan (kosong/null jika tidak difilter)
     * @param kategori Nama kategori (kosong/null/"Semua" jika tidak difilter)
     * @param penyebab Penyebab sisa makanan (kosong/null/"Semua" jika tidak difilter)
     * @param tanggalMulai Batas awal tanggal pencatatan (opsional)
     * @param tanggalAkhir Batas akhir tanggal pencatatan (opsional)
     * @return ArrayList catatan sisa makanan yang memenuhi seluruh kriteria
     */
    public ArrayList<CatatanSisa> cariMakanan(
            ArrayList<CatatanSisa> daftarCatatan,
            String keywordNama,
            String kategori,
            String penyebab,
            LocalDate tanggalMulai,
            LocalDate tanggalAkhir) {
        return cariMakanan(daftarCatatan, keywordNama, kategori, penyebab, tanggalMulai, tanggalAkhir, null, null);
    }

    /**
     * [MODUL 7 - Algoritma Linear Search Multi-Kriteria termasuk Filter Rentang Berat Sisa]
     * Mencari catatan sisa makanan berdasarkan nama, kategori, penyebab, rentang tanggal,
     * serta batas berat sisa minimum dan maksimum (dalam gram).
     */
    public ArrayList<CatatanSisa> cariMakanan(
            ArrayList<CatatanSisa> daftarCatatan,
            String keywordNama,
            String kategori,
            String penyebab,
            LocalDate tanggalMulai,
            LocalDate tanggalAkhir,
            Double beratMinimum,
            Double beratMaksimum) {

        ArrayList<CatatanSisa> hasilPencarian = new ArrayList<>();
        if (daftarCatatan == null || daftarCatatan.isEmpty()) {
            return hasilPencarian;
        }

        String cleanKeyword = (keywordNama != null) ? keywordNama.trim().toLowerCase() : "";
        boolean filterNama = !cleanKeyword.isEmpty();
        boolean filterKat = (kategori != null && !kategori.trim().isEmpty() && !"Semua".equalsIgnoreCase(kategori.trim()));
        boolean filterSebab = (penyebab != null && !penyebab.trim().isEmpty() && !"Semua".equalsIgnoreCase(penyebab.trim()));

        // Perulangan indexed-for untuk memeriksa setiap elemen (Algoritma Sequential / Linear Search)
        for (int i = 0; i < daftarCatatan.size(); i++) {
            CatatanSisa item = daftarCatatan.get(i);
            boolean cocok = true;

            // 1. Cek kesesuaian nama makanan (pencocokan substring case-insensitive)
            if (filterNama) {
                String namaItem = item.getNamaMakanan() != null ? item.getNamaMakanan().toLowerCase() : "";
                if (!namaItem.contains(cleanKeyword)) {
                    cocok = false;
                }
            }

            // 2. Cek kesesuaian kategori makanan
            if (cocok && filterKat) {
                String katItem = item.getNamaKategori() != null ? item.getNamaKategori() : "";
                if (!katItem.equalsIgnoreCase(kategori.trim())) {
                    cocok = false;
                }
            }

            // 3. Cek kesesuaian penyebab sisa makanan
            if (cocok && filterSebab) {
                String sebabItem = item.getPenyebab() != null ? item.getPenyebab() : "";
                if (!sebabItem.equalsIgnoreCase(penyebab.trim())) {
                    cocok = false;
                }
            }

            // 4. Cek rentang tanggal pencatatan
            if (cocok && item.getTanggalPencatatan() != null) {
                if (tanggalMulai != null && item.getTanggalPencatatan().isBefore(tanggalMulai)) {
                    cocok = false;
                }
                if (tanggalAkhir != null && item.getTanggalPencatatan().isAfter(tanggalAkhir)) {
                    cocok = false;
                }
            }

            // 5. Cek rentang berat sisa makanan (dari batas terkecil s/d terbesar)
            if (cocok) {
                if (beratMinimum != null && item.getBeratSisa() < beratMinimum) {
                    cocok = false;
                }
                if (beratMaksimum != null && item.getBeratSisa() > beratMaksimum) {
                    cocok = false;
                }
            }

            if (cocok) {
                hasilPencarian.add(item);
            }
        }

        return hasilPencarian;
    }

    /**
     * [MODUL 7 - Pencarian & Pengurutan Berat Sisa dari Terkecil ke Terbesar]
     * Mencari catatan sisa makanan dalam rentang berat tertentu lalu mengurutkannya
     * dari berat sisa paling kecil sampai paling besar (Ascending).
     */
    public ArrayList<CatatanSisa> cariBerdasarkanBeratTerkecilKeBesar(
            ArrayList<CatatanSisa> daftarCatatan,
            Double beratMinimum,
            Double beratMaksimum) {
        ArrayList<CatatanSisa> hasilFilter = cariMakanan(
                daftarCatatan, "", "Semua", "Semua", null, null, beratMinimum, beratMaksimum
        );
        SortingService sortingService = new SortingService();
        return sortingService.urutkanCatatanBerdasarkanBerat(hasilFilter, false);
    }

    /**
     * Pencarian berdasarkan nama makanan.
     */
    public ArrayList<CatatanSisa> cariBerdasarkanNama(ArrayList<CatatanSisa> daftarCatatan, String keywordNama) {
        return cariMakanan(daftarCatatan, keywordNama, "Semua", "Semua", null, null);
    }

    /**
     * Pencarian berdasarkan kategori makanan.
     */
    public ArrayList<CatatanSisa> cariBerdasarkanKategori(ArrayList<CatatanSisa> daftarCatatan, String kategori) {
        return cariMakanan(daftarCatatan, "", kategori, "Semua", null, null);
    }

    /**
     * Pencarian berdasarkan satu tanggal pencatatan spesifik.
     */
    public ArrayList<CatatanSisa> cariBerdasarkanTanggal(ArrayList<CatatanSisa> daftarCatatan, LocalDate tanggal) {
        return cariMakanan(daftarCatatan, "", "Semua", "Semua", tanggal, tanggal);
    }

    /**
     * Pencarian berdasarkan penyebab sisa makanan.
     */
    public ArrayList<CatatanSisa> cariBerdasarkanPenyebab(ArrayList<CatatanSisa> daftarCatatan, String penyebab) {
        return cariMakanan(daftarCatatan, "", "Semua", penyebab, null, null);
    }

    /**
     * Algoritma Binary Search untuk mencari CatatanSisa berdasarkan ID.
     * Mengurutkan salinan list terlebih dahulu berdasarkan ID secara ascending,
     * kemudian melakukan pembagian ruang pencarian (low, mid, high).
     */
    public CatatanSisa cariBerdasarkanIdBinarySearch(ArrayList<CatatanSisa> daftarCatatan, int targetId) {
        if (daftarCatatan == null || daftarCatatan.isEmpty() || targetId <= 0) {
            return null;
        }

        // Buat salinan dan urutkan berdasarkan ID ascending menggunakan Insertion Sort
        ArrayList<CatatanSisa> terurut = new ArrayList<>(daftarCatatan);
        for (int i = 1; i < terurut.size(); i++) {
            CatatanSisa key = terurut.get(i);
            int j = i - 1;
            while (j >= 0 && terurut.get(j).getId() > key.getId()) {
                terurut.set(j + 1, terurut.get(j));
                j--;
            }
            terurut.set(j + 1, key);
        }

        // Proses Binary Search
        int low = 0;
        int high = terurut.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            CatatanSisa kandidat = terurut.get(mid);
            if (kandidat.getId() == targetId) {
                return kandidat;
            } else if (kandidat.getId() < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }
}
