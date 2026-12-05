package id.tim.perpustakaan.view;

import id.tim.perpustakaan.service.DashboardService;
import id.tim.perpustakaan.service.PerpustakaanService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Jendela utama: sidebar navigasi Fresh Green, header dinamis, dan panel konten berbasis CardLayout. */
public class PerpustakaanGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private record HalamanInfo(String kunci, String judul, String subjudul,
                               Component panel, TemaHijau.SidebarButton tombol) { }

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final JLabel lblJudulHalaman = new JLabel("Dashboard");
    private final JLabel lblSubHalaman = new JLabel("Ringkasan statistik koleksi & sirkulasi perpustakaan");
    private final Map<Component, HalamanInfo> halaman = new LinkedHashMap<>();
    private Component aktif;

    public static void terapkanTema() {
        TemaHijau.terapkanGlobalUi();
    }

    public PerpustakaanGUI(PerpustakaanService service, DashboardService dashboardService) {
        super("Aplikasi Perpustakaan Mini JTI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        RiwayatPanel riwayat = new RiwayatPanel(service);
        SirkulasiPanel sirkulasi = new SirkulasiPanel(service);
        DashboardPanel dashboard = new DashboardPanel(dashboardService,
                () -> pilihTab(sirkulasi),
                () -> {
                    pilihTab(riwayat);
                    riwayat.tampilkanTerlambat();
                });
        AnggotaPanel anggota = new AnggotaPanel(service, ktm -> {
            pilihTab(riwayat);
            riwayat.tampilkanUntukAnggota(ktm);
        });
        KatalogPanel katalog = new KatalogPanel(service);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(TemaHijau.BG_CANVAS);

        JPanel sidebar = buatSidebar(dashboard, anggota, katalog, sirkulasi, riwayat);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBackground(TemaHijau.BG_CANVAS);
        kanan.add(buatHeader(), BorderLayout.NORTH);

        konten.setBackground(TemaHijau.BG_CANVAS);
        kanan.add(konten, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(kanan, BorderLayout.CENTER);
        setContentPane(root);

        pilihTab(dashboard);
    }

    private JPanel buatSidebar(DashboardPanel dashboard, AnggotaPanel anggota, KatalogPanel katalog,
                               SirkulasiPanel sirkulasi, RiwayatPanel riwayat) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBackground(TemaHijau.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 16, 14));

        // Brand logo & title
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(2, 4, 18, 4));
        JPanel logoBadge = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                TemaHijau.antiAlias(g2);
                g2.setColor(TemaHijau.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(40, 40));
        JLabel ico = new JLabel(new TemaHijau.IkonVektor(TemaHijau.IkonVektor.Jenis.LOGO, 22, Color.WHITE),
                SwingConstants.CENTER);
        logoBadge.add(ico, BorderLayout.CENTER);

        JPanel teksBrand = new JPanel();
        teksBrand.setOpaque(false);
        teksBrand.setLayout(new BoxLayout(teksBrand, BoxLayout.Y_AXIS));
        JLabel namaApp = new JLabel("Perpustakaan");
        namaApp.setFont(TemaHijau.font(Font.BOLD, 16));
        namaApp.setForeground(TemaHijau.SIDEBAR_TEXT);
        JLabel subApp = new JLabel("Mini JTI • Fresh Green");
        subApp.setFont(TemaHijau.font(Font.PLAIN, 11.5f));
        subApp.setForeground(TemaHijau.SIDEBAR_MUTED);
        teksBrand.add(namaApp);
        teksBrand.add(subApp);

        brand.add(logoBadge, BorderLayout.WEST);
        brand.add(teksBrand, BorderLayout.CENTER);

        // Menu navigasi
        JPanel menuPanel = new JPanel();
        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        JLabel lblMenu = new JLabel("NAVIGASI UTAMA");
        lblMenu.setFont(TemaHijau.font(Font.BOLD, 10.5f));
        lblMenu.setForeground(TemaHijau.SIDEBAR_MUTED);
        lblMenu.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 6));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(lblMenu);

        tambahMenu(menuPanel, "dashboard", "Dashboard", "Dashboard Perpustakaan",
                "Ringkasan statistik koleksi, peminjaman terbaru, dan keterlambatan",
                TemaHijau.IkonVektor.Jenis.DASHBOARD, dashboard);
        tambahMenu(menuPanel, "anggota", "Anggota", "Manajemen Anggota",
                "Kelola data mahasiswa & dosen beserta status keanggotaan",
                TemaHijau.IkonVektor.Jenis.ANGGOTA, anggota);
        tambahMenu(menuPanel, "katalog", "Katalog Buku", "Katalog & Kategori Buku",
                "Kelola koleksi buku, stok eksemplar, pengarsipan, dan kategori",
                TemaHijau.IkonVektor.Jenis.BUKU, katalog);
        tambahMenu(menuPanel, "sirkulasi", "Sirkulasi", "Sirkulasi Peminjaman & Pengembalian",
                "Proses peminjaman multi-buku dan pengembalian per item",
                TemaHijau.IkonVektor.Jenis.SIRKULASI, sirkulasi);
        tambahMenu(menuPanel, "riwayat", "Riwayat", "Riwayat Transaksi & Laporan",
                "Telusuri histori peminjaman, keterlambatan, denda, dan ekspor CSV",
                TemaHijau.IkonVektor.Jenis.RIWAYAT, riwayat);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(brand, BorderLayout.NORTH);
        atas.add(menuPanel, BorderLayout.CENTER);

        // Footer info pada sidebar
        JPanel footer = new JPanel(new BorderLayout(0, 4)) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                TemaHijau.antiAlias(g2);
                g2.setColor(TemaHijau.SIDEBAR_SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel statusDb = new JLabel("● PostgreSQL Terhubung");
        statusDb.setFont(TemaHijau.font(Font.BOLD, 11.5f));
        statusDb.setForeground(TemaHijau.SIDEBAR_ACCENT);
        JLabel catatan = new JLabel("<html><span style='color:#94BFAA'>Aturan Mahasiswa &amp; Dosen<br>aktif melalui Polymorphism</span></html>");
        catatan.setFont(TemaHijau.font(Font.PLAIN, 11));
        footer.add(statusDb, BorderLayout.NORTH);
        footer.add(catatan, BorderLayout.CENTER);

        sidebar.add(atas, BorderLayout.NORTH);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void tambahMenu(JPanel menuPanel, String kunci, String labelMenu, String judulHeader,
                            String subHeader, TemaHijau.IkonVektor.Jenis ikon, Component panel) {
        TemaHijau.SidebarButton btn = new TemaHijau.SidebarButton(labelMenu, ikon);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> pilihTab(panel));
        menuPanel.add(btn);
        menuPanel.add(Box.createVerticalStrut(4));

        konten.add(panel, kunci);
        halaman.put(panel, new HalamanInfo(kunci, judulHeader, subHeader, panel, btn));
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaHijau.BORDER_CARD),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JPanel kiri = new JPanel(new BorderLayout(0, 2));
        kiri.setOpaque(false);
        lblJudulHalaman.setFont(TemaHijau.font(Font.BOLD, 18));
        lblJudulHalaman.setForeground(TemaHijau.TEXT_DARK);
        lblSubHalaman.setFont(TemaHijau.font(Font.PLAIN, 12));
        lblSubHalaman.setForeground(TemaHijau.TEXT_MUTED);
        kiri.add(lblJudulHalaman, BorderLayout.NORTH);
        kiri.add(lblSubHalaman, BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        String tglHariIni = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.forLanguageTag("id-ID")));
        TemaHijau.BadgeLabel badgeTgl = new TemaHijau.BadgeLabel(tglHariIni,
                TemaHijau.PRIMARY_MINT_BG, TemaHijau.PRIMARY_DARK);
        JButton btnSegarkan = new TemaHijau.TombolModern("Muat Ulang",
                TemaHijau.VarianTombol.OUTLINE, TemaHijau.IkonVektor.Jenis.REFRESH);
        btnSegarkan.addActionListener(e -> {
            if (aktif instanceof Muat m) {
                m.muat();
            }
        });
        kanan.add(badgeTgl);
        kanan.add(btnSegarkan);

        header.add(kiri, BorderLayout.CENTER);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private void pilihTab(Component c) {
        HalamanInfo info = halaman.get(c);
        if (info == null) {
            return;
        }
        aktif = c;
        cardLayout.show(konten, info.kunci());
        lblJudulHalaman.setText(info.judul());
        lblSubHalaman.setText(info.subjudul());
        for (HalamanInfo h : halaman.values()) {
            h.tombol().setAktif(h.panel() == c);
        }
        if (c instanceof Muat m) {
            m.muat();
        }
    }
}
