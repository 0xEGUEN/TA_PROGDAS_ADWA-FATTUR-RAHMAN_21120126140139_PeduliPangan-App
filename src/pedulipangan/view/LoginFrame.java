package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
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
import javax.swing.JCheckBox;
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
 * Jendela Login aplikasi PeduliPangan dengan tata letak dua kolom yang bersih dan minimalis.
 */
@SuppressWarnings("serial")
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblPesanError;
    private char defaultEchoChar;

    public LoginFrame() {
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setTitle("PeduliPangan — Masuk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 480);
        setMinimumSize(new Dimension(740, 460));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UIStyle.CARD_WHITE);

        JPanel heroPanel = buatPanelBrandKiri();
        heroPanel.setPreferredSize(new Dimension(310, 0));
        rootPanel.add(heroPanel, BorderLayout.WEST);

        JPanel formPanel = buatFormPanelKanan();
        rootPanel.add(formPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    /**
     * Panel identitas aplikasi di sisi kiri dengan latar slate gelap matte tanpa ornamen berlebihan.
     */
    private JPanel buatPanelBrandKiri() {
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(UIStyle.SIDEBAR_DARK);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(36, 32, 32, 32));

        // Bagian Atas: Logo & Nama Aplikasi
        JPanel topBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBox.setOpaque(false);

        JPanel iconMark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                UIStyle.enableQualityRendering(g2);

                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.fillRoundRect(0, 0, 32, 32, 8, 8);

                g2.setColor(Color.WHITE);
                Path2D leaf = new Path2D.Double();
                leaf.moveTo(9, 23);
                leaf.quadTo(9, 9, 23, 9);
                leaf.quadTo(23, 23, 9, 23);
                g2.fill(leaf);

                g2.dispose();
            }
        };
        iconMark.setOpaque(false);
        iconMark.setPreferredSize(new Dimension(32, 32));

        JLabel lblAppName = new JLabel("PeduliPangan");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAppName.setForeground(Color.WHITE);

        topBox.add(iconMark);
        topBox.add(lblAppName);
        brandPanel.add(topBox, BorderLayout.NORTH);

        // Bagian Tengah: Headline & Deskripsi Singkat
        JPanel centerBox = new JPanel(new GridBagLayout());
        centerBox.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblHeadline = new JLabel("<html><div style='line-height:1.25;'>Evaluasi Sisa<br>Konsumsi Kantin</div></html>");
        lblHeadline.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeadline.setForeground(Color.WHITE);
        gbc.insets = new Insets(0, 0, 12, 0);
        centerBox.add(lblHeadline, gbc);

        gbc.gridy++;
        JLabel lblDesc = new JLabel("<html><div style='line-height:1.5;'>"
                + "Sistem pencatatan harian dan analisis pemborosan makanan berdasarkan "
                + "kategori serta penyebab sisa konsumsi."
                + "</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(148, 163, 184));
        gbc.insets = new Insets(0, 0, 0, 0);
        centerBox.add(lblDesc, gbc);

        brandPanel.add(centerBox, BorderLayout.CENTER);

        // Bagian Bawah: Catatan Kaki Ringkas
        JLabel lblFooter = new JLabel("Database Lokal SQLite  \u00B7  Satuan Gram (g)");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(100, 116, 139));
        brandPanel.add(lblFooter, BorderLayout.SOUTH);

        return brandPanel;
    }

    /**
     * Panel form login di sisi kanan dengan tata letak bersih dan proporsional.
     */
    private JPanel buatFormPanelKanan() {
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(UIStyle.CARD_WHITE);
        formContainer.setBorder(BorderFactory.createEmptyBorder(36, 56, 36, 56));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblWelcome = new JLabel("Masuk ke Akun");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblWelcome.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 4, 0);
        formContainer.add(lblWelcome, gbc);

        gbc.gridy++;
        JLabel lblSub = new JLabel("Masukkan kredensial pengelola atau petugas operasional");
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        gbc.insets = new Insets(0, 0, 24, 0);
        formContainer.add(lblSub, gbc);

        // Input Username
        gbc.gridy++;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_SMALL_BOLD);
        lblUser.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(lblUser, gbc);

        gbc.gridy++;
        txtUsername = new JTextField("admin");
        UIStyle.styleTextField(txtUsername);
        txtUsername.setPreferredSize(new Dimension(0, 36));
        gbc.insets = new Insets(0, 0, 14, 0);
        formContainer.add(txtUsername, gbc);

        // Input Password
        gbc.gridy++;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_SMALL_BOLD);
        lblPass.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(lblPass, gbc);

        gbc.gridy++;
        txtPassword = new JPasswordField("admin123");
        UIStyle.styleTextField(txtPassword);
        txtPassword.setPreferredSize(new Dimension(0, 36));
        defaultEchoChar = txtPassword.getEchoChar();
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(txtPassword, gbc);

        // Opsi Lihat Password & Pesan Error
        gbc.gridy++;
        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        final JCheckBox chkShowPass = new JCheckBox("Tampilkan password");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(UIStyle.FONT_SMALL);
        chkShowPass.setForeground(UIStyle.TEXT_MUTED);
        chkShowPass.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEchoChar);
            }
        });
        optRow.add(chkShowPass, BorderLayout.WEST);
        gbc.insets = new Insets(0, 0, 6, 0);
        formContainer.add(optRow, gbc);

        gbc.gridy++;
        lblPesanError = new JLabel(" ", SwingConstants.LEFT);
        lblPesanError.setFont(UIStyle.FONT_SMALL_BOLD);
        lblPesanError.setForeground(UIStyle.DANGER_RED);
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(lblPesanError, gbc);

        // Tombol Masuk
        gbc.gridy++;
        JButton btnLogin = UIStyle.createPrimaryButton("Masuk");
        btnLogin.setPreferredSize(new Dimension(0, 38));
        gbc.insets = new Insets(0, 0, 22, 0);
        formContainer.add(btnLogin, gbc);

        // Baris Isi Cepat Akun Bawaan yang Tenang
        gbc.gridy++;
        JPanel quickRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickRow.setOpaque(false);
        quickRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));

        JLabel lblQuick = new JLabel("Akun bawaan:");
        lblQuick.setFont(UIStyle.FONT_SMALL);
        lblQuick.setForeground(UIStyle.TEXT_MUTED);
        quickRow.add(lblQuick);

        JButton btnIsiAdmin = UIStyle.createSecondaryButton("Pengelola (admin)");
        btnIsiAdmin.setFont(UIStyle.FONT_SMALL);
        btnIsiAdmin.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        btnIsiAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("admin");
                txtPassword.setText("admin123");
                lblPesanError.setText(" ");
            }
        });

        JButton btnIsiPetugas = UIStyle.createSecondaryButton("Petugas (petugas)");
        btnIsiPetugas.setFont(UIStyle.FONT_SMALL);
        btnIsiPetugas.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        btnIsiPetugas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("petugas");
                txtPassword.setText("petugas123");
                lblPesanError.setText(" ");
            }
        });

        quickRow.add(btnIsiAdmin);
        quickRow.add(btnIsiPetugas);

        gbc.insets = new Insets(0, 0, 0, 0);
        formContainer.add(quickRow, gbc);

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

    private void prosesLogin() {
        String username = txtUsername.getText() != null ? txtUsername.getText().trim() : "";
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblPesanError.setText("Username dan password wajib diisi.");
            return;
        }

        Pengguna pengguna = authService.login(username, password);
        if (pengguna != null) {
            lblPesanError.setText(" ");
            DashboardFrame dashboard = new DashboardFrame(pengguna);
            dashboard.setVisible(true);
            this.dispose();
        } else {
            lblPesanError.setText("Username atau password tidak sesuai.");
            JOptionPane.showMessageDialog(
                    this,
                    "Kredensial tidak valid. Periksa kembali username dan password Anda.",
                    "Gagal Masuk",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
