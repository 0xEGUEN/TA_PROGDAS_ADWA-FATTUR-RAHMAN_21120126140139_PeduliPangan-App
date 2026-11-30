package pedulipangan.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * [MODUL 6 - OOP II: Inheritance (Pewarisan) & Polymorphism (Method Overriding)]
 * Model entitas CatatanSisa yang mewarisi (extends) superclass Makanan.
 * Menyimpan detail satu transaksi pencatatan sisa makanan di kantin.
 */
public class CatatanSisa extends Makanan {

    private int id;
    private double beratSisa; // dalam satuan gram (g)
    private String penyebab;
    private LocalDate tanggalPencatatan;
    private LocalDateTime waktuInput;

    public CatatanSisa() {
        super();
        this.tanggalPencatatan = LocalDate.now();
        this.waktuInput = LocalDateTime.now();
    }

    /**
     * Constructor untuk membuat catatan sisa baru sebelum disimpan ke database.
     */
    public CatatanSisa(String namaMakanan, int kategoriId, String namaKategori,
                       double beratSisa, String penyebab, LocalDate tanggalPencatatan) {
        super(namaMakanan, kategoriId, namaKategori, beratSisa, 1);
        this.id = 0;
        this.beratSisa = beratSisa;
        this.penyebab = penyebab;
        this.tanggalPencatatan = tanggalPencatatan != null ? tanggalPencatatan : LocalDate.now();
        this.waktuInput = LocalDateTime.now();
    }

    /**
     * Constructor lengkap untuk data catatan sisa yang dimuat dari database SQLite.
     */
    public CatatanSisa(int id, String namaMakanan, int kategoriId, String namaKategori,
                       double beratSisa, String penyebab, LocalDate tanggalPencatatan) {
        super(namaMakanan, kategoriId, namaKategori, beratSisa, 1);
        this.id = id;
        this.beratSisa = beratSisa;
        this.penyebab = penyebab;
        this.tanggalPencatatan = tanggalPencatatan != null ? tanggalPencatatan : LocalDate.now();
        this.waktuInput = LocalDateTime.now();
    }

    // [MODUL 6 - OOP II: Polymorphism (Method Overriding terhadap getRingkasanInfo di Makanan)]
    @Override
    public String getRingkasanInfo() {
        return String.format("#%d | %s | %s (%s) | %.1f gram | Penyebab: %s",
                id,
                tanggalPencatatan != null ? tanggalPencatatan.toString() : "-",
                namaMakanan,
                namaKategori,
                beratSisa,
                penyebab);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getBeratSisa() {
        return beratSisa;
    }

    public void setBeratSisa(double beratSisa) {
        this.beratSisa = beratSisa;
        this.totalBeratSisa = beratSisa;
    }

    public String getPenyebab() {
        return penyebab;
    }

    public void setPenyebab(String penyebab) {
        this.penyebab = penyebab;
    }

    public LocalDate getTanggalPencatatan() {
        return tanggalPencatatan;
    }

    public void setTanggalPencatatan(LocalDate tanggalPencatatan) {
        this.tanggalPencatatan = tanggalPencatatan;
    }

    public LocalDateTime getWaktuInput() {
        return waktuInput;
    }

    public void setWaktuInput(LocalDateTime waktuInput) {
        this.waktuInput = waktuInput;
    }
}
