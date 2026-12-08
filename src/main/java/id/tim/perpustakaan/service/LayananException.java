package id.tim.perpustakaan.service;

/** Kesalahan yang pesannya aman dan ramah untuk ditampilkan langsung ke petugas. */
public class LayananException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public LayananException(String pesan) {
        super(pesan);
    }

    public LayananException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
