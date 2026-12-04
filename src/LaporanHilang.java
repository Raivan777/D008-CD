import java.time.LocalDate;

public class LaporanHilang extends Laporan {
    private String kronologi;

    public LaporanHilang(String id, String nama, String kategori, String warna,
                         String lokasi, LocalDate tanggal, Pengguna pelapor, String kronologi) {
        super(id, nama, kategori, warna, lokasi, tanggal, pelapor);
        this.kronologi = kronologi.trim();
    }

    public String getKronologi() {
        return kronologi;
    }

    @Override
    public String getDetailPublik() {
        return "Kronologi: " + kronologi;
    }

    @Override
    public String getDetailLengkap(Admin admin) throws AksesDitolakException {
        if (admin == null || !admin.isTerautentikasi()) {
            throw new AksesDitolakException("Akses ditolak: Admin belum terautentikasi.");
        }
        return "ID Laporan       : " + getIdLaporan()
                + "\nJenis Laporan    : Laporan Barang Hilang"
                + "\nNama Barang      : " + getNamaBarang()
                + "\nKategori         : " + getKategori()
                + "\nWarna            : " + getWarna()
                + "\nLokasi Hilang    : " + getLokasiKejadian()
                + "\nTanggal Kejadian : " + getTanggalFormatted()
                + "\nStatus           : " + getStatus().getLabel()
                + "\nNama Pelapor     : " + getPelapor().getNama()
                + "\nKontak Pelapor   : " + getPelapor().getKontak()
                + "\n--------------------------------------------------"
                + "\nKRONOLOGI KEHILANGAN:\n" + kronologi;
    }
}