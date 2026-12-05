package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.Buku;
import id.tim.perpustakaan.model.KategoriBuku;
import id.tim.perpustakaan.service.LayananException;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class KatalogPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;
    private static final KategoriBuku TANPA_KATEGORI = new KategoriBuku(null, "(tanpa kategori)", null, true);

    private final PerpustakaanService service;
    private final JTextField txtKode = TemaHijau.styleField(new JTextField(12));
    private final JTextField txtIsbn = TemaHijau.styleField(new JTextField(16));
    private final JTextField txtJudul = TemaHijau.styleField(new JTextField(24));
    private final JTextField txtPenulis = TemaHijau.styleField(new JTextField(18));
    private final JTextField txtPenerbit = TemaHijau.styleField(new JTextField(18));
    private final JTextField txtTahun = TemaHijau.styleField(new JTextField(6));
    private final JTextField txtStok = TemaHijau.styleField(new JTextField(6));
    private final JComboBox<KategoriBuku> cmbKategori = TemaHijau.styleCombo(new JComboBox<>());
    private final JTextField txtCari = TemaHijau.styleField(new JTextField(22));
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Simpan Perubahan");
    private final JButton btnArsip = new JButton("Arsipkan");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnKategori = new JButton("Kelola Kategori...");
    private final TemaHijau.BadgeLabel lblJumlah = new TemaHijau.BadgeLabel(
            "0 judul", TemaHijau.PRIMARY_MINT_BG, TemaHijau.PRIMARY_DARK);
    private final JTable tbl = Ui.tabel("Kode", "ISBN", "Judul", "Penulis", "Kategori", "Stok Total", "Tersedia", "Status");
    private List<Buku> data = new ArrayList<>();
    private List<KategoriBuku> semuaKategori = new ArrayList<>();

    public KatalogPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaHijau.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        TemaHijau.gayaTombol(btnTambah, TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.PLUS);
        TemaHijau.gayaTombol(btnUbah, TemaHijau.VarianTombol.INFO, TemaHijau.IkonVektor.Jenis.SAVE);
        TemaHijau.gayaTombol(btnArsip, TemaHijau.VarianTombol.WARNING, TemaHijau.IkonVektor.Jenis.ARCHIVE);
        TemaHijau.gayaTombol(btnReset, TemaHijau.VarianTombol.SECONDARY, TemaHijau.IkonVektor.Jenis.RESET);
        TemaHijau.gayaTombol(btnKategori, TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.CATEGORY);

        JPanel kiri = Ui.formPanel();
        Ui.baris(kiri, 0, "Kode buku *", txtKode);
        Ui.baris(kiri, 1, "ISBN", txtIsbn);
        Ui.baris(kiri, 2, "Judul *", txtJudul);
        Ui.baris(kiri, 3, "Penulis *", txtPenulis);
        JPanel kanan = Ui.formPanel();
        Ui.baris(kanan, 0, "Penerbit", txtPenerbit);
        Ui.baris(kanan, 1, "Tahun terbit", txtTahun);
        Ui.baris(kanan, 2, "Kategori", cmbKategori);
        Ui.baris(kanan, 3, "Stok total", txtStok);
        JPanel form = new JPanel(new GridLayout(1, 2, 18, 0));
        form.setOpaque(false);
        form.add(kiri);
        form.add(kanan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 0));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnArsip);
        tombol.add(btnReset);
        tombol.add(btnKategori);

        TemaHijau.KartuPanel kartuForm = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY);
        kartuForm.setLayout(new BorderLayout(0, 10));
        kartuForm.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        kartuForm.add(TemaHijau.headerSeksi("Data Buku",
                "Kolom bertanda * wajib diisi • Pilih baris pada tabel untuk menyunting atau mengarsipkan"),
                BorderLayout.NORTH);
        kartuForm.add(form, BorderLayout.CENTER);
        kartuForm.add(tombol, BorderLayout.SOUTH);
        add(kartuForm, BorderLayout.NORTH);

        TemaHijau.KartuPanel kartuTabel = new TemaHijau.KartuPanel(14, null);
        kartuTabel.setLayout(new BorderLayout(0, 10));
        kartuTabel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel barAtas = new JPanel(new BorderLayout(10, 0));
        barAtas.setOpaque(false);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        JLabel lblCari = TemaHijau.labelForm("Cari (kode / judul / penulis / kategori):");
        JButton btnCari = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.SEARCH);
        cari.add(lblCari);
        cari.add(txtCari);
        cari.add(btnCari);
        JPanel sisiKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        sisiKanan.setOpaque(false);
        sisiKanan.add(lblJumlah);
        barAtas.add(cari, BorderLayout.WEST);
        barAtas.add(sisiKanan, BorderLayout.EAST);

        kartuTabel.add(barAtas, BorderLayout.NORTH);
        kartuTabel.add(Ui.scroll(tbl), BorderLayout.CENTER);
        add(kartuTabel, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnArsip.addActionListener(e -> arsip());
        btnReset.addActionListener(e -> reset());
        btnCari.addActionListener(e -> muatBuku());
        txtCari.addActionListener(e -> muatBuku());
        btnKategori.addActionListener(e -> {
            new KategoriDialog(SwingUtilities.getWindowAncestor(this), service).setVisible(true);
            muatKategori();
        });
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });
        aturTombol(false);
    }

    /** Membaca form menjadi objek Buku; melempar LayananException jika angka tidak valid. */
    private Buku bacaForm(Long id, boolean aktif) {
        Buku b = new Buku();
        b.setId(id);
        b.setKode(txtKode.getText());
        b.setIsbn(txtIsbn.getText());
        b.setJudul(txtJudul.getText());
        b.setPenulis(txtPenulis.getText());
        b.setPenerbit(txtPenerbit.getText());
        b.setAktif(aktif);
        try {
            String t = txtTahun.getText().trim();
            b.setTahunTerbit(t.isEmpty() ? null : Integer.valueOf(t));
        } catch (NumberFormatException e) {
            throw new LayananException("Tahun terbit harus berupa angka.");
        }
        try {
            String s = txtStok.getText().trim();
            b.setStokTotal(s.isEmpty() ? 0 : Integer.parseInt(s));
        } catch (NumberFormatException e) {
            throw new LayananException("Stok total harus berupa angka bulat.");
        }
        KategoriBuku k = (KategoriBuku) cmbKategori.getSelectedItem();
        b.setIdKategori(k == null ? null : k.getId());
        return b;
    }

    private void tambah() {
        Buku b;
        try {
            b = bacaForm(null, true);
        } catch (LayananException e) {
            Ui.peringatan(this, e.getMessage());
            return;
        }
        Ui.kerja(this, () -> {
            service.simpanBuku(b);
            return null;
        }, v -> {
            Ui.info(this, "Buku \"" + b.getJudul() + "\" berhasil ditambahkan.");
            reset();
        });
    }

    private void ubah() {
        int i = Ui.terpilih(tbl);
        if (i < 0) {
            Ui.peringatan(this, "Pilih buku pada tabel terlebih dahulu.");
            return;
        }
        Buku lama = data.get(i);
        Buku b;
        try {
            b = bacaForm(lama.getId(), lama.isAktif());
        } catch (LayananException e) {
            Ui.peringatan(this, e.getMessage());
            return;
        }
        int selisih = b.getStokTotal() - lama.getStokTotal();
        if ((selisih < 0 || selisih >= 10)
                && !Ui.konfirmasi(this, "Stok total berubah dari " + lama.getStokTotal() + " menjadi "
                + b.getStokTotal() + ". Lanjutkan?")) {
            return;
        }
        Ui.kerja(this, () -> {
            service.simpanBuku(b);
            return null;
        }, v -> {
            Ui.info(this, "Perubahan data buku tersimpan.");
            reset();
        });
    }

    private void arsip() {
        int i = Ui.terpilih(tbl);
        if (i < 0) {
            Ui.peringatan(this, "Pilih buku pada tabel terlebih dahulu.");
            return;
        }
        Buku b = data.get(i);
        boolean aktifkan = !b.isAktif();
        if (!Ui.konfirmasi(this, (aktifkan ? "Aktifkan kembali \"" : "Arsipkan \"") + b.getJudul() + "\"?")) {
            return;
        }
        Ui.kerja(this, () -> {
            service.ubahStatusBuku(b.getId(), aktifkan);
            return null;
        }, v -> reset());
    }

    private void isiFormDariBaris() {
        int i = Ui.terpilih(tbl);
        if (i < 0 || i >= data.size()) {
            aturTombol(false);
            return;
        }
        Buku b = data.get(i);
        txtKode.setText(b.getKode());
        txtIsbn.setText(b.getIsbn() == null ? "" : b.getIsbn());
        txtJudul.setText(b.getJudul());
        txtPenulis.setText(b.getPenulis());
        txtPenerbit.setText(b.getPenerbit() == null ? "" : b.getPenerbit());
        txtTahun.setText(b.getTahunTerbit() == null ? "" : String.valueOf(b.getTahunTerbit()));
        txtStok.setText(String.valueOf(b.getStokTotal()));
        pilihKategori(b.getIdKategori());
        btnArsip.setText(b.isAktif() ? "Arsipkan" : "Aktifkan");
        aturTombol(true);
    }

    private void pilihKategori(Long id) {
        DefaultComboBoxModel<KategoriBuku> m = (DefaultComboBoxModel<KategoriBuku>) cmbKategori.getModel();
        if (id == null) {
            cmbKategori.setSelectedItem(TANPA_KATEGORI);
            return;
        }
        for (int i = 0; i < m.getSize(); i++) {
            if (id.equals(m.getElementAt(i).getId())) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
        for (KategoriBuku k : semuaKategori) {          // kategori nonaktif tetap bisa dipilih saat mengubah
            if (id.equals(k.getId())) {
                m.addElement(k);
                cmbKategori.setSelectedItem(k);
                return;
            }
        }
    }

    private void aturTombol(boolean adaPilihan) {
        btnTambah.setEnabled(!adaPilihan);
        btnUbah.setEnabled(adaPilihan);
        btnArsip.setEnabled(adaPilihan);
    }

    /** Hanya membersihkan form dan pencarian; data di database tidak berubah. */
    private void reset() {
        for (JTextField t : new JTextField[]{txtKode, txtIsbn, txtJudul, txtPenulis, txtPenerbit, txtTahun, txtStok, txtCari}) {
            t.setText("");
        }
        tbl.clearSelection();
        aturTombol(false);
        muat();
    }

    private void muatKategori() {
        Ui.kerja(this, () -> service.daftarKategori(false), hasil -> {
            semuaKategori = hasil;
            DefaultComboBoxModel<KategoriBuku> m = new DefaultComboBoxModel<>();
            m.addElement(TANPA_KATEGORI);
            for (KategoriBuku k : hasil) {
                if (k.isAktif()) {
                    m.addElement(k);
                }
            }
            cmbKategori.setModel(m);
        });
    }

    private void muatBuku() {
        String kata = txtCari.getText();
        Ui.kerja(this, () -> service.cariBuku(kata), hasil -> {
            data = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (Buku b : hasil) {
                baris.add(new Object[]{b.getKode(), b.getIsbn(), b.getJudul(), b.getPenulis(), b.getNamaKategori(),
                        b.getStokTotal(), b.getStokTersedia(), b.isAktif() ? "AKTIF" : "DIARSIPKAN"});
            }
            Ui.isi(tbl, baris);
            lblJumlah.setText(hasil.size() + " judul");
            aturTombol(false);
        });
    }

    @Override
    public void muat() {
        muatKategori();
        muatBuku();
    }
}
