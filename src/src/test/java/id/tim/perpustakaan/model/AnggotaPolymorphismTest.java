package id.tim.perpustakaan.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import id.tim.perpustakaan.factory.AnggotaFactory;
import org.junit.jupiter.api.Test;

/** Menguji polymorphism: semua pemanggilan lewat referensi bertipe Anggota. */
class AnggotaPolymorphismTest {
    private final AnggotaFactory factory = new AnggotaFactory();

    @Test
    void mahasiswaMengikutiAturanMahasiswa() {
        Anggota a = factory.buat("Mahasiswa", "Rina", "20001");
        assertEquals(3, a.getBatasPinjam());
        assertEquals(7, a.getLamaPinjam());
        assertEquals(3000, a.hitungDenda(3));      // AT-11
    }

    @Test
    void dosenMengikutiAturanDosen() {
        Anggota a = factory.buat("Dosen", "Budi", "10001");
        assertEquals(5, a.getBatasPinjam());
        assertEquals(14, a.getLamaPinjam());
        assertEquals(2000, a.hitungDenda(4));      // AT-12
    }

    @Test
    void tepatWaktuDendaNol() {
        assertEquals(0, factory.buat("Mahasiswa", "Rina", "20001").hitungDenda(0));
        assertEquals(0, factory.buat("Dosen", "Budi", "10001").hitungDenda(0));   // AT-13
    }

    @Test
    void hariNegatifTidakMenghasilkanDenda() {
        assertEquals(0, factory.buat("Dosen", "Budi", "10001").hitungDenda(-5));
    }

    @Test
    void factoryMembentukSubclassYangTepat() {
        assertInstanceOf(Mahasiswa.class, factory.buat("mahasiswa", "A", "1"));
        assertInstanceOf(Dosen.class, factory.buat("DOSEN", "B", "2"));
        assertThrows(IllegalArgumentException.class, () -> factory.buat("Staf", "C", "3"));
        assertThrows(IllegalArgumentException.class, () -> factory.buat(null, "C", "3"));
    }

    @Test
    void statusDariDatabaseDibawaOlehFactory() {
        Anggota a = factory.buat("Dosen", "Budi", "10001", Anggota.STATUS_NONAKTIF);
        assertEquals(false, a.isAktif());
    }
}
