package id.tim.perpustakaan.dao;

import id.tim.perpustakaan.factory.AnggotaFactory;
import id.tim.perpustakaan.model.Buku;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.FilterRiwayat;
import id.tim.perpustakaan.model.Peminjaman;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SQL tabel peminjaman dan detail_peminjaman. Tidak menghitung denda atau batas pinjam. */
public class PeminjamanDAO {
    private final AnggotaFactory factory = new AnggotaFactory();

    private static final String SELECT_DETAIL =
            "SELECT p.id_peminjaman, p.no_ktm, p.tanggal_pinjam, p.batas_kembali, p.status AS p_status, p.catatan, "
                    + "a.nama AS a_nama, a.jenis AS a_jenis, a.status AS a_status, "
                    + "d.id_detail, d.status AS d_status, d.tanggal_kembali, d.hari_terlambat, d.denda, "
                    + "b.id_buku, b.kode_buku, b.judul, b.penulis "
                    + "FROM detail_peminjaman d "
                    + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                    + "JOIN anggota a ON a.no_ktm = p.no_ktm "
                    + "JOIN buku b ON b.id_buku = d.id_buku ";

    public long insertHeader(Connection c, String noKtm, LocalDate tanggalPinjam, LocalDate batasKembali,
                             String catatan) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO peminjaman (no_ktm, tanggal_pinjam, batas_kembali, catatan) "
                        + "VALUES (?, ?, ?, ?) RETURNING id_peminjaman")) {
            ps.setString(1, noKtm);
            ps.setDate(2, Date.valueOf(tanggalPinjam));
            ps.setDate(3, Date.valueOf(batasKembali));
            ps.setString(4, catatan);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public long insertDetail(Connection c, long idPeminjaman, long idBuku) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detail_peminjaman (id_peminjaman, id_buku) VALUES (?, ?) RETURNING id_detail")) {
            ps.setLong(1, idPeminjaman);
            ps.setLong(2, idBuku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    /** Membaca satu detail sekaligus mengunci barisnya agar tidak dikembalikan dua kali. */
    public DetailPeminjaman findDetailUntukDikembalikan(Connection c, long idDetail) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                SELECT_DETAIL + "WHERE d.id_detail = ? FOR UPDATE OF d")) {
            ps.setLong(1, idDetail);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return petakanDetail(rs, petakanHeader(rs));
            }
        }
    }

    /** Update bersyarat (hanya jika masih DIPINJAM). Mengembalikan jumlah baris yang berubah. */
    public int tandaiDikembalikan(Connection c, long idDetail, LocalDate tanggal, int hari, double denda)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE detail_peminjaman SET status = 'DIKEMBALIKAN', tanggal_kembali = ?, hari_terlambat = ?, "
                        + "denda = ? WHERE id_detail = ? AND status = 'DIPINJAM'")) {
            ps.setDate(1, Date.valueOf(tanggal));
            ps.setInt(2, hari);
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(denda));
            ps.setLong(4, idDetail);
            return ps.executeUpdate();
        }
    }

    public int hitungDetailAktif(Connection c, long idPeminjaman) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM detail_peminjaman WHERE id_peminjaman = ? AND status = 'DIPINJAM'")) {
            ps.setLong(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void setStatusHeader(Connection c, long idPeminjaman, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE peminjaman SET status = ? WHERE id_peminjaman = ?")) {
            ps.setString(1, status);
            ps.setLong(2, idPeminjaman);
            ps.executeUpdate();
        }
    }

    /**
     * Item yang masih DIPINJAM. kataKunci: KTM, nama, judul, atau kode buku.
     * Hasil diurutkan dari batas kembali paling dekat.
     */
    public List<DetailPeminjaman> cariDetailAktif(Connection c, String kataKunci, String noKtm,
                                                   LocalDate terlambatSebelum, int batas) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DETAIL).append("WHERE d.status = 'DIPINJAM' ");
        List<Object> param = new ArrayList<>();
        if (noKtm != null && !noKtm.isBlank()) {
            sql.append("AND p.no_ktm = ? ");
            param.add(noKtm);
        }
        if (kataKunci != null && !kataKunci.isBlank()) {
            sql.append("AND (LOWER(p.no_ktm) LIKE ? OR LOWER(a.nama) LIKE ? OR LOWER(b.judul) LIKE ? "
                    + "OR LOWER(b.kode_buku) LIKE ?) ");
            String like = "%" + kataKunci.trim().toLowerCase() + "%";
            for (int i = 0; i < 4; i++) {
                param.add(like);
            }
        }
        if (terlambatSebelum != null) {
            sql.append("AND p.batas_kembali < ? ");
            param.add(Date.valueOf(terlambatSebelum));
        }
        sql.append("ORDER BY p.batas_kembali, d.id_detail LIMIT ").append(batas);
        List<DetailPeminjaman> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            isiParam(ps, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakanDetail(rs, petakanHeader(rs)));
                }
            }
        }
        return hasil;
    }

    /** Riwayat: satu Peminjaman per transaksi, berisi hanya detail yang cocok dengan filter. */
    public List<Peminjaman> cariRiwayat(Connection c, FilterRiwayat f, LocalDate hariIni, int batas)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_DETAIL).append("WHERE TRUE ");
        List<Object> param = new ArrayList<>();
        if (f.getTanggalDari() != null) {
            sql.append("AND p.tanggal_pinjam >= ? ");
            param.add(Date.valueOf(f.getTanggalDari()));
        }
        if (f.getTanggalSampai() != null) {
            sql.append("AND p.tanggal_pinjam <= ? ");
            param.add(Date.valueOf(f.getTanggalSampai()));
        }
        if (f.getAnggota() != null && !f.getAnggota().isBlank()) {
            sql.append("AND (LOWER(p.no_ktm) LIKE ? OR LOWER(a.nama) LIKE ?) ");
            String like = "%" + f.getAnggota().trim().toLowerCase() + "%";
            param.add(like);
            param.add(like);
        }
        if (f.getBuku() != null && !f.getBuku().isBlank()) {
            sql.append("AND (LOWER(b.judul) LIKE ? OR LOWER(b.kode_buku) LIKE ?) ");
            String like = "%" + f.getBuku().trim().toLowerCase() + "%";
            param.add(like);
            param.add(like);
        }
        String status = f.getStatus();
        if (FilterRiwayat.TERLAMBAT.equals(status)) {
            sql.append("AND d.status = 'DIPINJAM' AND p.batas_kembali < ? ");
            param.add(Date.valueOf(hariIni));
        } else if (DetailPeminjaman.DIPINJAM.equals(status) || DetailPeminjaman.DIKEMBALIKAN.equals(status)) {
            sql.append("AND d.status = ? ");
            param.add(status);
        }
        sql.append("ORDER BY p.tanggal_pinjam DESC, p.id_peminjaman DESC, d.id_detail LIMIT ").append(batas);

        Map<Long, Peminjaman> peta = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            isiParam(ps, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id_peminjaman");
                    Peminjaman p = peta.get(id);
                    if (p == null) {
                        p = petakanHeader(rs);
                        peta.put(id, p);
                    }
                    petakanDetail(rs, p);
                }
            }
        }
        return new ArrayList<>(peta.values());
    }

    private void isiParam(PreparedStatement ps, List<Object> param) throws SQLException {
        for (int i = 0; i < param.size(); i++) {
            ps.setObject(i + 1, param.get(i));
        }
    }

    private Peminjaman petakanHeader(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setId(rs.getLong("id_peminjaman"));
        p.setAnggota(factory.buat(rs.getString("a_jenis"), rs.getString("a_nama"),
                rs.getString("no_ktm"), rs.getString("a_status")));
        p.setTanggalPinjam(rs.getDate("tanggal_pinjam").toLocalDate());
        p.setBatasKembali(rs.getDate("batas_kembali").toLocalDate());
        p.setStatus(rs.getString("p_status"));
        p.setCatatan(rs.getString("catatan"));
        return p;
    }

    private DetailPeminjaman petakanDetail(ResultSet rs, Peminjaman induk) throws SQLException {
        DetailPeminjaman d = new DetailPeminjaman();
        d.setId(rs.getLong("id_detail"));
        d.setStatus(rs.getString("d_status"));
        Date kembali = rs.getDate("tanggal_kembali");
        d.setTanggalKembali(kembali == null ? null : kembali.toLocalDate());
        d.setHariTerlambat(rs.getInt("hari_terlambat"));
        d.setDenda(rs.getBigDecimal("denda").doubleValue());
        Buku b = new Buku();
        b.setId(rs.getLong("id_buku"));
        b.setKode(rs.getString("kode_buku"));
        b.setJudul(rs.getString("judul"));
        b.setPenulis(rs.getString("penulis"));
        d.setBuku(b);
        induk.tambahDetail(d);
        return d;
    }
}
