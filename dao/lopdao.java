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

    public ArrayList<LopNamHoc> getLopNamHocFiltered(String maNamHoc, Integer maKhoi, String tenLopFilter) {
        ArrayList<LopNamHoc> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT l.MaLop, l.TenLop, l.MaKhoi, k.TenKhoi, nh.MaNamHoc " +
            "FROM Lop l " +
            "JOIN Khoi k ON k.MaKhoi = l.MaKhoi " +
            "CROSS JOIN NamHoc nh WHERE 1=1 ");
        if (maNamHoc != null) sql.append("AND nh.MaNamHoc = ? ");
        if (maKhoi != null) sql.append("AND l.MaKhoi = ? ");
        if (tenLopFilter != null && !tenLopFilter.isEmpty()) sql.append("AND l.TenLop LIKE ? ");
        sql.append("ORDER BY nh.MaNamHoc DESC, k.TenKhoi, l.TenLop");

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

    public boolean deleteLop(int maLop) {
        String sql = "DELETE FROM Lop WHERE MaLop = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
