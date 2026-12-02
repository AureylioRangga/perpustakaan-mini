package id.tim.perpustakaan.view;

import id.tim.perpustakaan.factory.AnggotaFactory;
import id.tim.perpustakaan.model.Anggota;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnggotaPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private final PerpustakaanService service;
    private final Consumer<String> lihatRiwayat;
    private final AnggotaFactory factory = new AnggotaFactory();

    private final JTextField txtNoKtm = new JTextField(16);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Mahasiswa", "Dosen"});
    private final JTextField txtCari = new JTextField(18);
    private final JButton btnTambah = Ui.tombol("Simpan Anggota");
    private final JButton btnUbah = Ui.tombol("Simpan Perubahan");
    private final Tombol btnStatus = Ui.tombol("Nonaktifkan");
    private final JButton btnRiwayat = Ui.tombol("Lihat Riwayat");
    private final JButton btnReset = Ui.tombol("Reset");
    private final JTable tbl = Ui.tabel("No. KTM", "Nama", "Jenis", "Status", "Batas Pinjam", "Lama Pinjam", "Denda/Hari");
    private List<Anggota> data = new ArrayList<>();

    public AnggotaPanel(PerpustakaanService service, Consumer<String> lihatRiwayat) {
        this.service = service;
        this.lihatRiwayat = lihatRiwayat;
        setLayout(new BorderLayout());
        setBackground(Tema.BG);

        JPanel kolom = new JPanel(new GridLayout(1, 3, 14, 0));
        kolom.setOpaque(false);
        kolom.add(Ui.kolom("No. KTM", txtNoKtm));
        kolom.add(Ui.kolom("Nama Lengkap", txtNama));
        kolom.add(Ui.kolom("Jenis Anggota", cmbJenis));
        JPanel formIsi = new JPanel(new BorderLayout(0, 14));
        formIsi.setOpaque(false);
        formIsi.add(kolom, BorderLayout.NORTH);
        formIsi.add(Ui.barisTombol(FlowLayout.LEFT, btnTambah, btnUbah, btnStatus, btnRiwayat, btnReset), BorderLayout.SOUTH);

        Ui.cari(txtCari, "Cari nomor KTM atau nama anggota...");
        JButton btnCari = Ui.tombol("Cari");
        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        cari.add(txtCari, BorderLayout.CENTER);
        cari.add(btnCari, BorderLayout.EAST);
        Ui.badge(tbl, null, 3);
        Ui.lebar(tbl, 14, 30, 14, 14, 14, 14, 14);
        JPanel daftarIsi = new JPanel(new BorderLayout(0, 10));
        daftarIsi.setOpaque(false);
        daftarIsi.add(cari, BorderLayout.NORTH);
        daftarIsi.add(Ui.scroll(tbl), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(Ui.kartu("Data Anggota", formIsi), BorderLayout.NORTH);
        isi.add(Ui.kartu("Daftar Anggota", daftarIsi), BorderLayout.CENTER);

        Tombol btnBaru = Ui.tombol("Tambah Anggota");
        btnBaru.addActionListener(e -> {
            reset();
            txtNoKtm.requestFocusInWindow();
        });
        add(Ui.halaman("Anggota", "Kelola data mahasiswa dan dosen anggota perpustakaan.",
                Ui.barisTombol(FlowLayout.RIGHT, btnBaru), isi), BorderLayout.CENTER);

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
        btnStatus.setJenis(a.isAktif() ? Tombol.Jenis.DANGER : Tombol.Jenis.PRIMARY);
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
            aturTombol(false);
        });
    }
}
