package dao;
import database.db;
import java.sql.*;
import java.util.ArrayList;

public class lopdao {

    public static class LopNamHoc {
        public final int maLop;
        public final String tenLop;
        public final int maKhoi;
        public final String tenKhoi;
        public final String maNamHoc;

        public LopNamHoc(int maLop, String tenLop, int maKhoi, String tenKhoi, String maNamHoc) {
            this.maLop = maLop;
            this.tenLop = tenLop;
            this.maKhoi = maKhoi;
            this.tenKhoi = tenKhoi;
            this.maNamHoc = maNamHoc;
        }

        public String hienThi() {
            return tenLop + " — " + tenKhoi + " — " + maNamHoc;
        }
    }

    public static class KhoiItem {
        public final int maKhoi;
        public final String tenKhoi;

        public KhoiItem(int maKhoi, String tenKhoi) {
            this.maKhoi = maKhoi;
            this.tenKhoi = tenKhoi;
        }

        @Override
        public String toString() { return tenKhoi; }
    }

    public ArrayList<String> getAllNamHoc() {
        ArrayList<String> list = new ArrayList<>();
        String sql = "SELECT MaNamHoc FROM NamHoc ORDER BY MaNamHoc DESC";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("MaNamHoc"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<KhoiItem> getAllKhoi() {
        ArrayList<KhoiItem> list = new ArrayList<>();
        String sql = "SELECT MaKhoi, TenKhoi FROM Khoi ORDER BY MaKhoi";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KhoiItem(rs.getInt("MaKhoi"), rs.getString("TenKhoi")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy danh sách lớp chỉ từ những năm có dữ liệu (JOIN LopNamHoc).
     * Thay thế CROSS JOIN: chỉ hiện lớp nếu có record ở LopNamHoc.
     */
    public ArrayList<LopNamHoc> getLopNamHocFiltered(String maNamHoc, Integer maKhoi, String tenLopFilter) {
        ArrayList<LopNamHoc> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT l.MaLop, l.TenLop, l.MaKhoi, k.TenKhoi, lnh.MaNamHoc " +
            "FROM LopNamHoc lnh " +
            "JOIN Lop l ON l.MaLop = lnh.MaLop " +
            "JOIN Khoi k ON k.MaKhoi = l.MaKhoi WHERE 1=1 ");
        if (maNamHoc != null) sql.append("AND lnh.MaNamHoc = ? ");
        if (maKhoi != null) sql.append("AND l.MaKhoi = ? ");
        if (tenLopFilter != null && !tenLopFilter.isEmpty()) sql.append("AND l.TenLop LIKE ? ");
        sql.append("ORDER BY lnh.MaNamHoc DESC, k.TenKhoi, l.TenLop");

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int i = 1;
            if (maNamHoc != null) ps.setString(i++, maNamHoc);
            if (maKhoi != null) ps.setInt(i++, maKhoi);
            if (tenLopFilter != null && !tenLopFilter.isEmpty()) {
                ps.setString(i, "%" + tenLopFilter + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LopNamHoc(
                        rs.getInt("MaLop"),
                        rs.getString("TenLop"),
                        rs.getInt("MaKhoi"),
                        rs.getString("TenKhoi"),
                        rs.getString("MaNamHoc")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<LopNamHoc> getAllLopNamHoc() {
        return getLopNamHocFiltered(null, null, null);
    }

    /** Kiểm tra lớp đã có record trong LopNamHoc chưa */
    public boolean isLopNamHocExists(int maLop, String maNamHoc) {
        String sql = "SELECT COUNT(*) FROM LopNamHoc WHERE MaLop = ? AND MaNamHoc = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Thêm record LopNamHoc (gắn lớp vào năm học) */
    public boolean addLopNamHoc(int maLop, String maNamHoc) {
        String sql = "INSERT INTO LopNamHoc(MaLop, MaNamHoc) VALUES(?,?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa record LopNamHoc (bỏ lớp khỏi năm học) */
    public boolean deleteLopNamHoc(int maLop, String maNamHoc) {
        String sql = "DELETE FROM LopNamHoc WHERE MaLop = ? AND MaNamHoc = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Chuyển một lớp từ năm học cũ sang năm học mới, đồng thời chuyển các dữ liệu phụ thuộc
     * (học sinh-lớp, điểm, phân công) để người dùng thực sự sửa được năm học của lớp.
     */
    public boolean updateNamHocChoLop(int maLop, String namCu, String namMoi) {
        if (namCu == null || namMoi == null || namCu.equals(namMoi)) return true;

        String insertLopNamHoc =
            "IF NOT EXISTS (SELECT 1 FROM LopNamHoc WHERE MaLop = ? AND MaNamHoc = ?) " +
            "INSERT INTO LopNamHoc(MaLop, MaNamHoc) VALUES(?, ?)";
        String insertHocSinhLop =
            "INSERT INTO HocSinh_Lop(MaHS, MaLop, MaNamHoc) " +
            "SELECT MaHS, MaLop, ? FROM HocSinh_Lop WHERE MaLop = ? AND MaNamHoc = ?";
        String updateDiem = "UPDATE Diem SET MaNamHoc = ? WHERE MaLop = ? AND MaNamHoc = ?";
        String updatePhanCong = "UPDATE PhanCong SET MaNamHoc = ? WHERE MaLop = ? AND MaNamHoc = ?";
        String deleteHocSinhLop = "DELETE FROM HocSinh_Lop WHERE MaLop = ? AND MaNamHoc = ?";
        String deleteLopNamHoc = "DELETE FROM LopNamHoc WHERE MaLop = ? AND MaNamHoc = ?";

        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(insertLopNamHoc)) {
                ps.setInt(1, maLop);
                ps.setString(2, namMoi);
                ps.setInt(3, maLop);
                ps.setString(4, namMoi);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(insertHocSinhLop)) {
                ps.setString(1, namMoi);
                ps.setInt(2, maLop);
                ps.setString(3, namCu);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateDiem)) {
                ps.setString(1, namMoi);
                ps.setInt(2, maLop);
                ps.setString(3, namCu);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updatePhanCong)) {
                ps.setString(1, namMoi);
                ps.setInt(2, maLop);
                ps.setString(3, namCu);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteHocSinhLop)) {
                ps.setInt(1, maLop);
                ps.setString(2, namCu);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteLopNamHoc)) {
                ps.setInt(1, maLop);
                ps.setString(2, namCu);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public ArrayList<LopNamHoc> getLopNamHocByGV(int gvId) {
        ArrayList<LopNamHoc> list = new ArrayList<>();
        String sql = "SELECT DISTINCT l.MaLop, l.TenLop, l.MaKhoi, k.TenKhoi, pc.MaNamHoc " +
                     "FROM PhanCong pc " +
                     "JOIN Lop l ON l.MaLop = pc.MaLop " +
                     "JOIN Khoi k ON k.MaKhoi = l.MaKhoi " +
                     "WHERE pc.MaGV = ? " +
                     "ORDER BY pc.MaNamHoc, l.TenLop";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LopNamHoc(
                        rs.getInt("MaLop"),
                        rs.getString("TenLop"),
                        rs.getInt("MaKhoi"),
                        rs.getString("TenKhoi"),
                        rs.getString("MaNamHoc")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isLopExists(String tenLop, int maKhoi) {
        String sql = "SELECT COUNT(*) FROM Lop WHERE TenLop = ? AND MaKhoi = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenLop);
            ps.setInt(2, maKhoi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Integer addLop(String tenLop, int maKhoi) {
        String sql = "INSERT INTO Lop(TenLop, MaKhoi, MaTruong) VALUES(?, ?, 1)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tenLop);
            ps.setInt(2, maKhoi);
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateTenLop(int maLop, String tenLop) {
        String sql = "UPDATE Lop SET TenLop = ? WHERE MaLop = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenLop);
            ps.setInt(2, maLop);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateKhoiLop(int maLop, int maKhoi) {
        String sql = "UPDATE Lop SET MaKhoi = ? WHERE MaLop = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKhoi);
            ps.setInt(2, maLop);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa dữ liệu theo năm học: Diem, HocSinh_Lop, PhanCong, LopNamHoc */
    public boolean deleteLopByYear(int maLop, String maNamHoc) {
        String delDiem = "DELETE FROM Diem WHERE MaLop = ? AND MaNamHoc = ?";
        String delHocSinhLop = "DELETE FROM HocSinh_Lop WHERE MaLop = ? AND MaNamHoc = ?";
        String delPhanCong = "DELETE FROM PhanCong WHERE MaLop = ? AND MaNamHoc = ?";
        String delLopNamHoc = "DELETE FROM LopNamHoc WHERE MaLop = ? AND MaNamHoc = ?";
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(delDiem)) {
                ps1.setInt(1, maLop);
                ps1.setString(2, maNamHoc);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(delHocSinhLop)) {
                ps2.setInt(1, maLop);
                ps2.setString(2, maNamHoc);
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = conn.prepareStatement(delPhanCong)) {
                ps3.setInt(1, maLop);
                ps3.setString(2, maNamHoc);
                ps3.executeUpdate();
            }
            try (PreparedStatement ps4 = conn.prepareStatement(delLopNamHoc)) {
                ps4.setInt(1, maLop);
                ps4.setString(2, maNamHoc);
                ps4.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /** Xóa vĩnh viễn lớp + mọi dữ liệu liên quan */
    public boolean deleteLop(int maLop) {
        String delDiem = "DELETE FROM Diem WHERE MaLop = ?";
        String delHocSinhLop = "DELETE FROM HocSinh_Lop WHERE MaLop = ?";
        String delPhanCong = "DELETE FROM PhanCong WHERE MaLop = ?";
        String delLopNamHoc = "DELETE FROM LopNamHoc WHERE MaLop = ?";
        String delLop = "DELETE FROM Lop WHERE MaLop = ?";
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(delDiem)) {
                ps1.setInt(1, maLop);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(delHocSinhLop)) {
                ps2.setInt(1, maLop);
                ps2.executeUpdate();
            }
            try (PreparedStatement ps3 = conn.prepareStatement(delPhanCong)) {
                ps3.setInt(1, maLop);
                ps3.executeUpdate();
            }
            try (PreparedStatement ps4 = conn.prepareStatement(delLopNamHoc)) {
                ps4.setInt(1, maLop);
                ps4.executeUpdate();
            }
            try (PreparedStatement ps5 = conn.prepareStatement(delLop)) {
                ps5.setInt(1, maLop);
                if (ps5.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
}