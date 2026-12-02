package id.tim.perpustakaan.view;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/** Ikon vektor sederhana (digambar dengan Java2D) sehingga tidak butuh file gambar atau library tambahan. */
public final class Ikon implements Icon {
    public enum Jenis {
        DASHBOARD, ANGGOTA, BUKU, SIRKULASI, RIWAYAT, TAMBAH, EDIT, HAPUS, CARI, EKSPOR,
        TUMPUK, CEKLIS, KOIN, PERINGATAN, REFRESH, SIMPAN
    }

    private final Jenis jenis;
    private final int ukuran;
    private final Color warna;

    private Ikon(Jenis jenis, int ukuran, Color warna) {
        this.jenis = jenis;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    public static Ikon of(Jenis jenis, int ukuran, Color warna) {
        return new Ikon(jenis, ukuran, warna);
    }

    @Override public int getIconWidth() { return ukuran; }
    @Override public int getIconHeight() { return ukuran; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.scale(ukuran / 24.0, ukuran / 24.0);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(warna);
        switch (jenis) {
            case DASHBOARD:
                g2.drawRoundRect(3, 3, 7, 7, 2, 2); g2.drawRoundRect(14, 3, 7, 7, 2, 2);
                g2.drawRoundRect(3, 14, 7, 7, 2, 2); g2.drawRoundRect(14, 14, 7, 7, 2, 2);
                break;
            case ANGGOTA:
                g2.drawOval(8, 3, 8, 8);
                g2.draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN));
                break;
            case BUKU:
                g2.drawRoundRect(5, 3, 14, 18, 3, 3); g2.drawLine(9, 3, 9, 21); g2.drawLine(12, 8, 16, 8);
                break;
            case SIRKULASI:
                g2.drawLine(4, 8, 19, 8); g2.drawLine(15, 4, 19, 8); g2.drawLine(15, 12, 19, 8);
                g2.drawLine(20, 16, 5, 16); g2.drawLine(9, 12, 5, 16); g2.drawLine(9, 20, 5, 16);
                break;
            case RIWAYAT:
                g2.drawOval(3, 3, 18, 18); g2.drawLine(12, 7, 12, 12); g2.drawLine(12, 12, 16, 14);
                break;
            case TAMBAH:
                g2.drawLine(12, 5, 12, 19); g2.drawLine(5, 12, 19, 12);
                break;
            case EDIT:
                g2.drawLine(5, 19, 6, 15); g2.drawLine(6, 15, 16, 5); g2.drawLine(16, 5, 19, 8);
                g2.drawLine(19, 8, 9, 18); g2.drawLine(9, 18, 5, 19);
                break;
            case HAPUS:
                Path2D t = new Path2D.Double();
                t.moveTo(6, 7); t.lineTo(7, 20); t.lineTo(17, 20); t.lineTo(18, 7);
                g2.draw(t);
                g2.drawLine(4, 7, 20, 7); g2.drawLine(9, 7, 9, 4); g2.drawLine(9, 4, 15, 4); g2.drawLine(15, 4, 15, 7);
                break;
            case CARI:
                g2.drawOval(4, 4, 12, 12); g2.drawLine(14, 14, 20, 20);
                break;
            case EKSPOR:
                g2.drawLine(12, 4, 12, 15); g2.drawLine(7, 10, 12, 15); g2.drawLine(17, 10, 12, 15);
                g2.drawLine(5, 20, 19, 20);
                break;
            case TUMPUK:
                g2.drawRoundRect(3, 15, 18, 5, 2, 2); g2.drawRoundRect(5, 9, 14, 5, 2, 2); g2.drawRoundRect(7, 3, 10, 5, 2, 2);
                break;
            case CEKLIS:
                g2.drawOval(3, 3, 18, 18);
                g2.drawLine(8, 12, 11, 15); g2.drawLine(11, 15, 16, 9);
                break;
            case KOIN:
                g2.drawOval(3, 3, 18, 18); g2.drawLine(9, 12, 15, 12); g2.drawLine(12, 7, 12, 17);
                break;
            case PERINGATAN:
                Path2D s = new Path2D.Double();
                s.moveTo(12, 3); s.lineTo(22, 20); s.lineTo(2, 20); s.closePath();
                g2.draw(s);
                g2.drawLine(12, 9, 12, 14); g2.drawLine(12, 17, 12, 17);
                break;
            case REFRESH:
                g2.draw(new Arc2D.Double(4, 4, 16, 16, 40, 280, Arc2D.OPEN));
                g2.drawLine(20, 3, 20, 9); g2.drawLine(20, 9, 14, 9);
                break;
            case SIMPAN:
                g2.drawRoundRect(4, 4, 16, 16, 3, 3); g2.drawRect(8, 4, 8, 6); g2.drawRect(8, 14, 8, 6);
                break;
            default:
                break;
        }
        g2.dispose();
    }
}
