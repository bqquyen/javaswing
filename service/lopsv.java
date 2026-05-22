package service;
import dao.lopdao;
import dao.lopdao.KhoiItem;
import dao.lopdao.LopNamHoc;
import java.util.ArrayList;
import java.util.List;

public class lopsv {
    private final lopdao lDao = new lopdao();

    /** Lấy danh sách tất cả năm học */
    public List<String> getAllNamHoc() {
        return lDao.getAllNamHoc();
    }

    /** Lấy danh sách tất cả khối */
    public ArrayList<KhoiItem> getAllKhoi() {
        return lDao.getAllKhoi();
    }

    /** Lấy danh sách lớp kết hợp năm học, có lọc */
    public List<LopNamHoc> getLopNamHocFiltered(String maNamHoc, Integer maKhoi, String tenLopFilter) {
        return lDao.getLopNamHocFiltered(maNamHoc, maKhoi, tenLopFilter);
    }

    /** Lấy tất cả lớp + năm học */
    public List<LopNamHoc> getAllLopNamHoc() {
        return lDao.getAllLopNamHoc();
    }

    /** Lấy lớp theo giáo viên */
    public List<LopNamHoc> getLopNamHocByGV(int gvId) {
        return lDao.getLopNamHocByGV(gvId);
    }

    /** Thêm lớp mới */
    public Integer addLop(String tenLop, int maKhoi) {
        return lDao.addLop(tenLop, maKhoi);
    }

    /** Sửa tên lớp */
    public boolean updateTenLop(int maLop, String tenLop) {
        return lDao.updateTenLop(maLop, tenLop);
    }

    /** Sửa khối của lớp */
    public boolean updateKhoiLop(int maLop, int maKhoi) {
        return lDao.updateKhoiLop(maLop, maKhoi);
    }

    /** Xóa lớp */
    public boolean deleteLop(int maLop) {
        return lDao.deleteLop(maLop);
    }
}