public enum StatusKlaim {
    MENUNGGU("Menunggu Verifikasi"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak");

    private final String label;

    StatusKlaim(String label) {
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