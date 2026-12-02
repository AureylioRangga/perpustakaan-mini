package id.tim.perpustakaan.dao;

import id.tim.perpustakaan.model.KategoriBuku;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {

    public List<KategoriBuku> semua(Connection c, boolean hanyaAktif) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori, deskripsi, aktif FROM kategori_buku"
                + (hanyaAktif ? " WHERE aktif" : "") + " ORDER BY LOWER(nama_kategori)";
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            List<KategoriBuku> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(new KategoriBuku(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getBoolean(4)));
            }
            return hasil;
        }
    }

    public long insert(Connection c, KategoriBuku k) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO kategori_buku (nama_kategori, deskripsi, aktif) VALUES (?, ?, ?) RETURNING id_kategori")) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getDeskripsi());
            ps.setBoolean(3, k.isAktif());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public int update(Connection c, KategoriBuku k) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE kategori_buku SET nama_kategori = ?, deskripsi = ?, aktif = ? WHERE id_kategori = ?")) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getDeskripsi());
            ps.setBoolean(3, k.isAktif());
            ps.setLong(4, k.getId());
            return ps.executeUpdate();
        }
    }
}
