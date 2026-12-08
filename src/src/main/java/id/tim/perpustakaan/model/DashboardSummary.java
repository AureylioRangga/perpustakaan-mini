package id.tim.perpustakaan.model;

public class DashboardSummary {
    private int totalJudul;
    private int totalEksemplar;
    private int stokTersedia;
    private int anggotaAktif;
    private int transaksiAktif;
    private int bukuTerlambat;
    private double totalDendaTercatat;
    private double potensiDendaTerlambat;

    public int getTotalJudul() { return totalJudul; }
    public void setTotalJudul(int v) { this.totalJudul = v; }
    public int getTotalEksemplar() { return totalEksemplar; }
    public void setTotalEksemplar(int v) { this.totalEksemplar = v; }
    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int v) { this.stokTersedia = v; }
    public int getAnggotaAktif() { return anggotaAktif; }
    public void setAnggotaAktif(int v) { this.anggotaAktif = v; }
    public int getTransaksiAktif() { return transaksiAktif; }
    public void setTransaksiAktif(int v) { this.transaksiAktif = v; }
    public int getBukuTerlambat() { return bukuTerlambat; }
    public void setBukuTerlambat(int v) { this.bukuTerlambat = v; }
    public double getTotalDendaTercatat() { return totalDendaTercatat; }
    public void setTotalDendaTercatat(double v) { this.totalDendaTercatat = v; }
    /** Estimasi denda item yang masih terlambat dan belum kembali (belum tercatat di database). */
    public double getPotensiDendaTerlambat() { return potensiDendaTerlambat; }
    public void setPotensiDendaTerlambat(double v) { this.potensiDendaTerlambat = v; }
}
