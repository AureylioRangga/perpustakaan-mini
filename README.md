## Anggota Kelompok

| No | Nama | No. Absen |
| --- | --- | --- |
| 1 | Alfatitah Alifia Putri | 3 |
| 2 | Aureylio Rangga Hazaify M | 5 |
| 3 | Erinazzahra Kamila Khairunnisa | 6 |
| 4 | Muhammad Shaikhul Islam | 14 |
| 5 | Septya Andhita Pradhana | 23 |


# Aplikasi Perpustakaan Mini JTI

Aplikasi desktop (Java Swing + PostgreSQL) untuk petugas perpustakaan: mengelola anggota, katalog buku,
peminjaman multi-buku, pengembalian per item, denda keterlambatan otomatis, riwayat, dan ekspor CSV.
Konsep OOP utama: **Polymorphism** melalui abstract class `Anggota`.

## Tema dan Desain: Fresh Green

Antarmuka memakai sidebar navigasi, kartu putih bersudut membulat, tabel dengan header hijau, badge status
(AKTIF, NONAKTIF, DIPINJAM, DIKEMBALIKAN, TERLAMBAT, stok), ikon vektor, empty state pada tabel kosong, dan
indikator loading di sidebar. Palet: Primary `#2E7D57`, Dark `#1B4332`, Secondary `#52A879`, Light `#E8F5EC`,
Background `#F5F8F6` (didefinisikan di `view/Tema.java`). Look and Feel: **FlatLaf 3.5.4** (`Tema.pasang()`
dipanggil di `Main` sebelum GUI dibuat). Ikon digambar dengan Java2D (`view/Ikon.java`), jadi tanpa dependency ikon tambahan.

## Fitur

| Halaman | Isi |
| --- | --- |
| Dashboard | 8 kartu statistik (judul, eksemplar, stok, anggota aktif, transaksi aktif, terlambat, denda tercatat, potensi denda), peminjaman terbaru, daftar keterlambatan |
| Anggota | Tambah, ubah nama/jenis, aktif/nonaktifkan, cari KTM/nama, lihat riwayat anggota |
| Katalog Buku | Tambah/ubah buku dan stok, arsipkan, cari (kode/judul/penulis/kategori), kelola kategori |
| Sirkulasi | Pilih anggota, pilih beberapa buku, pinjam; pilih item pinjaman aktif lalu kembalikan (parsial boleh) |
| Riwayat | Filter tanggal, KTM/nama, kode/judul, status (dipinjam/dikembalikan/terlambat); ekspor CSV |

Tombol **Reset** di setiap tab hanya mengosongkan form/pencarian/daftar pinjaman yang belum disimpan.
Data di PostgreSQL tidak pernah terhapus oleh Reset.

## Penjelasan Polymorphism

| Class | Peran |
| --- | --- |
| `model/Anggota` (abstract) | Mendeklarasikan `getJenis()`, `getBatasPinjam()`, `getLamaPinjam()`, `getDendaPerHari()`, dan `hitungDenda(int)` |
| `model/Mahasiswa` | Override: batas 3 buku, 7 hari, denda Rp1.000/hari |
| `model/Dosen` | Override: batas 5 buku, 14 hari, denda Rp500/hari |
| `factory/AnggotaFactory` | **Satu-satunya** tempat `switch` jenis anggota (kolom `jenis` di database menjadi Mahasiswa/Dosen) |

Setelah objek dibuat, semua pemanggilan memakai referensi bertipe `Anggota`, tanpa `if-else` per jenis:

| Pemanggilan | Lokasi |
| --- | --- |
| `anggota.getBatasPinjam()` | `PerpustakaanService.pinjam` (validasi batas), `SirkulasiPanel` (validasi daftar & profil) |
| `anggota.getLamaPinjam()` | `PerpustakaanService.pinjam` (batas kembali = tanggal pinjam + lama pinjam) |
| `anggota.hitungDenda(hari)` | `PerpustakaanService.kembalikan` (denda disimpan), `DashboardService` & `PerpustakaanService.daftarPinjamanAktif` (estimasi denda terlambat) |

Contoh perilaku: `hitungDenda(3)` bernilai Rp3.000 jika objeknya `Mahasiswa`, dan `hitungDenda(4)` bernilai Rp2.000 jika objeknya `Dosen`.
Denda dihitung di Java, bukan di SQL, dan hasil akhirnya disimpan di kolom `denda`.

## Prasyarat

- JDK 17 atau lebih baru
- Apache Maven 3.9+
- PostgreSQL (versi 13+ disarankan)
- VS Code + Extension Pack for Java (opsional)

## Menjalankan

1. **Buat database dan muat skema**
   ```bash
   createdb -U postgres perpustakaan_mini
   psql -U postgres -d perpustakaan_mini -f database/schema_postgresql_perpustakaan_mini.sql
   psql -U postgres -d perpustakaan_mini -f database/seed_data.sql     # opsional: data demo
   ```
2. **Konfigurasi koneksi**: salin `db.properties.example` menjadi `db.properties` di folder utama project,
   lalu isi url, username, dan password lokal. File ini sudah masuk `.gitignore` dan tidak boleh di-commit.
   (Alternatif: variabel lingkungan `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.)
3. **Jalankan dari folder utama project** (agar `db.properties` terbaca):
   ```bash
   mvn compile exec:java            # langsung dari source
   # atau
   mvn package
   java -jar target/perpustakaan-mini.jar
   ```
   Jika database belum aktif, aplikasi menampilkan pesan koneksi dan menawarkan "Coba lagi".

## Pengujian

```bash
mvn test        # unit test polymorphism/denda (tanpa database)
```

Uji acceptance terhadap PostgreSQL (`PerpustakaanServiceDbTest`, mencakup AT-03 s.d. AT-22 termasuk
pengembalian ganda paralel) bersifat opsional dan **menambah data**, jadi jalankan hanya pada database kosong khusus uji:

```bash
createdb -U postgres perpustakaan_test
psql -U postgres -d perpustakaan_test -f database/schema_postgresql_perpustakaan_mini.sql
RUN_DB_TESTS=true DB_URL=jdbc:postgresql://localhost:5432/perpustakaan_test \
  DB_USERNAME=postgres DB_PASSWORD=... mvn test
```

## Struktur Project

```
perpustakaan-mini/
├── pom.xml
├── db.properties.example
├── database/    schema_postgresql_perpustakaan_mini.sql, seed_data.sql
├── docs/        Project_Blueprint.pdf
├── screenshots/
└── src/
    ├── main/java/id/tim/perpustakaan/
    │   ├── Main.java
    │   ├── config/    DatabaseConnection
    │   ├── model/     Anggota (abstract), Mahasiswa, Dosen, Buku, KategoriBuku, Peminjaman,
    │   │              DetailPeminjaman, FilterRiwayat, DashboardSummary
    │   ├── factory/   AnggotaFactory
    │   ├── dao/       AnggotaDAO, KategoriDAO, BukuDAO, PeminjamanDAO, DashboardDAO
    │   ├── service/   PerpustakaanService, DashboardService, BaseService, LayananException
    │   └── view/      PerpustakaanGUI (sidebar), panel per halaman, Tema, Ui, Tombol, Ikon
    └── test/java/...  AnggotaPolymorphismTest, PerpustakaanServiceDbTest
```

Alur: **View → Service → DAO → PostgreSQL**. GUI tidak menulis SQL; DAO tidak menghitung denda.
Peminjaman dan pengembalian berjalan dalam satu transaksi JDBC (commit/rollback) dengan `SELECT ... FOR UPDATE`
pada anggota, buku, dan detail untuk mencegah stok ganda atau denda ganda. Operasi database dijalankan
di `SwingWorker` agar jendela tidak membeku.

## Screenshot

> Screenshot dibuat di lingkungan tanpa FlatLaf (memakai L&F cadangan). Dengan FlatLaf, input, combo box, dan
> scrollbar tampil lebih membulat; komponen kustom (tombol, badge, kartu, tabel) sama persis.

| | |
| --- | --- |
| ![Dashboard](screenshots/1-dashboard.png) | ![Anggota](screenshots/2-anggota.png) |
| ![Katalog](screenshots/3-katalog.png) | ![Sirkulasi](screenshots/4-sirkulasi.png) |
| ![Riwayat](screenshots/5-riwayat.png) | |

## Anggota Kelompok

| No | Nama | NIM | Peran |
| --- | --- | --- | --- |
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |
