package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
 * Jendela Login aplikasi PeduliPangan bergaya dialog desktop terpusat di atas kanvas batu hangat.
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
        setSize(620, 470);
        setMinimumSize(new Dimension(560, 440));
        setLocationRelativeTo(null);

        JPanel backdrop = new JPanel(new GridBagLayout());
        backdrop.setBackground(UIStyle.ColorBG_NEUTRAL);

        JPanel loginSheet = buatLembarLogin();
        backdrop.add(loginSheet);

        setContentPane(backdrop);
    }

    private JPanel buatLembarLogin() {
        JPanel sheet = new JPanel(new BorderLayout());
        sheet.setBackground(UIStyle.CARD_WHITE);
        sheet.setPreferredSize(new Dimension(390, 380));
        sheet.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1));

        // 1. Header Strip Linen
        JPanel headerStrip = new JPanel(new GridLayout(2, 1, 0, 2));
        headerStrip.setBackground(UIStyle.TABLE_HEADER_BG);
        headerStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblAppTitle = new JLabel("PeduliPangan");
        lblAppTitle.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 17));
        lblAppTitle.setForeground(UIStyle.TEXT_DARK);

        JLabel lblAppSub = new JLabel("Sistem Evaluasi Sisa Konsumsi Kantin");
        lblAppSub.setFont(UIStyle.FONT_SMALL);
        lblAppSub.setForeground(UIStyle.TEXT_MUTED);

        headerStrip.add(lblAppTitle);
        headerStrip.add(lblAppSub);
        sheet.add(headerStrip, BorderLayout.NORTH);

        // 2. Form Body
        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setBackground(UIStyle.CARD_WHITE);
        formBody.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(lblUser, gbc);

        gbc.gridy++;
        txtUsername = new JTextField("admin");
        UIStyle.styleTextField(txtUsername);
        txtUsername.setPreferredSize(new Dimension(0, 32));
        gbc.insets = new Insets(0, 0, 12, 0);
        formBody.add(txtUsername, gbc);

        gbc.gridy++;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_BOLD);
        lblPass.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 5, 0);
        formBody.add(lblPass, gbc);

        gbc.gridy++;
        txtPassword = new JPasswordField("admin123");
        UIStyle.styleTextField(txtPassword);
        txtPassword.setPreferredSize(new Dimension(0, 32));
        defaultEchoChar = txtPassword.getEchoChar();
        gbc.insets = new Insets(0, 0, 6, 0);
        formBody.add(txtPassword, gbc);

        gbc.gridy++;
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
        gbc.insets = new Insets(0, 0, 6, 0);
        formBody.add(chkShowPass, gbc);

        gbc.gridy++;
        lblPesanError = new JLabel(" ", SwingConstants.LEFT);
        lblPesanError.setFont(UIStyle.FONT_SMALL_BOLD);
        lblPesanError.setForeground(UIStyle.DANGER_RED);
        gbc.insets = new Insets(0, 0, 8, 0);
        formBody.add(lblPesanError, gbc);

        gbc.gridy++;
        JButton btnLogin = UIStyle.createPrimaryButton("Masuk");
        btnLogin.setPreferredSize(new Dimension(0, 34));
        gbc.insets = new Insets(0, 0, 0, 0);
        formBody.add(btnLogin, gbc);

        sheet.add(formBody, BorderLayout.CENTER);

        // 3. Footer Strip Akun Bawaan
        JPanel footerStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        footerStrip.setBackground(UIStyle.TABLE_HEADER_BG);
        footerStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel lblQuick = new JLabel("Isi akun:");
        lblQuick.setFont(UIStyle.FONT_SMALL);
        lblQuick.setForeground(UIStyle.TEXT_MUTED);
        footerStrip.add(lblQuick);

        JButton btnIsiAdmin = UIStyle.createSecondaryButton("admin");
        btnIsiAdmin.setFont(UIStyle.FONT_SMALL);
        btnIsiAdmin.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        btnIsiAdmin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("admin");
                txtPassword.setText("admin123");
                lblPesanError.setText(" ");
            }
        });

        JButton btnIsiPetugas = UIStyle.createSecondaryButton("petugas");
        btnIsiPetugas.setFont(UIStyle.FONT_SMALL);
        btnIsiPetugas.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        btnIsiPetugas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtUsername.setText("petugas");
                txtPassword.setText("petugas123");
                lblPesanError.setText(" ");
            }
        });

        footerStrip.add(btnIsiAdmin);
        footerStrip.add(btnIsiPetugas);

        JButton btnFontMin = UIStyle.createSecondaryButton("A-");
        btnFontMin.setFont(UIStyle.FONT_SMALL_BOLD);
        btnFontMin.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        btnFontMin.setToolTipText("Perkecil ukuran tulisan");
        btnFontMin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int prev = UIStyle.getFontOffset();
                UIStyle.setFontOffset(prev - 1);
                UIStyle.terapkanSkalaFontKeKomponen(getContentPane(), prev);
            }
        });

        JButton btnFontPlus = UIStyle.createSecondaryButton("A+");
        btnFontPlus.setFont(UIStyle.FONT_SMALL_BOLD);
        btnFontPlus.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        btnFontPlus.setToolTipText("Perbesar ukuran tulisan");
        btnFontPlus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int prev = UIStyle.getFontOffset();
                UIStyle.setFontOffset(prev + 1);
                UIStyle.terapkanSkalaFontKeKomponen(getContentPane(), prev);
            }
        });

        footerStrip.add(new JLabel("   Teks:"));
        footerStrip.add(btnFontMin);
        footerStrip.add(btnFontPlus);
        sheet.add(footerStrip, BorderLayout.SOUTH);

        ActionListener loginAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogin();
            }
        };
        btnLogin.addActionListener(loginAction);
        txtUsername.addActionListener(loginAction);
        txtPassword.addActionListener(loginAction);

        return sheet;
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
