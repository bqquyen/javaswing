package model;

public class khoi {
    private int maKhoi;
    private String tenKhoi;

    public khoi() {
    }

    public khoi(int maKhoi, String tenKhoi) {
        this.maKhoi = maKhoi;
        this.tenKhoi = tenKhoi;
    }

    public int getMaKhoi() {
        return maKhoi;
    }
    public void setMaKhoi(int maKhoi) {
        this.maKhoi = maKhoi;
    }

    public String getTenKhoi() {
        return tenKhoi;
    }
    public void setTenKhoi(String tenKhoi) {
        this.tenKhoi = tenKhoi;
    }

    public String toString() {
        return "khoi{" + "maKhoi=" + maKhoi + ", tenKhoi='" + tenKhoi + '\'' + '}';
    }
}