package id.tim.perpustakaan.model;

public class KategoriBuku {
    private Long id;
    private String nama;
    private String deskripsi;
    private boolean aktif = true;

    public KategoriBuku() { }
    public KategoriBuku(Long id, String nama, String deskripsi, boolean aktif) {
        this.id = id; this.nama = nama; this.deskripsi = deskripsi; this.aktif = aktif;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override public String toString() { return nama; }
}
