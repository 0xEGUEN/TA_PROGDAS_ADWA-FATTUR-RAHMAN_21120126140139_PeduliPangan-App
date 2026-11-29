package pedulipangan.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.Pengguna;

/**
 * Layanan autentikasi untuk menangani proses login, validasi kredensial,
 * dan manajemen sesi pengguna yang sedang aktif.
 */
public class AuthService {

    private static Pengguna penggunaAktif = null;

    /**
     * Memvalidasi username dan password pengguna terhadap tabel pengguna di SQLite.
     *
     * @param username Username yang dimasukkan
     * @param password Password teks biasa yang dimasukkan
     * @return Objek Pengguna jika autentikasi berhasil, atau null jika gagal
     */
    public Pengguna login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.isEmpty()) {
            return null;
        }

        String cleanUsername = username.trim();
        String hashedPassword = DatabaseConnection.hashPassword(password);

        String sql = "SELECT id, username, password_hash, nama, role "
                + "FROM pengguna WHERE username = ? AND password_hash = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cleanUsername);
            ps.setString(2, hashedPassword);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pengguna user = new Pengguna(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("nama"),
                            rs.getString("role")
                    );
                    penggunaAktif = user;
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Kesalahan database saat login: " + e.getMessage());
        }
        return null;
    }

    /**
     * Mengakhiri sesi pengguna yang sedang login.
     */
    public void logout() {
        penggunaAktif = null;
    }

    /**
     * Mengambil objek pengguna yang sedang login saat ini.
     */
    public static Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    /**
     * Mengatur pengguna aktif secara langsung (misalnya untuk pengujian).
     */
    public static void setPenggunaAktif(Pengguna pengguna) {
        penggunaAktif = pengguna;
    }

    /**
     * Memeriksa apakah ada pengguna yang sedang login.
     */
    public static boolean isSudahLogin() {
        return penggunaAktif != null;
    }
}
