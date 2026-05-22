package service;
import database.db;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class mhsv {
    /** Lấy danh sách tất cả môn học */
    public List<Object[]> getAllMonHoc() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaMon, TenMon FROM MonHoc ORDER BY MaMon";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getInt("MaMon"), rs.getString("TenMon")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Thêm môn học */
    public boolean addMonHoc(int maMon, String tenMon) {
        String sql = "INSERT INTO MonHoc(MaMon, TenMon, SoTietNam, SoDiemTX) VALUES(?, ?, 35, 2)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maMon);
            ps.setString(2, tenMon);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    /** Sửa tên môn học */
    public boolean updateMonHoc(int maMon, String tenMon) {
        String sql = "UPDATE MonHoc SET TenMon = ? WHERE MaMon = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenMon);
            ps.setInt(2, maMon);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa môn học */
    public boolean deleteMonHoc(int maMon) {
        String sql = "DELETE FROM MonHoc WHERE MaMon = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maMon);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}