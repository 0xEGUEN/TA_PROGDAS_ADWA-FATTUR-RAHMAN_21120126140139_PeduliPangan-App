package pedulipangan.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Sistem Desain (Design System) & Komponen Kustom Java Swing Graphics2D
 * untuk aplikasi PeduliPangan dengan gaya Modern, Minimalis, dan Profesional.
 */
@SuppressWarnings("serial")
public class UIStyle {

    // Palet Warna Modern Emerald & Slate
    public static final Color SIDEBAR_DARK = new Color(18, 60, 23);     // #123C17 Hijau Hutan Gelap
    public static final Color SIDEBAR_BG = new Color(27, 94, 32);       // #1B5E20 Hijau Hutan Utama
    public static final Color PRIMARY_GREEN = new Color(46, 125, 50);   // #2E7D32 Hijau Emerald
    public static final Color PRIMARY_HOVER = new Color(56, 142, 60);   // #388E3C Hijau Hover
    public static final Color ACCENT_GREEN = new Color(67, 160, 71);    // #43A047 Hijau Aksen Cerah
    public static final Color LIGHT_GREEN_BG = new Color(232, 245, 233);// #E8F5E9 Hijau Pastel Lembut
    public static final Color SOFT_GREEN_BORDER = new Color(165, 214, 167); // #A5D6A7
    public static final Color ColorBG_NEUTRAL = new Color(241, 245, 249);   // #F1F5F9 Slate Sangat Terang
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color TEXT_DARK = new Color(15, 23, 42);        // #0F172A Slate Tua
    public static final Color TEXT_MUTED = new Color(100, 116, 139);    // #64748B Slate Abu
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);  // #E2E8F0 Border Halus
    public static final Color INPUT_BORDER = new Color(203, 213, 225);  // #CBD5E1
    public static final Color DANGER_RED = new Color(198, 40, 40);      // #C62828
    public static final Color DANGER_HOVER = new Color(211, 47, 47);    // #D32F2F
    public static final Color WARNING_AMBER = new Color(217, 119, 6);   // #D97706
    public static final Color INFO_TEAL = new Color(13, 148, 136);      // #0D9488

    // Tipografi Modern (Segoe UI dengan fallback SansSerif)
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    /**
     * Mengaktifkan rendering anti-aliasing berkualitas tinggi pada konteks Graphics2D.
     */
    public static void enableQualityRendering(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Membuat panel kartu putih dengan sudut membulat (Rounded Card), bayangan halus, dan padding internal.
     */
    public static JPanel createCardPanel(int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(16, CARD_WHITE, BORDER_LIGHT, null);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight));
        return panel;
    }

    /**
     * Membuat panel kartu dengan pita aksen warna di bagian atas (khusus Kartu Statistik KPI).
     */
    public static JPanel createAccentCardPanel(Color accentColor, int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(16, CARD_WHITE, BORDER_LIGHT, accentColor);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop + 4, padLeft, padBottom, padRight));
        return panel;
    }

    /**
     * Panel Kartu Kustom dengan sudut membulat (Rounded Corners) dan garis aksen opsional.
     */
    public static class RoundedCardPanel extends JPanel {

        private final int radius;
        private final Color fillColor;
        private final Color borderColor;
        private final Color topAccentColor;

        public RoundedCardPanel(int radius, Color fillColor, Color borderColor, Color topAccentColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            this.topAccentColor = topAccentColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableQualityRendering(g2);

            int w = getWidth();
            int h = getHeight();

            // Bayangan bawah sangat halus
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fillRoundRect(1, 2, w - 2, h - 2, radius, radius);

            // Latar kartu utama
            g2.setColor(getBackground() != null && !CARD_WHITE.equals(getBackground()) && isBackgroundSet()
                    ? getBackground() : fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - 2, radius, radius);

            // Pita aksen atas jika ada (untuk KPI Card)
            if (topAccentColor != null) {
                g2.setColor(topAccentColor);
                g2.fillRoundRect(0, 0, w - 1, 8, radius, radius);
                g2.fillRect(0, 4, w - 1, 4);
            }

            // Garis tepi halus
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 2, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol Kustom Modern dengan sudut membulat dan efek transisi Hover / Press.
     */
    public static class ModernButton extends JButton {

        private final Color baseBg;
        private final Color hoverBg;
        private final Color pressBg;
        private final Color borderCol;
        private final int radius;
        private boolean hovered = false;
        private boolean pressed = false;

        public ModernButton(String text, Color baseBg, Color hoverBg, Color pressBg, Color textCol, Color borderCol, int radius) {
            super(text);
            this.baseBg = baseBg;
            this.hoverBg = hoverBg;
            this.pressBg = pressBg;
            this.borderCol = borderCol;
            this.radius = radius;

            setFont(FONT_BOLD);
            setForeground(textCol);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 18, 8, 18));
            setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableQualityRendering(g2);

            int w = getWidth();
            int h = getHeight();

            Color activeColor = baseBg;
            if (!isEnabled()) {
                activeColor = new Color(203, 213, 225);
            } else if (pressed) {
                activeColor = pressBg;
            } else if (hovered) {
                activeColor = hoverBg;
            }

            g2.setColor(activeColor);
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            if (borderCol != null) {
                g2.setColor(borderCol);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Membuat tombol aksi utama berwarna hijau emerald modern.
     */
    public static JButton createPrimaryButton(String text) {
        return new ModernButton(
                text,
                PRIMARY_GREEN,
                PRIMARY_HOVER,
                SIDEBAR_BG,
                Color.WHITE,
                null,
                10
        );
    }

    /**
     * Membuat tombol aksi sekunder (putih/netral dengan border halus dan hover).
     */
    public static JButton createSecondaryButton(String text) {
        return new ModernButton(
                text,
                new Color(248, 250, 252),
                new Color(226, 232, 240),
                new Color(203, 213, 225),
                TEXT_DARK,
                INPUT_BORDER,
                10
        );
    }

    /**
     * Membuat tombol aksi hapus berwarna merah modern.
     */
    public static JButton createDangerButton(String text) {
        return new ModernButton(
                text,
                DANGER_RED,
                DANGER_HOVER,
                new Color(183, 28, 28),
                Color.WHITE,
                null,
                10
        );
    }

    /**
     * Menata input JTextField dengan efek border hijau saat fokus (Focus Ring).
     */
    public static void styleTextField(final JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        final Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(7, 11, 7, 11)
        );
        final Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_GREEN, 2),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    /**
     * Menata JComboBox agar serasi dengan JTextField modern.
     */
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Menata JTable dengan custom header renderer hijau tua, zebra striping lembut,
     * dan padding sel yang lega.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(200, 230, 201));
        table.setSelectionForeground(SIDEBAR_DARK);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);

        // Custom Header Renderer agar warna hijau tidak ditimpa oleh LookAndFeel bawaan
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_BOLD);
                lbl.setBackground(SIDEBAR_BG);
                lbl.setForeground(Color.WHITE);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(46, 125, 50)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });

        // Custom Row Cell Renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(new Color(200, 230, 201));
                    c.setForeground(SIDEBAR_DARK);
                    setFont(FONT_BOLD);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 251, 248));
                    c.setForeground(TEXT_DARK);
                    setFont(FONT_BODY);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                return c;
            }
        });
    }

    /**
     * Komponen Panel Grafik Batang Horizontal Modern (Custom Swing Graphics2D)
     * dengan sudut membulat, gradasi warna, dan badge persentase.
     */
    public static class GrafikBarPanel extends RoundedCardPanel {

        private final String judulGrafik;
        private Map<String, Double> dataNilai = new LinkedHashMap<>();
        private double totalNilai = 0.0;
        private final Color warnaUtama;
        private final Color warnaKedua;

        public GrafikBarPanel(String judulGrafik, Color warnaUtama) {
            super(16, CARD_WHITE, BORDER_LIGHT, null);
            this.judulGrafik = judulGrafik;
            this.warnaUtama = warnaUtama;
            this.warnaKedua = warnaUtama.brighter();
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
            setPreferredSize(new Dimension(380, 240));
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
            enableQualityRendering(g2);

            int width = getWidth();
            int height = getHeight();
            int padX = 20;
            int y = 30;

            // Ikon aksen bulat kecil di samping judul grafik
            g2.setColor(LIGHT_GREEN_BG);
            g2.fillRoundRect(padX, y - 15, 10, 18, 4, 4);
            g2.setColor(warnaUtama);
            g2.fillRoundRect(padX, y - 15, 4, 18, 2, 2);

            // Judul Grafik
            g2.setFont(FONT_SUBTITLE);
            g2.setColor(TEXT_DARK);
            g2.drawString(judulGrafik, padX + 16, y);
            y += 12;

            // Garis pemisah tipis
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

            double nilaiMaks = 1.0;
            for (Double val : dataNilai.values()) {
                if (val != null && val > nilaiMaks) {
                    nilaiMaks = val;
                }
            }

            int labelWidth = 148;
            int valueTextWidth = 122;
            int barMaxWidth = Math.max(60, width - (padX * 2) - labelWidth - valueTextWidth);
            int availableH = Math.max(80, height - y - 12);
            int rowHeight = Math.min(32, Math.max(20, availableH / Math.max(1, dataNilai.size())));
            int barHeight = Math.max(12, rowHeight - 12);

            g2.setFont(FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();

            for (Map.Entry<String, Double> entry : dataNilai.entrySet()) {
                String label = entry.getKey();
                if (label.length() > 21) {
                    label = label.substring(0, 19) + "..";
                }
                double nilai = entry.getValue() != null ? entry.getValue() : 0.0;
                double persen = (totalNilai > 0) ? (nilai / totalNilai) * 100.0 : 0.0;

                int textY = y + (barHeight + fm.getAscent() - fm.getDescent()) / 2;

                // Label Kategori / Penyebab
                g2.setFont(nilai >= nilaiMaks * 0.99 && nilai > 0 ? FONT_BOLD : FONT_SMALL);
                g2.setColor(TEXT_DARK);
                g2.drawString(label, padX, textY);

                // Track latar belakang batang
                int barX = padX + labelWidth;
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(barX, y, barMaxWidth, barHeight, barHeight, barHeight);

                // Batang progres dengan gradasi halus
                int fillWidth = (int) Math.round((nilai / nilaiMaks) * barMaxWidth);
                if (nilai > 0 && fillWidth < 8) {
                    fillWidth = 8;
                }
                if (fillWidth > 0) {
                    GradientPaint gp = new GradientPaint(
                            barX, y, warnaUtama,
                            barX + fillWidth, y, warnaKedua
                    );
                    g2.setPaint(gp);
                    g2.fillRoundRect(barX, y, fillWidth, barHeight, barHeight, barHeight);
                }

                // Teks nilai gram & persentase di sebelah kanan
                String infoNilai = String.format("%,.0f g (%.1f%%)", nilai, persen);
                g2.setFont(FONT_SMALL_BOLD);
                g2.setColor(nilai > 0 ? warnaUtama : TEXT_MUTED);
                g2.drawString(infoNilai, barX + barMaxWidth + 10, textY);

                y += rowHeight;
            }

            g2.dispose();
        }
    }
}
