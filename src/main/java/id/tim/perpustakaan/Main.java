package id.tim.perpustakaan;

import id.tim.perpustakaan.service.DashboardService;
import id.tim.perpustakaan.service.LayananException;
import id.tim.perpustakaan.service.PerpustakaanService;
import id.tim.perpustakaan.view.PerpustakaanGUI;
import id.tim.perpustakaan.view.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Titik masuk aplikasi. Seluruh pekerjaan Swing dijalankan di Event Dispatch Thread. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();   // FlatLaf + tema Fresh Green; harus sebelum komponen GUI dibuat
            PerpustakaanService service = new PerpustakaanService();
            DashboardService dashboardService = new DashboardService();

            while (true) {
                try {
                    service.cekKoneksi();
                    break;
                } catch (LayananException e) {
                    int pilihan = JOptionPane.showConfirmDialog(null,
                            e.getMessage() + "\n\nCoba hubungkan lagi?",
                            "Koneksi Database Gagal", JOptionPane.YES_NO_OPTION,
                            JOptionPane.ERROR_MESSAGE);
                    if (pilihan != JOptionPane.YES_OPTION) {
                        System.exit(1);
                    }
                }
            }
            new PerpustakaanGUI(service, dashboardService).setVisible(true);
        });
    }
}
