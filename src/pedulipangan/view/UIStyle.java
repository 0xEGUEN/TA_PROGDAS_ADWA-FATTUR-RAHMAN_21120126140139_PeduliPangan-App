package pedulipangan.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Kumpulan konstanta warna, tipografi, komponen pembantu, dan panel grafik visual
 * untuk menjaga konsistensi desain modern-minimalis bertema hijau-putih.
 */
@SuppressWarnings("serial")
public class UIStyle {

    // Palet Warna Utama (Hijau, Putih, dan Netral)
    public static final Color SIDEBAR_BG = new Color(27, 94, 32);       // #1B5E20 Hijau Hutan Tua
    public static final Color PRIMARY_GREEN = new Color(46, 125, 50);   // #2E7D32 Hijau Utama
    public static final Color ACCENT_GREEN = new Color(67, 160, 71);    // #43A047 Hijau Aksen
    public static final Color LIGHT_GREEN_BG = new Color(232, 245, 233);// #E8F5E9 Hijau Sangat Muda
    public static final Color ColorBG_NEUTRAL = new Color(244, 246, 248); // #F4F6F8 Abu-abu Terang
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color TEXT_DARK = new Color(33, 37, 41);
    public static final Color TEXT_MUTED = new Color(108, 117, 125);
    public static final Color BORDER_LIGHT = new Color(222, 226, 230);
    public static final Color DANGER_RED = new Color(198, 40, 40);
    public static final Color WARNING_AMBER = new Color(239, 108, 0);

    // Tipografi
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_KPI_VALUE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    /**
     * Membuat panel kartu putih dengan border rapi dan padding internal.
     */
    public static JPanel createCardPanel(int padTop, int padLeft, int padBottom, int padRight) {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_WHITE);
        Border outer = BorderFactory.createLineBorder(BORDER_LIGHT, 1);
        Border inner = BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight);
        panel.setBorder(BorderFactory.createCompoundBorder(outer, inner));
        return panel;
    }

    /**
     * Membuat tombol aksi utama berwarna hijau.
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(PRIMARY_GREEN);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    /**
     * Membuat tombol aksi sekunder (putih/netral dengan border).
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(new Color(233, 236, 239));
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    /**
     * Membuat tombol aksi hapus berwarna merah.
     */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(DANGER_RED);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    /**
     * Menata input JTextField agar konsisten dan nyaman dibaca.
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 189, 189), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    /**
     * Menata JTable agar memiliki header hijau, tinggi baris nyaman, dan zebra striping.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(new Color(238, 238, 238));
        table.setSelectionBackground(LIGHT_GREEN_BG);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY_GREEN);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 251, 249));
                    c.setForeground(TEXT_DARK);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        });
    }

    /**
     * Komponen Panel Grafik Batang Horizontal (Custom Swing Graphics2D)
     * untuk memvisualisasikan distribusi berat dan persentase pemborosan makanan.
     */
    public static class GrafikBarPanel extends JPanel {

        private String judulGrafik;
        private Map<String, Double> dataNilai = new LinkedHashMap<>();
        private double totalNilai = 0.0;
        private Color warnaBatang;

        public GrafikBarPanel(String judulGrafik, Color warnaBatang) {
            this.judulGrafik = judulGrafik;
            this.warnaBatang = warnaBatang;
            setBackground(CARD_WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));
            setPreferredSize(new Dimension(360, 230));
        }

        public void setData(Map<String, Double> dataBaru, double total) {
            this.dataNilai = (dataBaru != null) ? new LinkedHashMap<>(dataBaru) : new LinkedHashMap<String, Double>();
            this.totalNilai = total;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int padX = 16;
            int y = 26;

            // Gambar Judul Grafik
            g2.setFont(FONT_SUBTITLE);
            g2.setColor(TEXT_DARK);
            g2.drawString(judulGrafik, padX, y);
            y += 12;

            g2.setColor(BORDER_LIGHT);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(padX, y, width - padX, y);
            y += 18;

            if (dataNilai == null || dataNilai.isEmpty() || totalNilai <= 0) {
                g2.setFont(FONT_BODY);
                g2.setColor(TEXT_MUTED);
                g2.drawString("Belum ada data pemborosan untuk ditampilkan.", padX, height / 2);
                g2.dispose();
                return;
            }

            // Cari nilai maksimum untuk skala panjang batang
            double nilaiMaks = 1.0;
            for (Double val : dataNilai.values()) {
                if (val != null && val > nilaiMaks) {
                    nilaiMaks = val;
                }
            }

            int labelWidth = 145;
            int valueTextWidth = 115;
            int barMaxWidth = Math.max(50, width - (padX * 2) - labelWidth - valueTextWidth);
            int rowHeight = Math.min(28, Math.max(20, (height - y - 10) / Math.max(1, dataNilai.size())));
            int barHeight = Math.max(12, rowHeight - 10);

            g2.setFont(FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();

            for (Map.Entry<String, Double> entry : dataNilai.entrySet()) {
                String label = entry.getKey();
                if (label.length() > 20) {
                    label = label.substring(0, 18) + "..";
                }
                double nilai = entry.getValue() != null ? entry.getValue() : 0.0;
                double persen = (totalNilai > 0) ? (nilai / totalNilai) * 100.0 : 0.0;

                // Label kiri
                g2.setColor(TEXT_DARK);
                int textY = y + (barHeight + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(label, padX, textY);

                // Background track bar
                int barX = padX + labelWidth;
                g2.setColor(new Color(235, 240, 236));
                g2.fillRoundRect(barX, y, barMaxWidth, barHeight, 6, 6);

                // Isi bar sesuai proporsi
                int fillWidth = (int) Math.round((nilai / nilaiMaks) * barMaxWidth);
                if (nilai > 0 && fillWidth < 4) {
                    fillWidth = 4;
                }
                g2.setColor(warnaBatang);
                if (fillWidth > 0) {
                    g2.fillRoundRect(barX, y, fillWidth, barHeight, 6, 6);
                }

                // Teks nilai gram & persentase di kanan
                String infoNilai = String.format("%,.0f g (%.1f%%)", nilai, persen);
                g2.setColor(TEXT_MUTED);
                g2.drawString(infoNilai, barX + barMaxWidth + 8, textY);

                y += rowHeight;
            }

            g2.dispose();
        }
    }
}
