package service;
import dao.lopdao;
import dao.lopdao.KhoiItem;
import dao.lopdao.LopNamHoc;
import java.util.ArrayList;
import java.util.List;

public class lopsv {
    private final lopdao lDao = new lopdao();

    public List<String> getAllNamHoc() {
        return lDao.getAllNamHoc();
    }

    public ArrayList<KhoiItem> getAllKhoi() {
        return lDao.getAllKhoi();
    }

    public List<LopNamHoc> getLopNamHocFiltered(String maNamHoc, Integer maKhoi, String tenLopFilter) {
        return lDao.getLopNamHocFiltered(maNamHoc, maKhoi, tenLopFilter);
    }

    public List<LopNamHoc> getAllLopNamHoc() {
        return lDao.getAllLopNamHoc();
    }

    public List<LopNamHoc> getLopNamHocByGV(int gvId) {
        return lDao.getLopNamHocByGV(gvId);
    }

    public boolean isLopExists(String tenLop, int maKhoi) {
        return lDao.isLopExists(tenLop, maKhoi);
    }

    /** Thêm lớp mới và gắn vào năm học */
    public Integer addLop(String tenLop, int maKhoi) {
        return lDao.addLop(tenLop, maKhoi);
    }

    /** Gắn lớp vào năm học */
    public boolean addLopNamHoc(int maLop, String maNamHoc) {
        return lDao.addLopNamHoc(maLop, maNamHoc);
    }

    /** Kiểm tra lớp đã có trong năm học chưa */
    public boolean isLopNamHocExists(int maLop, String maNamHoc) {
        return lDao.isLopNamHocExists(maLop, maNamHoc);
    }

    /** Xóa record LopNamHoc (bỏ lớp khỏi năm học) */
    public boolean deleteLopNamHoc(int maLop, String maNamHoc) {
        return lDao.deleteLopNamHoc(maLop, maNamHoc);
    }

    /** Chuyển lớp sang năm học mới, kéo theo học sinh, điểm, phân công */
    public boolean updateNamHocChoLop(int maLop, String namCu, String namMoi) {
        return lDao.updateNamHocChoLop(maLop, namCu, namMoi);
    }

    public boolean updateTenLop(int maLop, String tenLop) {
        return lDao.updateTenLop(maLop, tenLop);
    }

    public boolean updateKhoiLop(int maLop, int maKhoi) {
        return lDao.updateKhoiLop(maLop, maKhoi);
    }

    public boolean deleteLop(int maLop) {
        return lDao.deleteLop(maLop);
    }

    public boolean deleteLopByYear(int maLop, String maNamHoc) {
        return lDao.deleteLopByYear(maLop, maNamHoc);
    }
}