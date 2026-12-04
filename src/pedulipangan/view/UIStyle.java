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
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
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
 * Sistem Desain (Design System) PeduliPangan.
 * Mengadopsi gaya aplikasi desktop utilitarian bergaya Swiss Ledger:
 * latar batu hangat (Warm Stone), permukaan kertas alabaster, garis batas 1px tegas,
 * serta sudut 4px tanpa gradasi mencolok atau ornamen dekoratif berlebihan.
 */
@SuppressWarnings("serial")
public class UIStyle {

    // Palet Warna Warm Stone, Alabaster Paper & Deep Forest Ink (Non-Putih Menyilaukan)
    public static final Color SIDEBAR_DARK = new Color(214, 209, 199);      // #D6D1C7 Warm Stone Sidebar Active
    public static final Color SIDEBAR_BG = new Color(224, 220, 211);        // #E0DCD3 Warm Stone Sidebar
    public static final Color PRIMARY_GREEN = new Color(35, 78, 56);        // #234E38 Deep Forest Ink
    public static final Color PRIMARY_HOVER = new Color(26, 61, 43);        // #1A3D2B Forest Hover
    public static final Color ACCENT_GREEN = new Color(47, 102, 74);        // #2F664A Muted Botanical
    public static final Color LIGHT_GREEN_BG = new Color(238, 234, 226);    // #EEEAE2 Warm Linen Strip
    public static final Color SOFT_GREEN_BORDER = new Color(206, 200, 188); // #CEC8BC Stone Divider
    public static final Color ColorBG_NEUTRAL = new Color(232, 228, 220);   // #E8E4DC Matte Warm Stone Canvas
    public static final Color CARD_WHITE = new Color(250, 248, 244);        // #FAF8F4 Warm Alabaster Paper
    public static final Color TABLE_HEADER_BG = new Color(239, 235, 227);   // #EFEBE3 Linen Table Header
    public static final Color PAPER_BG = new Color(247, 245, 240);          // #F7F5F0 Kertas Dokumen Laporan
    public static final Color TEXT_DARK = new Color(28, 31, 29);            // #1C1F1D Off-Black Ink
    public static final Color TEXT_MUTED = new Color(102, 99, 91);          // #66635B Warm Muted Umber
    public static final Color BORDER_LIGHT = new Color(206, 200, 188);      // #CEC8BC Hairline Rule 1px
    public static final Color INPUT_BORDER = new Color(188, 182, 170);      // #BCB6AA Input Rule
    public static final Color DANGER_RED = new Color(166, 46, 46);          // #A62E2E Muted Brick Red
    public static final Color DANGER_HOVER = new Color(140, 35, 35);        // #8C2323 Brick Hover
    public static final Color WARNING_AMBER = new Color(161, 98, 7);        // #A16207 Ochre
    public static final Color INFO_TEAL = new Color(92, 88, 80);            // #5C5850 Warm Graphite Bar

    // Tipografi Fungsional Desktop
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_KPI_VALUE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    public static void enableQualityRendering(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /**
     * Panel Kanvas Utama berwarna batu hangat matte (#E8E4DC) tanpa efek dekoratif berlebihan.
     */
    public static class WorkspaceCanvasPanel extends JPanel {

        public WorkspaceCanvasPanel(LayoutManager layout) {
            super(layout);
            setOpaque(true);
            setBackground(ColorBG_NEUTRAL);
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(ColorBG_NEUTRAL);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    /**
     * Membuat panel kertas kerja (#FAF8F4) dengan sudut tegas 4px dan garis batas 1px.
     */
    public static JPanel createCardPanel(int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(4, CARD_WHITE, BORDER_LIGHT, null);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight));
        return panel;
    }

    public static JPanel createAccentCardPanel(Color accentColor, int padTop, int padLeft, int padBottom, int padRight) {
        RoundedCardPanel panel = new RoundedCardPanel(4, CARD_WHITE, BORDER_LIGHT, null);
        panel.setBorder(BorderFactory.createEmptyBorder(padTop, padLeft, padBottom, padRight));
        return panel;
    }

    /**
     * Panel permukaan kertas dengan sudut 4px khas aplikasi desktop native.
     */
    public static class RoundedCardPanel extends JPanel {

        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        public RoundedCardPanel(int radius, Color fillColor, Color borderColor, Color unusedAccent) {
            this.radius = Math.min(radius, 5);
            this.fillColor = fillColor != null ? fillColor : CARD_WHITE;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableQualityRendering(g2);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol Desktop Utilitarian dengan sudut 4px dan border tegas.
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
            this.radius = Math.min(radius, 4);

            setFont(FONT_BOLD);
            setForeground(textCol);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(6, 12, 6, 12));
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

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
                activeColor = new Color(220, 216, 208);
            } else if (pressed) {
                activeColor = pressBg;
            } else if (hovered) {
                activeColor = hoverBg;
            }

            g2.setColor(activeColor);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);

            if (borderCol != null) {
                g2.setColor(borderCol);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton createPrimaryButton(String text) {
        return new ModernButton(
                text,
                PRIMARY_GREEN,
                PRIMARY_HOVER,
                new Color(18, 45, 31),
                new Color(250, 248, 244),
                new Color(24, 58, 41),
                4
        );
    }

    public static JButton createSecondaryButton(String text) {
        return new ModernButton(
                text,
                new Color(244, 241, 234),
                new Color(234, 229, 219),
                new Color(222, 216, 204),
                TEXT_DARK,
                INPUT_BORDER,
                4
        );
    }

    public static JButton createDangerButton(String text) {
        return new ModernButton(
                text,
                new Color(248, 237, 235),
                new Color(242, 222, 219),
                new Color(232, 202, 198),
                DANGER_RED,
                new Color(214, 168, 164),
                4
        );
    }

    public static void styleTextField(final JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        final Border normalBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
        final Border focusBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_GREEN, 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)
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

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /**
     * Menata JTable bergaya buku besar (Ledger Table): garis grid tipis hangat,
     * header linen tegas, dan selang-seling warna kertas halus.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setGridColor(new Color(230, 226, 216));
        table.setSelectionBackground(new Color(216, 228, 220));
        table.setSelectionForeground(TEXT_DARK);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setBackground(CARD_WHITE);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 31));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_SMALL_BOLD);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(new Color(72, 69, 62));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_LIGHT),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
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
                    c.setBackground(new Color(216, 228, 220));
                    c.setForeground(TEXT_DARK);
                    setFont(FONT_BOLD);
                } else {
                    c.setBackground(row % 2 == 0 ? CARD_WHITE : new Color(244, 241, 235));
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
     * Grafik Batang Horizontal bergaya Swiss Tabular Ledger (batang persegi presisi 2px,
     * garis pemisah baris tipis, angka rata kanan tabular, dan dukungan scroll mouse).
     */
    public static class GrafikBarPanel extends RoundedCardPanel {

        private final String judulGrafik;
        private Map<String, Double> dataNilai = new LinkedHashMap<>();
        private double totalNilai = 0.0;
        private final Color warnaBar;
        private int scrollOffsetY = 0;
        private static final int MIN_ROW_HEIGHT = 26;
        private static final int CHART_TOP_OFFSET = 42;
        private static final int CHART_BOTTOM_PAD = 10;

        public GrafikBarPanel(String judulGrafik, Color warnaUtama) {
            super(4, CARD_WHITE, BORDER_LIGHT, null);
            this.judulGrafik = judulGrafik;
            this.warnaBar = warnaUtama;
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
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
            int padX = 16;

            // Header bar panel grafik dengan latar linen tipis
            g2.setColor(TABLE_HEADER_BG);
            g2.fillRect(1, 1, width - 2, 33);
            g2.setColor(BORDER_LIGHT);
            g2.drawLine(1, 34, width - 2, 34);

            g2.setFont(FONT_BOLD);
            g2.setColor(TEXT_DARK);
            g2.drawString(judulGrafik, padX, 22);

            if (dataNilai == null || dataNilai.isEmpty() || totalNilai <= 0) {
                g2.setFont(FONT_BODY);
                g2.setColor(TEXT_MUTED);
                g2.drawString("Belum ada data tercatat.", padX, height / 2);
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
            int rowHeight = Math.min(32, Math.max(MIN_ROW_HEIGHT, availableH / count));
            int totalContentH = count * rowHeight;
            int maxScroll = Math.max(0, totalContentH - availableH);
            if (scrollOffsetY > maxScroll) {
                scrollOffsetY = maxScroll;
            }

            int barHeight = 9;
            int labelWidth = 142;
            int valueTextWidth = 118;
            int rightMargin = (maxScroll > 0) ? (padX + 8) : padX;
            int barMaxWidth = Math.max(48, width - padX - rightMargin - labelWidth - valueTextWidth);

            Shape oldClip = g2.getClip();
            g2.clipRect(1, 35, width - 2, height - 37);

            FontMetrics fmLabel = g2.getFontMetrics(FONT_BODY);
            FontMetrics fmMono = g2.getFontMetrics(FONT_MONO);
            int y = CHART_TOP_OFFSET - scrollOffsetY;

            for (Map.Entry<String, Double> entry : dataNilai.entrySet()) {
                if (y + rowHeight >= 35 && y <= height) {
                    String label = entry.getKey();
                    if (label.length() > 22) {
                        label = label.substring(0, 20) + "..";
                    }
                    double nilai = entry.getValue() != null ? entry.getValue() : 0.0;
                    double persen = (totalNilai > 0) ? (nilai / totalNilai) * 100.0 : 0.0;

                    int barY = y + (rowHeight - barHeight) / 2;
                    int textY = y + (rowHeight + fmLabel.getAscent() - fmLabel.getDescent()) / 2 - 1;

                    // Garis pemisah baris tipis
                    g2.setColor(new Color(238, 234, 226));
                    g2.drawLine(padX, y + rowHeight - 1, width - rightMargin, y + rowHeight - 1);

                    g2.setFont(FONT_BODY);
                    g2.setColor(TEXT_DARK);
                    g2.drawString(label, padX, textY);

                    // Track persegi presisi
                    int barX = padX + labelWidth;
                    g2.setColor(new Color(235, 231, 223));
                    g2.fillRect(barX, barY, barMaxWidth, barHeight);

                    int fillWidth = (int) Math.round((nilai / nilaiMaks) * barMaxWidth);
                    if (nilai > 0 && fillWidth < 3) {
                        fillWidth = 3;
                    }
                    if (fillWidth > 0) {
                        g2.setColor(warnaBar);
                        g2.fillRect(barX, barY, fillWidth, barHeight);
                    }

                    // Angka rata kanan menggunakan font monospace tabular
                    String infoNilai = String.format("%,6.0f g  %5.1f%%", nilai, persen);
                    g2.setFont(FONT_MONO);
                    g2.setColor(nilai > 0 ? TEXT_DARK : TEXT_MUTED);
                    int valWidth = fmMono.stringWidth(infoNilai);
                    g2.drawString(infoNilai, width - rightMargin - valWidth, textY);
                }
                y += rowHeight;
            }

            g2.setClip(oldClip);

            if (maxScroll > 0) {
                int trackX = width - 7;
                int trackY = CHART_TOP_OFFSET;
                int trackH = availableH;
                g2.setColor(new Color(232, 228, 220));
                g2.fillRect(trackX, trackY, 3, trackH);

                int thumbH = Math.max(18, (int) ((double) availableH / totalContentH * trackH));
                int thumbY = trackY + (int) ((double) scrollOffsetY / maxScroll * (trackH - thumbH));
                g2.setColor(new Color(172, 166, 154));
                g2.fillRect(trackX, thumbY, 3, thumbH);
            }

            g2.dispose();
        }
    }
}
