package model;

public class hocky {
    private int maHK;
    private String tenHK;

    public hocky() {
    }

    public hocky(int maHK, String tenHK) {
        this.maHK = maHK;
        this.tenHK = tenHK;
    }

    public int getMaHK() {
        return maHK;
    }
    public void setMaHK(int maHK) {
        this.maHK = maHK;
    }

    public String getTenHK() {
        return tenHK;
    }
    public void setTenHK(String tenHK) {
        this.tenHK = tenHK;
    }

    public String toString() {
        return "hocky{" + "maHK=" + maHK + ", tenHK='" + tenHK + '\'' + '}';
    }
}