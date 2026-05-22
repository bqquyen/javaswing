package model;

public class lop {
    private int maLop;
    private String tenLop;
    private int maKhoi;
    private truong truong; // 🔥 mapping object

    public lop() {
    }

    public lop(int maLop, String tenLop, int maKhoi, truong truong) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.maKhoi = maKhoi;
        this.truong = truong;
    }

    public int getMaLop() {
        return maLop;
    }

    public void setMaLop(int maLop) {
        this.maLop = maLop;
    }

    public String getTenLop() {
        return tenLop;
    }

    public void setTenLop(String tenLop) {
        this.tenLop = tenLop;
    }

    public int getMaKhoi() {
        return maKhoi;
    }

    public void setMaKhoi(int maKhoi) {
        this.maKhoi = maKhoi;
    }

    public truong getTruong() {
        return truong;
    }

    public void setTruong(truong truong) {
        this.truong = truong;
    }

    public String toString() {
        return "lop{" + "maLop=" + maLop + ", tenLop='" + tenLop + '\'' + ", maKhoi=" + maKhoi + ", truong=" + truong + '}';
    }
}