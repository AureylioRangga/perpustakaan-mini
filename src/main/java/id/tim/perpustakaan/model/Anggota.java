package id.tim.perpustakaan.model;

/** Kelas induk abstrak: inti polymorphism. Aturan batas pinjam, lama pinjam, dan denda ada di subclass. */
public abstract class Anggota {
    public static final String STATUS_AKTIF = "AKTIF";
    public static final String STATUS_NONAKTIF = "NONAKTIF";

    private final String noKtm;
    private String nama;
    private String status = STATUS_AKTIF;

    protected Anggota(String noKtm, String nama) {
        this.noKtm = noKtm;
        this.nama = nama;
    }

    public String getNoKtm() { return noKtm; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isAktif() { return STATUS_AKTIF.equals(status); }

    public abstract String getJenis();
    public abstract int getBatasPinjam();
    public abstract int getLamaPinjam();
    /** Tarif denda per hari milik jenis anggota ini. */
    public abstract double getDendaPerHari();

    /** Denda = hari terlambat x tarif per hari milik objek anggota (tanpa if-else per jenis). */
    public double hitungDenda(int hariTerlambat) {
        return Math.max(0, hariTerlambat) * getDendaPerHari();
    }

    @Override
    public String toString() {
        return noKtm + " - " + nama + " (" + getJenis() + ")";
    }
}
