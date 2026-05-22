package model;

public class truong {
    private int maTruong;
    private String tenTruong;

    public truong() {
    }

    public truong(int maTruong, String tenTruong) {
        this.maTruong = maTruong;
        this.tenTruong = tenTruong;
    }

    public int getMaTruong() {
        return maTruong;
    }

    public void setMaTruong(int maTruong) {
        this.maTruong = maTruong;
    }

    public String getTenTruong() {
        return tenTruong;
    }

    public void setTenTruong(String tenTruong) {
        this.tenTruong = tenTruong;
    }

    public String toString() {
        return "truong{" + "maTruong=" + maTruong + ", tenTruong='" + tenTruong + '\'' + '}';
    }
}