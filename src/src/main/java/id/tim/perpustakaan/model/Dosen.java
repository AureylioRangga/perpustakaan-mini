package id.tim.perpustakaan.model;

public class Dosen extends Anggota {
    public static final int BATAS_PINJAM = 5;
    public static final int LAMA_PINJAM = 14;
    public static final double DENDA_PER_HARI = 500;

    public Dosen(String noKtm, String nama) { super(noKtm, nama); }

    @Override public String getJenis() { return "Dosen"; }
    @Override public int getBatasPinjam() { return BATAS_PINJAM; }
    @Override public int getLamaPinjam() { return LAMA_PINJAM; }
    @Override public double getDendaPerHari() { return DENDA_PER_HARI; }
}
