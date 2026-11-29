package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Makanan;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AnalisisService;
import pedulipangan.service.AuthService;
import pedulipangan.service.LaporanService;
import pedulipangan.service.MakananService;
import pedulipangan.service.SearchingService;
import pedulipangan.service.SortingService;

/**
 * Jendela Utama Aplikasi PeduliPangan (DashboardFrame).
 * Memuat Sidebar navigasi di sebelah kiri, Header informasi pengguna di atas,
 * serta halaman Dashboard, Input Sisa Makanan, Data Makanan, Analisis, dan Laporan.
 */
@SuppressWarnings("serial")
public class DashboardFrame extends JFrame {

    private final Pengguna penggunaAktif;
    private final AuthService authService;
    private final MakananService makananService;
    private final SearchingService searchingService;
    private final SortingService sortingService;
    private final AnalisisService analisisService;
    private final LaporanService laporanService;

    // Navigasi CardLayout
    private CardLayout cardLayout;
    private JPanel contentContainer;
    private JLabel lblHeaderJudul;
    private JButton[] daftarTombolMenu;

    // Komponen Dashboard Utama
    private JLabel lblKpiTotalBerat;
    private JLabel lblKpiSubTotalBerat;
    private JLabel lblKpiJumlahCatatan;
    private JLabel lblKpiSubRataRata;
    private JLabel lblKpiMakananTertinggi;
    private JLabel lblKpiSubMakananTertinggi;
    private JLabel lblKpiPenyebabDominan;
    private JLabel lblKpiSubPenyebabDominan;
    private UIStyle.GrafikBarPanel grafikDashboardKategori;
    private UIStyle.GrafikBarPanel grafikDashboardPenyebab;
    private JLabel lblRingkasanHarian;
    private JLabel lblRekomendasiHarian;

    // Sub-halaman
    private InputFrame panelInput;
    private DataMakananFrame panelDataMakanan;
    private AnalisisFrame panelAnalisis;
    private LaporanFrame panelLaporan;

    public DashboardFrame(Pengguna pengguna) {
        this.penggunaAktif = pengguna != null
                ? pengguna
                : new Pengguna(1, "admin", "", "Pengelola Kantin", "PENGELOLA");
        this.authService = new AuthService();
        this.makananService = new MakananService();
        this.searchingService = new SearchingService();
        this.sortingService = new SortingService();
        this.analisisService = new AnalisisService();
        this.laporanService = new LaporanService();

        initComponents();
        segarkanSeluruhHalaman();
    }

    private void initComponents() {
        setTitle("PeduliPangan - Sistem Evaluasi Pemborosan Makanan Kantin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1024, 660));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        // 1. Sidebar Navigasi Kiri
        JPanel sidebar = buatSidebar();
        rootPanel.add(sidebar, BorderLayout.WEST);

        // 2. Area Utama Kanan (Header + CardLayout Content)
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UIStyle.ColorBG_NEUTRAL);

        JPanel headerBar = buatHeaderBar();
        mainArea.add(headerBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new JPanel(cardLayout);
        contentContainer.setBackground(UIStyle.ColorBG_NEUTRAL);

        Runnable refreshCallback = new Runnable() {
            @Override
            public void run() {
                segarkanSeluruhHalaman();
            }
        };

        JPanel panelDashboard = buatPanelDashboard(refreshCallback);
        panelInput = new InputFrame(makananService, refreshCallback);
        panelDataMakanan = new DataMakananFrame(makananService, searchingService, analisisService, refreshCallback);
        panelAnalisis = new AnalisisFrame(makananService, analisisService, sortingService);
        panelLaporan = new LaporanFrame(makananService, laporanService);

        contentContainer.add(panelDashboard, "DASHBOARD");
        contentContainer.add(panelInput, "INPUT");
        contentContainer.add(panelDataMakanan, "DATA");
        contentContainer.add(panelAnalisis, "ANALISIS");
        contentContainer.add(panelLaporan, "LAPORAN");

        mainArea.add(contentContainer, BorderLayout.CENTER);
        rootPanel.add(mainArea, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));

        // Brand Aplikasi
        JLabel lblBrand = new JLabel("PEDULIPANGAN");
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblBrand);

        JLabel lblTagline = new JLabel("Evaluasi Sisa Makanan Kantin");
        lblTagline.setFont(UIStyle.FONT_SMALL);
        lblTagline.setForeground(new Color(200, 230, 201));
        lblTagline.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblTagline);

        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        // Daftar Menu Navigasi
        String[][] definisiMenu = {
            {"Dashboard Utama", "DASHBOARD", "Dashboard Evaluasi Pemborosan Makanan"},
            {"Input Sisa Makanan", "INPUT", "Pencatatan Cepat Sisa Makanan Harian"},
            {"Manajemen Data", "DATA", "Manajemen Data, Pencarian & Penyaringan Catatan"},
            {"Analisis Pemborosan", "ANALISIS", "Analisis Statistik, Pengurutan & Matriks Periode"},
            {"Laporan Evaluasi", "LAPORAN", "Laporan Berkala (Harian, Mingguan, Bulanan)"}
        };

        daftarTombolMenu = new JButton[definisiMenu.length];
        for (int i = 0; i < definisiMenu.length; i++) {
            final int indexMenu = i;
            final String labelMenu = definisiMenu[i][0];
            final String cardKey = definisiMenu[i][1];
            final String judulHeader = definisiMenu[i][2];

            JButton btn = buatTombolSidebar(labelMenu, i == 0);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pindahHalaman(indexMenu, cardKey, judulHeader);
                }
            });
            daftarTombolMenu[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Info Pengguna Aktif di Bawah Sidebar
        JLabel lblUserRole = new JLabel("Peran: " + penggunaAktif.getRole());
        lblUserRole.setFont(UIStyle.FONT_SMALL);
        lblUserRole.setForeground(new Color(200, 230, 201));
        lblUserRole.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblUserRole);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        // Tombol Logout
        JButton btnLogout = new JButton("Keluar / Logout");
        btnLogout.setFont(UIStyle.FONT_BOLD);
        btnLogout.setBackground(UIStyle.DANGER_RED);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogout();
            }
        });
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton buatTombolSidebar(String text, boolean aktif) {
        JButton btn = new JButton(text);
        btn.setFont(UIStyle.FONT_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        aturGayaTombolSidebar(btn, aktif);
        return btn;
    }

    private void aturGayaTombolSidebar(JButton btn, boolean aktif) {
        if (aktif) {
            btn.setBackground(UIStyle.ACCENT_GREEN);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(UIStyle.SIDEBAR_BG);
            btn.setForeground(new Color(220, 237, 222));
        }
    }

    private void pindahHalaman(int indexAktif, String cardKey, String judulHeader) {
        for (int i = 0; i < daftarTombolMenu.length; i++) {
            aturGayaTombolSidebar(daftarTombolMenu[i], i == indexAktif);
        }
        lblHeaderJudul.setText(judulHeader);
        segarkanSeluruhHalaman();
        cardLayout.show(contentContainer, cardKey);
    }

    private JPanel buatHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));

        lblHeaderJudul = new JLabel("Dashboard Evaluasi Pemborosan Makanan");
        lblHeaderJudul.setFont(UIStyle.FONT_TITLE);
        lblHeaderJudul.setForeground(UIStyle.TEXT_DARK);
        header.add(lblHeaderJudul, BorderLayout.WEST);

        JLabel lblUserInfo = new JLabel(String.format("Pengguna: %s (%s)  |  Tanggal: %s",
                penggunaAktif.getNama(), penggunaAktif.getRole(), LocalDate.now().toString()));
        lblUserInfo.setFont(UIStyle.FONT_BODY);
        lblUserInfo.setForeground(UIStyle.TEXT_MUTED);
        header.add(lblUserInfo, BorderLayout.EAST);

        return header;
    }

    private JPanel buatPanelDashboard(final Runnable refreshCallback) {
        JPanel dashPanel = new JPanel(new BorderLayout(16, 16));
        dashPanel.setBackground(UIStyle.ColorBG_NEUTRAL);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Empat Kartu Statistik Utama (KPI Cards)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setBackground(UIStyle.ColorBG_NEUTRAL);

        lblKpiTotalBerat = new JLabel("0 g");
        lblKpiSubTotalBerat = new JLabel("0,00 kg total keseluruhan");
        kpiGrid.add(buatKartuKpi("TOTAL BERAT SISA", lblKpiTotalBerat, lblKpiSubTotalBerat, UIStyle.PRIMARY_GREEN));

        lblKpiJumlahCatatan = new JLabel("0 Catatan");
        lblKpiSubRataRata = new JLabel("Rata-rata: 0 g / catatan");
        kpiGrid.add(buatKartuKpi("JUMLAH PENCATATAN", lblKpiJumlahCatatan, lblKpiSubRataRata, UIStyle.ACCENT_GREEN));

        lblKpiMakananTertinggi = new JLabel("-");
        lblKpiSubMakananTertinggi = new JLabel("0 g terbuang");
        kpiGrid.add(buatKartuKpi("SISA MAKANAN TERBANYAK", lblKpiMakananTertinggi, lblKpiSubMakananTertinggi, UIStyle.WARNING_AMBER));

        lblKpiPenyebabDominan = new JLabel("-");
        lblKpiSubPenyebabDominan = new JLabel("Penyebab utama sisa");
        kpiGrid.add(buatKartuKpi("PENYEBAB PALING DOMINAN", lblKpiPenyebabDominan, lblKpiSubPenyebabDominan, UIStyle.DANGER_RED));

        dashPanel.add(kpiGrid, BorderLayout.NORTH);

        // 2. Dua Grafik Visual Statistik Pemborosan di Tengah
        JPanel chartsGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsGrid.setBackground(UIStyle.ColorBG_NEUTRAL);

        grafikDashboardKategori = new UIStyle.GrafikBarPanel(
                "Grafik Pemborosan Berdasarkan Kategori Makanan", UIStyle.PRIMARY_GREEN);
        grafikDashboardPenyebab = new UIStyle.GrafikBarPanel(
                "Grafik Pemborosan Berdasarkan Penyebab Sisa", UIStyle.ACCENT_GREEN);

        chartsGrid.add(grafikDashboardKategori);
        chartsGrid.add(grafikDashboardPenyebab);
        dashPanel.add(chartsGrid, BorderLayout.CENTER);

        // 3. Panel Bawah: Ringkasan Pemborosan Harian & Tombol Pintas Pencatatan
        JPanel dailyCard = UIStyle.createCardPanel(16, 20, 16, 20);
        dailyCard.setLayout(new BorderLayout(12, 8));

        JPanel dailyTextPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        dailyTextPanel.setBackground(UIStyle.CARD_WHITE);

        lblRingkasanHarian = new JLabel("Ringkasan Pemborosan Hari Ini: 0,0 gram (0 pencatatan)");
        lblRingkasanHarian.setFont(UIStyle.FONT_SUBTITLE);
        lblRingkasanHarian.setForeground(UIStyle.PRIMARY_GREEN);

        lblRekomendasiHarian = new JLabel("Rekomendasi: -");
        lblRekomendasiHarian.setFont(UIStyle.FONT_BODY);
        lblRekomendasiHarian.setForeground(UIStyle.TEXT_DARK);

        dailyTextPanel.add(lblRingkasanHarian);
        dailyTextPanel.add(lblRekomendasiHarian);

        JButton btnKeInput = UIStyle.createPrimaryButton("+ Catat Sisa Makanan Baru");
        btnKeInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pindahHalaman(1, "INPUT", "Pencatatan Cepat Sisa Makanan Harian");
            }
        });

        dailyCard.add(dailyTextPanel, BorderLayout.CENTER);
        dailyCard.add(btnKeInput, BorderLayout.EAST);

        dashPanel.add(dailyCard, BorderLayout.SOUTH);
        return dashPanel;
    }

    private JPanel buatKartuKpi(String judul, JLabel lblNilaiUtama, JLabel lblSubNilai, Color warnaAksen) {
        JPanel card = UIStyle.createCardPanel(16, 18, 16, 18);
        card.setLayout(new BorderLayout(4, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, warnaAksen),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16)
                )
        ));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblNilaiUtama.setFont(UIStyle.FONT_KPI_VALUE);
        lblNilaiUtama.setForeground(UIStyle.TEXT_DARK);

        lblSubNilai.setFont(UIStyle.FONT_SMALL);
        lblSubNilai.setForeground(warnaAksen);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblNilaiUtama, BorderLayout.CENTER);
        card.add(lblSubNilai, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Memperbarui seluruh statistik pada Dashboard dan menyinkronkan sub-halaman.
     */
    public final void segarkanSeluruhHalaman() {
        ArrayList<CatatanSisa> semuaCatatan = makananService.ambilSemuaCatatan();

        double totalBerat = analisisService.hitungTotalSisa(semuaCatatan);
        double rataRata = analisisService.hitungRataRataSisa(semuaCatatan);
        int jumlahCatatan = semuaCatatan.size();
        Makanan makananTertinggi = analisisService.identifikasiMakananSisaTertinggi(semuaCatatan);
        String penyebabDominan = analisisService.identifikasiPenyebabDominan(semuaCatatan);

        // Update 4 Kartu KPI
        lblKpiTotalBerat.setText(String.format("%,.0f g", totalBerat));
        lblKpiSubTotalBerat.setText(String.format("Setara %,.2f kg sisa makanan", totalBerat / 1000.0));

        lblKpiJumlahCatatan.setText(jumlahCatatan + " Catatan");
        lblKpiSubRataRata.setText(String.format("Rata-rata: %,.1f g / catatan", rataRata));

        if (makananTertinggi != null) {
            lblKpiMakananTertinggi.setText(makananTertinggi.getNamaMakanan());
            lblKpiSubMakananTertinggi.setText(String.format("%,.0f g (%d kali tercatat)",
                    makananTertinggi.getTotalBeratSisa(), makananTertinggi.getJumlahPencatatan()));
        } else {
            lblKpiMakananTertinggi.setText("-");
            lblKpiSubMakananTertinggi.setText("Belum ada data");
        }

        Map<String, Double> persenPenyebab = analisisService.hitungPersentasePerPenyebab(semuaCatatan);
        double persenDom = persenPenyebab.containsKey(penyebabDominan) ? persenPenyebab.get(penyebabDominan) : 0.0;
        lblKpiPenyebabDominan.setText(penyebabDominan);
        lblKpiSubPenyebabDominan.setText(String.format("Kontribusi: %.1f%% dari total sisa", persenDom));

        // Update Grafik Dashboard
        Map<String, Double> beratKategori = analisisService.hitungBeratPerKategori(semuaCatatan);
        Map<String, Double> beratPenyebab = analisisService.hitungBeratPerPenyebab(semuaCatatan);
        grafikDashboardKategori.setData(beratKategori, totalBerat);
        grafikDashboardPenyebab.setData(beratPenyebab, totalBerat);

        // Update Ringkasan Harian
        LocalDate hariIni = LocalDate.now();
        ArrayList<CatatanSisa> catatanHariIni = searchingService.cariBerdasarkanTanggal(semuaCatatan, hariIni);
        double beratHariIni = analisisService.hitungTotalSisa(catatanHariIni);
        String statusHariIni = analisisService.tentukanStatusEvaluasi(beratHariIni);
        lblRingkasanHarian.setText(String.format(
                "Ringkasan Pemborosan Hari Ini (%s): %,.1f gram dari %d pencatatan — Status: %s",
                hariIni.toString(), beratHariIni, catatanHariIni.size(), statusHariIni
        ));

        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );
        lblRekomendasiHarian.setText("Rekomendasi Keputusan: " + rekomendasi);

        // Segarkan sub-panel jika sudah diinisialisasi
        if (panelInput != null) {
            panelInput.segarkanTabelTerbaru();
        }
        if (panelDataMakanan != null) {
            panelDataMakanan.muatDanTampilkanData();
        }
        if (panelAnalisis != null) {
            panelAnalisis.muatAnalisis();
        }
        if (panelLaporan != null) {
            panelLaporan.muatDanBuatLaporan();
        }
    }

    private void prosesLogout() {
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin keluar dari sesi pengguna saat ini?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (jawab == JOptionPane.YES_OPTION) {
            authService.logout();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            this.dispose();
        }
    }
}
