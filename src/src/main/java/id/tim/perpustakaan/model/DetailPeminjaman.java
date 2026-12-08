package id.tim.perpustakaan.model;

import java.time.LocalDate;

/** Satu eksemplar buku dalam satu transaksi peminjaman. */
public class DetailPeminjaman {
    public static final String DIPINJAM = "DIPINJAM";
    public static final String DIKEMBALIKAN = "DIKEMBALIKAN";

    private long id;
    private Peminjaman peminjaman;
    private Buku buku;
    private String status = DIPINJAM;
    private LocalDate tanggalKembali;
    private int hariTerlambat;
    private double denda;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Peminjaman getPeminjaman() { return peminjaman; }
    public void setPeminjaman(Peminjaman peminjaman) { this.peminjaman = peminjaman; }
    public Buku getBuku() { return buku; }
    public void setBuku(Buku buku) { this.buku = buku; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(LocalDate tanggalKembali) { this.tanggalKembali = tanggalKembali; }
    public int getHariTerlambat() { return hariTerlambat; }
    public void setHariTerlambat(int hariTerlambat) { this.hariTerlambat = hariTerlambat; }
    public double getDenda() { return denda; }
    public void setDenda(double denda) { this.denda = denda; }
    public boolean isDipinjam() { return DIPINJAM.equals(status); }
}
