package pedulipangan.service;

import java.util.ArrayList;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Makanan;

/**
 * [MODUL 7 - Algoritma Sorting (Selection Sort)]
 * [MODUL 3 - Nested For-Loop (Perulangan Bersarang)]
 * Layanan algoritma pengurutan (Sorting) untuk mengurutkan data pemborosan makanan
 * berdasarkan berat sisa terbesar ke terkecil, frekuensi pencatatan terbanyak,
 * serta kategori dengan tingkat pemborosan tertinggi.
 */
public class SortingService {

    /**
     * Mengurutkan daftar CatatanSisa berdasarkan berat sisa makanan
     * dari terbesar ke terkecil (Descending) menggunakan algoritma Selection Sort.
     */
    public ArrayList<CatatanSisa> urutkanPemborosan(ArrayList<CatatanSisa> daftarCatatan) {
        return urutkanCatatanBerdasarkanBerat(daftarCatatan, true);
    }

    /**
     * Mengurutkan daftar CatatanSisa berdasarkan berat sisa makanan (Selection Sort).
     *
     * @param daftarCatatan Daftar catatan yang akan diurutkan
     * @param descending true untuk terbesar ke terkecil, false untuk terkecil ke terbesar
     * @return Salinan ArrayList yang sudah terurut
     */
    public ArrayList<CatatanSisa> urutkanCatatanBerdasarkanBerat(ArrayList<CatatanSisa> daftarCatatan, boolean descending) {
        ArrayList<CatatanSisa> hasil = new ArrayList<>();
        if (daftarCatatan == null) {
            return hasil;
        }
        hasil.addAll(daftarCatatan);

        int n = hasil.size();
        for (int i = 0; i < n - 1; i++) {
            int indeksTerpilih = i;
            for (int j = i + 1; j < n; j++) {
                double beratJ = hasil.get(j).getBeratSisa();
                double beratTerpilih = hasil.get(indeksTerpilih).getBeratSisa();

                if (descending) {
                    if (beratJ > beratTerpilih) {
                        indeksTerpilih = j;
                    }
                } else {
                    if (beratJ < beratTerpilih) {
                        indeksTerpilih = j;
                    }
                }
            }
            if (indeksTerpilih != i) {
                CatatanSisa temp = hasil.get(i);
                hasil.set(i, hasil.get(indeksTerpilih));
                hasil.set(indeksTerpilih, temp);
            }
        }
        return hasil;
    }

    /**
     * Mengurutkan daftar rekapitulasi Makanan berdasarkan total berat sisa terbesar ke terkecil.
     */
    public ArrayList<Makanan> urutkanMakananBerdasarkanTotalBerat(ArrayList<Makanan> daftarMakanan) {
        ArrayList<Makanan> hasil = new ArrayList<>();
        if (daftarMakanan == null) {
            return hasil;
        }
        hasil.addAll(daftarMakanan);

        int n = hasil.size();
        for (int i = 0; i < n - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (hasil.get(j).getTotalBeratSisa() > hasil.get(maxIdx).getTotalBeratSisa()) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                Makanan temp = hasil.get(i);
                hasil.set(i, hasil.get(maxIdx));
                hasil.set(maxIdx, temp);
            }
        }
        return hasil;
    }

    /**
     * Mengurutkan daftar rekapitulasi Makanan berdasarkan jumlah pencatatan terbanyak (frekuensi),
     * dan jika jumlah pencatatan sama, diurutkan berdasarkan total berat sisa terbesar.
     */
    public ArrayList<Makanan> urutkanBerdasarkanJumlahPencatatan(ArrayList<Makanan> daftarMakanan) {
        ArrayList<Makanan> hasil = new ArrayList<>();
        if (daftarMakanan == null) {
            return hasil;
        }
        hasil.addAll(daftarMakanan);

        int n = hasil.size();
        for (int i = 0; i < n - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < n; j++) {
                Makanan kandidat = hasil.get(j);
                Makanan saatIni = hasil.get(maxIdx);

                boolean lebihTinggi = false;
                if (kandidat.getJumlahPencatatan() > saatIni.getJumlahPencatatan()) {
                    lebihTinggi = true;
                } else if (kandidat.getJumlahPencatatan() == saatIni.getJumlahPencatatan()
                        && kandidat.getTotalBeratSisa() > saatIni.getTotalBeratSisa()) {
                    lebihTinggi = true;
                }

                if (lebihTinggi) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                Makanan temp = hasil.get(i);
                hasil.set(i, hasil.get(maxIdx));
                hasil.set(maxIdx, temp);
            }
        }
        return hasil;
    }

    /**
     * Mengurutkan pasangan Array 1D kategori dan total beratnya
     * dari kategori dengan tingkat pemborosan tertinggi ke terendah (Bubble/Selection Sort in-place).
     *
     * @param namaKategori Array nama kategori
     * @param totalBeratKategori Array total berat per kategori yang bersesuaian indeksnya
     */
    public void urutkanKategoriTertinggi(String[] namaKategori, double[] totalBeratKategori) {
        if (namaKategori == null || totalBeratKategori == null) {
            return;
        }
        int n = Math.min(namaKategori.length, totalBeratKategori.length);
        for (int i = 0; i < n - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (totalBeratKategori[j] > totalBeratKategori[maxIdx]) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                double tempBerat = totalBeratKategori[i];
                totalBeratKategori[i] = totalBeratKategori[maxIdx];
                totalBeratKategori[maxIdx] = tempBerat;

                String tempNama = namaKategori[i];
                namaKategori[i] = namaKategori[maxIdx];
                namaKategori[maxIdx] = tempNama;
            }
        }
    }
}
