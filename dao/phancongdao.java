package dao;
import database.db;
import model.phancong;
import java.sql.*;
import java.util.ArrayList;

public class phancongdao {

    // Lấy tất cả phân công
    public ArrayList<phancong> getAllPhanCong() {
        ArrayList<phancong> list = new ArrayList<>();
        String sql = "SELECT * FROM PhanCong";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                phancong pc = new phancong(
                    rs.getInt("ID"),
                    rs.getInt("MaGV"),
                    rs.getInt("MaLop"),
                    rs.getObject("MaMon") != null ? rs.getInt("MaMon") : null,
                    rs.getString("MaNamHoc"),
                    rs.getString("VaiTro")
                );
                list.add(pc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Thêm phân công mới
    public boolean addPhanCong(int maGV, int maLop, Integer maMon, String maNamHoc, String vaiTro) {
        String sql = "INSERT INTO PhanCong(MaGV, MaLop, MaMon, MaNamHoc, VaiTro) VALUES(?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maGV);
            ps.setInt(2, maLop);
            if (maMon != null) ps.setInt(3, maMon); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, maNamHoc);
            ps.setString(5, vaiTro);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Cập nhật phân công
    public boolean updatePhanCong(int id, int maGV, int maLop, Integer maMon, String maNamHoc, String vaiTro) {
        String sql = "UPDATE PhanCong SET MaGV=?, MaLop=?, MaMon=?, MaNamHoc=?, VaiTro=? WHERE ID=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maGV);
            ps.setInt(2, maLop);
            if (maMon != null) ps.setInt(3, maMon); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, maNamHoc);
            ps.setString(5, vaiTro);
            ps.setInt(6, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAllPhanCongByGV(int gvId) {
        String sql = "DELETE FROM PhanCong WHERE MaGV=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa phân công theo GV và vai trò
    public boolean deletePhanCongByGVAndVaiTro(int maGV, String vaiTro) {
        String sql = "DELETE FROM PhanCong WHERE MaGV=? AND VaiTro=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maGV);
            ps.setString(2, vaiTro);
            return ps.executeUpdate() >= 0; // >=0 vì có thể không có gì để xóa
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Tìm phân công theo giáo viên
    public ArrayList<phancong> getPhanCongByGV(int maGV) {
        ArrayList<phancong> list = new ArrayList<>();
        String sql = "SELECT * FROM PhanCong WHERE MaGV=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maGV);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                phancong pc = new phancong(
                    rs.getInt("ID"),
                    rs.getInt("MaGV"),
                    rs.getInt("MaLop"),
                    rs.getObject("MaMon") != null ? rs.getInt("MaMon") : null,
                    rs.getString("MaNamHoc"),
                    rs.getString("VaiTro")
                );
                list.add(pc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean checkChuNhiem(String maLop, String maNamHoc) {
        return checkChuNhiem(maLop, maNamHoc, -1);
    }

    public boolean checkChuNhiem(String maLop, String maNamHoc, int excludeGvId) {
        String sql = "SELECT COUNT(*) FROM PhanCong WHERE MaLop=? AND MaNamHoc=? AND VaiTro='ChuNhiem'";
        if (excludeGvId != -1) {
            sql += " AND MaGV != ?";
        }
        try (Connection conn = db.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLop);
            ps.setString(2, maNamHoc);
            if (excludeGvId != -1) {
                ps.setInt(3, excludeGvId);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
