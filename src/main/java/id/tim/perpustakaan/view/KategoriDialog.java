package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.KategoriBuku;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/** Kelola kategori: tambah, ubah, aktifkan/nonaktifkan. */
class KategoriDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtDeskripsi = new JTextField(30);
    private final JButton btnTambah = Ui.tombol("Tambah");
    private final JButton btnUbah = Ui.tombol("Simpan Perubahan");
    private final Tombol btnStatus = Ui.tombol("Nonaktifkan");
    private final JTable tbl = Ui.tabel("Nama", "Deskripsi", "Status");
    private List<KategoriBuku> data = new ArrayList<>();

    KategoriDialog(Window induk, PerpustakaanService service) {
        super(induk, "Kelola Kategori Buku", ModalityType.APPLICATION_MODAL);
        this.service = service;
        getContentPane().setBackground(Tema.BG);
        setLayout(new BorderLayout());

        JPanel kolom = new JPanel(new GridLayout(1, 2, 14, 0));
        kolom.setOpaque(false);
        kolom.add(Ui.kolom("Nama Kategori", txtNama));
        kolom.add(Ui.kolom("Deskripsi", txtDeskripsi));
        JButton btnReset = Ui.tombol("Reset");
        JButton btnTutup = Ui.tombol("Tutup");
        JPanel formIsi = new JPanel(new BorderLayout(0, 12));
        formIsi.setOpaque(false);
        formIsi.add(kolom, BorderLayout.NORTH);
        formIsi.add(Ui.barisTombol(FlowLayout.LEFT, btnTambah, btnUbah, btnStatus, btnReset, btnTutup), BorderLayout.SOUTH);
        Ui.badge(tbl, null, 2);
        Ui.lebar(tbl, 24, 50, 14);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(Ui.kartu("Kategori", formIsi), BorderLayout.NORTH);
        isi.add(Ui.kartu("Daftar Kategori", Ui.scroll(tbl)), BorderLayout.CENTER);
        add(Ui.halaman("Kelola Kategori", "Tambah, ubah, atau nonaktifkan kategori buku.", null, isi), BorderLayout.CENTER);

        btnTambah.addActionListener(e -> simpan(null, true));
        btnUbah.addActionListener(e -> {
            int i = Ui.terpilih(tbl);
            if (i >= 0) {
                simpan(data.get(i).getId(), data.get(i).isAktif());
            }
        });
        btnStatus.addActionListener(e -> {
            int i = Ui.terpilih(tbl);
            if (i >= 0) {
                KategoriBuku k = data.get(i);
                k.setAktif(!k.isAktif());
                kirim(k);
            }
        });
        btnReset.addActionListener(e -> reset());
        btnTutup.addActionListener(e -> dispose());
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int i = Ui.terpilih(tbl);
            if (i >= 0 && i < data.size()) {
                txtNama.setText(data.get(i).getNama());
                txtDeskripsi.setText(data.get(i).getDeskripsi() == null ? "" : data.get(i).getDeskripsi());
                btnStatus.setText(data.get(i).isAktif() ? "Nonaktifkan" : "Aktifkan");
                btnStatus.setJenis(data.get(i).isAktif() ? Tombol.Jenis.DANGER : Tombol.Jenis.PRIMARY);
            }
            aturTombol(i >= 0);
        });
        aturTombol(false);
        setSize(760, 560);
        setLocationRelativeTo(induk);
        muat();
    }

    private void simpan(Long id, boolean aktif) {
        KategoriBuku k = new KategoriBuku(id, txtNama.getText(), txtDeskripsi.getText().trim(), aktif);
        kirim(k);
    }

    private void kirim(KategoriBuku k) {
        Ui.kerja(this, () -> {
            service.simpanKategori(k);
            return null;
        }, v -> reset());
    }

    private void aturTombol(boolean ada) {
        btnTambah.setEnabled(!ada);
        btnUbah.setEnabled(ada);
        btnStatus.setEnabled(ada);
    }

    private void reset() {
        txtNama.setText("");
        txtDeskripsi.setText("");
        tbl.clearSelection();
        aturTombol(false);
        muat();
    }

    private void muat() {
        Ui.kerja(this, () -> service.daftarKategori(false), hasil -> {
            data = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (KategoriBuku k : hasil) {
                baris.add(new Object[]{k.getNama(), k.getDeskripsi(), k.isAktif() ? "AKTIF" : "NONAKTIF"});
            }
            Ui.isi(tbl, baris);
        });
    }
}
