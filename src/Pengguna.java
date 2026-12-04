public class Pengguna {
    private String nama;
    private String kontak;

    public Pengguna(String nama, String kontak) {
        if (nama == null || nama.trim().isEmpty()) {
            this.nama = "Anonim";
        } else {
            this.nama = nama.trim();
        }

        if (kontak == null || kontak.trim().isEmpty()) {
            this.kontak = "-";
        } else {
            this.kontak = kontak.trim();
        }
    }

    public boolean isAnonim() {
        return "Anonim".equalsIgnoreCase(this.nama);
    }

    public String getNama() {
        return nama;
    }

    public String getKontak() {
        return kontak;
    }
}