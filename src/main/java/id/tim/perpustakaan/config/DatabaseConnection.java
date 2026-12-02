package id.tim.perpustakaan.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Membuat koneksi JDBC ke PostgreSQL. Konfigurasi dibaca (berurutan) dari file db.properties
 * di folder kerja, lalu db.properties di classpath; variabel lingkungan DB_URL, DB_USERNAME,
 * dan DB_PASSWORD (jika ada) menimpa isinya. Password tidak ditulis di source code.
 */
public final class DatabaseConnection {
    /** SQLState buatan untuk kesalahan konfigurasi (pesannya sudah ramah pengguna). */
    public static final String SQL_STATE_KONFIGURASI = "CFG01";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfigurasi();
        String url = p.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("Konfigurasi database belum ada. Salin db.properties.example "
                    + "menjadi db.properties di folder aplikasi, lalu isi url, username, dan password.", SQL_STATE_KONFIGURASI);
        }
        return DriverManager.getConnection(url, p.getProperty("db.username", "postgres"),
                p.getProperty("db.password", ""));
    }

    /** Memvalidasi konfigurasi dan koneksi; melempar SQLException jika gagal. */
    public static void validasi() throws SQLException {
        try (Connection c = getConnection()) {
            if (!c.isValid(3)) {
                throw new SQLException("Koneksi database tidak valid.");
            }
        }
    }

    private static Properties muatKonfigurasi() throws SQLException {
        Properties p = new Properties();
        Path file = Paths.get("db.properties");
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
                    if (in != null) {
                        p.load(in);
                    }
                }
            }
        } catch (IOException e) {
            throw new SQLException("File db.properties tidak dapat dibaca.", SQL_STATE_KONFIGURASI, e);
        }
        override(p, "db.url", "DB_URL");
        override(p, "db.username", "DB_USERNAME");
        override(p, "db.password", "DB_PASSWORD");
        return p;
    }

    private static void override(Properties p, String key, String env) {
        String v = System.getenv(env);
        if (v != null && !v.isBlank()) {
            p.setProperty(key, v);
        }
    }
}
