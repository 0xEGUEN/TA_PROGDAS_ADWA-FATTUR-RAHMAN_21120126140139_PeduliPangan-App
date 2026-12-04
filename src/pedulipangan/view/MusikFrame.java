package pedulipangan.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import pedulipangan.model.Lagu;
import pedulipangan.service.MusikService;

/**
 * [MODUL 6 - OOP II: Inheritance & Polymorphism]
 * [MODUL 8 - GUI Java Swing Interaktif]
 * Halaman Pemutar Musik Latar (MusikFrame) bergaya Audio Deck Utilitarian.
 * Menyediakan kontrol putar/jeda, navigasi trek, bar progres interaktif, pengatur volume,
 * indikator level suara, serta daftar putar (lagu instrumen bawaan & file .mp3/.wav/.mid).
 */
@SuppressWarnings("serial")
public class MusikFrame extends JPanel {

    private final MusikService musikService;

    private JLabel lblStatusDeck;
    private JLabel lblJudulAktif;
    private JLabel lblSuasanaAktif;
    private JLabel lblWaktu;
    private JButton btnPutarJeda;
    private JButton btnModeUlang;
    private JSlider sliderVolume;
    private JLabel lblPersenVolume;
    private SeekBarPanel seekBarPanel;
    private LevelMeterPanel levelMeterPanel;

    private JTable tblPlaylist;
    private DefaultTableModel modelPlaylist;
    private Timer uiTimer;
    private boolean abaikanEventSlider = false;

    public MusikFrame(MusikService musikService) {
        this.musikService = musikService;
        initComponents();
        segarkanTampilanMusik();

        this.musikService.tambahPendengarPerubahan(new Runnable() {
            @Override
            public void run() {
                segarkanTampilanMusik();
            }
        });

        // Timer ringan untuk memperbarui waktu putar & indikator level audio saat halaman aktif
        this.uiTimer = new Timer(120, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    perbaruiWaktuDanMeter();
                }
            }
        });
        this.uiTimer.start();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Panel Atas: Audio Deck Utilitarian
        JPanel deckSheet = new JPanel(new BorderLayout());
        deckSheet.setBackground(UIStyle.CARD_WHITE);
        deckSheet.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1));

        // Header Strip Deck
        JPanel deckHeader = new JPanel(new BorderLayout());
        deckHeader.setBackground(UIStyle.TABLE_HEADER_BG);
        deckHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

        JLabel lblDeckTag = new JLabel("PEMUTAR AUDIO LATAR");
        lblDeckTag.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 11));
        lblDeckTag.setForeground(UIStyle.TEXT_MUTED);

        lblStatusDeck = new JLabel("SIAP");
        lblStatusDeck.setFont(UIStyle.FONT_MONO);
        lblStatusDeck.setForeground(UIStyle.TEXT_MUTED);

        deckHeader.add(lblDeckTag, BorderLayout.WEST);
        deckHeader.add(lblStatusDeck, BorderLayout.EAST);
        deckSheet.add(deckHeader, BorderLayout.NORTH);

        // Isi Tengah Deck: Info Lagu + Level Meter + Seek Bar
        JPanel deckBody = new JPanel(new BorderLayout(16, 12));
        deckBody.setBackground(UIStyle.CARD_WHITE);
        deckBody.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel infoAndMeterRow = new JPanel(new BorderLayout(16, 0));
        infoAndMeterRow.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 3));
        titleStack.setOpaque(false);

        lblJudulAktif = new JLabel("-");
        lblJudulAktif.setFont(UIStyle.buatFontSkala("Segoe UI", Font.BOLD, 18));
        lblJudulAktif.setForeground(UIStyle.TEXT_DARK);

        lblSuasanaAktif = new JLabel("-");
        lblSuasanaAktif.setFont(UIStyle.FONT_BODY);
        lblSuasanaAktif.setForeground(UIStyle.TEXT_MUTED);

        titleStack.add(lblJudulAktif);
        titleStack.add(lblSuasanaAktif);
        infoAndMeterRow.add(titleStack, BorderLayout.CENTER);

        levelMeterPanel = new LevelMeterPanel();
        infoAndMeterRow.add(levelMeterPanel, BorderLayout.EAST);
        deckBody.add(infoAndMeterRow, BorderLayout.NORTH);

        // Baris Seek Bar & Waktu Monospace
        JPanel progressRow = new JPanel(new BorderLayout(12, 0));
        progressRow.setOpaque(false);

        seekBarPanel = new SeekBarPanel();
        progressRow.add(seekBarPanel, BorderLayout.CENTER);

        lblWaktu = new JLabel("00:00 / 00:00");
        lblWaktu.setFont(UIStyle.FONT_MONO);
        lblWaktu.setForeground(UIStyle.TEXT_DARK);
        progressRow.add(lblWaktu, BorderLayout.EAST);

        deckBody.add(progressRow, BorderLayout.CENTER);
        deckSheet.add(deckBody, BorderLayout.CENTER);

        // Footer Strip Deck: Tombol Transport & Slider Volume
        JPanel transportStrip = new JPanel(new BorderLayout(12, 0));
        transportStrip.setBackground(UIStyle.TABLE_HEADER_BG);
        transportStrip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIStyle.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(10, 14, 10, 16)
        ));

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnGroup.setOpaque(false);

        JButton btnPrev = UIStyle.createSecondaryButton("|< Sebelumnya");
        btnPutarJeda = UIStyle.createPrimaryButton("Putar");
        btnPutarJeda.setPreferredSize(new Dimension(96, 30));
        JButton btnStop = UIStyle.createSecondaryButton("Berhenti");
        JButton btnNext = UIStyle.createSecondaryButton("Berikutnya >|");
        btnModeUlang = UIStyle.createSecondaryButton("Mode: Ulang Semua");

        btnPrev.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.laguSebelumnya();
            }
        });
        btnPutarJeda.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.togglePutarJeda();
            }
        });
        btnStop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.berhenti();
            }
        });
        btnNext.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.laguBerikutnya();
            }
        });
        btnModeUlang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                musikService.setUlangiSatuLagu(!musikService.isUlangiSatuLagu());
            }
        });

        btnGroup.add(btnPrev);
        btnGroup.add(btnPutarJeda);
        btnGroup.add(btnStop);
        btnGroup.add(btnNext);
        btnGroup.add(btnModeUlang);
        transportStrip.add(btnGroup, BorderLayout.WEST);

        // Kontrol Volume di Kanan
        JPanel volPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        volPanel.setOpaque(false);

        JLabel lblVolTitle = new JLabel("Volume:");
        lblVolTitle.setFont(UIStyle.FONT_SMALL_BOLD);
        lblVolTitle.setForeground(UIStyle.TEXT_MUTED);

        sliderVolume = new JSlider(0, 100, musikService.getVolumePersen());
        sliderVolume.setOpaque(false);
        sliderVolume.setPreferredSize(new Dimension(115, 26));
        sliderVolume.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (!abaikanEventSlider) {
                    musikService.setVolumePersen(sliderVolume.getValue());
                }
            }
        });

        lblPersenVolume = new JLabel(musikService.getVolumePersen() + "%");
        lblPersenVolume.setFont(UIStyle.FONT_MONO);
        lblPersenVolume.setForeground(UIStyle.TEXT_DARK);
        lblPersenVolume.setPreferredSize(new Dimension(38, 22));

        volPanel.add(lblVolTitle);
        volPanel.add(sliderVolume);
        volPanel.add(lblPersenVolume);
        transportStrip.add(volPanel, BorderLayout.EAST);

        deckSheet.add(transportStrip, BorderLayout.SOUTH);
        add(deckSheet, BorderLayout.NORTH);

        // 2. Panel Bawah: Tabel Daftar Putar (Playlist) & Tambah File Lagu Lokal
        JPanel playlistCard = UIStyle.createCardPanel(14, 16, 14, 16);
        playlistCard.setLayout(new BorderLayout(10, 10));

        JPanel playlistHeader = new JPanel(new BorderLayout());
        playlistHeader.setOpaque(false);

        JLabel lblListTitle = new JLabel("Daftar Putar Lagu (Klik 2x pada baris lagu untuk langsung memutar)");
        lblListTitle.setFont(UIStyle.FONT_SUBTITLE);
        lblListTitle.setForeground(UIStyle.TEXT_DARK);
        playlistHeader.add(lblListTitle, BorderLayout.WEST);

        JPanel fileBtnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        fileBtnGroup.setOpaque(false);

        JButton btnPutarPilihan = UIStyle.createPrimaryButton("Putar Pilihan");
        JButton btnTambahLagu = UIStyle.createSecondaryButton("+ Tambah Lagu (.mp3 / .wav / .mid)");
        JButton btnHapusLagu = UIStyle.createDangerButton("Hapus Lagu");

        btnPutarPilihan.setFont(UIStyle.FONT_SMALL_BOLD);
        btnTambahLagu.setFont(UIStyle.FONT_SMALL_BOLD);
        btnHapusLagu.setFont(UIStyle.FONT_SMALL_BOLD);

        btnPutarPilihan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = tblPlaylist.getSelectedRow();
                if (row >= 0) {
                    musikService.putarIndeks(row);
                } else {
                    musikService.togglePutarJeda();
                }
            }
        });

        btnTambahLagu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pilihDanTambahFileAudio();
            }
        });

        btnHapusLagu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusLaguTerpilih();
            }
        });

        fileBtnGroup.add(btnPutarPilihan);
        fileBtnGroup.add(btnTambahLagu);
        fileBtnGroup.add(btnHapusLagu);
        playlistHeader.add(fileBtnGroup, BorderLayout.EAST);

        playlistCard.add(playlistHeader, BorderLayout.NORTH);

        // [MODUL 1 - Array 1D Header Tabel Playlist]
        String[] kolom = {"No", "Judul Lagu", "Suasana / Keterangan", "Format", "Status"};
        modelPlaylist = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPlaylist = new JTable(modelPlaylist);
        UIStyle.styleTable(tblPlaylist);
        tblPlaylist.getColumnModel().getColumn(0).setMaxWidth(46);
        tblPlaylist.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblPlaylist.getColumnModel().getColumn(4).setPreferredWidth(115);

        tblPlaylist.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tblPlaylist.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        musikService.putarIndeks(row);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblPlaylist);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1));
        playlistCard.add(scrollPane, BorderLayout.CENTER);

        JLabel lblCatatanBawah = new JLabel(
                "Tips: Musik tetap berjalan di latar belakang saat Anda berpindah ke menu Catat Sisa, Data Catatan, atau Analisis."
        );
        lblCatatanBawah.setFont(UIStyle.FONT_SMALL);
        lblCatatanBawah.setForeground(UIStyle.TEXT_MUTED);
        playlistCard.add(lblCatatanBawah, BorderLayout.SOUTH);

        add(playlistCard, BorderLayout.CENTER);
    }

    private void pilihDanTambahFileAudio() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File Lagu (.mp3, .wav, .mid)");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "File Audio (*.mp3, *.wav, *.mid, *.midi)", "mp3", "wav", "mid", "midi"
        ));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            Lagu laguTerakhir = null;
            if (files != null && files.length > 0) {
                for (int i = 0; i < files.length; i++) {
                    Lagu ditambahkan = musikService.tambahFileLagu(files[i]);
                    if (ditambahkan != null) {
                        laguTerakhir = ditambahkan;
                    }
                }
            } else if (chooser.getSelectedFile() != null) {
                laguTerakhir = musikService.tambahFileLagu(chooser.getSelectedFile());
            }

            if (laguTerakhir != null) {
                int idxBaru = musikService.getDaftarPutar().indexOf(laguTerakhir);
                if (idxBaru >= 0) {
                    musikService.putarIndeks(idxBaru);
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Format file tidak didukung. Gunakan file .mp3, .wav, atau .mid.",
                        "Format Tidak Didukung",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }

    private void hapusLaguTerpilih() {
        int row = tblPlaylist.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih satu lagu tambahan pada tabel terlebih dahulu.",
                    "Pilih Lagu",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        ArrayList<Lagu> list = musikService.getDaftarPutar();
        if (row < list.size() && list.get(row).isBawaan()) {
            JOptionPane.showMessageDialog(
                    this,
                    "5 lagu instrumen bawaan sistem tidak dapat dihapus.",
                    "Lagu Bawaan",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        musikService.hapusLagu(row);
    }

    public final void segarkanTampilanMusik() {
        Lagu aktif = musikService.getLaguAktif();
        if (aktif != null) {
            lblJudulAktif.setText(aktif.getJudul());
            lblSuasanaAktif.setText(aktif.getSuasana() + "  \u00B7  " + aktif.getTipe());
        } else {
            lblJudulAktif.setText("-");
            lblSuasanaAktif.setText("-");
        }

        if (musikService.isSedangDiputar()) {
            lblStatusDeck.setText("\u25B6 SEDANG DIPUTAR");
            lblStatusDeck.setForeground(UIStyle.PRIMARY_GREEN);
            btnPutarJeda.setText("Jeda");
        } else if (musikService.isSedangDijeda()) {
            lblStatusDeck.setText("\u275A\u275A DIJEDA");
            lblStatusDeck.setForeground(UIStyle.WARNING_AMBER);
            btnPutarJeda.setText("Lanjut");
        } else {
            lblStatusDeck.setText("\u25A0 BERHENTI");
            lblStatusDeck.setForeground(UIStyle.TEXT_MUTED);
            btnPutarJeda.setText("Putar");
        }

        btnModeUlang.setText(musikService.isUlangiSatuLagu() ? "Mode: Ulang 1 Lagu" : "Mode: Ulang Semua");

        abaikanEventSlider = true;
        sliderVolume.setValue(musikService.getVolumePersen());
        abaikanEventSlider = false;
        lblPersenVolume.setText(musikService.getVolumePersen() + "%");

        // Perbarui baris tabel tanpa menghilangkan seleksi
        int selectedBefore = tblPlaylist.getSelectedRow();
        modelPlaylist.setRowCount(0);
        ArrayList<Lagu> daftar = musikService.getDaftarPutar();
        int idxAktif = musikService.getIndeksAktif();

        for (int i = 0; i < daftar.size(); i++) {
            Lagu l = daftar.get(i);
            String statusBaris = "Siap";
            if (i == idxAktif) {
                if (musikService.isSedangDiputar()) {
                    statusBaris = "\u25B6 Diputar";
                } else if (musikService.isSedangDijeda()) {
                    statusBaris = "Dijeda";
                } else {
                    statusBaris = "Terpilih";
                }
            }
            modelPlaylist.addRow(new Object[]{
                i + 1,
                l.getJudul(),
                l.getSuasana(),
                l.getTipe(),
                statusBaris
            });
        }

        if (selectedBefore >= 0 && selectedBefore < modelPlaylist.getRowCount()) {
            tblPlaylist.setRowSelectionInterval(selectedBefore, selectedBefore);
        } else if (idxAktif >= 0 && idxAktif < modelPlaylist.getRowCount()) {
            tblPlaylist.setRowSelectionInterval(idxAktif, idxAktif);
        }

        perbaruiWaktuDanMeter();
    }

    private void perbaruiWaktuDanMeter() {
        long pos = musikService.getPosisiDetik();
        long dur = musikService.getDurasiDetik();
        lblWaktu.setText(formatMenitDetik(pos) + " / " + formatMenitDetik(dur));

        double rasio = (dur > 0) ? Math.min(1.0, (double) pos / (double) dur) : 0.0;
        seekBarPanel.setRasio(rasio);
        levelMeterPanel.tickAnimasi(musikService.isSedangDiputar(), musikService.getVolumePersen());
    }

    public void hentikanTimer() {
        if (uiTimer != null) {
            uiTimer.stop();
        }
    }

    private String formatMenitDetik(long totalDetik) {
        long s = Math.max(0L, totalDetik);
        long menit = s / 60L;
        long detik = s % 60L;
        return String.format("%02d:%02d", menit, detik);
    }

    /**
     * Bar progres persegi interaktif (klik untuk melompat ke posisi lagu).
     */
    private class SeekBarPanel extends JPanel {

        private double rasio = 0.0;

        public SeekBarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(200, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Klik untuk menggeser posisi waktu lagu");

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (getWidth() > 0) {
                        double r = (double) e.getX() / (double) getWidth();
                        musikService.aturPosisiRasio(r);
                        perbaruiWaktuDanMeter();
                    }
                }
            });
        }

        public void setRasio(double rasioBaru) {
            this.rasio = Math.max(0.0, Math.min(1.0, rasioBaru));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            int barH = 8;
            int barY = (h - barH) / 2;

            g2.setColor(new Color(230, 225, 215));
            g2.fillRect(0, barY, w, barH);
            g2.setColor(UIStyle.BORDER_LIGHT);
            g2.drawRect(0, barY, w - 1, barH - 1);

            int fillW = (int) Math.round(w * rasio);
            if (fillW > 0) {
                g2.setColor(UIStyle.PRIMARY_GREEN);
                g2.fillRect(1, barY + 1, Math.max(1, fillW - 1), barH - 2);
            }
            g2.dispose();
        }
    }

    /**
     * Indikator Level Audio (VU Meter 14 batang persegi bergaya Hi-Fi klasik).
     */
    private static class LevelMeterPanel extends JPanel {

        private final double[] tinggiBatang = new double[14];
        private int fase = 0;

        public LevelMeterPanel() {
            setOpaque(true);
            setBackground(UIStyle.TABLE_HEADER_BG);
            setBorder(BorderFactory.createLineBorder(UIStyle.BORDER_LIGHT, 1));
            setPreferredSize(new Dimension(136, 44));
        }

        public void tickAnimasi(boolean aktif, int volume) {
            fase++;
            double skalaVol = Math.max(0.15, volume / 100.0);
            for (int i = 0; i < tinggiBatang.length; i++) {
                if (aktif && volume > 0) {
                    double gelombang = 0.38
                            + 0.32 * Math.abs(Math.sin((fase * 0.37) + (i * 0.65)))
                            + 0.25 * Math.abs(Math.cos((fase * 0.21) - (i * 0.4)));
                    double target = Math.min(1.0, gelombang * skalaVol);
                    tinggiBatang[i] = tinggiBatang[i] * 0.45 + target * 0.55;
                } else {
                    tinggiBatang[i] = tinggiBatang[i] * 0.55;
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            int padX = 8;
            int padY = 6;
            int maxBarH = h - (padY * 2);
            int gap = 3;
            int barW = (w - (padX * 2) - (gap * (tinggiBatang.length - 1))) / tinggiBatang.length;

            for (int i = 0; i < tinggiBatang.length; i++) {
                int bx = padX + i * (barW + gap);
                g2.setColor(new Color(224, 219, 209));
                g2.fillRect(bx, padY, barW, maxBarH);

                int valH = (int) Math.round(tinggiBatang[i] * maxBarH);
                if (valH > 1) {
                    g2.setColor(tinggiBatang[i] > 0.82 ? UIStyle.WARNING_AMBER : UIStyle.PRIMARY_GREEN);
                    g2.fillRect(bx, padY + (maxBarH - valH), barW, valH);
                }
            }
            g2.dispose();
        }
    }
}
