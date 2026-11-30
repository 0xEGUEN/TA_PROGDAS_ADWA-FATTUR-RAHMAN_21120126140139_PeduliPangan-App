package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Kategori;
import pedulipangan.service.MakananService;
import pedulipangan.service.SortingService;

/**
 * Halaman Pencatatan Sisa Makanan Harian (InputFrame).
 * Dirancang sederhana dan cepat agar tidak mengganggu pekerjaan petugas kantin.
 */
@SuppressWarnings("serial")
public class InputFrame extends JPanel {

    private final MakananService makananService;
    private final SortingService sortingService;
    private final Runnable onDataChangedCallback;
    // 0 = Berat Besar -> Kecil, 1 = Berat Kecil -> Besar, 2 = Urut ID
    private int modeSortRiwayat = 0;

    private JTextField txtNamaMakanan;
    private JComboBox<Kategori> cmbKategori;
    private JTextField txtBeratSisa;
    private JComboBox<String> cmbPenyebab;
    private JTextField txtTanggal;
    private DefaultTableModel tableModelTerbaru;
    private JLabel lblTotalHariIni;

    public InputFrame(MakananService makananService, Runnable onDataChangedCallback) {
        this.makananService = makananService;
        this.sortingService = new SortingService();
        this.onDataChangedCallback = onDataChangedCallback;
        initComponents();
        muatKategori();
        segarkanTabelTerbaru();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIStyle.ColorBG_NEUTRAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Panel Form Input Cepat di bagian atas
        JPanel formCard = UIStyle.createCardPanel(20, 24, 20, 24);
        formCard.setLayout(new BorderLayout(12, 14));

        JLabel lblFormTitle = new JLabel("Input Catatan Sisa Makanan");
        lblFormTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblFormTitle.setForeground(UIStyle.TEXT_DARK);
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridBagLayout());
        gridPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Baris 1: Nama Makanan & Kategori
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        JLabel lblNama = new JLabel("Nama Makanan *");
        lblNama.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblNama, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        txtNamaMakanan = new JTextField();
        UIStyle.styleTextField(txtNamaMakanan);
        txtNamaMakanan.setToolTipText("Contoh: Nasi Putih, Sayur Capcay, Ayam Goreng");
        gridPanel.add(txtNamaMakanan, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        JLabel lblKategori = new JLabel("Kategori Makanan *");
        lblKategori.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblKategori, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        cmbKategori = new JComboBox<>();
        UIStyle.styleComboBox(cmbKategori);
        gridPanel.add(cmbKategori, gbc);

        // Baris 2: Berat Sisa (Gram) & Penyebab Sisa
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel lblBerat = new JLabel("Berat Sisa (Gram) *");
        lblBerat.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblBerat, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.5;
        txtBeratSisa = new JTextField();
        UIStyle.styleTextField(txtBeratSisa);
        txtBeratSisa.setToolTipText("Masukkan angka berat dalam satuan gram, misal: 450");
        gridPanel.add(txtBeratSisa, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        JLabel lblPenyebab = new JLabel("Penyebab Sisa *");
        lblPenyebab.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblPenyebab, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        cmbPenyebab = new JComboBox<>(DatabaseConnection.PENYEBAB_DEFAULT);
        UIStyle.styleComboBox(cmbPenyebab);
        gridPanel.add(cmbPenyebab, gbc);

        // Baris 3: Tanggal Pencatatan & Tombol Hari Ini
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        JLabel lblTanggal = new JLabel("Tanggal (YYYY-MM-DD) *");
        lblTanggal.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblTanggal, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        JPanel tglPanel = new JPanel(new BorderLayout(8, 0));
        tglPanel.setOpaque(false);
        txtTanggal = new JTextField(LocalDate.now().toString());
        UIStyle.styleTextField(txtTanggal);
        JButton btnHariIni = UIStyle.createSecondaryButton("Hari Ini");
        btnHariIni.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtTanggal.setText(LocalDate.now().toString());
            }
        });
        tglPanel.add(txtTanggal, BorderLayout.CENTER);
        tglPanel.add(btnHariIni, BorderLayout.EAST);
        gridPanel.add(tglPanel, gbc);

        // Preset Cepat Nama Makanan Umum agar Petugas Lebih Praktis
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        JLabel lblPreset = new JLabel("Isi Cepat Menu:");
        lblPreset.setFont(UIStyle.FONT_BOLD);
        gridPanel.add(lblPreset, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        presetPanel.setOpaque(false);
        String[] menuCepat = {"Nasi Putih", "Sayur Sop", "Capcay", "Ayam Goreng"};
        for (int i = 0; i < menuCepat.length; i++) {
            final String namaPreset = menuCepat[i];
            JButton btnPreset = UIStyle.createSecondaryButton(namaPreset);
            btnPreset.setFont(UIStyle.FONT_SMALL);
            btnPreset.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            btnPreset.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    txtNamaMakanan.setText(namaPreset);
                    if (namaPreset.startsWith("Nasi")) {
                        pilihKategoriByName("Nasi");
                    } else if (namaPreset.startsWith("Sayur") || namaPreset.equals("Capcay")) {
                        pilihKategoriByName("Sayuran");
                    } else {
                        pilihKategoriByName("Lauk");
                    }
                    txtBeratSisa.requestFocusInWindow();
                }
            });
            presetPanel.add(btnPreset);
        }
        gridPanel.add(presetPanel, gbc);

        formCard.add(gridPanel, BorderLayout.CENTER);

        // Baris Tombol Simpan & Reset
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setOpaque(false);
        JButton btnSimpan = UIStyle.createPrimaryButton("Simpan Catatan");
        btnSimpan.setPreferredSize(new Dimension(160, 36));
        JButton btnBersihkan = UIStyle.createSecondaryButton("Bersihkan Form");
        btnBersihkan.setPreferredSize(new Dimension(135, 36));

        btnSimpan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                simpanCatatanBaru();
            }
        });

        btnBersihkan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetForm();
            }
        });

        actionPanel.add(btnSimpan);
        actionPanel.add(btnBersihkan);
        formCard.add(actionPanel, BorderLayout.SOUTH);

        add(formCard, BorderLayout.NORTH);

        // 2. Panel Tabel Riwayat Pencatatan Terbaru
        JPanel historyCard = UIStyle.createCardPanel(16, 20, 16, 20);
        historyCard.setLayout(new BorderLayout(10, 10));

        JPanel headerHistory = new JPanel(new BorderLayout());
        headerHistory.setOpaque(false);
        JLabel lblHistoryTitle = new JLabel("Riwayat Pencatatan Terbaru");
        lblHistoryTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblHistoryTitle.setForeground(UIStyle.TEXT_DARK);

        JPanel rightHeaderHistory = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightHeaderHistory.setOpaque(false);

        JButton btnUrutBesarKecil = UIStyle.createSecondaryButton("Berat: Besar \u2193 Kecil");
        JButton btnUrutKecilBesar = UIStyle.createSecondaryButton("Berat: Kecil \u2191 Besar");
        JButton btnUrutId = UIStyle.createSecondaryButton("Urut ID");
        btnUrutBesarKecil.setFont(UIStyle.FONT_SMALL_BOLD);
        btnUrutKecilBesar.setFont(UIStyle.FONT_SMALL_BOLD);
        btnUrutId.setFont(UIStyle.FONT_SMALL_BOLD);

        btnUrutBesarKecil.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modeSortRiwayat = 0;
                segarkanTabelTerbaru();
            }
        });
        btnUrutKecilBesar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modeSortRiwayat = 1;
                segarkanTabelTerbaru();
            }
        });
        btnUrutId.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modeSortRiwayat = 2;
                segarkanTabelTerbaru();
            }
        });

        lblTotalHariIni = new JLabel("Total Sisa Hari Ini: 0,0 gram");
        lblTotalHariIni.setFont(UIStyle.FONT_BOLD);
        lblTotalHariIni.setForeground(UIStyle.PRIMARY_GREEN);

        rightHeaderHistory.add(btnUrutBesarKecil);
        rightHeaderHistory.add(btnUrutKecilBesar);
        rightHeaderHistory.add(btnUrutId);
        rightHeaderHistory.add(lblTotalHariIni);

        headerHistory.add(lblHistoryTitle, BorderLayout.WEST);
        headerHistory.add(rightHeaderHistory, BorderLayout.EAST);
        historyCard.add(headerHistory, BorderLayout.NORTH);

        String[] kolom = {"ID", "Tanggal", "Nama Makanan", "Kategori", "Berat Sisa (g) \u21C5", "Penyebab Sisa"};
        tableModelTerbaru = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        final JTable tblTerbaru = new JTable(tableModelTerbaru);
        UIStyle.styleTable(tblTerbaru);
        tblTerbaru.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = tblTerbaru.columnAtPoint(e.getPoint());
                if (col == 4) {
                    modeSortRiwayat = (modeSortRiwayat == 0) ? 1 : 0;
                    segarkanTabelTerbaru();
                } else if (col == 0) {
                    modeSortRiwayat = 2;
                    segarkanTabelTerbaru();
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(tblTerbaru);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        historyCard.add(scrollPane, BorderLayout.CENTER);

        add(historyCard, BorderLayout.CENTER);
    }

    private void pilihKategoriByName(String namaKat) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            Kategori k = cmbKategori.getItemAt(i);
            if (k != null && k.getNamaKategori().equalsIgnoreCase(namaKat)) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
    }

    public final void muatKategori() {
        cmbKategori.removeAllItems();
        ArrayList<Kategori> daftarKategori = makananService.ambilSemuaKategori();
        for (Kategori k : daftarKategori) {
            cmbKategori.addItem(k);
        }
    }

    /**
     * Memvalidasi dan menyimpan catatan sisa makanan baru ke database SQLite.
     */
    private void simpanCatatanBaru() {
        String namaMakanan = txtNamaMakanan.getText() != null ? txtNamaMakanan.getText().trim() : "";
        Kategori katTerpilih = (Kategori) cmbKategori.getSelectedItem();
        String beratStr = txtBeratSisa.getText() != null ? txtBeratSisa.getText().trim().replace(',', '.') : "";
        String penyebab = (String) cmbPenyebab.getSelectedItem();
        String tglStr = txtTanggal.getText() != null ? txtTanggal.getText().trim() : "";

        if (namaMakanan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama makanan wajib diisi!", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtNamaMakanan.requestFocusInWindow();
            return;
        }

        double beratSisa;
        try {
            beratSisa = Double.parseDouble(beratStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Berat sisa harus berupa angka valid (dalam gram)!", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtBeratSisa.requestFocusInWindow();
            return;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(tglStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: " + LocalDate.now() + ")!", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            txtTanggal.requestFocusInWindow();
            return;
        }

        int kategoriId = (katTerpilih != null) ? katTerpilih.getId() : 5;
        String namaKategori = (katTerpilih != null) ? katTerpilih.getNamaKategori() : "Lainnya";

        String pesanValidasi = makananService.validasiCatatan(namaMakanan, kategoriId, beratSisa, penyebab, tanggal);
        if (pesanValidasi != null) {
            JOptionPane.showMessageDialog(this, pesanValidasi, "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CatatanSisa catatanBaru = new CatatanSisa(namaMakanan, kategoriId, namaKategori, beratSisa, penyebab, tanggal);
        boolean berhasil = makananService.tambahCatatan(catatanBaru);

        if (berhasil) {
            JOptionPane.showMessageDialog(
                    this,
                    String.format("Catatan sisa '%s' (%.1f gram) berhasil disimpan.", namaMakanan, beratSisa),
                    "Berhasil Disimpan",
                    JOptionPane.INFORMATION_MESSAGE
            );
            resetForm();
            segarkanTabelTerbaru();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan catatan ke database.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        txtNamaMakanan.setText("");
        txtBeratSisa.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        if (cmbPenyebab.getItemCount() > 0) {
            cmbPenyebab.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtNamaMakanan.requestFocusInWindow();
    }

    /**
     * Memperbarui tabel riwayat catatan terbaru dan menghitung total sisa hari ini.
     */
    public final void segarkanTabelTerbaru() {
        tableModelTerbaru.setRowCount(0);
        ArrayList<CatatanSisa> semua = makananService.ambilSemuaCatatan();
        LocalDate hariIni = LocalDate.now();
        double totalHariIni = 0.0;

        for (int i = 0; i < semua.size(); i++) {
            CatatanSisa c = semua.get(i);
            if (hariIni.equals(c.getTanggalPencatatan())) {
                totalHariIni += c.getBeratSisa();
            }
        }

        if (modeSortRiwayat == 0) {
            semua = sortingService.urutkanCatatanBerdasarkanBerat(semua, true);
        } else if (modeSortRiwayat == 1) {
            semua = sortingService.urutkanCatatanBerdasarkanBerat(semua, false);
        }

        for (int i = 0; i < semua.size(); i++) {
            CatatanSisa c = semua.get(i);
            tableModelTerbaru.addRow(new Object[]{
                c.getId(),
                c.getTanggalPencatatan().toString(),
                c.getNamaMakanan(),
                c.getNamaKategori(),
                String.format("%,.1f", c.getBeratSisa()),
                c.getPenyebab()
            });
        }
        lblTotalHariIni.setText(String.format("Total Sisa Hari Ini (%s): %,.1f gram", hariIni.toString(), totalHariIni));
    }
}
