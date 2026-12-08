package id.tim.perpustakaan.model;

public class Mahasiswa extends Anggota {
    public static final int BATAS_PINJAM = 3;
    public static final int LAMA_PINJAM = 7;
    public static final double DENDA_PER_HARI = 1000;

    public Mahasiswa(String noKtm, String nama) { super(noKtm, nama); }

    @Override public String getJenis() { return "Mahasiswa"; }
    @Override public int getBatasPinjam() { return BATAS_PINJAM; }
    @Override public int getLamaPinjam() { return LAMA_PINJAM; }
    @Override public double getDendaPerHari() { return DENDA_PER_HARI; }
}
