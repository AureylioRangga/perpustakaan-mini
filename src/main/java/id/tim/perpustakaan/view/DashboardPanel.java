package id.tim.perpustakaan.view;

import id.tim.perpustakaan.model.DashboardSummary;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.Peminjaman;
import id.tim.perpustakaan.service.DashboardService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class DashboardPanel extends JPanel implements Muat {
    private static final long serialVersionUID = 1L;

    private record Data(DashboardSummary ringkasan, List<Peminjaman> terbaru, List<DetailPeminjaman> terlambat) { }

    private final DashboardService service;
    private final JLabel[] nilai = new JLabel[8];
    private final GrafikRingkasanPanel grafikPanel = new GrafikRingkasanPanel();
    private final JTable tblTerbaru = Ui.tabel("Transaksi", "Anggota", "Buku", "Tgl Pinjam", "Batas Kembali", "Status Item");
    private final JTable tblTerlambat = Ui.tabel("Anggota", "Buku", "Batas Kembali", "Hari Terlambat", "Estimasi Denda");

    public DashboardPanel(DashboardService service, Runnable bukaSirkulasi, Runnable bukaTerlambat) {
        this.service = service;
        setLayout(new BorderLayout(0, 12));
        setBackground(TemaHijau.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(buatHeroBanner(bukaSirkulasi, bukaTerlambat), BorderLayout.NORTH);
        atas.add(buatKartuStatistik(), BorderLayout.CENTER);
        atas.add(grafikPanel, BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 12, 12));
        tengah.setOpaque(false);
        tengah.add(bungkusTabel("Peminjaman Terbaru", "Aktivitas transaksi terkini",
                "Aktif", TemaHijau.PRIMARY_SOFT, TemaHijau.PRIMARY_DARK, tblTerbaru));
        tengah.add(bungkusTabel("Daftar Keterlambatan", "Item yang melewati batas kembali",
                "Perlu Perhatian", TemaHijau.DANGER_SOFT, TemaHijau.DANGER_HOVER, tblTerlambat));
        add(tengah, BorderLayout.CENTER);
    }

    private JPanel buatHeroBanner(Runnable bukaSirkulasi, Runnable bukaTerlambat) {
        TemaHijau.GradientPanel hero = new TemaHijau.GradientPanel(
                TemaHijau.PRIMARY_DARK, TemaHijau.PRIMARY, 14);
        hero.setLayout(new BorderLayout(16, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel kiri = new JPanel(new BorderLayout(0, 4));
        kiri.setOpaque(false);
        JLabel judul = new JLabel("Selamat Datang di Perpustakaan Mini JTI");
        judul.setFont(TemaHijau.font(Font.BOLD, 16.5f));
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Pantau koleksi, sirkulasi aktif, dan keterlambatan secara real-time.");
        sub.setFont(TemaHijau.font(Font.PLAIN, 12.5f));
        sub.setForeground(new Color(220, 252, 231));
        kiri.add(judul, BorderLayout.NORTH);
        kiri.add(sub, BorderLayout.SOUTH);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        aksi.setOpaque(false);
        JButton btnSirkulasi = new TemaHijau.TombolModern("Ke Sirkulasi",
                TemaHijau.VarianTombol.HERO_LIGHT, TemaHijau.IkonVektor.Jenis.SIRKULASI);
        JButton btnTerlambat = new TemaHijau.TombolModern("Lihat Semua yang Terlambat",
                TemaHijau.VarianTombol.WARNING, TemaHijau.IkonVektor.Jenis.ALERT);
        btnSirkulasi.addActionListener(e -> bukaSirkulasi.run());
        btnTerlambat.addActionListener(e -> bukaTerlambat.run());
        aksi.add(btnSirkulasi);
        aksi.add(btnTerlambat);

        hero.add(kiri, BorderLayout.CENTER);
        hero.add(aksi, BorderLayout.EAST);
        return hero;
    }

    private JPanel buatKartuStatistik() {
        String[] judul = {
                "Total Judul Buku", "Total Eksemplar", "Stok Tersedia", "Anggota Aktif",
                "Transaksi Aktif", "Buku Terlambat", "Denda Tercatat", "Potensi Denda"
        };
        Color[] aksen = {
                TemaHijau.PRIMARY, TemaHijau.PRIMARY_DARK, new Color(16, 185, 129), TemaHijau.INFO,
                TemaHijau.INFO, TemaHijau.WARNING, TemaHijau.PRIMARY_DARK, TemaHijau.DANGER
        };
        Color[] soft = {
                TemaHijau.PRIMARY_SOFT, TemaHijau.PRIMARY_MINT_BG, TemaHijau.PRIMARY_SOFT, TemaHijau.INFO_SOFT,
                TemaHijau.INFO_SOFT, TemaHijau.WARNING_SOFT, TemaHijau.PRIMARY_MINT_BG, TemaHijau.DANGER_SOFT
        };
        TemaHijau.IkonVektor.Jenis[] ikon = {
                TemaHijau.IkonVektor.Jenis.BUKU, TemaHijau.IkonVektor.Jenis.STACK,
                TemaHijau.IkonVektor.Jenis.CHECK, TemaHijau.IkonVektor.Jenis.ANGGOTA,
                TemaHijau.IkonVektor.Jenis.SIRKULASI, TemaHijau.IkonVektor.Jenis.ALERT,
                TemaHijau.IkonVektor.Jenis.RIWAYAT, TemaHijau.IkonVektor.Jenis.ALERT
        };

        JPanel grid = new JPanel(new GridLayout(2, 4, 12, 10));
        grid.setOpaque(false);
        for (int i = 0; i < judul.length; i++) {
            TemaHijau.KartuPanel k = new TemaHijau.KartuPanel(14, aksen[i]);
            k.setLayout(new BorderLayout(6, 4));
            k.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 12));

            JPanel top = new JPanel(new BorderLayout(8, 0));
            top.setOpaque(false);
            JLabel lblJudul = new JLabel(judul[i]);
            lblJudul.setFont(TemaHijau.font(Font.BOLD, 12));
            lblJudul.setForeground(TemaHijau.TEXT_MUTED);

            final Color bgIkon = soft[i];
            JPanel ikonBox = new JPanel(new BorderLayout()) {
                private static final long serialVersionUID = 1L;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    TemaHijau.antiAlias(g2);
                    g2.setColor(bgIkon);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            ikonBox.setOpaque(false);
            ikonBox.setPreferredSize(new Dimension(28, 28));
            ikonBox.add(new JLabel(new TemaHijau.IkonVektor(ikon[i], 15, aksen[i]), SwingConstants.CENTER),
                    BorderLayout.CENTER);

            top.add(lblJudul, BorderLayout.CENTER);
            top.add(ikonBox, BorderLayout.EAST);

            nilai[i] = new JLabel("-", SwingConstants.LEFT);
            nilai[i].setFont(TemaHijau.font(Font.BOLD, 22));
            nilai[i].setForeground(i == 5 || i == 7 ? aksen[i] : TemaHijau.TEXT_DARK);

            k.add(top, BorderLayout.NORTH);
            k.add(nilai[i], BorderLayout.CENTER);
            grid.add(k);
        }
        return grid;
    }

    private JPanel bungkusTabel(String judul, String sub, String badge, Color bgBadge, Color fgBadge, JTable t) {
        TemaHijau.KartuPanel card = new TemaHijau.KartuPanel(14, null);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(TemaHijau.headerSeksi(judul, sub), BorderLayout.CENTER);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        kanan.setOpaque(false);
        kanan.add(new TemaHijau.BadgeLabel(badge, bgBadge, fgBadge));
        header.add(kanan, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(Ui.scroll(t), BorderLayout.CENTER);
        return card;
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
            grafikPanel.perbarui(s);

            List<Object[]> baris = new ArrayList<>();
            for (Peminjaman p : d.terbaru()) {
                for (DetailPeminjaman x : p.getDetails()) {
                    baris.add(new Object[]{p.getId(), p.getAnggota().getNama(), x.getBuku().getJudul(),
                            Ui.tgl(p.getTanggalPinjam()), Ui.tgl(p.getBatasKembali()), x.getStatus()});
                }
            }
            Ui.isi(tblTerbaru, baris);

            List<Object[]> lambat = new ArrayList<>();
            for (DetailPeminjaman x : d.terlambat()) {
                lambat.add(new Object[]{x.getPeminjaman().getAnggota().getNama(), x.getBuku().getJudul(),
                        Ui.tgl(x.getPeminjaman().getBatasKembali()), x.getHariTerlambat(), Ui.rupiah(x.getDenda())});
            }
            Ui.isi(tblTerlambat, lambat);
        });
    }

    /** Bar visual ringkas untuk menampilkan proporsi stok tersedia, sedang dipinjam, dan terlambat. */
    private static class GrafikRingkasanPanel extends TemaHijau.KartuPanel {
        private static final long serialVersionUID = 1L;
        private int totalEksemplar;
        private int stokTersedia;
        private int dipinjam;
        private int terlambat;

        GrafikRingkasanPanel() {
            super(14, null);
            setLayout(new GridLayout(1, 3, 18, 0));
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
            setPreferredSize(new Dimension(0, 62));
        }

        void perbarui(DashboardSummary s) {
            this.totalEksemplar = Math.max(0, s.getTotalEksemplar());
            this.stokTersedia = Math.max(0, s.getStokTersedia());
            this.dipinjam = Math.max(0, totalEksemplar - stokTersedia);
            this.terlambat = Math.max(0, s.getBukuTerlambat());
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            TemaHijau.antiAlias(g2);

            int padX = 18;
            int gap = 22;
            int colW = Math.max(100, (getWidth() - padX * 2 - gap * 2) / 3);
            int total = Math.max(1, totalEksemplar);
            int totalDipinjam = Math.max(1, dipinjam);

            gambarBar(g2, padX, colW, "Ketersediaan Stok",
                    stokTersedia + " / " + totalEksemplar + " eksemplar",
                    (double) stokTersedia / total, TemaHijau.PRIMARY, TemaHijau.PRIMARY_SOFT);
            gambarBar(g2, padX + colW + gap, colW, "Sedang Dipinjam",
                    dipinjam + " eksemplar keluar",
                    (double) dipinjam / total, TemaHijau.INFO, TemaHijau.INFO_SOFT);
            gambarBar(g2, padX + (colW + gap) * 2, colW, "Rasio Keterlambatan",
                    terlambat + " item terlambat",
                    Math.min(1.0, (double) terlambat / totalDipinjam), TemaHijau.WARNING, TemaHijau.WARNING_SOFT);
            g2.dispose();
        }

        private void gambarBar(Graphics2D g2, int x, int w, String label, String info,
                               double rasio, Color fill, Color track) {
            g2.setFont(TemaHijau.font(Font.BOLD, 12));
            g2.setColor(TemaHijau.TEXT_DARK);
            g2.drawString(label, x, 24);

            g2.setFont(TemaHijau.font(Font.PLAIN, 11.5f));
            g2.setColor(TemaHijau.TEXT_MUTED);
            int infoW = g2.getFontMetrics().stringWidth(info);
            g2.drawString(info, x + w - infoW, 24);

            int barY = 34;
            int barH = 10;
            g2.setColor(track);
            g2.fillRoundRect(x, barY, w, barH, 10, 10);
            int fillW = (int) Math.round(w * Math.max(0.0, Math.min(1.0, rasio)));
            if (fillW > 0) {
                g2.setColor(fill);
                g2.fillRoundRect(x, barY, Math.max(8, fillW), barH, 10, 10);
            }
        }
    }
}
