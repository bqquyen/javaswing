package ui.hs;

import database.db;
import dao.diemdao;
import dao.diemdao.MonHocItem;
import dao.diemdao.ODiem;
import service.diemsv;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ui.util.CauHinhGiaoDien;

public class BangDieuKhienHSDiem extends JPanel {
    private final String maHS;
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private JLabel lblHocLuc;
    private List<MonHocItem> dsMon;
    private Map<String, Map<String, ODiem>> tatCaDiem;
    private final List<JCheckBox> cotCheckboxes = new ArrayList<>();
    private String[] cotKeys;
    private String[] tenCotDayDu;
    private JPanel bangOverlay;
    private JLabel lblOverlay;
    private JScrollPane khungCuonBang;

    public BangDieuKhienHSDiem(String maHS) {
        this.maHS = maHS;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        dsMon = layDanhSachMon();
        taiTatCaDiem();

        // Xác định maxTX trong tất cả môn
        int maxTX = 0;
        for (MonHocItem mon : dsMon) {
            if (mon.soDiemTX > maxTX) maxTX = mon.soDiemTX;
        }

        // Tạo cột động: dùng format "HK1_TX_1" giống diemdao.taoCotDiem
        List<String> cotList = new ArrayList<>();
        cotList.add("Môn học");
        for (int hk = 1; hk <= 2; hk++) {
            for (int tx = 1; tx <= maxTX; tx++) {
                cotList.add("HK" + hk + "_TX_" + tx);
            }
            cotList.add("HK" + hk + "_GK");
            cotList.add("HK" + hk + "_CK");
        }
        cotList.add("TB HK1");
        cotList.add("TB HK2");
        cotList.add("TB Cả năm");
        
        cotKeys = cotList.toArray(new String[0]);
        tenCotDayDu = new String[cotKeys.length];
        tenCotDayDu[0] = "Môn học";
        int idx = 1;
        for (int hk = 1; hk <= 2; hk++) {
            for (int tx = 1; tx <= maxTX; tx++) {
                tenCotDayDu[idx++] = "HK" + hk + "_TX_" + tx;
            }
            tenCotDayDu[idx++] = "HK" + hk + "_GK";
            tenCotDayDu[idx++] = "HK" + hk + "_CK";
        }
        tenCotDayDu[idx++] = "TB HK1";
        tenCotDayDu[idx++] = "TB HK2";
        tenCotDayDu[idx] = "TB Cả năm";

        // Model
        moHinhBang = new DefaultTableModel(tenCotDayDu, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Renderer
        bangDuLieu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (v instanceof String) {
                    String s = (String) v;
                    if (s.contains("Không đủ") || s.contains("N/A")) {
                        c.setForeground(Color.RED);
                        c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                    } else {
                        c.setForeground(Color.BLACK);
                    }
                } else {
                    c.setForeground(Color.BLACK);
                }
                c.setBackground(Color.WHITE);
                return c;
            }
        });

        // Checkboxes cho các cột điểm + 3 cột TB
        for (int i = 1; i < cotKeys.length; i++) {
            cotCheckboxes.add(new JCheckBox(diemdao.tenCotHienThi(cotKeys[i]), true));
        }

        // Panel top: buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnChonCot = new JButton("Hiện cột");
        btnChonCot.addActionListener(e -> moDialogChonCot());
        JButton btnXuatExcel = new JButton("Xuất bảng điểm");
        btnXuatExcel.addActionListener(e -> xuatExcel());
        
        topPanel.add(btnChonCot);
        topPanel.add(btnXuatExcel);

        // Học lực label
        lblHocLuc = new JLabel("");
        lblHocLuc.setFont(new Font("Arial", Font.BOLD, 14));
        lblHocLuc.setForeground(new Color(0, 100, 0));
        lblHocLuc.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(lblHocLuc, BorderLayout.WEST);

        lblOverlay = new JLabel("Đang tải dữ liệu...", SwingConstants.CENTER);
        lblOverlay.setFont(new Font("Arial", Font.ITALIC, 18));
        lblOverlay.setForeground(new Color(150, 150, 150));
        bangOverlay = new JPanel(new BorderLayout());
        bangOverlay.add(lblOverlay, BorderLayout.CENTER);
        
        khungCuonBang = new JScrollPane(bangDuLieu);

        add(topPanel, BorderLayout.NORTH);
        add(khungCuonBang, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        taiDuLieu();
    }

    private List<MonHocItem> layDanhSachMon() {
        List<MonHocItem> list = new ArrayList<>();
        String sql = "SELECT MaMon, TenMon, SoDiemTX FROM MonHoc ORDER BY MaMon";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MonHocItem(rs.getInt("MaMon"), rs.getString("TenMon"), rs.getInt("SoDiemTX")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void taiTatCaDiem() {
        tatCaDiem = new LinkedHashMap<>();
        // Lấy điểm theo Diem trực tiếp, JOIN HocSinh_Lop để lấy MaLop+MaNamHoc
        String sql = "SELECT d.MaMon, d.MaHK, d.Loai, d.Diem, d.ID " +
                     "FROM Diem d " +
                     "JOIN HocSinh_Lop hsl ON hsl.MaHS = d.MaHS AND hsl.MaLop = d.MaLop AND hsl.MaNamHoc = d.MaNamHoc " +
                     "WHERE d.MaHS = ? ORDER BY d.MaMon, d.MaHK, " +
                     "CASE d.Loai WHEN 'TX' THEN 1 WHEN 'GK' THEN 2 WHEN 'CK' THEN 3 ELSE 4 END, d.ID";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHS);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int maMon = rs.getInt("MaMon");
                int maHK = rs.getInt("MaHK");
                String loai = rs.getString("Loai");
                BigDecimal diem = rs.getBigDecimal("Diem");
                int id = rs.getInt("ID");
                
                String monKey = String.valueOf(maMon);
                tatCaDiem.putIfAbsent(monKey, new LinkedHashMap<>());
                Map<String, ODiem> diemMon = tatCaDiem.get(monKey);
                
                if ("TX".equals(loai)) {
                    int txIndex = 1;
                    for (String k : diemMon.keySet()) {
                        if (k.startsWith("HK" + maHK + "_TX_")) txIndex++;
                    }
                    String key = "HK" + maHK + "_TX_" + txIndex;
                    diemMon.put(key, new ODiem(id, diem));
                } else {
                    String key = "HK" + maHK + "_" + loai;
                    diemMon.put(key, new ODiem(id, diem));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        int maxTX = 0;
        for (MonHocItem mon : dsMon) {
            if (mon.soDiemTX > maxTX) maxTX = mon.soDiemTX;
        }

        for (MonHocItem mon : dsMon) {
            Object[] row = new Object[tenCotDayDu.length];
            row[0] = mon.tenMon;
            
            Map<String, ODiem> diemMon = tatCaDiem.get(String.valueOf(mon.maMon));
            if (diemMon == null) diemMon = new LinkedHashMap<>();
            
            // Điền điểm
            int colIdx = 1;
            for (int hk = 1; hk <= 2; hk++) {
                for (int tx = 1; tx <= maxTX; tx++) {
                    String key = "HK" + hk + "_TX_" + tx;
                    ODiem o = diemMon.get(key);
                    row[colIdx] = (o != null && o.diem != null) ? o.diem : "";
                    colIdx++;
                }
                String gkKey = "HK" + hk + "_GK";
                ODiem gk = diemMon.get(gkKey);
                row[colIdx] = (gk != null && gk.diem != null) ? gk.diem : "";
                colIdx++;
                String ckKey = "HK" + hk + "_CK";
                ODiem ck = diemMon.get(ckKey);
                row[colIdx] = (ck != null && ck.diem != null) ? ck.diem : "";
                colIdx++;
            }
            
            // Tính TB
            List<String> cotKeysMon = diemdao.taoCotDiem(mon.soDiemTX);
            Double tbHK1 = diemsv.tinhTBCongThuc(diemMon, cotKeysMon, mon.soDiemTX, 1);
            Double tbHK2 = diemsv.tinhTBCongThuc(diemMon, cotKeysMon, mon.soDiemTX, 2);
            Double tbCN = diemsv.tinhTBCaNam(tbHK1, tbHK2);
            
            int tb1Idx = tenCotDayDu.length - 3;
            int tb2Idx = tenCotDayDu.length - 2;
            int tbCNIdx = tenCotDayDu.length - 1;
            
            row[tb1Idx] = tbHK1 != null ? String.format("%.1f", tbHK1) : (tbHK1 == null && tbHK2 != null ? "Không đủ điều kiện tính" : "");
            row[tb2Idx] = tbHK2 != null ? String.format("%.1f", tbHK2) : (tbHK2 == null && tbHK1 != null ? "Không đủ điều kiện tính" : "");
            row[tbCNIdx] = tbCN != null ? String.format("%.1f", tbCN) : (tbCN == null && (tbHK1 != null || tbHK2 != null) ? "Không đủ điều kiện tính" : "");
            
            moHinhBang.addRow(row);
        }

        apDungCot();
        capNhatHocLuc();
        
        if (moHinhBang.getRowCount() == 0) {
            lblOverlay.setText("Không có dữ liệu điểm");
            khungCuonBang.setViewportView(bangOverlay);
        } else {
            khungCuonBang.setViewportView(bangDuLieu);
            SwingUtilities.invokeLater(() -> CauHinhGiaoDien.autoFitTableColumns(bangDuLieu));
        }
    }

    private void capNhatHocLuc() {
        List<Double> dsTBCN = new ArrayList<>();
        List<String> dsMonKhongDu = new ArrayList<>();
        
        for (int r = 0; r < moHinhBang.getRowCount(); r++) {
            int tbCNIdx = tenCotDayDu.length - 1;
            Object val = moHinhBang.getValueAt(r, tbCNIdx);
            if (val instanceof String) {
                String s = (String) val;
                if (!s.isEmpty() && !s.contains("Không đủ") && !s.contains("N/A")) {
                    try {
                        dsTBCN.add(Double.parseDouble(s.replace(",", ".")));
                    } catch (NumberFormatException e) { }
                } else if (s.contains("Không đủ")) {
                    dsMonKhongDu.add((String) moHinhBang.getValueAt(r, 0));
                }
            }
        }
        
        if (dsTBCN.isEmpty()) {
            if (!dsMonKhongDu.isEmpty()) {
                lblHocLuc.setText("Môn thiếu dữ liệu: " + String.join(", ", dsMonKhongDu));
                lblHocLuc.setForeground(Color.RED);
            } else {
                lblHocLuc.setText("Chưa có đủ dữ liệu để xếp loại học lực.");
                lblHocLuc.setForeground(new Color(150, 150, 150));
            }
            return;
        }
        
        double tbChung = dsTBCN.stream().mapToDouble(d -> d).average().orElse(0.0);
        String hocLuc;
        if (tbChung >= 9.0) hocLuc = "Xuất sắc";
        else if (tbChung >= 8.0) hocLuc = "Giỏi";
        else if (tbChung >= 6.5) hocLuc = "Khá";
        else if (tbChung >= 5.0) hocLuc = "Trung bình";
        else if (tbChung >= 3.5) hocLuc = "Yếu";
        else hocLuc = "Kém";
        
        String msg = String.format("Điểm TB các môn: %.1f  |  Học lực: %s", tbChung, hocLuc);
        if (!dsMonKhongDu.isEmpty()) {
            msg += "  (Môn thiếu điểm: " + String.join(", ", dsMonKhongDu) + ")";
            lblHocLuc.setForeground(new Color(180, 80, 0));
        } else {
            lblHocLuc.setForeground(new Color(0, 100, 0));
        }
        lblHocLuc.setText(msg);
    }

    private void moDialogChonCot() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chọn cột hiển thị", true);
        dialog.setLayout(new BorderLayout(8, 8));
        JPanel panelChk = new JPanel();
        panelChk.setLayout(new BoxLayout(panelChk, BoxLayout.Y_AXIS));
        panelChk.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        for (JCheckBox chk : cotCheckboxes) panelChk.add(chk);
        dialog.add(new JScrollPane(panelChk), BorderLayout.CENTER);
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnChonTatCa = new JButton("Chọn tất cả");
        JButton btnBoTatCa = new JButton("Bỏ chọn tất cả");
        JButton btnDong = new JButton("Áp dụng");
        btnChonTatCa.addActionListener(e -> { for (JCheckBox chk : cotCheckboxes) chk.setSelected(true); });
        btnBoTatCa.addActionListener(e -> { for (JCheckBox chk : cotCheckboxes) chk.setSelected(false); });
        btnDong.addActionListener(e -> { apDungCot(); dialog.dispose(); });
        nut.add(btnChonTatCa);
        nut.add(btnBoTatCa);
        nut.add(btnDong);
        dialog.add(nut, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(220, 280));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void apDungCot() {
        List<String> cotMoi = new ArrayList<>();
        cotMoi.add("Môn học");
        for (int i = 0; i < cotCheckboxes.size(); i++) {
            if (cotCheckboxes.get(i).isSelected()) {
                String cotName = diemdao.tenCotHienThi(cotKeys[i + 1]);
                cotMoi.add(cotName);
            }
        }
        
        moHinhBang.setColumnIdentifiers(cotMoi.toArray());
        // Ẩn/hiện cột
        for (int i = 0; i < bangDuLieu.getColumnCount(); i++) {
            String colName = bangDuLieu.getColumnName(i);
            boolean visible = cotMoi.contains(colName);
            TableColumn col = bangDuLieu.getColumn(colName);
            if (!visible) {
                col.setMinWidth(0);
                col.setMaxWidth(0);
                col.setPreferredWidth(0);
            } else {
                col.setMinWidth(50);
                col.setPreferredWidth(100);
                col.setMaxWidth(300);
            }
        }
    }

    private void xuatExcel() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Bang_diem_ca_nhan.xlsx"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) file = new File(file.getAbsolutePath() + ".xlsx");
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Bảng điểm cá nhân");
            int colCount = moHinhBang.getColumnCount();
            Row header = sheet.createRow(0);
            for (int c = 0; c < colCount; c++) header.createCell(c).setCellValue(moHinhBang.getColumnName(c));
            for (int r = 0; r < moHinhBang.getRowCount(); r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < colCount; c++) {
                    Object val = moHinhBang.getValueAt(r, c);
                    if (val instanceof Number) {
                        row.createCell(c).setCellValue(((Number) val).doubleValue());
                    } else {
                        row.createCell(c).setCellValue(val != null ? val.toString() : "");
                    }
                }
            }
            Row hocLucRow = sheet.createRow(moHinhBang.getRowCount() + 2);
            hocLucRow.createCell(0).setCellValue("Học lực: " + lblHocLuc.getText().replaceAll("<[^>]*>", ""));
            
            for (int i = 0; i < colCount; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
            JOptionPane.showMessageDialog(this, "Đã xuất file: " + file.getName());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}