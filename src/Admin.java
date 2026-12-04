public class Admin {
    private String kataSandi;
    private boolean terautentikasi;

    public Admin(String kataSandi) {
        this.kataSandi = kataSandi;
        this.terautentikasi = false;
    }

    public boolean login(String sandi) {
        if (sandi != null && this.kataSandi.equals(sandi)) {
            this.terautentikasi = true;
            return true;
        }
        return false;
    }

    public void logout() {
        this.terautentikasi = false;
    }

    public boolean isTerautentikasi() {
        return terautentikasi;
    }
}