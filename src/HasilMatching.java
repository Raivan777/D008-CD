public class HasilMatching {
    private LaporanHilang laporanHilang;
    private LaporanTemuan laporanTemuan;
    private int skorKategori;
    private int skorNama;
    private int skorWarna;
    private int skorLokasi;
    private int skorWaktu;

    public HasilMatching(LaporanHilang laporanHilang, LaporanTemuan laporanTemuan,
                         int skorKategori, int skorNama, int skorWarna,
                         int skorLokasi, int skorWaktu) {
        this.laporanHilang = laporanHilang;
        this.laporanTemuan = laporanTemuan;
        this.skorKategori = skorKategori;
        this.skorNama = skorNama;
        this.skorWarna = skorWarna;
        this.skorLokasi = skorLokasi;
        this.skorWaktu = skorWaktu;
    }

    public int getSkorTotal() {
        return skorKategori + skorNama + skorWarna + skorLokasi + skorWaktu;
    }

    public boolean isKandidat() {
        return getSkorTotal() >= LostFoundService.AMBANG_BATAS;
    }

    public LaporanHilang getLaporanHilang() {
        return laporanHilang;
    }

    public LaporanTemuan getLaporanTemuan() {
        return laporanTemuan;
    }

    public int getSkorKategori() {
        return skorKategori;
    }

    public int getSkorNama() {
        return skorNama;
    }

    public int getSkorWarna() {
        return skorWarna;
    }

    public int getSkorLokasi() {
        return skorLokasi;
    }

    public int getSkorWaktu() {
        return skorWaktu;
    }

    public String getRingkasanSkor() {
        return String.format("K:%d | N:%d | W:%d | L:%d | T:%d",
                skorKategori, skorNama, skorWarna, skorLokasi, skorWaktu);
    }
}