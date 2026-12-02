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
import javax.swing.JScrollPane;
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
    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtIsbn = new JTextField(16);
    private final JTextField txtJudul = new JTextField(24);
    private final JTextField txtPenulis = new JTextField(18);
    private final JTextField txtPenerbit = new JTextField(18);
    private final JTextField txtTahun = new JTextField(6);
    private final JTextField txtStok = new JTextField(6);
    private final JComboBox<KategoriBuku> cmbKategori = new JComboBox<>();
    private final JTextField txtCari = new JTextField(20);
    private final JButton btnTambah = Ui.tombol("Simpan Buku");
    private final JButton btnUbah = Ui.tombol("Simpan Perubahan");
    private final Tombol btnArsip = Ui.tombol("Arsipkan");
    private final JButton btnReset = Ui.tombol("Reset");
    private final JButton btnKategori = Ui.tombol("Kelola Kategori...");
    private final JTable tbl = Ui.tabel("Kode", "ISBN", "Judul", "Penulis", "Kategori", "Stok Total", "Tersedia", "Status");
    private List<Buku> data = new ArrayList<>();
    private List<KategoriBuku> semuaKategori = new ArrayList<>();

    public KatalogPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(Tema.BG);

        JPanel kolom = new JPanel(new GridLayout(2, 4, 14, 10));
        kolom.setOpaque(false);
        kolom.add(Ui.kolom("Kode Buku *", txtKode));
        kolom.add(Ui.kolom("ISBN", txtIsbn));
        kolom.add(Ui.kolom("Judul *", txtJudul));
        kolom.add(Ui.kolom("Penulis *", txtPenulis));
        kolom.add(Ui.kolom("Penerbit", txtPenerbit));
        kolom.add(Ui.kolom("Tahun Terbit", txtTahun));
        kolom.add(Ui.kolom("Kategori", cmbKategori));
        kolom.add(Ui.kolom("Stok Total", txtStok));
        JPanel formIsi = new JPanel(new BorderLayout(0, 14));
        formIsi.setOpaque(false);
        formIsi.add(kolom, BorderLayout.NORTH);
        formIsi.add(Ui.barisTombol(FlowLayout.LEFT, btnTambah, btnUbah, btnArsip, btnReset), BorderLayout.SOUTH);

        Ui.cari(txtCari, "Cari kode, judul, penulis, atau kategori...");
        JButton btnCari = Ui.tombol("Cari");
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(txtCari, BorderLayout.CENTER);
        cari.add(btnCari, BorderLayout.EAST);
        Ui.badge(tbl, null, 6, 7);
        Ui.lebar(tbl, 10, 14, 26, 18, 14, 9, 10, 12);
        JPanel daftarIsi = new JPanel(new BorderLayout(0, 10));
        daftarIsi.setOpaque(false);
        daftarIsi.add(cari, BorderLayout.NORTH);
        daftarIsi.add(Ui.scroll(tbl), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(Ui.kartu("Data Buku", formIsi), BorderLayout.NORTH);
        isi.add(Ui.kartu("Daftar Buku", daftarIsi), BorderLayout.CENTER);

        Tombol btnBaru = Ui.tombol("Tambah Buku");
        btnBaru.addActionListener(e -> {
            reset();
            txtKode.requestFocusInWindow();
        });
        add(Ui.halaman("Katalog Buku", "Kelola koleksi buku, kategori, dan stok eksemplar.",
                Ui.barisTombol(FlowLayout.RIGHT, btnKategori, btnBaru), isi), BorderLayout.CENTER);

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
        btnArsip.setJenis(b.isAktif() ? Tombol.Jenis.DANGER : Tombol.Jenis.PRIMARY);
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
            aturTombol(false);
        });
    }

    @Override
    public void muat() {
        muatKategori();
        muatBuku();
    }
}
