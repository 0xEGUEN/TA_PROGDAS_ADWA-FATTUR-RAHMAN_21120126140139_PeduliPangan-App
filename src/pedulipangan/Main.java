package pedulipangan;

import java.util.ArrayList;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.model.Pengguna;
import pedulipangan.service.AuthService;
import pedulipangan.view.DashboardFrame;
import pedulipangan.view.LoginFrame;

/**
 * Class utama (Entry Point) aplikasi desktop PeduliPangan:
 * "Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi."
 */
public class Main {

    public static void main(final String[] args) {
        // 1. Aktifkan kualitas rendering font anti-aliasing terbaik di Windows/Desktop
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // 2. Inisialisasi Database SQLite dan Seeding Data Awal
        DatabaseConnection.initializeDatabase();

        // 3. Gunakan System Look and Feel agar kontrol native (FileChooser, ComboBox, Scrollbar) tampak modern
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // Cek argumen mode pengembangan (Live Reload saat update fitur / UI)
        boolean devDashboard = false;
        boolean devLogin = false;
        boolean isReload = false;
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                if ("--dev".equalsIgnoreCase(args[i])) {
                    devDashboard = true;
                } else if ("--dev-reload".equalsIgnoreCase(args[i])) {
                    devDashboard = true;
                    isReload = true;
                } else if ("--dev-login".equalsIgnoreCase(args[i])) {
                    devLogin = true;
                    isReload = true;
                }
            }
        }

        final boolean bukaDashboardLangsung = devDashboard && !devLogin;
        final boolean tanpaCuriFokus = isReload;

        // 4. Jalankan Jendela Aplikasi pada Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (bukaDashboardLangsung) {
                    AuthService authService = new AuthService();
                    ArrayList<Pengguna> daftarUser = authService.ambilSemuaPengguna();
                    Pengguna devUser = null;
                    for (int i = 0; i < daftarUser.size(); i++) {
                        if (daftarUser.get(i).isPengelola()) {
                            devUser = daftarUser.get(i);
                            break;
                        }
                    }
                    if (devUser == null && !daftarUser.isEmpty()) {
                        devUser = daftarUser.get(0);
                    }
                    if (devUser == null) {
                        devUser = new Pengguna(1, "admin", "", "Pengelola Kantin", "PENGELOLA");
                    }
                    AuthService.setPenggunaAktif(devUser);

                    DashboardFrame dashboard = new DashboardFrame(devUser, true);
                    if (tanpaCuriFokus) {
                        dashboard.setAutoRequestFocus(false);
                    }
                    dashboard.setVisible(true);
                } else {
                    LoginFrame loginFrame = new LoginFrame();
                    if (tanpaCuriFokus) {
                        loginFrame.setAutoRequestFocus(false);
                    }
                    loginFrame.setVisible(true);
                }
            }
        });
    }
}
