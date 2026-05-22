package model;

public class diem {
    private int id;
    private String maHS;
    private int maMon;
    private int maHK;
    private String loai; // TX, GK, CK
    private double diem;

    public diem() {
    }

    public diem(int id, String maHS, int maMon, int maHK, String loai, double diem) {
        this.id = id;
        this.maHS = maHS;
        this.maMon = maMon;
        this.maHK = maHK;
        this.loai = loai;
        this.diem = diem;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMaHS() { return maHS; }
    public void setMaHS(String maHS) { this.maHS = maHS; }

    public int getMaMon() { return maMon; }
    public void setMaMon(int maMon) { this.maMon = maMon; }

    public int getMaHK() { return maHK; }
    public void setMaHK(int maHK) { this.maHK = maHK; }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public double getDiem() { return diem; }
    public void setDiem(double diem) { this.diem = diem; }
}