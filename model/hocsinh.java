package model;
import java.time.LocalDate;

public class hocsinh extends nguoi {
    private String maHS;

    public hocsinh() {
        super();
    }

    public hocsinh(String maHS, String hoTen, LocalDate ngaySinh, String gioiTinh, String email) {
        super(hoTen, ngaySinh, gioiTinh, email);
        this.maHS = maHS;
    }

    public String getMaHS() { return maHS; }
    public void setMaHS(String maHS) { this.maHS = maHS; }
}