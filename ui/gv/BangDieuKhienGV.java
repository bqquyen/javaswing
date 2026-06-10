package ui.gv;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import database.db;
import dao.hsdao;
import java.util.ArrayList;
import java.util.List;

public class BangDieuKhienGV extends JPanel {
    private final Integer gvId;

    public BangDieuKhienGV(Integer gvId) {
        this.gvId = gvId;
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));
        setBackground(new Color(0x262265));

        String tenGV = layTenGV();

        JLabel chao = new JLabel("Chào mừng giáo viên " + tenGV + " đến với Hệ thống Quản Lý Điểm", JLabel.CENTER);
        chao.setFont(new Font("Arial", Font.BOLD, 22));
        chao.setForeground(Color.WHITE);
        add(chao, BorderLayout.NORTH);

        // Thống kê - chỉ đếm lớp chủ nhiệm
        List<Integer> dsMaLopCN = layDSLopChuNhiem();
        int soLop = dsMaLopCN.size();
        int soHS = 0;
        hsdao hsDao = new hsdao();
        // Lấy năm học từ lớp chủ nhiệm
        List<String[]> lopCNInfo = layLopChuNhiemInfo();
        for (String[] info : lopCNInfo) {
            int maLop = Integer.parseInt(info[0]);
            String maNamHoc = info[1];
            soHS += hsDao.getHSByLop(maLop, maNamHoc).size();
        }

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));

        String[][] statData = {
            {"Lớp chủ nhiệm", String.valueOf(soLop)},
            {"Học sinh", String.valueOf(soHS)},
        };

        for (String[] s : statData) {
            JPanel card = new JPanel(new BorderLayout(0, 4));
            card.setBackground(new Color(0x3451a8));
            card.setPreferredSize(new Dimension(140, 100));
            card.setMinimumSize(new Dimension(140, 100));
            card.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

            JLabel so = new JLabel(s[1], JLabel.CENTER);
            so.setFont(new Font("Arial", Font.BOLD, 30));
            so.setForeground(Color.WHITE);
            card.add(so, BorderLayout.CENTER);

            JLabel ten = new JLabel(s[0], JLabel.CENTER);
            ten.setFont(new Font("Arial", Font.PLAIN, 14));
            ten.setForeground(new Color(190, 200, 230));
            card.add(ten, BorderLayout.SOUTH);

            stats.add(card);
        }

        add(stats, BorderLayout.CENTER);
    }

    private String layTenGV() {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT HoTen FROM GiaoVien WHERE GV_ID = ?")) {
            ps.setInt(1, gvId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("HoTen");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    private List<Integer> layDSLopChuNhiem() {
        List<Integer> list = new ArrayList<>();
        String sql = "SELECT DISTINCT MaLop FROM PhanCong WHERE MaGV = ? AND VaiTro = 'ChuNhiem'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(rs.getInt("MaLop"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<String[]> layLopChuNhiemInfo() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT DISTINCT MaLop, MaNamHoc FROM PhanCong WHERE MaGV = ? AND VaiTro = 'ChuNhiem'";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{String.valueOf(rs.getInt("MaLop")), rs.getString("MaNamHoc")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}