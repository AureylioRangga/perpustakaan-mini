package id.tim.perpustakaan.dao;

import id.tim.perpustakaan.factory.AnggotaFactory;
import id.tim.perpustakaan.model.Anggota;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** SQL tabel anggota. Hanya memetakan data; aturan bisnis ada di Service dan model. */
public class AnggotaDAO {
    private final AnggotaFactory factory = new AnggotaFactory();

    public Anggota findByKtm(Connection c, String noKtm, boolean kunci) throws SQLException {
        String sql = "SELECT no_ktm, nama, jenis, status FROM anggota WHERE no_ktm = ?"
                + (kunci ? " FOR UPDATE" : "");
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noKtm);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public List<Anggota> cari(Connection c, String kataKunci) throws SQLException {
        boolean semua = kataKunci == null || kataKunci.isBlank();
        String sql = "SELECT no_ktm, nama, jenis, status FROM anggota"
                + (semua ? "" : " WHERE LOWER(nama) LIKE ? OR LOWER(no_ktm) LIKE ?")
                + " ORDER BY LOWER(nama), no_ktm";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (!semua) {
                String like = "%" + kataKunci.trim().toLowerCase() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Anggota> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
                return hasil;
            }
        }
    }

    public void insert(Connection c, Anggota a) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO anggota (no_ktm, nama, jenis, status) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, a.getNoKtm());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getJenis());
            ps.setString(4, a.getStatus());
            ps.executeUpdate();
        }
    }

    public int update(Connection c, Anggota a) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE anggota SET nama = ?, jenis = ?, status = ?, diperbarui_pada = CURRENT_TIMESTAMP "
                        + "WHERE no_ktm = ?")) {
            ps.setString(1, a.getNama());
            ps.setString(2, a.getJenis());
            ps.setString(3, a.getStatus());
            ps.setString(4, a.getNoKtm());
            return ps.executeUpdate();
        }
    }

    /** Jumlah EKSEMPLAR yang masih dipinjam (bukan jumlah transaksi). */
    public int hitungPinjamanAktif(Connection c, String noKtm) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM detail_peminjaman d "
                        + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                        + "WHERE p.no_ktm = ? AND d.status = 'DIPINJAM'")) {
            ps.setString(1, noKtm);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Anggota petakan(ResultSet rs) throws SQLException {
        return factory.buat(rs.getString("jenis"), rs.getString("nama"),
                rs.getString("no_ktm"), rs.getString("status"));
    }
}
