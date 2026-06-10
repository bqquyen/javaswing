package ui.hs;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import database.db;

public class BangDieuKhienHS extends JPanel {
    private final String maHS;

    public BangDieuKhienHS(String maHS) {
        this.maHS = maHS;
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));
        setBackground(new Color(0x262265));

        String tenHS = layTenHS();
        String lopInfo = layLopHienTai();

        JLabel chao = new JLabel("Chào mừng học sinh " + tenHS + " (" + maHS + ")!", JLabel.CENTER);
        chao.setFont(new Font("Arial", Font.BOLD, 22));
        chao.setForeground(Color.WHITE);
        add(chao, BorderLayout.NORTH);

        // Thông tin học sinh
        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));

        String[][] statData = {
            {"Lớp", lopInfo, null},
            {"Mã học sinh", maHS, null},
        };

        for (String[] s : statData) {
            JPanel card = new JPanel(new BorderLayout(0, 4));
            card.setBackground(new Color(0x3451a8));
            card.setPreferredSize(new Dimension(180, 100));
            card.setMinimumSize(new Dimension(180, 100));
            card.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

            JLabel so = new JLabel(s[1], JLabel.CENTER);
            so.setFont(new Font("Arial", Font.BOLD, 24));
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

    private String layTenHS() {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT HoTen FROM HocSinh WHERE MaHS = ?")) {
            ps.setString(1, maHS);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("HoTen");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return maHS;
    }

    private String layLopHienTai() {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT l.TenLop, hsl.MaNamHoc FROM HocSinh_Lop hsl " +
                 "JOIN Lop l ON l.MaLop = hsl.MaLop " +
                 "WHERE hsl.MaHS = ? ORDER BY hsl.MaNamHoc DESC")) {
            ps.setString(1, maHS);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("TenLop") + " (" + rs.getString("MaNamHoc") + ")";
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Chưa xếp lớp";
    }
}