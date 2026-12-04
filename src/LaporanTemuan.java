import java.time.LocalDate;

public class LaporanTemuan extends Laporan {
    private String lokasiPenyimpanan;
    private String ciriKhusus;

    public LaporanTemuan(String id, String nama, String kategori, String warna,
                          String lokasi, LocalDate tanggal, Pengguna pelapor,
                          String lokasiPenyimpanan, String ciriKhusus) {
        super(id, nama, kategori, warna, lokasi, tanggal, pelapor);
        this.lokasiPenyimpanan = lokasiPenyimpanan.trim();
        this.ciriKhusus = ciriKhusus.trim();
    }

    public String getLokasiPenyimpanan() {
        return lokasiPenyimpanan;
    }

    public String bacaCiriKhusus(Admin admin) throws AksesDitolakException {
        if (admin == null || !admin.isTerautentikasi()) {
            throw new AksesDitolakException("Akses ditolak: Hanya Admin terautentikasi yang dapat melihat ciri khusus.");
        }
        return ciriKhusus;
    }

    // Serialisasi internal untuk PenyimpananData (Tabel 3.8) tanpa membuka getter publik ciriKhusus
    String toBarisBerkas() {
        return String.join(" | ",
                bersihkan(getIdLaporan()),
                bersihkan(getNamaBarang()),
                bersihkan(getKategori()),
                bersihkan(getWarna()),
                bersihkan(getLokasiKejadian()),
                getTanggalKejadian().toString(),
                getStatus().name(),
                bersihkan(getPelapor().getNama()),
                bersihkan(getPelapor().getKontak()),
                bersihkan(lokasiPenyimpanan),
                bersihkan(ciriKhusus));
    }

    private String bersihkan(String teks) {
        return teks == null ? "" : teks.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }

    @Override
    public String getDetailPublik() {
        return "Disimpan di: " + lokasiPenyimpanan + " | Ciri Khusus: [Disembunyikan]";
    }

    @Override
    public String getDetailLengkap(Admin admin) throws AksesDitolakException {
        String ciri = bacaCiriKhusus(admin);
        return "ID Laporan          : " + getIdLaporan()
                + "\nJenis Laporan       : Laporan Barang Temuan"
                + "\nNama Barang         : " + getNamaBarang()
                + "\nKategori            : " + getKategori()
                + "\nWarna               : " + getWarna()
                + "\nLokasi Penemuan     : " + getLokasiKejadian()
                + "\nTanggal Penemuan    : " + getTanggalFormatted()
                + "\nStatus              : " + getStatus().getLabel()
                + "\nNama Penemu         : " + getPelapor().getNama()
                + "\nKontak Penemu       : " + getPelapor().getKontak()
                + "\nLokasi Penyimpanan  : " + lokasiPenyimpanan
                + "\n--------------------------------------------------"
                + "\nCIRI KHUSUS TERSEMBUNYI (VERIFIKASI):\n" + ciri;
    }
}