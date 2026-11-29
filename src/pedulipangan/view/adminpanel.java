package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Kategori;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AuthService;
import pedulipangan.service.MakananService;

/**
 * Halaman Panel Administrasi & Pengaturan Sistem (adminpanel).
 * Menyediakan fitur manajemen akun pengguna, pengaturan/reset password login,
 * ganti password cepat akun aktif, pengelolaan master kategori makanan,
 * serta pemeliharaan database SQLite.
 */
@SuppressWarnings("serial")
public class adminpanel extends JPanel {

    private final Pengguna penggunaAktif;
    private final AuthService authService;
    private final MakananService makananService;
    private final Runnable onDataChangedCallback;

    // Komponen KPI Ringkasan Admin
    private JLabel lblKpiTotalUser;
    private JLabel lblKpiSubTotalUser;
    private JLabel lblKpiSesiAktif;
    private JLabel lblKpiSubSesiAktif;
    private JLabel lblKpiTotalKategori;
    private JLabel lblKpiSubTotalKategori;
    private JLabel lblKpiStatusDb;
    private JLabel lblKpiSubStatusDb;

    // Tabel & Data Pengguna
    private JTable tblPengguna;
    private DefaultTableModel modelPengguna;
    private ArrayList<Pengguna> daftarPengguna = new ArrayList<>();

    // Form Ganti Password Cepat (Akun Aktif)
    private JLabel lblInfoAkunSaya;
    private JPasswordField txtPassLama;
    private JPasswordField txtPassBaru;
    private JPasswordField txtPassKonfirmasi;
    private JCheckBox chkLihatPassword;
    private char defaultEchoChar;

    // Tabel & Data Master Kategori
    private JTable tblKategori;
    private DefaultTableModel modelKategori;
    private ArrayList<Kategori> daftarKategori = new ArrayList<>();

    public adminpanel(Pengguna penggunaAktif,
                      AuthService authService,
                      MakananService makananService,
                      Runnable onDataChangedCallback) {
        this.penggunaAktif = penggunaAktif != null
                ? penggunaAktif
                : new Pengguna(1, "admin", "", "Pengelola Kantin", "PENGELOLA");
        this.authService = authService != null ? authService : new AuthService();
        this.makananService = makananService != null ? makananService : new MakananService();
        this.onDataChangedCallback = onDataChangedCallback;

        initComponents();
        muatDataAdmin();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.ColorBG_NEUTRAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Baris Atas: 4 Kartu KPI Administrasi
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setBackground(UIStyle.ColorBG_NEUTRAL);

        lblKpiTotalUser = new JLabel("0 Akun");
        lblKpiSubTotalUser = new JLabel("0 Pengelola | 0 Petugas");
        kpiGrid.add(buatKartuKpi("TOTAL AKUN PENGGUNA", lblKpiTotalUser, lblKpiSubTotalUser, UIStyle.PRIMARY_GREEN));

        lblKpiSesiAktif = new JLabel(penggunaAktif.getUsername());
        lblKpiSubSesiAktif = new JLabel("Role: " + penggunaAktif.getRole());
        kpiGrid.add(buatKartuKpi("AKUN SEDANG LOGIN", lblKpiSesiAktif, lblKpiSubSesiAktif, UIStyle.INFO_TEAL));

        lblKpiTotalKategori = new JLabel("0 Kategori");
        lblKpiSubTotalKategori = new JLabel("Master kategori makanan");
        kpiGrid.add(buatKartuKpi("MASTER KATEGORI", lblKpiTotalKategori, lblKpiSubTotalKategori, UIStyle.WARNING_AMBER));

        lblKpiStatusDb = new JLabel("0 Catatan");
        lblKpiSubStatusDb = new JLabel("SQLite: pedulipangan.db");
        kpiGrid.add(buatKartuKpi("DATABASE & CATATAN", lblKpiStatusDb, lblKpiSubStatusDb, UIStyle.SIDEBAR_BG));

        add(kpiGrid, BorderLayout.NORTH);

        // 2. Area Tengah: 2 Kolom (Kiri = Manajemen Pengguna & Password, Kanan = Ganti Password Cepat & Master Data)
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        centerGrid.setBackground(UIStyle.ColorBG_NEUTRAL);

        JPanel panelKiriPengguna = buatPanelManajemenPengguna();
        JPanel panelKananPengaturan = buatPanelKananPengaturan();

        centerGrid.add(panelKiriPengguna);
        centerGrid.add(panelKananPengaturan);

        add(centerGrid, BorderLayout.CENTER);
    }

    private JPanel buatKartuKpi(String judul, JLabel lblUtama, JLabel lblSub, Color warnaAksen) {
        JPanel card = UIStyle.createAccentCardPanel(warnaAksen, 12, 16, 12, 16);
        card.setLayout(new BorderLayout(4, 6));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblUtama.setFont(UIStyle.FONT_KPI_VALUE);
        lblUtama.setForeground(UIStyle.TEXT_DARK);

        lblSub.setFont(UIStyle.FONT_SMALL_BOLD);
        lblSub.setForeground(warnaAksen);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblUtama, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Membuat panel kiri untuk mengelola daftar akun pengguna, reset password login,
     * tambah akun baru, ubah profil/role, dan hapus akun.
     */
    private JPanel buatPanelManajemenPengguna() {
        JPanel card = UIStyle.createCardPanel(18, 20, 18, 20);
        card.setLayout(new BorderLayout(12, 12));

        // Header Kartu
        JPanel headerBox = new JPanel(new BorderLayout(8, 2));
        headerBox.setOpaque(false);

        JLabel lblTitle = new JLabel("Manajemen Akun Pengguna & Password Login");
        lblTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        String teksHakAkses = penggunaAktif.isPengelola()
                ? "Mode Pengelola: Akses penuh kelola semua akun & reset password"
                : "Mode Petugas: Hanya dapat melihat daftar & mengubah password akun sendiri";
        JLabel lblSub = new JLabel(teksHakAkses);
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(penggunaAktif.isPengelola() ? UIStyle.PRIMARY_GREEN : UIStyle.WARNING_AMBER);

        headerBox.add(lblTitle, BorderLayout.NORTH);
        headerBox.add(lblSub, BorderLayout.SOUTH);
        card.add(headerBox, BorderLayout.NORTH);

        // Tabel Daftar Pengguna
        String[] kolom = {"ID", "Username", "Nama Lengkap", "Role", "Status Sesi"};
        modelPengguna = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPengguna = new JTable(modelPengguna);
        UIStyle.styleTable(tblPengguna);
        tblPengguna.getColumnModel().getColumn(0).setMaxWidth(48);
        tblPengguna.getColumnModel().getColumn(1).setPreferredWidth(95);
        tblPengguna.getColumnModel().getColumn(2).setPreferredWidth(165);
        tblPengguna.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblPengguna.getColumnModel().getColumn(4).setPreferredWidth(95);

        JScrollPane scrollUser = new JScrollPane(tblPengguna);
        scrollUser.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        card.add(scrollUser, BorderLayout.CENTER);

        // Panel Tombol Aksi Pengguna (2 Baris agar Rapi & Jelas)
        JPanel actionContainer = new JPanel(new GridLayout(2, 2, 8, 8));
        actionContainer.setOpaque(false);

        JButton btnTambahUser = UIStyle.createPrimaryButton("+ Tambah Akun Baru");
        JButton btnResetPass = UIStyle.createPrimaryButton("Atur / Reset Password");
        JButton btnEditUser = UIStyle.createSecondaryButton("Edit Profil & Role");
        JButton btnHapusUser = UIStyle.createDangerButton("Hapus Akun Terpilih");

        btnTambahUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogTambahPengguna();
            }
        });

        btnResetPass.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogAturPassword();
            }
        });

        btnEditUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogEditPengguna();
            }
        });

        btnHapusUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusPenggunaTerpilih();
            }
        });

        actionContainer.add(btnTambahUser);
        actionContainer.add(btnResetPass);
        actionContainer.add(btnEditUser);
        actionContainer.add(btnHapusUser);

        card.add(actionContainer, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Membuat panel kanan yang memuat:
     * (1) Form Ganti Password Cepat untuk akun yang sedang login,
     * (2) Manajemen Master Kategori Makanan & Pemeliharaan Database.
     */
    private JPanel buatPanelKananPengaturan() {
        JPanel rightStack = new JPanel(new BorderLayout(0, 16));
        rightStack.setOpaque(false);

        // 1. Kartu Atas: Form Ganti Password Login Cepat (Akun Aktif)
        JPanel passCard = UIStyle.createCardPanel(16, 20, 16, 20);
        passCard.setLayout(new BorderLayout(10, 10));

        JPanel passHeader = new JPanel(new BorderLayout());
        passHeader.setOpaque(false);
        JLabel lblPassTitle = new JLabel("Ganti Password Login Cepat (Akun Saya)");
        lblPassTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblPassTitle.setForeground(UIStyle.PRIMARY_GREEN);

        lblInfoAkunSaya = new JLabel("Akun Aktif: " + penggunaAktif.getUsername() + " (" + penggunaAktif.getNama() + ")");
        lblInfoAkunSaya.setFont(UIStyle.FONT_SMALL_BOLD);
        lblInfoAkunSaya.setForeground(UIStyle.TEXT_MUTED);

        passHeader.add(lblPassTitle, BorderLayout.NORTH);
        passHeader.add(lblInfoAkunSaya, BorderLayout.SOUTH);
        passCard.add(passHeader, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Password Lama
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        JLabel lblLama = new JLabel("Password Saat Ini *");
        lblLama.setFont(UIStyle.FONT_BOLD);
        formGrid.add(lblLama, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPassLama = new JPasswordField();
        UIStyle.styleTextField(txtPassLama);
        defaultEchoChar = txtPassLama.getEchoChar();
        formGrid.add(txtPassLama, gbc);

        // Password Baru
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel lblBaru = new JLabel("Password Baru *");
        lblBaru.setFont(UIStyle.FONT_BOLD);
        formGrid.add(lblBaru, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPassBaru = new JPasswordField();
        UIStyle.styleTextField(txtPassBaru);
        txtPassBaru.setToolTipText("Minimal 4 karakter");
        formGrid.add(txtPassBaru, gbc);

        // Konfirmasi Password Baru
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        JLabel lblKonf = new JLabel("Ulangi Password Baru *");
        lblKonf.setFont(UIStyle.FONT_BOLD);
        formGrid.add(lblKonf, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPassKonfirmasi = new JPasswordField();
        UIStyle.styleTextField(txtPassKonfirmasi);
        formGrid.add(txtPassKonfirmasi, gbc);

        // Checkbox Tampilkan Password
        gbc.gridx = 1;
        gbc.gridy = 3;
        chkLihatPassword = new JCheckBox("Tampilkan karakter password");
        chkLihatPassword.setOpaque(false);
        chkLihatPassword.setFont(UIStyle.FONT_SMALL);
        chkLihatPassword.setForeground(UIStyle.TEXT_MUTED);
        chkLihatPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char echo = chkLihatPassword.isSelected() ? (char) 0 : defaultEchoChar;
                txtPassLama.setEchoChar(echo);
                txtPassBaru.setEchoChar(echo);
                txtPassKonfirmasi.setEchoChar(echo);
            }
        });
        formGrid.add(chkLihatPassword, gbc);

        passCard.add(formGrid, BorderLayout.CENTER);

        JPanel passBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        passBtnRow.setOpaque(false);

        JButton btnSimpanPassSaya = UIStyle.createPrimaryButton("Simpan Password Baru");
        JButton btnResetFormPass = UIStyle.createSecondaryButton("Bersihkan");

        btnSimpanPassSaya.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simpanPasswordAkunSendiri();
            }
        });

        btnResetFormPass.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bersihkanFormPasswordSendiri();
            }
        });

        passBtnRow.add(btnSimpanPassSaya);
        passBtnRow.add(btnResetFormPass);
        passCard.add(passBtnRow, BorderLayout.SOUTH);

        rightStack.add(passCard, BorderLayout.NORTH);

        // 2. Kartu Bawah: Master Kategori Makanan & Pemeliharaan Database
        JPanel masterCard = UIStyle.createCardPanel(16, 20, 16, 20);
        masterCard.setLayout(new BorderLayout(10, 10));

        JLabel lblMasterTitle = new JLabel("Master Kategori Makanan & Pemeliharaan Database");
        lblMasterTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblMasterTitle.setForeground(UIStyle.TEXT_DARK);
        masterCard.add(lblMasterTitle, BorderLayout.NORTH);

        String[] colKat = {"ID", "Nama Kategori", "Catatan Terkait"};
        modelKategori = new DefaultTableModel(colKat, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKategori = new JTable(modelKategori);
        UIStyle.styleTable(tblKategori);
        tblKategori.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane scrollKat = new JScrollPane(tblKategori);
        scrollKat.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        masterCard.add(scrollKat, BorderLayout.CENTER);

        // Tombol Kategori & Pemeliharaan Database
        JPanel bottomMaster = new JPanel(new GridLayout(2, 1, 6, 6));
        bottomMaster.setOpaque(false);

        JPanel katBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        katBtnRow.setOpaque(false);

        JButton btnTambahKat = UIStyle.createPrimaryButton("+ Kategori");
        JButton btnEditKat = UIStyle.createSecondaryButton("Ubah Nama");
        JButton btnHapusKat = UIStyle.createSecondaryButton("Hapus Kategori");

        btnTambahKat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambahKategoriBaru();
            }
        });

        btnEditKat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahKategoriTerpilih();
            }
        });

        btnHapusKat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusKategoriTerpilih();
            }
        });

        katBtnRow.add(btnTambahKat);
        katBtnRow.add(btnEditKat);
        katBtnRow.add(btnHapusKat);

        JPanel dbBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        dbBtnRow.setOpaque(false);

        JButton btnSeedContoh = UIStyle.createSecondaryButton("Reset Data Contoh (7 Hari)");
        JButton btnKosongkanCatatan = UIStyle.createDangerButton("Kosongkan Semua Catatan");

        btnSeedContoh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesIsiUlangDataContoh();
            }
        });

        btnKosongkanCatatan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesKosongkanSemuaCatatan();
            }
        });

        dbBtnRow.add(btnSeedContoh);
        dbBtnRow.add(btnKosongkanCatatan);

        bottomMaster.add(katBtnRow);
        bottomMaster.add(dbBtnRow);

        masterCard.add(bottomMaster, BorderLayout.SOUTH);
        rightStack.add(masterCard, BorderLayout.CENTER);

        return rightStack;
    }

    /**
     * Memuat seluruh data pengguna, kategori, dan statistik sistem ke dalam Panel Admin.
     */
    public final void muatDataAdmin() {
        // 1. Muat Daftar Pengguna
        this.daftarPengguna = authService.ambilSemuaPengguna();
        modelPengguna.setRowCount(0);

        int jmlPengelola = 0;
        int jmlPetugas = 0;

        for (int i = 0; i < daftarPengguna.size(); i++) {
            Pengguna p = daftarPengguna.get(i);
            if (p.isPengelola()) {
                jmlPengelola++;
            } else {
                jmlPetugas++;
            }

            boolean sedangAktif = (penggunaAktif != null && p.getId() == penggunaAktif.getId());
            if (sedangAktif) {
                penggunaAktif.setUsername(p.getUsername());
                penggunaAktif.setNama(p.getNama());
                penggunaAktif.setRole(p.getRole());
            }

            modelPengguna.addRow(new Object[]{
                p.getId(),
                p.getUsername(),
                p.getNama(),
                p.getRole(),
                sedangAktif ? "\u25CF Sedang Login" : "Terdaftar"
            });
        }

        // 2. Muat Daftar Kategori
        this.daftarKategori = makananService.ambilSemuaKategori();
        modelKategori.setRowCount(0);
        for (int i = 0; i < daftarKategori.size(); i++) {
            Kategori k = daftarKategori.get(i);
            int jmlCatatan = makananService.hitungCatatanPerKategori(k.getId());
            modelKategori.addRow(new Object[]{
                k.getId(),
                k.getNamaKategori(),
                jmlCatatan + " catatan"
            });
        }

        // 3. Perbarui Kartu KPI
        lblKpiTotalUser.setText(daftarPengguna.size() + " Akun");
        lblKpiSubTotalUser.setText(jmlPengelola + " Pengelola | " + jmlPetugas + " Petugas");

        lblKpiSesiAktif.setText(penggunaAktif.getUsername());
        lblKpiSubSesiAktif.setText(penggunaAktif.getNama() + " (" + penggunaAktif.getRole() + ")");
        lblInfoAkunSaya.setText("Akun Aktif: " + penggunaAktif.getUsername() + " \u2014 " + penggunaAktif.getNama());

        lblKpiTotalKategori.setText(daftarKategori.size() + " Kategori");
        lblKpiSubTotalKategori.setText("Digunakan pada form & analisis");

        ArrayList<CatatanSisa> semuaCatatan = makananService.ambilSemuaCatatan();
        File dbFile = new File("pedulipangan.db");
        long ukuranKb = dbFile.exists() ? Math.max(1, dbFile.length() / 1024) : 0;
        lblKpiStatusDb.setText(semuaCatatan.size() + " Catatan");
        lblKpiSubStatusDb.setText("SQLite: pedulipangan.db (" + ukuranKb + " KB)");
    }

    private Pengguna getPenggunaTerpilih() {
        int row = tblPengguna.getSelectedRow();
        if (row < 0 || row >= daftarPengguna.size()) {
            return null;
        }
        return daftarPengguna.get(row);
    }

    private Kategori getKategoriTerpilih() {
        int row = tblKategori.getSelectedRow();
        if (row < 0 || row >= daftarKategori.size()) {
            return null;
        }
        return daftarKategori.get(row);
    }

    /**
     * Menyimpan perubahan password akun yang sedang login melalui form cepat di sebelah kanan.
     */
    private void simpanPasswordAkunSendiri() {
        String passLama = new String(txtPassLama.getPassword());
        String passBaru = new String(txtPassBaru.getPassword());
        String passKonf = new String(txtPassKonfirmasi.getPassword());

        if (passLama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan password saat ini untuk verifikasi keamanan!",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            txtPassLama.requestFocusInWindow();
            return;
        }

        String errPass = authService.validasiPassword(passBaru);
        if (errPass != null) {
            JOptionPane.showMessageDialog(this, errPass, "Validasi Password", JOptionPane.WARNING_MESSAGE);
            txtPassBaru.requestFocusInWindow();
            return;
        }

        if (!passBaru.equals(passKonf)) {
            JOptionPane.showMessageDialog(this,
                    "Konfirmasi password baru tidak sama dengan password baru!",
                    "Konfirmasi Tidak Cocok", JOptionPane.WARNING_MESSAGE);
            txtPassKonfirmasi.requestFocusInWindow();
            return;
        }

        boolean berhasil = authService.gantiPasswordDenganVerifikasi(
                penggunaAktif.getId(), passLama, passBaru
        );

        if (berhasil) {
            bersihkanFormPasswordSendiri();
            JOptionPane.showMessageDialog(this,
                    "Password login untuk akun '" + penggunaAktif.getUsername() + "' berhasil diperbarui!\n"
                    + "Silakan gunakan password baru ini pada saat login berikutnya.",
                    "Password Berhasil Diubah", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Password saat ini tidak sesuai! Periksa kembali password lama Anda.",
                    "Verifikasi Gagal", JOptionPane.ERROR_MESSAGE);
            txtPassLama.requestFocusInWindow();
        }
    }

    private void bersihkanFormPasswordSendiri() {
        txtPassLama.setText("");
        txtPassBaru.setText("");
        txtPassKonfirmasi.setText("");
        chkLihatPassword.setSelected(false);
        txtPassLama.setEchoChar(defaultEchoChar);
        txtPassBaru.setEchoChar(defaultEchoChar);
        txtPassKonfirmasi.setEchoChar(defaultEchoChar);
    }

    /**
     * Menampilkan dialog untuk menambahkan akun pengguna baru (khusus PENGELOLA).
     */
    private void tampilkanDialogTambahPengguna() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun dengan role PENGELOLA (Admin) yang dapat menambahkan akun baru.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtUser = new JTextField(18);
        JTextField txtNama = new JTextField(18);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"PETUGAS", "PENGELOLA"});
        JPasswordField txtPass1 = new JPasswordField(18);
        JPasswordField txtPass2 = new JPasswordField(18);
        final char echoDefault = txtPass1.getEchoChar();
        final JCheckBox chkShow = new JCheckBox("Tampilkan password");
        chkShow.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char c = chkShow.isSelected() ? (char) 0 : echoDefault;
                txtPass1.setEchoChar(c);
                txtPass2.setEchoChar(c);
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Username Login (tanpa spasi, min. 3 karakter):"));
        panel.add(txtUser);
        panel.add(new JLabel("Nama Lengkap & Jabatan:"));
        panel.add(txtNama);
        panel.add(new JLabel("Role / Hak Akses:"));
        panel.add(cmbRole);
        panel.add(new JLabel("Password Awal (min. 4 karakter):"));
        panel.add(txtPass1);
        panel.add(new JLabel("Konfirmasi Password Awal:"));
        panel.add(txtPass2);
        panel.add(chkShow);

        int res = JOptionPane.showConfirmDialog(
                this, panel, "Tambah Akun Pengguna Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String username = txtUser.getText() != null ? txtUser.getText().trim() : "";
        String nama = txtNama.getText() != null ? txtNama.getText().trim() : "";
        String role = (String) cmbRole.getSelectedItem();
        String pass1 = new String(txtPass1.getPassword());
        String pass2 = new String(txtPass2.getPassword());

        String errProfil = authService.validasiProfilPengguna(username, nama, role);
        if (errProfil != null) {
            JOptionPane.showMessageDialog(this, errProfil, "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (authService.isUsernameSudahAda(username, -1)) {
            JOptionPane.showMessageDialog(this,
                    "Username '" + username + "' sudah digunakan oleh akun lain!",
                    "Username Duplikat", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String errPass = authService.validasiPassword(pass1);
        if (errPass != null) {
            JOptionPane.showMessageDialog(this, errPass, "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pass1.equals(pass2)) {
            JOptionPane.showMessageDialog(this,
                    "Konfirmasi password tidak cocok!",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.tambahPengguna(username, pass1, nama, role)) {
            muatDataAdmin();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Akun baru '" + username + "' (" + role + ") berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan akun pengguna ke database.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menampilkan dialog untuk mengatur atau me-reset password login pengguna terpilih di tabel.
     */
    private void tampilkanDialogAturPassword() {
        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu akun pengguna pada tabel di atas terlebih dahulu untuk diatur password-nya.",
                    "Pilih Akun Pengguna", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean akunSendiri = (target.getId() == penggunaAktif.getId());
        if (!penggunaAktif.isPengelola() && !akunSendiri) {
            JOptionPane.showMessageDialog(this,
                    "Akun PETUGAS hanya dapat mengubah password miliknya sendiri.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JPasswordField txtPassBaruDialog = new JPasswordField(18);
        JPasswordField txtPassKonfDialog = new JPasswordField(18);
        final char echoDef = txtPassBaruDialog.getEchoChar();
        final JCheckBox chkShow = new JCheckBox("Tampilkan karakter password");
        chkShow.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char c = chkShow.isSelected() ? (char) 0 : echoDef;
                txtPassBaruDialog.setEchoChar(c);
                txtPassKonfDialog.setEchoChar(c);
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        JLabel lblTargetInfo = new JLabel("Target Akun: " + target.getUsername() + " (" + target.getNama() + ")");
        lblTargetInfo.setFont(UIStyle.FONT_BOLD);
        lblTargetInfo.setForeground(UIStyle.PRIMARY_GREEN);
        panel.add(lblTargetInfo);
        panel.add(new JLabel("Masukkan Password Login Baru (min. 4 karakter):"));
        panel.add(txtPassBaruDialog);
        panel.add(new JLabel("Konfirmasi Password Login Baru:"));
        panel.add(txtPassKonfDialog);
        panel.add(chkShow);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Atur / Reset Password Login: " + target.getUsername(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String p1 = new String(txtPassBaruDialog.getPassword());
        String p2 = new String(txtPassKonfDialog.getPassword());

        String err = authService.validasiPassword(p1);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!p1.equals(p2)) {
            JOptionPane.showMessageDialog(this,
                    "Konfirmasi password baru tidak cocok!",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.ubahPasswordPengguna(target.getId(), p1)) {
            JOptionPane.showMessageDialog(this,
                    "Password login untuk akun '" + target.getUsername() + "' berhasil diperbarui!",
                    "Password Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui password pengguna di database.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menampilkan dialog untuk mengedit username, nama lengkap, dan role pengguna terpilih.
     */
    private void tampilkanDialogEditPengguna() {
        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu akun pengguna pada tabel terlebih dahulu untuk diedit.",
                    "Pilih Akun Pengguna", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean akunSendiri = (target.getId() == penggunaAktif.getId());
        if (!penggunaAktif.isPengelola() && !akunSendiri) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengubah profil pengguna lain.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtUser = new JTextField(target.getUsername(), 18);
        JTextField txtNama = new JTextField(target.getNama(), 18);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"PENGELOLA", "PETUGAS"});
        cmbRole.setSelectedItem(target.getRole().toUpperCase());
        if (!penggunaAktif.isPengelola()) {
            cmbRole.setEnabled(false);
        }

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Username Login:"));
        panel.add(txtUser);
        panel.add(new JLabel("Nama Lengkap & Jabatan:"));
        panel.add(txtNama);
        panel.add(new JLabel("Role / Hak Akses:"));
        panel.add(cmbRole);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Edit Profil Pengguna #" + target.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String usernameBaru = txtUser.getText() != null ? txtUser.getText().trim() : "";
        String namaBaru = txtNama.getText() != null ? txtNama.getText().trim() : "";
        String roleBaru = (String) cmbRole.getSelectedItem();

        String err = authService.validasiProfilPengguna(usernameBaru, namaBaru, roleBaru);
        if (err != null) {
            JOptionPane.showMessageDialog(this, err, "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (authService.isUsernameSudahAda(usernameBaru, target.getId())) {
            JOptionPane.showMessageDialog(this,
                    "Username '" + usernameBaru + "' sudah digunakan oleh akun lain!",
                    "Username Duplikat", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (target.isPengelola() && "PETUGAS".equalsIgnoreCase(roleBaru) && authService.hitungJumlahPengelola() <= 1) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengubah role satu-satunya akun PENGELOLA menjadi PETUGAS!",
                    "Proteksi Admin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.perbaruiProfilPengguna(target.getId(), usernameBaru, namaBaru, roleBaru)) {
            if (akunSendiri) {
                penggunaAktif.setUsername(usernameBaru);
                penggunaAktif.setNama(namaBaru);
                penggunaAktif.setRole(roleBaru);
            }
            muatDataAdmin();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Profil pengguna '" + usernameBaru + "' berhasil diperbarui.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui profil pengguna.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menghapus akun pengguna terpilih dengan proteksi akun aktif dan akun pengelola terakhir.
     */
    private void hapusPenggunaTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun dengan role PENGELOLA yang dapat menghapus akun pengguna.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu akun pengguna pada tabel terlebih dahulu untuk dihapus.",
                    "Pilih Akun Pengguna", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (target.getId() == penggunaAktif.getId()) {
            JOptionPane.showMessageDialog(this,
                    "Anda tidak dapat menghapus akun yang sedang Anda gunakan untuk login saat ini!",
                    "Proteksi Sesi Aktif", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (target.isPengelola() && authService.hitungJumlahPengelola() <= 1) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat menghapus satu-satunya akun PENGELOLA pada sistem!",
                    "Proteksi Admin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                String.format("Apakah Anda yakin ingin menghapus akun '%s' (%s)?",
                        target.getUsername(), target.getNama()),
                "Konfirmasi Hapus Akun",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (jawab == JOptionPane.YES_OPTION) {
            if (authService.hapusPengguna(target.getId())) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
                JOptionPane.showMessageDialog(this,
                        "Akun pengguna '" + target.getUsername() + "' berhasil dihapus.",
                        "Terhapus", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus akun pengguna.",
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Menambahkan kategori makanan baru ke tabel kategori.
     */
    private void tambahKategoriBaru() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menambah master kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaKat = JOptionPane.showInputDialog(
                this,
                "Masukkan nama kategori makanan baru:",
                "Tambah Master Kategori",
                JOptionPane.PLAIN_MESSAGE
        );
        if (namaKat == null || namaKat.trim().isEmpty()) {
            return;
        }

        if (makananService.tambahKategori(namaKat.trim())) {
            muatDataAdmin();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Kategori '" + namaKat.trim() + "' berhasil ditambahkan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambah kategori (nama kategori mungkin sudah ada).",
                    "Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Mengubah nama kategori makanan yang dipilih pada tabel kategori.
     */
    private void ubahKategoriTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengubah master kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori target = getKategoriTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu kategori pada tabel master kategori terlebih dahulu.",
                    "Pilih Kategori", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaBaru = (String) JOptionPane.showInputDialog(
                this,
                "Masukkan nama baru untuk kategori '" + target.getNamaKategori() + "':",
                "Ubah Nama Kategori",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                target.getNamaKategori()
        );
        if (namaBaru == null || namaBaru.trim().isEmpty()) {
            return;
        }

        if (makananService.perbaruiKategori(target.getId(), namaBaru.trim())) {
            muatDataAdmin();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Kategori berhasil diperbarui menjadi '" + namaBaru.trim() + "'.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui nama kategori.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menghapus kategori makanan terpilih apabila belum digunakan oleh catatan sisa.
     */
    private void hapusKategoriTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menghapus master kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori target = getKategoriTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu kategori pada tabel master kategori terlebih dahulu.",
                    "Pilih Kategori", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int dipakai = makananService.hitungCatatanPerKategori(target.getId());
        if (dipakai > 0) {
            JOptionPane.showMessageDialog(this,
                    "Kategori '" + target.getNamaKategori() + "' sedang digunakan oleh " + dipakai + " catatan sisa.\n"
                    + "Kategori yang memiliki catatan tidak dapat dihapus demi menjaga integritas data.",
                    "Kategori Sedang Digunakan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Hapus kategori '" + target.getNamaKategori() + "'?",
                "Konfirmasi Hapus Kategori",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (makananService.hapusKategori(target.getId())) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
                JOptionPane.showMessageDialog(this,
                        "Kategori '" + target.getNamaKategori() + "' berhasil dihapus.",
                        "Terhapus", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Mengisi ulang 22 catatan contoh selama 7 hari terakhir (fitur pemeliharaan database).
     */
    private void prosesIsiUlangDataContoh() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat melakukan reset data contoh.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Tindakan ini akan mengganti seluruh catatan sisa makanan saat ini\n"
                + "dengan 22 data contoh standar selama 7 hari terakhir.\n\n"
                + "Lanjutkan reset data contoh?",
                "Konfirmasi Reset Data Contoh",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (DatabaseConnection.isiUlangCatatanContoh()) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
                JOptionPane.showMessageDialog(this,
                        "Data contoh 7 hari terakhir berhasil dimuat ulang ke database.",
                        "Reset Berhasil", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    /**
     * Mengosongkan seluruh catatan sisa makanan di database setelah konfirmasi ganda.
     */
    private void prosesKosongkanSemuaCatatan() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengosongkan seluruh catatan database.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "PERINGATAN: Seluruh data catatan sisa makanan akan dihapus permanen!\n"
                + "Apakah Anda yakin ingin mengosongkan seluruh catatan?",
                "Konfirmasi Kosongkan Catatan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (makananService.hapusSemuaCatatan()) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
                JOptionPane.showMessageDialog(this,
                        "Seluruh catatan sisa makanan berhasil dikosongkan.",
                        "Database Dikosongkan", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}
