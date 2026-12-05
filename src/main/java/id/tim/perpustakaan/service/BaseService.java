package id.tim.perpustakaan.service;

import id.tim.perpustakaan.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Pengelolaan koneksi, transaksi commit/rollback, dan penerjemahan SQLException ke pesan ramah. */
abstract class BaseService {
    private static final Logger LOG = Logger.getLogger(BaseService.class.getName());

    protected final Clock clock;

    protected BaseService(Clock clock) {
        this.clock = clock;
    }

    @FunctionalInterface
    protected interface Kerja<T> {
        T jalankan(Connection c) throws SQLException;
    }

    protected LocalDate hariIni() {
        return LocalDate.now(clock);
    }

    /** Operasi baca (autoCommit). */
    protected <T> T baca(Kerja<T> kerja) {
        try (Connection c = DatabaseConnection.getConnection()) {
            return kerja.jalankan(c);
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    /** Operasi tulis: satu koneksi, satu transaksi; rollback penuh jika ada kegagalan. */
    protected <T> T tulis(Kerja<T> kerja) {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = kerja.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException e) {
                batalkan(c);
                throw terjemahkan(e);
            } catch (RuntimeException e) {
                batalkan(c);
                throw e;
            }
        } catch (SQLException e) {
            throw terjemahkan(e);
        }
    }

    private void batalkan(Connection c) {
        try {
            c.rollback();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Rollback gagal", e);
        }
    }

    protected LayananException terjemahkan(SQLException e) {
        LOG.log(Level.SEVERE, "Kesalahan database", e);
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (DatabaseConnection.SQL_STATE_KONFIGURASI.equals(state)) {
            return new LayananException(msg, e);
        }
        if (state.startsWith("08") || state.startsWith("28") || state.equals("3D000")) {
            return new LayananException("Tidak dapat terhubung ke database PostgreSQL. Pastikan service "
                    + "PostgreSQL berjalan serta url, username, dan password di db.properties sudah benar.", e);
        }
        if (state.equals("23505")) {
            String apa = msg.contains("(no_ktm)") ? "Nomor KTM"
                    : msg.contains("(kode_buku)") ? "Kode buku"
                    : msg.contains("(isbn)") ? "ISBN"
                    : msg.contains("(nama_kategori)") ? "Nama kategori" : "Data";
            return new LayananException(apa + " sudah terdaftar. Gunakan nilai yang berbeda.", e);
        }
        if (state.startsWith("23")) {
            return new LayananException("Data ditolak karena melanggar aturan integritas database. "
                    + "Periksa kembali isian Anda.", e);
        }
        return new LayananException("Terjadi kesalahan pada database. Perubahan tidak disimpan; "
                + "silakan coba lagi.", e);
    }
}
