package pedulipangan.view;

import java.awt.BorderLayout;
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
 * [MODUL 6 - OOP II: Inheritance (adminpanel extends JPanel)]
 * [MODUL 8 - GUI Java Swing & Integrasi Database SQLite]
 * Halaman Pengaturan & Administrasi Sistem (adminpanel).
 * Dirancang dengan tata letak pengaturan modern: header konteks sesi di bagian atas,
 * tabel manajemen akun dengan toolbar terintegrasi di kiri, serta form keamanan password
 * dan pengelolaan master kategori di kanan.
 */
@SuppressWarnings("serial")
public class adminpanel extends JPanel {

    // [MODUL 1 - Variabel & Tipe Data] & [MODUL 5 - Encapsulation (atribut private)]
    private final Pengguna penggunaAktif;
    private final AuthService authService;
    private final MakananService makananService;
    private final Runnable onDataChangedCallback;

    // Baris Konteks Atas
    private JLabel lblSesiInfo;
    private JLabel lblStatistikSistem;

    // Tabel & Data Pengguna
    private JTable tblPengguna;
    private DefaultTableModel modelPengguna;
    private ArrayList<Pengguna> daftarPengguna = new ArrayList<>();

    // Form Ganti Password Akun Sendiri
    private JLabel lblSubAkunSaya;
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
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Baris Konteks Sesi & Ringkasan Sistem
        JPanel contextBar = new JPanel(new BorderLayout(12, 0));
        contextBar.setBackground(UIStyle.TABLE_HEADER_BG);
        contextBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        lblSesiInfo = new JLabel("Sesi Aktif: -");
        lblSesiInfo.setFont(UIStyle.FONT_BOLD);
        lblSesiInfo.setForeground(UIStyle.TEXT_DARK);

        lblStatistikSistem = new JLabel("0 Akun  \u00B7  0 Kategori  \u00B7  pedulipangan.db");
        lblStatistikSistem.setFont(UIStyle.FONT_SMALL);
        lblStatistikSistem.setForeground(UIStyle.TEXT_MUTED);

        contextBar.add(lblSesiInfo, BorderLayout.WEST);
        contextBar.add(lblStatistikSistem, BorderLayout.EAST);
        add(contextBar, BorderLayout.NORTH);

        // 2. Area Utama: 2 Kolom (Kiri = Daftar Akun Pengguna, Kanan = Keamanan Password & Master Kategori)
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        centerGrid.setOpaque(false);

        centerGrid.add(buatPanelManajemenPengguna());
        centerGrid.add(buatPanelKananPengaturan());

        add(centerGrid, BorderLayout.CENTER);
    }

    /**
     * Panel kiri: Daftar akun pengguna dengan tombol "+ Tambah Akun" di header
     * dan baris aksi inline di bagian bawah tabel.
     */
    private JPanel buatPanelManajemenPengguna() {
        JPanel card = UIStyle.createCardPanel(16, 18, 16, 18);
        card.setLayout(new BorderLayout(12, 12));

        // Header Kartu + Tombol Tambah di Kanan
        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        JLabel lblTitle = new JLabel("Akun Pengguna");
        lblTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblTitle.setForeground(UIStyle.TEXT_DARK);

        String subTeks = penggunaAktif.isPengelola()
                ? "Kelola akun pengelola dan petugas operasional"
                : "Daftar akun terdaftar (ubah password akun Anda di panel kanan)";
        JLabel lblSub = new JLabel(subTeks);
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);

        titleStack.add(lblTitle);
        titleStack.add(lblSub);
        headerRow.add(titleStack, BorderLayout.WEST);

        JButton btnTambahUser = UIStyle.createPrimaryButton("+ Tambah Akun");
        btnTambahUser.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogTambahPengguna();
            }
        });
        JPanel rightBtnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightBtnWrap.setOpaque(false);
        rightBtnWrap.add(btnTambahUser);
        headerRow.add(rightBtnWrap, BorderLayout.EAST);

        card.add(headerRow, BorderLayout.NORTH);

        // [MODUL 1 - Array 1 Dimensi (String[]) untuk definisi kolom JTable]
        // Tabel Daftar Pengguna
        String[] kolom = {"ID", "Username", "Nama Lengkap", "Peran", "Status"};
        modelPengguna = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPengguna = new JTable(modelPengguna);
        UIStyle.styleTable(tblPengguna);
        tblPengguna.getColumnModel().getColumn(0).setMaxWidth(46);
        tblPengguna.getColumnModel().getColumn(1).setPreferredWidth(90);
        tblPengguna.getColumnModel().getColumn(2).setPreferredWidth(160);
        tblPengguna.getColumnModel().getColumn(3).setPreferredWidth(88);
        tblPengguna.getColumnModel().getColumn(4).setPreferredWidth(85);

        JScrollPane scrollUser = new JScrollPane(tblPengguna);
        scrollUser.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        card.add(scrollUser, BorderLayout.CENTER);

        // Toolbar Aksi Baris Terpilih
        JPanel bottomToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottomToolbar.setOpaque(false);

        JButton btnResetPass = UIStyle.createSecondaryButton("Atur Password...");
        JButton btnEditUser = UIStyle.createSecondaryButton("Edit Profil...");
        JButton btnHapusUser = UIStyle.createDangerButton("Hapus Akun");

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

        bottomToolbar.add(btnResetPass);
        bottomToolbar.add(btnEditUser);
        bottomToolbar.add(btnHapusUser);

        card.add(bottomToolbar, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Panel kanan: (1) Kartu Ubah Password Akun Saya, (2) Kartu Master Kategori & Pemeliharaan Data.
     */
    private JPanel buatPanelKananPengaturan() {
        JPanel rightStack = new JPanel(new BorderLayout(0, 14));
        rightStack.setOpaque(false);

        // 1. Kartu Atas: Ubah Password Akun Saya
        JPanel passCard = UIStyle.createCardPanel(16, 18, 16, 18);
        passCard.setLayout(new BorderLayout(10, 10));

        JPanel passHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        passHeader.setOpaque(false);
        JLabel lblPassTitle = new JLabel("Ubah Password Login Saya");
        lblPassTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblPassTitle.setForeground(UIStyle.TEXT_DARK);

        lblSubAkunSaya = new JLabel("Perbarui password untuk akun @" + penggunaAktif.getUsername());
        lblSubAkunSaya.setFont(UIStyle.FONT_SMALL);
        lblSubAkunSaya.setForeground(UIStyle.TEXT_MUTED);

        passHeader.add(lblPassTitle);
        passHeader.add(lblSubAkunSaya);
        passCard.add(passHeader, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        JLabel lblLama = new JLabel("Password Saat Ini");
        lblLama.setFont(UIStyle.FONT_SMALL_BOLD);
        lblLama.setForeground(UIStyle.TEXT_DARK);
        formGrid.add(lblLama, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);
        txtPassLama = new JPasswordField();
        UIStyle.styleTextField(txtPassLama);
        defaultEchoChar = txtPassLama.getEchoChar();
        formGrid.add(txtPassLama, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(4, 0, 4, 10);
        JLabel lblBaru = new JLabel("Password Baru");
        lblBaru.setFont(UIStyle.FONT_SMALL_BOLD);
        lblBaru.setForeground(UIStyle.TEXT_DARK);
        formGrid.add(lblBaru, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);
        txtPassBaru = new JPasswordField();
        UIStyle.styleTextField(txtPassBaru);
        txtPassBaru.setToolTipText("Minimal 4 karakter");
        formGrid.add(txtPassBaru, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(4, 0, 4, 10);
        JLabel lblKonf = new JLabel("Konfirmasi Password");
        lblKonf.setFont(UIStyle.FONT_SMALL_BOLD);
        lblKonf.setForeground(UIStyle.TEXT_DARK);
        formGrid.add(lblKonf, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);
        txtPassKonfirmasi = new JPasswordField();
        UIStyle.styleTextField(txtPassKonfirmasi);
        formGrid.add(txtPassKonfirmasi, gbc);

        passCard.add(formGrid, BorderLayout.CENTER);

        // Baris Checkbox & Tombol Simpan
        JPanel passFooter = new JPanel(new BorderLayout());
        passFooter.setOpaque(false);

        chkLihatPassword = new JCheckBox("Tampilkan password");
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
        passFooter.add(chkLihatPassword, BorderLayout.WEST);

        JPanel passBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        passBtns.setOpaque(false);
        JButton btnResetFormPass = UIStyle.createSecondaryButton("Bersihkan");
        JButton btnSimpanPassSaya = UIStyle.createPrimaryButton("Simpan Password");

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

        passBtns.add(btnResetFormPass);
        passBtns.add(btnSimpanPassSaya);
        passFooter.add(passBtns, BorderLayout.EAST);

        passCard.add(passFooter, BorderLayout.SOUTH);
        rightStack.add(passCard, BorderLayout.NORTH);

        // 2. Kartu Bawah: Master Kategori Makanan & Pemeliharaan Database
        JPanel masterCard = UIStyle.createCardPanel(16, 18, 16, 18);
        masterCard.setLayout(new BorderLayout(10, 10));

        JPanel katHeader = new JPanel(new BorderLayout(8, 0));
        katHeader.setOpaque(false);

        JLabel lblMasterTitle = new JLabel("Kategori Makanan");
        lblMasterTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblMasterTitle.setForeground(UIStyle.TEXT_DARK);
        katHeader.add(lblMasterTitle, BorderLayout.WEST);

        JPanel katActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        katActions.setOpaque(false);
        JButton btnTambahKat = UIStyle.createSecondaryButton("+ Tambah");
        JButton btnEditKat = UIStyle.createSecondaryButton("Ubah");
        JButton btnHapusKat = UIStyle.createSecondaryButton("Hapus");

        btnTambahKat.setFont(UIStyle.FONT_SMALL_BOLD);
        btnEditKat.setFont(UIStyle.FONT_SMALL_BOLD);
        btnHapusKat.setFont(UIStyle.FONT_SMALL_BOLD);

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

        katActions.add(btnTambahKat);
        katActions.add(btnEditKat);
        katActions.add(btnHapusKat);
        katHeader.add(katActions, BorderLayout.EAST);

        masterCard.add(katHeader, BorderLayout.NORTH);

        String[] colKat = {"ID", "Nama Kategori", "Catatan Terkait"};
        modelKategori = new DefaultTableModel(colKat, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblKategori = new JTable(modelKategori);
        UIStyle.styleTable(tblKategori);
        tblKategori.getColumnModel().getColumn(0).setMaxWidth(48);

        JScrollPane scrollKat = new JScrollPane(tblKategori);
        scrollKat.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        masterCard.add(scrollKat, BorderLayout.CENTER);

        // Baris Bawah: Pemeliharaan Database
        JPanel dbFooter = new JPanel(new BorderLayout(8, 0));
        dbFooter.setOpaque(false);
        dbFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)
        ));

        JLabel lblDbInfo = new JLabel("Data Catatan:");
        lblDbInfo.setFont(UIStyle.FONT_SMALL_BOLD);
        lblDbInfo.setForeground(UIStyle.TEXT_MUTED);
        dbFooter.add(lblDbInfo, BorderLayout.WEST);

        JPanel dbBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        dbBtns.setOpaque(false);
        JButton btnSeedContoh = UIStyle.createSecondaryButton("Muat Ulang Data Contoh");
        JButton btnKosongkanCatatan = UIStyle.createDangerButton("Kosongkan Catatan");
        btnSeedContoh.setFont(UIStyle.FONT_SMALL_BOLD);
        btnKosongkanCatatan.setFont(UIStyle.FONT_SMALL_BOLD);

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

        dbBtns.add(btnSeedContoh);
        dbBtns.add(btnKosongkanCatatan);
        dbFooter.add(dbBtns, BorderLayout.EAST);

        masterCard.add(dbFooter, BorderLayout.SOUTH);
        rightStack.add(masterCard, BorderLayout.CENTER);

        return rightStack;
    }

    /**
     * [MODUL 4 - Method Void (Procedure)]
     * [MODUL 3 - Perulangan For untuk mengisi tabel & menghitung jumlah Pengelola vs Petugas]
     * [MODUL 2 - Pengkondisian If-Else untuk menentukan status sesi aktif]
     * Memuat seluruh data pengguna, kategori, dan ringkasan sistem ke dalam Panel Admin.
     */
    public final void muatDataAdmin() {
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
                sedangAktif ? "Aktif (Anda)" : "Terdaftar"
            });
        }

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

        ArrayList<CatatanSisa> semuaCatatan = makananService.ambilSemuaCatatan();
        File dbFile = new File("pedulipangan.db");
        long ukuranKb = dbFile.exists() ? Math.max(1, dbFile.length() / 1024) : 0;

        lblSesiInfo.setText(String.format("Sesi Aktif: %s (@%s)  \u00B7  Peran: %s",
                penggunaAktif.getNama(), penggunaAktif.getUsername(), penggunaAktif.getRole()));
        lblSubAkunSaya.setText("Perbarui password login untuk akun @" + penggunaAktif.getUsername());
        lblStatistikSistem.setText(String.format(
                "%d Akun (%d Pengelola, %d Petugas)  \u00B7  %d Kategori  \u00B7  %d Catatan (%d KB)",
                daftarPengguna.size(), jmlPengelola, jmlPetugas,
                daftarKategori.size(), semuaCatatan.size(), ukuranKb
        ));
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

    private void simpanPasswordAkunSendiri() {
        String passLama = new String(txtPassLama.getPassword());
        String passBaru = new String(txtPassBaru.getPassword());
        String passKonf = new String(txtPassKonfirmasi.getPassword());

        if (passLama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan password saat ini untuk verifikasi.",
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
                    "Konfirmasi password baru tidak cocok.",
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
                    "Password untuk akun '" + penggunaAktif.getUsername() + "' berhasil diperbarui.",
                    "Password Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Password saat ini tidak sesuai.",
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

    private void tampilkanDialogTambahPengguna() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menambahkan akun baru.",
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
        panel.add(new JLabel("Username (tanpa spasi, min. 3 karakter):"));
        panel.add(txtUser);
        panel.add(new JLabel("Nama Lengkap:"));
        panel.add(txtNama);
        panel.add(new JLabel("Peran:"));
        panel.add(cmbRole);
        panel.add(new JLabel("Password Awal (min. 4 karakter):"));
        panel.add(txtPass1);
        panel.add(new JLabel("Konfirmasi Password:"));
        panel.add(txtPass2);
        panel.add(chkShow);

        int res = JOptionPane.showConfirmDialog(
                this, panel, "Tambah Akun Pengguna",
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
                    "Username '" + username + "' sudah terdaftar.",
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
                    "Konfirmasi password tidak cocok.",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.tambahPengguna(username, pass1, nama, role)) {
            muatDataAdmin();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Akun '" + username + "' berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambahkan akun pengguna.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDialogAturPassword() {
        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris akun pada tabel terlebih dahulu.",
                    "Pilih Akun", JOptionPane.WARNING_MESSAGE);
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
        final JCheckBox chkShow = new JCheckBox("Tampilkan password");
        chkShow.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                char c = chkShow.isSelected() ? (char) 0 : echoDef;
                txtPassBaruDialog.setEchoChar(c);
                txtPassKonfDialog.setEchoChar(c);
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        JLabel lblTargetInfo = new JLabel("Akun: " + target.getUsername() + " (" + target.getNama() + ")");
        lblTargetInfo.setFont(UIStyle.FONT_BOLD);
        panel.add(lblTargetInfo);
        panel.add(new JLabel("Password Baru (min. 4 karakter):"));
        panel.add(txtPassBaruDialog);
        panel.add(new JLabel("Konfirmasi Password Baru:"));
        panel.add(txtPassKonfDialog);
        panel.add(chkShow);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Atur Password Login — " + target.getUsername(),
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
                    "Konfirmasi password baru tidak cocok.",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (authService.ubahPasswordPengguna(target.getId(), p1)) {
            JOptionPane.showMessageDialog(this,
                    "Password akun '" + target.getUsername() + "' berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui password pengguna.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDialogEditPengguna() {
        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris akun pada tabel terlebih dahulu.",
                    "Pilih Akun", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean akunSendiri = (target.getId() == penggunaAktif.getId());
        if (!penggunaAktif.isPengelola() && !akunSendiri) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengedit profil pengguna lain.",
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
        panel.add(new JLabel("Username:"));
        panel.add(txtUser);
        panel.add(new JLabel("Nama Lengkap:"));
        panel.add(txtNama);
        panel.add(new JLabel("Peran:"));
        panel.add(cmbRole);

        int res = JOptionPane.showConfirmDialog(
                this, panel,
                "Edit Profil Pengguna — " + target.getUsername(),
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
                    "Username '" + usernameBaru + "' sudah digunakan akun lain.",
                    "Username Duplikat", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (target.isPengelola() && "PETUGAS".equalsIgnoreCase(roleBaru) && authService.hitungJumlahPengelola() <= 1) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat menurunkan peran satu-satunya akun PENGELOLA.",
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
                    "Profil pengguna berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui profil pengguna.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusPenggunaTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menghapus akun pengguna.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pengguna target = getPenggunaTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris akun pada tabel terlebih dahulu.",
                    "Pilih Akun", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (target.getId() == penggunaAktif.getId()) {
            JOptionPane.showMessageDialog(this,
                    "Akun yang sedang aktif login tidak dapat dihapus.",
                    "Proteksi Sesi Aktif", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (target.isPengelola() && authService.hitungJumlahPengelola() <= 1) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat menghapus satu-satunya akun PENGELOLA.",
                    "Proteksi Admin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                String.format("Hapus akun '%s' (%s)?", target.getUsername(), target.getNama()),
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
                        "Akun '" + target.getUsername() + "' berhasil dihapus.",
                        "Terhapus", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void tambahKategoriBaru() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menambah kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaKat = JOptionPane.showInputDialog(
                this,
                "Nama kategori makanan baru:",
                "Tambah Kategori",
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
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambah kategori (nama mungkin sudah terdaftar).",
                    "Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ubahKategoriTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengubah kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori target = getKategoriTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris kategori terlebih dahulu.",
                    "Pilih Kategori", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaBaru = (String) JOptionPane.showInputDialog(
                this,
                "Nama baru untuk kategori '" + target.getNamaKategori() + "':",
                "Ubah Kategori",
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
        } else {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui kategori.",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusKategoriTerpilih() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat menghapus kategori makanan.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kategori target = getKategoriTerpilih();
        if (target == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris kategori terlebih dahulu.",
                    "Pilih Kategori", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int dipakai = makananService.hitungCatatanPerKategori(target.getId());
        if (dipakai > 0) {
            JOptionPane.showMessageDialog(this,
                    "Kategori '" + target.getNamaKategori() + "' digunakan oleh " + dipakai + " catatan dan tidak dapat dihapus.",
                    "Kategori Digunakan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Hapus kategori '" + target.getNamaKategori() + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (makananService.hapusKategori(target.getId())) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
            }
        }
    }

    private void prosesIsiUlangDataContoh() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat memuat ulang data contoh.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Ganti seluruh catatan saat ini dengan 22 catatan contoh (7 hari terakhir)?",
                "Muat Ulang Data Contoh",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            if (DatabaseConnection.isiUlangCatatanContoh()) {
                muatDataAdmin();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
            }
        }
    }

    private void prosesKosongkanSemuaCatatan() {
        if (!penggunaAktif.isPengelola()) {
            JOptionPane.showMessageDialog(this,
                    "Hanya akun PENGELOLA yang dapat mengosongkan catatan database.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Hapus seluruh catatan sisa makanan dari database?",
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
            }
        }
    }
}
