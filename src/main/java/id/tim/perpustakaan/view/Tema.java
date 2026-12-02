package id.tim.perpustakaan.view;

import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;

/** Palet warna dan pemasangan Look and Feel (FlatLaf) untuk tema Fresh Green. */
public final class Tema {
    public static final Color PRIMER = new Color(0x2E7D57);
    public static final Color GELAP = new Color(0x1B4332);
    public static final Color SEKUNDER = new Color(0x52A879);
    public static final Color HIJAU_MUDA = new Color(0xE8F5EC);
    public static final Color BG = new Color(0xF5F8F6);
    public static final Color KARTU = Color.WHITE;
    public static final Color TEKS = new Color(0x26352D);
    public static final Color TEKS_2 = new Color(0x718078);
    public static final Color GARIS = new Color(0xE1EAE3);
    public static final Color BAHAYA = new Color(0xDC5252);
    public static final Color PERINGATAN = new Color(0xE6A23C);
    public static final Color ZEBRA = new Color(0xFAFCFB);
    public static final Color PILIH = new Color(0xD3EBDC);

    private Tema() {
    }

    public static Font tebal(float ukuran) {
        return UIManager.getFont("Label.font").deriveFont(Font.BOLD, ukuran);
    }

    public static Font biasa(float ukuran) {
        return UIManager.getFont("Label.font").deriveFont(Font.PLAIN, ukuran);
    }

    /** Memasang FlatLaf (aksen hijau). Jika FlatLaf tidak tersedia, memakai look and feel sistem. */
    public static void pasang() {
        boolean flat = false;
        try {
            com.formdev.flatlaf.FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#2E7D57"));
            flat = com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Throwable t) {
            // lanjut ke fallback
        }
        if (!flat) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // pakai bawaan
            }
        }
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", SEKUNDER);
        UIManager.put("Component.borderColor", GARIS);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ProgressBar.foreground", new ColorUIResource(SEKUNDER));
        UIManager.put("Table.selectionBackground", new ColorUIResource(PILIH));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEKS));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(PILIH));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEKS));
        UIManager.put("ToolTip.background", new ColorUIResource(GELAP));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
    }
}
