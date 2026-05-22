package dao;
import database.db;
import model.hocsinh;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class hsdao {

    private hocsinh mapRow(ResultSet rs) throws SQLException {
        return new hocsinh(
            rs.getString("MaHS"),
            rs.getString("HoTen"),
            rs.getDate("NgaySinh").toLocalDate(),
            rs.getString("GioiTinh"),
            rs.getString("Email")
        );
    }

    public ArrayList<hocsinh> getHSByLop(int maLop, String maNamHoc) {
        ArrayList<hocsinh> list = new ArrayList<>();
        String sql = "SELECT hs.MaHS, hs.HoTen, hs.NgaySinh, hs.GioiTinh, hs.Email " +
                     "FROM HocSinh hs " +
                     "JOIN HocSinh_Lop hsl ON hsl.MaHS = hs.MaHS " +
                     "WHERE hsl.MaLop = ? AND hsl.MaNamHoc = ? " +
                     "ORDER BY hs.HoTen";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addHSToLop(String maHS, int maLop, String maNamHoc) {
        String sql = "INSERT INTO HocSinh_Lop(MaHS, MaLop, MaNamHoc) VALUES(?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            ps.setInt(2, maLop);
            ps.setString(3, maNamHoc);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean removeHSFromLop(String maHS, int maLop, String maNamHoc) {
        String sql = "DELETE FROM HocSinh_Lop WHERE MaHS=? AND MaLop=? AND MaNamHoc=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            ps.setInt(2, maLop);
            ps.setString(3, maNamHoc);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<hocsinh> getAllHS() {
        ArrayList<hocsinh> list = new ArrayList<>();
        String sql = "SELECT MaHS, HoTen, NgaySinh, GioiTinh, Email FROM HocSinh ORDER BY MaHS";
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

    public hocsinh getHSByMa(String maHS) {
        String sql = "SELECT MaHS, HoTen, NgaySinh, GioiTinh, Email FROM HocSinh WHERE MaHS = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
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

    public boolean addHS(String maHS, String hoTen, LocalDate ngaySinh, String gioiTinh) {
        String sql = "INSERT INTO HocSinh(MaHS, HoTen, NgaySinh, GioiTinh) VALUES(?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            ps.setString(2, hoTen);
            ps.setDate(3, Date.valueOf(ngaySinh));
            ps.setString(4, gioiTinh);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateHS(String maHS, String hoTen, LocalDate ngaySinh, String gioiTinh) {
        String sql = "UPDATE HocSinh SET HoTen=?, NgaySinh=?, GioiTinh=? WHERE MaHS=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hoTen);
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, gioiTinh);
            ps.setString(4, maHS);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteHS(String maHS) {
        String sql = "DELETE FROM HocSinh WHERE MaHS=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getEmailByMaHS(String maHS) {
        String sql = "SELECT Email FROM HocSinh WHERE MaHS = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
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

    public boolean isMaHSExists(String maHS) {
        String sql = "SELECT COUNT(*) FROM HocSinh WHERE MaHS = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
