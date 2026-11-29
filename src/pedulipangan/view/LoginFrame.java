package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
 * Jendela Login utama aplikasi PeduliPangan untuk Petugas dan Pengelola Kantin.
 */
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
        setSize(520, 470);
        setMinimumSize(new Dimension(480, 440));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(UIStyle.ColorBG_NEUTRAL);

        // Kartu Login Tengah
        JPanel cardPanel = UIStyle.createCardPanel(28, 36, 28, 36);
        cardPanel.setLayout(new GridBagLayout());
        cardPanel.setPreferredSize(new Dimension(410, 370));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Badge Header Hijau
        JLabel lblBadge = new JLabel("PEDULIPANGAN KANTIN KAMPUS", SwingConstants.CENTER);
        lblBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBadge.setOpaque(true);
        lblBadge.setBackground(UIStyle.LIGHT_GREEN_BG);
        lblBadge.setForeground(UIStyle.PRIMARY_GREEN);
        lblBadge.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(lblBadge, gbc);

        // Judul Aplikasi
        gbc.gridy++;
        JLabel lblTitle = new JLabel("Masuk ke Sistem", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitle.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 4, 0);
        cardPanel.add(lblTitle, gbc);

        // Subjudul
        gbc.gridy++;
        JLabel lblSub = new JLabel("Evaluasi Pemborosan & Sisa Konsumsi Makanan", SwingConstants.CENTER);
        lblSub.setFont(UIStyle.FONT_SMALL);
        lblSub.setForeground(UIStyle.TEXT_MUTED);
        gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(lblSub, gbc);

        // Label Username
        gbc.gridy++;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(lblUser, gbc);

        // Input Username
        gbc.gridy++;
        txtUsername = new JTextField("admin");
        UIStyle.styleTextField(txtUsername);
        gbc.insets = new Insets(0, 0, 14, 0);
        cardPanel.add(txtUsername, gbc);

        // Label Password
        gbc.gridy++;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIStyle.FONT_BOLD);
        lblPass.setForeground(UIStyle.TEXT_DARK);
        gbc.insets = new Insets(0, 0, 5, 0);
        cardPanel.add(lblPass, gbc);

        // Input Password
        gbc.gridy++;
        txtPassword = new JPasswordField("admin123");
        UIStyle.styleTextField(txtPassword);
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(txtPassword, gbc);

        // Label Error Validasi
        gbc.gridy++;
        lblPesanError = new JLabel(" ", SwingConstants.CENTER);
        lblPesanError.setFont(UIStyle.FONT_SMALL);
        lblPesanError.setForeground(UIStyle.DANGER_RED);
        gbc.insets = new Insets(0, 0, 10, 0);
        cardPanel.add(lblPesanError, gbc);

        // Tombol Login
        gbc.gridy++;
        JButton btnLogin = UIStyle.createPrimaryButton("MASUK KE APLIKASI");
        btnLogin.setPreferredSize(new Dimension(0, 40));
        gbc.insets = new Insets(0, 0, 14, 0);
        cardPanel.add(btnLogin, gbc);

        // Informasi Akun Demo
        gbc.gridy++;
        JLabel lblHint = new JLabel("<html><center>Akun Pengelola: <b>admin / admin123</b><br/>"
                + "Akun Petugas: <b>petugas / petugas123</b></center></html>", SwingConstants.CENTER);
        lblHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblHint.setForeground(UIStyle.TEXT_MUTED);
        gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(lblHint, gbc);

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

        rootPanel.add(cardPanel);
        setContentPane(rootPanel);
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
