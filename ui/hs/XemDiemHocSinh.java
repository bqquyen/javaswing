package ui.hs;

import database.db;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ui.util.timKiem;

// Màn hình điểm dành cho học sinh: xem điểm theo môn, học kỳ (gồm CLISE tách riêng khỏi Toán)
public class XemDiemHocSinh extends JFrame {
    private final String maHS;
    private JTable bangDuLieuMonHoc;
    private JTable bangDuLieuCLISE;
    private DefaultTableModel moHinhBangMonHoc;
    private DefaultTableModel moHinhBangCLISE;
    private JComboBox<String> cbMonMonHoc;
    private JComboBox<String> cbMonCLISE;
    private final List<String[]> dsMon = new ArrayList<>();

    public XemDiemHocSinh(String maHS) {
        this.maHS = maHS;
        taiDanhSachMon();
        khoiTaoGiaoDien();
        taiDuLieu();
    }

    private void taiDanhSachMon() {
        dsMon.clear();
        String sql = "SELECT MaMon, TenMon FROM MonHoc ORDER BY MaMon";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql);
             ResultSet ketQua = lenhTruyVan.executeQuery()) {
            while (ketQua.next()) {
                dsMon.add(new String[]{String.valueOf(ketQua.getInt("MaMon")), ketQua.getString("TenMon")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void khoiTaoGiaoDien() {
        setTitle("Học sinh - Bảng điểm");
        setSize(860, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        String[] tenCot = {"Môn học", "Học kỳ", "Loại điểm", "Điểm"};
        
        // Tab 1: Điểm các môn học (không gồm CLISE)
        moHinhBangMonHoc = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangDuLieuMonHoc = new JTable(moHinhBangMonHoc);
        bangDuLieuMonHoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTextField txtTuKhoaMonHoc = new JTextField(16);
        cbMonMonHoc = new JComboBox<>();
        cbMonMonHoc.addItem("Tất cả");
        for (String[] mon : dsMon) {
            if (!mon[0].equals("2")) {  // Loại trừ CLISE
                cbMonMonHoc.addItem(mon[1]);
            }
        }

        JButton btnTimMonHoc = new JButton("Tìm");
        btnTimMonHoc.addActionListener(e -> locDuLieuMonHoc(txtTuKhoaMonHoc.getText().trim()));
        cbMonMonHoc.addActionListener(e -> taiDuLieuMonHoc());

        JPanel bangTimKiemMonHoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bangTimKiemMonHoc.add(new JLabel("Môn:"));
        bangTimKiemMonHoc.add(cbMonMonHoc);
        bangTimKiemMonHoc.add(new JLabel("Tìm theo tên môn:"));
        bangTimKiemMonHoc.add(txtTuKhoaMonHoc);
        bangTimKiemMonHoc.add(btnTimMonHoc);

        JPanel tabMonHoc = new JPanel(new BorderLayout());
        tabMonHoc.add(bangTimKiemMonHoc, BorderLayout.NORTH);
        tabMonHoc.add(new JScrollPane(bangDuLieuMonHoc), BorderLayout.CENTER);

        // Tab 2: Điểm CLISE
        moHinhBangCLISE = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangDuLieuCLISE = new JTable(moHinhBangCLISE);
        bangDuLieuCLISE.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTextField txtTuKhoaCLISE = new JTextField(16);
        cbMonCLISE = new JComboBox<>();
        cbMonCLISE.addItem("CLISE");
        cbMonCLISE.setEnabled(false);

        JButton btnTimCLISE = new JButton("Tìm");
        btnTimCLISE.addActionListener(e -> locDuLieuCLISE(txtTuKhoaCLISE.getText().trim()));

        JPanel bangTimKiemCLISE = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bangTimKiemCLISE.add(new JLabel("Môn:"));
        bangTimKiemCLISE.add(cbMonCLISE);
        bangTimKiemCLISE.add(new JLabel("Tìm theo tên môn:"));
        bangTimKiemCLISE.add(txtTuKhoaCLISE);
        bangTimKiemCLISE.add(btnTimCLISE);

        JPanel tabCLISE = new JPanel(new BorderLayout());
        tabCLISE.add(bangTimKiemCLISE, BorderLayout.NORTH);
        tabCLISE.add(new JScrollPane(bangDuLieuCLISE), BorderLayout.CENTER);

        // Tạo JTabbedPane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Điểm các môn học", tabMonHoc);
        tabbedPane.addTab("Điểm CLISE", tabCLISE);

        add(tabbedPane, BorderLayout.CENTER);
    }

    private Integer layMaMonLocMonHoc() {
        Object chon = cbMonMonHoc.getSelectedItem();
        if (chon == null || "Tất cả".equals(chon.toString())) return null;
        for (String[] mon : dsMon) {
            if (mon[1].equals(chon.toString())) return Integer.parseInt(mon[0]);
        }
        return null;
    }

    private static String tenLoaiHienThi(String loai) {
        if (loai == null) return "";
        switch (loai) {
            case "TX": return "Thường xuyên";
            case "GK": return "Giữa kì";
            case "CK": return "Cuối kì";
            default: return loai;
        }
    }

    private void taiDuLieu() {
        taiDuLieuMonHoc();
        taiDuLieuCLISE();
    }

    private void taiDuLieuMonHoc() {
        moHinhBangMonHoc.setRowCount(0);
        Integer maMonLoc = layMaMonLocMonHoc();
        String sql = "SELECT mh.TenMon, hk.TenHK, d.Loai, d.Diem " +
                "FROM Diem d " +
                "JOIN MonHoc mh ON mh.MaMon = d.MaMon " +
                "JOIN HocKy hk ON hk.MaHK = d.MaHK " +
                "WHERE d.MaHS = ? AND d.MaMon != 2 ";  // Loại trừ CLISE
        if (maMonLoc != null) sql += "AND d.MaMon = ? ";
        sql += "ORDER BY mh.MaMon, hk.MaHK, " +
                "CASE d.Loai WHEN 'TX' THEN 1 WHEN 'GK' THEN 2 WHEN 'CK' THEN 3 ELSE 4 END, d.ID";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setString(1, maHS);
            if (maMonLoc != null) lenhTruyVan.setInt(2, maMonLoc);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    moHinhBangMonHoc.addRow(new Object[]{
                            ketQua.getString("TenMon"),
                            ketQua.getString("TenHK"),
                            tenLoaiHienThi(ketQua.getString("Loai")),
                            ketQua.getBigDecimal("Diem")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được bảng điểm", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void taiDuLieuCLISE() {
        moHinhBangCLISE.setRowCount(0);
        String sql = "SELECT mh.TenMon, hk.TenHK, d.Loai, d.Diem " +
                "FROM Diem d " +
                "JOIN MonHoc mh ON mh.MaMon = d.MaMon " +
                "JOIN HocKy hk ON hk.MaHK = d.MaHK " +
                "WHERE d.MaHS = ? AND d.MaMon = 2 " +  // Chỉ CLISE
                "ORDER BY hk.MaHK, " +
                "CASE d.Loai WHEN 'TX' THEN 1 WHEN 'GK' THEN 2 WHEN 'CK' THEN 3 ELSE 4 END, d.ID";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setString(1, maHS);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    moHinhBangCLISE.addRow(new Object[]{
                            ketQua.getString("TenMon"),
                            ketQua.getString("TenHK"),
                            tenLoaiHienThi(ketQua.getString("Loai")),
                            ketQua.getBigDecimal("Diem")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được bảng điểm CLISE", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void locDuLieuMonHoc(String tuKhoa) {
        if (tuKhoa.isEmpty()) {
            taiDuLieuMonHoc();
            return;
        }
        for (int dong = 0; dong < bangDuLieuMonHoc.getRowCount(); dong++) {
            String tenMon = String.valueOf(bangDuLieuMonHoc.getValueAt(dong, 0));
            if (timKiem.khop(tenMon, tuKhoa)) {
                bangDuLieuMonHoc.setRowSelectionInterval(dong, dong);
                bangDuLieuMonHoc.scrollRectToVisible(bangDuLieuMonHoc.getCellRect(dong, 0, true));
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Không tìm thấy môn phù hợp.");
    }

    private void locDuLieuCLISE(String tuKhoa) {
        if (tuKhoa.isEmpty()) {
            taiDuLieuCLISE();
            return;
        }
        for (int dong = 0; dong < bangDuLieuCLISE.getRowCount(); dong++) {
            String tenMon = String.valueOf(bangDuLieuCLISE.getValueAt(dong, 0));
            if (timKiem.khop(tenMon, tuKhoa)) {
                bangDuLieuCLISE.setRowSelectionInterval(dong, dong);
                bangDuLieuCLISE.scrollRectToVisible(bangDuLieuCLISE.getCellRect(dong, 0, true));
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Không tìm thấy điểm CLISE phù hợp.");
    }
}

