package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.KategoriBuku;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/** Kelola kategori: tambah, ubah, aktifkan/nonaktifkan. */
class KategoriDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;
    private final JTextField txtNama = TemaHijau.styleField(new JTextField(20));
    private final JTextField txtDeskripsi = TemaHijau.styleField(new JTextField(30));
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Simpan Perubahan");
    private final JButton btnStatus = new JButton("Nonaktifkan");
    private final JTable tbl = Ui.tabel("Nama", "Deskripsi", "Status");
    private List<KategoriBuku> data = new ArrayList<>();

    KategoriDialog(Window induk, PerpustakaanService service) {
        super(induk, "Kelola Kategori Buku", ModalityType.APPLICATION_MODAL);
        this.service = service;

        JPanel konten = new JPanel(new BorderLayout(0, 12));
        konten.setBackground(TemaHijau.BG_CANVAS);
        konten.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        TemaHijau.gayaTombol(btnTambah, TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.PLUS);
        TemaHijau.gayaTombol(btnUbah, TemaHijau.VarianTombol.INFO, TemaHijau.IkonVektor.Jenis.SAVE);
        TemaHijau.gayaTombol(btnStatus, TemaHijau.VarianTombol.WARNING, TemaHijau.IkonVektor.Jenis.ARCHIVE);

        TemaHijau.KartuPanel kartuForm = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY);
        kartuForm.setLayout(new BorderLayout(0, 8));
        kartuForm.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        kartuForm.add(TemaHijau.headerSeksi("Kelola Kategori Buku",
                "Tambah kategori baru atau pilih dari tabel untuk menyunting"), BorderLayout.NORTH);

        JPanel form = Ui.formPanel();
        Ui.baris(form, 0, "Nama", txtNama);
        Ui.baris(form, 1, "Deskripsi", txtDeskripsi);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        tombol.setOpaque(false);
        JButton btnReset = new TemaHijau.TombolModern("Reset",
                TemaHijau.VarianTombol.SECONDARY, TemaHijau.IkonVektor.Jenis.RESET);
        JButton btnTutup = new TemaHijau.TombolModern("Tutup", TemaHijau.VarianTombol.OUTLINE);
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnStatus);
        tombol.add(btnReset);
        tombol.add(btnTutup);
        Ui.baris(form, 2, "", tombol);
        kartuForm.add(form, BorderLayout.CENTER);

        TemaHijau.KartuPanel kartuTabel = new TemaHijau.KartuPanel(14, null);
        kartuTabel.setLayout(new BorderLayout());
        kartuTabel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        kartuTabel.add(Ui.scroll(tbl), BorderLayout.CENTER);

        konten.add(kartuForm, BorderLayout.NORTH);
        konten.add(kartuTabel, BorderLayout.CENTER);
        setContentPane(konten);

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
            }
            aturTombol(i >= 0);
        });
        aturTombol(false);
        setSize(700, 480);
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
