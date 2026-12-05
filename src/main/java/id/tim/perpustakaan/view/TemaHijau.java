package id.tim.perpustakaan.view;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Palet warna, tipografi, ikon vektor, dan komponen kustom tema Fresh Green. */
final class TemaHijau {
    static final Color SIDEBAR_BG = new Color(19, 46, 34);
    static final Color SIDEBAR_SURFACE = new Color(27, 64, 48);
    static final Color SIDEBAR_HOVER = new Color(33, 78, 58);
    static final Color SIDEBAR_ACTIVE_BG = new Color(22, 101, 68);
    static final Color SIDEBAR_ACCENT = new Color(52, 211, 153);
    static final Color SIDEBAR_TEXT = new Color(236, 253, 245);
    static final Color SIDEBAR_MUTED = new Color(148, 191, 170);

    static final Color BG_CANVAS = new Color(242, 246, 244);
    static final Color BG_CARD = Color.WHITE;
    static final Color BORDER_CARD = new Color(216, 228, 221);
    static final Color BORDER_INPUT = new Color(203, 218, 210);

    static final Color PRIMARY = new Color(5, 150, 105);
    static final Color PRIMARY_HOVER = new Color(4, 120, 87);
    static final Color PRIMARY_DARK = new Color(6, 95, 70);
    static final Color PRIMARY_SOFT = new Color(209, 250, 229);
    static final Color PRIMARY_MINT_BG = new Color(236, 253, 245);

    static final Color INFO = new Color(2, 132, 199);
    static final Color INFO_HOVER = new Color(3, 105, 161);
    static final Color INFO_SOFT = new Color(224, 242, 254);

    static final Color WARNING = new Color(217, 119, 6);
    static final Color WARNING_HOVER = new Color(180, 83, 9);
    static final Color WARNING_SOFT = new Color(254, 243, 199);

    static final Color DANGER = new Color(220, 38, 38);
    static final Color DANGER_HOVER = new Color(185, 28, 28);
    static final Color DANGER_SOFT = new Color(254, 226, 226);

    static final Color SECONDARY_BG = new Color(238, 243, 240);
    static final Color SECONDARY_HOVER = new Color(224, 233, 228);

    static final Color TEXT_DARK = new Color(17, 24, 39);
    static final Color TEXT_BODY = new Color(55, 65, 81);
    static final Color TEXT_MUTED = new Color(107, 114, 128);
    static final Color ROW_ALT = new Color(248, 251, 249);
    static final Color GRID_LINE = new Color(229, 236, 232);

    private static final String FONT_NAME = pilihFont();

    private TemaHijau() {
    }

    private static String pilihFont() {
        for (String kandidat : new String[]{"Segoe UI", "Inter", "SansSerif"}) {
            Font f = new Font(kandidat, Font.PLAIN, 13);
            if (kandidat.equalsIgnoreCase(f.getFamily()) || "SansSerif".equals(kandidat)) {
                return kandidat;
            }
        }
        return "SansSerif";
    }

    static Font font(int style, float size) {
        return new Font(FONT_NAME, style, Math.round(size));
    }

    /** Menerapkan font dan warna dasar ke UIManager agar dialog & komponen bawaan selaras. */
    static void terapkanGlobalUi() {
        Font base = font(Font.PLAIN, 13);
        Font bold = font(Font.BOLD, 13);
        UIManager.put("defaultFont", base);
        UIManager.put("Label.font", base);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("Button.font", bold);
        UIManager.put("TextField.font", base);
        UIManager.put("ComboBox.font", base);
        UIManager.put("Table.font", base);
        UIManager.put("TableHeader.font", font(Font.BOLD, 12));
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("OptionPane.messageFont", base);
        UIManager.put("OptionPane.buttonFont", bold);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_SOFT);
        UIManager.put("ComboBox.selectionForeground", PRIMARY_DARK);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", TEXT_DARK);
        UIManager.put("TextField.caretForeground", PRIMARY);
        UIManager.put("SplitPane.background", BG_CANVAS);
        UIManager.put("ToolTip.background", SIDEBAR_BG);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
    }

    static JTextField styleField(JTextField field) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setOpaque(true);
        field.setBorder(new InputBorder(false));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(new InputBorder(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(new InputBorder(false));
            }
        });
        return field;
    }

    static <T> JComboBox<T> styleCombo(JComboBox<T> combo) {
        combo.setFont(font(Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_INPUT, 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        return combo;
    }

    static JLabel labelForm(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(TEXT_BODY);
        return l;
    }

    static JPanel headerSeksi(String judul, String subjudul) {
        JPanel p = new JPanel(new java.awt.BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel lJudul = new JLabel(judul);
        lJudul.setFont(font(Font.BOLD, 15));
        lJudul.setForeground(TEXT_DARK);
        p.add(lJudul, java.awt.BorderLayout.NORTH);
        if (subjudul != null && !subjudul.isBlank()) {
            JLabel lSub = new JLabel(subjudul);
            lSub.setFont(font(Font.PLAIN, 12));
            lSub.setForeground(TEXT_MUTED);
            p.add(lSub, java.awt.BorderLayout.SOUTH);
        }
        return p;
    }

    static void styleScrollBar(JScrollBar sb) {
        sb.setUI(new ScrollBarModern());
        sb.setPreferredSize(new Dimension(9, 9));
        sb.setUnitIncrement(16);
    }

    static void antiAlias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // ------------------------------------------------------------------ Komponen Kartu & Banner

    /** Panel kartu putih bersudut membulat dengan border halus dan aksen opsional di sisi kiri. */
    static class KartuPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int arc;
        private final Color accent;

        KartuPanel() {
            this(14, null);
        }

        KartuPanel(int arc, Color accent) {
            this.arc = arc;
            this.accent = accent;
            setOpaque(false);
            setBackground(BG_CARD);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            if (accent != null) {
                g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, arc, arc));
                g2.setColor(accent);
                g2.fillRect(0, 0, 5, h);
                g2.setClip(null);
            }
            g2.setColor(BORDER_CARD);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel banner gradien hijau segar bersudut membulat untuk hero Dashboard. */
    static class GradientPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color dari;
        private final Color ke;
        private final int arc;

        GradientPanel(Color dari, Color ke, int arc) {
            this.dari = dari;
            this.ke = ke;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, dari, w, h, ke));
            g2.fillRoundRect(0, 0, w, h, arc, arc);
            // Dekorasi lingkaran transparan lembut
            g2.setColor(new Color(255, 255, 255, 24));
            g2.fillOval(w - 170, -45, 200, 200);
            g2.fillOval(w - 90, h - 75, 130, 130);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ Tombol Modern

    enum VarianTombol {
        PRIMARY, INFO, WARNING, DANGER, SECONDARY, OUTLINE, HERO_LIGHT
    }

    static TombolModern tombol(JButton src, VarianTombol varian) {
        TombolModern b = new TombolModern(src.getText(), varian);
        return b;
    }

    static class TombolModern extends JButton {
        private static final long serialVersionUID = 1L;
        private VarianTombol varian;
        private boolean hover;

        TombolModern(String text, VarianTombol varian) {
            this(text, varian, null);
        }

        TombolModern(String text, VarianTombol varian, IkonVektor.Jenis ikon) {
            super(text);
            this.varian = varian;
            setFont(font(Font.BOLD, 12.5f));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            if (ikon != null) {
                setIcon(new IkonVektor(ikon, 15, warnaTeks()));
                setIconTextGap(7);
            }
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setVarian(VarianTombol varian) {
            this.varian = varian;
            repaint();
        }

        private Color warnaLatar() {
            if (!isEnabled()) {
                return new Color(229, 235, 232);
            }
            return switch (varian) {
                case PRIMARY -> hover ? PRIMARY_HOVER : PRIMARY;
                case INFO -> hover ? INFO_HOVER : INFO;
                case WARNING -> hover ? WARNING_HOVER : WARNING;
                case DANGER -> hover ? DANGER_HOVER : DANGER;
                case SECONDARY -> hover ? SECONDARY_HOVER : SECONDARY_BG;
                case OUTLINE -> hover ? PRIMARY_MINT_BG : Color.WHITE;
                case HERO_LIGHT -> hover ? new Color(236, 253, 245) : Color.WHITE;
            };
        }

        private Color warnaTeks() {
            if (!isEnabled()) {
                return new Color(156, 163, 175);
            }
            return switch (varian) {
                case PRIMARY, INFO, WARNING, DANGER -> Color.WHITE;
                case SECONDARY -> TEXT_BODY;
                case OUTLINE, HERO_LIGHT -> PRIMARY_DARK;
            };
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(warnaLatar());
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            if (varian == VarianTombol.OUTLINE) {
                g2.setColor(isEnabled() ? PRIMARY : BORDER_CARD);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            } else if (varian == VarianTombol.SECONDARY) {
                g2.setColor(BORDER_CARD);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            }
            g2.dispose();
            setForeground(warnaTeks());
            super.paintComponent(g);
        }
    }

    /** Konfigurasi tampilan tombol standar yang sudah dideklarasikan sebagai field JButton. */
    static void gayaTombol(JButton btn, VarianTombol varian, IkonVektor.Jenis ikon) {
        btn.setFont(font(Font.BOLD, 12.5f));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.putClientProperty("varian", varian);
        btn.putClientProperty("hover", Boolean.FALSE);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                VarianTombol v = (VarianTombol) b.getClientProperty("varian");
                boolean hv = Boolean.TRUE.equals(b.getClientProperty("hover"));
                Graphics2D g2 = (Graphics2D) g.create();
                antiAlias(g2);
                int w = b.getWidth();
                int h = b.getHeight();
                Color bg = !b.isEnabled() ? new Color(229, 235, 232) : switch (v) {
                    case PRIMARY -> hv ? PRIMARY_HOVER : PRIMARY;
                    case INFO -> hv ? INFO_HOVER : INFO;
                    case WARNING -> hv ? WARNING_HOVER : WARNING;
                    case DANGER -> hv ? DANGER_HOVER : DANGER;
                    case SECONDARY -> hv ? SECONDARY_HOVER : SECONDARY_BG;
                    case OUTLINE -> hv ? PRIMARY_MINT_BG : Color.WHITE;
                    case HERO_LIGHT -> hv ? PRIMARY_MINT_BG : Color.WHITE;
                };
                Color fg = !b.isEnabled() ? new Color(156, 163, 175) : switch (v) {
                    case PRIMARY, INFO, WARNING, DANGER -> Color.WHITE;
                    case SECONDARY -> TEXT_BODY;
                    case OUTLINE, HERO_LIGHT -> PRIMARY_DARK;
                };
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
                if (v == VarianTombol.OUTLINE) {
                    g2.setColor(b.isEnabled() ? PRIMARY : BORDER_CARD);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                } else if (v == VarianTombol.SECONDARY) {
                    g2.setColor(BORDER_CARD);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
                }
                g2.dispose();
                b.setForeground(fg);
                super.paint(g, c);
            }
        });
        if (ikon != null) {
            Color iconColor = switch (varian) {
                case PRIMARY, INFO, WARNING, DANGER -> Color.WHITE;
                case SECONDARY -> TEXT_BODY;
                case OUTLINE, HERO_LIGHT -> PRIMARY_DARK;
            };
            btn.setIcon(new IkonVektor(ikon, 15, iconColor));
            btn.setIconTextGap(6);
        }
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.putClientProperty("hover", Boolean.TRUE);
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.putClientProperty("hover", Boolean.FALSE);
                btn.repaint();
            }
        });
    }

    /** Tombol menu pada sidebar gelap Fresh Green. */
    static class SidebarButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final IkonVektor.Jenis jenisIkon;
        private boolean aktif;
        private boolean hover;

        SidebarButton(String teks, IkonVektor.Jenis jenisIkon) {
            super(teks);
            this.jenisIkon = jenisIkon;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(font(Font.BOLD, 13.5f));
            setForeground(SIDEBAR_MUTED);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 14));
            setIconTextGap(12);
            perbaruiIkon();
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? SIDEBAR_TEXT : SIDEBAR_MUTED);
            perbaruiIkon();
            repaint();
        }

        private void perbaruiIkon() {
            setIcon(new IkonVektor(jenisIkon, 18, aktif ? SIDEBAR_ACCENT : SIDEBAR_MUTED));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            int w = getWidth();
            int h = getHeight();
            if (aktif) {
                g2.setColor(SIDEBAR_ACTIVE_BG);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(SIDEBAR_ACCENT);
                g2.fillRoundRect(0, 7, 4, h - 14, 4, 4);
            } else if (hover) {
                g2.setColor(SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ Border & Scrollbar

    private static class InputBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final boolean focused;

        InputBorder(boolean focused) {
            this.focused = focused;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            g2.setColor(focused ? PRIMARY : BORDER_INPUT);
            g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
            g2.drawRoundRect(x, y, width - 1, height - 1, 8, 8);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(6, 10, 6, 10);
            return insets;
        }
    }

    private static class ScrollBarModern extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(180, 198, 189);
            thumbHighlightColor = PRIMARY;
            trackColor = new Color(244, 247, 245);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return tombolKosong();
        }

        private static JButton tombolKosong() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            g2.setColor(isThumbRollover() ? PRIMARY : thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 1, Math.max(4, r.width - 2), Math.max(4, r.height - 2), 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ Badge Label

    /** Badge bulat kecil berwarna lembut untuk label ringkas atau penanda langkah. */
    static class BadgeLabel extends JLabel {
        private static final long serialVersionUID = 1L;
        private final Color bg;

        BadgeLabel(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(font(Font.BOLD, 11.5f));
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ------------------------------------------------------------------ Ikon Vektor Graphics2D

    static class IkonVektor implements Icon {
        enum Jenis {
            LOGO, DASHBOARD, ANGGOTA, BUKU, SIRKULASI, RIWAYAT,
            SEARCH, PLUS, SAVE, RESET, ARCHIVE, CATEGORY, EXPORT,
            RETURN_BOOK, CLOCK, ALERT, REFRESH, STACK, CHECK
        }

        private final Jenis jenis;
        private final int size;
        private final Color color;

        IkonVektor(Jenis jenis, int size, Color color) {
            this.jenis = jenis;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            antiAlias(g2);
            g2.translate(x, y);
            g2.setColor(color);
            float s = size / 24f;
            g2.scale(s, s);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (jenis) {
                case LOGO, BUKU -> {
                    g2.drawRoundRect(4, 3, 16, 18, 3, 3);
                    g2.drawLine(8, 3, 8, 21);
                    g2.drawLine(11, 8, 17, 8);
                    g2.drawLine(11, 12, 16, 12);
                }
                case DASHBOARD -> {
                    g2.drawRoundRect(3, 3, 8, 8, 2, 2);
                    g2.drawRoundRect(13, 3, 8, 8, 2, 2);
                    g2.drawRoundRect(3, 13, 8, 8, 2, 2);
                    g2.drawRoundRect(13, 13, 8, 8, 2, 2);
                }
                case ANGGOTA -> {
                    g2.drawOval(8, 4, 8, 8);
                    g2.drawArc(4, 14, 16, 10, 0, 180);
                }
                case SIRKULASI -> {
                    g2.drawLine(4, 8, 19, 8);
                    g2.drawLine(15, 4, 19, 8);
                    g2.drawLine(15, 12, 19, 8);
                    g2.drawLine(20, 16, 5, 16);
                    g2.drawLine(9, 12, 5, 16);
                    g2.drawLine(9, 20, 5, 16);
                }
                case RIWAYAT, CLOCK -> {
                    g2.drawOval(3, 3, 18, 18);
                    g2.drawLine(12, 7, 12, 12);
                    g2.drawLine(12, 12, 16, 14);
                }
                case SEARCH -> {
                    g2.drawOval(4, 4, 12, 12);
                    g2.drawLine(14, 14, 20, 20);
                }
                case PLUS -> {
                    g2.drawLine(12, 5, 12, 19);
                    g2.drawLine(5, 12, 19, 12);
                }
                case SAVE, CHECK -> {
                    g2.drawLine(5, 12, 10, 17);
                    g2.drawLine(10, 17, 19, 7);
                }
                case RESET, REFRESH -> {
                    g2.drawArc(4, 4, 16, 16, 40, 290);
                    g2.drawLine(16, 4, 20, 7);
                    g2.drawLine(20, 7, 16, 10);
                }
                case ARCHIVE -> {
                    g2.drawRoundRect(3, 4, 18, 5, 2, 2);
                    g2.drawRoundRect(5, 9, 14, 11, 2, 2);
                    g2.drawLine(10, 13, 14, 13);
                }
                case CATEGORY, STACK -> {
                    g2.drawPolygon(new int[]{12, 3, 12, 21}, new int[]{4, 9, 14, 9}, 4);
                    g2.drawPolyline(new int[]{3, 12, 21}, new int[]{14, 19, 14}, 3);
                }
                case EXPORT -> {
                    g2.drawLine(12, 15, 12, 4);
                    g2.drawLine(8, 8, 12, 4);
                    g2.drawLine(16, 8, 12, 4);
                    g2.drawPolyline(new int[]{4, 4, 20, 20}, new int[]{15, 20, 20, 15}, 4);
                }
                case RETURN_BOOK -> {
                    g2.drawArc(5, 6, 14, 12, 270, 210);
                    g2.drawLine(9, 6, 5, 10);
                    g2.drawLine(5, 10, 9, 14);
                }
                case ALERT -> {
                    g2.drawPolygon(new int[]{12, 3, 21}, new int[]{3, 20, 20}, 3);
                    g2.drawLine(12, 9, 12, 14);
                    g2.fillOval(11, 16, 2, 2);
                }
            }
            g2.dispose();
        }
    }

    /** Utilitas memotong string jika terlalu panjang di komponen custom. */
    static String elipsis(FontMetrics fm, String teks, int maxWidth) {
        if (teks == null || fm.stringWidth(teks) <= maxWidth) {
            return teks;
        }
        String suf = "...";
        int limit = maxWidth - fm.stringWidth(suf);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < teks.length(); i++) {
            char ch = teks.charAt(i);
            if (fm.stringWidth(sb.toString() + ch) > limit) {
                break;
            }
            sb.append(ch);
        }
        return sb.append(suf).toString();
    }
}
