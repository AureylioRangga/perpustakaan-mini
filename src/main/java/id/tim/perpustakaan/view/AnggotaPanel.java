package id.tim.perpustakaan.view;

import id.tim.perpustakaan.factory.AnggotaFactory;
import id.tim.perpustakaan.model.Anggota;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnggotaPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;
    private final Consumer<String> lihatRiwayat;
    private final AnggotaFactory factory = new AnggotaFactory();

    private final JTextField txtNoKtm = TemaHijau.styleField(new JTextField(16));
    private final JTextField txtNama = TemaHijau.styleField(new JTextField(24));
    private final JComboBox<String> cmbJenis = TemaHijau.styleCombo(new JComboBox<>(new String[]{"Mahasiswa", "Dosen"}));
    private final JTextField txtCari = TemaHijau.styleField(new JTextField(20));
    private final JButton btnTambah = new JButton("Tambah");
    private final JButton btnUbah = new JButton("Simpan Perubahan");
    private final JButton btnStatus = new JButton("Nonaktifkan");
    private final JButton btnRiwayat = new JButton("Lihat Riwayat");
    private final JButton btnReset = new JButton("Reset");
    private final TemaHijau.BadgeLabel lblJumlah = new TemaHijau.BadgeLabel(
            "0 anggota", TemaHijau.PRIMARY_MINT_BG, TemaHijau.PRIMARY_DARK);
    private final JTable tbl = Ui.tabel("No. KTM", "Nama", "Jenis", "Status", "Batas Pinjam", "Lama Pinjam", "Denda/Hari");
    private List<Anggota> data = new ArrayList<>();

    public AnggotaPanel(PerpustakaanService service, Consumer<String> lihatRiwayat) {
        this.service = service;
        this.lihatRiwayat = lihatRiwayat;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaHijau.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        TemaHijau.gayaTombol(btnTambah, TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.PLUS);
        TemaHijau.gayaTombol(btnUbah, TemaHijau.VarianTombol.INFO, TemaHijau.IkonVektor.Jenis.SAVE);
        TemaHijau.gayaTombol(btnStatus, TemaHijau.VarianTombol.WARNING, TemaHijau.IkonVektor.Jenis.ARCHIVE);
        TemaHijau.gayaTombol(btnRiwayat, TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.RIWAYAT);
        TemaHijau.gayaTombol(btnReset, TemaHijau.VarianTombol.SECONDARY, TemaHijau.IkonVektor.Jenis.RESET);

        TemaHijau.KartuPanel kartuForm = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY);
        kartuForm.setLayout(new BorderLayout(0, 10));
        kartuForm.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        kartuForm.add(TemaHijau.headerSeksi("Data Anggota",
                "Tambah anggota baru atau pilih baris tabel untuk mengubah data & status"), BorderLayout.NORTH);

        JPanel form = Ui.formPanel();
        Ui.baris(form, 0, "No. KTM", txtNoKtm);
        Ui.baris(form, 1, "Nama", txtNama);
        Ui.baris(form, 2, "Jenis", cmbJenis);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        tombol.setOpaque(false);
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnStatus);
        tombol.add(btnRiwayat);
        tombol.add(btnReset);
        Ui.baris(form, 3, "", tombol);
        kartuForm.add(form, BorderLayout.CENTER);
        add(kartuForm, BorderLayout.NORTH);

        TemaHijau.KartuPanel kartuTabel = new TemaHijau.KartuPanel(14, null);
        kartuTabel.setLayout(new BorderLayout(0, 10));
        kartuTabel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel barAtas = new JPanel(new BorderLayout(10, 0));
        barAtas.setOpaque(false);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cari.setOpaque(false);
        JLabel lblCari = TemaHijau.labelForm("Cari (KTM / nama):");
        JButton btnCari = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.SEARCH);
        cari.add(lblCari);
        cari.add(txtCari);
        cari.add(btnCari);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        kanan.setOpaque(false);
        kanan.add(lblJumlah);
        barAtas.add(cari, BorderLayout.WEST);
        barAtas.add(kanan, BorderLayout.EAST);

        kartuTabel.add(barAtas, BorderLayout.NORTH);
        kartuTabel.add(Ui.scroll(tbl), BorderLayout.CENTER);
        add(kartuTabel, BorderLayout.CENTER);

        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnStatus.addActionListener(e -> ubahStatus());
        btnRiwayat.addActionListener(e -> {
            int i = Ui.terpilih(tbl);
            if (i >= 0) {
                lihatRiwayat.accept(data.get(i).getNoKtm());
            }
        });
        btnReset.addActionListener(e -> reset());
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        tbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBaris();
            }
        });
        aturTombol(false);
    }

    private Anggota buatAnggota(String status) {
        // Percabangan jenis hanya ada di AnggotaFactory; selanjutnya cukup lewat tipe Anggota.
        return factory.buat((String) cmbJenis.getSelectedItem(), txtNama.getText(), txtNoKtm.getText().trim(), status);
    }

    private void tambah() {
        Anggota a = buatAnggota(Anggota.STATUS_AKTIF);
        Ui.kerja(this, () -> {
            service.simpanAnggota(a);
            return null;
        }, v -> {
            Ui.info(this, "Anggota " + a.getNama() + " berhasil ditambahkan.");
            reset();
        });
    }

    private void ubah() {
        int i = Ui.terpilih(tbl);
        if (i < 0) {
            Ui.peringatan(this, "Pilih anggota pada tabel terlebih dahulu.");
            return;
        }
        Anggota a = buatAnggota(data.get(i).getStatus());
        Ui.kerja(this, () -> {
            service.ubahAnggota(a);
            return null;
        }, v -> {
            Ui.info(this, "Perubahan data anggota tersimpan.");
            reset();
        });
    }

    private void ubahStatus() {
        int i = Ui.terpilih(tbl);
        if (i < 0) {
            Ui.peringatan(this, "Pilih anggota pada tabel terlebih dahulu.");
            return;
        }
        Anggota lama = data.get(i);
        boolean aktifkan = !lama.isAktif();
        if (!Ui.konfirmasi(this, (aktifkan ? "Aktifkan kembali " : "Nonaktifkan ") + lama.getNama() + "?")) {
            return;
        }
        Anggota baru = factory.buat(lama.getJenis(), lama.getNama(), lama.getNoKtm(),
                aktifkan ? Anggota.STATUS_AKTIF : Anggota.STATUS_NONAKTIF);
        Ui.kerja(this, () -> {
            service.ubahAnggota(baru);
            return null;
        }, v -> reset());
    }

    private void isiFormDariBaris() {
        int i = Ui.terpilih(tbl);
        if (i < 0 || i >= data.size()) {
            aturTombol(false);
            return;
        }
        Anggota a = data.get(i);
        txtNoKtm.setText(a.getNoKtm());
        txtNama.setText(a.getNama());
        cmbJenis.setSelectedItem(a.getJenis());
        btnStatus.setText(a.isAktif() ? "Nonaktifkan" : "Aktifkan");
        aturTombol(true);
    }

    private void aturTombol(boolean adaPilihan) {
        txtNoKtm.setEditable(!adaPilihan);   // KTM adalah identitas unik dan tidak diubah
        btnTambah.setEnabled(!adaPilihan);
        btnUbah.setEnabled(adaPilihan);
        btnStatus.setEnabled(adaPilihan);
        btnRiwayat.setEnabled(adaPilihan);
    }

    /** Hanya membersihkan form dan pencarian; data di database tidak berubah. */
    private void reset() {
        txtNoKtm.setText("");
        txtNama.setText("");
        txtCari.setText("");
        cmbJenis.setSelectedIndex(0);
        tbl.clearSelection();
        aturTombol(false);
        muat();
    }

    @Override
    public void muat() {
        String kata = txtCari.getText();
        Ui.kerja(this, () -> service.daftarAnggota(kata), hasil -> {
            data = hasil;
            List<Object[]> baris = new ArrayList<>();
            for (Anggota a : hasil) {
                baris.add(new Object[]{a.getNoKtm(), a.getNama(), a.getJenis(), a.getStatus(),
                        a.getBatasPinjam() + " buku", a.getLamaPinjam() + " hari", Ui.rupiah(a.getDendaPerHari())});
            }
            Ui.isi(tbl, baris);
            lblJumlah.setText(hasil.size() + " anggota");
            aturTombol(false);
        });
    }
}
