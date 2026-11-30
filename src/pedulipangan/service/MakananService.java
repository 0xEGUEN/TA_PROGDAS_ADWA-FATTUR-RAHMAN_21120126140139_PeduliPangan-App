package pedulipangan.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Kategori;

/**
 * Layanan pengelolaan data makanan dan catatan sisa makanan (CRUD Database SQLite).
 */
public class MakananService {

    /**
     * [MODUL 2 - Pengkondisian If-Else]
     * [MODUL 4 - Function Non-Void]
     * Memvalidasi data catatan sisa makanan menggunakan percabangan if-else.
     *
     * @return Pesan kesalahan jika tidak valid, atau null jika seluruh input valid.
     */
    public String validasiCatatan(String namaMakanan, int kategoriId, double beratSisa,
                                  String penyebab, LocalDate tanggal) {
        if (namaMakanan == null || namaMakanan.trim().isEmpty()) {
            return "Nama makanan tidak boleh kosong.";
        }
        if (namaMakanan.trim().length() < 2) {
            return "Nama makanan minimal terdiri dari 2 karakter.";
        }
        if (kategoriId <= 0) {
            return "Kategori makanan harus dipilih.";
        }
        if (beratSisa <= 0) {
            return "Berat sisa makanan harus lebih besar dari 0 gram.";
        }
        if (beratSisa > 500000) {
            return "Berat sisa makanan terlalu besar (maksimal 500.000 gram per catatan).";
        }
        if (penyebab == null || penyebab.trim().isEmpty()) {
            return "Penyebab sisa makanan harus dipilih.";
        }
        if (tanggal == null) {
            return "Tanggal pencatatan tidak valid.";
        }
        if (tanggal.isAfter(LocalDate.now().plusDays(1))) {
            return "Tanggal pencatatan tidak boleh di masa depan.";
        }
        return null;
    }

    /**
     * [MODUL 2 - Pengkondisian Switch-Case]
     * Menentukan nama kategori standar menggunakan percabangan switch-case berdasarkan ID.
     */
    public String tentukanNamaKategori(int kategoriId) {
        switch (kategoriId) {
            case 1:
                return "Nasi";
            case 2:
                return "Lauk";
            case 3:
                return "Sayuran";
            case 4:
                return "Buah";
            case 5:
                return "Lainnya";
            default:
                return "Lainnya";
        }
    }

    /**
     * Menentukan ID kategori berdasarkan nama kategori menggunakan switch-case.
     */
    public int tentukanIdKategori(String namaKategori) {
        if (namaKategori == null) {
            return 5;
        }
        switch (namaKategori.trim()) {
            case "Nasi":
                return 1;
            case "Lauk":
                return 2;
            case "Sayuran":
                return 3;
            case "Buah":
                return 4;
            case "Lainnya":
            default:
                return 5;
        }
    }

    /**
     * Menambahkan catatan sisa makanan baru ke dalam database SQLite.
     */
    public boolean tambahCatatan(CatatanSisa catatan) {
        if (catatan == null) {
            return false;
        }
        String error = validasiCatatan(
                catatan.getNamaMakanan(),
                catatan.getKategoriId(),
                catatan.getBeratSisa(),
                catatan.getPenyebab(),
                catatan.getTanggalPencatatan()
        );
        if (error != null) {
            return false;
        }

        String sql = "INSERT INTO catatan_sisa "
                + "(nama_makanan, kategori_id, berat_sisa, penyebab, tanggal_pencatatan) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, catatan.getNamaMakanan().trim());
            ps.setInt(2, catatan.getKategoriId());
            ps.setDouble(3, catatan.getBeratSisa());
            ps.setString(4, catatan.getPenyebab().trim());
            ps.setString(5, catatan.getTanggalPencatatan().toString());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        catatan.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Gagal menambah catatan sisa: " + e.getMessage());
        }
        return false;
    }

    /**
     * Memperbarui data catatan sisa makanan yang sudah ada berdasarkan ID.
     */
    public boolean perbaruiCatatan(CatatanSisa catatan) {
        if (catatan == null || catatan.getId() <= 0) {
            return false;
        }
        String error = validasiCatatan(
                catatan.getNamaMakanan(),
                catatan.getKategoriId(),
                catatan.getBeratSisa(),
                catatan.getPenyebab(),
                catatan.getTanggalPencatatan()
        );
        if (error != null) {
            return false;
        }

        String sql = "UPDATE catatan_sisa SET "
                + "nama_makanan = ?, kategori_id = ?, berat_sisa = ?, "
                + "penyebab = ?, tanggal_pencatatan = ? "
                + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, catatan.getNamaMakanan().trim());
            ps.setInt(2, catatan.getKategoriId());
            ps.setDouble(3, catatan.getBeratSisa());
            ps.setString(4, catatan.getPenyebab().trim());
            ps.setString(5, catatan.getTanggalPencatatan().toString());
            ps.setInt(6, catatan.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui catatan sisa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus catatan sisa makanan dari database berdasarkan ID.
     */
    public boolean hapusCatatan(int id) {
        if (id <= 0) {
            return false;
        }
        String sql = "DELETE FROM catatan_sisa WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus catatan sisa: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengambil seluruh catatan sisa makanan dari database SQLite.
     * Menggunakan perulangan while untuk memproses setiap baris ResultSet.
     */
    public ArrayList<CatatanSisa> ambilSemuaCatatan() {
        ArrayList<CatatanSisa> daftarCatatan = new ArrayList<>();
        String sql = "SELECT c.id, c.nama_makanan, c.kategori_id, k.nama_kategori, "
                + "c.berat_sisa, c.penyebab, c.tanggal_pencatatan "
                + "FROM catatan_sisa c "
                + "LEFT JOIN kategori k ON c.kategori_id = k.id "
                + "ORDER BY c.id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String namaMakanan = rs.getString("nama_makanan");
                int kategoriId = rs.getInt("kategori_id");
                String namaKategori = rs.getString("nama_kategori");
                if (namaKategori == null || namaKategori.isEmpty()) {
                    namaKategori = tentukanNamaKategori(kategoriId);
                }
                double beratSisa = rs.getDouble("berat_sisa");
                String penyebab = rs.getString("penyebab");
                String tglStr = rs.getString("tanggal_pencatatan");

                LocalDate tanggal;
                try {
                    tanggal = LocalDate.parse(tglStr);
                } catch (DateTimeParseException | NullPointerException ex) {
                    tanggal = LocalDate.now();
                }

                CatatanSisa catatan = new CatatanSisa(
                        id, namaMakanan, kategoriId, namaKategori, beratSisa, penyebab, tanggal
                );
                daftarCatatan.add(catatan);
            }
        } catch (SQLException e) {
            System.err.println("Gagal memuat daftar catatan sisa: " + e.getMessage());
        }
        return daftarCatatan;
    }

    /**
     * Mengambil daftar seluruh kategori makanan dari tabel kategori.
     */
    public ArrayList<Kategori> ambilSemuaKategori() {
        ArrayList<Kategori> daftarKategori = new ArrayList<>();
        String sql = "SELECT id, nama_kategori FROM kategori ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarKategori.add(new Kategori(
                        rs.getInt("id"),
                        rs.getString("nama_kategori")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Gagal memuat daftar kategori: " + e.getMessage());
        }
        return daftarKategori;
    }

    /**
     * Menambahkan kategori makanan baru ke tabel kategori.
     */
    public boolean tambahKategori(String namaKategori) {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            return false;
        }
        String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambah kategori baru: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui nama kategori makanan berdasarkan ID.
     */
    public boolean perbaruiKategori(int id, String namaBaru) {
        if (id <= 0 || namaBaru == null || namaBaru.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE kategori SET nama_kategori = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaBaru.trim());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui kategori: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghitung jumlah catatan sisa makanan yang menggunakan kategori tertentu.
     */
    public int hitungCatatanPerKategori(int kategoriId) {
        String sql = "SELECT COUNT(*) FROM catatan_sisa WHERE kategori_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kategoriId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal menghitung catatan per kategori: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Menghapus kategori makanan berdasarkan ID jika belum digunakan oleh catatan sisa.
     */
    public boolean hapusKategori(int id) {
        if (id <= 0 || hitungCatatanPerKategori(id) > 0) {
            return false;
        }
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus kategori: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghapus seluruh data catatan sisa makanan dari database dan me-reset urutan ID (Fitur Reset Admin).
     */
    public boolean hapusSemuaCatatan() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM catatan_sisa");
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='catatan_sisa'");
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus semua catatan: " + e.getMessage());
            return false;
        }
    }
}
