package dao;
import database.db;
import model.giaovien;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class gvdao {

    private giaovien mapRow(ResultSet rs) throws SQLException {
        giaovien gv = new giaovien(
            rs.getInt("GV_ID"),
            rs.getString("MaGV"),
            rs.getString("HoTen"),
            rs.getDate("NgaySinh").toLocalDate(),
            rs.getString("GioiTinh"),
            rs.getString("Email"),
            rs.getString("SoDienThoai"),
            rs.getInt("MaMon")
        );
        gv.setMaLop(rs.getObject("MaLop") != null ? rs.getInt("MaLop") : null);
        gv.setMaNamHoc(rs.getString("MaNamHoc"));
        return gv;
    }

    public ArrayList<giaovien> getAllGV() {
        ArrayList<giaovien> list = new ArrayList<>();
        String sql = "SELECT gv.GV_ID, gv.MaGV, gv.HoTen, gv.NgaySinh, gv.GioiTinh, gv.Email, " +
                     "gv.SoDienThoai, gv.MaMon, pc.MaLop, pc.MaNamHoc " +
                     "FROM GiaoVien gv " +
                     "LEFT JOIN PhanCong pc ON gv.GV_ID = pc.MaGV AND pc.VaiTro = 'ChuNhiem'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String getEmailByMaGVCode(String maGVCode) {
        String sql = "SELECT Email FROM GiaoVien WHERE MaGV = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maGVCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Email");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public giaovien getGVById(int gvId) {
        String sql = "SELECT gv.GV_ID, gv.MaGV, gv.HoTen, gv.NgaySinh, gv.GioiTinh, gv.Email, " +
                     "gv.SoDienThoai, gv.MaMon, pc.MaLop, pc.MaNamHoc " +
                     "FROM GiaoVien gv " +
                     "LEFT JOIN PhanCong pc ON gv.GV_ID = pc.MaGV AND pc.VaiTro = 'ChuNhiem' " +
                     "WHERE gv.GV_ID = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Integer addGV(String hoTen, LocalDate ngaySinh, String gioiTinh, String soDT, int maMon) {
        String sql = "INSERT INTO GiaoVien(HoTen, NgaySinh, GioiTinh, SoDienThoai, MaMon) VALUES(?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, hoTen);
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, gioiTinh);
            ps.setString(4, soDT.isEmpty() ? null : soDT);
            ps.setInt(5, maMon);
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateGV(int gvId, String hoTen, LocalDate ngaySinh, String gioiTinh, String soDT, int maMon) {
        String sql = "UPDATE GiaoVien SET HoTen=?, NgaySinh=?, GioiTinh=?, SoDienThoai=?, MaMon=? WHERE GV_ID=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, gioiTinh);
            ps.setString(4, soDT.isEmpty() ? null : soDT);
            ps.setInt(5, maMon);
            ps.setInt(6, gvId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGV(int gvId) {
        String sql = "DELETE FROM GiaoVien WHERE GV_ID=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isSDTExists(String sdt, int excludeGvId) {
        String sql = "SELECT COUNT(*) FROM GiaoVien WHERE SoDienThoai = ?";
        if (excludeGvId != -1) {
            sql += " AND GV_ID != ?";
        }
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sdt);
            if (excludeGvId != -1) {
                ps.setInt(2, excludeGvId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<String[]> getMonList() {
        ArrayList<String[]> monList = new ArrayList<>();
        String sql = "SELECT MaMon, TenMon FROM MonHoc";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                monList.add(new String[]{rs.getString("MaMon"), rs.getString("TenMon")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return monList;
    }

    public ArrayList<String[]> getLopList() {
        ArrayList<String[]> lopList = new ArrayList<>();
        String sql = "SELECT MaLop, TenLop FROM Lop";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lopList.add(new String[]{rs.getString("MaLop"), rs.getString("TenLop")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lopList;
    }

    public ArrayList<String> getNamHocList() {
        ArrayList<String> namHocList = new ArrayList<>();
        String sql = "SELECT MaNamHoc FROM NamHoc";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                namHocList.add(rs.getString("MaNamHoc"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return namHocList;
    }
}
