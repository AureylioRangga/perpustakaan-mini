package id.tim.perpustakaan.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import id.tim.perpustakaan.factory.AnggotaFactory;
import id.tim.perpustakaan.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Uji acceptance (AT-03 s.d. AT-22) terhadap PostgreSQL sungguhan. HANYA berjalan jika RUN_DB_TESTS=true
 * dan DB_URL/DB_USERNAME/DB_PASSWORD menunjuk ke database KOSONG khusus uji (skema sudah dimuat),
 * karena uji ini menambah data. Lihat README.
 */
class PerpustakaanServiceDbTest {
    static void cek(String nama, boolean kondisi) { assertTrue(kondisi, nama); }
    static String galat(Runnable r) { try { r.run(); return null; } catch (LayananException e) { return e.getMessage(); } }

    static class Jam extends Clock {
        Instant now = LocalDate.of(2026, 11, 27).atStartOfDay(ZoneId.of("UTC")).toInstant();
        public ZoneId getZone() { return ZoneId.of("UTC"); }
        public Clock withZone(ZoneId z) { return this; }
        public Instant instant() { return now; }
        void hari(int n) { now = now.plus(Duration.ofDays(n)); }
    }

    static Buku buku(String kode, String judul, int stok) {
        Buku b = new Buku(); b.setKode(kode); b.setJudul(judul); b.setPenulis("Penulis"); b.setStokTotal(stok); b.setIdKategori(2L); return b;
    }
    static int tersedia(PerpustakaanService s, String kode) { return s.cariBuku(kode).get(0).getStokTersedia(); }

    @Test
    @EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
    void skenarioAcceptance() throws Exception {
        Jam jam = new Jam();
        PerpustakaanService s = new PerpustakaanService(jam);
        DashboardService dash = new DashboardService(jam);
        AnggotaFactory f = new AnggotaFactory();
        s.cekKoneksi();

        s.simpanAnggota(f.buat("Mahasiswa", "Rina", "20001"));
        s.simpanAnggota(f.buat("Dosen", "Budi", "10001"));
        cek("AT-03 anggota tersimpan", s.daftarAnggota("rina").size() == 1);
        cek("AT-04 KTM duplikat ditolak", galat(() -> s.simpanAnggota(f.buat("Dosen", "Palsu", "20001"))) != null);
        cek("AT-04 data awal tidak tertimpa", s.cariAnggota("20001").getNama().equals("Rina") && s.cariAnggota("20001") instanceof Mahasiswa);
        cek("validasi KTM kosong", galat(() -> s.simpanAnggota(f.buat("Dosen", "X", " "))) != null);

        for (int i = 1; i <= 8; i++) s.simpanBuku(buku("B0" + i, "Buku " + i, i == 8 ? 0 : 2));
        s.simpanBuku(buku("B09", "Buku Sembilan", 10));
        cek("AT-05 stok tersedia = total", tersedia(s, "B01") == 2);
        cek("kode buku duplikat ditolak", galat(() -> s.simpanBuku(buku("b01", "Lain", 1))) != null);
        long id1 = s.cariBuku("B01").get(0).getId(), id2 = s.cariBuku("B02").get(0).getId(),
             id3 = s.cariBuku("B03").get(0).getId(), id4 = s.cariBuku("B04").get(0).getId(),
             id8 = s.cariBuku("B08").get(0).getId(), id9 = s.cariBuku("B09").get(0).getId();

        Peminjaman p = s.pinjam("20001", List.of(id1, id2, id3));
        cek("AT-06 due date +7 hari", p.getBatasKembali().equals(LocalDate.of(2026, 12, 4)) && p.getDetails().size() == 3);
        cek("AT-06 stok berkurang", tersedia(s, "B01") == 1 && tersedia(s, "B02") == 1);
        String m = galat(() -> s.pinjam("20001", List.of(id4)));
        cek("AT-07 mahasiswa eksemplar ke-4 ditolak", m != null && m.contains("3"));
        cek("AT-07 stok tidak berubah", tersedia(s, "B04") == 2);
        cek("AT-10 stok habis ditolak", galat(() -> s.pinjam("10001", List.of(id8))) != null);
        Peminjaman pd = s.pinjam("10001", List.of(id9, id9, id9, id9, id9));
        cek("AT-08 dosen 5 eksemplar, due +14", pd.getBatasKembali().equals(LocalDate.of(2026, 12, 11)) && tersedia(s, "B09") == 5);
        cek("AT-09 dosen ke-6 ditolak", galat(() -> s.pinjam("10001", List.of(id4))) != null);
        cek("stok > tersedia dalam satu transaksi ditolak & rollback", galat(() -> s.pinjam("20001", List.of(id1, id1))) != null && tersedia(s, "B01") == 1);
        cek("jenis tidak boleh diubah saat ada pinjaman", galat(() -> s.ubahAnggota(f.buat("Dosen", "Rina", "20001"))) != null);
        Anggota nonaktif = f.buat("Mahasiswa", "Rina", "20001", "NONAKTIF");
        cek("nonaktif ditolak saat ada pinjaman", galat(() -> s.ubahAnggota(nonaktif)) != null);
        Buku kecil = s.cariBuku("B01").get(0); kecil.setStokTotal(0);
        cek("AT-22 stok total < dipinjam ditolak", galat(() -> s.simpanBuku(kecil)) != null);

        // pengembalian
        jam.hari(10); // hari ke-10: mahasiswa due +7 -> terlambat 3 hari; dosen due +14 -> tepat waktu
        long d1 = p.getDetails().get(0).getId(), d2 = p.getDetails().get(1).getId(), d3 = p.getDetails().get(2).getId();
        DetailPeminjaman r = s.kembalikan(d1);
        cek("AT-11 denda mahasiswa 3 hari = 3000", r.getHariTerlambat() == 3 && r.getDenda() == 3000.0);
        cek("AT-16 stok +1", tersedia(s, "B01") == 2);
        cek("AT-14 header tetap AKTIF (parsial)", s.cariRiwayat(new FilterRiwayat().setAnggota("20001")).get(0).getStatus().equals("AKTIF"));
        cek("AT-15 pengembalian ganda ditolak", galat(() -> s.kembalikan(d1)) != null && tersedia(s, "B01") == 2);
        DetailPeminjaman rd = s.kembalikan(pd.getDetails().get(0).getId());
        cek("AT-13 tepat waktu denda 0", rd.getHariTerlambat() == 0 && rd.getDenda() == 0.0);
        jam.hari(4); // hari ke-14: dosen item lain terlambat 0 -> due +14 = hari 14 -> tepat; naikkan 4 lagi
        jam.hari(4); // hari 18 -> dosen terlambat 4 hari
        DetailPeminjaman rd2 = s.kembalikan(pd.getDetails().get(1).getId());
        cek("AT-12 denda dosen 4 hari = 2000", rd2.getHariTerlambat() == 4 && rd2.getDenda() == 2000.0);
        s.kembalikan(d2); s.kembalikan(d3);
        cek("header SELESAI setelah semua kembali", s.cariRiwayat(new FilterRiwayat().setAnggota("20001")).get(0).getStatus().equals("SELESAI"));

        // dashboard
        DashboardSummary ds = dash.ambilRingkasan();
        cek("AT-18 denda tercatat = 3000+0+2000+(d2,d3 mahasiswa 11 hari)", ds.getTotalDendaTercatat() == 3000 + 2000 + 11000 * 2);
        cek("dashboard: terlambat dosen 3 item aktif", ds.getBukuTerlambat() == 3 && ds.getPotensiDendaTerlambat() == 3 * 4 * 500.0);
        cek("dashboard: transaksi aktif = 1", ds.getTransaksiAktif() == 1);

        // riwayat & filter
        cek("AT-17 filter status DIKEMBALIKAN", s.cariRiwayat(new FilterRiwayat().setStatus("DIKEMBALIKAN")).stream().mapToInt(x -> x.getDetails().size()).sum() == 5);
        cek("AT-17 filter judul+terlambat", s.cariRiwayat(new FilterRiwayat().setBuku("sembilan").setStatus("TERLAMBAT")).get(0).getDetails().size() == 3);
        cek("AT-17 filter tanggal di luar rentang", s.cariRiwayat(new FilterRiwayat().setTanggalDari(LocalDate.of(2027, 1, 1))).isEmpty());
        Path csv = Files.createTempFile("riwayat", ".csv");
        int n = s.eksporRiwayatCsv(new FilterRiwayat().setAnggota("10001"), csv);
        cek("AT-21 CSV baris sesuai filter", n == 5 && Files.readAllLines(csv).size() == 6);

        // anggota nonaktif setelah semua dikembalikan
        s.ubahAnggota(f.buat("Mahasiswa", "Rina A", "20001", "NONAKTIF"));
        cek("nonaktif diterima setelah semua kembali", !s.cariAnggota("20001").isAktif() && s.cariAnggota("20001").getNama().equals("Rina A"));
        cek("anggota nonaktif tidak bisa pinjam", galat(() -> s.pinjam("20001", List.of(id4))) != null);

        // concurrency: dua thread mengembalikan item yang sama
        Peminjaman pc = s.pinjam("10001", List.of(id4));
        long dc = pc.getDetails().get(0).getId();
        ExecutorService ex = Executors.newFixedThreadPool(2);
        Callable<String> tugas = () -> { try { s.kembalikan(dc); return "ok"; } catch (LayananException e) { return "ditolak"; } };
        List<Future<String>> hasil = ex.invokeAll(List.of(tugas, tugas));
        List<String> h = new ArrayList<>(); for (Future<String> fu : hasil) h.add(fu.get());
        ex.shutdown();
        Collections.sort(h);
        cek("concurrency: tepat satu pengembalian berhasil " + h, h.equals(List.of("ditolak", "ok")) && tersedia(s, "B04") == 2);

        // arsip buku
        s.ubahStatusBuku(id4, false);
        cek("arsip buku -> hilang dari cariBukuAktif", s.cariBukuAktif("B04").isEmpty() && s.cariBuku("B04").size() == 1);

    }
}
