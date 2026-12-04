package pedulipangan.view;

import java.awt.BasicStroke;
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
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
 * Menggunakan sidebar slate gelap minimalis dengan ikon garis vektor dan tata letak bersih.
 */
@SuppressWarnings("serial")
public class DashboardFrame extends JFrame {

    // [MODUL 1 - Array 2 Dimensi (String[][])]
    // Daftar Menu Navigasi (Array 2D)
    private static final String[][] DEFINISI_MENU = {
        {"0", "Ringkasan", "DASHBOARD", "Ringkasan Evaluasi", "Statistik pemborosan makanan kantin secara keseluruhan"},
        {"1", "Catat Sisa", "INPUT", "Catat Sisa Makanan", "Input pencatatan harian sisa konsumsi makanan kantin"},
        {"2", "Data Catatan", "DATA", "Data Catatan Sisa", "Kelola, saring, dan cari riwayat catatan sisa makanan"},
        {"3", "Analisis", "ANALISIS", "Analisis Pemborosan", "Peringkat pemborosan, distribusi penyebab, dan matriks 7 hari"},
        {"4", "Laporan", "LAPORAN", "Laporan Berkala", "Pratinjau, cetak, dan ekspor laporan harian, mingguan, atau bulanan"},
        {"5", "Pengaturan Admin", "ADMIN", "Pengaturan & Akun", "Kelola akun pengguna, password login, dan master kategori"}
    };

    private static final File DEV_STATE_FILE = new File("build/.dev_state.properties");

    private final Pengguna penggunaAktif;
    private final boolean devMode;
    private int activeMenuIndex = 0;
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
        this(pengguna, false);
    }

    public DashboardFrame(Pengguna pengguna, boolean devMode) {
        this.penggunaAktif = pengguna != null
                ? pengguna
                : new Pengguna(1, "admin", "", "Pengelola Kantin", "PENGELOLA");
        this.devMode = devMode;
        this.authService = new AuthService();
        this.makananService = new MakananService();
        this.searchingService = new SearchingService();
        this.sortingService = new SortingService();
        this.analisisService = new AnalisisService();
        this.laporanService = new LaporanService();

        initComponents();
        segarkanSeluruhHalaman();
        if (this.devMode) {
            pulihkanStatusDev();
            pasangPenyimpanStatusDev();
        }
    }

    private void initComponents() {
        setTitle("PeduliPangan — Sistem Evaluasi Pemborosan Makanan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        // 1. Sidebar Navigasi Kiri
        JPanel sidebar = buatSidebar();
        rootPanel.add(sidebar, BorderLayout.WEST);

        // 2. Area Utama Kanan (Header + CardLayout Content dengan Canvas Bertekstur)
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UIStyle.ColorBG_NEUTRAL);

        JPanel headerBar = buatHeaderBar();
        mainArea.add(headerBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentContainer = new UIStyle.WorkspaceCanvasPanel(cardLayout);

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
     * Membuat sidebar navigasi dengan permukaan slate gelap matte dan ikon vektor minimalis.
     */
    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIStyle.SIDEBAR_DARK);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(236, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        // Header Brand
        JPanel brandBox = new JPanel(new BorderLayout(10, 0));
        brandBox.setOpaque(false);
        brandBox.setAlignmentX(LEFT_ALIGNMENT);
        brandBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        brandBox.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);
                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.fillRoundRect(0, 4, 32, 32, 8, 8);
                g2.setColor(Color.WHITE);
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(9, 26);
                leaf.quadTo(9, 12, 23, 12);
                leaf.quadTo(23, 26, 9, 26);
                g2.fill(leaf);
                g2.dispose();
            }
        };
        logoIcon.setOpaque(false);
        logoIcon.setPreferredSize(new Dimension(34, 40));
        brandBox.add(logoIcon, BorderLayout.WEST);

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 0));
        brandText.setOpaque(false);
        JLabel lblBrand = new JLabel("PeduliPangan");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblTagline = new JLabel("Evaluasi Konsumsi Kantin");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTagline.setForeground(new Color(148, 163, 184));
        brandText.add(lblBrand);
        brandText.add(lblTagline);
        brandBox.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 22)));

        JLabel lblNavGroup = new JLabel("   NAVIGASI");
        lblNavGroup.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblNavGroup.setForeground(new Color(100, 116, 139));
        lblNavGroup.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblNavGroup);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // [MODUL 1 - Array 1 Dimensi] & [MODUL 3 - Perulangan For]
        daftarTombolMenu = new SidebarMenuButton[DEFINISI_MENU.length];
        for (int i = 0; i < DEFINISI_MENU.length; i++) {
            final int indexMenu = i;
            final String labelMenu = DEFINISI_MENU[i][1];
            final String cardKey = DEFINISI_MENU[i][2];
            final String judulHeader = DEFINISI_MENU[i][3];
            final String subHeader = DEFINISI_MENU[i][4];

            SidebarMenuButton btn = new SidebarMenuButton(i, labelMenu, i == 0);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pindahHalaman(indexMenu, cardKey, judulHeader, subHeader);
                }
            });
            daftarTombolMenu[i] = btn;
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Kartu Profil Pengguna di Bawah Sidebar
        JPanel userBox = new JPanel(new BorderLayout(8, 2));
        userBox.setBackground(UIStyle.SIDEBAR_BG);
        userBox.setAlignmentX(LEFT_ALIGNMENT);
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        userBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        lblSidebarNamaUser = new JLabel(penggunaAktif.getNama());
        lblSidebarNamaUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSidebarNamaUser.setForeground(Color.WHITE);

        lblSidebarRoleUser = new JLabel(penggunaAktif.getUsername() + "  \u00B7  " + penggunaAktif.getRole());
        lblSidebarRoleUser.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSidebarRoleUser.setForeground(new Color(148, 163, 184));

        userBox.add(lblSidebarNamaUser, BorderLayout.NORTH);
        userBox.add(lblSidebarRoleUser, BorderLayout.SOUTH);
        sidebar.add(userBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // Tombol Keluar Sesi bergaya Ghost Dark Slate (tidak mencolok merah)
        JButton btnLogout = new UIStyle.ModernButton(
                "Keluar Sesi",
                UIStyle.SIDEBAR_BG,
                new Color(51, 65, 85),
                new Color(71, 85, 105),
                new Color(203, 213, 225),
                new Color(51, 65, 85),
                8
        );
        btnLogout.setFont(UIStyle.FONT_SMALL_BOLD);
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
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
     * Tombol Menu Sidebar dengan ikon garis vektor 1.5px dan indikator aktif yang bersih.
     */
    private static class SidebarMenuButton extends JButton {

        private final int iconIndex;
        private final String titleText;
        private boolean active;
        private boolean hovered = false;

        public SidebarMenuButton(int iconIndex, String titleText, boolean active) {
            super(titleText);
            this.iconIndex = iconIndex;
            this.titleText = titleText;
            this.active = active;

            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(208, 38));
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

        // [MODUL 6 - OOP II: Polymorphism (Method Overriding paintComponent)]
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UIStyle.enableQualityRendering(g2);

            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(UIStyle.SIDEBAR_BG);
                g2.fillRoundRect(0, 0, w, h, 8, 8);
                g2.setColor(UIStyle.ACCENT_GREEN);
                g2.fillRoundRect(0, 8, 3, h - 16, 3, 3);
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, w, h, 8, 8);
            }

            Color fg = active ? Color.WHITE : new Color(148, 163, 184);
            Color iconColor = active ? UIStyle.ACCENT_GREEN : new Color(148, 163, 184);

            // Gambar Ikon Vektor Minimalis 14x14 di sisi kiri
            drawMenuIcon(g2, iconIndex, 14, (h - 14) / 2, iconColor);

            // Teks menu
            g2.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
            g2.setColor(fg);
            g2.drawString(titleText, 38, (h + 10) / 2 - 1);

            g2.dispose();
        }

        // [MODUL 2 - Pengkondisian Switch-Case untuk menggambar ikon vektor berdasarkan indeks menu]
        private void drawMenuIcon(Graphics2D g2, int idx, int x, int y, Color col) {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (idx) {
                case 0: // Ringkasan (Grid 2x2)
                    g2.drawRoundRect(x, y, 5, 5, 2, 2);
                    g2.drawRoundRect(x + 8, y, 5, 5, 2, 2);
                    g2.drawRoundRect(x, y + 8, 5, 5, 2, 2);
                    g2.drawRoundRect(x + 8, y + 8, 5, 5, 2, 2);
                    break;
                case 1: // Catat Sisa (Plus in box)
                    g2.drawRoundRect(x, y, 13, 13, 3, 3);
                    g2.drawLine(x + 6, y + 3, x + 6, y + 10);
                    g2.drawLine(x + 3, y + 6, x + 10, y + 6);
                    break;
                case 2: // Data Catatan (Table rows)
                    g2.drawRoundRect(x, y, 13, 13, 3, 3);
                    g2.drawLine(x, y + 4, x + 13, y + 4);
                    g2.drawLine(x + 4, y + 8, x + 10, y + 8);
                    break;
                case 3: // Analisis (Bar chart)
                    g2.drawLine(x + 2, y + 12, x + 2, y + 7);
                    g2.drawLine(x + 6, y + 12, x + 6, y + 2);
                    g2.drawLine(x + 11, y + 12, x + 11, y + 5);
                    break;
                case 4: // Laporan (Document)
                    g2.drawRoundRect(x + 1, y, 11, 13, 2, 2);
                    g2.drawLine(x + 4, y + 4, x + 9, y + 4);
                    g2.drawLine(x + 4, y + 7, x + 9, y + 7);
                    g2.drawLine(x + 4, y + 10, x + 7, y + 10);
                    break;
                default: // Pengaturan Admin (Sliders)
                    g2.drawLine(x + 1, y + 3, x + 12, y + 3);
                    g2.fillOval(x + 3, y + 1, 4, 4);
                    g2.drawLine(x + 1, y + 10, x + 12, y + 10);
                    g2.fillOval(x + 7, y + 8, 4, 4);
                    break;
            }
        }
    }

    private void pindahHalaman(int indexAktif, String cardKey, String judulHeader, String subHeader) {
        this.activeMenuIndex = indexAktif;
        for (int i = 0; i < daftarTombolMenu.length; i++) {
            daftarTombolMenu[i].setActive(i == indexAktif);
        }
        lblHeaderJudul.setText(judulHeader);
        lblHeaderSub.setText(subHeader);
        segarkanSeluruhHalaman();
        cardLayout.show(contentContainer, cardKey);
        if (devMode) {
            simpanStatusDev();
        }
    }

    private JPanel buatHeaderBar() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(246, 250, 248),
                        getWidth(), getHeight(), new Color(237, 245, 241)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        lblHeaderJudul = new JLabel("Ringkasan Evaluasi");
        lblHeaderJudul.setFont(UIStyle.FONT_TITLE);
        lblHeaderJudul.setForeground(UIStyle.TEXT_DARK);

        lblHeaderSub = new JLabel("Statistik pemborosan makanan kantin secara keseluruhan");
        lblHeaderSub.setFont(UIStyle.FONT_SMALL);
        lblHeaderSub.setForeground(UIStyle.TEXT_MUTED);

        titleStack.add(lblHeaderJudul);
        titleStack.add(lblHeaderSub);
        header.add(titleStack, BorderLayout.WEST);

        JPanel rightBadgeBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightBadgeBox.setOpaque(false);

        if (devMode) {
            JLabel lblDevBadge = new JLabel("LIVE RELOAD");
            lblDevBadge.setFont(UIStyle.FONT_SMALL_BOLD);
            lblDevBadge.setOpaque(true);
            lblDevBadge.setBackground(UIStyle.LIGHT_GREEN_BG);
            lblDevBadge.setForeground(UIStyle.PRIMARY_GREEN);
            lblDevBadge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIStyle.SOFT_GREEN_BORDER, 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            rightBadgeBox.add(lblDevBadge);
        }

        JLabel lblDatePill = new JLabel(LocalDate.now().toString());
        lblDatePill.setFont(UIStyle.FONT_SMALL_BOLD);
        lblDatePill.setOpaque(true);
        lblDatePill.setBackground(Color.WHITE);
        lblDatePill.setForeground(UIStyle.TEXT_DARK);
        lblDatePill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));

        rightBadgeBox.add(lblDatePill);
        header.add(rightBadgeBox, BorderLayout.EAST);

        return header;
    }

    private JPanel buatPanelDashboard() {
        JPanel dashPanel = new JPanel(new BorderLayout(16, 16));
        dashPanel.setOpaque(false);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Empat Kartu Metrik Utama (Putih Bersih Kontras di atas Canvas Sage-Slate)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        lblKpiTotalBerat = new JLabel("0 g");
        lblKpiSubTotalBerat = new JLabel("0,00 kg total");
        kpiGrid.add(buatKartuMetrik("Total Berat Sisa", lblKpiTotalBerat, lblKpiSubTotalBerat, UIStyle.PRIMARY_GREEN));

        lblKpiJumlahCatatan = new JLabel("0 Catatan");
        lblKpiSubRataRata = new JLabel("Rata-rata 0 g / catatan");
        kpiGrid.add(buatKartuMetrik("Volume Pencatatan", lblKpiJumlahCatatan, lblKpiSubRataRata, new Color(14, 116, 144)));

        lblKpiMakananTertinggi = new JLabel("-");
        lblKpiSubMakananTertinggi = new JLabel("0 g terbuang");
        kpiGrid.add(buatKartuMetrik("Sisa Terbanyak", lblKpiMakananTertinggi, lblKpiSubMakananTertinggi, UIStyle.WARNING_AMBER));

        lblKpiPenyebabDominan = new JLabel("-");
        lblKpiSubPenyebabDominan = new JLabel("Penyebab utama");
        kpiGrid.add(buatKartuMetrik("Penyebab Dominan", lblKpiPenyebabDominan, lblKpiSubPenyebabDominan, new Color(190, 18, 60)));

        dashPanel.add(kpiGrid, BorderLayout.NORTH);

        // 2. Dua Grafik Visual Statistik Pemborosan di Tengah
        JPanel chartsGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        chartsGrid.setOpaque(false);

        grafikDashboardKategori = new UIStyle.GrafikBarPanel(
                "Distribusi per Kategori Makanan", UIStyle.PRIMARY_GREEN);
        grafikDashboardPenyebab = new UIStyle.GrafikBarPanel(
                "Distribusi per Penyebab Sisa", UIStyle.INFO_TEAL);

        chartsGrid.add(grafikDashboardKategori);
        chartsGrid.add(grafikDashboardPenyebab);
        dashPanel.add(chartsGrid, BorderLayout.CENTER);

        // 3. Panel Bawah: Ringkasan Pemborosan Harian (Bernuansa Emerald Lembut)
        JPanel dailyCard = new UIStyle.RoundedCardPanel(12, UIStyle.LIGHT_GREEN_BG, UIStyle.SOFT_GREEN_BORDER, UIStyle.PRIMARY_GREEN);
        dailyCard.setLayout(new BorderLayout(16, 6));
        dailyCard.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 18));

        JPanel dailyTextPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        dailyTextPanel.setOpaque(false);

        lblRingkasanHarian = new JLabel("Hari Ini: 0,0 gram (0 pencatatan)");
        lblRingkasanHarian.setFont(UIStyle.FONT_SUBTITLE);
        lblRingkasanHarian.setForeground(new Color(6, 78, 59));

        lblRekomendasiHarian = new JLabel("Rekomendasi: -");
        lblRekomendasiHarian.setFont(UIStyle.FONT_SMALL);
        lblRekomendasiHarian.setForeground(new Color(15, 118, 110));

        dailyTextPanel.add(lblRingkasanHarian);
        dailyTextPanel.add(lblRekomendasiHarian);

        JButton btnKeInput = UIStyle.createPrimaryButton("Catat Sisa Baru");
        btnKeInput.setPreferredSize(new Dimension(160, 36));
        btnKeInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pindahHalaman(1, "INPUT",
                        "Catat Sisa Makanan",
                        "Input pencatatan harian sisa konsumsi makanan kantin");
            }
        });

        dailyCard.add(dailyTextPanel, BorderLayout.CENTER);
        dailyCard.add(btnKeInput, BorderLayout.EAST);

        dashPanel.add(dailyCard, BorderLayout.SOUTH);
        return dashPanel;
    }

    private JPanel buatKartuMetrik(String judul, JLabel lblNilaiUtama, JLabel lblSubNilai, Color warnaIndikator) {
        JPanel card = UIStyle.createAccentCardPanel(warnaIndikator, 14, 18, 14, 16);
        card.setLayout(new BorderLayout(4, 6));

        JLabel lblTitle = new JLabel(judul);
        lblTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblNilaiUtama.setFont(UIStyle.FONT_KPI_VALUE);
        lblNilaiUtama.setForeground(UIStyle.TEXT_DARK);

        lblSubNilai.setFont(UIStyle.FONT_SMALL);
        lblSubNilai.setForeground(UIStyle.TEXT_MUTED);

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

        lblKpiTotalBerat.setText(String.format("%,.0f g", totalBerat));
        lblKpiSubTotalBerat.setText(String.format("Setara %,.2f kg keseluruhan", totalBerat / 1000.0));

        lblKpiJumlahCatatan.setText(jumlahCatatan + " Catatan");
        lblKpiSubRataRata.setText(String.format("Rata-rata %,.1f g / catatan", rataRata));

        if (makananTertinggi != null) {
            String namaTop = makananTertinggi.getNamaMakanan();
            lblKpiMakananTertinggi.setFont(namaTop.length() > 15
                    ? new Font("Segoe UI", Font.BOLD, 17) : UIStyle.FONT_KPI_VALUE);
            lblKpiMakananTertinggi.setText(namaTop);
            lblKpiMakananTertinggi.setToolTipText(namaTop);
            lblKpiSubMakananTertinggi.setText(String.format("%,.0f g (%d pencatatan)",
                    makananTertinggi.getTotalBeratSisa(), makananTertinggi.getJumlahPencatatan()));
        } else {
            lblKpiMakananTertinggi.setFont(UIStyle.FONT_KPI_VALUE);
            lblKpiMakananTertinggi.setText("-");
            lblKpiSubMakananTertinggi.setText("Belum ada data");
        }

        Map<String, Double> persenPenyebab = analisisService.hitungPersentasePerPenyebab(semuaCatatan);
        double persenDom = persenPenyebab.containsKey(penyebabDominan) ? persenPenyebab.get(penyebabDominan) : 0.0;
        lblKpiPenyebabDominan.setFont(penyebabDominan != null && penyebabDominan.length() > 15
                ? new Font("Segoe UI", Font.BOLD, 17) : UIStyle.FONT_KPI_VALUE);
        lblKpiPenyebabDominan.setText(penyebabDominan);
        lblKpiPenyebabDominan.setToolTipText(penyebabDominan);
        lblKpiSubPenyebabDominan.setText(String.format("%.1f%% dari total berat sisa", persenDom));

        Map<String, Double> beratKategori = analisisService.hitungBeratPerKategori(semuaCatatan);
        Map<String, Double> beratPenyebab = analisisService.hitungBeratPerPenyebab(semuaCatatan);
        grafikDashboardKategori.setData(beratKategori, totalBerat);
        grafikDashboardPenyebab.setData(beratPenyebab, totalBerat);

        LocalDate hariIni = LocalDate.now();
        ArrayList<CatatanSisa> catatanHariIni = searchingService.cariBerdasarkanTanggal(semuaCatatan, hariIni);
        double beratHariIni = analisisService.hitungTotalSisa(catatanHariIni);
        String statusHariIni = analisisService.tentukanStatusEvaluasi(beratHariIni);
        lblRingkasanHarian.setText(String.format(
                "Hari Ini (%s): %,.1f g dari %d pencatatan  \u00B7  Status %s",
                hariIni.toString(), beratHariIni, catatanHariIni.size(), statusHariIni
        ));

        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );
        lblRekomendasiHarian.setText("Rekomendasi: " + rekomendasi);

        if (lblSidebarNamaUser != null) {
            lblSidebarNamaUser.setText(penggunaAktif.getNama());
        }
        if (lblSidebarRoleUser != null) {
            lblSidebarRoleUser.setText(penggunaAktif.getUsername() + "  \u00B7  " + penggunaAktif.getRole());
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

    private void pasangPenyimpanStatusDev() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                if (isShowing()) {
                    simpanStatusDev();
                }
            }

            @Override
            public void componentResized(ComponentEvent e) {
                if (isShowing()) {
                    simpanStatusDev();
                }
            }
        });
    }

    private void simpanStatusDev() {
        try {
            File parent = DEV_STATE_FILE.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Properties props = new Properties();
            props.setProperty("menuIndex", String.valueOf(activeMenuIndex));
            props.setProperty("x", String.valueOf(getX()));
            props.setProperty("y", String.valueOf(getY()));
            props.setProperty("w", String.valueOf(getWidth()));
            props.setProperty("h", String.valueOf(getHeight()));
            props.setProperty("extendedState", String.valueOf(getExtendedState()));
            try (FileOutputStream fos = new FileOutputStream(DEV_STATE_FILE)) {
                props.store(fos, "PeduliPangan Live Reload State");
            }
        } catch (IOException ignored) {
        }
    }

    private void pulihkanStatusDev() {
        if (!DEV_STATE_FILE.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(DEV_STATE_FILE)) {
            props.load(fis);
            int idx = Integer.parseInt(props.getProperty("menuIndex", "0"));
            if (idx >= 0 && idx < DEFINISI_MENU.length) {
                pindahHalaman(idx, DEFINISI_MENU[idx][2], DEFINISI_MENU[idx][3], DEFINISI_MENU[idx][4]);
            }
            int w = Integer.parseInt(props.getProperty("w", String.valueOf(getWidth())));
            int h = Integer.parseInt(props.getProperty("h", String.valueOf(getHeight())));
            int x = Integer.parseInt(props.getProperty("x", String.valueOf(getX())));
            int y = Integer.parseInt(props.getProperty("y", String.valueOf(getY())));
            int extState = Integer.parseInt(props.getProperty("extendedState", "0"));
            if (w >= 800 && h >= 550) {
                setBounds(x, y, w, h);
            }
            if ((extState & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH) {
                setExtendedState(JFrame.MAXIMIZED_BOTH);
            }
        } catch (Exception ignored) {
        }
    }

    private void prosesLogout() {
        int jawab = JOptionPane.showConfirmDialog(
                this,
                "Keluar dari sesi pengguna saat ini?",
                "Konfirmasi Keluar",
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
