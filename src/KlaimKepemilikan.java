public class KlaimKepemilikan {
    private String idKlaim;
    private LaporanHilang laporanHilang;
    private LaporanTemuan laporanTemuan;
    private String jawabanBukti;
    private StatusKlaim status;
    private String catatanAdmin;

    public KlaimKepemilikan(String idKlaim, LaporanHilang laporanHilang,
                            LaporanTemuan laporanTemuan, String jawabanBukti) {
        this.idKlaim = idKlaim;
        this.laporanHilang = laporanHilang;
        this.laporanTemuan = laporanTemuan;
        this.jawabanBukti = jawabanBukti.trim();
        this.status = StatusKlaim.MENUNGGU;
        this.catatanAdmin = "-";
    }

    public KlaimKepemilikan(String idKlaim, LaporanHilang laporanHilang,
                            LaporanTemuan laporanTemuan, String jawabanBukti,
                            StatusKlaim status, String catatanAdmin) {
        this.idKlaim = idKlaim;
        this.laporanHilang = laporanHilang;
        this.laporanTemuan = laporanTemuan;
        this.jawabanBukti = jawabanBukti;
        this.status = status;
        this.catatanAdmin = (catatanAdmin == null || catatanAdmin.trim().isEmpty()) ? "-" : catatanAdmin;
    }

    public void setujui() {
        this.status = StatusKlaim.DISETUJUI;
        this.catatanAdmin = "Bukti kepemilikan sesuai ciri khusus barang.";
    }

    public void tolak(String catatan) {
        this.status = StatusKlaim.DITOLAK;
        if (catatan == null || catatan.trim().isEmpty()) {
            this.catatanAdmin = "Bukti kepemilikan tidak sesuai ciri khusus.";
        } else {
            this.catatanAdmin = catatan.trim();
        }
    }

    public String getIdKlaim() {
        return idKlaim;
    }

    public LaporanHilang getLaporanHilang() {
        return laporanHilang;
    }

    public LaporanTemuan getLaporanTemuan() {
        return laporanTemuan;
    }

    public String getJawabanBukti() {
        return jawabanBukti;
    }

    public StatusKlaim getStatus() {
        return status;
    }

    public String getCatatanAdmin() {
        return catatanAdmin;
    }
}