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
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.Shape;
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
 * Sistem Desain (Design System) & Komponen Kustom Java Swing
 * dengan estetika Editorial Desktop yang bersih, tenang, dan proporsional.
 */
@SuppressWarnings("serial")
public class UIStyle {

    // Palet Warna Editorial Slate & Botanical Emerald (Kontras Jelas antara Canvas & Kartu Putih)
    public static final Color SIDEBAR_DARK = new Color(15, 23, 42);        // #0F172A Slate Charcoal
    public static final Color SIDEBAR_BG = new Color(30, 41, 59);          // #1E293B Slate Active Surface
    public static final Color PRIMARY_GREEN = new Color(5, 150, 105);      // #059669 Emerald Utama
    public static final Color PRIMARY_HOVER = new Color(4, 120, 87);       // #047857 Emerald Hover
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);      // #10B981 Emerald Highlight
    public static final Color LIGHT_GREEN_BG = new Color(236, 253, 245);   // #ECFDF5 Emerald Tint Halus
    public static final Color SOFT_GREEN_BORDER = new Color(167, 243, 208);// #A7F3D0 Emerald Border Halus
    public static final Color ColorBG_NEUTRAL = new Color(228, 238, 233);  // #E4EEE9 Soft Sage-Slate Canvas
    public static final Color CANVAS_BG_END = new Color(216, 229, 223);    // #D8E5DF Eucalyptus Mist
    public static final Color CARD_WHITE = Color.WHITE;                    // #FFFFFF Permukaan Kartu Bersih
    public static final Color TABLE_HEADER_BG = new Color(241, 245, 249);  // #F1F5F9 Header Tabel Slate
    public static final Color PAPER_BG = new Color(248, 250, 252);         // #F8FAFC Kertas Laporan
    public static final Color TEXT_DARK = new Color(15, 23, 42);           // #0F172A Teks Utama
    public static final Color TEXT_MUTED = new Color(100, 116, 139);       // #64748B Teks Sekunder
    public static final Color BORDER_LIGHT = new Color(203, 213, 225);     // #CBD5E1 Garis Batas Kartu Tegas
    public static final Color INPUT_BORDER = new Color(203, 213, 225);     // #CBD5E1 Border Input
    public static final Color DANGER_RED = new Color(220, 38, 38);         // #DC2626 Merah Aksi Hapus
    public static final Color DANGER_HOVER = new Color(185, 28, 28);       // #B91C1C Merah Hover
    public static final Color WARNING_AMBER = new Color(217, 119, 6);      // #D97706 Amber
    public static final Color INFO_TEAL = new Color(51, 65, 85);           // #334155 Slate Grafik Sekunder

    // Tipografi Bersih & Proporsional
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 22);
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
     * Membuat panel kartu putih bersih dengan border 1px halus dan radius 10px.
     */
    public static JPanel createCardPanel(int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(10, CARD_WHITE, BORDER_LIGHT, null);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight));
        return panel;
    }

    /**
     * Membuat panel kartu metrik putih bersih dengan indikator aksen tipis di sisi kiri.
     */
    public static JPanel createAccentCardPanel(Color accentColor, int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(10, CARD_WHITE, BORDER_LIGHT, accentColor);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight));
        return panel;
    }

    /**
     * Panel Canvas Latar Belakang Utama dengan gradasi lembut Sage-Slate,
     * pendaran cahaya organik tipis, dan pola titik arsitektural (dot-grid) halus
     * sehingga halaman tidak tampak putih polos dan kartu putih terlihat kontras.
     */
    public static class WorkspaceCanvasPanel extends JPanel {

        public WorkspaceCanvasPanel(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            enableQualityRendering(g2);

            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());

            // 1. Gradasi dasar lembut Sage-Slate ke Eucalyptus Mist
            GradientPaint baseGrad = new GradientPaint(0, 0, ColorBG_NEUTRAL, w, h, CANVAS_BG_END);
            g2.setPaint(baseGrad);
            g2.fillRect(0, 0, w, h);

            // 2. Pendaran ambient emerald sangat halus di kanan atas
            float radiusGlow = Math.max(w, h) * 0.55f;
            RadialGradientPaint emeraldGlow = new RadialGradientPaint(
                    new Point2D.Float(w * 0.88f, h * 0.12f),
                    radiusGlow,
                    new float[]{0f, 1f},
                    new Color[]{new Color(16, 185, 129, 24), new Color(16, 185, 129, 0)}
            );
            g2.setPaint(emeraldGlow);
            g2.fillRect(0, 0, w, h);

            // 3. Pola titik arsitektural (dot-grid) tipis agar kanvas bertekstur rapi
            g2.setColor(new Color(15, 23, 42, 16));
            int step = 22;
            for (int y = 14; y < h; y += step) {
                for (int x = 14; x < w; x += step) {
                    g2.fillOval(x, y, 2, 2);
                }
            }

            g2.dispose();
        }
    }

    /**
     * Panel Kartu Kustom dengan permukaan putih murni (#FFFFFF), bayangan lembut,
     * dan garis batas 1px yang tegas di atas latar kanvas berwarna.
     */
    public static class RoundedCardPanel extends JPanel {

        private final int radius;
        private final Color fillColor;
        private final Color borderColor;
        private final Color topAccentColor;

        public RoundedCardPanel(int radius, Color fillColor, Color borderColor, Color topAccentColor) {
            this.radius = Math.min(radius, 12);
            this.fillColor = fillColor != null ? fillColor : CARD_WHITE;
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

            // Bayangan elevasi lembut di bawah kartu
            g2.setColor(new Color(15, 23, 42, 14));
            g2.fillRoundRect(1, 2, w - 2, h - 2, radius, radius);

            // Permukaan kartu utama (selalu gunakan fillColor agar tidak ditimpa abu-abu Windows L&F)
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 2, h - 3, radius, radius);

            // Garis aksen tipis opsional di sisi kiri kartu KPI
            if (topAccentColor != null) {
                g2.setColor(topAccentColor);
                g2.fillRoundRect(0, 10, 4, Math.max(12, h - 23), 4, 4);
            }

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 2, h - 3, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol Kustom Modern dengan radius 8px dan transisi warna halus.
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
            this.radius = Math.min(radius, 8);

            setFont(FONT_BOLD);
            setForeground(textCol);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(7, 14, 7, 14));
            setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));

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
                activeColor = new Color(226, 232, 240);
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
     * Membuat tombol aksi utama berwarna emerald.
     */
    public static JButton createPrimaryButton(String text) {
        return new ModernButton(
                text,
                PRIMARY_GREEN,
                PRIMARY_HOVER,
                new Color(6, 95, 70),
                Color.WHITE,
                null,
                8
        );
    }

    /**
     * Membuat tombol aksi sekunder (putih bersih dengan border slate tipis).
     */
    public static JButton createSecondaryButton(String text) {
        return new ModernButton(
                text,
                Color.WHITE,
                new Color(241, 245, 249),
                new Color(226, 232, 240),
                TEXT_DARK,
                INPUT_BORDER,
                8
        );
    }

    /**
     * Membuat tombol aksi hapus dengan gaya merah tenang (subtle danger outline / fill).
     */
    public static JButton createDangerButton(String text) {
        return new ModernButton(
                text,
                new Color(254, 242, 242),
                new Color(254, 226, 226),
                new Color(252, 165, 165),
                DANGER_RED,
                new Color(252, 165, 165),
                8
        );
    }

    /**
     * Menata input JTextField dengan border 1px yang rapi dan focus ring emerald.
     */
    public static void styleTextField(final JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        final Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        final Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_GREEN, 1),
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
     * Menata JComboBox agar serasi dengan input form.
     */
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Menata JTable dengan header abu-abu terang bersih (gaya aplikasi desktop modern),
     * garis pemisah horizontal tipis, dan sorotan baris emerald lembut.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(LIGHT_GREEN_BG);
        table.setSelectionForeground(new Color(6, 78, 59));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 34));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(TEXT_MUTED);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(LIGHT_GREEN_BG);
                    c.setForeground(new Color(6, 78, 59));
                    setFont(FONT_BOLD);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(TEXT_DARK);
                    setFont(FONT_BODY);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                }
                return c;
            }
        });
    }

    /**
     * Panel Grafik Batang Horizontal Minimalis dengan dukungan scroll roda mouse (Mouse Wheel)
     * otomatis apabila jumlah baris melebihi tinggi panel.
     */
    public static class GrafikBarPanel extends RoundedCardPanel {

        private final String judulGrafik;
        private Map<String, Double> dataNilai = new LinkedHashMap<>();
        private double totalNilai = 0.0;
        private final Color warnaBar;
        private int scrollOffsetY = 0;
        private static final int MIN_ROW_HEIGHT = 24;
        private static final int CHART_TOP_OFFSET = 46;
        private static final int CHART_BOTTOM_PAD = 12;

        public GrafikBarPanel(String judulGrafik, Color warnaUtama) {
            super(10, CARD_WHITE, BORDER_LIGHT, null);
            this.judulGrafik = judulGrafik;
            this.warnaBar = warnaUtama;
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            setPreferredSize(new Dimension(380, 220));

            addMouseWheelListener(new MouseWheelListener() {
                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    int maxScroll = hitungMaxScroll();
                    if (maxScroll <= 0) {
                        scrollOffsetY = 0;
                        return;
                    }
                    scrollOffsetY += e.getWheelRotation() * 24;
                    if (scrollOffsetY < 0) {
                        scrollOffsetY = 0;
                    } else if (scrollOffsetY > maxScroll) {
                        scrollOffsetY = maxScroll;
                    }
                    repaint();
                }
            });
        }

        private int hitungMaxScroll() {
            if (dataNilai == null || dataNilai.isEmpty()) {
                return 0;
            }
            int availableH = Math.max(40, getHeight() - CHART_TOP_OFFSET - CHART_BOTTOM_PAD);
            int totalContentH = dataNilai.size() * MIN_ROW_HEIGHT;
            return Math.max(0, totalContentH - availableH);
        }

        public void setData(Map<String, Double> dataBaru, double total) {
            this.dataNilai = (dataBaru != null) ? new LinkedHashMap<>(dataBaru) : new LinkedHashMap<String, Double>();
            this.totalNilai = total;
            int maxScroll = hitungMaxScroll();
            if (scrollOffsetY > maxScroll) {
                scrollOffsetY = maxScroll;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            enableQualityRendering(g2);

            int width = getWidth();
            int height = getHeight();
            int padX = 18;
            int yHeader = 25;

            // Judul Grafik
            g2.setFont(FONT_SUBTITLE);
            g2.setColor(TEXT_DARK);
            g2.drawString(judulGrafik, padX, yHeader);

            // Garis pemisah header
            g2.setColor(BORDER_LIGHT);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(padX, 36, width - padX, 36);

            if (dataNilai == null || dataNilai.isEmpty() || totalNilai <= 0) {
                g2.setFont(FONT_BODY);
                g2.setColor(TEXT_MUTED);
                g2.drawString("Belum ada data untuk ditampilkan.", padX, height / 2);
                g2.dispose();
                return;
            }

            double nilaiMaks = 1.0;
            for (Double val : dataNilai.values()) {
                if (val != null && val > nilaiMaks) {
                    nilaiMaks = val;
                }
            }

            int availableH = Math.max(40, height - CHART_TOP_OFFSET - CHART_BOTTOM_PAD);
            int count = Math.max(1, dataNilai.size());
            int rowHeight = Math.min(30, Math.max(MIN_ROW_HEIGHT, availableH / count));
            int totalContentH = count * rowHeight;
            int maxScroll = Math.max(0, totalContentH - availableH);
            if (scrollOffsetY > maxScroll) {
                scrollOffsetY = maxScroll;
            }

            int barHeight = Math.max(8, Math.min(11, rowHeight - 13));
            int labelWidth = 140;
            int valueTextWidth = 118;
            int rightMargin = (maxScroll > 0) ? (padX + 8) : padX;
            int barMaxWidth = Math.max(48, width - padX - rightMargin - labelWidth - valueTextWidth);

            // Batasi area gambar baris agar tidak melewati header atau batas bawah kartu saat di-scroll
            Shape oldClip = g2.getClip();
            g2.clipRect(1, CHART_TOP_OFFSET - 2, width - 2, availableH + 4);

            g2.setFont(FONT_SMALL);
            FontMetrics fm = g2.getFontMetrics();
            int y = CHART_TOP_OFFSET - scrollOffsetY;

            for (Map.Entry<String, Double> entry : dataNilai.entrySet()) {
                if (y + rowHeight >= CHART_TOP_OFFSET - 4 && y <= CHART_TOP_OFFSET + availableH + 4) {
                    String label = entry.getKey();
                    if (label.length() > 21) {
                        label = label.substring(0, 19) + "..";
                    }
                    double nilai = entry.getValue() != null ? entry.getValue() : 0.0;
                    double persen = (totalNilai > 0) ? (nilai / totalNilai) * 100.0 : 0.0;

                    int barY = y + (rowHeight - barHeight) / 2;
                    int textY = y + (rowHeight + fm.getAscent() - fm.getDescent()) / 2 - 1;

                    g2.setFont(FONT_SMALL);
                    g2.setColor(TEXT_DARK);
                    g2.drawString(label, padX, textY);

                    int barX = padX + labelWidth;
                    g2.setColor(new Color(241, 245, 249));
                    g2.fillRoundRect(barX, barY, barMaxWidth, barHeight, 6, 6);

                    int fillWidth = (int) Math.round((nilai / nilaiMaks) * barMaxWidth);
                    if (nilai > 0 && fillWidth < 6) {
                        fillWidth = 6;
                    }
                    if (fillWidth > 0) {
                        g2.setColor(warnaBar);
                        g2.fillRoundRect(barX, barY, fillWidth, barHeight, 6, 6);
                    }

                    String infoNilai = String.format("%,.0f g  (%.1f%%)", nilai, persen);
                    g2.setFont(FONT_SMALL_BOLD);
                    g2.setColor(nilai > 0 ? TEXT_DARK : TEXT_MUTED);
                    g2.drawString(infoNilai, barX + barMaxWidth + 10, textY);
                }
                y += rowHeight;
            }

            g2.setClip(oldClip);

            // Indikator Scrollbar tipis di sisi kanan jika konten melebihi tinggi kartu
            if (maxScroll > 0) {
                int trackX = width - 8;
                int trackY = CHART_TOP_OFFSET;
                int trackH = availableH;
                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(trackX, trackY, 4, trackH, 4, 4);

                int thumbH = Math.max(20, (int) ((double) availableH / totalContentH * trackH));
                int thumbY = trackY + (int) ((double) scrollOffsetY / maxScroll * (trackH - thumbH));
                g2.setColor(new Color(203, 213, 225));
                g2.fillRoundRect(trackX, thumbY, 4, thumbH, 4, 4);
            }

            g2.dispose();
        }
    }
}
