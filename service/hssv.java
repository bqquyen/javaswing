package service;
import dao.hsdao;
import dao.tkdao;
import model.hocsinh;
import java.util.ArrayList;

public class hssv {
    private static final String DEFAULT_HS_PASSWORD = "hs123";
    private final hsdao hsDao = new hsdao();
    private final tkdao tkDao = new tkdao();

    public static class HSResult {
        public final boolean success;
        public final String message;
        public final hocsinh hs;

        public HSResult(boolean success, String message) {
            this(success, message, null);
        }

        public HSResult(boolean success, String message, hocsinh hs) {
            this.success = success;
            this.message = message;
            this.hs = hs;
        }
    }

    private String validateHSData(String maHS, String hoTen) {
        if (maHS.isEmpty() || !maHS.matches("^VS\\d{6}$")) {
            return "Mã HS phải đúng định dạng VS + 6 chữ số (vd: VS052011).";
        }
        if (hoTen.isEmpty() || !hoTen.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Họ tên không hợp lệ hoặc đang để trống.";
        }
        return null;
    }

    public HSResult addHS(String maHS, String hoTen, java.time.LocalDate ngaySinh, String gioiTinh,
                          int maLop, String maNamHoc) {
        String validationError = validateHSData(maHS, hoTen);
        if (validationError != null) {
            return new HSResult(false, validationError);
        }
        if (hsDao.isMaHSExists(maHS)) {
            return new HSResult(false, "Mã học sinh đã tồn tại.");
        }
        if (!hsDao.addHS(maHS, hoTen, ngaySinh, gioiTinh)) {
            return new HSResult(false, "Không thể thêm học sinh vào DB.");
        }
        hocsinh hs = hsDao.getHSByMa(maHS);
        if (hs == null || hs.getEmail() == null) {
            hsDao.deleteHS(maHS);
            return new HSResult(false, "Thêm học sinh nhưng không lấy được email tự sinh.");
        }
        if (!tkDao.addTaiKhoan(hs.getEmail(), DEFAULT_HS_PASSWORD, "HocSinh", null, maHS)) {
            hsDao.deleteHS(maHS);
            return new HSResult(false, "Không tạo được tài khoản đăng nhập cho học sinh.");
        }
        if (!hsDao.addHSToLop(maHS, maLop, maNamHoc)) {
            tkDao.deleteByMaHS(maHS);
            hsDao.deleteHS(maHS);
            return new HSResult(false, "Thêm học sinh nhưng không gán được vào lớp.");
        }
        return new HSResult(true, "Thêm thành công! Email: " + hs.getEmail(), hs);
    }

    public ArrayList<hocsinh> getHSByLop(int maLop, String maNamHoc) {
        return hsDao.getHSByLop(maLop, maNamHoc);
    }

    public boolean removeHSFromLop(String maHS, int maLop, String maNamHoc) {
        return hsDao.removeHSFromLop(maHS, maLop, maNamHoc);
    }

    public HSResult updateHS(String maHS, String hoTen, java.time.LocalDate ngaySinh, String gioiTinh) {
        String validationError = validateHSData(maHS, hoTen);
        if (validationError != null) {
            return new HSResult(false, validationError);
        }
        if (hsDao.updateHS(maHS, hoTen, ngaySinh, gioiTinh)) {
            return new HSResult(true, "Cập nhật thành công!", hsDao.getHSByMa(maHS));
        }
        return new HSResult(false, "Không thể cập nhật học sinh.");
    }

    public ArrayList<hocsinh> getAllHS() {
        return hsDao.getAllHS();
    }

    public hocsinh getHSByMa(String maHS) {
        return hsDao.getHSByMa(maHS);
    }

    public boolean deleteHS(String maHS) {
        hocsinh hs = hsDao.getHSByMa(maHS);
        if (hs != null && hs.getEmail() != null) {
            tkDao.deleteTaiKhoan(hs.getEmail());
        } else {
            tkDao.deleteByMaHS(maHS);
        }
        return hsDao.deleteHS(maHS);
    }

    public boolean checkMaHSExists(String maHS) {
        return hsDao.isMaHSExists(maHS);
    }

    public String getHoTenError(String hoTen) {
        if (hoTen.isEmpty() || !hoTen.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Họ tên chỉ chứa chữ và tối đa 50 ký tự";
        }
        return null;
    }

    public String getMaHSError(String maHS) {
        if (maHS.isEmpty() || !maHS.matches("^VS\\d{6}$")) {
            return "Mã HS: VS + 6 chữ số (vd: VS052011)";
        }
        return null;
    }
}
