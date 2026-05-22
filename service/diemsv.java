package service;
import dao.diemdao;
import dao.diemdao.HocSinhLopRow;
import dao.diemdao.MonHocItem;
import dao.diemdao.ODiem;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class diemsv {
    private final diemdao dDao = new diemdao();

    /** Lấy danh sách tất cả môn học */
    public List<MonHocItem> getAllMonHoc() {
        return dDao.getAllMonHoc();
    }

    /** Lấy danh sách học sinh trong lớp */
    public List<HocSinhLopRow> getHocSinhTrongLop(int maLop, String maNamHoc) {
        return dDao.getHocSinhTrongLop(maLop, maNamHoc);
    }

    /** Tạo danh sách cột điểm cho một môn */
    public List<String> taoCotDiem(int soDiemTX) {
        return diemdao.taoCotDiem(soDiemTX);
    }

    /** Lấy tên hiển thị của cột */
    public static String tenCotHienThi(String key) {
        return diemdao.tenCotHienThi(key);
    }

    /** Lấy loại điểm từ key (TX, GK, CK) */
    public static String loaiTuKey(String cotKey) {
        return diemdao.loaiTuKey(cotKey);
    }

    /** Load bảng điểm của một môn */
    public Map<String, Map<String, ODiem>> loadBangDiemMon(int maLop, String maNamHoc, int maMon, int soDiemTX) {
        return dDao.loadBangDiemMon(maLop, maNamHoc, maMon, soDiemTX);
    }

    /** Cập nhật hoặc thêm điểm (ghi vào DB) */
    public boolean capNhatHoacThemDiem(String maHS, int maMon, int maHK, String loai,
                                       BigDecimal diem, Integer idCu) {
        return dDao.capNhatHoacThemDiem(maHS, maMon, maHK, loai, diem, idCu);
    }

    /** Kiểm tra điểm hợp lệ (từ 0 đến 10) */
    public static String validateDiem(BigDecimal diem) {
        if (diem == null) return null; // null = xóa điểm, cho phép
        if (diem.compareTo(BigDecimal.ZERO) < 0 || diem.compareTo(new BigDecimal("10")) > 0) {
            return "Điểm từ 0 đến 10.";
        }
        // Kiểm tra có đúng 1 chữ số thập phân không
        String str = diem.toPlainString();
        int dotIdx = str.indexOf('.');
        if (dotIdx >= 0 && str.length() - dotIdx - 1 > 1) {
            return "Điểm chỉ được có tối đa 1 chữ số thập phân.";
        }
        return null;
    }

    /** Tính điểm trung bình */
    public static Double tinhTrungBinh(List<String> cotKeys, Map<String, ODiem> diem) {
        double tong = 0;
        int n = 0;
        for (String k : cotKeys) {
            ODiem o = diem.get(k);
            if (o != null && o.diem != null) {
                tong += o.diem.doubleValue();
                n++;
            }
        }
        if (n == 0) return null;
        return Math.round(tong / n * 10.0) / 10.0;
    }
}