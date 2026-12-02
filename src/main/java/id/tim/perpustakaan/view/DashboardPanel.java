package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.DashboardSummary;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.Peminjaman;
import id.tim.perpustakaan.service.DashboardService;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class DashboardPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private record Data(DashboardSummary ringkasan, List<Peminjaman> terbaru, List<DetailPeminjaman> terlambat) { }

    private final DashboardService service;
    private final JLabel[] nilai = new JLabel[8];
    private final JTable tblTerbaru = Ui.tabel("Anggota", "Buku", "Batas Kembali", "Status Item");
    private final JTable tblTerlambat = Ui.tabel("Anggota", "Buku", "Terlambat (hari)", "Estimasi Denda");

    public DashboardPanel(DashboardService service, Runnable bukaSirkulasi, Runnable bukaTerlambat) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(Tema.BG);

        String[] judul = {"Total Judul Buku", "Total Eksemplar", "Stok Tersedia", "Anggota Aktif",
                "Transaksi Aktif", "Buku Terlambat", "Denda Tercatat", "Potensi Denda"};
        Ikon.Jenis[] ikon = {Ikon.Jenis.BUKU, Ikon.Jenis.TUMPUK, Ikon.Jenis.CEKLIS, Ikon.Jenis.ANGGOTA,
                Ikon.Jenis.SIRKULASI, Ikon.Jenis.RIWAYAT, Ikon.Jenis.KOIN, Ikon.Jenis.PERINGATAN};
        java.awt.Color[] aksen = {Tema.PRIMER, Tema.PRIMER, Tema.SEKUNDER, Tema.PRIMER,
                Tema.SEKUNDER, Tema.BAHAYA, Tema.PRIMER, Tema.PERINGATAN};
        JPanel kartu = new JPanel(new GridLayout(2, 4, 14, 14));
        kartu.setOpaque(false);
        for (int i = 0; i < judul.length; i++) {
            nilai[i] = new JLabel("-");
            kartu.add(Ui.kartuStat(ikon[i], judul[i], nilai[i], aksen[i]));
        }

        Ui.badge(tblTerbaru, null, 3);
        Ui.lebar(tblTerbaru, 22, 26, 18, 34);
        Ui.lebar(tblTerlambat, 26, 32, 20, 22);
        JPanel tabel = new JPanel(new GridLayout(1, 2, 14, 0));
        tabel.setOpaque(false);
        tabel.add(Ui.kartu("Peminjaman Terbaru", Ui.scroll(tblTerbaru)));
        tabel.add(Ui.kartu("Daftar Keterlambatan", Ui.scroll(tblTerlambat)));

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(kartu, BorderLayout.NORTH);
        isi.add(tabel, BorderLayout.CENTER);

        Tombol btnMuat = Ui.tombol("Muat Ulang");
        Tombol btnSirkulasi = Ui.tombol("Ke Sirkulasi");
        Tombol btnTerlambat = Ui.tombol("Lihat Semua yang Terlambat");
        btnMuat.addActionListener(e -> muat());
        btnSirkulasi.addActionListener(e -> bukaSirkulasi.run());
        btnTerlambat.addActionListener(e -> bukaTerlambat.run());
        add(Ui.halaman("Dashboard", "Ringkasan aktivitas perpustakaan hari ini.",
                Ui.barisTombol(FlowLayout.RIGHT, btnTerlambat, btnSirkulasi, btnMuat), isi), BorderLayout.CENTER);
    }

    @Override
    public void muat() {
        Ui.kerja(this, () -> new Data(service.ambilRingkasan(), service.ambilAktivitasTerbaru(),
                service.ambilKeterlambatan()), d -> {
            DashboardSummary s = d.ringkasan();
            nilai[0].setText(String.valueOf(s.getTotalJudul()));
            nilai[1].setText(String.valueOf(s.getTotalEksemplar()));
            nilai[2].setText(String.valueOf(s.getStokTersedia()));
            nilai[3].setText(String.valueOf(s.getAnggotaAktif()));
            nilai[4].setText(String.valueOf(s.getTransaksiAktif()));
            nilai[5].setText(String.valueOf(s.getBukuTerlambat()));
            nilai[6].setText(Ui.rupiah(s.getTotalDendaTercatat()));
            nilai[7].setText(Ui.rupiah(s.getPotensiDendaTerlambat()));

            List<Object[]> baris = new ArrayList<>();
            for (Peminjaman p : d.terbaru()) {
                for (DetailPeminjaman x : p.getDetails()) {
                    baris.add(new Object[]{p.getAnggota().getNama(), x.getBuku().getJudul(),
                            Ui.tgl(p.getBatasKembali()), x.getStatus()});
                }
            }
            Ui.isi(tblTerbaru, baris);

            List<Object[]> lambat = new ArrayList<>();
            for (DetailPeminjaman x : d.terlambat()) {
                lambat.add(new Object[]{x.getPeminjaman().getAnggota().getNama(), x.getBuku().getJudul(),
                        x.getHariTerlambat(), Ui.rupiah(x.getDenda())});
            }
            Ui.isi(tblTerlambat, lambat);
        });
    }
}
