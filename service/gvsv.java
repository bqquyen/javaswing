package service;
import dao.gvdao;
import dao.phancongdao;
import dao.tkdao;
import model.giaovien;
import java.util.ArrayList;

public class gvsv {
    private static final String DEFAULT_GV_PASSWORD = "gv123";
    private final gvdao gvDao = new gvdao();
    private final phancongdao pcDao = new phancongdao();
    private final tkdao tkDao = new tkdao();

    public static class GVResult {
        public final boolean success;
        public final String message;
        public final Integer newGvId;
        public final giaovien gv;

        public GVResult(boolean success, String message) {
            this(success, message, null, null);
        }

        public GVResult(boolean success, String message, Integer newGvId, giaovien gv) {
            this.success = success;
            this.message = message;
            this.newGvId = newGvId;
            this.gv = gv;
        }
    }

    private String validateGVData(String hoTen, String soDT) {
        if (hoTen.isEmpty() || !hoTen.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Họ tên không hợp lệ hoặc đang để trống.";
        }
        if (!soDT.isEmpty() && !soDT.matches("\\d{10}")) {
            return "SĐT phải đúng 10 chữ số hoặc để trống.";
        }
        return null;
    }

    public GVResult addGV(String hoTen, java.time.LocalDate ngaySinh, String gioiTinh, String soDT, int maMon, String maLop, String maNamHoc) {
        String validationError = validateGVData(hoTen, soDT);
        if (validationError != null) {
            return new GVResult(false, validationError);
        }
        if (maLop != null && pcDao.checkChuNhiem(maLop, maNamHoc)) {
            return new GVResult(false, "Lớp này đã có GVCN trong năm học này");
        }
        Integer gvId = gvDao.addGV(hoTen, ngaySinh, gioiTinh, soDT, maMon);
        if (gvId == null || gvId <= 0) {
            return new GVResult(false, "Không thể thêm giáo viên vào DB.");
        }
        giaovien gv = gvDao.getGVById(gvId);
        if (gv == null || gv.getEmail() == null) {
            return new GVResult(false, "Thêm giáo viên nhưng không lấy được email tự sinh.", gvId, null);
        }
        if (!tkDao.addTaiKhoan(gv.getEmail(), DEFAULT_GV_PASSWORD, "GiaoVien", gvId, null)) {
            gvDao.deleteGV(gvId);
            return new GVResult(false, "Không tạo được tài khoản đăng nhập cho giáo viên.");
        }
        if (maLop != null) {
            try {
                int lopId = Integer.parseInt(maLop);
                if (!pcDao.addPhanCong(gvId, lopId, null, maNamHoc, "ChuNhiem")) {
                    return new GVResult(false, "Thêm giáo viên thành công nhưng gán lớp chủ nhiệm thất bại.", gvId, gvDao.getGVById(gvId));
                }
            } catch (NumberFormatException e) {
                return new GVResult(false, "Mã lớp không hợp lệ.", gvId, gvDao.getGVById(gvId));
            }
        }
        return new GVResult(true, "Thêm thành công! Mã GV: " + gv.getMaGV() + ", Email: " + gv.getEmail(), gvId, gvDao.getGVById(gvId));
    }

    public GVResult updateGV(int gvId, String hoTen, java.time.LocalDate ngaySinh, String gioiTinh, String soDT, int maMon, String maLop, String maNamHoc) {
        String validationError = validateGVData(hoTen, soDT);
        if (validationError != null) {
            return new GVResult(false, validationError);
        }
        if (maLop != null && pcDao.checkChuNhiem(maLop, maNamHoc, gvId)) {
            return new GVResult(false, "Lớp này đã có GVCN trong năm học này");
        }
        if (gvDao.updateGV(gvId, hoTen, ngaySinh, gioiTinh, soDT, maMon)) {
            pcDao.deletePhanCongByGVAndVaiTro(gvId, "ChuNhiem");
            if (maLop != null) {
                try {
                    int lopId = Integer.parseInt(maLop);
                    if (!pcDao.addPhanCong(gvId, lopId, null, maNamHoc, "ChuNhiem")) {
                        return new GVResult(false, "Cập nhật giáo viên thành công nhưng gán lớp chủ nhiệm thất bại.");
                    }
                } catch (NumberFormatException e) {
                    return new GVResult(false, "Mã lớp không hợp lệ.");
                }
            }
            return new GVResult(true, "Cập nhật thành công!", gvId, gvDao.getGVById(gvId));
        }
        return new GVResult(false, "Không thể cập nhật giáo viên vào DB.");
    }

    public ArrayList<giaovien> getAllGV() {
        return gvDao.getAllGV();
    }

    public giaovien getGVById(int gvId) {
        return gvDao.getGVById(gvId);
    }

    public boolean deleteGV(int gvId) {
        String email = tkDao.getEmailByMaGV(gvId);
        pcDao.deleteAllPhanCongByGV(gvId);
        if (email != null) {
            tkDao.deleteTaiKhoan(email);
        } else {
            tkDao.deleteByMaGV(gvId);
        }
        return gvDao.deleteGV(gvId);
    }

    public boolean checkChuNhiem(String maLop, String maNamHoc) {
        return pcDao.checkChuNhiem(maLop, maNamHoc);
    }

    public boolean checkChuNhiem(String maLop, String maNamHoc, int excludeGvId) {
        return pcDao.checkChuNhiem(maLop, maNamHoc, excludeGvId);
    }

    public ArrayList<String[]> getMonList() {
        return gvDao.getMonList();
    }

    public ArrayList<String[]> getLopList() {
        return gvDao.getLopList();
    }

    public boolean checkSDTExists(String sdt, int excludeGvId) {
        return gvDao.isSDTExists(sdt, excludeGvId);
    }

    public ArrayList<String> getNamHocList() {
        return gvDao.getNamHocList();
    }

    public String getHoTenError(String hoTen) {
        if (hoTen.isEmpty() || !hoTen.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Họ tên chỉ chứa chữ và tối đa 50 ký tự";
        }
        return null;
    }

    public String getSDTError(String soDT) {
        if (!soDT.isEmpty() && !soDT.matches("\\d{10}")) {
            return "SĐT phải đúng 10 chữ số";
        }
        return null;
    }
}
