package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AuthService;

/**
 * Jendela Login Modern 2-Kolom (Split Hero & Form) aplikasi PeduliPangan.
 */
@SuppressWarnings("serial")
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblPesanError;

    public LoginFrame() {
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setTitle("PeduliPangan - Login Sistem Evaluasi Pemborosan Makanan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 520);
        setMinimumSize(new Dimension(760, 490));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new GridLayout(1, 2, 0, 0));
        rootPanel.setBackground(UIStyle.CARD_WHITE);

        // 1. Panel Kiri: Hero Banner Gradasi Hijau Emerald
        JPanel heroPanel = buatHeroPanelKiri();
        rootPanel.add(heroPanel);

        // 2. Panel Kanan: Form Login Modern
        JPanel formPanel = buatFormPanelKanan();
        rootPanel.add(formPanel);

        setContentPane(rootPanel);
    }

    /**
     * Membuat panel branding di sisi kiri dengan gradasi hijau dan ilustrasi ikon daun vektor.
     */
    private JPanel buatHeroPanelKiri() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);

                int w = getWidth();
                int h = getHeight();

                // Gradasi latar belakang hijau tua ke hijau emerald
                GradientPaint gp = new GradientPaint(0, 0, UIStyle.SIDEBAR_DARK, w, h, UIStyle.PRIMARY_GREEN);
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Ornamen lingkaran dekoratif transparan
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-60, -60, 220, 220);
                g2.fillOval(w - 140, h - 140, 240, 240);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(w - 90, 40, 120, 120);

                g2.dispose();
            }
        };
        hero.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Ikon Emblem Daun & Piring Vektor
        JPanel iconBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);

                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 0, 56, 56, 16, 16);

                // Gambar bentuk daun kembar putih
                g2.setColor(Color.WHITE);
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(16, 38);
                leaf.quadTo(16, 16, 40, 16);
                leaf.quadTo(40, 38, 16, 38);
                g2.fill(leaf);

                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.drawLine(18, 36, 34, 22);

                g2.dispose();
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(56, 56));
        gbc.insets = new Insets(0, 0, 18, 0);
        hero.add(iconBadge, gbc);

        // Badge Sub-header
        gbc.gridy++;
        JLabel lblTag = new JLabel("SISTEM EVALUASI KANTIN KAMPUS");
        lblTag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTag.setForeground(new Color(165, 214, 167));
        gbc.insets = new Insets(0, 0, 6, 0);
        hero.add(lblTag, gbc);

        // Nama Aplikasi
        gbc.gridy++;
        JLabel lblBrand = new JLabel("PeduliPangan");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblBrand.setForeground(Color.WHITE);
        gbc.insets = new Insets(0, 0, 10, 0);
        hero.add(lblBrand, gbc);

        // Deskripsi singkat
        gbc.gridy++;
        JLabel lblDesc = new JLabel("<html><div style='line-height:1.45;'>"
                + "Bantu kurangi pemborosan makanan di kantin kampus melalui pencatatan harian, "
                + "analisis jenis & penyebab sisa konsumsi, serta evaluasi berbasis data."
                + "</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(220, 237, 222));
        gbc.insets = new Insets(0, 0, 24, 0);
        hero.add(lblDesc, gbc);

        // Daftar Keunggulan Fitur
        String[] poinFitur = {
            "  Pencatatan cepat sisa makanan (satuan gram)",
            "  Evaluasi kategori & penyebab sisa paling dominan",
            "  Algoritma Searching, Sorting & Matriks Periode 2D",
            "  Laporan Harian, Mingguan & Bulanan (Cetak/CSV)"
        };

        for (int i = 0; i < poinFitur.length; i++) {
            gbc.gridy++;
            JLabel lblPoin = new JLabel("\u2713" + poinFitur[i]);
            lblPoin.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblPoin.setForeground(Color.WHITE);
            gbc.insets = new Insets(0, 0, 8, 0);
            hero.add(lblPoin, gbc);
        }

        return hero;
    }

    /**
     * Membuat panel form login di sisi kanan dengan tombol isi cepat akun demo.
     */
    private JPanel buatFormPanelKanan() {
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(UIStyle.CARD_WHITE);
        formContainer.setBorder(BorderFactory.createEmptyBorder(32, 42, 32, 42));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Judul Form
        JLabel lblWelcome = new JLabel("Selamat Datang");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblWelcome.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 4, 0);
        formContainer.add(lblWelcome, gbc);

        gbc.gridy++;
        JLabel lblSub = new JLabel("Silakan masuk menggunakan akun petugas atau pengelola kantin");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        gbc.insets = new Insets(0, 0, 22, 0);
        formContainer.add(lblSub, gbc);

        // Input Username
        gbc.gridy++;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(lblUser, gbc);

        gbc.gridy++;
        txtUsername = new JTextField("admin");
        UIStyle.styleTextField(txtUsername);
        txtUsername.setPreferredSize(new Dimension(0, 38));
        gbc.insets = new Insets(0, 0, 14, 0);
        formContainer.add(txtUsername, gbc);

        // Input Password
        gbc.gridy++;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_BOLD);
        lblPass.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(lblPass, gbc);

        gbc.gridy++;
        txtPassword = new JPasswordField("admin123");
        UIStyle.styleTextField(txtPassword);
        txtPassword.setPreferredSize(new Dimension(0, 38));
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(txtPassword, gbc);

        // Pesan Error
        gbc.gridy++;
        lblPesanError = new JLabel(" ", SwingConstants.LEFT);
        lblPesanError.setFont(UIStyle.FONT_SMALL_BOLD);
        lblPesanError.setForeground(UIStyle.DANGER_RED);
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(lblPesanError, gbc);

        // Tombol Login Utama
        gbc.gridy++;
        JButton btnLogin = UIStyle.createPrimaryButton("MASUK KE SISTEM");
        btnLogin.setPreferredSize(new Dimension(0, 42));
        gbc.insets = new Insets(0, 0, 18, 0);
        formContainer.add(btnLogin, gbc);

        // Panel Tombol Pintas Akun Demo (1-Klik)
        gbc.gridy++;
        JPanel demoBox = new UIStyle.RoundedCardPanel(12, UIStyle.LIGHT_GREEN_BG, UIStyle.SOFT_GREEN_BORDER, null);
        demoBox.setLayout(new BorderLayout(0, 6));
        demoBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel lblDemoTitle = new JLabel("Pilih Akun Demo Cepat (Klik untuk Mengisi):", SwingConstants.CENTER);
        lblDemoTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblDemoTitle.setForeground(UIStyle.SIDEBAR_BG);
        demoBox.add(lblDemoTitle, BorderLayout.NORTH);

        JPanel demoBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        demoBtnRow.setOpaque(false);

        JButton btnIsiAdmin = UIStyle.createSecondaryButton("Pengelola (admin)");
        btnIsiAdmin.setFont(UIStyle.FONT_SMALL_BOLD);
        btnIsiAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("admin");
                txtPassword.setText("admin123");
                lblPesanError.setText(" ");
            }
        });

        JButton btnIsiPetugas = UIStyle.createSecondaryButton("Petugas (petugas)");
        btnIsiPetugas.setFont(UIStyle.FONT_SMALL_BOLD);
        btnIsiPetugas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("petugas");
                txtPassword.setText("petugas123");
                lblPesanError.setText(" ");
            }
        });

        demoBtnRow.add(btnIsiAdmin);
        demoBtnRow.add(btnIsiPetugas);
        demoBox.add(demoBtnRow, BorderLayout.CENTER);

        gbc.insets = new Insets(0, 0, 0, 0);
        formContainer.add(demoBox, gbc);

        // Event Handler Login
        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogin();
            }
        };
        btnLogin.addActionListener(loginAction);
        txtUsername.addActionListener(loginAction);
        txtPassword.addActionListener(loginAction);

        return formContainer;
    }

    /**
     * Memvalidasi input username dan password serta membuka DashboardFrame jika berhasil.
     */
    private void prosesLogin() {
        String username = txtUsername.getText() != null ? txtUsername.getText().trim() : "";
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblPesanError.setText("Username dan password wajib diisi!");
            return;
        }

        Pengguna pengguna = authService.login(username, password);
        if (pengguna != null) {
            lblPesanError.setText(" ");
            DashboardFrame dashboard = new DashboardFrame(pengguna);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            lblPesanError.setText("Username atau password tidak sesuai!");
            JOptionPane.showMessageDialog(
                    this,
                    "Kredensial tidak valid. Silakan periksa kembali username dan password Anda.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
