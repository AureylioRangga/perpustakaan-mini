package id.tim.perpustakaan.view;

import id.tim.perpustakaan.service.LayananException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Utilitas tampilan: format, tabel modern, dialog, dan pekerjaan latar belakang agar UI tidak membeku. */
final class Ui {
    private static final Logger LOG = Logger.getLogger(Ui.class.getName());
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DecimalFormat RUPIAH;

    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        RUPIAH = new DecimalFormat("#,##0", s);
    }

    private Ui() {
    }

    static synchronized String rupiah(double nilai) {
        return "Rp" + RUPIAH.format(nilai);
    }

    static String tgl(LocalDate t) {
        return t == null ? "-" : TGL.format(t);
    }

    static JTable tabel(String... kolom) {
        DefaultTableModel m = new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(34);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.setFont(TemaHijau.font(Font.PLAIN, 13));
        t.setForeground(TemaHijau.TEXT_DARK);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(TemaHijau.PRIMARY_SOFT);
        t.setSelectionForeground(TemaHijau.PRIMARY_DARK);
        t.setGridColor(TemaHijau.GRID_LINE);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = t.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new HeaderRenderer());

        t.setDefaultRenderer(Object.class, new FreshTableCellRenderer());
        return t;
    }

    static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(TemaHijau.BORDER_CARD));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBackground(Color.WHITE);
        TemaHijau.styleScrollBar(sp.getVerticalScrollBar());
        TemaHijau.styleScrollBar(sp.getHorizontalScrollBar());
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

    static void baris(JPanel p, int y, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(5, 6, 5, 10);
        p.add(label.isEmpty() ? new JLabel() : TemaHijau.labelForm(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(field, g);
    }

    static JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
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

    // ------------------------------------------------------------------ Renderer Tabel Modern

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        HeaderRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(TemaHijau.PRIMARY_MINT_BG);
            setForeground(TemaHijau.PRIMARY_DARK);
            setFont(TemaHijau.font(Font.BOLD, 12));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(167, 243, 208)),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    private static class FreshTableCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private Color pillBg;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            pillBg = null;
            String text = value == null ? "" : String.valueOf(value);
            String colName = table.getColumnName(column).toLowerCase();

            setFont(TemaHijau.font(Font.PLAIN, 13));
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

            if (isSelected) {
                setBackground(TemaHijau.PRIMARY_SOFT);
                setForeground(TemaHijau.PRIMARY_DARK);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : TemaHijau.ROW_ALT);
                setForeground(TemaHijau.TEXT_DARK);
            }

            // Penataan badge & warna semantik untuk status, keterlambatan, dan denda
            if ("AKTIF".equals(text) || "DIKEMBALIKAN".equals(text)) {
                pillBg = TemaHijau.PRIMARY_SOFT;
                setForeground(TemaHijau.PRIMARY_DARK);
                setFont(TemaHijau.font(Font.BOLD, 11.5f));
            } else if ("DIPINJAM".equals(text)) {
                pillBg = TemaHijau.WARNING_SOFT;
                setForeground(TemaHijau.WARNING_HOVER);
                setFont(TemaHijau.font(Font.BOLD, 11.5f));
            } else if ("NONAKTIF".equals(text) || "DIARSIPKAN".equals(text)) {
                pillBg = TemaHijau.DANGER_SOFT;
                setForeground(TemaHijau.DANGER_HOVER);
                setFont(TemaHijau.font(Font.BOLD, 11.5f));
            } else if ((colName.contains("terlambat") || colName.contains("denda"))
                    && !text.equals("0") && !text.equals("Rp0") && !text.equals("-")) {
                setForeground(TemaHijau.DANGER);
                setFont(TemaHijau.font(Font.BOLD, 13));
            } else if (colName.contains("tersedia") && "0".equals(text)) {
                setForeground(TemaHijau.DANGER);
                setFont(TemaHijau.font(Font.BOLD, 13));
            }

            if (value instanceof Number || text.startsWith("Rp")) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (pillBg != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                TemaHijau.antiAlias(g2);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                int textW = getFontMetrics(getFont()).stringWidth(getText());
                int w = Math.min(getWidth() - 8, textW + 12);
                int h = 22;
                int y = (getHeight() - h) / 2;
                g2.setColor(pillBg);
                g2.fillRoundRect(4, y, w, h, 12, 12);
                g2.dispose();
                setOpaque(false);
                super.paintComponent(g);
                setOpaque(true);
                return;
            }
            super.paintComponent(g);
        }
    }
}
