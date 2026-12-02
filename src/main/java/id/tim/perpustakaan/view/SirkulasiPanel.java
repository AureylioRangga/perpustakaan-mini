package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.Anggota;
import id.tim.perpustakaan.model.Buku;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.Peminjaman;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Peminjaman multi-buku dan pengembalian per item. */
public class SirkulasiPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;

    private final JTextField txtCariAnggota = new JTextField(14);
    private final JTextField txtCariBuku = new JTextField(14);
    private final JTextField txtCariAktif = new JTextField(14);
    private final JLabel lblProfil = new JLabel("Pilih anggota untuk melihat aturan pinjam.");
    private final JLabel lblJumlah = new JLabel("0 buku");
    private final JTable tblAnggota = Ui.tabel("No. KTM", "Nama", "Jenis", "Status");
    private final JTable tblBuku = Ui.tabel("Kode", "Judul", "Penulis", "Tersedia");
    private final JTable tblDaftar = Ui.tabel("Kode", "Judul");
    private final JTable tblAktif = Ui.tabel("Nama", "Judul", "Batas Kembali", "Telat", "Denda", "Status");
    private final JButton btnPinjam = Ui.tombol("Pinjam");

    private List<Anggota> dataAnggota = new ArrayList<>();
    private List<Buku> dataBuku = new ArrayList<>();
    private List<DetailPeminjaman> dataAktif = new ArrayList<>();
    private final List<Buku> keranjang = new ArrayList<>();
    private Anggota anggotaTerpilih;
    private int pinjamanAktifAnggota;

    public SirkulasiPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(Tema.BG);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        tempatkan(isi, panelAnggota(), 0, 0, 0.5);
        tempatkan(isi, panelBuku(), 1, 0, 0.5);
        tempatkan(isi, panelDaftar(), 0, 1, 0.5);
        tempatkan(isi, panelAktif(), 1, 1, 0.5);

        Tombol btnMuat = Ui.tombol("Muat Ulang");
        btnMuat.addActionListener(e -> muat());
        add(Ui.halaman("Sirkulasi", "Proses peminjaman dan pengembalian buku. Denda dihitung otomatis.",
                Ui.barisTombol(FlowLayout.RIGHT, btnMuat), isi), BorderLayout.CENTER);

        Ui.penanda(tblBuku, this::sudahDipilih);
        Ui.badge(tblBuku, this::sudahDipilih, 3);
        Ui.badge(tblAktif, null, 5);
        Ui.badge(tblAnggota, null, 3);
        Ui.lebar(tblAnggota, 14, 30, 16, 14);
        Ui.lebar(tblBuku, 12, 34, 28, 14);
        Ui.lebar(tblDaftar, 20, 60);
        Ui.lebar(tblAktif, 16, 20, 19, 9, 14, 22);
    }

    private static void tempatkan(JPanel induk, JPanel isi, int x, int y, double lebar) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.weightx = lebar;
        g.weighty = 0.5;
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, y == 0 ? 14 : 0, x == 0 ? 14 : 0);
        isi.setPreferredSize(new java.awt.Dimension(100, 100));   // lebar ditentukan bobot, bukan isi
        induk.add(isi, g);
    }

    /** true jika buku pada baris model ke-i sudah ada di daftar pinjaman (dipakai untuk penanda visual). */
    private boolean sudahDipilih(int i) {
        if (i < 0 || i >= dataBuku.size()) {
            return false;
        }
        Long id = dataBuku.get(i).getId();
        return keranjang.stream().anyMatch(x -> x.getId().equals(id));
    }

    private JPanel panelAnggota() {
        Ui.cari(txtCariAnggota, "Cari KTM atau nama...");
        JButton btn = Ui.tombol("Cari");
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(txtCariAnggota, BorderLayout.CENTER);
        cari.add(btn, BorderLayout.EAST);
        lblProfil.setFont(Tema.biasa(12f));
        lblProfil.setForeground(Tema.TEKS);
        Ui.Kartu profil = new Ui.Kartu(new BorderLayout());
        profil.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        profil.add(lblProfil, BorderLayout.CENTER);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(cari, BorderLayout.NORTH);
        isi.add(Ui.scroll(tblAnggota), BorderLayout.CENTER);
        isi.add(profil, BorderLayout.SOUTH);
        btn.addActionListener(e -> muatAnggota());
        txtCariAnggota.addActionListener(e -> muatAnggota());
        tblAnggota.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihAnggota();
            }
        });
        return Ui.kartu("1. Pilih Anggota", isi);
    }

    private JPanel panelBuku() {
        Ui.cari(txtCariBuku, "Cari kode, judul, penulis...");
        JButton btn = Ui.tombol("Cari");
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(txtCariBuku, BorderLayout.CENTER);
        cari.add(btn, BorderLayout.EAST);
        JButton tambah = Ui.tombol("Tambah ke Daftar");
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(cari, BorderLayout.NORTH);
        isi.add(Ui.scroll(tblBuku), BorderLayout.CENTER);
        isi.add(Ui.barisTombol(FlowLayout.RIGHT, tambah), BorderLayout.SOUTH);
        btn.addActionListener(e -> muatBuku());
        txtCariBuku.addActionListener(e -> muatBuku());
        tambah.addActionListener(e -> tambahKeDaftar());
        return Ui.kartu("2. Pilih Buku", isi);
    }

    private JPanel panelDaftar() {
        JButton hapus = Ui.tombol("Hapus Item");
        JButton reset = Ui.tombol("Reset");
        btnPinjam.setFont(Tema.tebal(14f));
        lblJumlah.setFont(Tema.tebal(12f));
        lblJumlah.setForeground(Tema.TEKS_2);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(lblJumlah, BorderLayout.NORTH);
        isi.add(Ui.scroll(tblDaftar), BorderLayout.CENTER);
        isi.add(Ui.barisTombol(FlowLayout.RIGHT, hapus, reset, btnPinjam), BorderLayout.SOUTH);
        hapus.addActionListener(e -> {
            int i = Ui.terpilih(tblDaftar);
            if (i < 0) {
                Ui.peringatan(this, "Pilih item pada daftar pinjaman yang ingin dihapus.");
                return;
            }
            keranjang.remove(i);
            tampilkanDaftar();
        });
        reset.addActionListener(e -> reset());
        btnPinjam.addActionListener(e -> pinjam());
        return Ui.kartu("3. Daftar Pinjaman (belum disimpan)", isi);
    }

    private JPanel panelAktif() {
        Ui.cari(txtCariAktif, "Cari KTM, nama, atau judul buku...");
        JButton btn = Ui.tombol("Cari");
        JButton kembali = Ui.tombol("Kembalikan Item Terpilih");
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(txtCariAktif, BorderLayout.CENTER);
        cari.add(btn, BorderLayout.EAST);
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setOpaque(false);
        isi.add(cari, BorderLayout.NORTH);
        isi.add(Ui.scroll(tblAktif), BorderLayout.CENTER);
        isi.add(Ui.barisTombol(FlowLayout.RIGHT, kembali), BorderLayout.SOUTH);
        btn.addActionListener(e -> muatAktif());
        txtCariAktif.addActionListener(e -> muatAktif());
        kembali.addActionListener(e -> kembalikan());
        return Ui.kartu("Pinjaman Aktif (pilih item lalu kembalikan)", isi);
    }

    // ------------------------------------------------------------------ aksi

    private void pilihAnggota() {
        int i = Ui.terpilih(tblAnggota);
        if (i < 0 || i >= dataAnggota.size()) {
            anggotaTerpilih = null;
            pinjamanAktifAnggota = 0;
            lblProfil.setText("Pilih anggota untuk melihat aturan pinjam.");
            return;
        }
        Anggota a = dataAnggota.get(i);
        Ui.kerja(this, () -> service.jumlahPinjamanAktif(a.getNoKtm()), aktif -> {
            anggotaTerpilih = a;
            pinjamanAktifAnggota = aktif;
            // Semua angka aturan berasal dari objek bertipe Anggota (polymorphism).
            lblProfil.setText("<html><b style='font-size:13px'>" + a.getNama() + "</b><br><b>" + a.getJenis() + "</b> | maks " + a.getBatasPinjam() + " buku | "
                    + a.getLamaPinjam() + " hari | denda " + Ui.rupiah(a.getDendaPerHari()) + "/hari<br>"
                    + "Sedang dipinjam: " + aktif + " | sisa kuota: " + Math.max(0, a.getBatasPinjam() - aktif)
                    + (a.isAktif() ? "" : " | <font color='red'>NONAKTIF</font>") + "</html>");
            txtCariAktif.setText(a.getNoKtm());
            muatAktif();
        });
    }

    private void tambahKeDaftar() {
        if (anggotaTerpilih == null) {
            Ui.peringatan(this, "Pilih anggota terlebih dahulu.");
            return;
        }
        if (!anggotaTerpilih.isAktif()) {
            Ui.peringatan(this, "Anggota berstatus NONAKTIF dan tidak dapat meminjam.");
            return;
        }
        int i = Ui.terpilih(tblBuku);
        if (i < 0) {
            Ui.peringatan(this, "Pilih buku pada tabel buku terlebih dahulu.");
            return;
        }
        Buku b = dataBuku.get(i);
        long sudah = keranjang.stream().filter(x -> x.getId().equals(b.getId())).count();
        if (sudah >= b.getStokTersedia()) {
            Ui.peringatan(this, "Stok \"" + b.getJudul() + "\" tidak mencukupi (tersedia " + b.getStokTersedia() + ").");
            return;
        }
        int batas = anggotaTerpilih.getBatasPinjam();
        if (pinjamanAktifAnggota + keranjang.size() + 1 > batas) {
            Ui.peringatan(this, "Batas pinjam " + anggotaTerpilih.getJenis() + " adalah " + batas
                    + " buku. Saat ini " + pinjamanAktifAnggota + " sedang dipinjam dan " + keranjang.size()
                    + " ada di daftar.");
            return;
        }
        keranjang.add(b);
        tampilkanDaftar();
    }

    private void tampilkanDaftar() {
        List<Object[]> baris = new ArrayList<>();
        for (Buku b : keranjang) {
            baris.add(new Object[]{b.getKode(), b.getJudul()});
        }
        Ui.isi(tblDaftar, baris);
        lblJumlah.setText(keranjang.size() + " buku dipilih");
        tblBuku.repaint();
    }

    private void pinjam() {
        if (anggotaTerpilih == null) {
            Ui.peringatan(this, "Pilih anggota terlebih dahulu.");
            return;
        }
        if (keranjang.isEmpty()) {
            Ui.peringatan(this, "Daftar pinjaman masih kosong. Tambahkan minimal satu buku.");
            return;
        }
        String ktm = anggotaTerpilih.getNoKtm();
        List<Long> ids = keranjang.stream().map(Buku::getId).collect(Collectors.toList());
        Ui.kerja(this, () -> service.pinjam(ktm, ids), (Peminjaman p) -> {
            Ui.info(this, "Peminjaman berhasil: " + p.getDetails().size() + " buku untuk "
                    + p.getAnggota().getNama() + ".\nBatas kembali: " + Ui.tgl(p.getBatasKembali()));
            keranjang.clear();
            tampilkanDaftar();
            muatBuku();
            pilihAnggota();     // muat ulang kuota dan pinjaman aktif
        });
    }

    private void kembalikan() {
        int i = Ui.terpilih(tblAktif);
        if (i < 0) {
            Ui.peringatan(this, "Pilih item yang masih dipinjam pada tabel pinjaman aktif.");
            return;
        }
        DetailPeminjaman d = dataAktif.get(i);
        if (!Ui.konfirmasi(this, "Kembalikan \"" + d.getBuku().getJudul() + "\" dari "
                + d.getPeminjaman().getAnggota().getNama() + "?")) {
            return;
        }
        Ui.kerja(this, () -> service.kembalikan(d.getId()), (DetailPeminjaman hasil) -> {
            Ui.info(this, "Buku dikembalikan.\nHari terlambat: " + hasil.getHariTerlambat()
                    + "\nDenda: " + Ui.rupiah(hasil.getDenda()));
            muatBuku();
            if (anggotaTerpilih != null) {
                pilihAnggota();
            } else {
                muatAktif();
            }
        });
    }

    /** Hanya membersihkan input, pilihan, dan daftar pinjaman; data di database tidak berubah. */
    private void reset() {
        txtCariAnggota.setText("");
        txtCariBuku.setText("");
        txtCariAktif.setText("");
        keranjang.clear();
        tampilkanDaftar();
        tblAnggota.clearSelection();
        tblBuku.clearSelection();
        anggotaTerpilih = null;
        pinjamanAktifAnggota = 0;
        lblProfil.setText("Pilih anggota untuk melihat aturan pinjam.");
        lblJumlah.setText("0 buku dipilih");
        muat();
    }

    // ---------------------------------------------------------------- memuat

    private void muatAnggota() {
        String kata = txtCariAnggota.getText();
        Ui.kerja(this, () -> service.daftarAnggota(kata), hasil -> {
            dataAnggota = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (Anggota a : hasil) {
                baris.add(new Object[]{a.getNoKtm(), a.getNama(), a.getJenis(), a.getStatus()});
            }
            Ui.isi(tblAnggota, baris);
        });
    }

    private void muatBuku() {
        String kata = txtCariBuku.getText();
        Ui.kerja(this, () -> service.cariBukuAktif(kata), hasil -> {
            dataBuku = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (Buku b : hasil) {
                baris.add(new Object[]{b.getKode(), b.getJudul(), b.getPenulis(), b.getStokTersedia()});
            }
            Ui.isi(tblBuku, baris);
        });
    }

    private void muatAktif() {
        String kata = txtCariAktif.getText();
        Ui.kerja(this, () -> service.daftarPinjamanAktif(kata, null), hasil -> {
            dataAktif = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (DetailPeminjaman d : hasil) {
                Peminjaman p = d.getPeminjaman();
                baris.add(new Object[]{p.getAnggota().getNama(),
                        d.getBuku().getJudul(), Ui.tgl(p.getBatasKembali()),
                        d.getHariTerlambat(), Ui.rupiah(d.getDenda()),
                        d.getHariTerlambat() > 0 ? "TERLAMBAT" : "DIPINJAM"});
            }
            Ui.isi(tblAktif, baris);
        });
    }

    @Override
    public void muat() {
        muatAnggota();
        muatBuku();
        muatAktif();
    }
}
