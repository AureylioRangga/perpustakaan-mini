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
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Peminjaman multi-buku dan pengembalian per item. */
public class SirkulasiPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;

    private final JTextField txtCariAnggota = TemaHijau.styleField(new JTextField(14));
    private final JTextField txtCariBuku = TemaHijau.styleField(new JTextField(14));
    private final JTextField txtCariAktif = TemaHijau.styleField(new JTextField(16));
    private final JLabel lblProfil = new JLabel("Pilih anggota untuk melihat aturan pinjam.");
    private final JTable tblAnggota = Ui.tabel("No. KTM", "Nama", "Jenis", "Status");
    private final JTable tblBuku = Ui.tabel("Kode", "Judul", "Penulis", "Tersedia");
    private final JTable tblDaftar = Ui.tabel("Kode", "Judul");
    private final JTable tblAktif = Ui.tabel("ID Item", "No. KTM", "Nama", "Judul", "Tgl Pinjam", "Batas Kembali",
            "Terlambat (hari)", "Denda Sementara");
    private final JButton btnPinjam = new JButton("Pinjam");

    private List<Anggota> dataAnggota = new ArrayList<>();
    private List<Buku> dataBuku = new ArrayList<>();
    private List<DetailPeminjaman> dataAktif = new ArrayList<>();
    private final List<Buku> keranjang = new ArrayList<>();
    private Anggota anggotaTerpilih;
    private int pinjamanAktifAnggota;

    public SirkulasiPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 10));
        setBackground(TemaHijau.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        TemaHijau.gayaTombol(btnPinjam, TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.CHECK);

        JPanel atas = new JPanel(new GridLayout(1, 3, 12, 12));
        atas.setOpaque(false);
        atas.add(panelAnggota());
        atas.add(panelBuku());
        atas.add(panelDaftar());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, atas, panelAktif());
        split.setResizeWeight(0.52);
        split.setBorder(null);
        split.setOpaque(false);
        split.setDividerSize(8);
        add(split, BorderLayout.CENTER);
    }

    private JPanel headerLangkah(String nomor, String judul) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.add(new TemaHijau.BadgeLabel("Langkah " + nomor, TemaHijau.PRIMARY_SOFT, TemaHijau.PRIMARY_DARK));
        JLabel l = new JLabel(judul);
        l.setFont(TemaHijau.font(Font.BOLD, 14));
        l.setForeground(TemaHijau.TEXT_DARK);
        p.add(l);
        return p;
    }

    private JPanel panelAnggota() {
        TemaHijau.KartuPanel p = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY);
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(headerLangkah("1", "Pilih Anggota"), BorderLayout.NORTH);

        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.setOpaque(false);
        JButton btn = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.SEARCH);
        cari.add(txtCariAnggota, BorderLayout.CENTER);
        cari.add(btn, BorderLayout.EAST);
        top.add(cari, BorderLayout.CENTER);

        JPanel profilBox = new JPanel(new BorderLayout());
        profilBox.setBackground(TemaHijau.PRIMARY_MINT_BG);
        profilBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(167, 243, 208), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        lblProfil.setFont(TemaHijau.font(Font.PLAIN, 12));
        lblProfil.setForeground(TemaHijau.PRIMARY_DARK);
        profilBox.add(lblProfil, BorderLayout.CENTER);

        p.add(top, BorderLayout.NORTH);
        p.add(Ui.scroll(tblAnggota), BorderLayout.CENTER);
        p.add(profilBox, BorderLayout.SOUTH);

        btn.addActionListener(e -> muatAnggota());
        txtCariAnggota.addActionListener(e -> muatAnggota());
        tblAnggota.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihAnggota();
            }
        });
        return p;
    }

    private JPanel panelBuku() {
        TemaHijau.KartuPanel p = new TemaHijau.KartuPanel(14, TemaHijau.INFO);
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(headerLangkah("2", "Pilih Buku"), BorderLayout.NORTH);

        JPanel cari = new JPanel(new BorderLayout(6, 0));
        cari.setOpaque(false);
        JButton btn = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.SEARCH);
        cari.add(txtCariBuku, BorderLayout.CENTER);
        cari.add(btn, BorderLayout.EAST);
        top.add(cari, BorderLayout.CENTER);

        JButton tambah = new TemaHijau.TombolModern("Tambah ke Daftar >>",
                TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.PLUS);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bawah.setOpaque(false);
        bawah.add(tambah);

        p.add(top, BorderLayout.NORTH);
        p.add(Ui.scroll(tblBuku), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

        btn.addActionListener(e -> muatBuku());
        txtCariBuku.addActionListener(e -> muatBuku());
        tambah.addActionListener(e -> tambahKeDaftar());
        return p;
    }

    private JPanel panelDaftar() {
        TemaHijau.KartuPanel p = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY_DARK);
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new BorderLayout(0, 2));
        top.setOpaque(false);
        top.add(headerLangkah("3", "Daftar Pinjaman"), BorderLayout.NORTH);
        JLabel catatan = new JLabel("Item belum disimpan hingga tombol Pinjam ditekan");
        catatan.setFont(TemaHijau.font(Font.PLAIN, 11.5f));
        catatan.setForeground(TemaHijau.TEXT_MUTED);
        top.add(catatan, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new BorderLayout(0, 6));
        bawah.setOpaque(false);
        JPanel barisBantu = new JPanel(new GridLayout(1, 2, 6, 0));
        barisBantu.setOpaque(false);
        JButton hapus = new TemaHijau.TombolModern("Hapus Item", TemaHijau.VarianTombol.DANGER);
        JButton reset = new TemaHijau.TombolModern("Reset",
                TemaHijau.VarianTombol.SECONDARY, TemaHijau.IkonVektor.Jenis.RESET);
        barisBantu.add(hapus);
        barisBantu.add(reset);
        bawah.add(barisBantu, BorderLayout.NORTH);
        bawah.add(btnPinjam, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(Ui.scroll(tblDaftar), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);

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
        return p;
    }

    private JPanel panelAktif() {
        TemaHijau.KartuPanel p = new TemaHijau.KartuPanel(14, null);
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(TemaHijau.headerSeksi("Pinjaman Aktif",
                "Pilih satu item yang masih dipinjam lalu klik Kembalikan Item Terpilih"), BorderLayout.WEST);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        cari.setOpaque(false);
        JButton btn = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.SEARCH);
        JButton kembali = new TemaHijau.TombolModern("Kembalikan Item Terpilih",
                TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.RETURN_BOOK);
        cari.add(TemaHijau.labelForm("KTM / nama / buku:"));
        cari.add(txtCariAktif);
        cari.add(btn);
        cari.add(kembali);
        header.add(cari, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);
        p.add(Ui.scroll(tblAktif), BorderLayout.CENTER);

        btn.addActionListener(e -> muatAktif());
        txtCariAktif.addActionListener(e -> muatAktif());
        kembali.addActionListener(e -> kembalikan());
        return p;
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
            lblProfil.setText("<html><b>" + a.getJenis() + "</b> | maks " + a.getBatasPinjam() + " buku | "
                    + a.getLamaPinjam() + " hari | denda " + Ui.rupiah(a.getDendaPerHari()) + "/hari<br>"
                    + "Sedang dipinjam: " + aktif + " | sisa kuota: " + Math.max(0, a.getBatasPinjam() - aktif)
                    + (a.isAktif() ? "" : " | <font color='red'><b>NONAKTIF</b></font>") + "</html>");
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
                baris.add(new Object[]{d.getId(), p.getAnggota().getNoKtm(), p.getAnggota().getNama(),
                        d.getBuku().getJudul(), Ui.tgl(p.getTanggalPinjam()), Ui.tgl(p.getBatasKembali()),
                        d.getHariTerlambat(), Ui.rupiah(d.getDenda())});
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
