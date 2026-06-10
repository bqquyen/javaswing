package ui.gv;

import dao.diemdao;
import dao.diemdao.HocSinhLopRow;
import dao.diemdao.MonHocItem;
import dao.diemdao.ODiem;
import service.diemsv;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.text.AbstractDocument;
import java.awt.Color;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.sql.*;
import database.db;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ui.util.locDoDai;
import ui.util.timKiem;
import ui.util.CauHinhGiaoDien;

public class DiemTheoLopGVUI extends JFrame {
    private final int maLop;
    private final String maNamHoc;
    private final String tenLop;
    private final int gvId;
    private final diemsv dSvc = new diemsv();
    private final JTabbedPane tabMon;
    private JTextField txtTimTenChung;
    
    private static class EditState {
        int tabIndex; String maHS; int maMon;
        Map<String, BigDecimal> oldValues; Map<String, BigDecimal> newValues;
        EditState(int tabIndex, String maHS, int maMon, Map<String, BigDecimal> oldValues, Map<String, BigDecimal> newValues) {
            this.tabIndex = tabIndex; this.maHS = maHS; this.maMon = maMon;
            this.oldValues = new LinkedHashMap<>(oldValues); this.newValues = new LinkedHashMap<>(newValues);
        }
    }
    
    private final java.util.Stack<EditState> undoStack = new java.util.Stack<>();
    private final java.util.Stack<EditState> redoStack = new java.util.Stack<>();
    private static final int MAX_UNDO = 10;

    public DiemTheoLopGVUI(int maLop, String tenLop, String maNamHoc, int gvId) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.maNamHoc = maNamHoc;
        this.gvId = gvId;

        setTitle("Điểm — " + tenLop + " (" + maNamHoc + ") - Giáo viên");
        setSize(1250, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel phiaTren = new JPanel(new BorderLayout());
        phiaTren.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        phiaTren.add(new JLabel("Lớp: " + tenLop + "  |  Năm học: " + maNamHoc, JLabel.CENTER), BorderLayout.CENTER);
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        hangNut.add(new JLabel("Tìm HS:"));
        txtTimTenChung = new JTextField(14);
        ((AbstractDocument) txtTimTenChung.getDocument()).setDocumentFilter(new locDoDai(50));
        hangNut.add(txtTimTenChung);
        JButton btnQuayLai = new JButton("← Chọn lớp khác");
        btnQuayLai.addActionListener(e -> dispose());
        hangNut.add(btnQuayLai);
        phiaTren.add(hangNut, BorderLayout.EAST);

        tabMon = new JTabbedPane(JTabbedPane.BOTTOM, JTabbedPane.SCROLL_TAB_LAYOUT);
        
        // Chỉ lấy các môn giáo viên được phân công giảng dạy trong lớp này
        List<MonHocItem> monCuaGV = layMonHocCuaGVTheoLop();
        for (MonHocItem mon : monCuaGV) {
            BangDiemMon bang = new BangDiemMon(mon);
            tabMon.addTab(mon.tenMon, bang);
            tabMon.setToolTipTextAt(tabMon.getTabCount() - 1, mon.tenMon);
        }

        txtTimTenChung.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungTimChung(); }
            public void removeUpdate(DocumentEvent e) { apDungTimChung(); }
            public void changedUpdate(DocumentEvent e) { apDungTimChung(); }
        });

        add(phiaTren, BorderLayout.NORTH);
        add(tabMon, BorderLayout.CENTER);
        CauHinhGiaoDien.prepareFrame(this);
    }

    private List<MonHocItem> layMonHocCuaGVTheoLop() {
        List<MonHocItem> dsMon = new ArrayList<>();
        String sql = "SELECT DISTINCT mh.MaMon, mh.TenMon, mh.SoDiemTX " +
                "FROM PhanCong pc " +
                "JOIN MonHoc mh ON mh.MaMon = COALESCE(pc.MaMon, (SELECT MaMon FROM GiaoVien WHERE GV_ID = pc.MaGV)) " +
                "WHERE pc.MaGV = ? AND pc.MaLop = ? AND pc.MaNamHoc = ? " +
                "ORDER BY mh.MaMon";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gvId);
            ps.setInt(2, maLop);
            ps.setString(3, maNamHoc);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                dsMon.add(new MonHocItem(rs.getInt("MaMon"), rs.getString("TenMon"), rs.getInt("SoDiemTX")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dsMon;
    }

    private void apDungTimChung() {
        for (int i = 0; i < tabMon.getTabCount(); i++) {
            Component c = tabMon.getComponentAt(i);
            if (c instanceof BangDiemMon) ((BangDiemMon) c).apDungLoc();
        }
    }
    
    protected void pushUndo(int tabIndex, String maHS, int maMon, Map<String, BigDecimal> oldValues, Map<String, BigDecimal> newValues) {
        if (undoStack.size() >= MAX_UNDO) { undoStack.remove(0); }
        undoStack.push(new EditState(tabIndex, maHS, maMon, oldValues, newValues));
        redoStack.clear();
        for (int i = 0; i < tabMon.getTabCount(); i++) {
            Component c = tabMon.getComponentAt(i);
            if (c instanceof BangDiemMon) { ((BangDiemMon) c).capNhatTrangThaiUndoRedo(); }
        }
    }
    
    protected void performUndo() {
        if (undoStack.isEmpty()) return;
        EditState state = undoStack.pop();
        redoStack.push(state);
        tabMon.setSelectedIndex(state.tabIndex);
        BangDiemMon bang = (BangDiemMon) tabMon.getComponentAt(state.tabIndex);
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : state.oldValues.keySet()) {
                BigDecimal val = state.oldValues.get(key);
                ODiem o = hs.diem.get(key);
                if (o == null) { hs.diem.put(key, new ODiem(null, val)); } else { o.diem = val; }
            }
            bang.tinhTB(hs);
            bang.dangSua = hs;
        }
        bang.giaTriTamThoi.clear();
        bang.giaTriTamThoi.putAll(state.oldValues);
        bang.giaTriBanDau.clear();
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : bang.cotKeys) { ODiem o = hs.diem.get(key); bang.giaTriBanDau.put(key, o != null ? o.diem : null); }
        }
        bang.capNhatDiemTrenModel(state.maHS, state.oldValues);
        bang.capNhatTrangThaiUndoRedo();
        bang.btnLuu.setEnabled(true);
    }
    
    protected void performRedo() {
        if (redoStack.isEmpty()) return;
        EditState state = redoStack.pop();
        undoStack.push(state);
        tabMon.setSelectedIndex(state.tabIndex);
        BangDiemMon bang = (BangDiemMon) tabMon.getComponentAt(state.tabIndex);
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : state.newValues.keySet()) {
                BigDecimal val = state.newValues.get(key);
                ODiem o = hs.diem.get(key);
                if (o == null) { hs.diem.put(key, new ODiem(null, val)); } else { o.diem = val; }
            }
            bang.tinhTB(hs);
            bang.dangSua = hs;
        }
        bang.giaTriTamThoi.clear();
        bang.giaTriTamThoi.putAll(state.newValues);
        bang.giaTriBanDau.clear();
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : bang.cotKeys) { ODiem o = hs.diem.get(key); bang.giaTriBanDau.put(key, o != null ? o.diem : null); }
        }
        bang.capNhatDiemTrenModel(state.maHS, state.newValues);
        bang.capNhatTrangThaiUndoRedo();
        bang.btnLuu.setEnabled(true);
    }

    private static class HangDiem {
        String maHS; String hoTen; String ngaySinh;
        Map<String, ODiem> diem = new LinkedHashMap<>();
        Double trungBinh; Double tbHK1; Double tbHK2;
    }

    private static String xepLoaiTheoTT22(double tb) {
        if (tb >= 9.0) return "Xuất sắc";
        if (tb >= 8.0) return "Giỏi";
        if (tb >= 6.5) return "Khá";
        if (tb >= 5.0) return "Trung bình";
        if (tb >= 3.5) return "Yếu";
        return "Kém";
    }

    private class BangDiemMon extends JPanel {
        private final MonHocItem mon;
        private final List<String> cotKeys;
        private final List<String> tenCot;
        private final DefaultTableModel model;
        private final JTable table;
        private final Map<String, HangDiem> duLieuGoc = new LinkedHashMap<>();
        private final List<HangDiem> dsHien = new ArrayList<>();
        private int dongChon = -1;
        private final Set<Integer> dongChonXuat = new HashSet<>();
        private boolean cheDoXuat = false; private boolean cheDoXuatTatCa = false; private boolean cheDoSua = false;
        private HangDiem dangSua = null;
        private Map<String, BigDecimal> giaTriTamThoi = new LinkedHashMap<>();
        private JButton btnSuaChinh, btnSua, btnUndo, btnRedo, btnLuu, btnThoat, btnNhapExcel, btnXuatExcel, btnXepLoai, btnThoatXuat, btnBoChonTatCa;
        private JComboBox<String> cbHocKi, cbLoai, cbSapXep, cbSapXepTheoLoai;
        private final List<JCheckBox> cotCheckboxes = new ArrayList<>();
        private JLabel lblHuongDan;
        private JPanel nutBanDauPanel, nutSuaPanel, nutCardPanel;
        private Map<String, BigDecimal> giaTriBanDau = new LinkedHashMap<>();
        private JScrollPane khungCuonBang;
        private JPanel bangOverlay;
        private JLabel lblOverlay;

        BangDiemMon(MonHocItem mon) {
            this.mon = mon;
            setLayout(new BorderLayout());
            cotKeys = diemdao.taoCotDiem(mon.soDiemTX);
            tenCot = new ArrayList<>();
            tenCot.add("STT"); tenCot.add("Mã HS"); tenCot.add("Họ tên"); tenCot.add("Ngày sinh");
            for (String k : cotKeys) tenCot.add(diemdao.tenCotHienThi(k));
            tenCot.add("TB HK1"); tenCot.add("TB HK2"); tenCot.add("TB Cả năm");

            model = new DefaultTableModel(tenCot.toArray(new String[0]), 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                    Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                    if (cheDoXuat && !cheDoXuatTatCa && dongChonXuat.contains(row)) {
                        c.setBackground(new Color(255, 255, 0)); c.setForeground(Color.BLACK);
                    } else if (!cheDoXuat && row == dongChon) {
                        c.setBackground(new Color(144, 238, 144)); c.setForeground(Color.BLACK);
                    } else { c.setBackground(Color.WHITE); c.setForeground(Color.BLACK); }
                    if (v instanceof String) {
                        String s = (String) v;
                        if (s.contains("Không đủ") || s.contains("N/A")) {
                            c.setForeground(Color.RED);
                            c.setFont(c.getFont().deriveFont(java.awt.Font.BOLD));
                        }
                    }
                    return c;
                }
            });

            table.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    int dong = table.rowAtPoint(e.getPoint());
                    if (cheDoXuat) {
                        if (!cheDoXuatTatCa && dong >= 0) {
                            if (dongChonXuat.contains(dong)) { dongChonXuat.remove(dong); } else { dongChonXuat.add(dong); }
                            capNhatTrangThaiXuat(); table.repaint();
                        }
                    } else if (cheDoSua) {
                        if (dong >= 0) {
                            if (dongChon == dong) { dongChon = -1; } else { dongChon = dong; }
                            capNhatTrangThaiSua(); table.repaint();
                        }
                    }
                }
            });

            JPanel bangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            for (String k : cotKeys) cotCheckboxes.add(new JCheckBox(diemdao.tenCotHienThi(k), true));
            cotCheckboxes.add(new JCheckBox("TB HK1", true));
            cotCheckboxes.add(new JCheckBox("TB HK2", true));
            cotCheckboxes.add(new JCheckBox("TB Cả năm", true));
            JButton btnChonCot = new JButton("Hiện cột");
            btnChonCot.addActionListener(e -> moDialogChonCot());

            cbHocKi = new JComboBox<>(new String[]{"Tất cả", "HK1", "HK2"});
            cbLoai = new JComboBox<>(new String[]{"Tất cả", "Thường xuyên", "Giữa kì", "Cuối kì"});
            cbSapXep = new JComboBox<>(new String[]{"Cao → thấp", "Thấp → cao"});
            cbSapXepTheoLoai = new JComboBox<>(new String[]{"Không sắp xếp theo loại", "Thường xuyên → Giữa kì → Cuối kì", "Cuối kì → Giữa kì → Thường xuyên"});
            
            JPanel panelLocPhai = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            panelLocPhai.add(new JLabel("Học kì:")); panelLocPhai.add(cbHocKi);
            panelLocPhai.add(new JLabel("Loại:")); panelLocPhai.add(cbLoai);
            panelLocPhai.add(new JLabel("Thứ tự loại:")); panelLocPhai.add(cbSapXepTheoLoai);
            panelLocPhai.add(new JLabel("Sắp xếp:")); panelLocPhai.add(cbSapXep);
            bangLoc.add(btnChonCot); bangLoc.add(panelLocPhai);

            cbHocKi.addActionListener(e -> apDungLoc());
            cbLoai.addActionListener(e -> apDungLoc());
            cbSapXep.addActionListener(e -> apDungLoc());
            cbSapXepTheoLoai.addActionListener(e -> apDungLoc());

            btnNhapExcel = new JButton("Nhập bảng điểm");
            btnNhapExcel.addActionListener(e -> moFormNhapExcel());

            btnSuaChinh = new JButton("Sửa");
            btnSuaChinh.addActionListener(e -> {
                batDauCheDoSua();
                for (int i = 0; i < tabMon.getTabCount(); i++) {
                    Component c = tabMon.getComponentAt(i);
                    if (c instanceof BangDiemMon && c != this) {
                        BangDiemMon ob = (BangDiemMon) c;
                        ob.cheDoSua = true; ob.dongChon = -1; ob.dangSua = null; ob.giaTriTamThoi.clear(); ob.giaTriBanDau.clear();
                        CardLayout cl = (CardLayout) ob.nutCardPanel.getLayout(); cl.show(ob.nutCardPanel, "sua");
                        ob.capNhatTrangThaiSua(); ob.capNhatTrangThaiUndoRedo(); ob.table.repaint();
                    }
                }
            });

            btnXuatExcel = new JButton("Xuất bảng điểm");
            btnXuatExcel.addActionListener(e -> {
                if (cheDoXuat) { xuLyNutXuat(); return; }
                String[] opts = {"Xuất cá nhân", "Xuất tất cả lớp"};
                int chon = JOptionPane.showOptionDialog(this, "Chọn hình thức xuất:", "Xuất bảng điểm",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
                if (chon == 0) {
                    cheDoXuat = true; dongChonXuat.clear();
                    btnXuatExcel.setEnabled(false); btnXuatExcel.setText("Xác nhận");
                    lblHuongDan.setVisible(true); btnThoatXuat.setVisible(true); btnBoChonTatCa.setVisible(true);
                    btnSuaChinh.setVisible(false); btnNhapExcel.setVisible(false); btnXepLoai.setVisible(false);
                    capNhatTrangThaiXuat(); lblHuongDan.setText("Chọn 1 hoặc nhiều học sinh (bấm vào dòng để chọn/bỏ chọn)");
                    table.repaint();
                } else if (chon == 1) {
                    cheDoXuat = true; cheDoXuatTatCa = true; dongChonXuat.clear();
                    for (int i = 0; i < model.getRowCount(); i++) dongChonXuat.add(i);
                    btnXuatExcel.setEnabled(false); btnXuatExcel.setText("Xác nhận");
                    lblHuongDan.setVisible(true); lblHuongDan.setText("Điều chỉnh, sắp xếp lại bảng theo nhu cầu để xuất");
                    btnThoatXuat.setVisible(true); btnBoChonTatCa.setVisible(false);
                    btnSuaChinh.setVisible(false); btnNhapExcel.setVisible(false); btnXepLoai.setVisible(false);
                    capNhatTrangThaiXuat(); table.repaint();
                }
            });

            btnXepLoai = new JButton("Xếp loại");
            btnXepLoai.addActionListener(e -> hienThiXepLoai());
            
            btnSua = new JButton("Sửa"); btnSua.setEnabled(false);
            btnSua.addActionListener(e -> moFormSuaChoHangChon());
            btnUndo = new JButton("Undo"); btnUndo.setEnabled(false);
            btnUndo.addActionListener(e -> performUndo());
            btnRedo = new JButton("Redo"); btnRedo.setEnabled(false);
            btnRedo.addActionListener(e -> performRedo());
            btnLuu = new JButton("Lưu"); btnLuu.setEnabled(false);
            btnLuu.addActionListener(e -> luuThayDoi());
            btnThoat = new JButton("Thoát");
            btnThoat.addActionListener(e -> {
                thoatCheDoSua();
                for (int i = 0; i < tabMon.getTabCount(); i++) {
                    Component c = tabMon.getComponentAt(i);
                    if (c instanceof BangDiemMon && c != this) {
                        BangDiemMon ob = (BangDiemMon) c;
                        ob.cheDoSua = false; ob.dongChon = -1; ob.dangSua = null; ob.giaTriTamThoi.clear(); ob.giaTriBanDau.clear();
                        CardLayout cl = (CardLayout) ob.nutCardPanel.getLayout(); cl.show(ob.nutCardPanel, "banDau");
                        ob.table.repaint();
                    }
                }
            });
            
            lblHuongDan = new JLabel(""); lblHuongDan.setForeground(new Color(180, 80, 0));
            btnThoatXuat = new JButton("Thoát chế độ xuất"); btnThoatXuat.setVisible(false);
            btnThoatXuat.addActionListener(e -> thoatCheDoXuat());
            btnBoChonTatCa = new JButton("Bỏ chọn tất cả"); btnBoChonTatCa.setVisible(false);
            btnBoChonTatCa.addActionListener(e -> { dongChonXuat.clear(); capNhatTrangThaiXuat(); table.repaint(); });
            
            JPanel nutBanDau = new JPanel();
            nutBanDau.add(lblHuongDan); nutBanDau.add(btnSuaChinh); nutBanDau.add(btnNhapExcel); nutBanDau.add(btnXuatExcel);
            nutBanDau.add(btnBoChonTatCa); nutBanDau.add(btnThoatXuat);
            JPanel nutSua = new JPanel();
            nutSua.add(btnSua); nutSua.add(btnUndo); nutSua.add(btnRedo); nutSua.add(btnLuu); nutSua.add(btnThoat);
            nutSua.setVisible(false);
            JPanel nut = new JPanel(new CardLayout());
            nut.add(nutBanDau, "banDau"); nut.add(nutSua, "sua");
            this.nutBanDauPanel = nutBanDau; this.nutSuaPanel = nutSua; this.nutCardPanel = nut;

            lblOverlay = new JLabel("Không tìm thấy dữ liệu", SwingConstants.CENTER);
            lblOverlay.setFont(new java.awt.Font("Arial", java.awt.Font.ITALIC, 18));
            lblOverlay.setForeground(new Color(150, 150, 150));
            bangOverlay = new JPanel(new BorderLayout());
            bangOverlay.add(lblOverlay, BorderLayout.CENTER);
            khungCuonBang = new JScrollPane(table);

            add(bangLoc, BorderLayout.NORTH); add(khungCuonBang, BorderLayout.CENTER); add(nut, BorderLayout.SOUTH);
            taiDuLieuGoc(); apDungLoc();
        }

        private void hienThiXepLoai() {
            List<String> hsList = new ArrayList<>(duLieuGoc.keySet());
            if (hsList.isEmpty()) { JOptionPane.showMessageDialog(this, "Không có dữ liệu học sinh."); return; }
            StringBuilder sb = new StringBuilder();
            sb.append("Xếp loại năm học ").append(maNamHoc).append(" - Lớp ").append(tenLop).append("\n");
            sb.append("Môn: ").append(mon.tenMon).append("\n\n");
            boolean hasEmpty = false;
            for (String maHS : hsList) {
                HangDiem h = duLieuGoc.get(maHS); if (h == null) continue;
                boolean thieu = false;
                for (String key : cotKeys) { ODiem o = h.diem.get(key); if (o == null || o.diem == null) { thieu = true; break; } }
                if (thieu) { hasEmpty = true; sb.append("❌ ").append(h.hoTen).append(" (").append(maHS).append("): thiếu điểm\n"); }
                else {
                    sb.append(h.hoTen).append(" (").append(maHS).append(")");
                    sb.append(" HK1=").append(h.tbHK1 != null ? String.format("%.1f", h.tbHK1) : "N/A");
                    sb.append(" HK2=").append(h.tbHK2 != null ? String.format("%.1f", h.tbHK2) : "N/A");
                    sb.append(" CN=").append(h.trungBinh != null ? String.format("%.1f", h.trungBinh) : "N/A");
                    sb.append(" → ").append(xepLoaiTheoTT22(h.trungBinh != null ? h.trungBinh : 0.0)).append("\n");
                }
            }
            if (!hasEmpty) { sb.insert(sb.indexOf("\n\n") + 2, "Tất cả học sinh đã đủ điểm!\n"); }
            JTextArea txt = new JTextArea(sb.toString(), 20, 50);
            txt.setEditable(false); txt.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(txt), "Kết quả xếp loại", JOptionPane.INFORMATION_MESSAGE);
        }

        // ========== Các phương thức cốt lõi (giống admin) ==========
        private void taiDuLieuGoc() {
            duLieuGoc.clear();
            Map<String, Map<String, ODiem>> loaded = dSvc.loadBangDiemMon(maLop, maNamHoc, mon.maMon, mon.soDiemTX);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (HocSinhLopRow hs : dSvc.getHocSinhTrongLop(maLop, maNamHoc)) {
                HangDiem h = new HangDiem();
                h.maHS = hs.maHS; h.hoTen = hs.hoTen; h.ngaySinh = hs.ngaySinh.format(fmt);
                h.diem = loaded.getOrDefault(hs.maHS, new LinkedHashMap<>());
                for (String k : cotKeys) { if (!h.diem.containsKey(k)) h.diem.put(k, new ODiem(null, null)); }
                tinhTB(h); duLieuGoc.put(h.maHS, h);
            }
        }

        private void tinhTB(HangDiem h) {
            h.tbHK1 = diemsv.tinhTBCongThuc(h.diem, cotKeys, mon.soDiemTX, 1);
            h.tbHK2 = diemsv.tinhTBCongThuc(h.diem, cotKeys, mon.soDiemTX, 2);
            h.trungBinh = diemsv.tinhTBCaNam(h.tbHK1, h.tbHK2);
        }

        private void moDialogChonCot() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chọn cột hiển thị", true);
            dialog.setLayout(new BorderLayout(8, 8));
            JPanel panelChk = new JPanel(); panelChk.setLayout(new BoxLayout(panelChk, BoxLayout.Y_AXIS));
            panelChk.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
            for (JCheckBox chk : cotCheckboxes) panelChk.add(chk);
            dialog.add(new JScrollPane(panelChk), BorderLayout.CENTER);
            JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnChonTatCa = new JButton("Chọn tất cả");
            JButton btnBoTatCa = new JButton("Bỏ chọn tất cả");
            JButton btnDong = new JButton("Áp dụng");
            btnChonTatCa.addActionListener(e -> { for (JCheckBox chk : cotCheckboxes) chk.setSelected(true); });
            btnBoTatCa.addActionListener(e -> { for (JCheckBox chk : cotCheckboxes) chk.setSelected(false); });
            btnDong.addActionListener(e -> { apDungLoc(); dialog.dispose(); });
            nut.add(btnChonTatCa); nut.add(btnBoTatCa); nut.add(btnDong);
            dialog.add(nut, BorderLayout.SOUTH);
            dialog.pack(); dialog.setMinimumSize(new Dimension(220, 280)); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
        }

        private List<String> layCotDaChon() {
            List<String> daChon = new ArrayList<>();
            int soCotDiem = cotKeys.size();
            for (int i = 0; i < soCotDiem; i++) { if (cotCheckboxes.get(i).isSelected()) daChon.add(cotKeys.get(i)); }
            return daChon;
        }

        private void apDungLoc() {
            dsHien.clear();
            String tim = DiemTheoLopGVUI.this.txtTimTenChung != null ? DiemTheoLopGVUI.this.txtTimTenChung.getText().trim() : "";
            boolean batLocTuKhoa = !tim.isEmpty();
            boolean duKyTu = timKiem.boDau(tim).length() >= 2;
            for (HangDiem h : duLieuGoc.values()) {
                if (batLocTuKhoa) { if (!duKyTu) continue; if (!timKiem.khopSearch(h.hoTen, tim) && !timKiem.khopSearch(h.maHS, tim)) continue; }
                dsHien.add(h);
            }
            List<String> cotDaChon = layCotDaChon();
            List<String> cotLoc = new ArrayList<>();
            String hocKiChon = (String) cbHocKi.getSelectedItem();
            String loaiChon = (String) cbLoai.getSelectedItem();
            for (String k : cotDaChon) {
                int hk = Character.getNumericValue(k.charAt(2)); String loai = getLoaiTuKey(k);
                boolean hkPhu = "Tất cả".equals(hocKiChon) || ("HK" + hk).equals(hocKiChon);
                boolean loaiPhu = "Tất cả".equals(loaiChon) || kiemTraLoai(loai, loaiChon);
                if (hkPhu && loaiPhu) cotLoc.add(k);
            }
            int loaiSortIdx = cbSapXepTheoLoai.getSelectedIndex();
            if (loaiSortIdx > 0 && !cotLoc.isEmpty()) {
                cotLoc.sort((k1, k2) -> {
                    int o1 = getLoaiOrder(getLoaiTuKey(k1)), o2 = getLoaiOrder(getLoaiTuKey(k2));
                    return loaiSortIdx == 2 ? o2 - o1 : o1 - o2;
                });
            }
            int sapIdx = cbSapXep.getSelectedIndex();
            if (cotLoc.isEmpty()) { dsHien.sort(Comparator.comparing((HangDiem h) -> h.hoTen)); }
            else if (cotLoc.size() == 1) {
                String key = cotLoc.get(0);
                if (sapIdx == 0) { dsHien.sort(Comparator.comparing((HangDiem h) -> giaTriCot(h, key)).reversed()); }
                else { dsHien.sort(Comparator.comparing((HangDiem h) -> giaTriCot(h, key))); }
            } else {
                if (sapIdx == 0) { dsHien.sort(Comparator.comparing((HangDiem h) -> h.trungBinh == null ? -1.0 : h.trungBinh).reversed()); }
                else { dsHien.sort(Comparator.comparing((HangDiem h) -> h.trungBinh == null ? Double.MAX_VALUE : h.trungBinh)); }
            }
            capNhatCotModel(cotLoc);
            model.setRowCount(0);
            int stt = 1;
            int colTBHK1 = 4 + cotLoc.size();
            int colTBHK2 = colTBHK1 + 1;
            int colTBCaNam = colTBHK1 + 2;
            for (HangDiem h : dsHien) {
                Object[] row = new Object[model.getColumnCount()];
                row[0] = stt++; row[1] = h.maHS; row[2] = h.hoTen; row[3] = h.ngaySinh;
                for (int i = 0; i < cotLoc.size(); i++) { ODiem o = h.diem.get(cotLoc.get(i)); row[4 + i] = (o != null && o.diem != null) ? o.diem : ""; }
                row[colTBHK1] = h.tbHK1 != null ? String.format("%.1f", h.tbHK1) : (h.tbHK1 == null && h.tbHK2 != null ? "Không đủ điều kiện tính" : "");
                row[colTBHK2] = h.tbHK2 != null ? String.format("%.1f", h.tbHK2) : (h.tbHK2 == null && h.tbHK1 != null ? "Không đủ điều kiện tính" : "");
                row[colTBCaNam] = h.trungBinh != null ? String.format("%.1f", h.trungBinh) : (h.trungBinh == null && (h.tbHK1 != null || h.tbHK2 != null) ? "Không đủ điều kiện tính" : "");
                model.addRow(row);
            }
            if (batLocTuKhoa && !duKyTu) { lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm"); khungCuonBang.setViewportView(bangOverlay); }
            else if (model.getRowCount() == 0) { lblOverlay.setText("Không tìm thấy dữ liệu"); khungCuonBang.setViewportView(bangOverlay); }
            else { khungCuonBang.setViewportView(table); SwingUtilities.invokeLater(() -> CauHinhGiaoDien.autoFitTableColumns(table)); }
            table.repaint();
        }
        
        private int getLoaiOrder(String loai) { switch (loai) { case "TX": return 0; case "GK": return 1; case "CK": return 2; default: return 3; } }
        private String getLoaiTuKey(String k) { if (k.contains("_TX_")) return "TX"; if (k.contains("_GK")) return "GK"; if (k.contains("_CK")) return "CK"; return ""; }
        private boolean kiemTraLoai(String loai, String chon) {
            if ("Tất cả".equals(chon)) return true;
            if ("Thường xuyên".equals(chon)) return "TX".equals(loai);
            if ("Giữa kì".equals(chon)) return "GK".equals(loai);
            if ("Cuối kì".equals(chon)) return "CK".equals(loai); return false;
        }

        private void capNhatCotModel(List<String> cotDaChon) {
            List<String> cotMoi = new ArrayList<>();
            cotMoi.add("STT"); cotMoi.add("Mã HS"); cotMoi.add("Họ tên"); cotMoi.add("Ngày sinh");
            for (String k : cotDaChon) cotMoi.add(diemdao.tenCotHienThi(k));
            cotMoi.add("TB HK1"); cotMoi.add("TB HK2"); cotMoi.add("TB Cả năm");
            model.setColumnIdentifiers(cotMoi.toArray());
        }

        private double giaTriCot(HangDiem h, String key) {
            if (key == null) return h.trungBinh != null ? h.trungBinh : -1;
            ODiem o = h.diem.get(key); return (o != null && o.diem != null) ? o.diem.doubleValue() : -1;
        }

        private void capNhatTrangThaiSua() { btnSua.setEnabled(dongChon >= 0 && !cheDoXuat); btnLuu.setEnabled(dangSua != null && !giaTriTamThoi.isEmpty()); lblHuongDan.setText(dongChon >= 0 ? "" : "Chọn 1 dòng để sửa"); }
        
        private void capNhatDiemTrenModel(String maHS, Map<String, BigDecimal> giaTri) {
            List<String> cotDaChon = layCotDaChon();
            String hocKiChon = (String) cbHocKi.getSelectedItem();
            String loaiChon = (String) cbLoai.getSelectedItem();
            for (int r = 0; r < model.getRowCount(); r++) {
                String maHSModel = (String) model.getValueAt(r, 1);
                if (maHSModel != null && maHSModel.equals(maHS)) {
                    int colIdx = 4;
                    for (String key : cotDaChon) {
                        int hk = Character.getNumericValue(key.charAt(2)); String loai = getLoaiTuKey(key);
                        boolean hkPhu = "Tất cả".equals(hocKiChon) || ("HK" + hk).equals(hocKiChon);
                        boolean loaiPhu = "Tất cả".equals(loaiChon) || kiemTraLoai(loai, loaiChon);
                        if (hkPhu && loaiPhu) { BigDecimal val = giaTri.get(key); model.setValueAt(val != null ? val : "", r, colIdx); colIdx++; }
                    }
                    if (duLieuGoc.containsKey(maHS)) {
                        HangDiem h = duLieuGoc.get(maHS);
                        int colTBHK1 = 4 + cotDaChon.size(), colTBHK2 = colTBHK1 + 1, colTBCaNam = colTBHK1 + 2;
                        if (colTBHK1 < model.getColumnCount()) model.setValueAt(h.tbHK1 != null ? String.format("%.1f", h.tbHK1) : (h.tbHK1 == null && h.tbHK2 != null ? "Không đủ điều kiện tính" : ""), r, colTBHK1);
                        if (colTBHK2 < model.getColumnCount()) model.setValueAt(h.tbHK2 != null ? String.format("%.1f", h.tbHK2) : (h.tbHK2 == null && h.tbHK1 != null ? "Không đủ điều kiện tính" : ""), r, colTBHK2);
                        if (colTBCaNam < model.getColumnCount()) model.setValueAt(h.trungBinh != null ? String.format("%.1f", h.trungBinh) : (h.trungBinh == null && (h.tbHK1 != null || h.tbHK2 != null) ? "Không đủ điều kiện tính" : ""), r, colTBCaNam);
                    }
                    break;
                }
            }
            table.repaint(); if (dongChon >= 0) table.scrollRectToVisible(table.getCellRect(dongChon, 0, true));
        }
        
        private void capNhatTrangThaiUndoRedo() { btnUndo.setEnabled(cheDoSua && !undoStack.isEmpty()); btnRedo.setEnabled(cheDoSua && !redoStack.isEmpty()); }
        
        private void batDauCheDoSua() {
            cheDoSua = true; dongChon = -1; dangSua = null; giaTriTamThoi.clear(); giaTriBanDau.clear(); undoStack.clear(); redoStack.clear();
            CardLayout cl = (CardLayout) nutCardPanel.getLayout(); cl.show(nutCardPanel, "sua");
            capNhatTrangThaiSua(); capNhatTrangThaiUndoRedo(); table.repaint();
        }
        
        private void thoatCheDoSua() {
            if (!giaTriTamThoi.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(this, "Bạn có thay đổi chưa lưu. Thoát sẽ mất các thay đổi. Bạn có chắc muốn thoát?", "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
            }
            cheDoSua = false; dongChon = -1; dangSua = null; giaTriTamThoi.clear(); giaTriBanDau.clear();
            taiDuLieuGoc(); apDungLoc();
            CardLayout cl = (CardLayout) nutCardPanel.getLayout(); cl.show(nutCardPanel, "banDau"); table.repaint();
        }
        
        private void luuThayDoi() {
            List<BangDiemMon> cacTabDangSua = new ArrayList<>();
            if (dangSua != null) cacTabDangSua.add(this);
            for (int i = 0; i < tabMon.getTabCount(); i++) {
                Component c = tabMon.getComponentAt(i);
                if (c instanceof BangDiemMon && c != this && ((BangDiemMon) c).dangSua != null) cacTabDangSua.add((BangDiemMon) c);
            }
            if (cacTabDangSua.isEmpty()) { JOptionPane.showMessageDialog(this, "Không có học sinh nào đang được sửa."); return; }
            for (BangDiemMon bang : cacTabDangSua) {
                for (String key : bang.cotKeys) {
                    ODiem o = bang.dangSua.diem.get(key); BigDecimal giaTri = o != null ? o.diem : null;
                    if (giaTri != null) { int maHK = Character.getNumericValue(key.charAt(2)); dSvc.capNhatHoacThemDiem(bang.dangSua.maHS, maLop, bang.mon.maMon, maHK, diemdao.loaiTuKey(key), giaTri, o.id, maNamHoc); }
                }
            }
            for (BangDiemMon bang : cacTabDangSua) { bang.giaTriTamThoi.clear(); bang.giaTriBanDau.clear(); bang.dangSua = null; bang.btnLuu.setEnabled(false); }
            for (int i = 0; i < tabMon.getTabCount(); i++) {
                Component c = tabMon.getComponentAt(i);
                if (c instanceof BangDiemMon) { BangDiemMon bang = (BangDiemMon) c; bang.taiDuLieuGoc(); bang.apDungLoc(); }
            }
            JOptionPane.showMessageDialog(this, "Đã lưu thay đổi thành công!");
        }

        private void moFormSuaChoHangChon() {
            if (dongChon < 0 || dongChon >= dsHien.size()) { JOptionPane.showMessageDialog(this, "Vui lòng chọn một học sinh trong bảng.", "Cảnh báo", JOptionPane.WARNING_MESSAGE); return; }
            HangDiem h = dsHien.get(dongChon);
            if (dangSua != null && !dangSua.maHS.equals(h.maHS)) { giaTriTamThoi.clear(); giaTriBanDau.clear(); dangSua = null; btnLuu.setEnabled(false); }
            else if (dangSua != null && dangSua.maHS.equals(h.maHS)) { giaTriBanDau.clear(); for (String key : cotKeys) { ODiem o = h.diem.get(key); giaTriBanDau.put(key, o != null ? o.diem : null); } giaTriTamThoi.clear(); }
            moFormSua(h);
        }

        private void moFormSua(HangDiem h) {
            if (dangSua == null || !dangSua.maHS.equals(h.maHS)) {
                dangSua = h; giaTriBanDau.clear(); for (String key : cotKeys) { ODiem o = h.diem.get(key); giaTriBanDau.put(key, o != null ? o.diem : null); } giaTriTamThoi.clear();
            }
            JDialog dialog = new JDialog(DiemTheoLopGVUI.this, "Sửa điểm — " + mon.tenMon, Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE); dialog.setLocationRelativeTo(DiemTheoLopGVUI.this);
            dialog.setModalExclusionType(Dialog.ModalExclusionType.TOOLKIT_EXCLUDE);
            List<JTextField> oNhap = new ArrayList<>(); List<String> keysForm = new ArrayList<>();
            JPanel formPanel = new JPanel(); formPanel.setLayout(new GridLayout(0, 2, 8, 6));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            formPanel.add(new JLabel("Mã HS:")); formPanel.add(new JLabel(h.maHS));
            formPanel.add(new JLabel("Họ tên:")); formPanel.add(new JLabel(h.hoTen));
            for (String key : cotKeys) {
                BigDecimal giaTriHienTai = giaTriTamThoi.get(key);
                if (giaTriHienTai == null) { ODiem o = h.diem.get(key); giaTriHienTai = o != null ? o.diem : null; }
                JTextField txt = new JTextField(giaTriHienTai != null ? giaTriHienTai.toPlainString() : "", 8);
                oNhap.add(txt); keysForm.add(key);
                formPanel.add(new JLabel(diemdao.tenCotHienThi(key) + ":")); formPanel.add(txt);
            }
            JScrollPane scrollPane = new JScrollPane(formPanel); scrollPane.setBorder(BorderFactory.createEmptyBorder());
            dialog.add(scrollPane, BorderLayout.CENTER);
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            JButton btnOK = new JButton("OK");
            btnOK.addActionListener(e -> {
                try {
                    Map<String, BigDecimal> newValues = new LinkedHashMap<>();
                    for (int i = 0; i < keysForm.size(); i++) {
                        String key = keysForm.get(i); String raw = oNhap.get(i).getText().trim();
                        BigDecimal giaTri = raw.isEmpty() ? null : new BigDecimal(raw);
                        if (giaTri != null && (giaTri.compareTo(BigDecimal.ZERO) < 0 || giaTri.compareTo(new BigDecimal("10")) > 0)) { JOptionPane.showMessageDialog(dialog, "Điểm từ 0 đến 10.", "Lỗi", JOptionPane.ERROR_MESSAGE); return; }
                        newValues.put(key, giaTri);
                    }
                    boolean coThayDoi = false;
                    for (Map.Entry<String, BigDecimal> entry : newValues.entrySet()) {
                        BigDecimal oldVal = giaTriBanDau.get(entry.getKey());
                        if ((oldVal == null && entry.getValue() != null) || (oldVal != null && !oldVal.equals(entry.getValue()))) { coThayDoi = true; break; }
                    }
                    if (coThayDoi) {
                        giaTriTamThoi.clear(); giaTriTamThoi.putAll(newValues);
                        for (String key : cotKeys) {
                            BigDecimal val = newValues.get(key); ODiem o = h.diem.get(key);
                            if (val != null) { if (o == null) h.diem.put(key, new ODiem(null, val)); else o.diem = val; }
                            else h.diem.put(key, new ODiem(null, null));
                        }
                        tinhTB(h); btnLuu.setEnabled(true);
                        pushUndo(tabMon.getSelectedIndex(), h.maHS, mon.maMon, giaTriBanDau, newValues);
                        capNhatTrangThaiUndoRedo();
                        apDungLoc();
                    }
                    dialog.dispose();
                } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(dialog, "Điểm không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE); }
            });
            dialog.getRootPane().setDefaultButton(btnOK);
            JButton btnHuy = new JButton("Hủy"); btnHuy.addActionListener(e -> dialog.dispose());
            buttonPanel.add(btnOK); buttonPanel.add(btnHuy);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setSize(450, Math.max(300, 150 + cotKeys.size() * 30));
            dialog.setLocationRelativeTo(DiemTheoLopGVUI.this); dialog.setVisible(true);
        }

        private void capNhatTrangThaiXuat() {
            if (dongChonXuat.isEmpty()) {
                lblHuongDan.setText("Bấm vào dòng để chọn học sinh cần xuất"); btnXuatExcel.setText("Xác nhận"); btnXuatExcel.setEnabled(false); btnBoChonTatCa.setEnabled(false);
            } else if (cheDoXuatTatCa) { btnXuatExcel.setText("Xác nhận"); btnXuatExcel.setEnabled(true); btnBoChonTatCa.setEnabled(false); }
            else { lblHuongDan.setText("Đã chọn " + dongChonXuat.size() + " người"); btnXuatExcel.setText("Xác nhận"); btnXuatExcel.setEnabled(true); btnBoChonTatCa.setEnabled(true); }
        }

        private void thoatCheDoXuat() {
            cheDoXuat = false; cheDoXuatTatCa = false; dongChonXuat.clear();
            btnXuatExcel.setEnabled(true); btnXuatExcel.setText("Xuất bảng điểm"); lblHuongDan.setVisible(false);
            btnThoatXuat.setVisible(false); btnBoChonTatCa.setVisible(false);
            btnSuaChinh.setVisible(true); btnNhapExcel.setVisible(true); btnXepLoai.setVisible(true);
            table.repaint(); capNhatTrangThaiSua(); capNhatTrangThaiUndoRedo();
        }

        private void xuLyNutXuat() {
            if (cheDoXuatTatCa) { xuatCaBangHienTai(); thoatCheDoXuat(); return; }
            if (dongChonXuat.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất 1 học sinh để xuất!"); return; }
            xuatCaBangHienTai();
        }

        private void moFormNhapExcel() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Files (*.xlsx, *.xls)", "xlsx", "xls"));
            if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try (FileInputStream fis = new FileInputStream(fileChooser.getSelectedFile()); Workbook workbook = new XSSFWorkbook(fis)) {
                Sheet sheet = workbook.getSheetAt(0);
                int soDongThanhCong = 0;
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i); if (row == null) continue;
                    String maHS = getCellValue(row.getCell(0)); if (maHS == null || maHS.trim().isEmpty()) continue;
                    try {
                        for (int j = 1; j < row.getLastCellNum(); j++) {
                            String tenCot = getCellValue(row.getCell(j)); if (tenCot == null || tenCot.trim().isEmpty()) continue;
                            for (String key : cotKeys) {
                                if (diemdao.tenCotHienThi(key).equalsIgnoreCase(tenCot.trim())) {
                                    String diemStr = getCellValue(row.getCell(j));
                                    if (diemStr != null && !diemStr.trim().isEmpty()) {
                                        BigDecimal diem = new BigDecimal(diemStr.trim());
                                        if (diem.compareTo(BigDecimal.ZERO) >= 0 && diem.compareTo(new BigDecimal("10")) <= 0) {
                                            int maHK = Character.getNumericValue(key.charAt(2));
                                            dSvc.capNhatHoacThemDiem(maHS.trim(), maLop, mon.maMon, maHK, diemdao.loaiTuKey(key), diem, null, maNamHoc);
                                        }
                                    } break;
                                }
                            }
                        }
                        soDongThanhCong++;
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
                JOptionPane.showMessageDialog(this, "Đã nhập " + soDongThanhCong + " dòng thành công!"); taiDuLieuGoc(); apDungLoc();
            } catch (IOException e) { JOptionPane.showMessageDialog(this, "Lỗi đọc file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); }
        }

        private String getCellValue(Cell cell) {
            if (cell == null) return null;
            switch (cell.getCellType()) { case STRING: return cell.getStringCellValue(); case NUMERIC: double d = cell.getNumericCellValue(); return d == (int) d ? String.valueOf((int) d) : String.valueOf(d); case BOOLEAN: return String.valueOf(cell.getBooleanCellValue()); default: return null; }
        }

        private boolean xuatCaBangHienTai() {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("Bang_diem_" + tenLop + "_" + mon.tenMon.replace(" ", "_") + ".xlsx"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
            File file = fc.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".xlsx")) file = new File(file.getAbsolutePath() + ".xlsx");
            try (Workbook wb = new XSSFWorkbook()) {
                Sheet sheet = wb.createSheet("Bảng điểm");
                int colCount = model.getColumnCount();
                Row header = sheet.createRow(0);
                for (int c = 0; c < colCount; c++) header.createCell(c).setCellValue(model.getColumnName(c));
                for (int r = 0; r < model.getRowCount(); r++) {
                    Row row = sheet.createRow(r + 1);
                    for (int c = 0; c < colCount; c++) {
                        Object val = model.getValueAt(r, c);
                        if (val instanceof Number) { row.createCell(c).setCellValue(((Number) val).doubleValue()); }
                        else { row.createCell(c).setCellValue(val != null ? val.toString() : ""); }
                    }
                }
                for (int i = 0; i < colCount; i++) sheet.autoSizeColumn(i);
                try (FileOutputStream fos = new FileOutputStream(file)) { wb.write(fos); }
                JOptionPane.showMessageDialog(this, "Đã xuất file: " + file.getName()); return true;
            } catch (IOException e) { JOptionPane.showMessageDialog(this, "Lỗi xuất: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE); return false; }
        }
    }
}