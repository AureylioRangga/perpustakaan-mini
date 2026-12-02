-- Data demo opsional. Jalankan SETELAH schema_postgresql_perpustakaan_mini.sql.
-- Aman dijalankan ulang (ON CONFLICT DO NOTHING).
BEGIN;

INSERT INTO anggota (no_ktm, nama, jenis) VALUES
    ('20001', 'Rina Wulandari', 'Mahasiswa'),
    ('20002', 'Dimas Pratama', 'Mahasiswa'),
    ('20003', 'Salsa Maharani', 'Mahasiswa'),
    ('10001', 'Budi Santoso, M.Kom.', 'Dosen'),
    ('10002', 'Dewi Lestari, M.T.', 'Dosen')
ON CONFLICT (no_ktm) DO NOTHING;

INSERT INTO buku (kode_buku, isbn, judul, penulis, penerbit, tahun_terbit, id_kategori, stok_total, stok_tersedia)
SELECT v.kode, v.isbn, v.judul, v.penulis, v.penerbit, v.tahun, k.id_kategori, v.stok, v.stok
FROM (VALUES
    ('BK-001', '9786020000011', 'Basis Data', 'Abdul Kadir', 'Andi', 2018, 'Teknologi', 3),
    ('BK-002', '9786020000028', 'Algoritma dan Struktur Data', 'Rinaldi Munir', 'Informatika', 2020, 'Teknologi', 2),
    ('BK-003', '9786020000035', 'Pemrograman Java', 'Budi Raharjo', 'Informatika', 2019, 'Teknologi', 4),
    ('BK-004', '9786020000042', 'Statistika Dasar', 'Sudjana', 'Tarsito', 2016, 'Pendidikan', 2),
    ('BK-005', '9786020000059', 'Laskar Pelangi', 'Andrea Hirata', 'Bentang', 2005, 'Fiksi', 2),
    ('BK-006', '9786020000066', 'Sapiens', 'Yuval Noah Harari', 'KPG', 2017, 'Nonfiksi', 1)
) AS v(kode, isbn, judul, penulis, penerbit, tahun, kategori, stok)
JOIN kategori_buku k ON k.nama_kategori = v.kategori
ON CONFLICT (kode_buku) DO NOTHING;

COMMIT;
