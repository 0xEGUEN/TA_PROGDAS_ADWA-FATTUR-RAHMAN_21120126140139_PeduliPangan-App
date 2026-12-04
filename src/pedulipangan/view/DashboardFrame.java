package pedulipangan.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.Properties;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import pedulipangan.model.CatatanSisa;
import pedulipangan.model.Lagu;
import pedulipangan.model.Makanan;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AnalisisService;
import pedulipangan.service.AuthService;
import pedulipangan.service.LaporanService;
import pedulipangan.service.MakananService;
import pedulipangan.service.MusikService;
import pedulipangan.service.SearchingService;
import pedulipangan.service.SortingService;

/**
 * Jendela Utama Aplikasi PeduliPangan (DashboardFrame).
 * Mengadopsi tata letak desktop native dengan panel sumber (Source List) batu hangat
 * dan ringkasan buku besar (Unified Ledger Strip) 4 kolom tanpa kartu mengambang berlebihan.
 */
@SuppressWarnings("serial")
public class DashboardFrame extends JFrame {

    // [MODUL 1 - Array 2 Dimensi (String[][])]
    // Daftar Menu Navigasi (Array 2D)
    private static final String[][] DEFINISI_MENU = {
        {"0", "Ringkasan", "DASHBOARD", "Ringkasan Evaluasi", "Rekapitulasi total, kategori, dan penyebab sisa konsumsi kantin"},
        {"1", "Catat Sisa", "INPUT", "Pencatatan Sisa Makanan", "Formulir pencatatan harian sisa konsumsi makanan (satuan gram)"},
        {"2", "Data Catatan", "DATA", "Daftar Catatan Sisa", "Tabel data induk, penyaringan multi-kriteria, dan pengurutan berat"},
        {"3", "Analisis", "ANALISIS", "Analisis & Matriks 7 Hari", "Evaluasi peringkat pemborosan dan matriks kategori per tanggal"},
        {"4", "Laporan", "LAPORAN", "Laporan Evaluasi", "Dokumen laporan berkala harian, mingguan, dan bulanan"},
        {"5", "Musik Latar", "MUSIK", "Pemutar Musik Latar", "Putar instrumen santai bawaan atau file lagu lokal (.mp3 / .wav / .mid)"},
        {"6", "Pengaturan", "ADMIN", "Pengaturan Sistem & Akun", "Manajemen akun pengguna, password login, dan kategori makanan"}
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
    private final MusikService musikService;

    // Navigasi CardLayout
    private CardLayout cardLayout;
    private JPanel sidebarPanel;
    private JPanel contentContainer;
    private JLabel lblHeaderJudul;
    private JLabel lblHeaderSub;
    private JLabel lblSkalaFont;
    private SidebarMenuButton[] daftarTombolMenu;

    // Komponen Ringkasan Ledger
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
    private MusikFrame panelMusik;
    private adminpanel panelAdmin;
    private JLabel lblSidebarNamaUser;
    private JLabel lblSidebarRoleUser;
    private JLabel lblMiniMusikJudul;
    private JButton btnMiniPutar;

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
        this.musikService = new MusikService();

        initComponents();
        segarkanSeluruhHalaman();
        this.musikService.tambahPendengarPerubahan(new Runnable() {
            @Override
            public void run() {
                perbaruiMiniPlayerSidebar();
            }
        });
        perbaruiMiniPlayerSidebar();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                musikService.tutup();
            }
        });
        if (this.devMode) {
            pulihkanStatusDev();
            pasangPenyimpanStatusDev();
        }
    }

    private void initComponents() {
        setTitle("PeduliPangan — Evaluasi Pemborosan Makanan Kantin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 740);
        setMinimumSize(new Dimension(1040, 660));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        // 1. Sidebar Source-List Kiri (Batu Hangat Matte)
        sidebarPanel = buatSidebar();
        rootPanel.add(sidebarPanel, BorderLayout.WEST);

        // 2. Area Kerja Kanan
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
        panelMusik = new MusikFrame(musikService);
        panelAdmin = new adminpanel(penggunaAktif, authService, makananService, refreshCallback);

        contentContainer.add(panelDashboard, "DASHBOARD");
        contentContainer.add(panelInput, "INPUT");
        contentContainer.add(panelDataMakanan, "DATA");
        contentContainer.add(panelAnalisis, "ANALISIS");
        contentContainer.add(panelLaporan, "LAPORAN");
        contentContainer.add(panelMusik, "MUSIK");
        contentContainer.add(panelAdmin, "ADMIN");

        mainArea.add(contentContainer, BorderLayout.CENTER);
        rootPanel.add(mainArea, BorderLayout.CENTER);

        setContentPane(rootPanel);
        pasangShortcutUkuranFont(rootPanel);
        sesuaikanUkuranKomponenSidebar();
    }

    /**
     * Sidebar bergaya desktop source-list di atas warna batu hangat (#E0DCD3)
     * dengan garis pemisah kanan 1px yang tegas.
     */
    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(214, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(196, 190, 178)),
                BorderFactory.createEmptyBorder(16, 12, 14, 12)
        ));

        // Identitas Aplikasi Ringkas Tanpa Ikon Kartun
        JPanel brandBox = new JPanel(new GridLayout(2, 1, 0, 1));
        brandBox.setOpaque(false);
        brandBox.setAlignmentX(LEFT_ALIGNMENT);
        brandBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(202, 196, 184)),
                BorderFactory.createEmptyBorder(0, 6, 10, 6)
        ));

        JLabel lblBrand = new JLabel("PeduliPangan");
        lblBrand.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(UIStyle.TEXT_DARK);

        JLabel lblTagline = new JLabel("Evaluasi Konsumsi Kantin");
        lblTagline.setFont(UIStyle.FONT_SMALL);
        lblTagline.setForeground(UIStyle.TEXT_MUTED);

        brandBox.add(lblBrand);
        brandBox.add(lblTagline);
        sidebar.add(brandBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 14)));

        JLabel lblNavGroup = new JLabel("  MENU");
        lblNavGroup.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 10));
        lblNavGroup.setForeground(UIStyle.TEXT_MUTED);
        lblNavGroup.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblNavGroup);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));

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
            sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        }

        sidebar.add(Box.createVerticalGlue());

        // Panel Mini Kontrol Musik di Sidebar (agar musik bisa dikontrol dari menu mana saja)
        JPanel miniPlayer = new JPanel(new BorderLayout(4, 4));
        miniPlayer.setBackground(UIStyle.CARD_WHITE);
        miniPlayer.setAlignmentX(LEFT_ALIGNMENT);
        miniPlayer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        miniPlayer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(196, 190, 178), 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        lblMiniMusikJudul = new JLabel("Lagu: Kafe Sore");
        lblMiniMusikJudul.setFont(UIStyle.FONT_SMALL_BOLD);
        lblMiniMusikJudul.setForeground(UIStyle.TEXT_DARK);
        lblMiniMusikJudul.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblMiniMusikJudul.setToolTipText("Klik untuk membuka halaman Musik Latar");
        lblMiniMusikJudul.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pindahHalaman(5, DEFINISI_MENU[5][2], DEFINISI_MENU[5][3], DEFINISI_MENU[5][4]);
            }
        });

        JPanel miniBtnRow = new JPanel(new GridLayout(1, 2, 4, 0));
        miniBtnRow.setOpaque(false);

        btnMiniPutar = UIStyle.createPrimaryButton("Putar");
        btnMiniPutar.setFont(UIStyle.FONT_SMALL_BOLD);
        btnMiniPutar.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        btnMiniPutar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.togglePutarJeda();
            }
        });

        JButton btnMiniNext = UIStyle.createSecondaryButton("Lagu >|");
        btnMiniNext.setFont(UIStyle.FONT_SMALL_BOLD);
        btnMiniNext.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        btnMiniNext.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.laguBerikutnya();
            }
        });

        miniBtnRow.add(btnMiniPutar);
        miniBtnRow.add(btnMiniNext);

        miniPlayer.add(lblMiniMusikJudul, BorderLayout.NORTH);
        miniPlayer.add(miniBtnRow, BorderLayout.SOUTH);
        sidebar.add(miniPlayer);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // Informasi Sesi Pengguna di Bawah Sidebar
        JPanel userBox = new JPanel(new GridLayout(2, 1, 0, 2));
        userBox.setOpaque(false);
        userBox.setAlignmentX(LEFT_ALIGNMENT);
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        userBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(202, 196, 184)),
                BorderFactory.createEmptyBorder(10, 6, 6, 6)
        ));

        lblSidebarNamaUser = new JLabel(penggunaAktif.getNama());
        lblSidebarNamaUser.setFont(UIStyle.FONT_BOLD);
        lblSidebarNamaUser.setForeground(UIStyle.TEXT_DARK);

        lblSidebarRoleUser = new JLabel(penggunaAktif.getUsername() + " \u00B7 " + penggunaAktif.getRole());
        lblSidebarRoleUser.setFont(UIStyle.FONT_SMALL);
        lblSidebarRoleUser.setForeground(UIStyle.TEXT_MUTED);

        userBox.add(lblSidebarNamaUser);
        userBox.add(lblSidebarRoleUser);
        sidebar.add(userBox);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));

        JButton btnLogout = UIStyle.createSecondaryButton("Keluar Sesi");
        btnLogout.setFont(UIStyle.FONT_SMALL_BOLD);
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 31));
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
     * Tombol navigasi bergaya native desktop source-list (sudut 4px, indikator garis 2px).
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
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            setPreferredSize(new Dimension(188, 34));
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
                g2.setColor(UIStyle.CARD_WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
                g2.setColor(new Color(196, 190, 178));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 4, 4);
                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.fillRect(0, 6, 3, h - 12);
            } else if (hovered) {
                g2.setColor(UIStyle.SIDEBAR_DARK);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 4, 4);
            }

            Color fg = active ? UIStyle.TEXT_DARK : new Color(68, 65, 58);
            Color iconCol = active ? UIStyle.PRIMARY_GREEN : new Color(102, 99, 91);

            drawMenuIcon(g2, iconIndex, 11, (h - 12) / 2, iconCol);

            Font menuFont = active ? UIStyle.FONT_BOLD : UIStyle.FONT_BODY;
            g2.setFont(menuFont);
            g2.setColor(fg);
            int textY = (h + g2.getFontMetrics(menuFont).getAscent() - g2.getFontMetrics(menuFont).getDescent()) / 2;
            g2.drawString(titleText, 32, textY);

            g2.dispose();
        }

        // [MODUL 2 - Pengkondisian Switch-Case untuk menggambar ikon garis sederhana]
        private void drawMenuIcon(Graphics2D g2, int idx, int x, int y, Color col) {
            g2.setColor(col);
            g2.setStroke(new BasicStroke(1.3f));
            switch (idx) {
                case 0: // Ringkasan
                    g2.drawRect(x, y, 5, 5);
                    g2.drawRect(x + 7, y, 5, 5);
                    g2.drawRect(x, y + 7, 5, 5);
                    g2.drawRect(x + 7, y + 7, 5, 5);
                    break;
                case 1: // Catat Sisa
                    g2.drawRect(x, y, 12, 12);
                    g2.drawLine(x + 6, y + 3, x + 6, y + 9);
                    g2.drawLine(x + 3, y + 6, x + 9, y + 6);
                    break;
                case 2: // Data Catatan
                    g2.drawRect(x, y, 12, 12);
                    g2.drawLine(x, y + 4, x + 12, y + 4);
                    g2.drawLine(x, y + 8, x + 12, y + 8);
                    break;
                case 3: // Analisis
                    g2.drawLine(x + 1, y + 11, x + 1, y + 6);
                    g2.drawLine(x + 6, y + 11, x + 6, y + 1);
                    g2.drawLine(x + 11, y + 11, x + 11, y + 4);
                    break;
                case 4: // Laporan
                    g2.drawRect(x + 1, y, 10, 12);
                    g2.drawLine(x + 3, y + 4, x + 9, y + 4);
                    g2.drawLine(x + 3, y + 7, x + 9, y + 7);
                    break;
                case 5: // Musik Latar (Not Balok)
                    g2.drawLine(x + 4, y + 2, x + 11, y + 1);
                    g2.drawLine(x + 4, y + 2, x + 4, y + 9);
                    g2.drawLine(x + 11, y + 1, x + 11, y + 8);
                    g2.fillOval(x + 1, y + 8, 4, 4);
                    g2.fillOval(x + 8, y + 7, 4, 4);
                    break;
                default: // Pengaturan
                    g2.drawLine(x, y + 3, x + 12, y + 3);
                    g2.fillRect(x + 3, y + 1, 3, 5);
                    g2.drawLine(x, y + 9, x + 12, y + 9);
                    g2.fillRect(x + 7, y + 7, 3, 5);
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
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(11, 20, 11, 20)
        ));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 1));
        titleStack.setOpaque(false);

        lblHeaderJudul = new JLabel("Ringkasan Evaluasi");
        lblHeaderJudul.setFont(UIStyle.FONT_TITLE);
        lblHeaderJudul.setForeground(UIStyle.TEXT_DARK);

        lblHeaderSub = new JLabel("Rekapitulasi total, kategori, dan penyebab sisa konsumsi kantin");
        lblHeaderSub.setFont(UIStyle.FONT_SMALL);
        lblHeaderSub.setForeground(UIStyle.TEXT_MUTED);

        titleStack.add(lblHeaderJudul);
        titleStack.add(lblHeaderSub);
        header.add(titleStack, BorderLayout.WEST);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        rightBox.setOpaque(false);

        if (devMode) {
            JLabel lblDev = new JLabel("[Mode Dev Aktif]");
            lblDev.setFont(UIStyle.FONT_MONO);
            lblDev.setForeground(UIStyle.PRIMARY_GREEN);
            rightBox.add(lblDev);
        }

        // Kontrol Kustomisasi Ukuran Teks (A- / Persentase / A+)
        JPanel fontControlBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        fontControlBox.setOpaque(false);

        JLabel lblFontCaption = new JLabel("Teks:");
        lblFontCaption.setFont(UIStyle.FONT_SMALL_BOLD);
        lblFontCaption.setForeground(UIStyle.TEXT_MUTED);

        JButton btnFontKecil = UIStyle.createSecondaryButton("A-");
        btnFontKecil.setToolTipText("Perkecil ukuran tulisan (Ctrl + -)");
        btnFontKecil.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        btnFontKecil.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahUkuranFont(-1);
            }
        });

        lblSkalaFont = new JLabel(UIStyle.getFontScalePercent() + "%");
        lblSkalaFont.setFont(UIStyle.FONT_MONO);
        lblSkalaFont.setForeground(UIStyle.TEXT_DARK);
        lblSkalaFont.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblSkalaFont.setToolTipText("Klik untuk reset ukuran tulisan ke 100% (Ctrl + 0)");
        lblSkalaFont.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                resetUkuranFont();
            }
        });

        JButton btnFontBesar = UIStyle.createSecondaryButton("A+");
        btnFontBesar.setToolTipText("Perbesar ukuran tulisan (Ctrl + =)");
        btnFontBesar.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        btnFontBesar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahUkuranFont(1);
            }
        });

        fontControlBox.add(lblFontCaption);
        fontControlBox.add(btnFontKecil);
        fontControlBox.add(lblSkalaFont);
        fontControlBox.add(btnFontBesar);
        rightBox.add(fontControlBox);

        JLabel lblDate = new JLabel("  \u00B7  " + LocalDate.now().toString());
        lblDate.setFont(UIStyle.FONT_MONO);
        lblDate.setForeground(UIStyle.TEXT_MUTED);
        rightBox.add(lblDate);

        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelDashboard() {
        JPanel dashPanel = new JPanel(new BorderLayout(12, 12));
        dashPanel.setOpaque(false);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Lembar Ringkasan Terpadu 4 Kolom (Unified Ledger Strip — Bukan 4 Kartu Terpisah)
        JPanel ledgerStrip = new JPanel(new GridLayout(1, 4, 0, 0));
        ledgerStrip.setBackground(UIStyle.CARD_WHITE);
        ledgerStrip.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1));

        lblKpiTotalBerat = new JLabel("0 g");
        lblKpiSubTotalBerat = new JLabel("0,00 kg keseluruhan");
        ledgerStrip.add(buatKolomLedger("TOTAL BERAT SISA", lblKpiTotalBerat, lblKpiSubTotalBerat, true));

        lblKpiJumlahCatatan = new JLabel("0 Catatan");
        lblKpiSubRataRata = new JLabel("Rata-rata 0 g / catatan");
        ledgerStrip.add(buatKolomLedger("VOLUME PENCATATAN", lblKpiJumlahCatatan, lblKpiSubRataRata, true));

        lblKpiMakananTertinggi = new JLabel("-");
        lblKpiSubMakananTertinggi = new JLabel("0 g terbuang");
        ledgerStrip.add(buatKolomLedger("SISA TERBANYAK", lblKpiMakananTertinggi, lblKpiSubMakananTertinggi, true));

        lblKpiPenyebabDominan = new JLabel("-");
        lblKpiSubPenyebabDominan = new JLabel("Penyebab utama");
        ledgerStrip.add(buatKolomLedger("PENYEBAB DOMINAN", lblKpiPenyebabDominan, lblKpiSubPenyebabDominan, false));

        dashPanel.add(ledgerStrip, BorderLayout.NORTH);

        // 2. Dua Tabel Grafik Distribusi Berdampingan
        JPanel chartsGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        chartsGrid.setOpaque(false);

        grafikDashboardKategori = new UIStyle.GrafikBarPanel(
                "Distribusi Berat per Kategori", UIStyle.PRIMARY_GREEN);
        grafikDashboardPenyebab = new UIStyle.GrafikBarPanel(
                "Distribusi Berat per Penyebab", UIStyle.INFO_TEAL);

        chartsGrid.add(grafikDashboardKategori);
        chartsGrid.add(grafikDashboardPenyebab);
        dashPanel.add(chartsGrid, BorderLayout.CENTER);

        // 3. Baris Status Harian & Tombol Input di Bawah (Linen Strip Bersih)
        JPanel statusStrip = new JPanel(new BorderLayout(14, 4));
        statusStrip.setBackground(UIStyle.TABLE_HEADER_BG);
        statusStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(11, 16, 11, 16)
        ));

        JPanel dailyTextPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        dailyTextPanel.setOpaque(false);

        lblRingkasanHarian = new JLabel("Hari Ini: 0,0 gram (0 pencatatan)");
        lblRingkasanHarian.setFont(UIStyle.FONT_BOLD);
        lblRingkasanHarian.setForeground(UIStyle.TEXT_DARK);

        lblRekomendasiHarian = new JLabel("Tindak lanjut: -");
        lblRekomendasiHarian.setFont(UIStyle.FONT_SMALL);
        lblRekomendasiHarian.setForeground(UIStyle.TEXT_MUTED);

        dailyTextPanel.add(lblRingkasanHarian);
        dailyTextPanel.add(lblRekomendasiHarian);

        JButton btnKeInput = UIStyle.createPrimaryButton("+ Catat Sisa");
        btnKeInput.setPreferredSize(new Dimension(132, 32));
        btnKeInput.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pindahHalaman(1, "INPUT",
                        "Pencatatan Sisa Makanan",
                        "Formulir pencatatan harian sisa konsumsi makanan (satuan gram)");
            }
        });

        statusStrip.add(dailyTextPanel, BorderLayout.CENTER);
        statusStrip.add(btnKeInput, BorderLayout.EAST);

        dashPanel.add(statusStrip, BorderLayout.SOUTH);
        return dashPanel;
    }

    private JPanel buatKolomLedger(String labelAtas, JLabel lblNilaiUtama, JLabel lblSubNilai, boolean garisKanan) {
        JPanel col = new JPanel(new BorderLayout(2, 4));
        col.setBackground(UIStyle.CARD_WHITE);
        col.setBorder(BorderFactory.createCompoundBorder(
                garisKanan
                        ? BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(224, 219, 209))
                        : BorderFactory.createEmptyBorder(),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTitle = new JLabel(labelAtas);
        lblTitle.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(UIStyle.TEXT_MUTED);

        lblNilaiUtama.setFont(UIStyle.FONT_KPI_VALUE);
        lblNilaiUtama.setForeground(UIStyle.TEXT_DARK);

        lblSubNilai.setFont(UIStyle.FONT_SMALL);
        lblSubNilai.setForeground(UIStyle.TEXT_MUTED);

        col.add(lblTitle, BorderLayout.NORTH);
        col.add(lblNilaiUtama, BorderLayout.CENTER);
        col.add(lblSubNilai, BorderLayout.SOUTH);
        return col;
    }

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
            int baseTop = namaTop.length() > 16 ? 16 : 21;
            lblKpiMakananTertinggi.putClientProperty("baseFontSize", baseTop);
            lblKpiMakananTertinggi.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, baseTop));
            lblKpiMakananTertinggi.setText(namaTop);
            lblKpiMakananTertinggi.setToolTipText(namaTop);
            lblKpiSubMakananTertinggi.setText(String.format("%,.0f g (%d pencatatan)",
                    makananTertinggi.getTotalBeratSisa(), makananTertinggi.getJumlahPencatatan()));
        } else {
            lblKpiMakananTertinggi.putClientProperty("baseFontSize", 21);
            lblKpiMakananTertinggi.setFont(UIStyle.FONT_KPI_VALUE);
            lblKpiMakananTertinggi.setText("-");
            lblKpiSubMakananTertinggi.setText("Belum ada data");
        }

        Map<String, Double> persenPenyebab = analisisService.hitungPersentasePerPenyebab(semuaCatatan);
        double persenDom = persenPenyebab.containsKey(penyebabDominan) ? persenPenyebab.get(penyebabDominan) : 0.0;
        int baseDom = (penyebabDominan != null && penyebabDominan.length() > 16) ? 16 : 21;
        lblKpiPenyebabDominan.putClientProperty("baseFontSize", baseDom);
        lblKpiPenyebabDominan.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, baseDom));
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
                "Catatan Hari Ini (%s): %,.1f g dari %d entri  \u2014  Status: %s",
                hariIni.toString(), beratHariIni, catatanHariIni.size(), statusHariIni
        ));

        String rekomendasi = analisisService.berikanRekomendasiTindakan(
                penyebabDominan,
                makananTertinggi != null ? makananTertinggi.getNamaMakanan() : null
        );
        lblRekomendasiHarian.setText("Saran tindak lanjut: " + rekomendasi);

        if (lblSidebarNamaUser != null) {
            lblSidebarNamaUser.setText(penggunaAktif.getNama());
        }
        if (lblSidebarRoleUser != null) {
            lblSidebarRoleUser.setText(penggunaAktif.getUsername() + " \u00B7 " + penggunaAktif.getRole());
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
        if (panelMusik != null) {
            panelMusik.segarkanTampilanMusik();
        }
        if (panelAdmin != null) {
            panelAdmin.muatDataAdmin();
        }
    }

    private void perbaruiMiniPlayerSidebar() {
        if (lblMiniMusikJudul == null || btnMiniPutar == null) {
            return;
        }
        Lagu aktif = musikService.getLaguAktif();
        String judul = aktif != null ? aktif.getJudul() : "-";
        if (judul.length() > 20) {
            judul = judul.substring(0, 18) + "..";
        }
        String prefix = musikService.isSedangDiputar() ? "\u25B6 " : "Lagu: ";
        lblMiniMusikJudul.setText(prefix + judul);
        btnMiniPutar.setText(musikService.isSedangDiputar() ? "Jeda" : "Putar");
    }

    private void ubahUkuranFont(int delta) {
        int sebelumnya = UIStyle.getFontOffset();
        UIStyle.setFontOffset(sebelumnya + delta);
        terapkanPerubahanUkuranFont(sebelumnya);
    }

    private void resetUkuranFont() {
        int sebelumnya = UIStyle.getFontOffset();
        UIStyle.setFontOffset(0);
        terapkanPerubahanUkuranFont(sebelumnya);
    }

    private void terapkanPerubahanUkuranFont(int offsetSebelumnya) {
        if (lblSkalaFont != null) {
            lblSkalaFont.setText(UIStyle.getFontScalePercent() + "%");
        }
        sesuaikanUkuranKomponenSidebar();
        UIStyle.terapkanSkalaFontKeKomponen(getContentPane(), offsetSebelumnya);
        segarkanSeluruhHalaman();
    }

    private void sesuaikanUkuranKomponenSidebar() {
        int off = UIStyle.getFontOffset();
        if (sidebarPanel != null) {
            sidebarPanel.setPreferredSize(new Dimension(220 + Math.max(0, off * 9), 0));
        }
        if (daftarTombolMenu != null) {
            int btnH = Math.max(32, 35 + off * 2);
            for (int i = 0; i < daftarTombolMenu.length; i++) {
                if (daftarTombolMenu[i] != null) {
                    daftarTombolMenu[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, btnH));
                    daftarTombolMenu[i].setPreferredSize(new Dimension(192 + Math.max(0, off * 8), btnH));
                }
            }
        }
    }

    private void pasangShortcutUkuranFont(JComponent root) {
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, InputEvent.CTRL_DOWN_MASK), "fontPerbesar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, InputEvent.CTRL_DOWN_MASK), "fontPerbesar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, InputEvent.CTRL_DOWN_MASK), "fontPerkecil");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, InputEvent.CTRL_DOWN_MASK), "fontPerkecil");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, InputEvent.CTRL_DOWN_MASK), "fontReset");

        am.put("fontPerbesar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahUkuranFont(1);
            }
        });
        am.put("fontPerkecil", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahUkuranFont(-1);
            }
        });
        am.put("fontReset", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetUkuranFont();
            }
        });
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
            if (panelMusik != null) {
                panelMusik.hentikanTimer();
            }
            musikService.tutup();
            authService.logout();
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            this.dispose();
        }
    }
}
