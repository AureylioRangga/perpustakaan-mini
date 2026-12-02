package id.tim.perpustakaan.model;

import java.time.LocalDate;

/** Kriteria pencarian riwayat. Field null/kosong berarti tidak difilter. */
public class FilterRiwayat {
    /** Nilai status khusus: item dipinjam yang sudah lewat batas kembali. */
    public static final String TERLAMBAT = "TERLAMBAT";

    private LocalDate tanggalDari;
    private LocalDate tanggalSampai;
    private String anggota;   // KTM atau nama
    private String buku;      // kode atau judul
    private String status;    // DIPINJAM | DIKEMBALIKAN | TERLAMBAT

    public LocalDate getTanggalDari() { return tanggalDari; }
    public FilterRiwayat setTanggalDari(LocalDate v) { this.tanggalDari = v; return this; }
    public LocalDate getTanggalSampai() { return tanggalSampai; }
    public FilterRiwayat setTanggalSampai(LocalDate v) { this.tanggalSampai = v; return this; }
    public String getAnggota() { return anggota; }
    public FilterRiwayat setAnggota(String v) { this.anggota = v; return this; }
    public String getBuku() { return buku; }
    public FilterRiwayat setBuku(String v) { this.buku = v; return this; }
    public String getStatus() { return status; }
    public FilterRiwayat setStatus(String v) { this.status = v; return this; }
}
