import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public abstract class Laporan {
    private String idLaporan;
    private String namaBarang;
    private String kategori;
    private String warna;
    private String lokasiKejadian;
    private LocalDate tanggalKejadian;
    private StatusLaporan status;
    private Pengguna pelapor;

    protected Laporan(String id, String nama, String kategori, String warna,
                      String lokasi, LocalDate tanggal, Pengguna pelapor) {
        this.idLaporan = id;
        this.namaBarang = nama.trim();
        this.kategori = kategori.trim();
        this.warna = warna.trim();
        this.lokasiKejadian = lokasi.trim();
        this.tanggalKejadian = tanggal;
        this.status = StatusLaporan.TERBUKA;
        this.pelapor = (pelapor != null) ? pelapor : new Pengguna("Anonim", "-");
    }

    public String getIdLaporan() {
        return idLaporan;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public String getWarna() {
        return warna;
    }

    public String getLokasiKejadian() {
        return lokasiKejadian;
    }

    public LocalDate getTanggalKejadian() {
        return tanggalKejadian;
    }

    public String getTanggalFormatted() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd-MM-yyyy", Locale.forLanguageTag("id-ID"));
        return tanggalKejadian.format(fmt);
    }

    public Pengguna getPelapor() {
        return pelapor;
    }

    public StatusLaporan getStatus() {
        return status;
    }

    public void setStatus(StatusLaporan status) {
        this.status = status;
    }

    public boolean isSelesai() {
        return status == StatusLaporan.SELESAI_DIKLAIM
                || status == StatusLaporan.SELESAI_DIVERIFIKASI_ADMIN;
    }

    public abstract String getDetailPublik();

    public abstract String getDetailLengkap(Admin admin) throws AksesDitolakException;
}