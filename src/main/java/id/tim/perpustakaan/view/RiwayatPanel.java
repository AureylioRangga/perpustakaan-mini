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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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
    private final JTextField txtDari = TemaHijau.styleField(new JTextField(9));
    private final JTextField txtSampai = TemaHijau.styleField(new JTextField(9));
    private final JTextField txtAnggota = TemaHijau.styleField(new JTextField(12));
    private final JTextField txtBuku = TemaHijau.styleField(new JTextField(12));
    private final JComboBox<String> cmbStatus = TemaHijau.styleCombo(new JComboBox<>(LABEL_STATUS));
    private final JLabel lblRingkas = new JLabel("Memuat riwayat...");
    private final JTable tbl = Ui.tabel("ID Transaksi", "No. KTM", "Nama", "Jenis", "Kode", "Judul", "Tgl Pinjam",
            "Batas Kembali", "Tgl Kembali", "Terlambat (hari)", "Denda", "Status Item");

    public RiwayatPanel(PerpustakaanService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaHijau.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        TemaHijau.KartuPanel kartuFilter = new TemaHijau.KartuPanel(14, TemaHijau.PRIMARY);
        kartuFilter.setLayout(new BorderLayout(0, 8));
        kartuFilter.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        kartuFilter.add(TemaHijau.headerSeksi("Filter Riwayat Peminjaman",
                "Saring berdasarkan rentang tanggal pinjam (yyyy-mm-dd), anggota, buku, atau status"),
                BorderLayout.NORTH);

        JPanel gridFilter = new JPanel();
        gridFilter.setOpaque(false);
        gridFilter.setLayout(new javax.swing.BoxLayout(gridFilter, javax.swing.BoxLayout.Y_AXIS));

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        baris1.setOpaque(false);
        baris1.add(TemaHijau.labelForm("Dari"));
        baris1.add(txtDari);
        baris1.add(TemaHijau.labelForm("Sampai"));
        baris1.add(txtSampai);
        baris1.add(TemaHijau.labelForm("KTM / nama"));
        baris1.add(txtAnggota);
        baris1.add(TemaHijau.labelForm("Kode / judul"));
        baris1.add(txtBuku);

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        baris2.setOpaque(false);
        baris2.add(TemaHijau.labelForm("Status"));
        baris2.add(cmbStatus);

        JButton btnCari = new TemaHijau.TombolModern("Cari",
                TemaHijau.VarianTombol.PRIMARY, TemaHijau.IkonVektor.Jenis.SEARCH);
        JButton btnReset = new TemaHijau.TombolModern("Reset",
                TemaHijau.VarianTombol.SECONDARY, TemaHijau.IkonVektor.Jenis.RESET);
        JButton btnCsv = new TemaHijau.TombolModern("Ekspor CSV...",
                TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.EXPORT);
        baris2.add(btnCari);
        baris2.add(btnReset);
        baris2.add(btnCsv);

        gridFilter.add(baris1);
        gridFilter.add(baris2);
        kartuFilter.add(gridFilter, BorderLayout.CENTER);
        add(kartuFilter, BorderLayout.NORTH);

        TemaHijau.KartuPanel kartuTabel = new TemaHijau.KartuPanel(14, null);
        kartuTabel.setLayout(new BorderLayout());
        kartuTabel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        kartuTabel.add(Ui.scroll(tbl), BorderLayout.CENTER);
        add(kartuTabel, BorderLayout.CENTER);

        TemaHijau.KartuPanel kartuRingkas = new TemaHijau.KartuPanel(12, null);
        kartuRingkas.setLayout(new BorderLayout());
        kartuRingkas.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        lblRingkas.setFont(TemaHijau.font(Font.BOLD, 12.5f));
        lblRingkas.setForeground(TemaHijau.PRIMARY_DARK);
        lblRingkas.setIcon(new TemaHijau.IkonVektor(TemaHijau.IkonVektor.Jenis.RIWAYAT, 16, TemaHijau.PRIMARY));
        lblRingkas.setIconTextGap(8);
        kartuRingkas.add(lblRingkas, BorderLayout.CENTER);
        add(kartuRingkas, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muat());
        btnReset.addActionListener(e -> reset());
        btnCsv.addActionListener(e -> ekspor());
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
                            p.getAnggota().getJenis(), d.getBuku().getKode(), d.getBuku().getJudul(),
                            Ui.tgl(p.getTanggalPinjam()), Ui.tgl(p.getBatasKembali()), Ui.tgl(d.getTanggalKembali()),
                            d.getHariTerlambat(), Ui.rupiah(d.getDenda()), d.getStatus()});
                    totalDenda += d.getDenda();
                }
            }
            Ui.isi(tbl, baris);
            lblRingkas.setText(baris.size() + " item ditemukan  •  Total denda pada hasil: " + Ui.rupiah(totalDenda));
        });
    }
}
