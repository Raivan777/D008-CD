import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotifikasiKecocokan {
    private String idNotifikasi;
    private String pesan;
    private LocalDateTime waktuDibuat;
    private boolean sudahDibaca;

    public NotifikasiKecocokan(String idNotifikasi, String pesan) {
        this.idNotifikasi = idNotifikasi;
        this.pesan = pesan;
        this.waktuDibuat = LocalDateTime.now();
        this.sudahDibaca = false;
    }

    public NotifikasiKecocokan(String idNotifikasi, String pesan, LocalDateTime waktuDibuat, boolean sudahDibaca) {
        this.idNotifikasi = idNotifikasi;
        this.pesan = pesan;
        this.waktuDibuat = waktuDibuat;
        this.sudahDibaca = sudahDibaca;
    }

    public void tandaiDibaca() {
        this.sudahDibaca = true;
    }

    public String getIdNotifikasi() {
        return idNotifikasi;
    }

    public String getPesan() {
        return pesan;
    }

    public LocalDateTime getWaktuDibuat() {
        return waktuDibuat;
    }

    public String getWaktuFormatted() {
        return waktuDibuat.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    public boolean isSudahDibaca() {
        return sudahDibaca;
    }
}