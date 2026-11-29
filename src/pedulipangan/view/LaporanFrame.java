package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.print.PrinterException;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import pedulipangan.model.CatatanSisa;
import pedulipangan.service.LaporanService;
import pedulipangan.service.MakananService;

/**
 * Halaman Pembuatan, Pencetakan, dan Ekspor Laporan Evaluasi Pemborosan Makanan
 * (Laporan Harian, Mingguan, dan Bulanan).
 */
@SuppressWarnings("serial")
public class LaporanFrame extends JPanel {

    private final MakananService makananService;
    private final LaporanService laporanService;

    private JRadioButton rbHarian;
    private JRadioButton rbMingguan;
    private JRadioButton rbBulanan;
    private JTextField txtTanggalAcuan;
    private JTextArea txtAreaLaporan;

    private ArrayList<CatatanSisa> dataLaporanSaatIni = new ArrayList<>();
    private String teksLaporanSaatIni = "";

    public LaporanFrame(MakananService makananService, LaporanService laporanService) {
        this.makananService = makananService;
        this.laporanService = laporanService;
        initComponents();
        muatDanBuatLaporan();
    }

    private void initComponents() {
        setLayout(new BorderLayout(14, 14));
        setBackground(UIStyle.ColorBG_NEUTRAL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Panel Kontrol Pilihan Periode Laporan di Atas
        JPanel controlCard = UIStyle.createCardPanel(14, 18, 14, 18);
        controlCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));

        JLabel lblJenis = new JLabel("Jenis Periode Laporan:");
        lblJenis.setFont(UIStyle.FONT_BOLD);
        controlCard.add(lblJenis);

        rbHarian = new JRadioButton("Laporan Harian");
        rbMingguan = new JRadioButton("Laporan Mingguan", true);
        rbBulanan = new JRadioButton("Laporan Bulanan");

        rbHarian.setBackground(UIStyle.CARD_WHITE);
        rbMingguan.setBackground(UIStyle.CARD_WHITE);
        rbBulanan.setBackground(UIStyle.CARD_WHITE);
        rbHarian.setFont(UIStyle.FONT_BODY);
        rbMingguan.setFont(UIStyle.FONT_BODY);
        rbBulanan.setFont(UIStyle.FONT_BODY);

        ButtonGroup bgPeriode = new ButtonGroup();
        bgPeriode.add(rbHarian);
        bgPeriode.add(rbMingguan);
        bgPeriode.add(rbBulanan);

        controlCard.add(rbHarian);
        controlCard.add(rbMingguan);
        controlCard.add(rbBulanan);

        JLabel lblTgl = new JLabel("  Tanggal Acuan (YYYY-MM-DD):");
        lblTgl.setFont(UIStyle.FONT_BOLD);
        controlCard.add(lblTgl);

        txtTanggalAcuan = new JTextField(LocalDate.now().toString(), 10);
        UIStyle.styleTextField(txtTanggalAcuan);
        controlCard.add(txtTanggalAcuan);

        JButton btnBuat = UIStyle.createPrimaryButton("Tampilkan Laporan");
        btnBuat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatDanBuatLaporan();
            }
        });
        controlCard.add(btnBuat);

        ActionListener radioListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatDanBuatLaporan();
            }
        };
        rbHarian.addActionListener(radioListener);
        rbMingguan.addActionListener(radioListener);
        rbBulanan.addActionListener(radioListener);

        add(controlCard, BorderLayout.NORTH);

        // 2. Panel Pratinjau Dokumen Laporan di Tengah
        JPanel previewCard = UIStyle.createCardPanel(16, 20, 16, 20);
        previewCard.setLayout(new BorderLayout(10, 10));

        JLabel lblPreviewTitle = new JLabel("Pratinjau Dokumen Laporan Evaluasi Pemborosan Makanan");
        lblPreviewTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblPreviewTitle.setForeground(UIStyle.TEXT_DARK);
        previewCard.add(lblPreviewTitle, BorderLayout.NORTH);

        txtAreaLaporan = new JTextArea();
        txtAreaLaporan.setFont(UIStyle.FONT_MONO);
        txtAreaLaporan.setEditable(false);
        txtAreaLaporan.setBackground(new Color(250, 252, 250));
        txtAreaLaporan.setForeground(UIStyle.TEXT_DARK);
        txtAreaLaporan.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JScrollPane scrollPane = new JScrollPane(txtAreaLaporan);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT));
        previewCard.add(scrollPane, BorderLayout.CENTER);

        // 3. Panel Tombol Cetak & Ekspor di Bawah
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        exportPanel.setBackground(UIStyle.CARD_WHITE);

        JButton btnCetak = UIStyle.createPrimaryButton("Cetak Laporan (Print)");
        JButton btnEksporCSV = UIStyle.createSecondaryButton("Ekspor ke CSV (Excel)");
        JButton btnEksporTXT = UIStyle.createSecondaryButton("Simpan Laporan (.txt)");

        btnCetak.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cetakLaporan();
            }
        });

        btnEksporCSV.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eksporFileCSV();
            }
        });

        btnEksporTXT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eksporFileTXT();
            }
        });

        exportPanel.add(btnCetak);
        exportPanel.add(btnEksporCSV);
        exportPanel.add(btnEksporTXT);

        previewCard.add(exportPanel, BorderLayout.SOUTH);
        add(previewCard, BorderLayout.CENTER);
    }

    private String getJenisPeriodeTerpilih() {
        if (rbHarian.isSelected()) {
            return "HARIAN";
        } else if (rbBulanan.isSelected()) {
            return "BULANAN";
        }
        return "MINGGUAN";
    }

    /**
     * Memfilter data sesuai periode dan menyusun laporan evaluasi.
     */
    public final void muatDanBuatLaporan() {
        String tglStr = txtTanggalAcuan.getText() != null ? txtTanggalAcuan.getText().trim() : "";
        LocalDate tanggalAcuan;
        try {
            tanggalAcuan = LocalDate.parse(tglStr);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Format Tanggal Acuan harus YYYY-MM-DD (contoh: " + LocalDate.now() + ").",
                    "Tanggal Tidak Valid", JOptionPane.WARNING_MESSAGE);
            tanggalAcuan = LocalDate.now();
            txtTanggalAcuan.setText(tanggalAcuan.toString());
        }

        String jenisPeriode = getJenisPeriodeTerpilih();
        ArrayList<CatatanSisa> semuaCatatan = makananService.ambilSemuaCatatan();
        this.dataLaporanSaatIni = laporanService.filterBerdasarkanPeriode(semuaCatatan, jenisPeriode, tanggalAcuan);
        this.teksLaporanSaatIni = laporanService.buatLaporan(dataLaporanSaatIni, jenisPeriode, tanggalAcuan);

        txtAreaLaporan.setText(teksLaporanSaatIni);
        txtAreaLaporan.setCaretPosition(0);
    }

    private void cetakLaporan() {
        try {
            boolean selesai = txtAreaLaporan.print();
            if (selesai) {
                JOptionPane.showMessageDialog(this, "Laporan berhasil dikirim ke pencetak.", "Cetak Laporan", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak laporan: " + ex.getMessage(), "Kesalahan Cetak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporFileCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan CSV");
        chooser.setSelectedFile(new File("laporan_pedulipangan_" + getJenisPeriodeTerpilih().toLowerCase() + ".csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            if (laporanService.eksporKeCSV(dataLaporanSaatIni, file)) {
                JOptionPane.showMessageDialog(this,
                        "Laporan CSV berhasil disimpan di:\n" + file.getAbsolutePath(),
                        "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan file CSV.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eksporFileTXT() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Dokumen Laporan TXT");
        chooser.setSelectedFile(new File("laporan_pedulipangan_" + getJenisPeriodeTerpilih().toLowerCase() + ".txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            if (laporanService.eksporKeTXT(teksLaporanSaatIni, file)) {
                JOptionPane.showMessageDialog(this,
                        "Dokumen laporan berhasil disimpan di:\n" + file.getAbsolutePath(),
                        "Ekspor Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan dokumen laporan.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
