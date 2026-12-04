import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LostFoundService {
    public static final int AMBANG_BATAS = 65;

    private static final String FILE_HILANG = "laporan_hilang.txt";
    private static final String FILE_TEMUAN = "laporan_temuan.txt";
    private static final String FILE_KLAIM = "klaim.txt";
    private static final String FILE_NOTIFIKASI = "notifikasi.txt";

    private List<LaporanHilang> daftarHilang = new ArrayList<>();
    private List<LaporanTemuan> daftarTemuan = new ArrayList<>();
    private List<NotifikasiKecocokan> daftarNotifikasi = new ArrayList<>();
    private List<KlaimKepemilikan> daftarKlaim = new ArrayList<>();

    private Admin admin;
    private PenyimpananData penyimpanan;

    public LostFoundService() {
        this.admin = new Admin("d008");
        this.penyimpanan = new PenyimpananData("data_lostfound");
        muatSemuaData();
    }

    private void muatSemuaData() {
        boolean pertamaKali = !penyimpanan.berkasAda(FILE_HILANG) && !penyimpanan.berkasAda(FILE_TEMUAN);

        // 1. Muat laporan_hilang.txt
        // idLaporan | namaBarang | kategori | warna | lokasiKejadian | tanggalKejadian | status | nama | kontak | kronologi
        for (String baris : penyimpanan.muat(FILE_HILANG)) {
            if (baris.trim().isEmpty()) continue;
            String[] p = baris.split("\\s*\\|\\s*", -1);
            if (p.length >= 10) {
                Pengguna pelapor = new Pengguna(p[7], p[8]);
                LaporanHilang h = new LaporanHilang(
                        p[0], p[1], p[2], p[3], p[4],
                        LocalDate.parse(p[5]), pelapor, p[9]
                );
                h.setStatus(StatusLaporan.valueOf(p[6]));
                daftarHilang.add(h);
            }
        }

        // 2. Muat laporan_temuan.txt
        // idLaporan | namaBarang | kategori | warna | lokasiKejadian | tanggalKejadian | status | nama | kontak | lokasiPenyimpanan | ciriKhusus
        for (String baris : penyimpanan.muat(FILE_TEMUAN)) {
            if (baris.trim().isEmpty()) continue;
            String[] p = baris.split("\\s*\\|\\s*", -1);
            if (p.length >= 11) {
                Pengguna penemu = new Pengguna(p[7], p[8]);
                LaporanTemuan t = new LaporanTemuan(
                        p[0], p[1], p[2], p[3], p[4],
                        LocalDate.parse(p[5]), penemu, p[9], p[10]
                );
                t.setStatus(StatusLaporan.valueOf(p[6]));
                daftarTemuan.add(t);
            }
        }

        // 3. Muat klaim.txt
        // idKlaim | idLaporanHilang | idLaporanTemuan | jawabanBukti | status | catatanAdmin
        for (String baris : penyimpanan.muat(FILE_KLAIM)) {
            if (baris.trim().isEmpty()) continue;
            String[] p = baris.split("\\s*\\|\\s*", -1);
            if (p.length >= 6) {
                LaporanHilang h = cariHilangById(p[1]);
                LaporanTemuan t = cariTemuanById(p[2]);
                if (h != null && t != null) {
                    KlaimKepemilikan k = new KlaimKepemilikan(
                            p[0], h, t, p[3], StatusKlaim.valueOf(p[4]), p[5]
                    );
                    daftarKlaim.add(k);
                }
            }
        }

        // 4. Muat notifikasi.txt
        // idNotifikasi | pesan | waktuDibuat | sudahDibaca
        for (String baris : penyimpanan.muat(FILE_NOTIFIKASI)) {
            if (baris.trim().isEmpty()) continue;
            String[] p = baris.split("\\s*\\|\\s*", -1);
            if (p.length >= 4) {
                NotifikasiKecocokan n = new NotifikasiKecocokan(
                        p[0], p[1], LocalDateTime.parse(p[2]), Boolean.parseBoolean(p[3])
                );
                daftarNotifikasi.add(n);
            }
        }

        // Data awal contoh jika aplikasi pertama kali dijalankan
        if (pertamaKali) {
            isiDataAwalDanSimpan();
        }
    }

    private void isiDataAwalDanSimpan() {
        try {
            LocalDate hariIni = LocalDate.now();
            catatLaporanHilang("Dompet Kulit", "Aksesoris", "Hitam", "Gedung Informatika",
                    hariIni.minusDays(1), "Raivan", "081234567890",
                    "Dompet tertinggal di meja laboratorium pemrograman setelah praktikum.");
            catatLaporanTemuan("Dompet Kulit", "Aksesoris", "Hitam", "Gedung Informatika",
                    hariIni, "Petugas Keamanan", "082111222333",
                    "Pos Satpam Kampus 2 (Loker B2)",
                    "Berisi KTM atas nama Rafi Nurraivan, kartu ATM BNI, dan foto polaroid kecil");

            catatLaporanHilang("Jam Tangan Rolex", "Aksesoris", "Emas", "Danau Rusun",
                    hariIni.minusDays(2), "", "",
                    "Terjatuh di sekitar bangku taman dekat Danau Rusun sore hari.");
            catatLaporanTemuan("Rolex", "Aksesoris", "Emas", "Danau Rusun",
                    hariIni, "Rama", "085700001111",
                    "Meja Informasi Fakultas Teknik",
                    "Ukuran rantai sekitar 10-12 cm, pengait bagian dalam agak longgar");
        } catch (ValidasiInputException ignored) {
        }
    }

    private void simpanSemuaLaporan() {
        List<String> barisHilang = new ArrayList<>();
        for (LaporanHilang h : daftarHilang) {
            barisHilang.add(String.join(" | ",
                    bersihkan(h.getIdLaporan()),
                    bersihkan(h.getNamaBarang()),
                    bersihkan(h.getKategori()),
                    bersihkan(h.getWarna()),
                    bersihkan(h.getLokasiKejadian()),
                    h.getTanggalKejadian().toString(),
                    h.getStatus().name(),
                    bersihkan(h.getPelapor().getNama()),
                    bersihkan(h.getPelapor().getKontak()),
                    bersihkan(h.getKronologi())
            ));
        }
        penyimpanan.simpan(FILE_HILANG, barisHilang);

        List<String> barisTemuan = new ArrayList<>();
        for (LaporanTemuan t : daftarTemuan) {
            barisTemuan.add(t.toBarisBerkas());
        }
        penyimpanan.simpan(FILE_TEMUAN, barisTemuan);
    }

    private void simpanSemuaKlaim() {
        List<String> barisKlaim = new ArrayList<>();
        for (KlaimKepemilikan k : daftarKlaim) {
            barisKlaim.add(String.join(" | ",
                    bersihkan(k.getIdKlaim()),
                    bersihkan(k.getLaporanHilang().getIdLaporan()),
                    bersihkan(k.getLaporanTemuan().getIdLaporan()),
                    bersihkan(k.getJawabanBukti()),
                    k.getStatus().name(),
                    bersihkan(k.getCatatanAdmin())
            ));
        }
        penyimpanan.simpan(FILE_KLAIM, barisKlaim);
    }

    private void simpanSemuaNotifikasi() {
        List<String> barisNotif = new ArrayList<>();
        for (NotifikasiKecocokan n : daftarNotifikasi) {
            barisNotif.add(String.join(" | ",
                    bersihkan(n.getIdNotifikasi()),
                    bersihkan(n.getPesan()),
                    n.getWaktuDibuat().toString(),
                    String.valueOf(n.isSudahDibaca())
            ));
        }
        penyimpanan.simpan(FILE_NOTIFIKASI, barisNotif);
    }

    private String bersihkan(String teks) {
        return teks == null ? "" : teks.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }

    private void validasiInputUmum(String namaBarang, String kategori, String warna,
                                   String lokasi, LocalDate tanggal, String atributKhusus,
                                   String labelAtributKhusus) throws ValidasiInputException {
        if (namaBarang == null || namaBarang.trim().isEmpty()
                || kategori == null || kategori.trim().isEmpty()
                || warna == null || warna.trim().isEmpty()
                || lokasi == null || lokasi.trim().isEmpty()
                || atributKhusus == null || atributKhusus.trim().isEmpty()) {
            throw new ValidasiInputException("Semua kolom wajib diisi (termasuk " + labelAtributKhusus + ").");
        }
        if (tanggal == null) {
            throw new ValidasiInputException("Tanggal kejadian wajib dipilih.");
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new ValidasiInputException("Tanggal kejadian tidak boleh melebihi tanggal hari ini.");
        }
    }

    private String generateIdBerikutnya(String prefix, List<? extends Laporan> daftar) {
        int max = 0;
        for (Laporan l : daftar) {
            String id = l.getIdLaporan();
            if (id.startsWith(prefix + "-")) {
                try {
                    int num = Integer.parseInt(id.substring(prefix.length() + 1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s-%02d", prefix, max + 1);
    }

    // KF-01 & KF-03: Catat Laporan Barang Hilang
    public LaporanHilang catatLaporanHilang(String namaBarang, String kategori, String warna,
                                           String lokasi, LocalDate tanggal,
                                           String namaPelapor, String kontakPelapor,
                                           String kronologi) throws ValidasiInputException {
        validasiInputUmum(namaBarang, kategori, warna, lokasi, tanggal, kronologi, "Kronologi Kehilangan");

        String id = generateIdBerikutnya("H", daftarHilang);
        Pengguna pelapor = new Pengguna(namaPelapor, kontakPelapor);
        LaporanHilang laporan = new LaporanHilang(id, namaBarang, kategori, warna, lokasi, tanggal, pelapor, kronologi);

        daftarHilang.add(laporan);
        simpanSemuaLaporan();

        // Jalankan Smart Matching & buat NotifikasiKecocokan jika skor >= 65%
        for (LaporanTemuan t : daftarTemuan) {
            if (t.getStatus() == StatusLaporan.TERBUKA) {
                HasilMatching hm = hitungKecocokan(laporan, t);
                if (hm.isKandidat()) {
                    buatNotifikasi(hm);
                }
            }
        }
        return laporan;
    }

    // KF-02 & KF-03: Catat Laporan Barang Temuan
    public LaporanTemuan catatLaporanTemuan(String namaBarang, String kategori, String warna,
                                           String lokasi, LocalDate tanggal,
                                           String namaPenemu, String kontakPenemu,
                                           String lokasiPenyimpanan, String ciriKhusus) throws ValidasiInputException {
        if (lokasiPenyimpanan == null || lokasiPenyimpanan.trim().isEmpty()) {
            throw new ValidasiInputException("Lokasi penyimpanan sementara barang wajib diisi.");
        }
        validasiInputUmum(namaBarang, kategori, warna, lokasi, tanggal, ciriKhusus, "Ciri Khusus Tersembunyi");

        String id = generateIdBerikutnya("T", daftarTemuan);
        Pengguna penemu = new Pengguna(namaPenemu, kontakPenemu);
        LaporanTemuan laporan = new LaporanTemuan(id, namaBarang, kategori, warna, lokasi, tanggal,
                penemu, lokasiPenyimpanan, ciriKhusus);

        daftarTemuan.add(laporan);
        simpanSemuaLaporan();

        for (LaporanHilang h : daftarHilang) {
            if (h.getStatus() == StatusLaporan.TERBUKA) {
                HasilMatching hm = hitungKecocokan(h, laporan);
                if (hm.isKandidat()) {
                    buatNotifikasi(hm);
                }
            }
        }
        return laporan;
    }

    private void buatNotifikasi(HasilMatching hm) {
        String idNotif = String.format("N-%02d", daftarNotifikasi.size() + 1);
        String pesan = String.format("Kandidat cocok (%d%%): %s (%s) <-> %s (%s)",
                hm.getSkorTotal(),
                hm.getLaporanHilang().getIdLaporan(),
                hm.getLaporanHilang().getNamaBarang(),
                hm.getLaporanTemuan().getIdLaporan(),
                hm.getLaporanTemuan().getNamaBarang());
        daftarNotifikasi.add(new NotifikasiKecocokan(idNotif, pesan));
        simpanSemuaNotifikasi();
    }

    // AB-03 & Tabel 3.7: Perhitungan 5 Parameter Smart Matching
    public HasilMatching hitungKecocokan(LaporanHilang h, LaporanTemuan t) {
        if (h == null || t == null
                || h.getStatus() != StatusLaporan.TERBUKA
                || t.getStatus() != StatusLaporan.TERBUKA) {
            return new HasilMatching(h, t, 0, 0, 0, 0, 0);
        }

        // Kategori berbeda -> 0%
        if (!h.getKategori().equalsIgnoreCase(t.getKategori())) {
            return new HasilMatching(h, t, 0, 0, 0, 0, 0);
        }

        // Kronologi tidak valid (tanggalTemuan < tanggalHilang) -> 0%
        if (t.getTanggalKejadian().isBefore(h.getTanggalKejadian())) {
            return new HasilMatching(h, t, 0, 0, 0, 0, 0);
        }

        // 1. Kategori (20%)
        int skorKategori = 20;

        // 2. Nama Barang (35%): kombinasi kemiripan karakter & irisan kata kunci
        double rasioNama = hitungKemiripanTeksDanKata(h.getNamaBarang(), t.getNamaBarang());
        int skorNama = (int) Math.round(rasioNama * 35);

        // 3. Warna (20%): sama persis = 20, kemiripan >= 70% = 12, lainnya = 0
        int skorWarna;
        if (h.getWarna().equalsIgnoreCase(t.getWarna())) {
            skorWarna = 20;
        } else {
            double rasioWarna = hitungKemiripanLevenshtein(h.getWarna(), t.getWarna());
            skorWarna = (rasioWarna >= 0.70) ? 12 : 0;
        }

        // 4. Lokasi Kejadian (15%)
        double rasioLokasi = hitungKemiripanTeksDanKata(h.getLokasiKejadian(), t.getLokasiKejadian());
        int skorLokasi = (int) Math.round(rasioLokasi * 15);

        // 5. Kedekatan Waktu Kejadian (10%)
        long selisihHari = ChronoUnit.DAYS.between(h.getTanggalKejadian(), t.getTanggalKejadian());
        int skorWaktu;
        if (selisihHari == 0) {
            skorWaktu = 10;
        } else if (selisihHari <= 2) {
            skorWaktu = 8;
        } else if (selisihHari <= 5) {
            skorWaktu = 5;
        } else if (selisihHari <= 14) {
            skorWaktu = 2;
        } else {
            skorWaktu = 0;
        }

        return new HasilMatching(h, t, skorKategori, skorNama, skorWarna, skorLokasi, skorWaktu);
    }

    private double hitungKemiripanTeksDanKata(String teks1, String teks2) {
        double simKarakter = hitungKemiripanLevenshtein(teks1, teks2);
        double simKata = hitungIrisanKataKunci(teks1, teks2);
        return Math.max(simKarakter, simKata);
    }

    private double hitungIrisanKataKunci(String teks1, String teks2) {
        String s1 = teks1.trim().toLowerCase();
        String s2 = teks2.trim().toLowerCase();
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;
        if (s1.equals(s2)) return 1.0;

        Set<String> set1 = new HashSet<>(Arrays.asList(s1.split("\\s+")));
        Set<String> set2 = new HashSet<>(Arrays.asList(s2.split("\\s+")));

        Set<String> irisan = new HashSet<>(set1);
        irisan.retainAll(set2);
        if (irisan.isEmpty()) return 0.0;

        int minSize = Math.min(set1.size(), set2.size());
        double rasioSubset = (double) irisan.size() / minSize;
        return Math.min(1.0, 0.85 * rasioSubset + 0.15 * ((double) irisan.size() / Math.max(set1.size(), set2.size())));
    }

    private double hitungKemiripanLevenshtein(String teks1, String teks2) {
        String s1 = teks1.trim().toLowerCase();
        String s2 = teks2.trim().toLowerCase();
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;
        if (s1.equals(s2)) return 1.0;

        int n = s1.length();
        int m = s2.length();
        int[][] dp = new int[n + 1][m + 1];

        for (int i = 0; i <= n; i++) dp[i][0] = i;
        for (int j = 0; j <= m; j++) dp[0][j] = j;

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return 1.0 - ((double) dp[n][m] / Math.max(n, m));
    }

    // KF-04: Daftar kandidat skor >= 65% terurut dari skor tertinggi
    public List<HasilMatching> cariKandidat() {
        List<HasilMatching> kandidat = new ArrayList<>();
        for (LaporanHilang h : daftarHilang) {
            if (h.getStatus() != StatusLaporan.TERBUKA) continue;
            for (LaporanTemuan t : daftarTemuan) {
                if (t.getStatus() != StatusLaporan.TERBUKA) continue;
                HasilMatching hm = hitungKecocokan(h, t);
                if (hm.isKandidat()) {
                    kandidat.add(hm);
                }
            }
        }
        kandidat.sort(Comparator.comparingInt(HasilMatching::getSkorTotal).reversed());
        return kandidat;
    }

    // KF-06 & AB-05: Ajukan Klaim Kepemilikan
    public KlaimKepemilikan ajukanKlaim(String idHilang, String idTemuan, String jawabanBukti)
            throws ValidasiInputException {
        if (jawabanBukti == null || jawabanBukti.trim().isEmpty()) {
            throw new ValidasiInputException("Jawaban bukti ciri khusus barang wajib diisi.");
        }

        LaporanHilang h = cariHilangById(idHilang);
        LaporanTemuan t = cariTemuanById(idTemuan);
        if (h == null || t == null) {
            throw new ValidasiInputException("ID Laporan Hilang atau ID Laporan Temuan tidak ditemukan.");
        }

        if (h.getStatus() != StatusLaporan.TERBUKA || t.getStatus() != StatusLaporan.TERBUKA) {
            throw new ValidasiInputException("Klaim ditolak: Salah satu atau kedua laporan sudah berstatus Menunggu Verifikasi atau Selesai.");
        }

        HasilMatching hm = hitungKecocokan(h, t);
        if (!hm.isKandidat()) {
            throw new ValidasiInputException("Klaim ditolak: Pasangan laporan tidak memenuhi ambang batas skor minimal 65%.");
        }

        String idKlaim = String.format("K-%02d", daftarKlaim.size() + 1);
        KlaimKepemilikan klaim = new KlaimKepemilikan(idKlaim, h, t, jawabanBukti);
        daftarKlaim.add(klaim);

        h.setStatus(StatusLaporan.MENUNGGU_VERIFIKASI);
        t.setStatus(StatusLaporan.MENUNGGU_VERIFIKASI);

        simpanSemuaKlaim();
        simpanSemuaLaporan();
        return klaim;
    }

    // KF-08 & AB-05(1): Admin Setujui Klaim
    public String setujuiKlaim(String idKlaim) throws AksesDitolakException, ValidasiInputException {
        pastikanAdminTerautentikasi();
        KlaimKepemilikan klaim = cariKlaimById(idKlaim);
        if (klaim == null) {
            throw new ValidasiInputException("Data klaim tidak ditemukan.");
        }
        if (klaim.getStatus() != StatusKlaim.MENUNGGU) {
            throw new ValidasiInputException("Klaim ini sudah diproses sebelumnya.");
        }

        klaim.setujui();
        LaporanHilang h = klaim.getLaporanHilang();
        LaporanTemuan t = klaim.getLaporanTemuan();

        h.setStatus(StatusLaporan.SELESAI_DIKLAIM);
        t.setStatus(StatusLaporan.SELESAI_DIKLAIM);

        simpanSemuaKlaim();
        simpanSemuaLaporan();

        Pengguna penemu = t.getPelapor();
        String infoKontak = penemu.isAnonim()
                ? "Penemu bersifat Anonim — silakan ambil barang melalui petugas/Admin."
                : "Kontak Penemu: " + penemu.getNama() + " (" + penemu.getKontak() + ")";

        return "Klaim " + klaim.getIdKlaim() + " DISETUJUI!\n"
                + "Status laporan " + h.getIdLaporan() + " & " + t.getIdLaporan() + " menjadi: Selesai (Diklaim).\n"
                + "Lokasi Pengambilan: " + t.getLokasiPenyimpanan() + "\n"
                + infoKontak;
    }

    // KF-08 & AB-05(2): Admin Tolak Klaim
    public void tolakKlaim(String idKlaim, String catatan) throws AksesDitolakException, ValidasiInputException {
        pastikanAdminTerautentikasi();
        KlaimKepemilikan klaim = cariKlaimById(idKlaim);
        if (klaim == null) {
            throw new ValidasiInputException("Data klaim tidak ditemukan.");
        }
        if (klaim.getStatus() != StatusKlaim.MENUNGGU) {
            throw new ValidasiInputException("Klaim ini sudah diproses sebelumnya.");
        }

        klaim.tolak(catatan);
        klaim.getLaporanHilang().setStatus(StatusLaporan.TERBUKA);
        klaim.getLaporanTemuan().setStatus(StatusLaporan.TERBUKA);

        simpanSemuaKlaim();
        simpanSemuaLaporan();
    }

    // KF-09 & AB-06: Pengelolaan Status Manual oleh Admin
    public void ubahStatusManualAdmin(String idLaporan, StatusLaporan statusBaru)
            throws AksesDitolakException, ValidasiInputException {
        pastikanAdminTerautentikasi();
        Laporan target = cariHilangById(idLaporan);
        if (target == null) {
            target = cariTemuanById(idLaporan);
        }
        if (target == null) {
            throw new ValidasiInputException("ID laporan tidak ditemukan.");
        }
        target.setStatus(statusBaru);
        simpanSemuaLaporan();
    }

    // KF-10 & Tabel 2.4: Cari & Filter Riwayat Laporan Selesai
    public List<Laporan> cariRiwayat(String kataKunci, String jenis) {
        String kw = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        String filterJenis = (jenis == null) ? "Semua" : jenis;

        List<Laporan> hasil = new ArrayList<>();
        if ("Semua".equalsIgnoreCase(filterJenis) || "Laporan Hilang".equalsIgnoreCase(filterJenis)) {
            for (LaporanHilang h : daftarHilang) {
                if (h.isSelesai() && cocokKataKunci(h, kw)) {
                    hasil.add(h);
                }
            }
        }
        if ("Semua".equalsIgnoreCase(filterJenis) || "Laporan Temuan".equalsIgnoreCase(filterJenis)) {
            for (LaporanTemuan t : daftarTemuan) {
                if (t.isSelesai() && cocokKataKunci(t, kw)) {
                    hasil.add(t);
                }
            }
        }
        return hasil;
    }

    private boolean cocokKataKunci(Laporan l, String kw) {
        if (kw.isEmpty()) return true;
        return l.getNamaBarang().toLowerCase().contains(kw)
                || l.getIdLaporan().toLowerCase().contains(kw)
                || l.getLokasiKejadian().toLowerCase().contains(kw);
    }

    // KF-07: Autentikasi Admin
    public void loginAdmin(String sandi) throws AksesDitolakException {
        if (!admin.login(sandi)) {
            throw new AksesDitolakException("Kata sandi Admin salah! Akses ditolak.");
        }
    }

    public void logoutAdmin() {
        admin.logout();
    }

    public Admin getAdmin() {
        return admin;
    }

    private void pastikanAdminTerautentikasi() throws AksesDitolakException {
        if (!admin.isTerautentikasi()) {
            throw new AksesDitolakException("Akses ditolak: Silakan login sebagai Admin terlebih dahulu.");
        }
    }

    public void tandaiSemuaNotifikasiDibaca() {
        for (NotifikasiKecocokan n : daftarNotifikasi) {
            n.tandaiDibaca();
        }
        simpanSemuaNotifikasi();
    }

    public int getJumlahNotifikasiBelumDibaca() {
        int count = 0;
        for (NotifikasiKecocokan n : daftarNotifikasi) {
            if (!n.isSudahDibaca()) count++;
        }
        return count;
    }

    public List<LaporanHilang> getDaftarHilang() {
        return daftarHilang;
    }

    public List<LaporanTemuan> getDaftarTemuan() {
        return daftarTemuan;
    }

    public List<KlaimKepemilikan> getDaftarKlaim() {
        return daftarKlaim;
    }

    public List<NotifikasiKecocokan> getDaftarNotifikasi() {
        return daftarNotifikasi;
    }

    public LaporanHilang cariHilangById(String id) {
        if (id == null) return null;
        for (LaporanHilang h : daftarHilang) {
            if (h.getIdLaporan().equalsIgnoreCase(id.trim())) return h;
        }
        return null;
    }

    public LaporanTemuan cariTemuanById(String id) {
        if (id == null) return null;
        for (LaporanTemuan t : daftarTemuan) {
            if (t.getIdLaporan().equalsIgnoreCase(id.trim())) return t;
        }
        return null;
    }

    public KlaimKepemilikan cariKlaimById(String id) {
        if (id == null) return null;
        for (KlaimKepemilikan k : daftarKlaim) {
            if (k.getIdKlaim().equalsIgnoreCase(id.trim())) return k;
        }
        return null;
    }
}