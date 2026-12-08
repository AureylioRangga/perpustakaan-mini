package id.tim.perpustakaan.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Header transaksi peminjaman: satu anggota, banyak detail. */
public class Peminjaman {
    public static final String AKTIF = "AKTIF";
    public static final String SELESAI = "SELESAI";

    private long id;
    private Anggota anggota;
    private LocalDate tanggalPinjam;
    private LocalDate batasKembali;
    private String status = AKTIF;
    private String catatan;
    private final List<DetailPeminjaman> details = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Anggota getAnggota() { return anggota; }
    public void setAnggota(Anggota anggota) { this.anggota = anggota; }
    public LocalDate getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(LocalDate tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }
    public LocalDate getBatasKembali() { return batasKembali; }
    public void setBatasKembali(LocalDate batasKembali) { this.batasKembali = batasKembali; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public List<DetailPeminjaman> getDetails() { return details; }

    public void tambahDetail(DetailPeminjaman d) {
        d.setPeminjaman(this);
        details.add(d);
    }
}
