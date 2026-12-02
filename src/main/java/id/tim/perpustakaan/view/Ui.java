package id.tim.perpustakaan.view;

import id.tim.perpustakaan.service.LayananException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Window;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Utilitas tampilan: format, komponen bergaya Fresh Green, dialog, dan pekerjaan latar belakang. */
final class Ui {
    private static final Logger LOG = Logger.getLogger(Ui.class.getName());
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DecimalFormat RUPIAH;
    private static int sibuk;
    private static Consumer<Boolean> pendengarMuat = b -> { };

    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,##0", s);
    }

    private Ui() {
    }

    // ------------------------------------------------------------------ format

    static synchronized String rupiah(double nilai) {
        return "Rp" + RUPIAH.format(nilai);
    }

    static String tgl(LocalDate t) {
        return t == null ? "-" : TGL.format(t);
    }

    // ------------------------------------------------------------------ tombol & input

    /** Tombol bergaya sesuai teksnya: primary, secondary, atau danger (dengan ikon yang relevan). */
    static Tombol tombol(String teks) {
        switch (teks) {
            case "Tambah": case "Tambah Anggota": case "Tambah Buku":
                return new Tombol(teks, Tombol.Jenis.PRIMARY, Ikon.Jenis.TAMBAH);
            case "Simpan Anggota": case "Simpan Perubahan": case "Simpan Buku":
                return new Tombol(teks, Tombol.Jenis.PRIMARY, Ikon.Jenis.SIMPAN);
            case "Cari":
                return new Tombol(teks, Tombol.Jenis.PRIMARY, Ikon.Jenis.CARI);
            case "Pinjam": case "Kembalikan Item Terpilih":
                return new Tombol(teks, Tombol.Jenis.PRIMARY, Ikon.Jenis.SIRKULASI);
            case "Ekspor CSV...":
                return new Tombol(teks, Tombol.Jenis.PRIMARY, Ikon.Jenis.EKSPOR);
            case "Hapus Item":
                return new Tombol(teks, Tombol.Jenis.DANGER, Ikon.Jenis.HAPUS);
            case "Nonaktifkan": case "Arsipkan":
                return new Tombol(teks, Tombol.Jenis.DANGER, null);
            case "Muat Ulang":
                return new Tombol(teks, Tombol.Jenis.SECONDARY, Ikon.Jenis.REFRESH);
            case "Lihat Riwayat": case "Lihat Semua yang Terlambat":
                return new Tombol(teks, Tombol.Jenis.SECONDARY, Ikon.Jenis.RIWAYAT);
            case "Tambah ke Daftar":
                return new Tombol(teks, Tombol.Jenis.SECONDARY, Ikon.Jenis.TAMBAH);
            case "Ke Sirkulasi":
                return new Tombol(teks, Tombol.Jenis.SECONDARY, Ikon.Jenis.SIRKULASI);
            case "Kelola Kategori...":
                return new Tombol(teks, Tombol.Jenis.SECONDARY, Ikon.Jenis.EDIT);
            default:
                return new Tombol(teks, Tombol.Jenis.SECONDARY, null);
        }
    }

    /** Search bar: placeholder dan ikon kaca pembesar. */
    static JTextField cari(JTextField f, String placeholder) {
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("JTextField.leadingIcon", Ikon.of(Ikon.Jenis.CARI, 16, Tema.TEKS_2));
        f.putClientProperty("JComponent.roundRect", Boolean.TRUE);
        f.setPreferredSize(new Dimension(f.getPreferredSize().width, 36));
        return f;
    }

    /** Label di atas, input di bawah. */
    static JPanel kolom(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Tema.tebal(12f));
        l.setForeground(Tema.TEKS);
        p.add(l, BorderLayout.NORTH);
        if (input instanceof JTextField || input instanceof JComboBox) {
            input.putClientProperty("JComponent.roundRect", Boolean.TRUE);
            input.setPreferredSize(new Dimension(input.getPreferredSize().width, 36));
        }
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    static JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    static void baris(JPanel p, int y, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 4, 4, 10);
        p.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, g);
    }

    // ------------------------------------------------------------------ kartu & halaman

    /** Panel putih dengan sudut membulat dan garis tipis. */
    static class Kartu extends JPanel {
        private static final long serialVersionUID = 1L;

        Kartu(LayoutManager lm) {
            super(lm);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.KARTU);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(Tema.GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    static Kartu kartu(String judul, JComponent isi) {
        Kartu k = new Kartu(new BorderLayout(0, 10));
        JLabel l = new JLabel(judul);
        l.setFont(Tema.tebal(15f));
        l.setForeground(Tema.GELAP);
        k.add(l, BorderLayout.NORTH);
        k.add(isi, BorderLayout.CENTER);
        return k;
    }

    /** Lingkaran berisi ikon untuk kartu statistik. */
    private static final class IkonBulat extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Ikon.Jenis ikon;
        private final Color aksen;

        IkonBulat(Ikon.Jenis ikon, Color aksen) {
            this.ikon = ikon;
            this.aksen = aksen;
            setPreferredSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(aksen.getRed(), aksen.getGreen(), aksen.getBlue(), 32));
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            Ikon.of(ikon, 22, aksen).paintIcon(this, g2, (getWidth() - 22) / 2, (getHeight() - 22) / 2);
            g2.dispose();
        }
    }

    static Kartu kartuStat(Ikon.Jenis ikon, String judul, JLabel nilai, Color aksen) {
        Kartu k = new Kartu(new BorderLayout(14, 0));
        k.add(new IkonBulat(ikon, aksen), BorderLayout.WEST);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel j = new JLabel(judul);
        j.setFont(Tema.biasa(12f));
        j.setForeground(Tema.TEKS_2);
        nilai.setFont(Tema.tebal(22f));
        nilai.setForeground(Tema.TEKS);
        teks.add(Box.createVerticalGlue());
        teks.add(j);
        teks.add(nilai);
        teks.add(Box.createVerticalGlue());
        k.add(teks, BorderLayout.CENTER);
        return k;
    }

    /** Kerangka halaman: judul, deskripsi, aksi di kanan atas, lalu isi. */
    static JPanel halaman(String judul, String deskripsi, JComponent aksi, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setBackground(Tema.BG);
        p.setBorder(BorderFactory.createEmptyBorder(20, 28, 18, 28));
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(judul);
        t.setFont(Tema.tebal(24f));
        t.setForeground(Tema.GELAP);
        JLabel d = new JLabel(deskripsi);
        d.setFont(Tema.biasa(13f));
        d.setForeground(Tema.TEKS_2);
        teks.add(t);
        teks.add(Box.createVerticalStrut(2));
        teks.add(d);
        kepala.add(teks, BorderLayout.WEST);
        if (aksi != null) {
            kepala.add(aksi, BorderLayout.EAST);
        }
        p.add(kepala, BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    /** Baris tombol rata kanan/kiri tanpa latar. */
    static JPanel barisTombol(int align, Component... isi) {
        JPanel p = new JPanel(new java.awt.FlowLayout(align, 8, 0));
        p.setOpaque(false);
        for (Component c : isi) {
            p.add(c);
        }
        return p;
    }

    // ------------------------------------------------------------------ tabel

    static JTable tabel(String... kolom) {
        DefaultTableModel m = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    int tinggi = Math.max(getHeight(), 120);
                    int cx = getWidth() / 2;
                    int cy = Math.max(60, tinggi / 2 - 10);
                    Ikon.of(Ikon.Jenis.TUMPUK, 36, new Color(0xB9CBBF)).paintIcon(this, g2, cx - 18, cy - 40);
                    g2.setFont(Tema.tebal(14f));
                    g2.setColor(Tema.TEKS_2);
                    String s = "Belum ada data";
                    g2.drawString(s, cx - g2.getFontMetrics().stringWidth(s) / 2, cy + 20);
                    g2.setFont(Tema.biasa(12f));
                    String s2 = "Tidak ada data yang cocok untuk ditampilkan.";
                    g2.drawString(s2, cx - g2.getFontMetrics().stringWidth(s2) / 2, cy + 40);
                    g2.dispose();
                }
            }
        };
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(34);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(Color.WHITE);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        Sel biasa = new Sel(false, null);
        t.setDefaultRenderer(Object.class, biasa);
        t.setDefaultRenderer(Number.class, biasa);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 38));
        h.setDefaultRenderer(new Kepala());
        return t;
    }

    /** Bobot lebar kolom relatif; lebar proporsional saat jendela diubah ukurannya. */
    static void lebar(JTable t, int... bobot) {
        for (int i = 0; i < bobot.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(bobot[i] * 10);
        }
    }

    /** Kolom bergaya badge (pill berwarna). tandai (boleh null) menyorot baris tertentu. */
    static void badge(JTable t, IntPredicate tandai, int... kolom) {
        for (int c : kolom) {
            t.getColumnModel().getColumn(c).setCellRenderer(new Sel(true, tandai));
        }
    }

    /** Menyorot baris (mis. buku yang sudah ada di daftar pinjam). */
    static void penanda(JTable t, IntPredicate tandai) {
        Sel s = new Sel(false, tandai);
        t.setDefaultRenderer(Object.class, s);
        t.setDefaultRenderer(Number.class, s);
    }

    static JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        return sp;
    }

    static void isi(JTable t, List<Object[]> baris) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Object[] b : baris) {
            m.addRow(b);
        }
    }

    /** Indeks baris terpilih pada model (sesuai urutan data), atau -1. */
    static int terpilih(JTable t) {
        int r = t.getSelectedRow();
        return r < 0 ? -1 : t.convertRowIndexToModel(r);
    }

    private static final class Kepala extends JLabel implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        Kepala() {
            setOpaque(true);
            setBackground(Tema.PRIMER);
            setForeground(Color.WHITE);
            setFont(Tema.tebal(12f));
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v == null ? "" : v.toString());
            return this;
        }
    }

    /** Renderer sel: zebra, seleksi hijau, baris tertanda, dan badge status. */
    private static final class Sel extends JLabel implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean badge;
        private final IntPredicate tandai;
        private Color rowBg = Color.WHITE;
        private Color pillBg = Tema.HIJAU_MUDA;
        private Color pillFg = Tema.PRIMER;

        Sel(boolean badge, IntPredicate tandai) {
            this.badge = badge;
            this.tandai = tandai;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            boolean mark = tandai != null && tandai.test(t.convertRowIndexToModel(row));
            rowBg = sel ? Tema.PILIH : mark ? Tema.HIJAU_MUDA : (row % 2 == 0 ? Color.WHITE : Tema.ZEBRA);
            String s = v == null ? "" : v.toString();
            setText(s);
            setForeground(Tema.TEKS);
            setFont(mark ? Tema.tebal(13f) : Tema.biasa(13f));
            if (badge) {
                setFont(Tema.tebal(11f));
                warnaBadge(s);
            }
            return this;
        }

        private void warnaBadge(String s) {
            String k = s.toUpperCase();
            if (k.equals("NONAKTIF") || k.equals("DIARSIPKAN")) {
                pillBg = new Color(0xECEFED);
                pillFg = Tema.TEKS_2;
            } else if (k.equals("DIPINJAM")) {
                pillBg = new Color(0xFFF4E0);
                pillFg = new Color(0xA8690F);
            } else if (k.equals("TERLAMBAT") || k.equals("0")) {
                pillBg = new Color(0xFDEAEA);
                pillFg = new Color(0xC03A3A);
            } else if (k.equals("1")) {
                pillBg = new Color(0xFFF4E0);
                pillFg = new Color(0xA8690F);
            } else {
                pillBg = Tema.HIJAU_MUDA;
                pillFg = Tema.PRIMER;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Tema.GARIS);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            if (badge && !getText().isEmpty()) {
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int w = fm.stringWidth(getText()) + 20;
                int h = 22;
                int y = (getHeight() - h) / 2;
                g2.setColor(pillBg);
                g2.fillRoundRect(8, y, w, h, h, h);
                g2.setColor(pillFg);
                g2.drawString(getText(), 18, y + (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
                return;
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ dialog

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        Object[] pilihan = {"Ya, lanjutkan", "Batal"};
        return JOptionPane.showOptionDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[1]) == 0;
    }

    // ------------------------------------------------------------------ pekerjaan latar belakang

    /** Dipanggil GUI utama: true saat ada pekerjaan database berjalan (untuk indikator loading). */
    static void pasangPendengarMuat(Consumer<Boolean> p) {
        pendengarMuat = p;
    }

    private static void ubahSibuk(int delta) {
        sibuk += delta;
        pendengarMuat.accept(sibuk > 0);
    }

    /**
     * Menjalankan pekerjaan (akses database) di thread latar, lalu memanggil sukses di EDT.
     * LayananException ditampilkan sebagai peringatan ramah; kesalahan lain dicatat ke log.
     */
    static <T> void kerja(Component induk, Callable<T> pekerjaan, Consumer<T> sukses) {
        Window w = induk == null ? null : SwingUtilities.getWindowAncestor(induk);
        if (w != null) {
            w.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }
        ubahSibuk(1);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return pekerjaan.call();
            }

            @Override
            protected void done() {
                if (w != null) {
                    w.setCursor(Cursor.getDefaultCursor());
                }
                ubahSibuk(-1);
                try {
                    sukses.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause();
                    if (sebab instanceof LayananException) {
                        peringatan(induk, sebab.getMessage());
                    } else {
                        LOG.log(Level.SEVERE, "Kesalahan tak terduga", sebab);
                        JOptionPane.showMessageDialog(induk,
                                "Terjadi kesalahan tak terduga. Silakan coba lagi atau hubungi pengembang.",
                                "Kesalahan", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }.execute();
    }
}
