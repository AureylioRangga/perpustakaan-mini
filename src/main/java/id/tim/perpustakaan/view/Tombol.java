package id.tim.perpustakaan.view;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Tombol bergaya Fresh Green (primary / secondary / danger) dengan efek hover. Dilukis sendiri. */
public class Tombol extends JButton {
    private static final long serialVersionUID = 1L;

    public enum Jenis { PRIMARY, SECONDARY, DANGER }

    private Jenis jenis;
    private final Ikon.Jenis ikon;
    private boolean hover;

    public Tombol(String teks, Jenis jenis, Ikon.Jenis ikon) {
        super(teks);
        this.jenis = jenis;
        this.ikon = ikon;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(8, 14, 8, 14));
        setIconTextGap(8);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
        terapkanWarna();
    }

    public void setJenis(Jenis baru) {
        this.jenis = baru;
        terapkanWarna();
        repaint();
    }

    private Color fg() {
        switch (jenis) {
            case PRIMARY: return Color.WHITE;
            case DANGER: return Tema.BAHAYA;
            default: return Tema.GELAP;
        }
    }

    private void terapkanWarna() {
        setFont(Tema.tebal(13f));
        setForeground(fg());
        if (ikon != null) {
            setIcon(Ikon.of(ikon, 16, fg()));
            setDisabledIcon(Ikon.of(ikon, 16, Tema.TEKS_2));
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(36, d.height));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean tekan = getModel().isPressed();
        Color bg;
        Color garis = null;
        if (!isEnabled()) {
            bg = new Color(0xEEF2EF);
        } else if (jenis == Jenis.PRIMARY) {
            bg = tekan ? Tema.GELAP : hover ? new Color(0x256A49) : Tema.PRIMER;
        } else if (jenis == Jenis.DANGER) {
            bg = tekan ? new Color(0xF9D4D4) : hover ? new Color(0xFDEAEA) : Color.WHITE;
            garis = Tema.BAHAYA;
        } else {
            bg = tekan ? new Color(0xD3EBDC) : hover ? Tema.HIJAU_MUDA : Color.WHITE;
            garis = new Color(0xC9D8CE);
        }
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        if (garis != null && isEnabled()) {
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        }
        g2.dispose();
        if (!isEnabled()) {
            setForeground(Tema.TEKS_2);
        } else {
            setForeground(fg());
        }
        super.paintComponent(g);
    }
}
