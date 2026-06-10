package ui.gv;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.sql.*;
import database.db;
import dao.lopdao;
import dao.lopdao.LopNamHoc;
import ui.admin.HSTheoLopUI;

public class BangDieuKhienGVHS extends JPanel {
    private final Integer gvId;
    private JPanel bangLop;

    public BangDieuKhienGVHS(Integer gvId) {
        this.gvId = gvId;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Quản lý học sinh chủ nhiệm", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(lblTitle, BorderLayout.NORTH);

        bangLop = new JPanel();
        bangLop.setLayout(new BoxLayout(bangLop, BoxLayout.Y_AXIS));
        bangLop.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        taiDanhSachLop();
        add(new JScrollPane(bangLop), BorderLayout.CENTER);
    }

    private void taiDanhSachLop() {
        bangLop.removeAll();
        // Chỉ lấy lớp có VaiTro = 'ChuNhiem' (chủ nhiệm)
        List<LopNamHoc> dsLop = layLopChuNhiem();
        if (dsLop.isEmpty()) {
            bangLop.add(new JLabel("Bạn chưa được phân công chủ nhiệm lớp nào.", JLabel.CENTER));
        } else {
            for (LopNamHoc ln : dsLop) {
                JButton btn = new JButton(ln.hienThi());
                btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                btn.setMaximumSize(new Dimension(620, 44));
                btn.setFont(new Font("Arial", Font.BOLD, 15));
                btn.addActionListener(e ->
                    new HSTheoLopUI(ln.maLop, ln.tenLop, ln.maNamHoc, true).setVisible(true));
                bangLop.add(btn);
                bangLop.add(Box.createVerticalStrut(8));
            }
        }
        bangLop.revalidate();
        bangLop.repaint();
    }

    private List<LopNamHoc> layLopChuNhiem() {
        List<LopNamHoc> list = new ArrayList<>();
        String sql = "SELECT DISTINCT l.MaLop, l.TenLop, l.MaKhoi, k.TenKhoi, pc.MaNamHoc " +
                     "FROM PhanCong pc " +
                     "JOIN Lop l ON l.MaLop = pc.MaLop " +
                     "JOIN Khoi k ON k.MaKhoi = l.MaKhoi " +
                     "WHERE pc.MaGV = ? AND pc.VaiTro = 'ChuNhiem' " +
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
}