package model;
import java.time.LocalDate;

public class giaovien extends nguoi {
    private int gvId;
    private String maGV;
    private String soDienThoai;
    private int maMon;
    private Integer maLop;
    private String maNamHoc;

    public giaovien() {
        super();
    }

    public giaovien(int gvId, String maGV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                    String email, String soDienThoai, int maMon) {
        super(hoTen, ngaySinh, gioiTinh, email);
        this.gvId = gvId;
        this.maGV = maGV;
        this.soDienThoai = soDienThoai;
        this.maMon = maMon;
    }

    public int getGvId() { return gvId; }
    public void setGvId(int gvId) { this.gvId = gvId; }

    public String getMaGV() { return maGV; }
    public void setMaGV(String maGV) { this.maGV = maGV; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public int getMaMon() { return maMon; }
    public void setMaMon(int maMon) { this.maMon = maMon; }

    public Integer getMaLop() { return maLop; }
    public void setMaLop(Integer maLop) { this.maLop = maLop; }

    public String getMaNamHoc() { return maNamHoc; }
    public void setMaNamHoc(String maNamHoc) { this.maNamHoc = maNamHoc; }
}