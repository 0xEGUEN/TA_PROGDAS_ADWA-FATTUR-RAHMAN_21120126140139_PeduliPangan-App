package pedulipangan.model;

import java.io.File;

/**
 * [MODUL 5 - OOP I: Class, Object, Constructor Overloading & Encapsulation]
 * Model entitas Lagu untuk fitur pemutar musik latar aplikasi PeduliPangan.
 */
public class Lagu {

    public static final String TIPE_BAWAAN_MIDI = "INSTRUMEN BAWAAN";
    public static final String TIPE_FILE_WAV = "AUDIO WAV";
    public static final String TIPE_FILE_MIDI = "AUDIO MIDI";
    public static final String TIPE_FILE_MP3 = "AUDIO MP3";

    private final int kodeBawaan;
    private String judul;
    private String suasana;
    private String tipe;
    private File fileSumber;

    /**
     * Constructor untuk lagu instrumen bawaan aplikasi.
     */
    public Lagu(int kodeBawaan, String judul, String suasana) {
        this.kodeBawaan = kodeBawaan;
        this.judul = judul;
        this.suasana = suasana;
        this.tipe = TIPE_BAWAAN_MIDI;
        this.fileSumber = null;
    }

    /**
     * Constructor untuk lagu eksternal (.mp3, .wav, .mid) dari file komputer pengguna.
     */
    public Lagu(String judul, String suasana, String tipe, File fileSumber) {
        this.kodeBawaan = -1;
        this.judul = judul;
        this.suasana = suasana;
        this.tipe = tipe;
        this.fileSumber = fileSumber;
    }

    public boolean isBawaan() {
        return kodeBawaan >= 0 && fileSumber == null;
    }

    public int getKodeBawaan() {
        return kodeBawaan;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getSuasana() {
        return suasana;
    }

    public void setSuasana(String suasana) {
        this.suasana = suasana;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public File getFileSumber() {
        return fileSumber;
    }

    public void setFileSumber(File fileSumber) {
        this.fileSumber = fileSumber;
    }
}
