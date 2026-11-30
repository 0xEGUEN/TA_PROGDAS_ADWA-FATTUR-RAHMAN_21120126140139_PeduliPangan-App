package pedulipangan.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.Pengguna;

/**
 * Layanan autentikasi dan administrasi pengguna untuk menangani proses login,
 * validasi kredensial, manajemen sesi, pengaturan password login, serta CRUD akun pengguna.
 */
public class AuthService {

    private static Pengguna penggunaAktif = null;

    /**
     * [MODUL 4 - Function Non-Void (Mengembalikan Objek Pengguna)]
     * [MODUL 2 - Pengkondisian If-Else untuk validasi login]
     * Memvalidasi username dan password pengguna terhadap tabel pengguna di SQLite.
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
     * [MODUL 4 - Method Void (Procedure tanpa nilai balik)]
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

    /**
     * [MODUL 3 - Perulangan While untuk membaca ResultSet database SQLite]
     * [MODUL 8 - Integrasi Database SQLite]
     * Mengambil daftar seluruh akun pengguna dari tabel pengguna.
     */
    public ArrayList<Pengguna> ambilSemuaPengguna() {
        ArrayList<Pengguna> daftar = new ArrayList<>();
        String sql = "SELECT id, username, password_hash, nama, role FROM pengguna ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Pengguna(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("nama"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil daftar pengguna: " + e.getMessage());
        }
        return daftar;
    }

    /**
     * [MODUL 2 - Pengkondisian If-Else bertingkat]
     * [MODUL 4 - Function Non-Void dengan Parameter]
     * Memvalidasi data profil pengguna (username, nama lengkap, dan role).
     *
     * @return Pesan kesalahan jika tidak valid, atau null jika valid.
     */
    public String validasiProfilPengguna(String username, String nama, String role) {
        if (username == null || username.trim().isEmpty()) {
            return "Username tidak boleh kosong.";
        }
        String cleanUser = username.trim();
        if (cleanUser.length() < 3) {
            return "Username minimal terdiri dari 3 karakter.";
        }
        if (cleanUser.contains(" ")) {
            return "Username tidak boleh mengandung spasi.";
        }
        if (nama == null || nama.trim().isEmpty()) {
            return "Nama lengkap pengguna tidak boleh kosong.";
        }
        if (role == null || (!"PENGELOLA".equalsIgnoreCase(role.trim()) && !"PETUGAS".equalsIgnoreCase(role.trim()))) {
            return "Role pengguna harus PENGELOLA atau PETUGAS.";
        }
        return null;
    }

    /**
     * Memvalidasi syarat password baru.
     *
     * @return Pesan kesalahan jika tidak valid, atau null jika valid.
     */
    public String validasiPassword(String passwordBaru) {
        if (passwordBaru == null || passwordBaru.isEmpty()) {
            return "Password tidak boleh kosong.";
        }
        if (passwordBaru.length() < 4) {
            return "Password minimal terdiri dari 4 karakter.";
        }
        return null;
    }

    /**
     * Memeriksa apakah username sudah digunakan oleh akun lain.
     */
    public boolean isUsernameSudahAda(String username, int kecualiId) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM pengguna WHERE LOWER(username) = LOWER(?) AND id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal memeriksa keunikan username: " + e.getMessage());
        }
        return false;
    }

    /**
     * Menambahkan akun pengguna baru ke dalam database SQLite.
     */
    public boolean tambahPengguna(String username, String password, String nama, String role) {
        if (validasiProfilPengguna(username, nama, role) != null) {
            return false;
        }
        if (validasiPassword(password) != null) {
            return false;
        }
        if (isUsernameSudahAda(username, -1)) {
            return false;
        }

        String sql = "INSERT INTO pengguna (username, password_hash, nama, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, username.trim());
            ps.setString(2, DatabaseConnection.hashPassword(password));
            ps.setString(3, nama.trim());
            ps.setString(4, role.trim().toUpperCase());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menambahkan pengguna baru: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memperbarui profil akun pengguna (username, nama lengkap, dan role).
     */
    public boolean perbaruiProfilPengguna(int id, String username, String nama, String role) {
        if (id <= 0 || validasiProfilPengguna(username, nama, role) != null) {
            return false;
        }
        if (isUsernameSudahAda(username, id)) {
            return false;
        }

        String cleanUser = username.trim();
        String cleanNama = nama.trim();
        String cleanRole = role.trim().toUpperCase();

        String sql = "UPDATE pengguna SET username = ?, nama = ?, role = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cleanUser);
            ps.setString(2, cleanNama);
            ps.setString(3, cleanRole);
            ps.setInt(4, id);

            boolean ok = ps.executeUpdate() > 0;
            if (ok && penggunaAktif != null && penggunaAktif.getId() == id) {
                penggunaAktif.setUsername(cleanUser);
                penggunaAktif.setNama(cleanNama);
                penggunaAktif.setRole(cleanRole);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("Gagal memperbarui profil pengguna: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengubah atau me-reset password login pengguna berdasarkan ID (Fitur Admin/Pengelola).
     */
    public boolean ubahPasswordPengguna(int id, String passwordBaru) {
        if (id <= 0 || validasiPassword(passwordBaru) != null) {
            return false;
        }
        String newHash = DatabaseConnection.hashPassword(passwordBaru);
        String sql = "UPDATE pengguna SET password_hash = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newHash);
            ps.setInt(2, id);

            boolean ok = ps.executeUpdate() > 0;
            if (ok && penggunaAktif != null && penggunaAktif.getId() == id) {
                penggunaAktif.setPasswordHash(newHash);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("Gagal mengubah password pengguna: " + e.getMessage());
            return false;
        }
    }

    /**
     * Mengganti password akun sendiri dengan memverifikasi password lama terlebih dahulu.
     */
    public boolean gantiPasswordDenganVerifikasi(int id, String passwordLama, String passwordBaru) {
        if (id <= 0 || passwordLama == null || passwordLama.isEmpty()) {
            return false;
        }
        if (validasiPassword(passwordBaru) != null) {
            return false;
        }

        String oldHash = DatabaseConnection.hashPassword(passwordLama);
        String cekSql = "SELECT COUNT(*) FROM pengguna WHERE id = ? AND password_hash = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(cekSql)) {

            ps.setInt(1, id);
            ps.setString(2, oldHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) == 0) {
                    return false;
                }
            }
        } catch (SQLException e) {
            System.err.println("Gagal memverifikasi password lama: " + e.getMessage());
            return false;
        }

        return ubahPasswordPengguna(id, passwordBaru);
    }

    /**
     * Menghitung jumlah akun dengan role PENGELOLA di dalam database.
     */
    public int hitungJumlahPengelola() {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE UPPER(role) = 'PENGELOLA'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Gagal menghitung jumlah pengelola: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Menghapus akun pengguna berdasarkan ID.
     * Mencegah penghapusan jika hanya tersisa 1 akun PENGELOLA.
     */
    public boolean hapusPengguna(int id) {
        if (id <= 0) {
            return false;
        }
        if (penggunaAktif != null && penggunaAktif.getId() == id) {
            return false;
        }

        // [MODUL 3 - Perulangan For-Each] & [MODUL 2 - Pengkondisian If-Else]
        // Pastikan tidak menghapus satu-satunya akun PENGELOLA
        ArrayList<Pengguna> semua = ambilSemuaPengguna();
        Pengguna target = null;
        for (Pengguna p : semua) {
            if (p.getId() == id) {
                target = p;
                break;
            }
        }
        if (target == null) {
            return false;
        }
        if (target.isPengelola() && hitungJumlahPengelola() <= 1) {
            return false;
        }

        String sql = "DELETE FROM pengguna WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Gagal menghapus pengguna: " + e.getMessage());
            return false;
        }
    }
}
