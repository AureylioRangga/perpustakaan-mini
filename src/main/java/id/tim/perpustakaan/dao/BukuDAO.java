package id.tim.perpustakaan.dao;

import id.tim.perpustakaan.model.Buku;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** SQL tabel buku (join kategori untuk nama kategori). */
public class BukuDAO {
    private static final String SELECT =
            "SELECT b.id_buku, b.kode_buku, b.isbn, b.judul, b.penulis, b.penerbit, b.tahun_terbit, "
                    + "b.id_kategori, k.nama_kategori, b.stok_total, b.stok_tersedia, b.aktif "
                    + "FROM buku b LEFT JOIN kategori_buku k ON k.id_kategori = b.id_kategori ";

    public Buku findById(Connection c, long id, boolean kunci) throws SQLException {
        // FOR UPDATE OF b: hanya mengunci baris buku, bukan kategori (LEFT JOIN).
        String sql = SELECT + "WHERE b.id_buku = ?" + (kunci ? " FOR UPDATE OF b" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public boolean kodeSudahAda(Connection c, String kode, Long kecualiId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM buku WHERE LOWER(kode_buku) = LOWER(?) AND (?::bigint IS NULL OR id_buku <> ?)")) {
            ps.setString(1, kode);
            setLongOrNull(ps, 2, kecualiId);
            setLongOrNull(ps, 3, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Cari berdasarkan kode, judul, penulis, atau kategori. */
    public List<Buku> cari(Connection c, String kataKunci, boolean hanyaAktif) throws SQLException {
        boolean semua = kataKunci == null || kataKunci.isBlank();
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE TRUE ");
        if (hanyaAktif) {
            sql.append("AND b.aktif ");
        }
        if (!semua) {
            sql.append("AND (LOWER(b.kode_buku) LIKE ? OR LOWER(b.judul) LIKE ? OR LOWER(b.penulis) LIKE ? "
                    + "OR LOWER(k.nama_kategori) LIKE ?) ");
        }
        sql.append("ORDER BY LOWER(b.judul), b.id_buku");
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (!semua) {
                String like = "%" + kataKunci.trim().toLowerCase() + "%";
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, like);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Buku> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
                return hasil;
            }
        }
    }

    public long insert(Connection c, Buku b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO buku (kode_buku, isbn, judul, penulis, penerbit, tahun_terbit, id_kategori, "
                        + "stok_total, stok_tersedia, aktif) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_buku")) {
            isiParameter(ps, b, 1);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public int update(Connection c, Buku b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE buku SET kode_buku = ?, isbn = ?, judul = ?, penulis = ?, penerbit = ?, tahun_terbit = ?, "
                        + "id_kategori = ?, stok_total = ?, stok_tersedia = ?, aktif = ?, "
                        + "diperbarui_pada = CURRENT_TIMESTAMP WHERE id_buku = ?")) {
            isiParameter(ps, b, 1);
            ps.setLong(11, b.getId());
            return ps.executeUpdate();
        }
    }

    /** Jumlah eksemplar buku ini yang sedang dipinjam. */
    public int hitungDipinjam(Connection c, long idBuku) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM detail_peminjaman WHERE id_buku = ? AND status = 'DIPINJAM'")) {
            ps.setLong(1, idBuku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Update bersyarat: stok tidak pernah menjadi negatif. Mengembalikan jumlah baris yang berubah. */
    public int kurangiStokTersedia(Connection c, long idBuku) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE buku SET stok_tersedia = stok_tersedia - 1, diperbarui_pada = CURRENT_TIMESTAMP "
                        + "WHERE id_buku = ? AND stok_tersedia > 0")) {
            ps.setLong(1, idBuku);
            return ps.executeUpdate();
        }
    }

    public int tambahStokTersedia(Connection c, long idBuku) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE buku SET stok_tersedia = stok_tersedia + 1, diperbarui_pada = CURRENT_TIMESTAMP "
                        + "WHERE id_buku = ? AND stok_tersedia < stok_total")) {
            ps.setLong(1, idBuku);
            return ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Buku b, int mulai) throws SQLException {
        int i = mulai;
        ps.setString(i++, b.getKode());
        ps.setString(i++, kosongJadiNull(b.getIsbn()));
        ps.setString(i++, b.getJudul());
        ps.setString(i++, b.getPenulis());
        ps.setString(i++, kosongJadiNull(b.getPenerbit()));
        if (b.getTahunTerbit() == null) {
            ps.setNull(i++, Types.SMALLINT);
        } else {
            ps.setShort(i++, b.getTahunTerbit().shortValue());
        }
        setLongOrNull(ps, i++, b.getIdKategori());
        ps.setInt(i++, b.getStokTotal());
        ps.setInt(i++, b.getStokTersedia());
        ps.setBoolean(i, b.isAktif());
    }

    private static void setLongOrNull(PreparedStatement ps, int idx, Long v) throws SQLException {
        if (v == null) {
            ps.setNull(idx, Types.BIGINT);
        } else {
            ps.setLong(idx, v);
        }
    }

    private static String kosongJadiNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private Buku petakan(ResultSet rs) throws SQLException {
        Buku b = new Buku();
        b.setId(rs.getLong("id_buku"));
        b.setKode(rs.getString("kode_buku"));
        b.setIsbn(rs.getString("isbn"));
        b.setJudul(rs.getString("judul"));
        b.setPenulis(rs.getString("penulis"));
        b.setPenerbit(rs.getString("penerbit"));
        short tahun = rs.getShort("tahun_terbit");
        b.setTahunTerbit(rs.wasNull() ? null : (int) tahun);
        long idKat = rs.getLong("id_kategori");
        b.setIdKategori(rs.wasNull() ? null : idKat);
        b.setNamaKategori(rs.getString("nama_kategori"));
        b.setStokTotal(rs.getInt("stok_total"));
        b.setStokTersedia(rs.getInt("stok_tersedia"));
        b.setAktif(rs.getBoolean("aktif"));
        return b;
    }
}
