package pedulipangan.database;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Mengelola koneksi database SQLite, pembuatan skema tabel,
 * serta pengisian data awal (seeding) untuk aplikasi PeduliPangan.
 */
public class DatabaseConnection {

    private static final String DB_FILE = "pedulipangan.db";
    private static String dbUrl = "jdbc:sqlite:" + DB_FILE;

    // [MODUL 1 - Variabel, Tipe Data & Array 1D]
    // Daftar konstanta Array 1 Dimensi (String[]) untuk seeding kategori standar
    public static final String[] KATEGORI_DEFAULT = {
        "Nasi", "Lauk", "Sayuran", "Buah", "Lainnya"
    };

    // [MODUL 1 - Array 1D] Daftar konstanta Array 1D untuk pilihan penyebab pemborosan makanan
    public static final String[] PENYEBAB_DEFAULT = {
        "Porsi terlalu banyak",
        "Tidak sesuai selera",
        "Makanan kurang disukai",
        "Kualitas makanan menurun",
        "Penyebab lainnya",
        "Tidak diketahui"
    };

    /**
     * Mengubah URL database (berguna untuk pengujian terisolasi).
     */
    public static void setDatabaseUrl(String customUrl) {
        dbUrl = customUrl;
    }

    /**
     * Mengembalikan URL database yang sedang aktif.
     */
    public static String getDatabaseUrl() {
        return dbUrl;
    }

    /**
     * Membuka koneksi ke database SQLite dan mengaktifkan constraint Foreign Key.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite JDBC tidak ditemukan: " + e.getMessage(), e);
        }
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Menginisialisasi tabel database dan mengisi data awal jika tabel masih kosong.
     */
    public static void initializeDatabase() {
        String sqlPengguna = "CREATE TABLE IF NOT EXISTS pengguna ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password_hash TEXT NOT NULL, "
                + "nama TEXT NOT NULL, "
                + "role TEXT NOT NULL"
                + ");";

        String sqlKategori = "CREATE TABLE IF NOT EXISTS kategori ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nama_kategori TEXT NOT NULL UNIQUE"
                + ");";

        String sqlCatatanSisa = "CREATE TABLE IF NOT EXISTS catatan_sisa ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nama_makanan TEXT NOT NULL, "
                + "kategori_id INTEGER NOT NULL, "
                + "berat_sisa REAL NOT NULL CHECK (berat_sisa > 0), "
                + "penyebab TEXT NOT NULL, "
                + "tanggal_pencatatan TEXT NOT NULL, "
                + "FOREIGN KEY (kategori_id) REFERENCES kategori(id) "
                + "ON UPDATE CASCADE ON DELETE RESTRICT"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sqlPengguna);
            stmt.execute(sqlKategori);
            stmt.execute(sqlCatatanSisa);

            seedKategori(conn);
            seedPengguna(conn);
            seedCatatanContoh(conn);

        } catch (SQLException e) {
            System.err.println("Gagal menginisialisasi database SQLite: " + e.getMessage());
        }
    }

    /**
     * Mengisi 5 kategori standar apabila tabel kategori masih kosong.
     */
    private static void seedKategori(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM kategori";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (int i = 0; i < KATEGORI_DEFAULT.length; i++) {
                ps.setString(1, KATEGORI_DEFAULT[i]);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Mengisi akun pengguna default (admin dan petugas) apabila tabel pengguna masih kosong.
     */
    private static void seedPengguna(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM pengguna";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO pengguna (username, password_hash, nama, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            // Akun Pengelola Kantin
            ps.setString(1, "admin");
            ps.setString(2, hashPassword("admin123"));
            ps.setString(3, "Budi Santoso (Pengelola Kantin)");
            ps.setString(4, "PENGELOLA");
            ps.executeUpdate();

            // Akun Petugas Kantin
            ps.setString(1, "petugas");
            ps.setString(2, hashPassword("petugas123"));
            ps.setString(3, "Siti Rahma (Petugas Kantin)");
            ps.setString(4, "PETUGAS");
            ps.executeUpdate();
        }
    }

    /**
     * Mengisi data catatan sisa makanan contoh selama 7 hari terakhir
     * jika tabel catatan_sisa masih kosong.
     */
    private static void seedCatatanContoh(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM catatan_sisa";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        LocalDate today = LocalDate.now();
        // [MODUL 1 - Array 2 Dimensi (String[][])]
        // Format: {nama_makanan, kategori_id_str, berat_sisa_str, penyebab, selisih_hari_str}
        // Kategori ID: 1=Nasi, 2=Lauk, 3=Sayuran, 4=Buah, 5=Lainnya
        // Diurutkan kronologis dari 6 hari lalu (ID 1) hingga hari ini (ID 22)
        String[][] sampleRecords = {
            {"Bihun Goreng", "5", "340.0", "Tidak sesuai selera", "6"},
            {"Nasi Putih", "1", "810.0", "Porsi terlalu banyak", "6"},
            {"Pepaya Potong", "4", "260.0", "Makanan kurang disukai", "5"},
            {"Nasi Uduk", "1", "580.0", "Porsi terlalu banyak", "5"},
            {"Nasi Putih", "1", "720.0", "Porsi terlalu banyak", "4"},
            {"Sayur Lodeh", "3", "540.0", "Kualitas makanan menurun", "4"},
            {"Ayam Bakar Madu", "2", "195.0", "Penyebab lainnya", "4"},
            {"Nasi Putih", "1", "910.0", "Porsi terlalu banyak", "3"},
            {"Sayur Asem", "3", "610.0", "Makanan kurang disukai", "3"},
            {"Telur Balado", "2", "230.0", "Tidak sesuai selera", "3"},
            {"Nasi Goreng Kantin", "1", "640.0", "Porsi terlalu banyak", "2"},
            {"Sayur Sop Ayam", "3", "560.0", "Makanan kurang disukai", "2"},
            {"Tempe Bacem", "2", "280.0", "Tidak sesuai selera", "2"},
            {"Melon Potong", "4", "190.0", "Tidak diketahui", "2"},
            {"Nasi Putih", "1", "780.0", "Porsi terlalu banyak", "1"},
            {"Tumis Kangkung", "3", "490.0", "Kualitas makanan menurun", "1"},
            {"Ikan Lele Goreng", "2", "310.0", "Tidak sesuai selera", "1"},
            {"Kerupuk & Sambal", "5", "120.0", "Penyebab lainnya", "1"},
            {"Nasi Putih", "1", "850.0", "Porsi terlalu banyak", "0"},
            {"Sayur Capcay Kuah", "3", "520.0", "Makanan kurang disukai", "0"},
            {"Ayam Goreng Lengkuas", "2", "240.0", "Tidak sesuai selera", "0"},
            {"Semangka Potong", "4", "150.0", "Kualitas makanan menurun", "0"}
        };

        String insertSql = "INSERT INTO catatan_sisa "
                + "(nama_makanan, kategori_id, berat_sisa, penyebab, tanggal_pencatatan) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            for (int i = 0; i < sampleRecords.length; i++) {
                String[] row = sampleRecords[i];
                int minusDays = Integer.parseInt(row[4]);
                LocalDate tanggal = today.minusDays(minusDays);

                ps.setString(1, row[0]);
                ps.setInt(2, Integer.parseInt(row[1]));
                ps.setDouble(3, Double.parseDouble(row[2]));
                ps.setString(4, row[3]);
                ps.setString(5, tanggal.toString());
                ps.executeUpdate();
            }
        }
    }

    /**
     * Mengisi ulang data catatan sisa makanan contoh (22 catatan selama 7 hari terakhir)
     * untuk keperluan demonstrasi atau reset data dari Panel Admin.
     */
    public static boolean isiUlangCatatanContoh() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM catatan_sisa");
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='catatan_sisa'");
            seedCatatanContoh(conn);
            return true;
        } catch (SQLException e) {
            System.err.println("Gagal mengisi ulang catatan contoh: " + e.getMessage());
            return false;
        }
    }

    /**
     * Menghasilkan hash SHA-256 dari password teks biasa.
     */
    public static String hashPassword(String password) {
        if (password == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (int i = 0; i < encodedHash.length; i++) {
                String hex = Integer.toHexString(0xff & encodedHash[i]);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // Fallback sederhana jika SHA-256 tidak tersedia
            return Integer.toHexString(password.hashCode());
        }
    }
}
