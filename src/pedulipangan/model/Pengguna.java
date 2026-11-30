package pedulipangan.model;

/**
 * [MODUL 5 - OOP I: Class, Object, Constructor & Encapsulation (Setter/Getter)]
 * Model entitas Pengguna aplikasi PeduliPangan (Petugas atau Pengelola Kantin).
 */
public class Pengguna {

    // [MODUL 1 - Variabel & Tipe Data] & [MODUL 5 - Encapsulation (atribut private)]
    private int id;
    private String username;
    private String passwordHash;
    private String nama;
    private String role;
    private boolean aktif;

    // [MODUL 5 - Constructor Overloading (Default Constructor & Parameterized Constructor)]
    public Pengguna() {
        this.aktif = true;
    }

    public Pengguna(int id, String username, String passwordHash, String nama, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.nama = nama;
        this.role = role;
        this.aktif = true;
    }

    /**
     * [MODUL 4 - Function Non-Void (Mengembalikan boolean)]
     * Memeriksa apakah pengguna memiliki hak akses sebagai Pengelola Kantin.
     */
    public boolean isPengelola() {
        return "PENGELOLA".equalsIgnoreCase(this.role);
    }

    // [MODUL 5 - Encapsulation: Method Getter dan Setter]
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
