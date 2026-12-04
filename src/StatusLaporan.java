public enum StatusLaporan {
    TERBUKA("Terbuka"),
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    SELESAI_DIKLAIM("Selesai (Diklaim)"),
    SELESAI_DIVERIFIKASI_ADMIN("Selesai (Diverifikasi Admin)");

    private final String label;

    StatusLaporan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}