package model;

public class phancong {
    private int id;
    private int maGV;
    private int maLop;
    private Integer maMon; 
    private String maNamHoc;
    private String vaiTro;

    public phancong() {
    }

    public phancong(int id, int maGV, int maLop, Integer maMon, String maNamHoc, String vaiTro) {
        this.id = id;
        this.maGV = maGV;
        this.maLop = maLop;
        this.maMon = maMon;
        this.maNamHoc = maNamHoc;
        this.vaiTro = vaiTro;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMaGV() { return maGV; }
    public void setMaGV(int maGV) { this.maGV = maGV; }

    public int getMaLop() { return maLop; }
    public void setMaLop(int maLop) { this.maLop = maLop; }

    public Integer getMaMon() { return maMon; }
    public void setMaMon(Integer maMon) { this.maMon = maMon; }

    public String getMaNamHoc() { return maNamHoc; }
    public void setMaNamHoc(String maNamHoc) { this.maNamHoc = maNamHoc; }

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }
}