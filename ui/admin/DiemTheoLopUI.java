package ui.admin;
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
import javax.swing.text.AbstractDocument;
import java.awt.Color;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ui.util.bolocdodai;
import ui.util.timkiem;
import ui.util.UIConfig;

public class DiemTheoLopUI extends JFrame {
    private final int maLop;
    private final String maNamHoc;
    private final String tenLop;
    private final String timHSBanDau;
    private final diemsv dSvc = new diemsv();
    private final JTabbedPane tabMon;
    private JTextField txtTimTenChung;
    
    // Undo/Redo system
    private static class EditState {
        int tabIndex;
        String maHS;
        int maMon;
        Map<String, BigDecimal> oldValues;
        Map<String, BigDecimal> newValues;
        
        EditState(int tabIndex, String maHS, int maMon, Map<String, BigDecimal> oldValues, Map<String, BigDecimal> newValues) {
            this.tabIndex = tabIndex;
            this.maHS = maHS;
            this.maMon = maMon;
            this.oldValues = new LinkedHashMap<>(oldValues);
            this.newValues = new LinkedHashMap<>(newValues);
        }
    }
    
    private final java.util.Stack<EditState> undoStack = new java.util.Stack<>();
    private final java.util.Stack<EditState> redoStack = new java.util.Stack<>();
    private static final int MAX_UNDO = 10;

    public DiemTheoLopUI(int maLop, String tenLop, String maNamHoc) {
        this(maLop, tenLop, maNamHoc, "");
    }

    public DiemTheoLopUI(int maLop, String tenLop, String maNamHoc, String timHSBanDau) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.maNamHoc = maNamHoc;
        this.timHSBanDau = timHSBanDau != null ? timHSBanDau : "";

        setTitle("Điểm — " + tenLop + " (" + maNamHoc + ")");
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
        ((AbstractDocument) txtTimTenChung.getDocument()).setDocumentFilter(new bolocdodai(50));
        if (!this.timHSBanDau.isEmpty()) txtTimTenChung.setText(this.timHSBanDau);
        hangNut.add(txtTimTenChung);
        JButton btnQuayLai = new JButton("← Chọn lớp khác");
        btnQuayLai.addActionListener(e -> dispose());
        hangNut.add(btnQuayLai);
        phiaTren.add(hangNut, BorderLayout.EAST);

        tabMon = new JTabbedPane(JTabbedPane.BOTTOM, JTabbedPane.SCROLL_TAB_LAYOUT);
        for (MonHocItem mon : dSvc.getAllMonHoc()) {
            BangDiemMon bang = new BangDiemMon(mon);
            String nhanTab = mon.tenMon.length() > 22 ? mon.tenMon.substring(0, 20) + "…" : mon.tenMon;
            tabMon.addTab(nhanTab, bang);
            tabMon.setToolTipTextAt(tabMon.getTabCount() - 1, mon.tenMon);
        }

        txtTimTenChung.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungTimChung(); }
            public void removeUpdate(DocumentEvent e) { apDungTimChung(); }
            public void changedUpdate(DocumentEvent e) { apDungTimChung(); }
        });

        add(phiaTren, BorderLayout.NORTH);
        add(tabMon, BorderLayout.CENTER);
        UIConfig.prepareFrame(this);
    }

    private void apDungTimChung() {
        for (int i = 0; i < tabMon.getTabCount(); i++) {
            Component c = tabMon.getComponentAt(i);
            if (c instanceof BangDiemMon) ((BangDiemMon) c).apDungLoc();
        }
    }
    
    protected void pushUndo(int tabIndex, String maHS, int maMon, Map<String, BigDecimal> oldValues, Map<String, BigDecimal> newValues) {
        if (undoStack.size() >= MAX_UNDO) {
            undoStack.remove(0);
        }
        undoStack.push(new EditState(tabIndex, maHS, maMon, oldValues, newValues));
        redoStack.clear();
        
        // Cập nhật trạng thái nút Undo/Redo trong tất cả các tab
        for (int i = 0; i < tabMon.getTabCount(); i++) {
            Component c = tabMon.getComponentAt(i);
            if (c instanceof BangDiemMon) {
                ((BangDiemMon) c).capNhatTrangThaiUndoRedo();
            }
        }
    }
    
    protected void performUndo() {
        if (undoStack.isEmpty()) return;
        EditState state = undoStack.pop();
        redoStack.push(state);
        
        // Switch to the tab being edited
        tabMon.setSelectedIndex(state.tabIndex);
        
        // Restore values
        BangDiemMon bang = (BangDiemMon) tabMon.getComponentAt(state.tabIndex);
        
        String maHSDangChon = state.maHS;
        
        // KHÔNG ghi vào database - chỉ thay đổi tạm thời trên memory
        // Cập nhật h.diem từ oldValues (giữ nguyên ODiem cũ để không mất id)
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : state.oldValues.keySet()) {
                BigDecimal val = state.oldValues.get(key);
                // Giữ nguyên ODiem cũ để bảo toàn id, chỉ thay đổi giá trị
                ODiem o = hs.diem.get(key);
                if (o == null) {
                    hs.diem.put(key, new ODiem(null, val));
                } else {
                    o.diem = val;
                }
            }
            hs.trungBinh = bang.tinhTB(hs);
            bang.dangSua = hs;
        }
        
        // Cập nhật giaTriTamThoi và giaTriBanDau
        bang.giaTriTamThoi.clear();
        bang.giaTriTamThoi.putAll(state.oldValues);
        
        bang.giaTriBanDau.clear();
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : bang.cotKeys) {
                ODiem o = hs.diem.get(key);
                bang.giaTriBanDau.put(key, o != null ? o.diem : null);
            }
        }
        
        // Cập nhật trực tiếp lên model (không sort)
        bang.capNhatDiemTrenModel(maHSDangChon, state.oldValues);
        
        bang.capNhatTrangThaiUndoRedo();
        bang.btnLuu.setEnabled(true);
    }
    
    protected void performRedo() {
        if (redoStack.isEmpty()) return;
        EditState state = redoStack.pop();
        undoStack.push(state);
        
        // Switch to the tab being edited
        tabMon.setSelectedIndex(state.tabIndex);
        
        // Restore values
        BangDiemMon bang = (BangDiemMon) tabMon.getComponentAt(state.tabIndex);
        
        String maHSDangChon = state.maHS;
        
        // KHÔNG ghi vào database - chỉ thay đổi tạm thời trên memory
        // Cập nhật h.diem từ newValues (giữ nguyên ODiem cũ để không mất id)
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : state.newValues.keySet()) {
                BigDecimal val = state.newValues.get(key);
                // Giữ nguyên ODiem cũ để bảo toàn id, chỉ thay đổi giá trị
                ODiem o = hs.diem.get(key);
                if (o == null) {
                    hs.diem.put(key, new ODiem(null, val));
                } else {
                    o.diem = val;
                }
            }
            hs.trungBinh = bang.tinhTB(hs);
            bang.dangSua = hs;
        }
        
        // Cập nhật giaTriTamThoi
        bang.giaTriTamThoi.clear();
        bang.giaTriTamThoi.putAll(state.newValues);
        
        // Cập nhật giaTriBanDau
        bang.giaTriBanDau.clear();
        if (bang.duLieuGoc.containsKey(state.maHS)) {
            HangDiem hs = bang.duLieuGoc.get(state.maHS);
            for (String key : bang.cotKeys) {
                ODiem o = hs.diem.get(key);
                bang.giaTriBanDau.put(key, o != null ? o.diem : null);
            }
        }
        
        // Cập nhật trực tiếp lên model (không sort)
        bang.capNhatDiemTrenModel(maHSDangChon, state.newValues);
        
        bang.capNhatTrangThaiUndoRedo();
        bang.btnLuu.setEnabled(true);
    }

    private static class HangDiem {
        String maHS;
        String hoTen;
        String ngaySinh;
        Map<String, ODiem> diem = new LinkedHashMap<>();
        Double trungBinh;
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
        private boolean cheDoXuat = false;
        private boolean cheDoSua = false;
        private HangDiem dangSua = null; // Học sinh đang sửa (chưa lưu)
        private Map<String, BigDecimal> giaTriTamThoi = new LinkedHashMap<>(); // Giá trị tạm thời khi sửa
        private JButton btnSuaChinh; // Nút Sửa chính (ban đầu)
        private JButton btnSua; // Nút sửa trong chế độ sửa
        private JButton btnUndo;
        private JButton btnRedo;
        private JButton btnLuu;
        private JButton btnThoat;
        private JButton btnNhapExcel;
        private JButton btnXuatExcel;
        private JButton btnThoatXuat;
        private JButton btnBoChonTatCa;
        private JComboBox<String> cbHocKi;
        private JComboBox<String> cbLoai;
        private JComboBox<String> cbSapXep;
        private JComboBox<String> cbSapXepTheoLoai;
        private final List<JCheckBox> cotCheckboxes = new ArrayList<>();
        private JCheckBox chkHienTB;
        private JLabel lblHuongDan;
        private JPanel nutBanDauPanel;
        private JPanel nutSuaPanel;
        private JPanel nutCardPanel;
        private Map<String, BigDecimal> giaTriBanDau = new LinkedHashMap<>(); // Lưu giá trị ban đầu khi bắt đầu sửa
        private JScrollPane khungCuonBang;
        private JPanel bangOverlay;
        private JLabel lblOverlay;

        BangDiemMon(MonHocItem mon) {
            this.mon = mon;
            setLayout(new BorderLayout());
            cotKeys = diemdao.taoCotDiem(mon.soDiemTX);
            tenCot = new ArrayList<>();
            tenCot.add("STT");
            tenCot.add("Mã HS");
            tenCot.add("Họ tên");
            tenCot.add("Ngày sinh");
            for (String k : cotKeys) tenCot.add(diemdao.tenCotHienThi(k));
            tenCot.add("Điểm TB");

            model = new DefaultTableModel(tenCot.toArray(new String[0]), 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            table.getColumnModel().getColumn(0).setPreferredWidth(40);
            table.getColumnModel().getColumn(1).setPreferredWidth(85);
            table.getColumnModel().getColumn(2).setPreferredWidth(150);
            table.getColumnModel().getColumn(3).setPreferredWidth(95);
            for (int i = 4; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(i == table.getColumnCount() - 1 ? 65 : 68);
            }

            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                    Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                    if (cheDoXuat && dongChonXuat.contains(row)) {
                        // Yellow highlight for export selection
                        c.setBackground(new Color(255, 255, 0));
                        c.setForeground(Color.BLACK);
                    } else if (!cheDoXuat && row == dongChon) {
                        // Green highlight for edit selection
                        c.setBackground(new Color(144, 238, 144));
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                    return c;
                }
            });

            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int dong = table.rowAtPoint(e.getPoint());
                    if (cheDoXuat) {
                        // Export mode: toggle selection
                        if (dong >= 0) {
                            if (dongChonXuat.contains(dong)) {
                                dongChonXuat.remove(dong);
                            } else {
                                dongChonXuat.add(dong);
                            }
                            capNhatTrangThaiXuat();
                            table.repaint();
                        }
                    } else if (cheDoSua) {
                        // Edit mode: select/deselect row for editing
                        if (dong >= 0) {
                            if (dongChon == dong) {
                                // Click lại dòng đang chọn -> bỏ chọn
                                dongChon = -1;
                            } else {
                                // Chọn dòng mới
                                dongChon = dong;
                            }
                            capNhatTrangThaiSua();
                            table.repaint();
                        }
                    }
                    // Khi chưa vào chế độ sửa thì không highlight
                }
            });

            JPanel bangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

            for (String k : cotKeys) {
                cotCheckboxes.add(new JCheckBox(diemdao.tenCotHienThi(k), true));
            }

            chkHienTB = new JCheckBox("Điểm TB", true);
            chkHienTB.setEnabled(cotCheckboxes.size() >= 2);

            JButton btnChonCot = new JButton("Hiện cột...");
            btnChonCot.addActionListener(e -> moDialogChonCot());

            cbHocKi = new JComboBox<>(new String[]{"Tất cả", "HK1", "HK2"});
            cbLoai = new JComboBox<>(new String[]{"Tất cả", "Thường xuyên", "Giữa kì", "Cuối kì"});
            cbSapXep = new JComboBox<>(new String[]{"Cao → thấp", "Thấp → cao"});
            cbSapXepTheoLoai = new JComboBox<>(new String[]{"Không sắp xếp theo loại", "Thường xuyên → Giữa kì → Cuối kì", "Cuối kì → Giữa kì → Thường xuyên"});
            
            JPanel panelLocPhai = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            panelLocPhai.add(new JLabel("Học kì:"));
            panelLocPhai.add(cbHocKi);
            panelLocPhai.add(new JLabel("Loại:"));
            panelLocPhai.add(cbLoai);
            panelLocPhai.add(new JLabel("Thứ tự loại:"));
            panelLocPhai.add(cbSapXepTheoLoai);
            panelLocPhai.add(new JLabel("Sắp xếp:"));
            panelLocPhai.add(cbSapXep);
            
            bangLoc.add(btnChonCot);
            bangLoc.add(chkHienTB);
            bangLoc.add(panelLocPhai);

            cbHocKi.addActionListener(e -> apDungLoc());
            cbLoai.addActionListener(e -> apDungLoc());
            cbSapXep.addActionListener(e -> apDungLoc());
            cbSapXepTheoLoai.addActionListener(e -> apDungLoc());
            chkHienTB.addActionListener(e -> apDungLoc());

            // Nút Sửa chính (ban đầu)
            btnSuaChinh = new JButton("Sửa");
            btnSuaChinh.addActionListener(e -> {
                // Vào chế độ sửa ở tab hiện tại
                batDauCheDoSua();
                
                // Vào chế độ sửa ở tất cả các tab khác
                for (int i = 0; i < tabMon.getTabCount(); i++) {
                    Component c = tabMon.getComponentAt(i);
                    if (c instanceof BangDiemMon && c != this) {
                        BangDiemMon otherBang = (BangDiemMon) c;
                        otherBang.cheDoSua = true;
                        otherBang.dongChon = -1;
                        otherBang.dangSua = null;
                        otherBang.giaTriTamThoi.clear();
                        otherBang.giaTriBanDau.clear();
                        
                        CardLayout cl = (CardLayout) otherBang.nutCardPanel.getLayout();
                        cl.show(otherBang.nutCardPanel, "sua");
                        
                        otherBang.capNhatTrangThaiSua();
                        otherBang.capNhatTrangThaiUndoRedo();
                        otherBang.table.repaint();
                    }
                }
            });
            
            btnNhapExcel = new JButton("Nhập Excel");
            btnNhapExcel.addActionListener(e -> moFormNhapExcel());
            
            btnXuatExcel = new JButton("Xuất Excel");
            btnXuatExcel.addActionListener(e -> xuLyNutXuat());
            
            // Các nút trong chế độ sửa
            btnSua = new JButton("Sửa");
            btnSua.setEnabled(false);
            btnSua.addActionListener(e -> moFormSuaChoHangChon());
            
            btnUndo = new JButton("Undo");
            btnUndo.setEnabled(false);
            btnUndo.addActionListener(e -> performUndo());
            
            btnRedo = new JButton("Redo");
            btnRedo.setEnabled(false);
            btnRedo.addActionListener(e -> performRedo());
            
            btnLuu = new JButton("Lưu");
            btnLuu.setEnabled(false);
            btnLuu.addActionListener(e -> luuThayDoi());
            
            btnThoat = new JButton("Thoát");
            btnThoat.addActionListener(e -> {
                // Thoát chế độ sửa ở tab hiện tại
                thoatCheDoSua();
                
                // Thoát chế độ sửa ở tất cả các tab khác
                for (int i = 0; i < tabMon.getTabCount(); i++) {
                    Component c = tabMon.getComponentAt(i);
                    if (c instanceof BangDiemMon && c != this) {
                        BangDiemMon otherBang = (BangDiemMon) c;
                        otherBang.cheDoSua = false;
                        otherBang.dongChon = -1;
                        otherBang.dangSua = null;
                        otherBang.giaTriTamThoi.clear();
                        otherBang.giaTriBanDau.clear();
                        
                        CardLayout cl = (CardLayout) otherBang.nutCardPanel.getLayout();
                        cl.show(otherBang.nutCardPanel, "banDau");
                        
                        otherBang.table.repaint();
                    }
                }
            });
            
            lblHuongDan = new JLabel("Chọn 1 dòng để sửa");
            lblHuongDan.setForeground(new Color(180, 80, 0));
            
            btnThoatXuat = new JButton("Thoát chế độ xuất");
            btnThoatXuat.setVisible(false);
            btnThoatXuat.addActionListener(e -> thoatCheDoXuat());
            
            btnBoChonTatCa = new JButton("Bỏ chọn tất cả");
            btnBoChonTatCa.setVisible(false);
            btnBoChonTatCa.addActionListener(e -> {
                dongChonXuat.clear();
                capNhatTrangThaiXuat();
                table.repaint();
            });
            
            // Panel nút ban đầu
            JPanel nutBanDau = new JPanel();
            nutBanDau.add(btnSuaChinh);
            nutBanDau.add(btnNhapExcel);
            nutBanDau.add(btnXuatExcel);
            nutBanDau.add(btnBoChonTatCa);
            nutBanDau.add(btnThoatXuat);
            
            // Panel nút trong chế độ sửa
            JPanel nutSua = new JPanel();
            nutSua.add(lblHuongDan);
            nutSua.add(btnSua);
            nutSua.add(btnUndo);
            nutSua.add(btnRedo);
            nutSua.add(btnLuu);
            nutSua.add(btnThoat);
            nutSua.setVisible(false);
            
            JPanel nut = new JPanel(new CardLayout());
            nut.add(nutBanDau, "banDau");
            nut.add(nutSua, "sua");
            
            // Lưu reference để chuyển đổi
            this.nutBanDauPanel = nutBanDau;
            this.nutSuaPanel = nutSua;
            this.nutCardPanel = nut;

            lblOverlay = new JLabel("Không tìm thấy dữ liệu", SwingConstants.CENTER);
            lblOverlay.setFont(new java.awt.Font("Arial", java.awt.Font.ITALIC, 18));
            lblOverlay.setForeground(new Color(150, 150, 150));
            bangOverlay = new JPanel(new BorderLayout());
            bangOverlay.add(lblOverlay, BorderLayout.CENTER);
            khungCuonBang = new JScrollPane(table);

            add(bangLoc, BorderLayout.NORTH);
            add(khungCuonBang, BorderLayout.CENTER);
            add(nut, BorderLayout.SOUTH);
            
            taiDuLieuGoc();
            apDungLoc();
        }

        private void taiDuLieuGoc() {
            duLieuGoc.clear();
            Map<String, Map<String, ODiem>> loaded = dSvc.loadBangDiemMon(maLop, maNamHoc, mon.maMon, mon.soDiemTX);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (HocSinhLopRow hs : dSvc.getHocSinhTrongLop(maLop, maNamHoc)) {
                HangDiem h = new HangDiem();
                h.maHS = hs.maHS;
                h.hoTen = hs.hoTen;
                h.ngaySinh = hs.ngaySinh.format(fmt);
                h.diem = loaded.getOrDefault(hs.maHS, new LinkedHashMap<>());
                for (String k : cotKeys) {
                    if (!h.diem.containsKey(k)) h.diem.put(k, new ODiem(null, null));
                }
                h.trungBinh = tinhTB(h);
                duLieuGoc.put(h.maHS, h);
            }
        }

        private Double tinhTB(HangDiem h) {
            double tong = 0;
            int n = 0;
            for (String k : cotKeys) {
                ODiem o = h.diem.get(k);
                if (o != null && o.diem != null) {
                    tong += o.diem.doubleValue();
                    n++;
                }
            }
            if (n == 0) return null;
            return Math.round(tong / n * 10.0) / 10.0;
        }

        private void moDialogChonCot() {
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chọn cột hiển thị", true);
            dialog.setLayout(new BorderLayout(8, 8));
            JPanel panelChk = new JPanel();
            panelChk.setLayout(new BoxLayout(panelChk, BoxLayout.Y_AXIS));
            panelChk.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
            for (JCheckBox chk : cotCheckboxes) {
                panelChk.add(chk);
            }
            dialog.add(new JScrollPane(panelChk), BorderLayout.CENTER);
            JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnChonTatCa = new JButton("Chọn tất cả");
            JButton btnBoTatCa = new JButton("Bỏ chọn tất cả");
            JButton btnDong = new JButton("Áp dụng");
            btnChonTatCa.addActionListener(e -> {
                for (JCheckBox chk : cotCheckboxes) chk.setSelected(true);
            });
            btnBoTatCa.addActionListener(e -> {
                for (JCheckBox chk : cotCheckboxes) chk.setSelected(false);
            });
            btnDong.addActionListener(e -> {
                capNhatTrangThaiCot();
                apDungLoc();
                dialog.dispose();
            });
            nut.add(btnChonTatCa);
            nut.add(btnBoTatCa);
            nut.add(btnDong);
            dialog.add(nut, BorderLayout.SOUTH);
            dialog.pack();
            dialog.setMinimumSize(new Dimension(220, 280));
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }

        private List<String> layCotDaChon() {
            List<String> daChon = new ArrayList<>();
            for (int i = 0; i < cotCheckboxes.size(); i++) {
                if (cotCheckboxes.get(i).isSelected()) {
                    daChon.add(cotKeys.get(i));
                }
            }
            return daChon;
        }

        private void capNhatTrangThaiCot() {
            int dem = 0;
            for (JCheckBox chk : cotCheckboxes) {
                if (chk.isSelected()) dem++;
            }
            chkHienTB.setEnabled(dem >= 2);
            if (!chkHienTB.isEnabled()) chkHienTB.setSelected(false);
        }

        private void apDungLoc() {
            dsHien.clear();
            String tim = DiemTheoLopUI.this.txtTimTenChung != null ? DiemTheoLopUI.this.txtTimTenChung.getText().trim() : "";
            boolean batLocTuKhoa = !tim.isEmpty();
            boolean duKyTu = timkiem.boDau(tim).length() >= 2;
            for (HangDiem h : duLieuGoc.values()) {
                if (batLocTuKhoa) {
                    if (!duKyTu) continue;
                    if (!timkiem.khopSearch(h.hoTen, tim) && !timkiem.khopSearch(h.maHS, tim)) continue;
                }
                dsHien.add(h);
            }

            List<String> cotDaChon = layCotDaChon();
            
            // Lọc cột theo học kì và loại - chỉ hiện cột phù hợp với bộ lọc
            List<String> cotLoc = new ArrayList<>();
            String hocKiChon = (String) cbHocKi.getSelectedItem();
            String loaiChon = (String) cbLoai.getSelectedItem();
            
            for (String k : cotDaChon) {
                int hk = Character.getNumericValue(k.charAt(2));
                String loai = getLoaiTuKey(k);
                boolean hkPhu = "Tất cả".equals(hocKiChon) || ("HK" + hk).equals(hocKiChon);
                boolean loaiPhu = "Tất cả".equals(loaiChon) || kiemTraLoai(loai, loaiChon);
                if (hkPhu && loaiPhu) {
                    cotLoc.add(k);
                }
            }
            
            // Cập nhật trạng thái checkbox Điểm TB - chỉ enabled khi có 2 cột trở lên
            capNhatTrangThaiCot();
            
            // Sắp xếp theo thứ tự loại (nếu được chọn)
            int loaiSortIdx = cbSapXepTheoLoai.getSelectedIndex();
            if (loaiSortIdx > 0 && !cotLoc.isEmpty()) {
                cotLoc.sort((k1, k2) -> {
                    String loai1 = getLoaiTuKey(k1);
                    String loai2 = getLoaiTuKey(k2);
                    int order1 = getLoaiOrder(loai1);
                    int order2 = getLoaiOrder(loai2);
                    if (loaiSortIdx == 2) {
                        // Đảo ngược: Cuối kì → Giữa kì → Thường xuyên
                        return order2 - order1;
                    } else {
                        // Thường xuyên → Giữa kì → Cuối kì
                        return order1 - order2;
                    }
                });
            }
            
            // Sắp xếp học sinh
            int sapIdx = cbSapXep.getSelectedIndex();
            if (cotLoc.isEmpty()) {
                dsHien.sort(Comparator.comparing((HangDiem h) -> h.hoTen));
            } else if (cotLoc.size() == 1) {
                // 1 cột: sắp xếp theo cột đó
                String key = cotLoc.get(0);
                if (sapIdx == 0) {
                    dsHien.sort(Comparator.comparing((HangDiem h) -> giaTriCot(h, key)).reversed());
                } else {
                    dsHien.sort(Comparator.comparing((HangDiem h) -> giaTriCot(h, key)));
                }
            } else {
                // 2 cột trở lên: sắp xếp theo trung bình
                if (sapIdx == 0) {
                    dsHien.sort(Comparator.comparing((HangDiem h) -> h.trungBinh == null ? -1.0 : h.trungBinh).reversed());
                } else {
                    dsHien.sort(Comparator.comparing((HangDiem h) -> h.trungBinh == null ? Double.MAX_VALUE : h.trungBinh));
                }
            }

            capNhatCotModel(cotLoc);
            model.setRowCount(0);
            int stt = 1;
            for (HangDiem h : dsHien) {
                Object[] row = new Object[model.getColumnCount()];
                row[0] = stt++;
                row[1] = h.maHS;
                row[2] = h.hoTen;
                row[3] = h.ngaySinh;
                for (int i = 0; i < cotLoc.size(); i++) {
                    ODiem o = h.diem.get(cotLoc.get(i));
                    row[4 + i] = (o != null && o.diem != null) ? o.diem : "";
                }
                if (chkHienTB.isSelected()) {
                    row[model.getColumnCount() - 1] = h.trungBinh != null ? String.format("%.1f", h.trungBinh) : "";
                }
                model.addRow(row);
            }

            if (batLocTuKhoa && !duKyTu) {
                lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm");
                khungCuonBang.setViewportView(bangOverlay);
            } else if (model.getRowCount() == 0) {
                lblOverlay.setText("Không tìm thấy dữ liệu");
                khungCuonBang.setViewportView(bangOverlay);
            } else {
                khungCuonBang.setViewportView(table);
            }
            table.repaint();
        }
        
        private int getLoaiOrder(String loai) {
            switch (loai) {
                case "TX": return 0;
                case "GK": return 1;
                case "CK": return 2;
                default: return 3;
            }
        }
        
        private String getLoaiTuKey(String k) {
            if (k.contains("_TX_")) return "TX";
            if (k.contains("_GK")) return "GK";
            if (k.contains("_CK")) return "CK";
            return "";
        }
        
        private boolean kiemTraLoai(String loai, String chon) {
            if ("Tất cả".equals(chon)) return true;
            if ("Thường xuyên".equals(chon)) return "TX".equals(loai);
            if ("Giữa kì".equals(chon)) return "GK".equals(loai);
            if ("Cuối kì".equals(chon)) return "CK".equals(loai);
            return false;
        }

        private void capNhatCotModel(List<String> cotDaChon) {
            List<String> cotMoi = new ArrayList<>();
            cotMoi.add("STT");
            cotMoi.add("Mã HS");
            cotMoi.add("Họ tên");
            cotMoi.add("Ngày sinh");
            for (String k : cotDaChon) {
                cotMoi.add(diemdao.tenCotHienThi(k));
            }
            if (chkHienTB.isSelected()) {
                cotMoi.add("Điểm TB");
            }
            
            model.setColumnIdentifiers(cotMoi.toArray());
            table.getColumnModel().getColumn(0).setPreferredWidth(40);
            table.getColumnModel().getColumn(1).setPreferredWidth(85);
            table.getColumnModel().getColumn(2).setPreferredWidth(150);
            table.getColumnModel().getColumn(3).setPreferredWidth(95);
            for (int i = 4; i < table.getColumnCount(); i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(68);
            }
        }

        private String timKeyTuNhan(String nhan) {
            if (nhan == null || "Tất cả".equals(nhan)) return null;
            for (String k : cotKeys) {
                if (diemdao.tenCotHienThi(k).equals(nhan)) return k;
            }
            return null;
        }

        private double giaTriCot(HangDiem h, String key) {
            if (key == null) return h.trungBinh != null ? h.trungBinh : -1;
            ODiem o = h.diem.get(key);
            return (o != null && o.diem != null) ? o.diem.doubleValue() : -1;
        }

        private void capNhatTrangThaiSua() {
            // Update button states based on selection
            btnSua.setEnabled(dongChon >= 0 && !cheDoXuat);
            btnLuu.setEnabled(dangSua != null && !giaTriTamThoi.isEmpty());
            
            // Cập nhật label hướng dẫn
            if (dongChon >= 0) {
                lblHuongDan.setText("");
            } else {
                lblHuongDan.setText("Chọn 1 dòng để sửa");
            }
        }
        
        private void capNhatDiemTrenModel(String maHS, Map<String, BigDecimal> giaTri) {
            // Cập nhật trực tiếp lên model của bảng để hiển thị mà KHÔNG sort lại
            List<String> cotDaChon = layCotDaChon();
            String hocKiChon = (String) cbHocKi.getSelectedItem();
            String loaiChon = (String) cbLoai.getSelectedItem();
            
            // Tìm dòng trong model tương ứng với học sinh này
            for (int r = 0; r < model.getRowCount(); r++) {
                String maHSModel = (String) model.getValueAt(r, 1);
                if (maHSModel != null && maHSModel.equals(maHS)) {
                    // Cập nhật điểm trên model
                    int colIdx = 4;
                    for (String key : cotDaChon) {
                        int hk = Character.getNumericValue(key.charAt(2));
                        String loai = getLoaiTuKey(key);
                        boolean hkPhu = "Tất cả".equals(hocKiChon) || ("HK" + hk).equals(hocKiChon);
                        boolean loaiPhu = "Tất cả".equals(loaiChon) || kiemTraLoai(loai, loaiChon);
                        if (hkPhu && loaiPhu) {
                            BigDecimal val = giaTri.get(key);
                            model.setValueAt(val != null ? val : "", r, colIdx);
                            colIdx++;
                        }
                    }
                    // Cập nhật điểm TB nếu đang hiện
                    if (chkHienTB.isSelected() && duLieuGoc.containsKey(maHS)) {
                        Double tb = duLieuGoc.get(maHS).trungBinh;
                        model.setValueAt(tb != null ? String.format("%.1f", tb) : "", r, model.getColumnCount() - 1);
                    }
                    break;
                }
            }
            table.repaint();
            
            // Cuộn bảng đến dòng đang chọn
            if (dongChon >= 0) {
                table.scrollRectToVisible(table.getCellRect(dongChon, 0, true));
            }
        }
        
        private void capNhatTrangThaiUndoRedo() {
            // Undo enabled khi có lịch sử undo và đang trong chế độ sửa
            btnUndo.setEnabled(cheDoSua && !undoStack.isEmpty());
            // Redo enabled khi có lịch sử redo và đang trong chế độ sửa
            btnRedo.setEnabled(cheDoSua && !redoStack.isEmpty());
        }
        
        private void batDauCheDoSua() {
            cheDoSua = true;
            dongChon = -1;
            dangSua = null;
            giaTriTamThoi.clear();
            giaTriBanDau.clear();
            undoStack.clear();
            redoStack.clear();
            
            // Chuyển sang panel nút sửa
            CardLayout cl = (CardLayout) nutCardPanel.getLayout();
            cl.show(nutCardPanel, "sua");
            
            capNhatTrangThaiSua();
            capNhatTrangThaiUndoRedo();
            table.repaint();
        }
        
        private void thoatCheDoSua() {
            // Hỏi xác nhận nếu có thay đổi chưa lưu
            if (!giaTriTamThoi.isEmpty()) {
                int choice = JOptionPane.showConfirmDialog(this, 
                    "Bạn có thay đổi chưa lưu. Thoát sẽ mất các thay đổi. Bạn có chắc muốn thoát?",
                    "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) return;
            }
            
            // Khôi phục dữ liệu gốc
            cheDoSua = false;
            dongChon = -1;
            dangSua = null;
            giaTriTamThoi.clear();
            giaTriBanDau.clear();
            
            // Không cần enable lại tabMon vì không disable
            // tabMon.setEnabled(true); // Bỏ dòng này
            
            // Reload data từ database
            taiDuLieuGoc();
            apDungLoc();
            
            // Chuyển về panel nút ban đầu
            CardLayout cl = (CardLayout) nutCardPanel.getLayout();
            cl.show(nutCardPanel, "banDau");
            
            table.repaint();
        }
        
        private void luuThayDoi() {
            // Thu thập tất cả các tab đang có học sinh được sửa (dù giaTriTamThoi rỗng sau undo)
            List<BangDiemMon> cacTabDangSua = new ArrayList<>();
            
            if (dangSua != null) {
                cacTabDangSua.add(this);
            }
            
            for (int i = 0; i < tabMon.getTabCount(); i++) {
                Component c = tabMon.getComponentAt(i);
                if (c instanceof BangDiemMon && c != this) {
                    BangDiemMon otherBang = (BangDiemMon) c;
                    if (otherBang.dangSua != null) {
                        cacTabDangSua.add(otherBang);
                    }
                }
            }
            
            if (cacTabDangSua.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Không có học sinh nào đang được sửa.");
                return;
            }
            
            // Lưu từ h.diem (giá trị hiện tại trên memory) vào database
            for (BangDiemMon bang : cacTabDangSua) {
                String maHSLuu = bang.dangSua.maHS;
                int maMonLuu = bang.mon.maMon;
                
                for (String key : bang.cotKeys) {
                    ODiem o = bang.dangSua.diem.get(key);
                    BigDecimal giaTri = o != null ? o.diem : null;
                    if (giaTri != null) {
                        int maHK = Character.getNumericValue(key.charAt(2));
                    dSvc.capNhatHoacThemDiem(maHSLuu, maMonLuu, maHK, diemdao.loaiTuKey(key), giaTri, o.id);
                }
            }
            }
            
            // Reset trạng thái sửa - nhưng GIỮ lại undo/redo stack để vẫn undo/redo được sau lưu
            for (BangDiemMon bang : cacTabDangSua) {
                bang.giaTriTamThoi.clear();
                bang.giaTriBanDau.clear();
                bang.dangSua = null;
                bang.btnLuu.setEnabled(false);
            }
            
            // Reload data từ database để cập nhật thay đổi ở tất cả các tab
            for (int i = 0; i < tabMon.getTabCount(); i++) {
                Component c = tabMon.getComponentAt(i);
                if (c instanceof BangDiemMon) {
                    BangDiemMon bang = (BangDiemMon) c;
                    bang.taiDuLieuGoc();
                    bang.apDungLoc();
                }
            }
            
            JOptionPane.showMessageDialog(this, "Đã lưu thay đổi thành công!");
        }

        private void moFormSuaChoHangChon() {
            if (dongChon < 0 || dongChon >= dsHien.size()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một học sinh trong bảng.", 
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            HangDiem h = dsHien.get(dongChon);
            int tabIndex = tabMon.getSelectedIndex();
            
            // Nếu đang sửa một học sinh khác, cần clear trạng thái cũ
            if (dangSua != null && !dangSua.maHS.equals(h.maHS)) {
                // Clear trạng thái sửa cũ
                giaTriTamThoi.clear();
                giaTriBanDau.clear();
                dangSua = null;
                btnLuu.setEnabled(false);
            } else if (dangSua != null && dangSua.maHS.equals(h.maHS)) {
                // Đang sửa cùng một học sinh - cập nhật giaTriBanDau từ dữ liệu hiện tại
                // (sau undo/redo, dữ liệu đã thay đổi)
                giaTriBanDau.clear();
                for (String key : cotKeys) {
                    ODiem o = h.diem.get(key);
                    giaTriBanDau.put(key, o != null ? o.diem : null);
                }
                // Clear giaTriTamThoi để bắt đầu sửa mới
                giaTriTamThoi.clear();
            }
            
            moFormSua(h, tabIndex);
        }

        private void moFormSua(HangDiem h, int tabIndexParam) {
            // Nếu đây là lần đầu sửa học sinh này, lưu giá trị ban đầu
            if (dangSua == null || !dangSua.maHS.equals(h.maHS)) {
                dangSua = h;
                giaTriBanDau.clear();
                for (String key : cotKeys) {
                    ODiem o = h.diem.get(key);
                    // Lưu giá trị thực tế từ h.diem, không phải từ giaTriTamThoi
                    giaTriBanDau.put(key, o != null ? o.diem : null);
                }
                // Clear giaTriTamThoi vì đang sửa học sinh mới
                giaTriTamThoi.clear();
            }
            
            // Create modal dialog
            JDialog dialog = new JDialog(DiemTheoLopUI.this, "Sửa điểm — " + mon.tenMon, Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setLocationRelativeTo(DiemTheoLopUI.this);
            dialog.setModalExclusionType(Dialog.ModalExclusionType.TOOLKIT_EXCLUDE);
            
            // Form fields
            List<JTextField> oNhap = new ArrayList<>();
            List<String> keysForm = new ArrayList<>();
            
            // Build form content
            JPanel formPanel = new JPanel();
            formPanel.setLayout(new GridLayout(0, 2, 8, 6));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            formPanel.add(new JLabel("Mã HS:"));
            formPanel.add(new JLabel(h.maHS));
            formPanel.add(new JLabel("Họ tên:"));
            formPanel.add(new JLabel(h.hoTen));
            
            for (String key : cotKeys) {
                // Lấy giá trị hiện tại (có thể là giá trị tạm thời đã sửa)
                BigDecimal giaTriHienTai = giaTriTamThoi.get(key);
                if (giaTriHienTai == null) {
                    ODiem o = h.diem.get(key);
                    giaTriHienTai = o != null ? o.diem : null;
                }
                String val = giaTriHienTai != null ? giaTriHienTai.toPlainString() : "";
                
                JTextField txt = new JTextField(val, 8);
                oNhap.add(txt);
                keysForm.add(key);
                formPanel.add(new JLabel(diemdao.tenCotHienThi(key) + ":"));
                formPanel.add(txt);
            }
            
            JScrollPane scrollPane = new JScrollPane(formPanel);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            dialog.add(scrollPane, BorderLayout.CENTER);
            
            // Button panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            
            JButton btnOK = new JButton("OK");
            btnOK.addActionListener(e -> {
                try {
                    // Lưu giá trị mới từ form
                    Map<String, BigDecimal> newValues = new LinkedHashMap<>();
                    for (int i = 0; i < keysForm.size(); i++) {
                        String key = keysForm.get(i);
                        String raw = oNhap.get(i).getText().trim();
                        BigDecimal giaTri = raw.isEmpty() ? null : new BigDecimal(raw);
                        
                        if (giaTri != null && (giaTri.compareTo(BigDecimal.ZERO) < 0 || giaTri.compareTo(new BigDecimal("10")) > 0)) {
                            JOptionPane.showMessageDialog(dialog, "Điểm từ 0 đến 10.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        newValues.put(key, giaTri);
                    }
                    
                    // Kiểm tra xem có thay đổi không
                    boolean coThayDoi = false;
                    for (Map.Entry<String, BigDecimal> entry : newValues.entrySet()) {
                        String key = entry.getKey();
                        BigDecimal newVal = entry.getValue();
                        BigDecimal oldVal = giaTriBanDau.get(key);
                        if ((oldVal == null && newVal != null) || (oldVal != null && !oldVal.equals(newVal))) {
                            coThayDoi = true;
                            break;
                        }
                    }
                    
                    if (coThayDoi) {
                        // Lưu giá trị tạm thời
                        giaTriTamThoi.clear();
                        giaTriTamThoi.putAll(newValues);
                        
                        // Cập nhật dữ liệu hiển thị tạm thời (giữ ODiem cũ để không mất id)
                        for (String key : cotKeys) {
                            BigDecimal val = newValues.get(key);
                            ODiem o = h.diem.get(key);
                            if (val != null) {
                                if (o == null) {
                                    h.diem.put(key, new ODiem(null, val));
                                } else {
                                    o.diem = val;
                                }
                            } else {
                                h.diem.put(key, new ODiem(null, null));
                            }
                        }
                        h.trungBinh = tinhTB(h);
                        
                        // Enable nút Lưu
                        btnLuu.setEnabled(true);
                        
                        // Push undo history cho thay đổi tạm thời
                        pushUndo(tabMon.getSelectedIndex(), h.maHS, mon.maMon, giaTriBanDau, newValues);
                        capNhatTrangThaiUndoRedo();
                        
                        // Cập nhật trực tiếp lên model của bảng để hiển thị mà KHÔNG sort lại
                        List<String> cotDaChon = layCotDaChon();
                        String hocKiChon = (String) cbHocKi.getSelectedItem();
                        String loaiChon = (String) cbLoai.getSelectedItem();
                        
                        // Tìm dòng trong model tương ứng với học sinh này
                        for (int r = 0; r < model.getRowCount(); r++) {
                            String maHSModel = (String) model.getValueAt(r, 1);
                            if (maHSModel != null && maHSModel.equals(h.maHS)) {
                                // Cập nhật điểm trên model
                                int colIdx = 4;
                                for (String key : cotDaChon) {
                                    int hk = Character.getNumericValue(key.charAt(2));
                                    String loai = getLoaiTuKey(key);
                                    boolean hkPhu = "Tất cả".equals(hocKiChon) || ("HK" + hk).equals(hocKiChon);
                                    boolean loaiPhu = "Tất cả".equals(loaiChon) || kiemTraLoai(loai, loaiChon);
                                    if (hkPhu && loaiPhu) {
                                        BigDecimal val = newValues.get(key);
                                        model.setValueAt(val != null ? val : "", r, colIdx);
                                        colIdx++;
                                    }
                                }
                                // Cập nhật điểm TB nếu đang hiện
                                if (chkHienTB.isSelected()) {
                                    model.setValueAt(h.trungBinh != null ? String.format("%.1f", h.trungBinh) : "", r, model.getColumnCount() - 1);
                                }
                                break;
                            }
                        }
                        table.repaint();
                        
                        // Cuộn bảng đến dòng đang chọn để user thấy
                        if (dongChon >= 0) {
                            table.scrollRectToVisible(table.getCellRect(dongChon, 0, true));
                        }
                    }
                    
                    dialog.dispose();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Điểm không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            // Enter key support
            dialog.getRootPane().setDefaultButton(btnOK);
            
            JButton btnHuy = new JButton("Hủy");
            btnHuy.addActionListener(e -> dialog.dispose());
            
            buttonPanel.add(btnOK);
            buttonPanel.add(btnHuy);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            
            dialog.setSize(450, Math.max(300, 150 + cotKeys.size() * 30));
            dialog.setLocationRelativeTo(DiemTheoLopUI.this);
            dialog.setVisible(true);
        }

        private void moFormNhapExcel() {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Files (*.xlsx, *.xls)", "xlsx", "xls"));
            if (fileChooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
            
            File file = fileChooser.getSelectedFile();
            try (FileInputStream fis = new FileInputStream(file);
                 Workbook workbook = new XSSFWorkbook(fis)) {
                
                Sheet sheet = workbook.getSheetAt(0);
                int soDongDaNhap = 0;
                int soDongThanhCong = 0;
                
                // Skip header row
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;
                    
                    String maHS = getCellValue(row.getCell(0));
                    if (maHS == null || maHS.trim().isEmpty()) continue;
                    
                    soDongDaNhap++;
                    try {
                        // Iterate through all columns starting from column 1 (index 1)
                        for (int j = 1; j < row.getLastCellNum(); j++) {
                            String tenCot = getCellValue(row.getCell(j));
                            if (tenCot == null || tenCot.trim().isEmpty()) continue;
                            
                            // Find matching key in cotKeys
                            for (String key : cotKeys) {
                                if (diemdao.tenCotHienThi(key).equalsIgnoreCase(tenCot.trim())) {
                                    String diemStr = getCellValue(row.getCell(j));
                                    if (diemStr != null && !diemStr.trim().isEmpty()) {
                                        BigDecimal diem = new BigDecimal(diemStr.trim());
                                        if (diem.compareTo(BigDecimal.ZERO) >= 0 && diem.compareTo(new BigDecimal("10")) <= 0) {
                                            int maHK = Character.getNumericValue(key.charAt(2));
                                            dSvc.capNhatHoacThemDiem(maHS.trim(), mon.maMon, maHK, diemdao.loaiTuKey(key), diem, null);
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                        soDongThanhCong++;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Đã nhập " + soDongThanhCong + "/" + soDongDaNhap + " dòng thành công!", 
                    "Kết quả nhập", JOptionPane.INFORMATION_MESSAGE);
                taiDuLieuGoc();
                apDungLoc();
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Lỗi đọc file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

        private String getCellValue(Cell cell) {
            if (cell == null) return null;
            switch (cell.getCellType()) {
                case STRING: return cell.getStringCellValue();
                case NUMERIC: 
                    double d = cell.getNumericCellValue();
                    if (d == (int) d) return String.valueOf((int) d);
                    return String.valueOf(d);
                case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
                default: return null;
            }
        }

        private void xuLyNutXuat() {
            if (!cheDoXuat) {
                // Enter export mode
                cheDoXuat = true;
                dongChonXuat.clear();
                btnNhapExcel.setEnabled(false);
                btnXuatExcel.setText("Xác nhận xuất");
                lblHuongDan.setVisible(true);
                btnThoatXuat.setVisible(true);
                btnBoChonTatCa.setVisible(true);
                capNhatTrangThaiXuat();
                table.repaint();
            } else {
                // Confirm export
                if (dongChonXuat.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất 1 học sinh để xuất!");
                    return;
                }
                
                List<Integer> selectedRows = new ArrayList<>(dongChonXuat);
                if (selectedRows.size() == 1) {
                    // Single student: show subject/type selection dialog
                    moDialogXuatRiengLe(selectedRows.get(0));
                } else {
                    // Multiple students: ask for export type
                    String[] options = {"Xuất chung 1 file", "Xuất riêng lẻ từng file"};
                    int choice = JOptionPane.showOptionDialog(this,
                        "Bạn đã chọn " + selectedRows.size() + " học sinh. Chọn cách xuất:",
                        "Chọn cách xuất",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]);
                    
                    if (choice == 0) {
                        xuatChung1File(selectedRows);
                    } else {
                        xuatRiengLeTungFile(selectedRows);
                    }
                }
                thoatCheDoXuat();
            }
        }

        private void capNhatTrangThaiXuat() {
            if (dongChonXuat.isEmpty()) {
                lblHuongDan.setText("Bấm vào các dòng trong bảng để chọn học sinh cần xuất");
                btnXuatExcel.setText("Xác nhận xuất");
                btnXuatExcel.setEnabled(false);
                btnBoChonTatCa.setEnabled(false);
            } else {
                lblHuongDan.setText("Đã chọn " + dongChonXuat.size() + " dòng — bấm \"Xác nhận xuất\" hoặc \"Thoát chế độ xuất\"");
                btnXuatExcel.setText("Xác nhận xuất");
                btnXuatExcel.setEnabled(true);
                btnBoChonTatCa.setEnabled(true);
            }
        }

        private void thoatCheDoXuat() {
            cheDoXuat = false;
            dongChonXuat.clear();
            btnNhapExcel.setEnabled(true);
            btnXuatExcel.setText("Xuất Excel");
            btnXuatExcel.setEnabled(true);
            lblHuongDan.setVisible(false);
            btnThoatXuat.setVisible(false);
            btnBoChonTatCa.setVisible(false);
            table.repaint();
            capNhatTrangThaiSua();
            capNhatTrangThaiUndoRedo();
        }

        private void moDialogXuatRiengLe(int rowIndex) {
            HangDiem h = dsHien.get(rowIndex);
            
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                "Xuất bảng điểm - " + h.hoTen, true);
            dialog.setLayout(new BorderLayout(8, 8));
            
            // Create matrix panel: columns = subjects, rows = grade types (TX, GK, CK)
            JPanel matrixPanel = new JPanel();
            GridBagLayout layout = new GridBagLayout();
            matrixPanel.setLayout(layout);
            matrixPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
            
            List<MonHocItem> allMon = dSvc.getAllMonHoc();
            String[] loaiArr = {"TX", "GK", "CK"};
            String[] loaiNames = {"Thường xuyên", "Giữa kì", "Cuối kì"};
            
            // Create checkboxes matrix: [subject][grade type]
            JCheckBox[][] cheDoCheckboxes = new JCheckBox[allMon.size()][3];
            
            // Header row - subject names
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0;
            gc.gridy = 0;
            gc.insets = new Insets(4, 4, 4, 4);
            gc.anchor = GridBagConstraints.WEST;
            matrixPanel.add(new JLabel("Môn \\ Loại"), gc);
            
            for (int i = 0; i < allMon.size(); i++) {
                gc.gridx = i + 1;
                gc.gridy = 0;
                gc.anchor = GridBagConstraints.CENTER;
                matrixPanel.add(new JLabel("<html><b>" + allMon.get(i).tenMon + "</b></html>"), gc);
            }
            
            // Preview table model
            DefaultTableModel modelXemTruoc = new DefaultTableModel(new String[]{"STT", "Môn", "Học kì", "Loại", "Điểm"}, 0);
            JTable tableXemTruoc = new JTable(modelXemTruoc);
            tableXemTruoc.setPreferredScrollableViewportSize(new Dimension(400, 150));
            
            // Rows - grade types with checkboxes
            for (int j = 0; j < 3; j++) {
                gc.gridx = 0;
                gc.gridy = j + 1;
                gc.anchor = GridBagConstraints.WEST;
                matrixPanel.add(new JLabel(loaiNames[j]), gc);
                
                for (int i = 0; i < allMon.size(); i++) {
                    gc.gridx = i + 1;
                    gc.gridy = j + 1;
                    gc.anchor = GridBagConstraints.CENTER;
                    cheDoCheckboxes[i][j] = new JCheckBox();
                    cheDoCheckboxes[i][j].setSelected(true);
                    final int fi = i;
                    final int fj = j;
                    cheDoCheckboxes[i][j].addActionListener(e -> capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc));
                    matrixPanel.add(cheDoCheckboxes[i][j], gc);
                }
            }
            
            // Semester selection
            JPanel panelHK = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panelHK.add(new JLabel("Chọn học kì:"));
            JCheckBox chkHK1 = new JCheckBox("Học kì 1", true);
            JCheckBox chkHK2 = new JCheckBox("Học kì 2", true);
            chkHK1.addActionListener(e -> capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc));
            chkHK2.addActionListener(e -> capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc));
            panelHK.add(chkHK1);
            panelHK.add(chkHK2);
            
            // Buttons for row/column selection
            JPanel panelNutLoc = new JPanel(new FlowLayout(FlowLayout.CENTER));
            JButton btnChonTatCaMotHang = new JButton("Chọn tất cả dòng");
            JButton btnBoTatCaMotHang = new JButton("Bỏ chọn tất cả dòng");
            
            // Create dropdown for row selection
            JComboBox<String> cbChonHang = new JComboBox<>();
            cbChonHang.addItem("-- Chọn loại để tick --");
            for (String loai : loaiNames) cbChonHang.addItem(loai);
            
            JButton btnChonHang = new JButton("Tick dòng này");
            JButton btnBoHang = new JButton("Bỏ dòng này");
            
            btnChonHang.addActionListener(e -> {
                int idx = cbChonHang.getSelectedIndex() - 1;
                if (idx >= 0) {
                    for (int i = 0; i < allMon.size(); i++) {
                        cheDoCheckboxes[i][idx].setSelected(true);
                    }
                    capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc);
                }
            });
            
            btnBoHang.addActionListener(e -> {
                int idx = cbChonHang.getSelectedIndex() - 1;
                if (idx >= 0) {
                    for (int i = 0; i < allMon.size(); i++) {
                        cheDoCheckboxes[i][idx].setSelected(false);
                    }
                    capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc);
                }
            });
            
            btnChonTatCaMotHang.addActionListener(e -> {
                for (int i = 0; i < allMon.size(); i++) {
                    for (int j = 0; j < 3; j++) {
                        cheDoCheckboxes[i][j].setSelected(true);
                    }
                }
                capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc);
            });
            
            btnBoTatCaMotHang.addActionListener(e -> {
                for (int i = 0; i < allMon.size(); i++) {
                    for (int j = 0; j < 3; j++) {
                        cheDoCheckboxes[i][j].setSelected(false);
                    }
                }
                capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc);
            });
            
            panelNutLoc.add(new JLabel("Nhanh:"));
            panelNutLoc.add(cbChonHang);
            panelNutLoc.add(btnChonHang);
            panelNutLoc.add(btnBoHang);
            panelNutLoc.add(new JSeparator(SwingConstants.VERTICAL));
            panelNutLoc.add(btnChonTatCaMotHang);
            panelNutLoc.add(btnBoTatCaMotHang);
            
            // Export button panel
            JPanel panelXuat = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnXuat = new JButton("Xuất Excel");
            JButton btnDong = new JButton("Hủy");
            
            btnXuat.addActionListener(e -> {
                List<Integer> hkDaChon = new ArrayList<>();
                if (chkHK1.isSelected()) hkDaChon.add(1);
                if (chkHK2.isSelected()) hkDaChon.add(2);
                
                if (hkDaChon.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng chọn ít nhất 1 học kì!", 
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Collect selected subjects and grade types
                List<MonHocItem> monDaChon = new ArrayList<>();
                Map<MonHocItem, List<String>> monLoaiMap = new LinkedHashMap<>();
                
                for (int i = 0; i < allMon.size(); i++) {
                    List<String> loaiDaChon = new ArrayList<>();
                    for (int j = 0; j < 3; j++) {
                        if (cheDoCheckboxes[i][j].isSelected()) {
                            loaiDaChon.add(loaiArr[j]);
                        }
                    }
                    if (!loaiDaChon.isEmpty()) {
                        monDaChon.add(allMon.get(i));
                        monLoaiMap.put(allMon.get(i), loaiDaChon);
                    }
                }
                
                if (monDaChon.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng chọn ít nhất 1 môn và 1 loại điểm!", 
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                xuat1HocSinhMatrix(h, monLoaiMap, hkDaChon);
                dialog.dispose();
            });
            
            btnDong.addActionListener(e -> dialog.dispose());
            
            panelXuat.add(btnXuat);
            panelXuat.add(btnDong);
            
            // Assemble dialog
            JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
            JPanel topCenter = new JPanel(new BorderLayout());
            topCenter.add(matrixPanel, BorderLayout.CENTER);
            topCenter.add(panelHK, BorderLayout.SOUTH);
            centerPanel.add(new JScrollPane(topCenter), BorderLayout.CENTER);
            
            JPanel bottomCenter = new JPanel(new BorderLayout(8, 8));
            bottomCenter.setBorder(BorderFactory.createTitledBorder("Xem trước bảng điểm sẽ xuất"));
            bottomCenter.add(new JScrollPane(tableXemTruoc), BorderLayout.CENTER);
            
            centerPanel.add(bottomCenter, BorderLayout.SOUTH);
            
            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(panelNutLoc, BorderLayout.NORTH);
            dialog.add(panelXuat, BorderLayout.SOUTH);
            
            // Initial preview update
            capNhatXemTruoc(h, cheDoCheckboxes, allMon, loaiArr, modelXemTruoc);
            
            dialog.pack();
            dialog.setMinimumSize(new Dimension(700, 550));
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }
        
        private void capNhatXemTruoc(HangDiem h, JCheckBox[][] cheDoCheckboxes, List<MonHocItem> allMon, String[] loaiArr, DefaultTableModel modelXemTruoc) {
            modelXemTruoc.setRowCount(0);
            int stt = 1;
            for (int i = 0; i < allMon.size(); i++) {
                MonHocItem mon = allMon.get(i);
                for (int j = 0; j < 3; j++) {
                    if (cheDoCheckboxes[i][j].isSelected()) {
                        List<String> cotKeys = diemdao.taoCotDiem(mon.soDiemTX);
                        for (String key : cotKeys) {
                            int hk = Character.getNumericValue(key.charAt(2));
                            String loai = diemdao.loaiTuKey(key);
                            if (loai.equals(loaiArr[j])) {
                                ODiem o = h.diem.get(key);
                                if (o != null && o.diem != null) {
                                    modelXemTruoc.addRow(new Object[]{stt++, mon.tenMon, "HK" + hk, loai, o.diem});
                                }
                            }
                        }
                    }
                }
            }
        }

        private void xuat1HocSinhMatrix(HangDiem h, Map<MonHocItem, List<String>> monLoaiMap, List<Integer> hkDaChon) {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File("Diem_" + h.maHS + ".xlsx"));
                if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                    file = new File(file.getAbsolutePath() + ".xlsx");
                }
                
                try (Workbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("Bảng điểm");
                    
                    Row headerRow = sheet.createRow(0);
                    headerRow.createCell(0).setCellValue("Họ tên: " + h.hoTen);
                    headerRow.createCell(1).setCellValue("Mã HS: " + h.maHS);
                    
                    Row colHeaderRow = sheet.createRow(1);
                    colHeaderRow.createCell(0).setCellValue("STT");
                    colHeaderRow.createCell(1).setCellValue("Môn");
                    colHeaderRow.createCell(2).setCellValue("Học kì");
                    colHeaderRow.createCell(3).setCellValue("Loại");
                    colHeaderRow.createCell(4).setCellValue("Điểm");
                    
                    int stt = 1;
                    int rowNum = 2;
                    
                    for (Map.Entry<MonHocItem, List<String>> entry : monLoaiMap.entrySet()) {
                        MonHocItem monChon = entry.getKey();
                        List<String> loaiDaChon = entry.getValue();
                        List<String> cotKeys = diemdao.taoCotDiem(monChon.soDiemTX);
                        
                        for (String key : cotKeys) {
                            int hk = Character.getNumericValue(key.charAt(2));
                            String loai = diemdao.loaiTuKey(key);
                            
                            if (!hkDaChon.contains(hk) || !loaiDaChon.contains(loai)) continue;
                            
                            ODiem o = h.diem.get(key);
                            if (o != null && o.diem != null) {
                                Row row = sheet.createRow(rowNum++);
                                row.createCell(0).setCellValue(stt++);
                                row.createCell(1).setCellValue(monChon.tenMon);
                                row.createCell(2).setCellValue("HK" + hk);
                                row.createCell(3).setCellValue(loai);
                                row.createCell(4).setCellValue(o.diem.doubleValue());
                            }
                        }
                    }
                    
                    for (int i = 0; i < 5; i++) sheet.autoSizeColumn(i);
                    
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        workbook.write(fos);
                    }
                    JOptionPane.showMessageDialog(this, "Đã xuất file thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void xuat1HocSinh(HangDiem h, MonHocItem monChon, List<String> loaiDaChon, List<Integer> hkDaChon) {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File("Diem_" + h.maHS + ".xlsx"));
                if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                    file = new File(file.getAbsolutePath() + ".xlsx");
                }
                
                try (Workbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("Bảng điểm");
                    
                    Row headerRow = sheet.createRow(0);
                    headerRow.createCell(0).setCellValue("Họ tên: " + h.hoTen);
                    headerRow.createCell(1).setCellValue("Mã HS: " + h.maHS);
                    headerRow.createCell(2).setCellValue("Môn: " + monChon.tenMon);
                    
                    Row colHeaderRow = sheet.createRow(1);
                    colHeaderRow.createCell(0).setCellValue("STT");
                    colHeaderRow.createCell(1).setCellValue("Học kì");
                    colHeaderRow.createCell(2).setCellValue("Loại");
                    colHeaderRow.createCell(3).setCellValue("Điểm");
                    
                    int stt = 1;
                    int rowNum = 2;
                    
                    List<String> cotKeys = diemdao.taoCotDiem(monChon.soDiemTX);
                    for (String key : cotKeys) {
                        int hk = Character.getNumericValue(key.charAt(2));
                        String loai = diemdao.loaiTuKey(key);
                        
                        if (!hkDaChon.contains(hk) || !loaiDaChon.contains(loai)) continue;
                        
                        ODiem o = h.diem.get(key);
                        if (o != null && o.diem != null) {
                            Row row = sheet.createRow(rowNum++);
                            row.createCell(0).setCellValue(stt++);
                            row.createCell(1).setCellValue("HK" + hk);
                            row.createCell(2).setCellValue(loai);
                            row.createCell(3).setCellValue(o.diem.doubleValue());
                        }
                    }
                    
                    for (int i = 0; i < 4; i++) sheet.autoSizeColumn(i);
                    
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        workbook.write(fos);
                    }
                    JOptionPane.showMessageDialog(this, "Đã xuất file thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void xuatChung1File(List<Integer> selectedRows) {
            try {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setSelectedFile(new File("Bang_diem_" + tenLop + ".xlsx"));
                if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                
                File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                    file = new File(file.getAbsolutePath() + ".xlsx");
                }
                
                try (Workbook workbook = new XSSFWorkbook()) {
                    Sheet sheet = workbook.createSheet("Bảng điểm");
                    
                    Row headerRow = sheet.createRow(0);
                    headerRow.createCell(0).setCellValue("Lớp: " + tenLop);
                    headerRow.createCell(1).setCellValue("Năm học: " + maNamHoc);
                    headerRow.createCell(2).setCellValue("Môn: " + mon.tenMon);
                    
                    List<String> cotDaChon = layCotDaChon();
                    Row colHeaderRow = sheet.createRow(1);
                    int colIdx = 0;
                    colHeaderRow.createCell(colIdx++).setCellValue("STT");
                    colHeaderRow.createCell(colIdx++).setCellValue("Mã HS");
                    colHeaderRow.createCell(colIdx++).setCellValue("Họ tên");
                    colHeaderRow.createCell(colIdx++).setCellValue("Ngày sinh");
                    for (String k : cotDaChon) colHeaderRow.createCell(colIdx++).setCellValue(diemdao.tenCotHienThi(k));
                    if (chkHienTB.isSelected()) colHeaderRow.createCell(colIdx++).setCellValue("Điểm TB");
                    
                    int stt = 1;
                    int rowNum = 2;
                    for (int rowIdx : selectedRows) {
                        HangDiem h = dsHien.get(rowIdx);
                        Row row = sheet.createRow(rowNum++);
                        int c = 0;
                        row.createCell(c++).setCellValue(stt++);
                        row.createCell(c++).setCellValue(h.maHS);
                        row.createCell(c++).setCellValue(h.hoTen);
                        row.createCell(c++).setCellValue(h.ngaySinh);
                        for (String k : cotDaChon) {
                            ODiem o = h.diem.get(k);
                            row.createCell(c++).setCellValue(o != null && o.diem != null ? o.diem.doubleValue() : 0);
                        }
                        if (chkHienTB.isSelected()) {
                            row.createCell(c++).setCellValue(h.trungBinh != null ? h.trungBinh : 0);
                        }
                    }
                    
                    for (int i = 0; i < colIdx; i++) sheet.autoSizeColumn(i);
                    
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        workbook.write(fos);
                    }
                    JOptionPane.showMessageDialog(this, "Đã xuất file thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void xuatRiengLeTungFile(List<Integer> selectedRows) {
            int thanhCong = 0;
            int thatBai = 0;
            
            JFileChooser dirChooser = new JFileChooser();
            dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (dirChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            
            File dir = dirChooser.getSelectedFile();
            
            for (int rowIdx : selectedRows) {
                HangDiem h = dsHien.get(rowIdx);
                try {
                    File file = new File(dir, "Diem_" + h.maHS + "_" + h.hoTen.replace(" ", "_") + ".xlsx");
                    try (Workbook workbook = new XSSFWorkbook()) {
                        Sheet sheet = workbook.createSheet("Bảng điểm");
                        
                        Row headerRow = sheet.createRow(0);
                        headerRow.createCell(0).setCellValue("Họ tên: " + h.hoTen);
                        headerRow.createCell(1).setCellValue("Mã HS: " + h.maHS);
                        headerRow.createCell(2).setCellValue("Môn: " + mon.tenMon);
                        headerRow.createCell(3).setCellValue("Lớp: " + tenLop);
                        
                        List<String> cotDaChon = layCotDaChon();
                        Row colHeaderRow = sheet.createRow(1);
                        int colIdx = 0;
                        colHeaderRow.createCell(colIdx++).setCellValue("STT");
                        colHeaderRow.createCell(colIdx++).setCellValue("Học kì");
                        colHeaderRow.createCell(colIdx++).setCellValue("Loại");
                        colHeaderRow.createCell(colIdx++).setCellValue("Điểm");
                        
                        int stt = 1;
                        int rowNum = 2;
                        for (String key : cotDaChon) {
                            ODiem o = h.diem.get(key);
                            if (o != null && o.diem != null) {
                                Row row = sheet.createRow(rowNum++);
                                row.createCell(0).setCellValue(stt++);
                                row.createCell(1).setCellValue("HK" + key.charAt(2));
                                row.createCell(2).setCellValue(diemdao.loaiTuKey(key));
                                row.createCell(3).setCellValue(o.diem.doubleValue());
                            }
                        }
                        
                        try (FileOutputStream fos = new FileOutputStream(file)) {
                            workbook.write(fos);
                        }
                        thanhCong++;
                    }
                } catch (Exception e) {
                    thatBai++;
                    e.printStackTrace();
                }
            }
            
            JOptionPane.showMessageDialog(this, 
                "Đã xuất " + thanhCong + " file thành công" + (thatBai > 0 ? ", " + thatBai + " file thất bại" : "") + "!", 
                "Kết quả", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
