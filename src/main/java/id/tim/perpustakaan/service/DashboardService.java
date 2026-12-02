package id.tim.perpustakaan.service;

import id.tim.perpustakaan.dao.DashboardDAO;
import id.tim.perpustakaan.model.DashboardSummary;
import id.tim.perpustakaan.model.DetailPeminjaman;
import id.tim.perpustakaan.model.Peminjaman;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class DashboardService extends BaseService {
    private static final int BATAS_DAFTAR = 10;
    private static final int BATAS_TERLAMBAT = 200;

    private final DashboardDAO dao = new DashboardDAO();

    public DashboardService() {
        this(Clock.systemDefaultZone());
    }

    public DashboardService(Clock clock) {
        super(clock);
    }

    /** Statistik dashboard + potensi denda item terlambat (dihitung lewat tipe Anggota). */
    public DashboardSummary ambilRingkasan() {
        return baca(c -> {
            DashboardSummary s = dao.ringkasan(c, hariIni());
            double potensi = 0;
            for (DetailPeminjaman d : isiEstimasi(dao.keterlambatan(c, hariIni(), 100000))) {
                potensi += d.getDenda();
            }
            s.setPotensiDendaTerlambat(potensi);
            return s;
        });
    }

    public List<Peminjaman> ambilAktivitasTerbaru() {
        return baca(c -> dao.aktivitasTerbaru(c, hariIni(), BATAS_DAFTAR));
    }

    /** Item terlambat dengan hari terlambat dan estimasi denda (belum tercatat di database). */
    public List<DetailPeminjaman> ambilKeterlambatan() {
        return baca(c -> isiEstimasi(dao.keterlambatan(c, hariIni(), BATAS_TERLAMBAT)));
    }

    private List<DetailPeminjaman> isiEstimasi(List<DetailPeminjaman> daftar) {
        for (DetailPeminjaman d : daftar) {
            int hari = (int) Math.max(0, ChronoUnit.DAYS.between(d.getPeminjaman().getBatasKembali(), hariIni()));
            d.setHariTerlambat(hari);
            d.setDenda(d.getPeminjaman().getAnggota().hitungDenda(hari));   // polymorphism
        }
        return daftar;
    }
}
