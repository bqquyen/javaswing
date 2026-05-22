package ui.gv;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import database.db;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiemGVUI extends JFrame {
    private final Integer maGV;
    private JComboBox<String> cbLopNamHoc;
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private final List<LopNamHocItem> dsLopNamHoc = new ArrayList<>();

    private static class LopNamHocItem {
        int maLop;
        String tenLop;
        String maNamHoc;
        int maMon;
        String tenMon;

        LopNamHocItem(int maLop, String tenLop, String maNamHoc, int maMon, String tenMon) {
            this.maLop = maLop;
            this.tenLop = tenLop;
            this.maNamHoc = maNamHoc;
            this.maMon = maMon;
            this.tenMon = tenMon;
        }

        @Override
        public String toString() {
            return tenLop + " - " + maNamHoc + " (" + tenMon + ")";
        }
    }

    public DiemGVUI(Integer maGV) {
        this.maGV = maGV;
        khoiTaoGiaoDien();
        taiDanhSachLopChuNhiem();
        taiDuLieuTheoLopDaChon();
    }

    private void khoiTaoGiaoDien() {
        setTitle("Giáo viên - Quản lý điểm");
        setSize(1100, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        String[] tenCot = {"ID", "Mã HS", "Họ tên", "Môn", "Học kỳ", "Loại", "Điểm"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) {
                return false;
            }
        };
        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangDuLieu.getColumnModel().getColumn(1).setPreferredWidth(180);
        bangDuLieu.getColumnModel().getColumn(2).setPreferredWidth(180);
        bangDuLieu.getColumnModel().getColumn(3).setPreferredWidth(130);
        bangDuLieu.getColumnModel().getColumn(4).setPreferredWidth(120);

        cbLopNamHoc = new JComboBox<>();
        JButton btnTai = new JButton("Tải dữ liệu");
        btnTai.addActionListener(e -> taiDuLieuTheoLopDaChon());
        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");
        btnThem.addActionListener(e -> moFormThemDiem());
        btnSua.addActionListener(e -> moFormSuaDiem());
        btnXoa.addActionListener(e -> xoaDiemDangChon());

        JPanel bangTimKiem = new JPanel();
        bangTimKiem.add(new JLabel("Lớp chủ nhiệm - Năm học:"));
        bangTimKiem.add(cbLopNamHoc);
        bangTimKiem.add(btnTai);
        bangTimKiem.add(btnThem);
        bangTimKiem.add(btnSua);
        bangTimKiem.add(btnXoa);

        add(bangTimKiem, BorderLayout.NORTH);
        add(new JScrollPane(bangDuLieu), BorderLayout.CENTER);
    }

    // Giáo viên chỉ được chọn lớp có vai trò chủ nhiệm, có kèm năm học và môn học
    private void taiDanhSachLopChuNhiem() {
        dsLopNamHoc.clear();
        cbLopNamHoc.removeAllItems();
        // Lấy tất cả các môn mà giáo viên được phân công (cả chủ nhiệm và bộ môn)
        String sql = "SELECT DISTINCT pc.MaLop, l.TenLop, pc.MaNamHoc, mh.MaMon, mh.TenMon " +
                "FROM PhanCong pc " +
                "JOIN Lop l ON l.MaLop = pc.MaLop " +
                "JOIN MonHoc mh ON mh.MaMon = COALESCE(pc.MaMon, " +
                    "(SELECT MaMon FROM GiaoVien WHERE GV_ID = pc.MaGV)" +
                ") " +
                "WHERE pc.MaGV = ? " +
                "ORDER BY pc.MaNamHoc DESC, l.TenLop, mh.MaMon";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setInt(1, maGV);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    LopNamHocItem item = new LopNamHocItem(
                            ketQua.getInt("MaLop"),
                            ketQua.getString("TenLop"),
                            ketQua.getString("MaNamHoc"),
                            ketQua.getInt("MaMon"),
                            ketQua.getString("TenMon")
                    );
                    dsLopNamHoc.add(item);
                    cbLopNamHoc.addItem(item.toString());
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được lớp chủ nhiệm", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LopNamHocItem layLopNamHocDangChon() {
        int chiSo = cbLopNamHoc.getSelectedIndex();
        if (chiSo < 0 || chiSo >= dsLopNamHoc.size()) return null;
        return dsLopNamHoc.get(chiSo);
    }

    private void taiDuLieuTheoLopDaChon() {
        moHinhBang.setRowCount(0);
        LopNamHocItem lopNamHoc = layLopNamHocDangChon();
        if (lopNamHoc == null) return;

        String sql = "SELECT d.ID, d.MaHS, hs.HoTen, mh.TenMon, hk.TenHK, d.Loai, d.Diem " +
                "FROM Diem d " +
                "JOIN HocSinh hs ON hs.MaHS = d.MaHS " +
                "JOIN MonHoc mh ON mh.MaMon = d.MaMon " +
                "JOIN HocKy hk ON hk.MaHK = d.MaHK " +
                "JOIN HocSinh_Lop hsl ON hsl.MaHS = d.MaHS " +
                "WHERE hsl.MaLop = ? AND hsl.MaNamHoc = ? " +
                "AND d.MaMon = ? " +
                "ORDER BY hs.HoTen, mh.TenMon, hk.MaHK";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setInt(1, lopNamHoc.maLop);
            lenhTruyVan.setString(2, lopNamHoc.maNamHoc);
            lenhTruyVan.setInt(3, lopNamHoc.maMon);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    moHinhBang.addRow(new Object[]{
                            ketQua.getInt("ID"),
                            ketQua.getString("MaHS"),
                            ketQua.getString("HoTen"),
                            ketQua.getString("TenMon"),
                            ketQua.getString("TenHK"),
                            ketQua.getString("Loai"),
                            ketQua.getBigDecimal("Diem")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không tải được dữ liệu điểm", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormThemDiem() {
        LopNamHocItem lopNamHoc = layLopNamHocDangChon();
        if (lopNamHoc == null) {
            JOptionPane.showMessageDialog(this, "Chưa có lớp chủ nhiệm để thao tác.");
            return;
        }

        JComboBox<String> cbHocSinh = new JComboBox<>(layDanhSachHocSinhTheoLop(lopNamHoc.maLop, lopNamHoc.maNamHoc));
        JComboBox<String> cbHocKy = new JComboBox<>(layDanhSachHocKy());
        JComboBox<String> cbLoai = new JComboBox<>(new String[]{"TX", "GK", "CK"});
        JTextField txtDiem = new JTextField();
        Object[] noiDung = {"Học sinh:", cbHocSinh, "Học kỳ:", cbHocKy, "Loại:", cbLoai, "Điểm:", txtDiem};
        int luaChon = JOptionPane.showConfirmDialog(this, noiDung, "Thêm điểm", JOptionPane.OK_CANCEL_OPTION);
        if (luaChon != JOptionPane.OK_OPTION) return;

        try {
            String maHS = tachMaDauTien((String) cbHocSinh.getSelectedItem());
            int maHK = Integer.parseInt(tachMaDauTien((String) cbHocKy.getSelectedItem()));
            String loai = (String) cbLoai.getSelectedItem();
            BigDecimal diem = new BigDecimal(txtDiem.getText().trim());
            String sql = "INSERT INTO Diem(MaHS, MaMon, MaHK, Loai, Diem) VALUES(?,?,?,?,?)";
            try (Connection ketNoi = db.getConnection();
                 PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
                lenhTruyVan.setString(1, maHS);
                lenhTruyVan.setInt(2, lopNamHoc.maMon);
                lenhTruyVan.setInt(3, maHK);
                lenhTruyVan.setString(4, loai);
                lenhTruyVan.setBigDecimal(5, diem);
                lenhTruyVan.executeUpdate();
            }
            taiDuLieuTheoLopDaChon();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormSuaDiem() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để sửa.");
            return;
        }
        int id = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        JTextField txtDiem = new JTextField(String.valueOf(moHinhBang.getValueAt(dong, 6)));
        int luaChon = JOptionPane.showConfirmDialog(this, new Object[]{"Điểm mới:", txtDiem}, "Sửa điểm", JOptionPane.OK_CANCEL_OPTION);
        if (luaChon != JOptionPane.OK_OPTION) return;
        try {
            BigDecimal diemMoi = new BigDecimal(txtDiem.getText().trim());
            try (Connection ketNoi = db.getConnection();
                 PreparedStatement lenhTruyVan = ketNoi.prepareStatement("UPDATE Diem SET Diem = ? WHERE ID = ?")) {
                lenhTruyVan.setBigDecimal(1, diemMoi);
                lenhTruyVan.setInt(2, id);
                lenhTruyVan.executeUpdate();
            }
            taiDuLieuTheoLopDaChon();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Điểm mới không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaDiemDangChon() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để xóa.");
            return;
        }
        int id = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        int xacNhan = JOptionPane.showConfirmDialog(this, "Xóa bản ghi điểm đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) return;
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement("DELETE FROM Diem WHERE ID = ?")) {
            lenhTruyVan.setInt(1, id);
            lenhTruyVan.executeUpdate();
            taiDuLieuTheoLopDaChon();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Không xóa được điểm", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] layDanhSachHocSinhTheoLop(int maLop, String maNamHoc) {
        List<String> ds = new ArrayList<>();
        String sql = "SELECT hs.MaHS, hs.HoTen FROM HocSinh hs " +
                "JOIN HocSinh_Lop hsl ON hsl.MaHS = hs.MaHS " +
                "WHERE hsl.MaLop = ? AND hsl.MaNamHoc = ? ORDER BY hs.HoTen";
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(sql)) {
            lenhTruyVan.setInt(1, maLop);
            lenhTruyVan.setString(2, maNamHoc);
            try (ResultSet ketQua = lenhTruyVan.executeQuery()) {
                while (ketQua.next()) {
                    ds.add(ketQua.getString("MaHS") + " - " + ketQua.getString("HoTen"));
                }
            }
        } catch (SQLException e) {
            // ignore
        }
        return ds.toArray(new String[0]);
    }

    private String[] layDanhSachHocKy() {
        List<String> ds = new ArrayList<>();
        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement("SELECT MaHK, TenHK FROM HocKy ORDER BY MaHK");
             ResultSet ketQua = lenhTruyVan.executeQuery()) {
            while (ketQua.next()) {
                ds.add(ketQua.getInt("MaHK") + " - " + ketQua.getString("TenHK"));
            }
        } catch (SQLException e) {
            // ignore
        }
        return ds.toArray(new String[0]);
    }

    private String tachMaDauTien(String chuoi) {
        if (chuoi == null) return "";
        int viTri = chuoi.indexOf(" - ");
        return viTri > 0 ? chuoi.substring(0, viTri) : chuoi;
    }
}
