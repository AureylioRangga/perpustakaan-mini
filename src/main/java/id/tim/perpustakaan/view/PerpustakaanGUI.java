package id.tim.perpustakaan.view;

import id.tim.perpustakaan.service.DashboardService;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Jendela utama: sidebar navigasi (Dashboard, Anggota, Katalog Buku, Sirkulasi, Riwayat) + konten. */
public class PerpustakaanGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    /** Item sidebar bergaya: ikon + teks, sorot saat aktif/hover. */
    private static final class MenuItem extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String teks;
        private final Ikon.Jenis ikon;
        private boolean aktif;
        private boolean hover;

        MenuItem(String teks, Ikon.Jenis ikon) {
            this.teks = teks;
            this.ikon = ikon;
            setPreferredSize(new Dimension(220, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setAktif(boolean a) {
            aktif = a;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(Tema.PRIMER);
                g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 4, 12, 12);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 26));
                g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 4, 12, 12);
            }
            Color c = aktif ? Color.WHITE : new Color(0xCFE6D9);
            Ikon.of(ikon, 20, c).paintIcon(this, g2, 14, (getHeight() - 20) / 2);
            g2.setColor(c);
            g2.setFont(aktif ? Tema.tebal(14f) : Tema.biasa(14f));
            g2.drawString(teks, 46, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
            g2.dispose();
        }
    }

    private final CardLayout kartu = new CardLayout();
    private final JPanel konten = new JPanel(kartu);
    private final List<MenuItem> menu = new ArrayList<>();
    private final List<JPanel> halaman = new ArrayList<>();
    private final JProgressBar loading = new JProgressBar();

    public PerpustakaanGUI(PerpustakaanService service, DashboardService dashboardService) {
        super("Aplikasi Perpustakaan Mini JTI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        RiwayatPanel riwayat = new RiwayatPanel(service);
        SirkulasiPanel sirkulasi = new SirkulasiPanel(service);
        DashboardPanel dashboard = new DashboardPanel(dashboardService,
                () -> buka(3),
                () -> {
                    buka(4);
                    riwayat.tampilkanTerlambat();
                });
        AnggotaPanel anggota = new AnggotaPanel(service, ktm -> {
            buka(4);
            riwayat.tampilkanUntukAnggota(ktm);
        });
        KatalogPanel katalog = new KatalogPanel(service);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Tema.GELAP);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 16, 14));
        sidebar.setPreferredSize(new Dimension(236, 100));

        JLabel judul = new JLabel("Perpustakaan Mini");
        judul.setFont(Tema.tebal(18f));
        judul.setForeground(Color.WHITE);
        judul.setIcon(Ikon.of(Ikon.Jenis.BUKU, 26, Tema.SEKUNDER));
        judul.setIconTextGap(10);
        JLabel sub = new JLabel("Library Management · JTI");
        sub.setFont(Tema.biasa(11f));
        sub.setForeground(new Color(0x9FC4B0));
        sub.setBorder(BorderFactory.createEmptyBorder(2, 36, 0, 0));
        sidebar.add(judul);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(28));

        String[] nama = {"Dashboard", "Anggota", "Katalog Buku", "Sirkulasi", "Riwayat"};
        Ikon.Jenis[] ikon = {Ikon.Jenis.DASHBOARD, Ikon.Jenis.ANGGOTA, Ikon.Jenis.BUKU, Ikon.Jenis.SIRKULASI,
                Ikon.Jenis.RIWAYAT};
        JPanel[] isi = {dashboard, anggota, katalog, sirkulasi, riwayat};
        for (int i = 0; i < nama.length; i++) {
            final int idx = i;
            MenuItem m = new MenuItem(nama[i], ikon[i]);
            m.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { buka(idx); }
            });
            menu.add(m);
            halaman.add(isi[i]);
            konten.add(isi[i], nama[i]);
            sidebar.add(m);
            sidebar.add(Box.createVerticalStrut(4));
        }
        sidebar.add(Box.createVerticalGlue());

        loading.setIndeterminate(true);
        loading.setVisible(false);
        loading.setPreferredSize(new Dimension(200, 4));
        loading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 4));
        loading.setBorderPainted(false);
        loading.setBackground(new Color(0x2D5A45));
        JLabel muat = new JLabel("Memuat data...");
        muat.setFont(Tema.biasa(11f));
        muat.setForeground(new Color(0x9FC4B0));
        muat.setVisible(false);
        sidebar.add(muat);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(loading);
        Ui.pasangPendengarMuat(sibuk -> {
            loading.setVisible(sibuk);
            muat.setVisible(sibuk);
        });

        add(sidebar, BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);
        buka(0);
    }

    /** Membuka halaman sesuai indeks dan memuat ulang datanya dari database. */
    private void buka(int indeks) {
        kartu.show(konten, new String[]{"Dashboard", "Anggota", "Katalog Buku", "Sirkulasi", "Riwayat"}[indeks]);
        for (int i = 0; i < menu.size(); i++) {
            menu.get(i).setAktif(i == indeks);
        }
        if (halaman.get(indeks) instanceof Muat m) {
            m.muat();
        }
    }
}
