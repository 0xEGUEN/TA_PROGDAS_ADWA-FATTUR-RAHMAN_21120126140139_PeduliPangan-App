package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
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
 * Memuat Sidebar navigasi modern bergaya gradasi di sebelah kiri, Header bar di atas,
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
    private JLabel lblHeaderSub;
    private SidebarMenuButton[] daftarTombolMenu;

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
    private adminpanel panelAdmin;
    private JLabel lblSidebarNamaUser;
    private JLabel lblSidebarRoleUser;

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
        setSize(1240, 760);
        setMinimumSize(new Dimension(1060, 680));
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

        JPanel panelDashboard = buatPanelDashboard();
        panelInput = new InputFrame(makananService, refreshCallback);
        panelDataMakanan = new DataMakananFrame(makananService, searchingService, analisisService, refreshCallback);
        panelAnalisis = new AnalisisFrame(makananService, analisisService, sortingService);
        panelLaporan = new LaporanFrame(makananService, laporanService);
        panelAdmin = new adminpanel(penggunaAktif, authService, makananService, refreshCallback);

        contentContainer.add(panelDashboard, "DASHBOARD");
        contentContainer.add(panelInput, "INPUT");
        contentContainer.add(panelDataMakanan, "DATA");
        contentContainer.add(panelAnalisis, "ANALISIS");
        contentContainer.add(panelLaporan, "LAPORAN");
        contentContainer.add(panelAdmin, "ADMIN");

        mainArea.add(contentContainer, BorderLayout.CENTER);
        rootPanel.add(mainArea, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    /**
     * Membuat sidebar navigasi dengan latar gradasi hijau hutan, ikon vektor,
     * tombol menu berindikator aktif, serta kartu profil pengguna.
     */
    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);
                GradientPaint gp = new GradientPaint(
                        0, 0, UIStyle.SIDEBAR_DARK,
                        0, getHeight(), UIStyle.SIDEBAR_BG
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 16, 20, 16));

        // Header Brand dengan Ikon Daun Vektor
        JPanel brandBox = new JPanel(new BorderLayout(12, 0));
        brandBox.setOpaque(false);
        brandBox.setAlignmentX(LEFT_ALIGNMENT);
        brandBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);
                g2.setColor(UIStyle.ACCENT_GREEN);
                g2.fillRoundRect(0, 2, 40, 40, 12, 12);
                g2.setColor(Color.WHITE);
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(11, 29);
                leaf.quadTo(11, 12, 29, 12);
                leaf.quadTo(29, 29, 11, 29);
                g2.fill(leaf);
                g2.setColor(UIStyle.SIDEBAR_DARK);
                g2.drawLine(13, 27, 25, 16);
                g2.dispose();
            }
        };
        logoIcon.setOpaque(false);
        logoIcon.setPreferredSize(new Dimension(42, 44));
        brandBox.add(logoIcon, BorderLayout.WEST);

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 1));
        brandText.setOpaque(false);
        JLabel lblBrand = new JLabel("PEDULIPANGAN");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblTagline = new JLabel("Evaluasi Sisa Konsumsi");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTagline.setForeground(new Color(165, 214, 167));
        brandText.add(lblBrand);
        brandText.add(lblTagline);
        brandBox.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 24)));

        // Label Grup Menu
        JLabel lblNavGroup = new JLabel("  MENU NAVIGASI UTAMA");
        lblNavGroup.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNavGroup.setForeground(new Color(129, 199, 132));
        lblNavGroup.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblNavGroup);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // Daftar Menu Navigasi
        final String[][] definisiMenu = {
            {"01", "Dashboard Utama", "DASHBOARD", "Dashboard Evaluasi Pemborosan Makanan", "Ringkasan statistik real-time & visualisasi pemborosan kantin"},
            {"02", "Input Sisa Makanan", "INPUT", "Pencatatan Cepat Sisa Makanan Harian", "Formulir input harian untuk petugas operasional kantin"},
            {"03", "Manajemen Data", "DATA", "Manajemen Data, Pencarian & Penyaringan", "Kelola catatan sisa makanan (CRUD, Filter, dan Binary Search)"},
            {"04", "Analisis Pemborosan", "ANALISIS", "Analisis Statistik, Pengurutan & Matriks 2D", "Evaluasi peringkat makanan, persentase penyebab, dan tren 7 hari"},
            {"05", "Laporan Evaluasi", "LAPORAN", "Laporan Berkala (Harian, Mingguan, Bulanan)", "Cetak laporan resmi atau ekspor data ke format CSV & TXT"},
            {"06", "Panel Admin", "ADMIN", "Panel Administrasi & Pengaturan Akun", "Kelola akun pengguna, atur password login, kategori makanan & pemeliharaan sistem"}
        };

        daftarTombolMenu = new SidebarMenuButton[definisiMenu.length];
        for (int i = 0; i < definisiMenu.length; i++) {
            final int indexMenu = i;
            final String badgeNo = definisiMenu[i][0];
            final String labelMenu = definisiMenu[i][1];
            final String cardKey = definisiMenu[i][2];
            final String judulHeader = definisiMenu[i][3];
            final String subHeader = definisiMenu[i][4];

            SidebarMenuButton btn = new SidebarMenuButton(badgeNo, labelMenu, i == 0);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pindahHalaman(indexMenu, cardKey, judulHeader, subHeader);
                }
            });
            daftarTombolMenu[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Kartu Profil Pengguna Aktif di Bawah Sidebar
        JPanel userBox = new JPanel(new BorderLayout(10, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        userBox.setOpaque(false);
        userBox.setAlignmentX(LEFT_ALIGNMENT);
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        userBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblSidebarNamaUser = new JLabel(penggunaAktif.getNama());
        lblSidebarNamaUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSidebarNamaUser.setForeground(Color.WHITE);

        lblSidebarRoleUser = new JLabel("\u25CF Peran Aktif: " + penggunaAktif.getRole());
        lblSidebarRoleUser.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSidebarRoleUser.setForeground(new Color(165, 214, 167));

        userBox.add(lblSidebarNamaUser, BorderLayout.NORTH);
        userBox.add(lblSidebarRoleUser, BorderLayout.SOUTH);
        sidebar.add(userBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        // Tombol Logout Modern
        JButton btnLogout = UIStyle.createDangerButton("Keluar / Logout Sesi");
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogout();
            }
        });
        sidebar.add(btnLogout);

        return sidebar;
    }

    /**
     * Tombol Menu Sidebar Kustom dengan sudut membulat, nomor badge, dan indikator bar aktif.
     */
    private static class SidebarMenuButton extends JButton {

        private final String badgeText;
        private final String titleText;
        private boolean active;
        private boolean hovered = false;

        public SidebarMenuButton(String badgeText, String titleText, boolean active) {
            super(titleText);
            this.badgeText = badgeText;
            this.titleText = titleText;
            this.active = active;

            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(218, 44));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIStyle.enableQualityRendering(g2);

            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                // Garis indikator hijau terang di sisi kiri
                g2.setColor(new Color(129, 199, 132));
                g2.fillRoundRect(0, 8, 4, h - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }

            // Badge nomor menu
            g2.setColor(active ? new Color(255, 255, 255, 45) : new Color(255, 255, 255, 20));
            g2.fillRoundRect(12, (h - 24) / 2, 26, 24, 7, 7);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(active ? Color.WHITE : new Color(165, 214, 167));
            g2.drawString(badgeText, 18, (h + 9) / 2 - 1);

            // Teks menu
            g2.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            g2.setColor(active ? Color.WHITE : new Color(226, 232, 240));
            g2.drawString(titleText, 48, (h + 10) / 2 - 1);

            g2.dispose();
        }
    }

    private void pindahHalaman(int indexAktif, String cardKey, String judulHeader, String subHeader) {
        for (int i = 0; i < daftarTombolMenu.length; i++) {
            daftarTombolMenu[i].setActive(i == indexAktif);
        }
        lblHeaderJudul.setText(judulHeader);
        lblHeaderSub.setText(subHeader);
        segarkanSeluruhHalaman();
        cardLayout.show(contentContainer, cardKey);
    }

    private JPanel buatHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.CARD_WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)
        ));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        lblHeaderJudul = new JLabel("Dashboard Evaluasi Pemborosan Makanan");
        lblHeaderJudul.setFont(UIStyle.FONT_TITLE);
        lblHeaderJudul.setForeground(UIStyle.TEXT_DARK);

        lblHeaderSub = new JLabel("Ringkasan statistik real-time & visualisasi pemborosan kantin");
        lblHeaderSub.setFont(UIStyle.FONT_SMALL);
        lblHeaderSub.setForeground(UIStyle.TEXT_MUTED);

        titleStack.add(lblHeaderJudul);
        titleStack.add(lblHeaderSub);
        header.add(titleStack, BorderLayout.WEST);

        // Badge tanggal & status di kanan header
        JPanel rightBadgeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightBadgeBox.setOpaque(false);

        JLabel lblDatePill = new JLabel("  \uD83D\uDCC5 Tanggal: " + LocalDate.now().toString() + "  ");
        lblDatePill.setFont(UIStyle.FONT_SMALL_BOLD);
        lblDatePill.setOpaque(true);
        lblDatePill.setBackground(UIStyle.LIGHT_GREEN_BG);
        lblDatePill.setForeground(UIStyle.PRIMARY_GREEN);
        lblDatePill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.SOFT_GREEN_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        rightBadgeBox.add(lblDatePill);
        header.add(rightBadgeBox, BorderLayout.EAST);

        return header;
    }

    private JPanel buatPanelDashboard() {
        JPanel dashPanel = new JPanel(new BorderLayout(16, 16));
        dashPanel.setBackground(UIStyle.ColorBG_NEUTRAL);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Empat Kartu Statistik Utama (KPI Cards) dengan Pita Aksen Membulat
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setBackground(UIStyle.ColorBG_NEUTRAL);

        lblKpiTotalBerat = new JLabel("0 g");
        lblKpiSubTotalBerat = new JLabel("0,00 kg total keseluruhan");
        kpiGrid.add(buatKartuKpi("TOTAL BERAT SISA", lblKpiTotalBerat, lblKpiSubTotalBerat, UIStyle.PRIMARY_GREEN));

        lblKpiJumlahCatatan = new JLabel("0 Catatan");
        lblKpiSubRataRata = new JLabel("Rata-rata: 0 g / catatan");
        kpiGrid.add(buatKartuKpi("JUMLAH PENCATATAN", lblKpiJumlahCatatan, lblKpiSubRataRata, UIStyle.INFO_TEAL));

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
                "Distribusi Pemborosan per Kategori Makanan", UIStyle.PRIMARY_GREEN);
        grafikDashboardPenyebab = new UIStyle.GrafikBarPanel(
                "Distribusi Pemborosan per Penyebab Sisa", UIStyle.INFO_TEAL);

        chartsGrid.add(grafikDashboardKategori);
        chartsGrid.add(grafikDashboardPenyebab);
        dashPanel.add(chartsGrid, BorderLayout.CENTER);

        // 3. Panel Bawah: Ringkasan Pemborosan Harian & Tombol Pintas Pencatatan
        JPanel dailyCard = new UIStyle.RoundedCardPanel(16, UIStyle.LIGHT_GREEN_BG, UIStyle.SOFT_GREEN_BORDER, null);
        dailyCard.setLayout(new BorderLayout(16, 8));
        dailyCard.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JPanel dailyTextPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        dailyTextPanel.setOpaque(false);

        lblRingkasanHarian = new JLabel("Ringkasan Pemborosan Hari Ini: 0,0 gram (0 pencatatan)");
        lblRingkasanHarian.setFont(UIStyle.FONT_SUBTITLE);
        lblRingkasanHarian.setForeground(UIStyle.SIDEBAR_DARK);

        lblRekomendasiHarian = new JLabel("Rekomendasi: -");
        lblRekomendasiHarian.setFont(UIStyle.FONT_BODY);
        lblRekomendasiHarian.setForeground(UIStyle.TEXT_DARK);

        dailyTextPanel.add(lblRingkasanHarian);
        dailyTextPanel.add(lblRekomendasiHarian);

        JButton btnKeInput = UIStyle.createPrimaryButton("+ Catat Sisa Makanan Baru");
        btnKeInput.setPreferredSize(new Dimension(225, 42));
        btnKeInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pindahHalaman(1, "INPUT",
                        "Pencatatan Cepat Sisa Makanan Harian",
                        "Formulir input harian untuk petugas operasional kantin");
            }
        });

        dailyCard.add(dailyTextPanel, BorderLayout.CENTER);
        dailyCard.add(btnKeInput, BorderLayout.EAST);

        dashPanel.add(dailyCard, BorderLayout.SOUTH);
        return dashPanel;
    }

    private JPanel buatKartuKpi(String judul, JLabel lblNilaiUtama, JLabel lblSubNilai, Color warnaAksen) {
        JPanel card = UIStyle.createAccentCardPanel(warnaAksen, 14, 18, 14, 18);
        card.setLayout(new BorderLayout(4, 8));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblNilaiUtama.setFont(UIStyle.FONT_KPI_VALUE);
        lblNilaiUtama.setForeground(UIStyle.TEXT_DARK);

        lblSubNilai.setFont(UIStyle.FONT_SMALL_BOLD);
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
                "Ringkasan Pemborosan Hari Ini (%s): %,.1f gram dari %d pencatatan  \u2014  Status: %s",
                hariIni.toString(), beratHariIni, catatanHariIni.size(), statusHariIni
        ));

        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );
        lblRekomendasiHarian.setText("Rekomendasi Keputusan: " + rekomendasi);

        // Segarkan sub-panel jika sudah diinisialisasi
        if (lblSidebarNamaUser != null) {
            lblSidebarNamaUser.setText(penggunaAktif.getNama());
        }
        if (lblSidebarRoleUser != null) {
            lblSidebarRoleUser.setText("\u25CF Peran Aktif: " + penggunaAktif.getRole());
        }
        if (panelInput != null) {
            panelInput.muatKategori();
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
        if (panelAdmin != null) {
            panelAdmin.muatDataAdmin();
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
