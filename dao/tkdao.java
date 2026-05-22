package dao;
import database.db;
import model.taikhoan;
import java.sql.*;
import java.util.Arrays;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class tkdao {

    // Hàm hash password với salt
    private byte[] hashPasswordWithSalt(String password, byte[] salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        // Dùng UTF-16LE để khớp với NVARCHAR của SQL Server
        md.update(password.getBytes("UTF-16LE"));
        return md.digest();
    }

    // Kiểm tra đăng nhập bằng email + password
    public taikhoan checkLogin(String email, String password) {
        String sql = "SELECT PasswordHash, Salt, Role, MaGV, MaHS FROM TaiKhoan WHERE Email=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                byte[] salt = rs.getBytes("Salt");
                byte[] hashStored = rs.getBytes("PasswordHash");
                byte[] hashInput = hashPasswordWithSalt(password, salt);

                if (Arrays.equals(hashInput, hashStored)) {
                    return new taikhoan(
                        email,
                        hashStored,
                        salt,
                        rs.getString("Role"),
                        rs.getObject("MaGV") != null ? rs.getInt("MaGV") : null,
                        rs.getString("MaHS")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Thêm tài khoản mới
    public boolean addTaiKhoan(String email, String password, String role, Integer maGV, String maHS) {
        String sql = "INSERT INTO TaiKhoan (Email, PasswordHash, Salt, Role, MaGV, MaHS) VALUES (?,?,?,?,?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Sinh salt ngẫu nhiên 32 byte
            byte[] salt = new byte[32];
            new SecureRandom().nextBytes(salt);

            // Hash password với salt
            byte[] hash = hashPasswordWithSalt(password, salt);

            ps.setString(1, email);
            ps.setBytes(2, hash);
            ps.setBytes(3, salt);
            ps.setString(4, role);
            if (maGV != null) ps.setInt(5, maGV); else ps.setNull(5, Types.INTEGER);
            if (maHS != null) ps.setString(6, maHS); else ps.setNull(6, Types.NVARCHAR);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteByMaGV(int gvId) {
        String sql = "DELETE FROM TaiKhoan WHERE MaGV=?";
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

    public boolean deleteByMaHS(String maHS) {
        String sql = "DELETE FROM TaiKhoan WHERE MaHS=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getEmailByMaGV(int gvId) {
        String sql = "SELECT Email FROM TaiKhoan WHERE MaGV=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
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

    // Xóa tài khoản
    public boolean deleteTaiKhoan(String email) {
        String sql = "DELETE FROM TaiKhoan WHERE Email=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Đổi mật khẩu
    public boolean changePassword(String email, String newPassword) {
        String sql = "UPDATE TaiKhoan SET PasswordHash=?, Salt=? WHERE Email=?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            byte[] salt = new byte[32];
            new SecureRandom().nextBytes(salt);
            byte[] hash = hashPasswordWithSalt(newPassword, salt);

            ps.setBytes(1, hash);
            ps.setBytes(2, salt);
            ps.setString(3, email);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
