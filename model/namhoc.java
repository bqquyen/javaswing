package model;

public class namhoc {
    private String maNamHoc;

    public namhoc() {
    }

    public namhoc(String maNamHoc) {
        this.maNamHoc = maNamHoc;
    }

    public String getMaNamHoc() {
        return maNamHoc;
    }

    public void setMaNamHoc(String maNamHoc) {
        this.maNamHoc = maNamHoc;
    }

    @Override
    public String toString() {
        return "namhoc{" +
                "maNamHoc='" + maNamHoc + '\'' +
                '}';
    }
}