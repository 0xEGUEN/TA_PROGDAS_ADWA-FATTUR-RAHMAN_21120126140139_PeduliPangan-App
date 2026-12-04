package pedulipangan.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;
import javax.sound.midi.MetaEventListener;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Synthesizer;
import javax.sound.midi.Track;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.swing.SwingUtilities;
import pedulipangan.model.Lagu;

/**
 * [MODUL 4 - Function & Method] & [MODUL 3 - Perulangan Bersarang untuk Komposisi Nada]
 * Layanan pemutar musik latar (MusikService) aplikasi PeduliPangan.
 * Mendukung 5 lagu instrumen relaksasi bawaan (Java MIDI Synthesizer),
 * pemutaran file .wav (Java Sound Sampled), .mid/.midi, serta file .mp3 di Windows.
 */
public class MusikService {

    private static final int PPQ = 480;

    private final ArrayList<Lagu> daftarPutar = new ArrayList<>();
    private final ArrayList<Runnable> daftarPendengar = new ArrayList<>();

    private int indeksAktif = 0;
    private boolean sedangDiputar = false;
    private boolean sedangDijeda = false;
    private boolean ulangiSatuLagu = false;
    private int volumePersen = 75; // 0..100

    // Engine MIDI
    private Sequencer midiSequencer;
    private Synthesizer midiSynthesizer;

    // Engine WAV
    private Clip wavClip;
    private long wavPauseMicros = 0L;

    // Engine MP3 (Windows MediaPlayer Bridge)
    private Process mp3Process;
    private BufferedWriter mp3Writer;
    private volatile long mp3PosisiDetik = 0L;
    private volatile long mp3DurasiDetik = 0L;

    public MusikService() {
        muatDaftarLaguAwal();
        pindaiFolderMusikLokal();
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                tutup();
            }
        }, "PeduliPangan-Audio-Shutdown"));
    }

    /**
     * Mengisi 5 trek instrumen bawaan bertema santai untuk menemani operasional kantin.
     */
    private void muatDaftarLaguAwal() {
        daftarPutar.add(new Lagu(0, "Kafe Sore", "Lo-Fi Electric Piano & Nylon Guitar (82 BPM)"));
        daftarPutar.add(new Lagu(1, "Pagi di Kantin", "Acoustic Grand Piano & Strings (90 BPM)"));
        daftarPutar.add(new Lagu(2, "Hujan Tenang", "Vibraphone & Ambient Warm Pad (72 BPM)"));
        daftarPutar.add(new Lagu(3, "Senja Akustik", "Fingerstyle Guitar & Upright Bass (86 BPM)"));
        daftarPutar.add(new Lagu(4, "Fokus Evaluasi", "Minimalist Jazz Study Chords (78 BPM)"));
    }

    /**
     * Memindai folder "music/" di direktori proyek secara otomatis apabila pengguna menaruh file lagu.
     */
    public final void pindaiFolderMusikLokal() {
        File folder = new File("music");
        if (!folder.exists() || !folder.isDirectory()) {
            return;
        }
        File[] files = folder.listFiles();
        if (files == null) {
            return;
        }
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile()) {
                tambahFileLagu(files[i]);
            }
        }
    }

    /**
     * Menambahkan file audio eksternal (.mp3, .wav, .mid, .midi) ke daftar putar.
     */
    public Lagu tambahFileLagu(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return null;
        }
        for (int i = 0; i < daftarPutar.size(); i++) {
            File f = daftarPutar.get(i).getFileSumber();
            if (f != null && f.getAbsolutePath().equalsIgnoreCase(file.getAbsolutePath())) {
                return daftarPutar.get(i);
            }
        }

        String namaFile = file.getName();
        String lower = namaFile.toLowerCase(Locale.ROOT);
        String tipe;
        if (lower.endsWith(".wav")) {
            tipe = Lagu.TIPE_FILE_WAV;
        } else if (lower.endsWith(".mid") || lower.endsWith(".midi")) {
            tipe = Lagu.TIPE_FILE_MIDI;
        } else if (lower.endsWith(".mp3")) {
            tipe = Lagu.TIPE_FILE_MP3;
        } else {
            return null;
        }

        int dotIdx = namaFile.lastIndexOf('.');
        String judulBersih = dotIdx > 0 ? namaFile.substring(0, dotIdx) : namaFile;
        Lagu baru = new Lagu(judulBersih, "Koleksi Lokal (" + file.getName() + ")", tipe, file);
        daftarPutar.add(baru);
        beritahuPendengar();
        return baru;
    }

    public boolean hapusLagu(int index) {
        if (index < 0 || index >= daftarPutar.size()) {
            return false;
        }
        if (daftarPutar.get(index).isBawaan()) {
            return false; // Lagu bawaan tetap dipertahankan
        }
        if (index == indeksAktif) {
            berhenti();
            indeksAktif = 0;
        } else if (index < indeksAktif) {
            indeksAktif--;
        }
        daftarPutar.remove(index);
        beritahuPendengar();
        return true;
    }

    public ArrayList<Lagu> getDaftarPutar() {
        return daftarPutar;
    }

    public int getIndeksAktif() {
        return indeksAktif;
    }

    public Lagu getLaguAktif() {
        if (daftarPutar.isEmpty()) {
            return null;
        }
        if (indeksAktif < 0 || indeksAktif >= daftarPutar.size()) {
            indeksAktif = 0;
        }
        return daftarPutar.get(indeksAktif);
    }

    public boolean isSedangDiputar() {
        return sedangDiputar;
    }

    public boolean isSedangDijeda() {
        return sedangDijeda;
    }

    public boolean isUlangiSatuLagu() {
        return ulangiSatuLagu;
    }

    public void setUlangiSatuLagu(boolean ulangiSatuLagu) {
        this.ulangiSatuLagu = ulangiSatuLagu;
        beritahuPendengar();
    }

    public int getVolumePersen() {
        return volumePersen;
    }

    public void setVolumePersen(int volumeBaru) {
        this.volumePersen = Math.max(0, Math.min(100, volumeBaru));
        terapkanVolumeAktif();
        beritahuPendengar();
    }

    public void tambahPendengarPerubahan(Runnable listener) {
        if (listener != null && !daftarPendengar.contains(listener)) {
            daftarPendengar.add(listener);
        }
    }

    private void beritahuPendengar() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < daftarPendengar.size(); i++) {
                    daftarPendengar.get(i).run();
                }
            }
        });
    }

    /**
     * Memutar lagu berdasarkan indeks pada daftar putar.
     */
    public void putarIndeks(int index) {
        if (daftarPutar.isEmpty()) {
            return;
        }
        if (index < 0 || index >= daftarPutar.size()) {
            index = 0;
        }
        hentikanSemuaEngineInternal();
        this.indeksAktif = index;
        this.sedangDijeda = false;

        Lagu target = daftarPutar.get(indeksAktif);
        boolean sukses;
        if (target.isBawaan()) {
            sukses = mulaiMidiSequence(buatKomposisiBawaan(target.getKodeBawaan()));
        } else if (Lagu.TIPE_FILE_MIDI.equals(target.getTipe())) {
            sukses = mulaiMidiDariFile(target.getFileSumber());
        } else if (Lagu.TIPE_FILE_WAV.equals(target.getTipe())) {
            sukses = mulaiWavDariFile(target.getFileSumber());
        } else {
            sukses = mulaiMp3DariFile(target.getFileSumber());
        }

        this.sedangDiputar = sukses;
        beritahuPendengar();
    }

    /**
     * Toggle Putar / Jeda untuk tombol cepat.
     */
    public void togglePutarJeda() {
        if (sedangDiputar) {
            jeda();
        } else if (sedangDijeda) {
            lanjutkan();
        } else {
            putarIndeks(indeksAktif);
        }
    }

    public void jeda() {
        if (!sedangDiputar) {
            return;
        }
        Lagu aktif = getLaguAktif();
        if (aktif == null) {
            return;
        }
        if (aktif.isBawaan() || Lagu.TIPE_FILE_MIDI.equals(aktif.getTipe())) {
            if (midiSequencer != null && midiSequencer.isRunning()) {
                midiSequencer.stop();
            }
        } else if (Lagu.TIPE_FILE_WAV.equals(aktif.getTipe())) {
            if (wavClip != null && wavClip.isRunning()) {
                wavPauseMicros = wavClip.getMicrosecondPosition();
                wavClip.stop();
            }
        } else if (Lagu.TIPE_FILE_MP3.equals(aktif.getTipe())) {
            kirimPerintahMp3("PAUSE");
        }
        sedangDiputar = false;
        sedangDijeda = true;
        beritahuPendengar();
    }

    public void lanjutkan() {
        if (!sedangDijeda) {
            putarIndeks(indeksAktif);
            return;
        }
        Lagu aktif = getLaguAktif();
        if (aktif == null) {
            return;
        }
        if (aktif.isBawaan() || Lagu.TIPE_FILE_MIDI.equals(aktif.getTipe())) {
            if (midiSequencer != null) {
                midiSequencer.start();
                terapkanVolumeAktif();
                sedangDiputar = true;
                sedangDijeda = false;
            }
        } else if (Lagu.TIPE_FILE_WAV.equals(aktif.getTipe())) {
            if (wavClip != null) {
                wavClip.setMicrosecondPosition(wavPauseMicros);
                wavClip.start();
                terapkanVolumeAktif();
                sedangDiputar = true;
                sedangDijeda = false;
            }
        } else if (Lagu.TIPE_FILE_MP3.equals(aktif.getTipe())) {
            kirimPerintahMp3("PLAY");
            sedangDiputar = true;
            sedangDijeda = false;
        }
        beritahuPendengar();
    }

    public void berhenti() {
        hentikanSemuaEngineInternal();
        sedangDiputar = false;
        sedangDijeda = false;
        beritahuPendengar();
    }

    public void laguBerikutnya() {
        if (daftarPutar.isEmpty()) {
            return;
        }
        int next = (indeksAktif + 1) % daftarPutar.size();
        putarIndeks(next);
    }

    public void laguSebelumnya() {
        if (daftarPutar.isEmpty()) {
            return;
        }
        int prev = (indeksAktif - 1 + daftarPutar.size()) % daftarPutar.size();
        putarIndeks(prev);
    }

    /**
     * Mengatur posisi pemutaran berdasarkan rasio 0.0 s/d 1.0 (Seek Bar).
     */
    public void aturPosisiRasio(double rasio) {
        double r = Math.max(0.0, Math.min(0.99, rasio));
        Lagu aktif = getLaguAktif();
        if (aktif == null) {
            return;
        }
        if ((aktif.isBawaan() || Lagu.TIPE_FILE_MIDI.equals(aktif.getTipe())) && midiSequencer != null) {
            long total = midiSequencer.getMicrosecondLength();
            if (total > 0) {
                midiSequencer.setMicrosecondPosition((long) (total * r));
                terapkanVolumeAktif();
            }
        } else if (Lagu.TIPE_FILE_WAV.equals(aktif.getTipe()) && wavClip != null) {
            long total = wavClip.getMicrosecondLength();
            if (total > 0) {
                long pos = (long) (total * r);
                wavPauseMicros = pos;
                wavClip.setMicrosecondPosition(pos);
            }
        } else if (Lagu.TIPE_FILE_MP3.equals(aktif.getTipe()) && mp3DurasiDetik > 0) {
            long targetSec = (long) (mp3DurasiDetik * r);
            mp3PosisiDetik = targetSec;
            kirimPerintahMp3("SEEK|" + targetSec);
        }
    }

    public long getPosisiDetik() {
        Lagu aktif = getLaguAktif();
        if (aktif == null) {
            return 0L;
        }
        if ((aktif.isBawaan() || Lagu.TIPE_FILE_MIDI.equals(aktif.getTipe())) && midiSequencer != null && midiSequencer.isOpen()) {
            return midiSequencer.getMicrosecondPosition() / 1_000_000L;
        }
        if (Lagu.TIPE_FILE_WAV.equals(aktif.getTipe()) && wavClip != null && wavClip.isOpen()) {
            return wavClip.getMicrosecondPosition() / 1_000_000L;
        }
        if (Lagu.TIPE_FILE_MP3.equals(aktif.getTipe())) {
            return mp3PosisiDetik;
        }
        return 0L;
    }

    public long getDurasiDetik() {
        Lagu aktif = getLaguAktif();
        if (aktif == null) {
            return 0L;
        }
        if ((aktif.isBawaan() || Lagu.TIPE_FILE_MIDI.equals(aktif.getTipe())) && midiSequencer != null && midiSequencer.isOpen()) {
            return Math.max(1L, midiSequencer.getMicrosecondLength() / 1_000_000L);
        }
        if (Lagu.TIPE_FILE_WAV.equals(aktif.getTipe()) && wavClip != null && wavClip.isOpen()) {
            return Math.max(1L, wavClip.getMicrosecondLength() / 1_000_000L);
        }
        if (Lagu.TIPE_FILE_MP3.equals(aktif.getTipe())) {
            return Math.max(1L, mp3DurasiDetik);
        }
        return 0L;
    }

    public void tutup() {
        hentikanSemuaEngineInternal();
        matikanBridgeMp3();
        sedangDiputar = false;
        sedangDijeda = false;
    }

    private void padaAkhirLaguOtomatis() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (!sedangDiputar) {
                    return;
                }
                if (ulangiSatuLagu) {
                    putarIndeks(indeksAktif);
                } else {
                    laguBerikutnya();
                }
            }
        });
    }

    private void hentikanSemuaEngineInternal() {
        if (midiSequencer != null) {
            try {
                if (midiSequencer.isRunning()) {
                    midiSequencer.stop();
                }
                if (midiSequencer.isOpen()) {
                    midiSequencer.close();
                }
            } catch (Exception ignored) {
            }
            midiSequencer = null;
        }
        if (midiSynthesizer != null) {
            try {
                if (midiSynthesizer.isOpen()) {
                    midiSynthesizer.close();
                }
            } catch (Exception ignored) {
            }
            midiSynthesizer = null;
        }
        if (wavClip != null) {
            try {
                wavClip.stop();
                wavClip.close();
            } catch (Exception ignored) {
            }
            wavClip = null;
            wavPauseMicros = 0L;
        }
        kirimPerintahMp3("STOP");
        mp3PosisiDetik = 0L;
    }

    private void terapkanVolumeAktif() {
        // 1. MIDI Synthesizer Channels
        if (midiSynthesizer != null && midiSynthesizer.isOpen()) {
            MidiChannel[] channels = midiSynthesizer.getChannels();
            int midiVol = (int) Math.round((volumePersen / 100.0) * 115.0);
            if (channels != null) {
                for (int i = 0; i < channels.length; i++) {
                    if (channels[i] != null) {
                        channels[i].controlChange(7, midiVol);
                    }
                }
            }
        }
        // 2. WAV Clip Master Gain
        if (wavClip != null && wavClip.isOpen()) {
            try {
                if (wavClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gain = (FloatControl) wavClip.getControl(FloatControl.Type.MASTER_GAIN);
                    if (volumePersen <= 0) {
                        gain.setValue(gain.getMinimum());
                    } else {
                        float db = (float) (20.0 * Math.log10(volumePersen / 100.0));
                        db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
                        gain.setValue(db);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        // 3. MP3 Bridge Volume
        kirimPerintahMp3(String.format(Locale.US, "VOL|%.2f", volumePersen / 100.0));
    }

    // =========================================================================
    // ENGINE 1: JAVA MIDI SYNTHESIZER (LAGU BAWAAN & FILE .MID)
    // =========================================================================

    private boolean mulaiMidiDariFile(File file) {
        try {
            Sequence seq = MidiSystem.getSequence(file);
            return mulaiMidiSequence(seq);
        } catch (Exception e) {
            System.err.println("Gagal membaca file MIDI: " + e.getMessage());
            return false;
        }
    }

    private boolean mulaiMidiSequence(Sequence sequence) {
        if (sequence == null) {
            return false;
        }
        try {
            midiSequencer = MidiSystem.getSequencer(false);
            midiSynthesizer = MidiSystem.getSynthesizer();
            midiSynthesizer.open();
            midiSequencer.open();
            midiSequencer.getTransmitter().setReceiver(midiSynthesizer.getReceiver());
            midiSequencer.setSequence(sequence);

            midiSequencer.addMetaEventListener(new MetaEventListener() {
                @Override
                public void meta(MetaMessage meta) {
                    if (meta.getType() == 47) { // End of Track
                        padaAkhirLaguOtomatis();
                    }
                }
            });

            midiSequencer.start();
            terapkanVolumeAktif();
            return true;
        } catch (Exception e) {
            System.err.println("Gagal menjalankan MIDI Synthesizer: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // ENGINE 2: JAVA SOUND SAMPLED (.WAV)
    // =========================================================================

    private boolean mulaiWavDariFile(File file) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(file);
            wavClip = AudioSystem.getClip();
            wavClip.open(ais);
            terapkanVolumeAktif();
            wavClip.addLineListener(new LineListener() {
                @Override
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP && sedangDiputar) {
                        if (wavClip != null && wavClip.getMicrosecondPosition() >= wavClip.getMicrosecondLength() - 50_000L) {
                            padaAkhirLaguOtomatis();
                        }
                    }
                }
            });
            wavClip.start();
            return true;
        } catch (Exception e) {
            System.err.println("Gagal memutar file WAV: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // ENGINE 3: WINDOWS PRESENTATION-CORE BRIDGE (.MP3)
    // =========================================================================

    private synchronized void pastikanBridgeMp3Aktif() {
        if (mp3Process != null && mp3Process.isAlive() && mp3Writer != null) {
            return;
        }
        try {
            String psScript =
                    "Add-Type -AssemblyName presentationCore; "
                    + "$p = New-Object System.Windows.Media.MediaPlayer; "
                    + "while ($true) { "
                    + "  if ([Console]::In.Peek() -ge 0) { "
                    + "    $line = [Console]::ReadLine(); "
                    + "    if ($null -eq $line -or $line -eq 'EXIT') { $p.Close(); break } "
                    + "    $parts = $line.Split('|', 2); "
                    + "    $cmd = $parts[0]; "
                    + "    if ($cmd -eq 'OPEN') { $p.Open([Uri]::new($parts[1])); $p.Play() } "
                    + "    elseif ($cmd -eq 'PLAY') { $p.Play() } "
                    + "    elseif ($cmd -eq 'PAUSE') { $p.Pause() } "
                    + "    elseif ($cmd -eq 'STOP') { $p.Stop() } "
                    + "    elseif ($cmd -eq 'VOL') { $p.Volume = [double]::Parse($parts[1], [Globalization.CultureInfo]::InvariantCulture) } "
                    + "    elseif ($cmd -eq 'SEEK') { $p.Position = [TimeSpan]::FromSeconds([double]::Parse($parts[1], [Globalization.CultureInfo]::InvariantCulture)) } "
                    + "  } "
                    + "  $pos = [int]$p.Position.TotalSeconds; "
                    + "  $dur = if ($p.NaturalDuration.HasTimeSpan) { [int]$p.NaturalDuration.TimeSpan.TotalSeconds } else { 0 }; "
                    + "  Write-Output ('STAT|' + $pos + '|' + $dur); "
                    + "  Start-Sleep -Milliseconds 350 "
                    + "}";

            ProcessBuilder pb = new ProcessBuilder(
                    "powershell", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", psScript
            );
            pb.redirectErrorStream(true);
            mp3Process = pb.start();
            mp3Writer = new BufferedWriter(new OutputStreamWriter(mp3Process.getOutputStream(), StandardCharsets.UTF_8));

            final BufferedReader reader = new BufferedReader(
                    new InputStreamReader(mp3Process.getInputStream(), StandardCharsets.UTF_8)
            );
            Thread monitorThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("STAT|")) {
                                String[] sp = line.split("\\|");
                                if (sp.length >= 3) {
                                    long pos = Long.parseLong(sp[1].trim());
                                    long dur = Long.parseLong(sp[2].trim());
                                    mp3PosisiDetik = pos;
                                    if (dur > 0) {
                                        mp3DurasiDetik = dur;
                                    }
                                    if (sedangDiputar && dur > 2 && pos >= dur) {
                                        mp3PosisiDetik = 0;
                                        padaAkhirLaguOtomatis();
                                    }
                                }
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }, "PeduliPangan-MP3-Monitor");
            monitorThread.setDaemon(true);
            monitorThread.start();
        } catch (Exception e) {
            System.err.println("Gagal menyiapkan pemutar MP3: " + e.getMessage());
        }
    }

    private boolean mulaiMp3DariFile(File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        pastikanBridgeMp3Aktif();
        if (mp3Writer == null) {
            return false;
        }
        mp3PosisiDetik = 0L;
        mp3DurasiDetik = 180L;
        String uri = file.toURI().toString();
        kirimPerintahMp3(String.format(Locale.US, "VOL|%.2f", volumePersen / 100.0));
        return kirimPerintahMp3("OPEN|" + uri);
    }

    private synchronized boolean kirimPerintahMp3(String cmd) {
        if (mp3Writer == null) {
            return false;
        }
        try {
            mp3Writer.write(cmd);
            mp3Writer.newLine();
            mp3Writer.flush();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private synchronized void matikanBridgeMp3() {
        if (mp3Writer != null) {
            kirimPerintahMp3("EXIT");
            mp3Writer = null;
        }
        if (mp3Process != null) {
            mp3Process.destroy();
            mp3Process = null;
        }
    }

    // =========================================================================
    // KOMPOSISI MUSIK INSTRUMEN BAWAAN (MULTI-TRACK CHILL / LO-FI / AKUSTIK)
    // =========================================================================

    private Sequence buatKomposisiBawaan(int kode) {
        try {
            Sequence seq = new Sequence(Sequence.PPQ, PPQ);
            Track track = seq.createTrack();

            // [MODUL 2 - Switch-Case Pemilihan Komposisi Instrumen]
            switch (kode) {
                case 0: // Kafe Sore: Lo-Fi Rhodes (4), Nylon Guitar (24), Acoustic Bass (32)
                    setTempo(track, 82);
                    siapkanInstrumen(track, 0, 4, 72, 48);   // Electric Piano 1 (Rhodes)
                    siapkanInstrumen(track, 1, 24, 62, 80);  // Acoustic Guitar (Nylon)
                    siapkanInstrumen(track, 2, 32, 68, 64);  // Acoustic Bass
                    susunTrekLoFiKafe(track);
                    break;

                case 1: // Pagi di Kantin: Grand Piano (0), Warm Strings Pad (89), Bass (32)
                    setTempo(track, 90);
                    siapkanInstrumen(track, 0, 0, 70, 56);   // Acoustic Grand Piano
                    siapkanInstrumen(track, 1, 89, 44, 72);  // Warm Pad
                    siapkanInstrumen(track, 2, 32, 64, 64);  // Acoustic Bass
                    susunTrekPagiKantin(track);
                    break;

                case 2: // Hujan Tenang: Vibraphone (11), Warm Pad (89), Electric Piano (4)
                    setTempo(track, 72);
                    siapkanInstrumen(track, 0, 11, 66, 52);  // Vibraphone
                    siapkanInstrumen(track, 1, 89, 46, 76);  // Warm Pad
                    siapkanInstrumen(track, 2, 4, 54, 64);   // Soft Rhodes
                    susunTrekHujanTenang(track);
                    break;

                case 3: // Senja Akustik: Nylon Guitar (24), Steel Guitar (25), Upright Bass (32)
                    setTempo(track, 86);
                    siapkanInstrumen(track, 0, 24, 72, 50);  // Nylon Guitar
                    siapkanInstrumen(track, 1, 11, 50, 78);  // Soft Vibraphone Bells
                    siapkanInstrumen(track, 2, 32, 66, 64);  // Upright Bass
                    susunTrekSenjaAkustik(track);
                    break;

                default: // Fokus Evaluasi: Jazz Rhodes (4), Vibraphone (11), Bass (32)
                    setTempo(track, 78);
                    siapkanInstrumen(track, 0, 4, 70, 54);   // Rhodes
                    siapkanInstrumen(track, 1, 11, 56, 74);  // Vibraphone
                    siapkanInstrumen(track, 2, 32, 65, 64);  // Bass
                    susunTrekFokusEvaluasi(track);
                    break;
            }
            return seq;
        } catch (Exception e) {
            System.err.println("Gagal menyusun komposisi bawaan: " + e.getMessage());
            return null;
        }
    }

    private void susunTrekLoFiKafe(Track t) throws Exception {
        // [MODUL 1 - Array 2D Progresi Akor Jazz Maj7 / m7]
        // Fmaj7 -> Em7 -> Dm7 -> Cmaj7
        int[][] chords = {
            {65, 69, 72, 76}, // Fmaj7
            {64, 67, 71, 74}, // Em7
            {62, 65, 69, 72}, // Dm7
            {60, 64, 67, 71}  // Cmaj7
        };
        int[] bassNotes = {41, 40, 38, 36};
        int[][] melodies = {
            {76, 74, 72, 69, 72, 74, 76, 72},
            {74, 71, 67, 71, 74, 76, 74, 71},
            {72, 69, 65, 69, 72, 74, 72, 69},
            {71, 67, 64, 67, 71, 72, 71, 67}
        };

        long barTicks = PPQ * 4L;
        int totalPutaran = 6; // 24 bar (~1 menit 15 detik, mulus berulang)
        for (int loop = 0; loop < totalPutaran; loop++) {
            for (int b = 0; b < 4; b++) {
                long start = (loop * 4L + b) * barTicks;
                tambahAkorArpeggio(t, 0, chords[b], start, barTicks - 60, 54, 18);
                tambahNada(t, 2, bassNotes[b], start, PPQ * 2L - 40, 60);
                tambahNada(t, 2, bassNotes[b] + 7, start + PPQ * 2L, PPQ * 2L - 40, 52);

                // Petikan gitar lembut di ketukan sela
                int[] mel = melodies[b];
                for (int m = 0; m < mel.length; m++) {
                    if (loop % 2 == 0 || m % 2 == 0) {
                        tambahNada(t, 1, mel[m], start + m * (PPQ / 2L), (PPQ / 2L) - 30, 48 + (m % 3) * 4);
                    }
                }

                // Ketukan brush & hi-hat sangat lembut (Channel 9)
                for (int beat = 0; beat < 4; beat++) {
                    long bt = start + beat * PPQ;
                    tambahNada(t, 9, 42, bt, 80, 28); // Closed Hi-Hat lembut
                    tambahNada(t, 9, 42, bt + PPQ / 2L, 60, 20);
                    if (beat == 0) {
                        tambahNada(t, 9, 36, bt, 100, 34); // Soft Kick
                    } else if (beat == 1 || beat == 3) {
                        tambahNada(t, 9, 37, bt, 90, 30); // Side-stick lembut
                    }
                }
            }
        }
    }

    private void susunTrekPagiKantin(Track t) throws Exception {
        // Cmaj7 -> G/B -> Am7 -> Fmaj7
        int[][] chords = {
            {60, 64, 67, 71},
            {59, 62, 67, 71},
            {57, 60, 64, 67},
            {53, 57, 60, 64}
        };
        int[] bass = {48, 47, 45, 41};
        int[][] pianoMel = {
            {72, 74, 76, 79, 76, 74, 72, 71},
            {71, 74, 79, 76, 74, 71, 67, 71},
            {69, 72, 76, 74, 72, 69, 67, 64},
            {65, 69, 72, 76, 74, 72, 69, 67}
        };

        long barTicks = PPQ * 4L;
        for (int loop = 0; loop < 6; loop++) {
            for (int b = 0; b < 4; b++) {
                long start = (loop * 4L + b) * barTicks;
                tambahAkorArpeggio(t, 1, chords[b], start, barTicks - 40, 38, 0);
                tambahAkorArpeggio(t, 0, chords[b], start, PPQ * 2L, 50, 24);
                tambahAkorArpeggio(t, 0, chords[b], start + PPQ * 2L, PPQ * 2L - 40, 46, 24);
                tambahNada(t, 2, bass[b], start, barTicks - 80, 56);

                for (int i = 0; i < 8; i++) {
                    if (i != 3 || loop % 2 == 1) {
                        tambahNada(t, 0, pianoMel[b][i], start + i * (PPQ / 2L), (PPQ / 2L) - 20, 56);
                    }
                }
            }
        }
    }

    private void susunTrekHujanTenang(Track t) throws Exception {
        // Dmaj7 -> Bm7 -> Gmaj7 -> A6
        int[][] chords = {
            {62, 66, 69, 73},
            {59, 62, 66, 69},
            {55, 59, 62, 66},
            {57, 61, 64, 66}
        };
        int[][] bells = {
            {74, 78, 81, 78},
            {73, 74, 78, 74},
            {71, 74, 78, 74},
            {69, 73, 76, 73}
        };

        long barTicks = PPQ * 4L;
        for (int loop = 0; loop < 5; loop++) {
            for (int b = 0; b < 4; b++) {
                long start = (loop * 4L + b) * barTicks;
                tambahAkorArpeggio(t, 1, chords[b], start, barTicks - 20, 42, 0);
                tambahAkorArpeggio(t, 2, chords[b], start, barTicks - 80, 46, 30);
                for (int i = 0; i < 4; i++) {
                    tambahNada(t, 0, bells[b][i], start + i * PPQ, PPQ - 30, 50);
                }
            }
        }
    }

    private void susunTrekSenjaAkustik(Track t) throws Exception {
        // Gmaj7 -> Em7 -> Cmaj7 -> D6
        int[][] arp = {
            {55, 59, 62, 66, 71, 66, 62, 59},
            {52, 55, 59, 62, 67, 62, 59, 55},
            {48, 52, 55, 59, 64, 59, 55, 52},
            {50, 54, 57, 62, 66, 62, 57, 54}
        };
        int[] bass = {43, 40, 36, 38};

        long barTicks = PPQ * 4L;
        for (int loop = 0; loop < 6; loop++) {
            for (int b = 0; b < 4; b++) {
                long start = (loop * 4L + b) * barTicks;
                tambahNada(t, 2, bass[b], start, barTicks - 60, 58);
                for (int i = 0; i < 8; i++) {
                    tambahNada(t, 0, arp[b][i], start + i * (PPQ / 2L), PPQ - 40, 54 + (i % 2) * 5);
                }
                if (loop % 2 == 1) {
                    tambahNada(t, 1, arp[b][4] + 12, start + PPQ, PPQ * 2L, 42);
                }
            }
        }
    }

    private void susunTrekFokusEvaluasi(Track t) throws Exception {
        // Am9 -> Dm9 -> G13 -> Cmaj9
        int[][] chords = {
            {57, 60, 64, 67, 71},
            {62, 65, 69, 72, 76},
            {55, 59, 64, 65, 71},
            {60, 64, 67, 71, 74}
        };
        int[] bass = {45, 38, 43, 36};

        long barTicks = PPQ * 4L;
        for (int loop = 0; loop < 6; loop++) {
            for (int b = 0; b < 4; b++) {
                long start = (loop * 4L + b) * barTicks;
                tambahAkorArpeggio(t, 0, chords[b], start, PPQ * 2L - 30, 52, 16);
                tambahAkorArpeggio(t, 0, chords[b], start + PPQ * 2L + (PPQ / 2L), PPQ + (PPQ / 2L) - 30, 48, 16);
                tambahNada(t, 2, bass[b], start, PPQ * 2L, 58);
                tambahNada(t, 2, bass[b], start + PPQ * 2L + (PPQ / 2L), PPQ, 52);

                tambahNada(t, 1, chords[b][4], start + PPQ, PPQ, 46);
                tambahNada(t, 1, chords[b][3], start + PPQ * 3L, PPQ - 40, 44);

                for (int beat = 0; beat < 4; beat++) {
                    tambahNada(t, 9, 42, start + beat * PPQ, 70, 24);
                    if (beat == 2) {
                        tambahNada(t, 9, 37, start + beat * PPQ, 80, 28);
                    }
                }
            }
        }
    }

    private void setTempo(Track track, int bpm) throws Exception {
        int mpqn = 60_000_000 / bpm;
        MetaMessage meta = new MetaMessage();
        byte[] data = new byte[]{
            (byte) ((mpqn >> 16) & 0xFF),
            (byte) ((mpqn >> 8) & 0xFF),
            (byte) (mpqn & 0xFF)
        };
        meta.setMessage(0x51, data, 3);
        track.add(new MidiEvent(meta, 0));
    }

    private void siapkanInstrumen(Track track, int channel, int program, int reverb, int pan) throws Exception {
        ShortMessage prog = new ShortMessage();
        prog.setMessage(ShortMessage.PROGRAM_CHANGE, channel, program, 0);
        track.add(new MidiEvent(prog, 0));

        ShortMessage rev = new ShortMessage();
        rev.setMessage(ShortMessage.CONTROL_CHANGE, channel, 91, reverb);
        track.add(new MidiEvent(rev, 0));

        ShortMessage panMsg = new ShortMessage();
        panMsg.setMessage(ShortMessage.CONTROL_CHANGE, channel, 10, pan);
        track.add(new MidiEvent(panMsg, 0));
    }

    private void tambahAkorArpeggio(Track track, int channel, int[] notes, long startTick, long duration, int velocity, int rollStep) throws Exception {
        for (int i = 0; i < notes.length; i++) {
            long offset = i * (long) rollStep;
            tambahNada(track, channel, notes[i], startTick + offset, Math.max(60L, duration - offset), velocity);
        }
    }

    private void tambahNada(Track track, int channel, int pitch, long startTick, long duration, int velocity) throws Exception {
        ShortMessage on = new ShortMessage();
        on.setMessage(ShortMessage.NOTE_ON, channel, pitch, Math.max(1, Math.min(127, velocity)));
        track.add(new MidiEvent(on, startTick));

        ShortMessage off = new ShortMessage();
        off.setMessage(ShortMessage.NOTE_OFF, channel, pitch, 0);
        track.add(new MidiEvent(off, startTick + Math.max(20L, duration)));
    }
}
