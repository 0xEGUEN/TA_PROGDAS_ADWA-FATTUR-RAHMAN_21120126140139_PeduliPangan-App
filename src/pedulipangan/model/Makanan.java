package pedulipangan.model;

/**
 * Class dasar (Superclass) yang merepresentasikan entitas Makanan sekaligus
 * dapat digunakan untuk menyimpan rekapitulasi akumulasi sisa makanan per jenis makanan.
 * Menerapkan Encapsulation, Constructor Overloading, dan Inheritance.
 */
public class Makanan {

    protected String namaMakanan;
    protected int kategoriId;
    protected String namaKategori;
    protected double totalBeratSisa;
    protected int jumlahPencatatan;

    public Makanan() {
        this.namaMakanan = "";
        this.kategoriId = 0;
        this.namaKategori = "Lainnya";
        this.totalBeratSisa = 0.0;
        this.jumlahPencatatan = 0;
    }

    public Makanan(String namaMakanan, int kategoriId, String namaKategori) {
        this.namaMakanan = namaMakanan;
        this.kategoriId = kategoriId;
        this.namaKategori = namaKategori;
        this.totalBeratSisa = 0.0;
        this.jumlahPencatatan = 0;
    }

    public Makanan(String namaMakanan, int kategoriId, String namaKategori, double totalBeratSisa, int jumlahPencatatan) {
        this.namaMakanan = namaMakanan;
        this.kategoriId = kategoriId;
        this.namaKategori = namaKategori;
        this.totalBeratSisa = totalBeratSisa;
        this.jumlahPencatatan = jumlahPencatatan;
    }

    /**
     * Menambahkan berat sisa baru ke akumulasi makanan ini.
     */
    public void tambahAkumulasiBerat(double beratGram) {
        if (beratGram > 0) {
            this.totalBeratSisa += beratGram;
            this.jumlahPencatatan++;
        }
    }

    /**
     * Menghitung rata-rata berat sisa per pencatatan untuk jenis makanan ini.
     */
    public double hitungRataRataBerat() {
        if (jumlahPencatatan <= 0) {
            return 0.0;
        }
        return totalBeratSisa / jumlahPencatatan;
    }

    /**
     * Method polimorfik untuk menampilkan ringkasan informasi makanan.
     */
    public String getRingkasanInfo() {
        return String.format("%s [%s] - Total: %.1f g (%d pencatatan)",
                namaMakanan, namaKategori, totalBeratSisa, jumlahPencatatan);
    }

    public String getNamaMakanan() {
        return namaMakanan;
    }

    public void setNamaMakanan(String namaMakanan) {
        this.namaMakanan = namaMakanan;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public double getTotalBeratSisa() {
        return totalBeratSisa;
    }

    public void setTotalBeratSisa(double totalBeratSisa) {
        this.totalBeratSisa = totalBeratSisa;
    }

    public int getJumlahPencatatan() {
        return jumlahPencatatan;
    }

    public void setJumlahPencatatan(int jumlahPencatatan) {
        this.jumlahPencatatan = jumlahPencatatan;
    }
}
