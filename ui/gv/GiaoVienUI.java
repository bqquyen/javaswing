package ui.gv;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import database.db;

public class GiaoVienUI extends JFrame {
    private final Integer gvId;

    public GiaoVienUI(Integer gvId) {
        this.gvId = gvId;

        setTitle("Giao diện chính - Giáo viên");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JMenuBar thanhMenu = new JMenuBar();
        JMenu menuHocSinh = new JMenu("Học sinh");
        JMenuItem mucQuanLyHS = new JMenuItem("Quản lý học sinh");
        mucQuanLyHS.addActionListener(e -> new GVLopChonUI(gvId).setVisible(true));
        menuHocSinh.add(mucQuanLyHS);

        JMenu menuDiem = new JMenu("Điểm");
        JMenuItem mucQuanLyDiem = new JMenuItem("Quản lý điểm");
        mucQuanLyDiem.addActionListener(e -> new DiemGVUI(gvId).setVisible(true));
        menuDiem.add(mucQuanLyDiem);

        thanhMenu.add(menuHocSinh);
        thanhMenu.add(menuDiem);
        setJMenuBar(thanhMenu);

        JPanel noiDungChinh = new JPanel(new BorderLayout());
        noiDungChinh.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTieuDe = new JLabel("Lớp chủ nhiệm theo năm học", JLabel.CENTER);
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 18));

        JTextArea txtLopCN = new JTextArea();
        txtLopCN.setEditable(false);
        txtLopCN.setFont(new Font("Arial", Font.PLAIN, 15));
        txtLopCN.setText(taoNoiDungLopChuNhiem());

        noiDungChinh.add(lblTieuDe, BorderLayout.NORTH);
        noiDungChinh.add(new JScrollPane(txtLopCN), BorderLayout.CENTER);
        add(noiDungChinh);
    }

    private String taoNoiDungLopChuNhiem() {
        StringBuilder sb = new StringBuilder();
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(
                     "SELECT l.TenLop, pc.MaNamHoc FROM PhanCong pc " +
                     "JOIN Lop l ON l.MaLop = pc.MaLop " +
                     "WHERE pc.MaGV = ? AND pc.VaiTro = 'ChuNhiem' " +
                     "ORDER BY pc.MaNamHoc")) {
            lenhTruyVan.setInt(1, gvId);
            ResultSet ketQua = lenhTruyVan.executeQuery();
            boolean coDuLieu = false;
            while (ketQua.next()) {
                coDuLieu = true;
                sb.append("• Năm ").append(ketQua.getString("MaNamHoc"))
                  .append(": lớp ").append(ketQua.getString("TenLop")).append("\n");
            }
            if (!coDuLieu) {
                sb.append("(Chưa có lớp chủ nhiệm trong dữ liệu)");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sb.append("(Không tải được dữ liệu lớp chủ nhiệm)");
        }
        return sb.toString();
    }
}
