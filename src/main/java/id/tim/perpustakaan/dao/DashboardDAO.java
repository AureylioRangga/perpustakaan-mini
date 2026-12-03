package id.tim.perpustakaan.dao;

import id.tim.perpustakaan.model.DashboardSummary;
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
import java.util.List;

/** Query agregat untuk dashboard. Potensi denda dihitung di Service lewat polymorphism, bukan SQL. */
public class DashboardDAO {
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    public DashboardSummary ringkasan(Connection c, LocalDate hariIni) throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM buku WHERE aktif), "
                + "(SELECT COALESCE(SUM(stok_total), 0) FROM buku WHERE aktif), "
                + "(SELECT COALESCE(SUM(stok_tersedia), 0) FROM buku WHERE aktif), "
                + "(SELECT COUNT(*) FROM anggota WHERE status = 'AKTIF'), "
                + "(SELECT COUNT(*) FROM peminjaman WHERE status = 'AKTIF'), "
                + "(SELECT COUNT(*) FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                + "  WHERE d.status = 'DIPINJAM' AND p.batas_kembali < ?), "
                + "(SELECT COALESCE(SUM(denda), 0) FROM detail_peminjaman WHERE status = 'DIKEMBALIKAN')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(hariIni));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                DashboardSummary s = new DashboardSummary();
                s.setTotalJudul(rs.getInt(1));
                s.setTotalEksemplar(rs.getInt(2));
                s.setStokTersedia(rs.getInt(3));
                s.setAnggotaAktif(rs.getInt(4));
                s.setTransaksiAktif(rs.getInt(5));
                s.setBukuTerlambat(rs.getInt(6));
                s.setTotalDendaTercatat(rs.getBigDecimal(7).doubleValue());
                return s;
            }
        }
    }

    /** Item terlambat (masih dipinjam, batas kembali sebelum hari ini). */
    public List<DetailPeminjaman> keterlambatan(Connection c, LocalDate hariIni, int batas) throws SQLException {
        return peminjamanDAO.cariDetailAktif(c, null, null, hariIni, batas);
    }

    /** Aktivitas terbaru: transaksi terakhir beserta itemnya. */
    public List<Peminjaman> aktivitasTerbaru(Connection c, LocalDate hariIni, int batas) throws SQLException {
        return new ArrayList<>(peminjamanDAO.cariRiwayat(c, new FilterRiwayat(), hariIni, batas));
    }
}
