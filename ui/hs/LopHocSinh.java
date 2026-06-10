package ui.hs;

import database.db;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Màn hình lớp dành cho học sinh: xem thông tin lớp theo năm học
public class LopHocSinh extends JFrame {
    private final String maHS;
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;

    public LopHocSinh(String maHS) {
        this.maHS = maHS;
        khoiTaoGiaoDien();
        taiDuLieu();
    }

    private void khoiTaoGiaoDien() {
        setTitle("Học sinh - Thông tin lớp");
        setSize(760, 460);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        String[] tenCot = {"Năm học", "Mã lớp", "Tên lớp", "Khối"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(bangDuLieu), BorderLayout.CENTER);
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        String sql = "SELECT hsl.MaNamHoc, l.MaLop, l.TenLop, k.TenKhoi " +
                "FROM HocSinh_Lop hsl " +
                "JOIN Lop l ON l.MaLop = hsl.MaLop " +
                "JOIN Khoi k ON k.MaKhoi = l.MaKhoi " +
                "WHERE hsl.MaHS = ? " +
                "ORDER BY hsl.MaNamHoc DESC";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setString(1, maHS);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    moHinhBang.addRow(new Object[]{
                            ketQua.getString("MaNamHoc"),
                            ketQua.getInt("MaLop"),
                            ketQua.getString("TenLop"),
                            ketQua.getString("TenKhoi")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được thông tin lớp", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
