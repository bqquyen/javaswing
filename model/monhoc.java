package model;

public class monhoc {
    private int maMon;
    private String tenMon;
    private int soTietNam;
    private int soDiemTX;

    public monhoc() {
    }

    public monhoc(int maMon, String tenMon, int soTietNam, int soDiemTX) {
        this.maMon = maMon;
        this.tenMon = tenMon;
        this.soTietNam = soTietNam;
        setSoDiemTX(soDiemTX); 
    }

    public int getMaMon() {
        return maMon;
    }
    public void setMaMon(int maMon) {
        this.maMon = maMon;
    }

    public String getTenMon() {
        return tenMon;
    }
    public void setTenMon(String tenMon) {
        this.tenMon = tenMon;
    }

    public int getSoTietNam() {
        return soTietNam;
    }
    public void setSoTietNam(int soTietNam) {
        this.soTietNam = soTietNam;
    }

    public int getSoDiemTX() {
        return soDiemTX;
    }

    public void setSoDiemTX(int soDiemTX) {
        if (soDiemTX < 2 || soDiemTX > 4) {
            throw new IllegalArgumentException("soDiemTX chi duoc 2-4");
        }
        this.soDiemTX = soDiemTX;
    }
}