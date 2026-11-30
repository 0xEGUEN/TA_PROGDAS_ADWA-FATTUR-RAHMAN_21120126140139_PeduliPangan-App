package pedulipangan.model;

/**
 * [MODUL 5 - OOP I: Class, Constructor Overloading & Encapsulation]
 * [MODUL 6 - OOP II: Superclass untuk Inheritance & Polymorphism]
 * Class dasar (Superclass) yang merepresentasikan entitas Makanan sekaligus
 * dapat digunakan untuk menyimpan rekapitulasi akumulasi sisa makanan per jenis makanan.
 */
public class Makanan {

    // [MODUL 1 - Variabel & Tipe Data] & [MODUL 5 - Encapsulation (protected untuk subclass)]
    protected String namaMakanan;
    protected int kategoriId;
    protected String namaKategori;
    protected double totalBeratSisa;
    protected int jumlahPencatatan;

    // [MODUL 5 - Constructor Overloading (3 variasi Constructor)]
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
