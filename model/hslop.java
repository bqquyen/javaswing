package model;

public class hslop {
    private String maHS;
    private int maLop;
    private String maNamHoc;

    public hslop() {
    }

    public hslop(String maHS, int maLop, String maNamHoc) {
        this.maHS = maHS;
        this.maLop = maLop;
        this.maNamHoc = maNamHoc;
    }

    public String getMaHS() { return maHS; }
    public void setMaHS(String maHS) { this.maHS = maHS; }

    public int getMaLop() { return maLop; }
    public void setMaLop(int maLop) { this.maLop = maLop; }

    public String getMaNamHoc() { return maNamHoc; }
    public void setMaNamHoc(String maNamHoc) { this.maNamHoc = maNamHoc; }
}