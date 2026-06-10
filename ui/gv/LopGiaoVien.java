package ui.gv;

import database.db;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Màn hình lớp dành cho giáo viên: danh sách lớp được phân công giảng dạy/chủ nhiệm
public class LopGiaoVien extends JFrame {
    private final Integer maGV;
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;

    public LopGiaoVien(Integer maGV) {
        this.maGV = maGV;
        khoiTaoGiaoDien();
        taiDuLieu();
    }

    private void khoiTaoGiaoDien() {
        setTitle("Giáo viên - Danh sách lớp");
        setSize(880, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        String[] tenCot = {"Mã lớp", "Tên lớp", "Mã môn", "Năm học", "Vai trò"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };

        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTextField txtTuKhoa = new JTextField(20);
        JButton btnTim = new JButton("Tìm");
        btnTim.addActionListener(e -> locDuLieu(txtTuKhoa.getText().trim()));

        JPanel bangTimKiem = new JPanel();
        bangTimKiem.add(new JLabel("Tìm theo mã/tên lớp:"));
        bangTimKiem.add(txtTuKhoa);
        bangTimKiem.add(btnTim);

        add(bangTimKiem, BorderLayout.NORTH);
        add(new JScrollPane(bangDuLieu), BorderLayout.CENTER);
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        String sql = "SELECT l.MaLop, l.TenLop, pc.MaMon, pc.MaNamHoc, pc.VaiTro " +
                "FROM PhanCong pc " +
                "JOIN Lop l ON l.MaLop = pc.MaLop " +
                "WHERE pc.MaGV = ? " +
                "ORDER BY l.TenLop, pc.MaNamHoc";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setInt(1, maGV);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    Object maMon = ketQua.getObject("MaMon");
                    moHinhBang.addRow(new Object[]{
                            ketQua.getInt("MaLop"),
                            ketQua.getString("TenLop"),
                            maMon != null ? maMon : "",
                            ketQua.getString("MaNamHoc"),
                            ketQua.getString("VaiTro")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được danh sách lớp", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void locDuLieu(String tuKhoa) {
        if (tuKhoa.isEmpty()) {
            taiDuLieu();
            return;
        }
        String tuKhoaThuong = tuKhoa.toLowerCase();
        for (int dong = 0; dong < bangDuLieu.getRowCount(); dong++) {
            String maLop = String.valueOf(bangDuLieu.getValueAt(dong, 0)).toLowerCase();
            String tenLop = String.valueOf(bangDuLieu.getValueAt(dong, 1)).toLowerCase();
            if (maLop.contains(tuKhoaThuong) || tenLop.contains(tuKhoaThuong)) {
                bangDuLieu.setRowSelectionInterval(dong, dong);
                bangDuLieu.scrollRectToVisible(bangDuLieu.getCellRect(dong, 0, true));
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Không tìm thấy lớp phù hợp.");
    }
}
