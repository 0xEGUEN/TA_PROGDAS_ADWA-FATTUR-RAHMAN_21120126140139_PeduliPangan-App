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

        // 4. Jalankan Jendela Login pada Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}
