package pedulipangan;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import pedulipangan.database.DatabaseConnection;
import pedulipangan.view.LoginFrame;

/**
 * Class utama (Entry Point) aplikasi desktop PeduliPangan:
 * "Rancang Bangun Sistem Evaluasi Pemborosan Makanan Berdasarkan Jenis dan Penyebab Sisa Konsumsi."
 */
public class Main {

    public static void main(String[] args) {
        // 1. Inisialisasi Database SQLite dan Seeding Data Awal
        DatabaseConnection.initializeDatabase();

        // 2. Konfigurasi Look and Feel agar tampilan Swing rapi di seluruh sistem operasi
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // 3. Jalankan Jendela Login pada Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}
