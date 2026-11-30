package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import pedulipangan.service.AnalisisService;
import pedulipangan.service.MakananService;
import pedulipangan.service.SearchingService;
import pedulipangan.service.SortingService;

/**
 * Halaman Manajemen Data Sisa Makanan (DataMakananFrame).
 * Menyediakan fitur Tampil Tabel, Tambah, Edit, Hapus, Pencarian (Searching),
 * dan Filter kombinasi berdasarkan Nama, Kategori, Penyebab, serta Rentang Tanggal.
 */
@SuppressWarnings("serial")
public class DataMakananFrame extends JPanel {

    private final MakananService makananService;
    private final SearchingService searchingService;
    private final SortingService sortingService;
    private final AnalisisService analisisService;
    private final Runnable onDataChangedCallback;

    private JTextField txtCariNama;
    private JComboBox<String> cmbFilterKategori;
    private JComboBox<String> cmbFilterPenyebab;
    private JComboBox<String> cmbUrutanBerat;
    private JTextField txtBeratMin;
    private JTextField txtBeratMaks;
    private JTextField txtTanggalDari;
    private JTextField txtTanggalSampai;

    private JTable tblCatatan;
    private DefaultTableModel tableModel;
    private JLabel lblInfoRingkasan;

    private ArrayList<CatatanSisa> daftarDataDitampilkan = new ArrayList<>();

    public DataMakananFrame(MakananService makananService,
                            SearchingService searchingService,
                            AnalisisService analisisService,
                            Runnable onDataChangedCallback) {
        this.makananService = makananService;
        this.searchingService = searchingService;
        this.sortingService = new SortingService();
        this.analisisService = analisisService;
        this.onDataChangedCallback = onDataChangedCallback;
        initComponents();
        muatDanTampilkanData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UIStyle.ColorBG_NEUTRAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Panel Filter & Pencarian di bagian Atas
        JPanel filterCard = UIStyle.createCardPanel(14, 18, 14, 18);
        filterCard.setLayout(new GridLayout(2, 1, 8, 8));

        // Baris Filter 1: Nama, Kategori, Penyebab, & Urutan Berat Sisa
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row1.setOpaque(false);

        row1.add(new JLabel("Cari Makanan:"));
        txtCariNama = new JTextField(12);
        UIStyle.styleTextField(txtCariNama);
        row1.add(txtCariNama);

        row1.add(new JLabel("Kategori:"));
        cmbFilterKategori = new JComboBox<>();
        UIStyle.styleComboBox(cmbFilterKategori);
        segarkanPilihanKategori();
        row1.add(cmbFilterKategori);

        row1.add(new JLabel("Penyebab:"));
        cmbFilterPenyebab = new JComboBox<>();
        cmbFilterPenyebab.addItem("Semua");
        for (int i = 0; i < DatabaseConnection.PENYEBAB_DEFAULT.length; i++) {
            cmbFilterPenyebab.addItem(DatabaseConnection.PENYEBAB_DEFAULT[i]);
        }
        UIStyle.styleComboBox(cmbFilterPenyebab);
        row1.add(cmbFilterPenyebab);

        // [MODUL 7 - Filter & Pengurutan Berat Sisa (Terbesar ke Terkecil / Terkecil ke Terbesar)]
        row1.add(new JLabel("Urut Berat:"));
        cmbUrutanBerat = new JComboBox<>(new String[]{
            "Berat: Besar ke Kecil",
            "Berat: Kecil ke Besar",
            "Default (Urut ID)"
        });
        UIStyle.styleComboBox(cmbUrutanBerat);
        cmbUrutanBerat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                jalankanPencarianDanFilter();
            }
        });
        row1.add(cmbUrutanBerat);

        // Baris Filter 2: Rentang Berat (Kecil s/d Besar), Rentang Tanggal & Tombol Cari / Reset
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row2.setOpaque(false);

        row2.add(new JLabel("Berat Min (g):"));
        txtBeratMin = new JTextField(6);
        UIStyle.styleTextField(txtBeratMin);
        txtBeratMin.setToolTipText("Batas berat sisa terkecil (gram), misal: 100");
        row2.add(txtBeratMin);

        row2.add(new JLabel("Maks (g):"));
        txtBeratMaks = new JTextField(6);
        UIStyle.styleTextField(txtBeratMaks);
        txtBeratMaks.setToolTipText("Batas berat sisa terbesar (gram), misal: 600");
        row2.add(txtBeratMaks);

        row2.add(new JLabel("Tgl Dari:"));
        txtTanggalDari = new JTextField(8);
        UIStyle.styleTextField(txtTanggalDari);
        txtTanggalDari.setToolTipText("Format YYYY-MM-DD (Kosongkan jika tanpa batas awal)");
        row2.add(txtTanggalDari);

        row2.add(new JLabel("Sampai:"));
        txtTanggalSampai = new JTextField(8);
        UIStyle.styleTextField(txtTanggalSampai);
        txtTanggalSampai.setToolTipText("Format YYYY-MM-DD (Kosongkan jika tanpa batas akhir)");
        row2.add(txtTanggalSampai);

        JButton btnCari = UIStyle.createPrimaryButton("Terapkan Filter");
        JButton btnReset = UIStyle.createSecondaryButton("Reset");
        JButton btnCariId = UIStyle.createSecondaryButton("Cari ID...");

        ActionListener triggerSearch = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                jalankanPencarianDanFilter();
            }
        };
        btnCari.addActionListener(triggerSearch);
        txtCariNama.addActionListener(triggerSearch);
        txtBeratMin.addActionListener(triggerSearch);
        txtBeratMaks.addActionListener(triggerSearch);

        btnReset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtCariNama.setText("");
                cmbFilterKategori.setSelectedIndex(0);
                cmbFilterPenyebab.setSelectedIndex(0);
                cmbUrutanBerat.setSelectedIndex(0);
                txtBeratMin.setText("");
                txtBeratMaks.setText("");
                txtTanggalDari.setText("");
                txtTanggalSampai.setText("");
                muatDanTampilkanData();
            }
        });

        btnCariId.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cariDenganBinarySearch();
            }
        });

        row2.add(btnCari);
        row2.add(btnReset);
        row2.add(btnCariId);

        filterCard.add(row1);
        filterCard.add(row2);
        add(filterCard, BorderLayout.NORTH);

        // 2. Panel Tabel Data Utama dilengkapi Tombol Sort Cepat Berat Sisa di Atas Tabel
        JPanel tableCard = UIStyle.createCardPanel(14, 18, 16, 18);
        tableCard.setLayout(new BorderLayout(10, 10));

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Daftar Catatan Sisa Makanan (Klik tombol atau header kolom Berat Sisa untuk Sort)");
        lblTableTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblTableTitle.setForeground(UIStyle.TEXT_MUTED);
        tableHeaderBar.add(lblTableTitle, BorderLayout.WEST);

        JPanel quickSortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        quickSortPanel.setOpaque(false);

        JButton btnSortBesarKecil = UIStyle.createPrimaryButton("Sort Berat: Besar \u2193 Kecil");
        JButton btnSortKecilBesar = UIStyle.createSecondaryButton("Sort Berat: Kecil \u2191 Besar");
        JButton btnSortId = UIStyle.createSecondaryButton("Urut ID");
        btnSortBesarKecil.setFont(UIStyle.FONT_SMALL_BOLD);
        btnSortKecilBesar.setFont(UIStyle.FONT_SMALL_BOLD);
        btnSortId.setFont(UIStyle.FONT_SMALL_BOLD);

        btnSortBesarKecil.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cmbUrutanBerat.setSelectedIndex(0);
                jalankanPencarianDanFilter();
            }
        });

        btnSortKecilBesar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cmbUrutanBerat.setSelectedIndex(1);
                jalankanPencarianDanFilter();
            }
        });

        btnSortId.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cmbUrutanBerat.setSelectedIndex(2);
                jalankanPencarianDanFilter();
            }
        });

        quickSortPanel.add(btnSortBesarKecil);
        quickSortPanel.add(btnSortKecilBesar);
        quickSortPanel.add(btnSortId);
        tableHeaderBar.add(quickSortPanel, BorderLayout.EAST);
        tableCard.add(tableHeaderBar, BorderLayout.NORTH);

        String[] kolom = {"ID", "Tanggal Pencatatan", "Nama Makanan", "Kategori", "Berat Sisa (Gram) \u21C5", "Penyebab Sisa"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCatatan = new JTable(tableModel);
        UIStyle.styleTable(tblCatatan);

        // Klik pada Header Kolom "Berat Sisa (Gram)" atau "ID" untuk langsung Sort
        tblCatatan.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int col = tblCatatan.columnAtPoint(e.getPoint());
                if (col == 4) {
                    // Toggle antara Besar -> Kecil (index 0) dan Kecil -> Besar (index 1)
                    int nextIdx = (cmbUrutanBerat.getSelectedIndex() == 0) ? 1 : 0;
                    cmbUrutanBerat.setSelectedIndex(nextIdx);
                    jalankanPencarianDanFilter();
                } else if (col == 0) {
                    cmbUrutanBerat.setSelectedIndex(2);
                    jalankanPencarianDanFilter();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblCatatan);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // 3. Panel Bawah: Tombol CRUD & Ringkasan Data
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JPanel crudButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        crudButtons.setOpaque(false);

        JButton btnTambah = UIStyle.createPrimaryButton("+ Tambah Catatan");
        JButton btnEdit = UIStyle.createSecondaryButton("Edit...");
        JButton btnHapus = UIStyle.createDangerButton("Hapus");

        btnTambah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tampilkanDialogTambahAtauEdit(null);
            }
        });

        btnEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CatatanSisa terpilih = getCatatanTerpilih();
                if (terpilih == null) {
                    JOptionPane.showMessageDialog(DataMakananFrame.this,
                            "Pilih satu baris catatan pada tabel terlebih dahulu untuk diedit.",
                            "Pilih Data", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                tampilkanDialogTambahAtauEdit(terpilih);
            }
        });

        btnHapus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusCatatanTerpilih();
            }
        });

        crudButtons.add(btnTambah);
        crudButtons.add(btnEdit);
        crudButtons.add(btnHapus);

        lblInfoRingkasan = new JLabel("Menampilkan 0 catatan (Total Berat: 0,0 gram)");
        lblInfoRingkasan.setFont(UIStyle.FONT_BOLD);
        lblInfoRingkasan.setForeground(UIStyle.PRIMARY_GREEN);

        bottomBar.add(crudButtons, BorderLayout.WEST);
        bottomBar.add(lblInfoRingkasan, BorderLayout.EAST);

        tableCard.add(bottomBar, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);
    }

    /**
     * Memperbarui daftar kategori pada dropdown filter dari database SQLite.
     */
    public final void segarkanPilihanKategori() {
        Object terpilihSebelumnya = cmbFilterKategori.getSelectedItem();
        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("Semua");
        ArrayList<Kategori> daftarKat = makananService.ambilSemuaKategori();
        for (int i = 0; i < daftarKat.size(); i++) {
            cmbFilterKategori.addItem(daftarKat.get(i).getNamaKategori());
        }
        if (terpilihSebelumnya != null) {
            cmbFilterKategori.setSelectedItem(terpilihSebelumnya);
        }
    }

    /**
     * Memuat seluruh data dari SQLite dan menampilkannya ke dalam tabel
     * sesuai pilihan filter dan urutan berat sisa yang aktif.
     */
    public final void muatDanTampilkanData() {
        segarkanPilihanKategori();
        jalankanPencarianDanFilter();
    }

    /**
     * [MODUL 7 - Algoritma Searching & Sorting Berat Sisa]
     * Menjalankan algoritma pencarian (SearchingService) dan pengurutan berat sisa
     * (dari paling kecil sampai besar atau sebaliknya) berdasarkan filter input pengguna.
     */
    private void jalankanPencarianDanFilter() {
        if (tableModel == null) {
            return;
        }
        String keyword = txtCariNama.getText() != null ? txtCariNama.getText().trim() : "";
        String kategori = (String) cmbFilterKategori.getSelectedItem();
        String penyebab = (String) cmbFilterPenyebab.getSelectedItem();
        String minBeratStr = txtBeratMin.getText() != null ? txtBeratMin.getText().trim().replace(',', '.') : "";
        String maksBeratStr = txtBeratMaks.getText() != null ? txtBeratMaks.getText().trim().replace(',', '.') : "";
        String dariStr = txtTanggalDari.getText() != null ? txtTanggalDari.getText().trim() : "";
        String sampaiStr = txtTanggalSampai.getText() != null ? txtTanggalSampai.getText().trim() : "";

        Double beratMin = null;
        Double beratMaks = null;
        try {
            if (!minBeratStr.isEmpty()) {
                beratMin = Double.parseDouble(minBeratStr);
            }
            if (!maksBeratStr.isEmpty()) {
                beratMaks = Double.parseDouble(maksBeratStr);
            }
            if (beratMin != null && beratMaks != null && beratMin > beratMaks) {
                JOptionPane.showMessageDialog(this,
                        "Berat Min tidak boleh lebih besar dari Berat Maks!",
                        "Rentang Berat Tidak Valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Filter Berat Min / Maks harus berupa angka gram yang valid (contoh: 150).",
                    "Input Berat Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tglDari = null;
        LocalDate tglSampai = null;

        try {
            if (!dariStr.isEmpty()) {
                tglDari = LocalDate.parse(dariStr);
            }
            if (!sampaiStr.isEmpty()) {
                tglSampai = LocalDate.parse(sampaiStr);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal filter harus YYYY-MM-DD (contoh: 2026-11-30).",
                    "Format Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<CatatanSisa> semua = makananService.ambilSemuaCatatan();
        ArrayList<CatatanSisa> hasil = searchingService.cariMakanan(
                semua, keyword, kategori, penyebab, tglDari, tglSampai, beratMin, beratMaks
        );

        int modeUrutan = cmbUrutanBerat != null ? cmbUrutanBerat.getSelectedIndex() : 0;
        // Index 0 = Berat: Besar ke Kecil (Descending)
        // Index 1 = Berat: Kecil ke Besar (Ascending)
        // Index 2 = Default (Urut ID)
        if (modeUrutan == 0) {
            hasil = sortingService.urutkanCatatanBerdasarkanBerat(hasil, true);
        } else if (modeUrutan == 1) {
            hasil = sortingService.urutkanCatatanBerdasarkanBerat(hasil, false);
        }

        perbaruiIsiTabel(hasil);
    }

    /**
     * Mencari catatan sisa makanan berdasarkan ID menggunakan algoritma Binary Search.
     */
    private void cariDenganBinarySearch() {
        String inputId = JOptionPane.showInputDialog(
                this,
                "Masukkan ID Catatan Sisa yang ingin dicari:",
                "Pencarian Cepat ID (Binary Search)",
                JOptionPane.QUESTION_MESSAGE
        );
        if (inputId == null || inputId.trim().isEmpty()) {
            return;
        }
        try {
            int targetId = Integer.parseInt(inputId.trim());
            ArrayList<CatatanSisa> semua = makananService.ambilSemuaCatatan();
            CatatanSisa ditemukan = searchingService.cariBerdasarkanIdBinarySearch(semua, targetId);
            if (ditemukan != null) {
                ArrayList<CatatanSisa> satuHasil = new ArrayList<>();
                satuHasil.add(ditemukan);
                perbaruiIsiTabel(satuHasil);
                JOptionPane.showMessageDialog(this,
                        "Data ditemukan:\n" + ditemukan.getRingkasanInfo(),
                        "Hasil Binary Search", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Catatan dengan ID #" + targetId + " tidak ditemukan.",
                        "Hasil Binary Search", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "ID harus berupa angka bulat positif!",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void perbaruiIsiTabel(ArrayList<CatatanSisa> daftarData) {
        this.daftarDataDitampilkan = (daftarData != null) ? daftarData : new ArrayList<CatatanSisa>();
        tableModel.setRowCount(0);

        for (int i = 0; i < daftarDataDitampilkan.size(); i++) {
            CatatanSisa c = daftarDataDitampilkan.get(i);
            tableModel.addRow(new Object[]{
                c.getId(),
                c.getTanggalPencatatan().toString(),
                c.getNamaMakanan(),
                c.getNamaKategori(),
                String.format("%,.1f", c.getBeratSisa()),
                c.getPenyebab()
            });
        }

        double totalBerat = analisisService.hitungTotalSisa(daftarDataDitampilkan);
        double rataRata = analisisService.hitungRataRataSisa(daftarDataDitampilkan);
        lblInfoRingkasan.setText(String.format(
                "Menampilkan %d catatan | Total Berat: %,.1f g | Rata-rata: %,.1f g",
                daftarDataDitampilkan.size(), totalBerat, rataRata
        ));
    }

    private CatatanSisa getCatatanTerpilih() {
        int row = tblCatatan.getSelectedRow();
        if (row < 0 || row >= daftarDataDitampilkan.size()) {
            return null;
        }
        return daftarDataDitampilkan.get(row);
    }

    /**
     * Menampilkan dialog form untuk menambah atau mengedit catatan sisa makanan.
     */
    private void tampilkanDialogTambahAtauEdit(CatatanSisa catatanEdit) {
        boolean modeEdit = (catatanEdit != null);

        JTextField txtNama = new JTextField(modeEdit ? catatanEdit.getNamaMakanan() : "", 20);
        ArrayList<Kategori> daftarKat = makananService.ambilSemuaKategori();
        JComboBox<Kategori> cmbKat = new JComboBox<>(daftarKat.toArray(new Kategori[0]));
        if (modeEdit) {
            for (int i = 0; i < cmbKat.getItemCount(); i++) {
                if (cmbKat.getItemAt(i).getId() == catatanEdit.getKategoriId()) {
                    cmbKat.setSelectedIndex(i);
                    break;
                }
            }
        }

        JTextField txtBerat = new JTextField(modeEdit ? String.valueOf(catatanEdit.getBeratSisa()) : "", 20);
        JComboBox<String> cmbSebab = new JComboBox<>(DatabaseConnection.PENYEBAB_DEFAULT);
        if (modeEdit) {
            cmbSebab.setSelectedItem(catatanEdit.getPenyebab());
        }

        JTextField txtTgl = new JTextField(
                modeEdit ? catatanEdit.getTanggalPencatatan().toString() : LocalDate.now().toString(), 20
        );

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        formPanel.add(new JLabel("Nama Makanan:"));
        formPanel.add(txtNama);
        formPanel.add(new JLabel("Kategori Makanan:"));
        formPanel.add(cmbKat);
        formPanel.add(new JLabel("Berat Sisa (Gram):"));
        formPanel.add(txtBerat);
        formPanel.add(new JLabel("Penyebab Sisa:"));
        formPanel.add(cmbSebab);
        formPanel.add(new JLabel("Tanggal Pencatatan (YYYY-MM-DD):"));
        formPanel.add(txtTgl);

        int res = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                modeEdit ? "Edit Catatan Sisa #" + catatanEdit.getId() : "Tambah Catatan Sisa Makanan",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String nama = txtNama.getText() != null ? txtNama.getText().trim() : "";
        Kategori kat = (Kategori) cmbKat.getSelectedItem();
        String beratStr = txtBerat.getText() != null ? txtBerat.getText().trim().replace(',', '.') : "";
        String sebab = (String) cmbSebab.getSelectedItem();
        String tglStr = txtTgl.getText() != null ? txtTgl.getText().trim() : "";

        double berat;
        try {
            berat = Double.parseDouble(beratStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Berat sisa harus berupa angka valid!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(tglStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int katId = (kat != null) ? kat.getId() : 5;
        String namaKat = (kat != null) ? kat.getNamaKategori() : "Lainnya";

        String pesanError = makananService.validasiCatatan(nama, katId, berat, sebab, tanggal);
        if (pesanError != null) {
            JOptionPane.showMessageDialog(this, pesanError, "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean sukses;
        if (modeEdit) {
            CatatanSisa diperbarui = new CatatanSisa(
                    catatanEdit.getId(), nama, katId, namaKat, berat, sebab, tanggal
            );
            sukses = makananService.perbaruiCatatan(diperbarui);
        } else {
            CatatanSisa baru = new CatatanSisa(nama, katId, namaKat, berat, sebab, tanggal);
            sukses = makananService.tambahCatatan(baru);
        }

        if (sukses) {
            muatDanTampilkanData();
            if (onDataChangedCallback != null) {
                onDataChangedCallback.run();
            }
            JOptionPane.showMessageDialog(this,
                    modeEdit ? "Data catatan berhasil diperbarui." : "Data catatan baru berhasil ditambahkan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Operasi database gagal dilakukan.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Menghapus baris catatan yang dipilih setelah konfirmasi pengguna.
     */
    private void hapusCatatanTerpilih() {
        CatatanSisa terpilih = getCatatanTerpilih();
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu baris catatan pada tabel terlebih dahulu untuk dihapus.",
                    "Pilih Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                String.format("Apakah Anda yakin ingin menghapus catatan #%d (%s - %.1f g)?",
                        terpilih.getId(), terpilih.getNamaMakanan(), terpilih.getBeratSisa()),
                "Konfirmasi Hapus Data",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            if (makananService.hapusCatatan(terpilih.getId())) {
                muatDanTampilkanData();
                if (onDataChangedCallback != null) {
                    onDataChangedCallback.run();
                }
                JOptionPane.showMessageDialog(this, "Catatan berhasil dihapus.", "Terhapus", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus catatan dari database.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
