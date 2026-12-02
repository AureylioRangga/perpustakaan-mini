package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.FilterRiwayat;
import id.tim.perpustakaan.model.Peminjaman;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class RiwayatPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;
    private static final String[] LABEL_STATUS = {"Semua", "Sedang dipinjam", "Dikembalikan", "Terlambat"};
    private static final String[] NILAI_STATUS = {null, DetailPeminjaman.DIPINJAM, DetailPeminjaman.DIKEMBALIKAN,
            FilterRiwayat.TERLAMBAT};

    private final PerpustakaanService service;
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JTextField txtAnggota = new JTextField(12);
    private final JTextField txtBuku = new JTextField(12);
    private final JComboBox<String> cmbStatus = new JComboBox<>(LABEL_STATUS);
    private final JLabel lblRingkas = new JLabel(" ");
    private final JTable tbl = Ui.tabel("ID", "No. KTM", "Nama", "Judul", "Tgl Pinjam",
            "Batas Kembali", "Tgl Kembali", "Telat", "Denda", "Status");

    public RiwayatPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(Tema.BG);

        txtDari.putClientProperty("JTextField.placeholderText", "yyyy-mm-dd");
        txtSampai.putClientProperty("JTextField.placeholderText", "yyyy-mm-dd");
        Ui.cari(txtAnggota, "KTM atau nama...");
        Ui.cari(txtBuku, "Kode atau judul...");
        JButton btnCari = Ui.tombol("Cari");
        JButton btnReset = Ui.tombol("Reset");
        JButton btnCsv = Ui.tombol("Ekspor CSV...");

        JPanel kolom = new JPanel(new GridLayout(1, 5, 14, 0));
        kolom.setOpaque(false);
        kolom.add(Ui.kolom("Tanggal pinjam dari", txtDari));
        kolom.add(Ui.kolom("Sampai", txtSampai));
        kolom.add(Ui.kolom("KTM / Nama", txtAnggota));
        kolom.add(Ui.kolom("Kode / Judul", txtBuku));
        kolom.add(Ui.kolom("Status", cmbStatus));
        JPanel formIsi = new JPanel(new BorderLayout(0, 12));
        formIsi.setOpaque(false);
        formIsi.add(kolom, BorderLayout.NORTH);
        formIsi.add(Ui.barisTombol(java.awt.FlowLayout.LEFT, btnCari, btnReset), BorderLayout.SOUTH);

        lblRingkas.setFont(Tema.tebal(13f));
        lblRingkas.setForeground(Tema.GELAP);
        Ui.badge(tbl, null, 9);
        Ui.lebar(tbl, 6, 9, 14, 18, 10, 10, 10, 6, 8, 13);
        JPanel daftarIsi = new JPanel(new BorderLayout(0, 10));
        daftarIsi.setOpaque(false);
        daftarIsi.add(Ui.scroll(tbl), BorderLayout.CENTER);
        daftarIsi.add(lblRingkas, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(Ui.kartu("Filter Riwayat", formIsi), BorderLayout.NORTH);
        isi.add(Ui.kartu("Hasil", daftarIsi), BorderLayout.CENTER);
        add(Ui.halaman("Riwayat", "Telusuri transaksi peminjaman, pengembalian, dan denda.",
                Ui.barisTombol(java.awt.FlowLayout.RIGHT, btnCsv), isi), BorderLayout.CENTER);

        btnCari.addActionListener(e -> muat());
        btnReset.addActionListener(e -> reset());
        btnCsv.addActionListener(e -> ekspor());
    }

    /** Teks status untuk tampilan: item dipinjam yang lewat batas kembali ditandai TERLAMBAT. */
    private static String statusTampil(Peminjaman p, DetailPeminjaman d) {
        if (d.isDipinjam() && p.getBatasKembali().isBefore(LocalDate.now())) {
            return FilterRiwayat.TERLAMBAT;
        }
        return d.getStatus();
    }

    /** Dipanggil dari tab lain (mis. tombol Lihat Riwayat di tab Anggota). */
    public void tampilkanUntukAnggota(String noKtm) {
        bersihkanField();
        txtAnggota.setText(noKtm);
        muat();
    }

    public void tampilkanTerlambat() {
        bersihkanField();
        cmbStatus.setSelectedIndex(3);
        muat();
    }

    private void bersihkanField() {
        txtDari.setText("");
        txtSampai.setText("");
        txtAnggota.setText("");
        txtBuku.setText("");
        cmbStatus.setSelectedIndex(0);
    }

    /** Hanya membersihkan filter; riwayat di database tidak berubah. */
    private void reset() {
        bersihkanField();
        muat();
    }

    /** Mengembalikan null (dan menampilkan peringatan) jika format tanggal salah. */
    private FilterRiwayat bacaFilter() {
        try {
            return new FilterRiwayat()
                    .setTanggalDari(parse(txtDari.getText()))
                    .setTanggalSampai(parse(txtSampai.getText()))
                    .setAnggota(txtAnggota.getText())
                    .setBuku(txtBuku.getText())
                    .setStatus(NILAI_STATUS[cmbStatus.getSelectedIndex()]);
        } catch (DateTimeParseException e) {
            Ui.peringatan(this, "Format tanggal harus yyyy-mm-dd, contoh 2026-11-27.");
            return null;
        }
    }

    private static LocalDate parse(String s) {
        return s == null || s.isBlank() ? null : LocalDate.parse(s.trim());
    }

    private void ekspor() {
        FilterRiwayat f = bacaFilter();
        if (f == null) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Riwayat sebagai CSV");
        fc.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        fc.setSelectedFile(new File("riwayat_perpustakaan.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && !Ui.konfirmasi(this, "File " + file.getName() + " sudah ada. Timpa?")) {
            return;
        }
        File tujuan = file;
        Ui.kerja(this, () -> service.eksporRiwayatCsv(f, tujuan.toPath()),
                n -> Ui.info(this, n + " baris diekspor ke:\n" + tujuan.getAbsolutePath()));
    }

    @Override
    public void muat() {
        FilterRiwayat f = bacaFilter();
        if (f == null) {
            return;
        }
        Ui.kerja(this, () -> service.cariRiwayat(f), hasil -> {
            List<Object[]> baris = new ArrayList<>();
            double totalDenda = 0;
            for (Peminjaman p : hasil) {
                for (DetailPeminjaman d : p.getDetails()) {
                    baris.add(new Object[]{p.getId(), p.getAnggota().getNoKtm(), p.getAnggota().getNama(),
                            d.getBuku().getJudul(), Ui.tgl(p.getTanggalPinjam()), Ui.tgl(p.getBatasKembali()),
                            Ui.tgl(d.getTanggalKembali()), d.getHariTerlambat(), Ui.rupiah(d.getDenda()),
                            statusTampil(p, d)});
                    totalDenda += d.getDenda();
                }
            }
            Ui.isi(tbl, baris);
            lblRingkas.setText("  " + baris.size() + " item | total denda pada hasil: " + Ui.rupiah(totalDenda));
        });
    }
}
