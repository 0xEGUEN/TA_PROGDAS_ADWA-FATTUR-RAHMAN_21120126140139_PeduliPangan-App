package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Makanan;
import pedulipangan.service.AnalisisService;
import pedulipangan.service.MakananService;
import pedulipangan.service.SortingService;

/**
 * Halaman Analisis Pemborosan Makanan (AnalisisFrame).
 * Menampilkan pengurutan (Sorting), persentase per kategori & penyebab,
 * perbandingan matriks Array 2 Dimensi (Kategori x 7 Hari Terakhir), dan rekomendasi evaluasi.
 */
@SuppressWarnings("serial")
public class AnalisisFrame extends JPanel {

    private final MakananService makananService;
    private final AnalisisService analisisService;
    private final SortingService sortingService;

    private JComboBox<String> cmbKriteriaUrutan;
    private DefaultTableModel modelPeringkat;
    private DefaultTableModel modelMatriks2D;
    private UIStyle.GrafikBarPanel grafikKategori;
    private UIStyle.GrafikBarPanel grafikPenyebab;
    private JLabel lblRekomendasi;

    public AnalisisFrame(MakananService makananService,
                         AnalisisService analisisService,
                         SortingService sortingService) {
        this.makananService = makananService;
        this.analisisService = analisisService;
        this.sortingService = sortingService;
        initComponents();
        muatAnalisis();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Panel Kontrol Pengurutan (Sorting) di Atas
        JPanel topBar = UIStyle.createCardPanel(12, 18, 12, 18);
        topBar.setLayout(new BorderLayout());

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sortPanel.setOpaque(false);

        JLabel lblSort = new JLabel("Urutkan berdasarkan:");
        lblSort.setFont(UIStyle.FONT_BOLD);
        sortPanel.add(lblSort);

        cmbKriteriaUrutan = new JComboBox<>(new String[]{
            "Berat Sisa Terbesar ke Terkecil",
            "Frekuensi Pencatatan Terbanyak",
            "Kategori dengan Pemborosan Tertinggi"
        });
        UIStyle.styleComboBox(cmbKriteriaUrutan);
        cmbKriteriaUrutan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatAnalisis();
            }
        });
        sortPanel.add(cmbKriteriaUrutan);

        JButton btnSegarkan = UIStyle.createSecondaryButton("Segarkan");
        btnSegarkan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                muatAnalisis();
            }
        });
        sortPanel.add(btnSegarkan);

        topBar.add(sortPanel, BorderLayout.WEST);
        add(topBar, BorderLayout.NORTH);

        // 2. Panel Tengah: Baris Atas = 2 Grafik Berdampingan, Baris Bawah = Tabel Peringkat & Matriks 2D
        JPanel centerContainer = new JPanel(new GridLayout(2, 1, 14, 14));
        centerContainer.setOpaque(false);

        // Baris Atas: Grafik Kategori (Kiri) & Grafik Penyebab (Kanan) berdampingan agar tinggi penuh
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsRow.setOpaque(false);
        grafikKategori = new UIStyle.GrafikBarPanel("Persentase Pemborosan per Kategori", UIStyle.PRIMARY_GREEN);
        grafikPenyebab = new UIStyle.GrafikBarPanel("Persentase Penyebab Pemborosan", UIStyle.INFO_TEAL);
        chartsRow.add(grafikKategori);
        chartsRow.add(grafikPenyebab);
        centerContainer.add(chartsRow);

        // Baris Bawah: Tabel Peringkat Evaluasi (Kiri) & Tabel Matriks 7 Hari (Kanan)
        JPanel tablesRow = new JPanel(new GridLayout(1, 2, 14, 0));
        tablesRow.setOpaque(false);

        JPanel rankCard = UIStyle.createCardPanel(14, 16, 14, 16);
        rankCard.setLayout(new BorderLayout(8, 8));
        JLabel lblRankTitle = new JLabel("Tabel Peringkat Evaluasi Pemborosan");
        lblRankTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblRankTitle.setForeground(UIStyle.TEXT_DARK);
        rankCard.add(lblRankTitle, BorderLayout.NORTH);

        String[] kolomRank = {"No", "Makanan / Kategori", "Kategori", "Total Berat (g)", "Frekuensi", "Persentase"};
        modelPeringkat = new DefaultTableModel(kolomRank, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblRank = new JTable(modelPeringkat);
        UIStyle.styleTable(tblRank);
        rankCard.add(new JScrollPane(tblRank), BorderLayout.CENTER);
        tablesRow.add(rankCard);

        JPanel matrixCard = UIStyle.createCardPanel(14, 16, 14, 16);
        matrixCard.setLayout(new BorderLayout(8, 8));
        JLabel lblMatrixTitle = new JLabel("Matriks Kategori — 7 Hari Terakhir (gram)");
        lblMatrixTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblMatrixTitle.setForeground(UIStyle.TEXT_DARK);
        matrixCard.add(lblMatrixTitle, BorderLayout.NORTH);

        modelMatriks2D = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tblMatrix = new JTable(modelMatriks2D);
        UIStyle.styleTable(tblMatrix);
        matrixCard.add(new JScrollPane(tblMatrix), BorderLayout.CENTER);
        tablesRow.add(matrixCard);

        centerContainer.add(tablesRow);
        add(centerContainer, BorderLayout.CENTER);

        // 3. Panel Bawah: Kesimpulan Evaluasi & Rekomendasi Pengelola Kantin
        JPanel recomCard = new JPanel(new BorderLayout(8, 3));
        recomCard.setBackground(UIStyle.TABLE_HEADER_BG);
        recomCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(11, 16, 11, 16)
        ));

        JLabel lblRecomHeader = new JLabel("Kesimpulan Evaluasi & Rekomendasi");
        lblRecomHeader.setFont(UIStyle.FONT_BOLD);
        lblRecomHeader.setForeground(UIStyle.TEXT_DARK);
        recomCard.add(lblRecomHeader, BorderLayout.NORTH);

        lblRekomendasi = new JLabel("-");
        lblRekomendasi.setFont(UIStyle.FONT_SMALL);
        lblRekomendasi.setForeground(UIStyle.TEXT_MUTED);
        recomCard.add(lblRekomendasi, BorderLayout.CENTER);

        add(recomCard, BorderLayout.SOUTH);
    }

    /**
     * Memuat ulang seluruh perhitungan analisis, pengurutan, grafik, dan matriks 2D.
     */
    public final void muatAnalisis() {
        ArrayList<CatatanSisa> semuaCatatan = makananService.ambilSemuaCatatan();
        double totalSeluruhBerat = analisisService.hitungTotalSisa(semuaCatatan);

        // 1. Perbarui Grafik Kategori & Penyebab
        Map<String, Double> beratPerKategori = analisisService.hitungBeratPerKategori(semuaCatatan);
        Map<String, Double> beratPerPenyebab = analisisService.hitungBeratPerPenyebab(semuaCatatan);
        grafikKategori.setData(beratPerKategori, totalSeluruhBerat);
        grafikPenyebab.setData(beratPerPenyebab, totalSeluruhBerat);

        // 2. Perbarui Tabel Peringkat berdasarkan pilihan Sorting
        modelPeringkat.setRowCount(0);
        int modeSort = cmbKriteriaUrutan.getSelectedIndex();

        if (modeSort == 2) {
            // Urutkan berdasarkan Kategori dengan tingkat pemborosan tertinggi (Array 1D parallel sort)
            String[] namaKat = new String[DatabaseConnection.KATEGORI_DEFAULT.length];
            double[] beratKat = new double[DatabaseConnection.KATEGORI_DEFAULT.length];
            int[] frekKat = new int[DatabaseConnection.KATEGORI_DEFAULT.length];

            for (int i = 0; i < DatabaseConnection.KATEGORI_DEFAULT.length; i++) {
                String k = DatabaseConnection.KATEGORI_DEFAULT[i];
                namaKat[i] = k;
                beratKat[i] = beratPerKategori.containsKey(k) ? beratPerKategori.get(k) : 0.0;
                int count = 0;
                for (CatatanSisa c : semuaCatatan) {
                    if (k.equalsIgnoreCase(c.getNamaKategori())) {
                        count++;
                    }
                }
                frekKat[i] = count;
            }

            sortingService.urutkanKategoriTertinggi(namaKat, beratKat);

            for (int i = 0; i < namaKat.length; i++) {
                // Hitung ulang frekuensi untuk kategori terurut
                int count = 0;
                for (CatatanSisa c : semuaCatatan) {
                    if (namaKat[i].equalsIgnoreCase(c.getNamaKategori())) {
                        count++;
                    }
                }
                double persen = analisisService.hitungPersentase(beratKat[i], totalSeluruhBerat);
                modelPeringkat.addRow(new Object[]{
                    i + 1,
                    "Kategori " + namaKat[i],
                    namaKat[i],
                    String.format("%,.1f g", beratKat[i]),
                    count + " catatan",
                    String.format("%.1f%%", persen)
                });
            }
        } else {
            ArrayList<Makanan> rekapMakanan = analisisService.kelompokkanPerJenisMakanan(semuaCatatan);
            ArrayList<Makanan> terurut;
            if (modeSort == 1) {
                terurut = sortingService.urutkanBerdasarkanJumlahPencatatan(rekapMakanan);
            } else {
                terurut = sortingService.urutkanMakananBerdasarkanTotalBerat(rekapMakanan);
            }

            for (int i = 0; i < terurut.size(); i++) {
                Makanan m = terurut.get(i);
                double persen = analisisService.hitungPersentase(m.getTotalBeratSisa(), totalSeluruhBerat);
                modelPeringkat.addRow(new Object[]{
                    i + 1,
                    m.getNamaMakanan(),
                    m.getNamaKategori(),
                    String.format("%,.1f g", m.getTotalBeratSisa()),
                    m.getJumlahPencatatan() + " kali",
                    String.format("%.1f%%", persen)
                });
            }
        }

        // 3. Perbarui Tabel Matriks 2D (Kategori x 7 Hari Terakhir)
        int jumlahHari = 7;
        LocalDate hariIni = LocalDate.now();
        LocalDate hariAwal = hariIni.minusDays(jumlahHari - 1);
        double[][] matriks = analisisService.buatMatriksRekapKategoriPeriode(semuaCatatan, hariIni, jumlahHari);

        String[] kolomMatriks = new String[jumlahHari + 2];
        kolomMatriks[0] = "Kategori";
        for (int h = 0; h < jumlahHari; h++) {
            LocalDate tglKolom = hariAwal.plusDays(h);
            kolomMatriks[h + 1] = tglKolom.toString().substring(5); // MM-DD
        }
        kolomMatriks[jumlahHari + 1] = "Total 7 Hari (g)";
        modelMatriks2D.setColumnIdentifiers(kolomMatriks);
        modelMatriks2D.setRowCount(0);

        for (int i = 0; i < DatabaseConnection.KATEGORI_DEFAULT.length; i++) {
            Object[] baris = new Object[jumlahHari + 2];
            baris[0] = DatabaseConnection.KATEGORI_DEFAULT[i];
            double totalBaris = 0.0;
            for (int j = 0; j < jumlahHari; j++) {
                double nilaiSel = matriks[i][j];
                totalBaris += nilaiSel;
                baris[j + 1] = String.format("%,.0f g", nilaiSel);
            }
            baris[jumlahHari + 1] = String.format("%,.1f g", totalBaris);
            modelMatriks2D.addRow(baris);
        }

        // 4. Perbarui Rekomendasi Evaluasi
        Makanan makananTertinggi = analisisService.identifikasiMakananSisaTertinggi(semuaCatatan);
        String penyebabDominan = analisisService.identifikasiPenyebabDominan(semuaCatatan);
        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );
        String status = analisisService.tentukanStatusEvaluasi(totalSeluruhBerat);
        lblRekomendasi.setText(String.format("<html><b>Status Total: %s</b> — %s</html>", status, rekomendasi));
    }
}
