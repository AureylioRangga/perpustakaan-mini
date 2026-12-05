package id.tim.perpustakaan.service;

import id.tim.perpustakaan.config.DatabaseConnection;
import id.tim.perpustakaan.dao.AnggotaDAO;
import id.tim.perpustakaan.dao.BukuDAO;
import id.tim.perpustakaan.dao.KategoriDAO;
import id.tim.perpustakaan.dao.PeminjamanDAO;
import id.tim.perpustakaan.model.Anggota;
import id.tim.perpustakaan.model.Buku;
import id.tim.perpustakaan.model.DashboardSummary;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.FilterRiwayat;
import id.tim.perpustakaan.model.KategoriBuku;
import id.tim.perpustakaan.model.Peminjaman;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Aturan bisnis perpustakaan. Operasi multi-tabel memakai satu koneksi dan satu transaksi.
 * Batas pinjam, lama pinjam, dan denda selalu dibaca dari objek Anggota (polymorphism).
 */
public class PerpustakaanService extends BaseService {
    private static final int BATAS_RIWAYAT_TAMPIL = 1000;
    private static final int BATAS_RIWAYAT_EKSPOR = 100000;

    private final AnggotaDAO anggotaDAO = new AnggotaDAO();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final KategoriDAO kategoriDAO = new KategoriDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();
    private final DashboardService dashboardService;

    public PerpustakaanService() {
        this(Clock.systemDefaultZone());
    }

    /** Clock dapat disuntikkan untuk pengujian (tanggal simulasi). */
    public PerpustakaanService(Clock clock) {
        super(clock);
        this.dashboardService = new DashboardService(clock);
    }

    public void cekKoneksi() {
        try {
            DatabaseConnection.validasi();
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    // ------------------------------------------------------------------ anggota

    /** Mengembalikan null jika tidak ditemukan. */
    public Anggota cariAnggota(String noKtm) {
        return baca(c -> anggotaDAO.findByKtm(c, noKtm == null ? "" : noKtm.trim(), false));
    }

    public List<Anggota> daftarAnggota(String kataKunci) {
        return baca(c -> anggotaDAO.cari(c, kataKunci));
    }

    public int jumlahPinjamanAktif(String noKtm) {
        return baca(c -> anggotaDAO.hitungPinjamanAktif(c, noKtm));
    }

    /** Menambah anggota baru; KTM duplikat ditolak dan data lama tidak tertimpa. */
    public void simpanAnggota(Anggota anggota) {
        validasiAnggota(anggota);
        tulis(c -> {
            if (anggotaDAO.findByKtm(c, anggota.getNoKtm(), true) != null) {
                throw new LayananException("Nomor KTM " + anggota.getNoKtm() + " sudah terdaftar.");
            }
            anggotaDAO.insert(c, anggota);
            return null;
        });
    }

    /** Mengubah nama/jenis/status. Jenis dan status tidak boleh berubah selama masih ada pinjaman aktif. */
    public void ubahAnggota(Anggota anggota) {
        validasiAnggota(anggota);
        tulis(c -> {
            Anggota lama = anggotaDAO.findByKtm(c, anggota.getNoKtm(), true);
            if (lama == null) {
                throw new LayananException("Anggota dengan KTM " + anggota.getNoKtm() + " tidak ditemukan.");
            }
            int aktif = anggotaDAO.hitungPinjamanAktif(c, anggota.getNoKtm());
            if (aktif > 0 && !lama.getJenis().equals(anggota.getJenis())) {
                throw new LayananException("Jenis anggota tidak dapat diubah karena masih ada " + aktif
                        + " buku yang dipinjam.");
            }
            if (aktif > 0 && lama.isAktif() && !anggota.isAktif()) {
                throw new LayananException("Anggota tidak dapat dinonaktifkan karena masih ada " + aktif
                        + " buku yang belum dikembalikan.");
            }
            anggotaDAO.update(c, anggota);
            return null;
        });
    }

    private void validasiAnggota(Anggota a) {
        if (a == null || kosong(a.getNoKtm())) {
            throw new LayananException("Nomor KTM wajib diisi.");
        }
        if (kosong(a.getNama())) {
            throw new LayananException("Nama anggota wajib diisi.");
        }
        if (a.getNoKtm().trim().length() > 30) {
            throw new LayananException("Nomor KTM maksimal 30 karakter.");
        }
        if (a.getNama().trim().length() > 100) {
            throw new LayananException("Nama maksimal 100 karakter.");
        }
        a.setNama(a.getNama().trim());
    }

    // ----------------------------------------------------------------- kategori

    public List<KategoriBuku> daftarKategori(boolean hanyaAktif) {
        return baca(c -> kategoriDAO.semua(c, hanyaAktif));
    }

    /** id == null: tambah; selain itu ubah (termasuk mengaktifkan/menonaktifkan). */
    public void simpanKategori(KategoriBuku k) {
        if (k == null || kosong(k.getNama())) {
            throw new LayananException("Nama kategori wajib diisi.");
        }
        k.setNama(k.getNama().trim());
        tulis(c -> {
            if (k.getId() == null) {
                kategoriDAO.insert(c, k);
            } else if (kategoriDAO.update(c, k) == 0) {
                throw new LayananException("Kategori tidak ditemukan.");
            }
            return null;
        });
    }

    // --------------------------------------------------------------------- buku

    /** Semua buku (termasuk yang diarsipkan) untuk tab Katalog. */
    public List<Buku> cariBuku(String kataKunci) {
        return baca(c -> bukuDAO.cari(c, kataKunci, false));
    }

    /** Hanya buku aktif, untuk tab Sirkulasi. */
    public List<Buku> cariBukuAktif(String kataKunci) {
        return baca(c -> bukuDAO.cari(c, kataKunci, true));
    }

    /** id == null: tambah buku baru (stok tersedia = stok total); selain itu ubah metadata/stok. */
    public void simpanBuku(Buku buku) {
        if (buku == null || kosong(buku.getKode())) {
            throw new LayananException("Kode buku wajib diisi.");
        }
        if (kosong(buku.getJudul())) {
            throw new LayananException("Judul buku wajib diisi.");
        }
        if (kosong(buku.getPenulis())) {
            throw new LayananException("Penulis wajib diisi.");
        }
        if (buku.getStokTotal() < 0) {
            throw new LayananException("Stok total tidak boleh negatif.");
        }
        if (buku.getTahunTerbit() != null && (buku.getTahunTerbit() < 1000 || buku.getTahunTerbit() > 2200)) {
            throw new LayananException("Tahun terbit harus antara 1000 dan 2200.");
        }
        buku.setKode(buku.getKode().trim());
        buku.setJudul(buku.getJudul().trim());
        buku.setPenulis(buku.getPenulis().trim());

        tulis(c -> {
            if (bukuDAO.kodeSudahAda(c, buku.getKode(), buku.getId())) {
                throw new LayananException("Kode buku " + buku.getKode() + " sudah dipakai buku lain.");
            }
            if (buku.getId() == null) {
                buku.setStokTersedia(buku.getStokTotal());
                buku.setId(bukuDAO.insert(c, buku));
            } else {
                Buku lama = bukuDAO.findById(c, buku.getId(), true);
                if (lama == null) {
                    throw new LayananException("Buku tidak ditemukan.");
                }
                int dipinjam = bukuDAO.hitungDipinjam(c, buku.getId());
                if (buku.getStokTotal() < dipinjam) {
                    throw new LayananException("Stok total tidak boleh di bawah jumlah eksemplar yang sedang "
                            + "dipinjam (" + dipinjam + ").");
                }
                buku.setStokTersedia(buku.getStokTotal() - dipinjam);
                bukuDAO.update(c, buku);
            }
            return null;
        });
    }

    /** Mengarsipkan (aktif=false) atau mengaktifkan kembali buku; buku tidak pernah dihapus permanen. */
    public void ubahStatusBuku(long idBuku, boolean aktif) {
        tulis(c -> {
            Buku b = bukuDAO.findById(c, idBuku, true);
            if (b == null) {
                throw new LayananException("Buku tidak ditemukan.");
            }
            if (!aktif) {
                int dipinjam = bukuDAO.hitungDipinjam(c, idBuku);
                if (dipinjam > 0) {
                    throw new LayananException("Buku tidak dapat diarsipkan karena " + dipinjam
                            + " eksemplar masih dipinjam.");
                }
            }
            b.setAktif(aktif);
            bukuDAO.update(c, b);
            return null;
        });
    }

    // --------------------------------------------------------------- peminjaman

    /**
     * Meminjam beberapa eksemplar sekaligus. id buku yang sama boleh muncul berkali-kali
     * (satu kemunculan = satu eksemplar). Semua perubahan disimpan atau dibatalkan bersama.
     */
    public Peminjaman pinjam(String noKtm, List<Long> idBuku) {
        if (kosong(noKtm)) {
            throw new LayananException("Pilih anggota terlebih dahulu.");
        }
        if (idBuku == null || idBuku.isEmpty()) {
            throw new LayananException("Daftar pinjaman masih kosong. Tambahkan minimal satu buku.");
        }
        Map<Long, Integer> jumlahPerBuku = new TreeMap<>();   // terurut -> urutan kunci konsisten
        for (Long id : idBuku) {
            jumlahPerBuku.merge(id, 1, Integer::sum);
        }
        return tulis(c -> {
            Anggota anggota = anggotaDAO.findByKtm(c, noKtm.trim(), true);
            if (anggota == null) {
                throw new LayananException("Anggota dengan KTM " + noKtm + " tidak ditemukan.");
            }
            if (!anggota.isAktif()) {
                throw new LayananException("Anggota " + anggota.getNama() + " berstatus NONAKTIF.");
            }
            int sedangDipinjam = anggotaDAO.hitungPinjamanAktif(c, anggota.getNoKtm());
            int diminta = idBuku.size();
            if (sedangDipinjam + diminta > anggota.getBatasPinjam()) {          // polymorphism
                throw new LayananException("Batas pinjam " + anggota.getJenis() + " adalah "
                        + anggota.getBatasPinjam() + " eksemplar. Saat ini " + sedangDipinjam
                        + " sedang dipinjam; tidak dapat meminjam " + diminta + " eksemplar lagi.");
            }
            Map<Long, Buku> bukuTerkunci = new LinkedHashMap<>();
            for (Map.Entry<Long, Integer> e : jumlahPerBuku.entrySet()) {
                Buku b = bukuDAO.findById(c, e.getKey(), true);
                if (b == null || !b.isAktif()) {
                    throw new LayananException("Salah satu buku tidak ditemukan atau sudah diarsipkan.");
                }
                if (b.getStokTersedia() < e.getValue()) {
                    throw new LayananException("Stok \"" + b.getJudul() + "\" tidak cukup (tersedia "
                            + b.getStokTersedia() + ", diminta " + e.getValue() + ").");
                }
                bukuTerkunci.put(e.getKey(), b);
            }

            LocalDate tanggalPinjam = hariIni();
            LocalDate batasKembali = tanggalPinjam.plusDays(anggota.getLamaPinjam());   // polymorphism
            Peminjaman p = new Peminjaman();
            p.setAnggota(anggota);
            p.setTanggalPinjam(tanggalPinjam);
            p.setBatasKembali(batasKembali);
            p.setId(peminjamanDAO.insertHeader(c, anggota.getNoKtm(), tanggalPinjam, batasKembali, null));
            for (Long id : idBuku) {
                DetailPeminjaman d = new DetailPeminjaman();
                d.setBuku(bukuTerkunci.get(id));
                d.setId(peminjamanDAO.insertDetail(c, p.getId(), id));
                if (bukuDAO.kurangiStokTersedia(c, id) != 1) {
                    throw new LayananException("Stok buku berubah saat diproses. Transaksi dibatalkan.");
                }
                p.tambahDetail(d);
            }
            return p;
        });
    }

    /** Mengembalikan satu eksemplar, menghitung hari terlambat dan denda (via tipe Anggota). */
    public DetailPeminjaman kembalikan(long idDetail) {
        return tulis(c -> {
            DetailPeminjaman d = peminjamanDAO.findDetailUntukDikembalikan(c, idDetail);
            if (d == null) {
                throw new LayananException("Item peminjaman tidak ditemukan.");
            }
            if (!d.isDipinjam()) {
                throw new LayananException("Item ini sudah dikembalikan sebelumnya.");
            }
            Peminjaman induk = d.getPeminjaman();
            Anggota anggota = induk.getAnggota();                    // bertipe Anggota; objek asli Mahasiswa/Dosen
            LocalDate tanggalKembali = hariIni();
            int hari = (int) Math.max(0, ChronoUnit.DAYS.between(induk.getBatasKembali(), tanggalKembali));
            double denda = anggota.hitungDenda(hari);                // polymorphism

            if (peminjamanDAO.tandaiDikembalikan(c, idDetail, tanggalKembali, hari, denda) != 1) {
                throw new LayananException("Item ini sudah dikembalikan sebelumnya.");
            }
            bukuDAO.findById(c, d.getBuku().getId(), true);          // kunci baris buku
            if (bukuDAO.tambahStokTersedia(c, d.getBuku().getId()) != 1) {
                throw new LayananException("Stok buku tidak konsisten. Pengembalian dibatalkan.");
            }
            if (peminjamanDAO.hitungDetailAktif(c, induk.getId()) == 0) {
                peminjamanDAO.setStatusHeader(c, induk.getId(), Peminjaman.SELESAI);
                induk.setStatus(Peminjaman.SELESAI);
            }
            d.setStatus(DetailPeminjaman.DIKEMBALIKAN);
            d.setTanggalKembali(tanggalKembali);
            d.setHariTerlambat(hari);
            d.setDenda(denda);
            return d;
        });
    }

    /**
     * Item yang masih dipinjam. noKtm (opsional) membatasi pada satu anggota. Kolom hariTerlambat
     * dan denda berisi ESTIMASI hari ini (belum tercatat) yang dihitung lewat tipe Anggota.
     */
    public List<DetailPeminjaman> daftarPinjamanAktif(String kataKunci, String noKtm) {
        return baca(c -> {
            List<DetailPeminjaman> daftar = peminjamanDAO.cariDetailAktif(c, kataKunci, noKtm, null, 1000);
            for (DetailPeminjaman d : daftar) {
                int hari = (int) Math.max(0, ChronoUnit.DAYS.between(d.getPeminjaman().getBatasKembali(), hariIni()));
                d.setHariTerlambat(hari);
                d.setDenda(d.getPeminjaman().getAnggota().hitungDenda(hari));
            }
            return daftar;
        });
    }

    // ------------------------------------------------------------------ riwayat

    public List<Peminjaman> cariRiwayat(FilterRiwayat filter) {
        FilterRiwayat f = filter == null ? new FilterRiwayat() : filter;
        validasiFilter(f);
        return baca(c -> peminjamanDAO.cariRiwayat(c, f, hariIni(), BATAS_RIWAYAT_TAMPIL));
    }

    /** Ekspor hasil filter riwayat ke CSV (UTF-8 dengan BOM agar terbaca benar di Excel). Mengembalikan jumlah baris. */
    public int eksporRiwayatCsv(FilterRiwayat filter, Path file) {
        FilterRiwayat f = filter == null ? new FilterRiwayat() : filter;
        validasiFilter(f);
        List<Peminjaman> data = baca(c -> peminjamanDAO.cariRiwayat(c, f, hariIni(), BATAS_RIWAYAT_EKSPOR));
        int baris = 0;
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            w.write("ID Transaksi,No KTM,Nama,Jenis,Kode Buku,Judul,Tanggal Pinjam,Batas Kembali,"
                    + "Tanggal Kembali,Hari Terlambat,Denda,Status Item,Status Transaksi\r\n");
            for (Peminjaman p : data) {
                for (DetailPeminjaman d : p.getDetails()) {
                    List<String> kolom = new ArrayList<>();
                    Collections.addAll(kolom,
                            String.valueOf(p.getId()), teks(p.getAnggota().getNoKtm()), teks(p.getAnggota().getNama()),
                            p.getAnggota().getJenis(), teks(d.getBuku().getKode()), teks(d.getBuku().getJudul()),
                            p.getTanggalPinjam().toString(), p.getBatasKembali().toString(),
                            d.getTanggalKembali() == null ? "" : d.getTanggalKembali().toString(),
                            String.valueOf(d.getHariTerlambat()), String.valueOf((long) d.getDenda()),
                            d.getStatus(), p.getStatus());
                    StringBuilder sb = new StringBuilder();
                    for (String k : kolom) {
                        if (sb.length() > 0) {
                            sb.append(',');
                        }
                        sb.append(csv(k));
                    }
                    w.write(sb.append("\r\n").toString());
                    baris++;
                }
            }
        } catch (IOException e) {
            throw new LayananException("File CSV tidak dapat ditulis. Periksa lokasi dan izin folder tujuan.", e);
        }
        return baris;
    }

    public DashboardSummary ambilRingkasanDashboard() {
        return dashboardService.ambilRingkasan();
    }

    // ------------------------------------------------------------------- helper

    private void validasiFilter(FilterRiwayat f) {
        if (f.getTanggalDari() != null && f.getTanggalSampai() != null
                && f.getTanggalDari().isAfter(f.getTanggalSampai())) {
            throw new LayananException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
    }

    private static boolean kosong(String s) {
        return s == null || s.isBlank();
    }

    /** Mencegah formula injection saat CSV dibuka di spreadsheet. */
    private static String teks(String s) {
        if (s != null && !s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            return "'" + s;
        }
        return s == null ? "" : s;
    }

    private static String csv(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
