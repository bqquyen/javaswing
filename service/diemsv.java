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
    
    // Cấu hình công thức tính điểm - có thể thay đổi từ cài đặt
    private static double HE_SO_TX = 1.0;
    private static double HE_SO_GK = 2.0;
    private static double HE_SO_CK = 3.0;
    private static double MAU_SO_TX_CONST = 5.0; // Số TX + 5
    private static double HE_SO_HK1 = 1.0;
    private static double HE_SO_HK2 = 2.0;
    
    public static double getHeSoTX() { return HE_SO_TX; }
    public static double getHeSoGK() { return HE_SO_GK; }
    public static double getHeSoCK() { return HE_SO_CK; }
    public static double getMauSoTXConst() { return MAU_SO_TX_CONST; }
    public static double getHeSoHK1() { return HE_SO_HK1; }
    public static double getHeSoHK2() { return HE_SO_HK2; }
    
    public static void setHeSoTX(double v) { HE_SO_TX = v; }
    public static void setHeSoGK(double v) { HE_SO_GK = v; }
    public static void setHeSoCK(double v) { HE_SO_CK = v; }
    public static void setMauSoTXConst(double v) { MAU_SO_TX_CONST = v; }
    public static void setHeSoHK1(double v) { HE_SO_HK1 = v; }
    public static void setHeSoHK2(double v) { HE_SO_HK2 = v; }
    
    /** Reset về công thức mặc định */
    public static void resetCongThuc() {
        HE_SO_TX = 1.0; HE_SO_GK = 2.0; HE_SO_CK = 3.0;
        MAU_SO_TX_CONST = 5.0;
        HE_SO_HK1 = 1.0; HE_SO_HK2 = 2.0;
    }
    
    /** Tính điểm TB môn học kỳ: (Tổng_TX*heSoTX + GK*heSoGK + CK*heSoCK) / (Số_TX + MAU_SO_TX_CONST) */
    public static Double tinhTBCongThuc(Map<String, ODiem> diem, List<String> cotKeys, int soDiemTX, int hk) {
        double tongTX = 0;
        int demTX = 0;
        Double gk = null;
        Double ck = null;
        
        for (String key : cotKeys) {
            int hkKey = Character.getNumericValue(key.charAt(2));
            if (hkKey != hk) continue;
            
            ODiem o = diem.get(key);
            if (o == null || o.diem == null) continue;
            
            if (key.contains("_TX_")) {
                tongTX += o.diem.doubleValue();
                demTX++;
            } else if (key.contains("_GK")) {
                gk = o.diem.doubleValue();
            } else if (key.contains("_CK")) {
                ck = o.diem.doubleValue();
            }
        }
        
        if (gk == null || ck == null || demTX == 0) return null;
        
        double tuSo = tongTX * HE_SO_TX + (gk != null ? gk * HE_SO_GK : 0) + (ck != null ? ck * HE_SO_CK : 0);
        double mauSo = demTX + MAU_SO_TX_CONST;
        return Math.round(tuSo / mauSo * 10.0) / 10.0;
    }
    
    /** Tính điểm TB cả năm: (TB_HK1 + HE_SO_HK2 * TB_HK2) / (HE_SO_HK1 + HE_SO_HK2) */
    public static Double tinhTBCaNam(Double tbHK1, Double tbHK2) {
        if (tbHK1 == null && tbHK2 == null) return null;
        if (tbHK1 == null) return tbHK2;
        if (tbHK2 == null) return tbHK1;
        return Math.round((tbHK1 * HE_SO_HK1 + tbHK2 * HE_SO_HK2) / (HE_SO_HK1 + HE_SO_HK2) * 10.0) / 10.0;
    }
    
    /** Xếp loại theo quy định (dựa trên điểm TB các môn) */
    public static String xepLoaiTheoQuyDinh(Map<String, Double> diemTBMonMap) {
        if (diemTBMonMap == null || diemTBMonMap.isEmpty()) return "N/A";
        
        int tongMon = diemTBMonMap.size();
        int duoi5 = 0;
        int tu65Trolen = 0;
        int tu8Trolen = 0;
        
        for (double tb : diemTBMonMap.values()) {
            if (tb < 5.0) duoi5++;
            if (tb >= 6.5) tu65Trolen++;
            if (tb >= 8.0) tu8Trolen++;
        }
        
        // Tốt: tất cả >= 5.0, có ít nhất 6 môn >= 8.0
        if (duoi5 == 0 && tu8Trolen >= 6) return "Tốt";
        
        // Khá: tất cả >= 5.0, có ít nhất 6 môn >= 6.5 (nhưng chưa đủ tốt)
        if (duoi5 == 0 && tu65Trolen >= 6) return "Khá";
        
        // Đạt: có nhiều nhất 1 môn dưới 5.0 (nhưng >= 3.5)
        if (duoi5 <= 1) {
            boolean coDuoi35 = false;
            for (double tb : diemTBMonMap.values()) {
                if (tb < 3.5) { coDuoi35 = true; break; }
            }
            if (!coDuoi35) return "Đạt";
        }
        
        return "Chưa đạt";
    }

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
    public boolean capNhatHoacThemDiem(String maHS, int maLop, int maMon, int maHK, String loai,
                                       BigDecimal diem, Integer idCu, String maNamHoc) {
        return dDao.capNhatHoacThemDiem(maHS, maLop, maMon, maHK, loai, diem, idCu, maNamHoc);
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