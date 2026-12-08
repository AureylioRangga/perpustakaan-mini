package id.tim.perpustakaan.factory;

import id.tim.perpustakaan.model.Anggota;
import id.tim.perpustakaan.model.Dosen;
import id.tim.perpustakaan.model.Mahasiswa;

/** Satu-satunya tempat percabangan jenis anggota (kolom jenis di database -> subclass). */
public class AnggotaFactory {

    public Anggota buat(String jenis, String nama, String noKtm) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis anggota wajib dipilih.");
        }
        switch (jenis.trim().toLowerCase()) {
            case "mahasiswa": return new Mahasiswa(noKtm, nama);
            case "dosen": return new Dosen(noKtm, nama);
            default: throw new IllegalArgumentException("Jenis anggota tidak dikenal: " + jenis);
        }
    }

    public Anggota buat(String jenis, String nama, String noKtm, String status) {
        Anggota a = buat(jenis, nama, noKtm);
        if (status != null) {
            a.setStatus(status);
        }
        return a;
    }
}
