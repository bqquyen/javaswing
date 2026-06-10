package dao;
import database.db;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class diemdao {

    public static class MonHocItem {
        public final int maMon;
        public final String tenMon;
        public final int soDiemTX;

        public MonHocItem(int maMon, String tenMon, int soDiemTX) {
            this.maMon = maMon;
            this.tenMon = tenMon;
            this.soDiemTX = soDiemTX;
        }
    }

    public static class HocSinhLopRow {
        public final String maHS;
        public final String hoTen;
        public final LocalDate ngaySinh;

        public HocSinhLopRow(String maHS, String hoTen, LocalDate ngaySinh) {
            this.maHS = maHS;
            this.hoTen = hoTen;
            this.ngaySinh = ngaySinh;
        }
    }

    public static class ODiem {
        public Integer id;
        public BigDecimal diem;

        public ODiem(Integer id, BigDecimal diem) {
            this.id = id;
            this.diem = diem;
        }
    }

    public static List<String> taoCotDiem(int soDiemTX) {
        List<String> keys = new ArrayList<>();
        for (int hk = 1; hk <= 2; hk++) {
            for (int tx = 1; tx <= soDiemTX; tx++) {
                keys.add("HK" + hk + "_TX_" + tx);
            }
            keys.add("HK" + hk + "_GK");
            keys.add("HK" + hk + "_CK");
        }
        return keys;
    }

    public static String tenCotHienThi(String key) {
        return key.replace("_", " ");
    }

    public List<MonHocItem> getAllMonHoc() {
        List<MonHocItem> list = new ArrayList<>();
        String sql = "SELECT MaMon, TenMon, SoDiemTX FROM MonHoc ORDER BY MaMon";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MonHocItem(
                    rs.getInt("MaMon"),
                    rs.getString("TenMon"),
                    rs.getInt("SoDiemTX")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HocSinhLopRow> getHocSinhTrongLop(int maLop, String maNamHoc) {
        List<HocSinhLopRow> list = new ArrayList<>();
        String sql = "SELECT hs.MaHS, hs.HoTen, hs.NgaySinh FROM HocSinh hs " +
                     "JOIN HocSinh_Lop hsl ON hsl.MaHS = hs.MaHS " +
                     "WHERE hsl.MaLop = ? AND hsl.MaNamHoc = ? ORDER BY hs.HoTen";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new HocSinhLopRow(
                        rs.getString("MaHS"),
                        rs.getString("HoTen"),
                        rs.getDate("NgaySinh").toLocalDate()
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, Map<String, ODiem>> loadBangDiemMon(int maLop, String maNamHoc, int maMon, int soDiemTX) {
        Map<String, Map<String, ODiem>> ketQua = new LinkedHashMap<>();
        List<String> cotKeys = taoCotDiem(soDiemTX);
        for (HocSinhLopRow hs : getHocSinhTrongLop(maLop, maNamHoc)) {
            Map<String, ODiem> hang = new LinkedHashMap<>();
            for (String k : cotKeys) {
                hang.put(k, new ODiem(null, null));
            }
            ketQua.put(hs.maHS, hang);
        }

        // Dùng MaLop + MaNamHoc trực tiếp trong bảng Diem
        String sql = "SELECT d.ID, d.MaHS, d.MaHK, d.Loai, d.Diem FROM Diem d " +
                     "WHERE d.MaLop = ? AND d.MaNamHoc = ? AND d.MaMon = ? " +
                     "ORDER BY d.MaHS, d.MaHK, d.Loai, d.ID";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maLop);
            ps.setString(2, maNamHoc);
            ps.setInt(3, maMon);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, Integer> txStt = new LinkedHashMap<>();
                while (rs.next()) {
                    String maHS = rs.getString("MaHS");
                    Map<String, ODiem> hang = ketQua.get(maHS);
                    if (hang == null) continue;
                    int maHK = rs.getInt("MaHK");
                    String loai = rs.getString("Loai");
                    String key;
                    if ("TX".equals(loai)) {
                        String txKey = maHS + "_" + maHK;
                        int stt = txStt.getOrDefault(txKey, 0) + 1;
                        txStt.put(txKey, stt);
                        if (stt > soDiemTX) continue;
                        key = "HK" + maHK + "_TX_" + stt;
                    } else {
                        key = "HK" + maHK + "_" + loai;
                    }
                    if (hang.containsKey(key)) {
                        hang.put(key, new ODiem(rs.getInt("ID"), rs.getBigDecimal("Diem")));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ketQua;
    }

    public boolean capNhatHoacThemDiem(String maHS, int maLop, int maMon, int maHK, String loai,
                                       BigDecimal diem, Integer idCu, String maNamHoc) {
        try {
            if (idCu != null) {
                if (diem == null) {
                    String sql = "DELETE FROM Diem WHERE ID = ?";
                    try (Connection conn = db.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, idCu);
                        return ps.executeUpdate() > 0;
                    }
                }
                String sql = "UPDATE Diem SET Diem = ? WHERE ID = ?";
                try (Connection conn = db.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setBigDecimal(1, diem);
                    ps.setInt(2, idCu);
                    return ps.executeUpdate() > 0;
                }
            }
            if (diem == null) return true;

            String sql = "INSERT INTO Diem(MaHS, MaLop, MaMon, MaHK, MaNamHoc, Loai, Diem) VALUES(?,?,?,?,?,?,?)";
            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maHS);
                ps.setInt(2, maLop);
                ps.setInt(3, maMon);
                ps.setInt(4, maHK);
                ps.setString(5, maNamHoc);
                ps.setString(6, loai);
                ps.setBigDecimal(7, diem);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String loaiTuKey(String cotKey) {
        return cotKey.contains("_TX_") ? "TX" : cotKey.substring(cotKey.lastIndexOf('_') + 1);
    }
}