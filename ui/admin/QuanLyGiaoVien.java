package ui.admin;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import model.giaovien;
import ui.util.locDoDai;
import ui.util.locSoDienThoai;
import service.gvsv;
import ui.util.timKiem;
import ui.util.CauHinhGiaoDien;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class QuanLyGiaoVien extends JFrame {
    private final gvsv dichVu = new gvsv();
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private JButton btnThem;
    private JButton btnSuaChinh;
    private JButton btnXoa;
    private JButton btnThoat;
    private JButton btnBoChonTatCa;
    private JLabel lblSelectionCount;
    private ArrayList<String[]> monListTop;
    private Map<Integer, String> monNames;
    private ArrayList<String[]> lopListTop;
    private Map<String, String> lopNames;
    private boolean cheDoXoa = false;
    private boolean cheDoSua = false;
    private int dongChonSua = -1;
    private int gvIdDangSuaGoc = -1;
    private String gvMaBanDau, gvHoTenBanDau, gvNgaySinhBanDau, gvGioiTinhBanDau, gvEmailBanDau, gvSDTBanDau;
    private String gvMonBanDau, gvLopBanDau;
    private giaovien gvSuaTam = null;

    // Undo/Redo
    private static class EditState {
        final int gvId;
        final String oldHoTen, oldNgaySinh, oldGioiTinh, oldSDT;
        final Integer oldMaMon;
        final String oldMaLop, oldMaNamHoc;
        final String newHoTen, newNgaySinh, newGioiTinh, newSDT;
        final Integer newMaMon;
        final String newMaLop, newMaNamHoc;
        
        EditState(int gvId,
                String oHoTen, String oNgaySinh, String oGioiTinh, String oSDT, Integer oMaMon, String oMaLop, String oMaNamHoc,
                String nHoTen, String nNgaySinh, String nGioiTinh, String nSDT, Integer nMaMon, String nMaLop, String nMaNamHoc) {
            this.gvId = gvId;
            this.oldHoTen = oHoTen; this.oldNgaySinh = oNgaySinh; this.oldGioiTinh = oGioiTinh; this.oldSDT = oSDT;
            this.oldMaMon = oMaMon; this.oldMaLop = oMaLop; this.oldMaNamHoc = oMaNamHoc;
            this.newHoTen = nHoTen; this.newNgaySinh = nNgaySinh; this.newGioiTinh = nGioiTinh; this.newSDT = nSDT;
            this.newMaMon = nMaMon; this.newMaLop = nMaLop; this.newMaNamHoc = nMaNamHoc;
        }
    }
    
    private final Deque<EditState> undoStack = new ArrayDeque<>();
    private final Deque<EditState> redoStack = new ArrayDeque<>();
    private static final int MAX_UNDO = 10;
    private JButton btnSua, btnUndo, btnRedo, btnLuu, btnThoatSua;
    private JPanel nutCardPanel, nutBanDauPanel, nutSuaPanel;
    private JLabel lblHuongDanSua;

    private final Set<Integer> dongChonXoa = new HashSet<>();
    private final List<giaovien> dsGoc = new ArrayList<>();
    private JTextField txtSearch;
    private JComboBox<String> cbLocMon;
    private JComboBox<String> cbLocLop;
    private JComboBox<String> cbLocNamHoc;
    private JScrollPane khungCuonBang;
    private JPanel bangOverlay;
    private JLabel lblOverlay;

    public QuanLyGiaoVien() {
        setTitle("Quản lý giáo viên");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        monListTop = dichVu.getMonList();
        monNames = new HashMap<>();
        for (String[] mon : monListTop) {
            monNames.put(Integer.parseInt(mon[0]), mon[1]);
        }
        lopListTop = dichVu.getLopList();
        lopNames = new HashMap<>();
        for (String[] lop : lopListTop) {
            lopNames.put(lop[0], lop[1]);
        }

        String[] tenCot = {"GV_ID", "STT", "Mã GV", "Họ tên", "Ngày sinh", "Giới tính", "Email", "SĐT", "Môn phụ trách", "Lớp chủ nhiệm"};
        moHinhBang = new DefaultTableModel(tenCot, 0);
        dsGoc.addAll(dichVu.getAllGV());

        txtSearch = new JTextField(20);
        ((AbstractDocument) txtSearch.getDocument()).setDocumentFilter(new locDoDai(50));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungLocBang(); }
            public void removeUpdate(DocumentEvent e) { apDungLocBang(); }
            public void changedUpdate(DocumentEvent e) { apDungLocBang(); }
        });
        
        cbLocMon = new JComboBox<>();
        cbLocMon.addItem("Tất cả");
        for (String[] mon : monListTop) cbLocMon.addItem(mon[1]);

        cbLocLop = new JComboBox<>();
        cbLocLop.addItem("Tất cả");
        for (String[] lop : lopListTop) cbLocLop.addItem(lop[1]);

        cbLocNamHoc = new JComboBox<>();
        cbLocNamHoc.addItem("Tất cả");
        for (String nh : dichVu.getNamHocList()) cbLocNamHoc.addItem(nh);

        cbLocMon.addActionListener(e -> apDungLocBang());
        cbLocLop.addActionListener(e -> apDungLocBang());
        cbLocNamHoc.addActionListener(e -> apDungLocBang());

        JPanel bangTimKiem = new JPanel();
        bangTimKiem.add(new JLabel("Tìm:"));
        bangTimKiem.add(txtSearch);
        bangTimKiem.add(new JLabel(" | Môn:"));
        bangTimKiem.add(cbLocMon);
        bangTimKiem.add(new JLabel(" | Lớp:"));
        bangTimKiem.add(cbLocLop);
        bangTimKiem.add(new JLabel(" | Năm học:"));
        bangTimKiem.add(cbLocNamHoc);
        
        bangDuLieu = new JTable(moHinhBang) {
            @Override
            public void changeSelection(int chiSoDong, int chiSoCot, boolean batTat, boolean moRong) {
                if (!cheDoXoa && !cheDoSua) {
                    super.changeSelection(chiSoDong, chiSoCot, false, false);
                }
            }
        };
        bangDuLieu.getTableHeader().setReorderingAllowed(false);
        bangDuLieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangDuLieu.setRowSelectionAllowed(true);
        bangDuLieu.setColumnSelectionAllowed(false);
        bangDuLieu.setCellSelectionEnabled(false);
        bangDuLieu.setDefaultEditor(Object.class, null);
        
        // Custom renderer
        bangDuLieu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable bangDuLieu, Object giaTri, boolean duocChon, 
                    boolean coFocus, int dong, int cot) {
                Component c = super.getTableCellRendererComponent(bangDuLieu, giaTri, duocChon, coFocus, dong, cot);
                
                if (cheDoXoa && dongChonXoa.contains(dong)) {
                    c.setBackground(new Color(255, 255, 0));
                    c.setForeground(Color.BLACK);
                } else if (cheDoSua && dong == dongChonSua) {
                    c.setBackground(new Color(144, 238, 144));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                
                return c;
            }
        });
        
        anCotGvId(bangDuLieu);
        bangDuLieu.getColumnModel().getColumn(1).setPreferredWidth(45);
        bangDuLieu.getColumnModel().getColumn(3).setPreferredWidth(200);
        bangDuLieu.getColumnModel().getColumn(6).setPreferredWidth(250);
        bangDuLieu.getColumnModel().getColumn(7).setPreferredWidth(120);
        bangDuLieu.getColumnModel().getColumn(8).setPreferredWidth(180);
        
        // Mouse listener
        bangDuLieu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int dong = bangDuLieu.rowAtPoint(e.getPoint());
                if (cheDoXoa) {
                    if (dong >= 0) {
                        if (dongChonXoa.contains(dong)) dongChonXoa.remove(dong);
                        else dongChonXoa.add(dong);
                        capNhatTrangThaiXoa();
                        bangDuLieu.repaint();
                    }
                } else if (cheDoSua) {
                    if (dong >= 0) {
                        if (dongChonSua == dong) {
                            dongChonSua = -1;
                        } else {
                            dongChonSua = dong;
                        }
                        capNhatTrangThaiSua();
                        bangDuLieu.repaint();
                    }
                } else {
                    if (dong >= 0 && e.getButton() == MouseEvent.BUTTON1 && e.getClickCount() == 1) {
                        // single click - but we use edit mode now
                    } else if (dong < 0) {
                        dongChonSua = -1;
                    }
                }
            }
        });
        
        // ---- Button definitions ----
        btnThem = new JButton("Thêm");
        btnThem.addActionListener(e -> moFormThemGV(moHinhBang));

        btnSuaChinh = new JButton("Sửa");
        btnSuaChinh.addActionListener(e -> batDauCheDoSua());

        btnXoa = new JButton("Xóa");
        btnXoa.setEnabled(true);
        btnXoa.addActionListener(e -> xuLyNutXoa());

        btnThoat = new JButton("Thoát chế độ xóa");
        btnThoat.setVisible(false);
        btnThoat.addActionListener(e -> thoatCheDoXoa());

        btnBoChonTatCa = new JButton("Bỏ chọn tất cả");
        btnBoChonTatCa.setVisible(false);
        btnBoChonTatCa.addActionListener(e -> {
            if (cheDoXoa) {
                dongChonXoa.clear();
                capNhatTrangThaiXoa();
            }
            bangDuLieu.repaint();
        });

        lblSelectionCount = new JLabel(" ");
        lblSelectionCount.setForeground(new Color(180, 80, 0));
        lblSelectionCount.setVisible(false);

        // ---- Edit mode buttons ----
        lblHuongDanSua = new JLabel("Chọn 1 dòng để sửa");
        lblHuongDanSua.setForeground(new Color(180, 80, 0));
        
        btnSua = new JButton("Sửa");
        btnSua.setEnabled(false);
        btnSua.addActionListener(e -> moFormSuaChoDangChon());
        
        btnUndo = new JButton("Undo");
        btnUndo.setEnabled(false);
        btnUndo.addActionListener(e -> performUndo());
        
        btnRedo = new JButton("Redo");
        btnRedo.setEnabled(false);
        btnRedo.addActionListener(e -> performRedo());
        
        btnLuu = new JButton("Lưu");
        btnLuu.setEnabled(false);
        btnLuu.addActionListener(e -> luuThayDoi());
        
        btnThoatSua = new JButton("Thoát");
        btnThoatSua.addActionListener(e -> thoatCheDoSua());
        
        // ---- Card panels for buttons ----
        JPanel nutBanDau = new JPanel();
        nutBanDau.add(btnThem);
        nutBanDau.add(btnSuaChinh);
        nutBanDau.add(btnXoa);
        nutBanDau.add(btnBoChonTatCa);
        nutBanDau.add(btnThoat);
        nutBanDau.add(lblSelectionCount);
        
        JPanel nutSua = new JPanel();
        nutSua.add(lblHuongDanSua);
        nutSua.add(btnSua);
        nutSua.add(btnUndo);
        nutSua.add(btnRedo);
        nutSua.add(btnLuu);
        nutSua.add(btnThoatSua);
        nutSua.setVisible(false);
        
        nutCardPanel = new JPanel(new CardLayout());
        nutCardPanel.add(nutBanDau, "banDau");
        nutCardPanel.add(nutSua, "sua");
        this.nutBanDauPanel = nutBanDau;
        this.nutSuaPanel = nutSua;

        lblOverlay = new JLabel("Không tìm thấy dữ liệu", SwingConstants.CENTER);
        lblOverlay.setFont(new Font("Arial", Font.ITALIC, 18));
        lblOverlay.setForeground(new Color(150, 150, 150));
        bangOverlay = new JPanel(new BorderLayout());
        bangOverlay.add(lblOverlay, BorderLayout.CENTER);

        khungCuonBang = new JScrollPane(bangDuLieu);
        khungCuonBang.getViewport().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!cheDoXoa && !cheDoSua && bangDuLieu.rowAtPoint(SwingUtilities.convertPoint(khungCuonBang.getViewport(), e.getPoint(), bangDuLieu)) < 0) {
                    dongChonSua = -1;
                }
            }
        });

        add(bangTimKiem, BorderLayout.NORTH);
        add(khungCuonBang, BorderLayout.CENTER);
        add(nutCardPanel, BorderLayout.SOUTH);
        
        bangTimKiem.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (!cheDoXoa && !cheDoSua) dongChonSua = -1; }
        });
        
        apDungLocBang();
        CauHinhGiaoDien.prepareFrame(this);
    }

    // ==================== EDIT MODE ====================
    
    private void batDauCheDoSua() {
        cheDoSua = true;
        dongChonSua = -1;
        gvSuaTam = null;
        gvIdDangSuaGoc = -1;
        undoStack.clear();
        redoStack.clear();
        
        CardLayout cl = (CardLayout) nutCardPanel.getLayout();
        cl.show(nutCardPanel, "sua");
        
        capNhatTrangThaiSua();
        capNhatTrangThaiUndoRedo();
        bangDuLieu.repaint();
    }
    
    private void thoatCheDoSua() {
        if (!undoStack.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this, 
                "Bạn có thay đổi chưa lưu. Thoát sẽ mất các thay đổi. Bạn có chắc muốn thoát?",
                "Xác nhận thoát", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        
        cheDoSua = false;
        dongChonSua = -1;
        gvSuaTam = null;
        gvIdDangSuaGoc = -1;
        undoStack.clear();
        redoStack.clear();
        
        taiDuLieuGoc();
        apDungLocBang();
        
        CardLayout cl = (CardLayout) nutCardPanel.getLayout();
        cl.show(nutCardPanel, "banDau");
        
        bangDuLieu.repaint();
    }
    
    private void capNhatTrangThaiSua() {
        btnSua.setEnabled(dongChonSua >= 0 && !cheDoXoa);
        btnLuu.setEnabled(gvSuaTam != null);
        if (dongChonSua >= 0) lblHuongDanSua.setText("");
        else lblHuongDanSua.setText("Chọn 1 dòng để sửa");
    }
    
    private void capNhatTrangThaiUndoRedo() {
        btnUndo.setEnabled(!undoStack.isEmpty());
        btnRedo.setEnabled(!redoStack.isEmpty());
    }
    
    private void pushUndo(int gvId, String[] oldData, String[] newData) {
        EditState state = new EditState(gvId,
            oldData[0], oldData[1], oldData[2], oldData[3],
            oldData[4] == null ? null : Integer.parseInt(oldData[4]),
            oldData[5], oldData[6],
            newData[0], newData[1], newData[2], newData[3],
            newData[4] == null ? null : Integer.parseInt(newData[4]),
            newData[5], newData[6]);
        if (undoStack.size() >= MAX_UNDO) undoStack.pollFirst();
        undoStack.addLast(state);
        redoStack.clear();
        capNhatTrangThaiUndoRedo();
    }

    private void performUndo() {
        if (undoStack.isEmpty()) return;
        EditState state = undoStack.pollLast();
        redoStack.addLast(state);
        apDungEditState(state.gvId, state.oldHoTen, state.oldNgaySinh, state.oldGioiTinh, state.oldSDT,
            state.oldMaMon, state.oldMaLop, state.oldMaNamHoc);
        capNhatTrangThaiUndoRedo();
        btnLuu.setEnabled(true);
    }

    private void performRedo() {
        if (redoStack.isEmpty()) return;
        EditState state = redoStack.pollLast();
        undoStack.addLast(state);
        apDungEditState(state.gvId, state.newHoTen, state.newNgaySinh, state.newGioiTinh, state.newSDT,
            state.newMaMon, state.newMaLop, state.newMaNamHoc);
        capNhatTrangThaiUndoRedo();
        btnLuu.setEnabled(true);
    }

    private void apDungEditState(int gvId, String hoTen, String ngaySinh, String gioiTinh, String sdt,
                                  Integer maMon, String maLop, String maNamHoc) {
        // Find the GV in dsGoc
        giaovien gv = dichVu.getGVById(gvId);
        if (gv == null) return;
        
        gv.setHoTen(hoTen);
        gv.setNgaySinh(LocalDate.parse(ngaySinh));
        gv.setGioiTinh(gioiTinh);
        gv.setSoDienThoai(sdt);
        gv.setMaMon(maMon);
        if (maLop != null && !maLop.isEmpty()) {
            gv.setMaLop(Integer.parseInt(maLop));
        } else {
            gv.setMaLop(null);
        }
        gv.setMaNamHoc(maNamHoc);
        
        gvSuaTam = gv;
        gvIdDangSuaGoc = gvId;
        
        // Update display on table
        for (int d = 0; d < moHinhBang.getRowCount(); d++) {
            if (Integer.parseInt(moHinhBang.getValueAt(d, 0).toString()) == gvId) {
                monNames.getOrDefault(maMon, String.valueOf(maMon));
                String monName = monNames.getOrDefault(maMon, String.valueOf(maMon));
                String lopName = maLop == null ? "" : lopNames.getOrDefault(maLop, maLop);
                moHinhBang.setValueAt(hoTen, d, 3);
                moHinhBang.setValueAt(ngaySinh, d, 4);
                moHinhBang.setValueAt(gioiTinh, d, 5);
                moHinhBang.setValueAt(sdt, d, 7);
                moHinhBang.setValueAt(monName, d, 8);
                moHinhBang.setValueAt(lopName, d, 9);
                break;
            }
        }
        bangDuLieu.repaint();
        capNhatTrangThaiSua();
    }

    private void luuThayDoi() {
        if (gvSuaTam == null) {
            JOptionPane.showMessageDialog(this, "Không có thay đổi nào để lưu.");
            return;
        }
        
        gvsv.GVResult ketQua = dichVu.updateGV(
            gvSuaTam.getGvId(),
            gvSuaTam.getHoTen(),
            gvSuaTam.getNgaySinh(),
            gvSuaTam.getGioiTinh(),
            gvSuaTam.getSoDienThoai(),
            gvSuaTam.getMaMon(),
            gvSuaTam.getMaLop() != null ? String.valueOf(gvSuaTam.getMaLop()) : null,
            gvSuaTam.getMaNamHoc());
        
        if (ketQua.success) {
            for (int i = 0; i < dsGoc.size(); i++) {
                if (dsGoc.get(i).getGvId() == gvSuaTam.getGvId()) {
                    dsGoc.set(i, dichVu.getGVById(gvSuaTam.getGvId()));
                    break;
                }
            }
            gvSuaTam = null;
            gvIdDangSuaGoc = -1;
            btnLuu.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Đã lưu thay đổi thành công!");
            apDungLocBang();
        } else {
            JOptionPane.showMessageDialog(this, ketQua.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moFormSuaChoDangChon() {
        if (dongChonSua < 0) return;
        
        int gvId = Integer.parseInt(moHinhBang.getValueAt(dongChonSua, 0).toString());
        giaovien gv = dichVu.getGVById(gvId);
        if (gv == null) return;
        
        // Nếu đang sửa 1 GV khác, lưu trạng thái cũ
        if (gvSuaTam != null && gvSuaTam.getGvId() != gvId) {
            // Reset temporary state - old changes are in undo stack
        }
        
        // Lưu giá trị ban đầu nếu chưa có
        if (gvSuaTam == null || gvSuaTam.getGvId() != gvId) {
            gvSuaTam = gv;
            gvIdDangSuaGoc = gvId;
            gvMaBanDau = gv.getMaGV();
            gvHoTenBanDau = gv.getHoTen();
            gvNgaySinhBanDau = gv.getNgaySinh().toString();
            gvGioiTinhBanDau = gv.getGioiTinh();
            gvEmailBanDau = gv.getEmail();
            gvSDTBanDau = gv.getSoDienThoai();
            gvMonBanDau = String.valueOf(gv.getMaMon());
            gvLopBanDau = gv.getMaLop() != null ? String.valueOf(gv.getMaLop()) : "";
        }
        
        // Show edit dialog
        JTextField txtHoTen = new JTextField(gv.getHoTen());
        txtHoTen.setColumns(18);
        ((AbstractDocument) txtHoTen.getDocument()).setDocumentFilter(new locDoDai(50));
        JLabel lblErrorHoTen = new JLabel("Họ tên chỉ chứa chữ và tối đa 50 ký tự");
        lblErrorHoTen.setForeground(Color.RED);
        lblErrorHoTen.setVisible(false);
        txtHoTen.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validate() {
                String loi = dichVu.getHoTenError(txtHoTen.getText().trim());
                lblErrorHoTen.setVisible(loi != null);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validate(); }
        });
        JPanel hoTenWrapper = new JPanel(new BorderLayout());
        hoTenWrapper.add(txtHoTen, BorderLayout.NORTH);
        hoTenWrapper.add(lblErrorHoTen, BorderLayout.SOUTH);

        LocalDate ns = gv.getNgaySinh();
        int d = ns.getDayOfMonth(), m = ns.getMonthValue(), y = ns.getYear();
        JComboBox<Integer> cbDay = new JComboBox<>();
        JComboBox<Integer> cbMonth = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1,12).boxed().toArray(Integer[]::new));
        JComboBox<Integer> cbYear = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1950,2010).boxed().toArray(Integer[]::new));
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("Ngày:")); datePanel.add(cbDay);
        datePanel.add(new JLabel("Tháng:")); datePanel.add(cbMonth);
        datePanel.add(new JLabel("Năm:")); datePanel.add(cbYear);
        ActionListener updateDays = e -> {
            Integer month = (Integer) cbMonth.getSelectedItem();
            Integer year = (Integer) cbYear.getSelectedItem();
            if (month == null || year == null) return;
            Integer selectedDay = (Integer) cbDay.getSelectedItem();
            int daysInMonth;
            switch (month) {
                case 2: daysInMonth = (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) ? 29 : 28; break;
                case 4: case 6: case 9: case 11: daysInMonth = 30; break;
                default: daysInMonth = 31;
            }
            cbDay.removeAllItems();
            for (int i = 1; i <= daysInMonth; i++) cbDay.addItem(i);
            if (selectedDay != null && selectedDay <= daysInMonth) cbDay.setSelectedItem(selectedDay);
            else cbDay.setSelectedItem(daysInMonth);
        };
        cbMonth.addActionListener(updateDays);
        cbYear.addActionListener(updateDays);
        cbMonth.setSelectedItem(m);
        cbYear.setSelectedItem(y);
        updateDays.actionPerformed(null);
        cbDay.setSelectedItem(d);

        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam","Nữ"});
        cbGioiTinh.setSelectedItem(gv.getGioiTinh());
        cbGioiTinh.setPreferredSize(new Dimension(220, 28));

        JLabel lblMaGV = new JLabel(gv.getMaGV() != null ? gv.getMaGV() : "");
        JLabel lblEmail = new JLabel(gv.getEmail() != null ? gv.getEmail() : "");

        JTextField txtSoDienThoai = new JTextField(gv.getSoDienThoai() != null ? gv.getSoDienThoai() : "");
        txtSoDienThoai.setColumns(18);
        ((AbstractDocument) txtSoDienThoai.getDocument()).setDocumentFilter(new locSoDienThoai(10));
        JLabel lblErrorSDT = new JLabel("SĐT phải đúng 10 chữ số");
        lblErrorSDT.setForeground(Color.RED);
        lblErrorSDT.setVisible(false);
        JLabel lblErrorSDTDuplicate = new JLabel("SĐT này đã tồn tại");
        lblErrorSDTDuplicate.setForeground(Color.RED);
        lblErrorSDTDuplicate.setVisible(false);
        txtSoDienThoai.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validate() {
                String soDT = txtSoDienThoai.getText().trim();
                String loi = dichVu.getSDTError(soDT);
                lblErrorSDT.setVisible(loi != null);
                if (loi == null && !soDT.isEmpty()) {
                    lblErrorSDTDuplicate.setVisible(dichVu.checkSDTExists(soDT, gv.getGvId()));
                } else {
                    lblErrorSDTDuplicate.setVisible(false);
                }
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validate(); }
        });
        JPanel sdtWrapper = new JPanel();
        sdtWrapper.setLayout(new BoxLayout(sdtWrapper, BoxLayout.Y_AXIS));
        sdtWrapper.add(txtSoDienThoai);
        sdtWrapper.add(lblErrorSDT);
        sdtWrapper.add(lblErrorSDTDuplicate);

        ArrayList<String[]> monList = dichVu.getMonList();
        ArrayList<String[]> monListFiltered = new ArrayList<>();
        for (String[] mon : monList) {
            if (!mon[0].equals("2")) monListFiltered.add(mon);
        }
        JComboBox<String> cbMon = new JComboBox<>(monListFiltered.stream().map(mo -> mo[1]).toArray(String[]::new));
        cbMon.setPreferredSize(new Dimension(220, 28));
        for (int i=0; i<monListFiltered.size(); i++) {
            if (Integer.parseInt(monListFiltered.get(i)[0]) == gv.getMaMon()) {
                cbMon.setSelectedIndex(i); break;
            }
        }

        ArrayList<String[]> lopList = dichVu.getLopList();
        JComboBox<String> cbLop = new JComboBox<>(lopList.stream().map(l -> l[1]).toArray(String[]::new));
        cbLop.addItem("Không chủ nhiệm");
        cbLop.setPreferredSize(new Dimension(220, 28));
        if (gv.getMaLop() != null) {
            for (int i = 0; i < lopList.size(); i++) {
                if (lopList.get(i)[0].equals(String.valueOf(gv.getMaLop()))) {
                    cbLop.setSelectedIndex(i); break;
                }
            }
        } else cbLop.setSelectedIndex(lopList.size());

        ArrayList<String> namHocList = dichVu.getNamHocList();
        JComboBox<String> cbNamHoc = new JComboBox<>(namHocList.toArray(new String[0]));
        cbNamHoc.setPreferredSize(new Dimension(220, 28));

        JLabel lblErrorChuNhiem = new JLabel("Lớp này đã có GVCN trong năm học này");
        lblErrorChuNhiem.setForeground(Color.RED);
        lblErrorChuNhiem.setVisible(false);
        JPanel lopWrapper = new JPanel(new BorderLayout());
        lopWrapper.add(cbLop, BorderLayout.NORTH);
        lopWrapper.add(lblErrorChuNhiem, BorderLayout.SOUTH);
        Runnable checkChuNhiem = () -> {
            String maLopName = cbLop.getSelectedItem().toString();
            if (maLopName.equals("Không chủ nhiệm")) lblErrorChuNhiem.setVisible(false);
            else {
                int sel = cbLop.getSelectedIndex();
                if (sel >= 0 && sel < lopList.size()) {
                    lblErrorChuNhiem.setVisible(dichVu.checkChuNhiem(lopList.get(sel)[0], cbNamHoc.getSelectedItem().toString(), gv.getGvId()));
                } else lblErrorChuNhiem.setVisible(false);
            }
        };
        cbLop.addActionListener(e -> checkChuNhiem.run());
        cbNamHoc.addActionListener(e -> checkChuNhiem.run());
        checkChuNhiem.run();

        Object[] noiDung = {
            "Họ tên:", hoTenWrapper, datePanel,
            "Giới tính:", cbGioiTinh, "Mã GV:", lblMaGV, "Email:", lblEmail,
            "Số điện thoại:", sdtWrapper, "Môn học phụ trách:", cbMon,
            "Lớp phụ trách:", lopWrapper, "Năm học:", cbNamHoc
        };
        
        while (true) {
            JOptionPane pane = new JOptionPane(noiDung, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
            JDialog dialog = pane.createDialog(this, "Sửa giáo viên");
            dialog.setResizable(false);
            dialog.setSize(470, 520);
            dialog.setLocationRelativeTo(this);
            dialog.getRootPane().setDefaultButton(null);
            dialog.setVisible(true);
            
            Object val = pane.getValue();
            int luaChon = (val instanceof Integer) ? (Integer) val : JOptionPane.CLOSED_OPTION;
            if (luaChon != JOptionPane.OK_OPTION) break;
            
            String hoTen = txtHoTen.getText().trim();
            Integer day = (Integer) cbDay.getSelectedItem();
            Integer month = (Integer) cbMonth.getSelectedItem();
            Integer year = (Integer) cbYear.getSelectedItem();
            String ngaySinh = String.format("%04d-%02d-%02d", year, month, day);
            String gioiTinh = cbGioiTinh.getSelectedItem().toString();
            String soDT = txtSoDienThoai.getText().trim();
            String maMon = monListFiltered.get(cbMon.getSelectedIndex())[0];
            String maLopName = cbLop.getSelectedItem().toString();
            String maLop = maLopName.equals("Không chủ nhiệm") ? null : lopList.get(cbLop.getSelectedIndex())[0];
            String maNamHoc = cbNamHoc.getSelectedItem().toString();
            
            // Lưu old values trước khi thay đổi
            String[] oldData = {gvHoTenBanDau, gvNgaySinhBanDau, gvGioiTinhBanDau, gvSDTBanDau,
                gvMonBanDau, gvLopBanDau.isEmpty() ? null : gvLopBanDau, ""};
            String[] newData = {hoTen, ngaySinh, gioiTinh, soDT, maMon, maLop == null ? "" : maLop, maNamHoc};
            
            // Cập nhật tạm thời
            gv.setHoTen(hoTen);
            gv.setNgaySinh(LocalDate.of(year, month, day));
            gv.setGioiTinh(gioiTinh);
            gv.setSoDienThoai(soDT);
            gv.setMaMon(Integer.parseInt(maMon));
            gv.setMaLop(maLop != null ? Integer.parseInt(maLop) : null);
            gv.setMaNamHoc(maNamHoc);
            
            gvSuaTam = gv;
            
            // Cập nhật hiển thị trên bảng
            String monName = monNames.getOrDefault(Integer.parseInt(maMon), maMon);
            String lopName = maLop == null ? "" : lopNames.getOrDefault(maLop, maLop);
            for (int rowIdx = 0; rowIdx < moHinhBang.getRowCount(); rowIdx++) {
                if (Integer.parseInt(moHinhBang.getValueAt(rowIdx, 0).toString()) == gvId) {
                    moHinhBang.setValueAt(hoTen, rowIdx, 3);
                    moHinhBang.setValueAt(ngaySinh, rowIdx, 4);
                    moHinhBang.setValueAt(gioiTinh, rowIdx, 5);
                    moHinhBang.setValueAt(soDT, rowIdx, 7);
                    moHinhBang.setValueAt(monName, rowIdx, 8);
                    moHinhBang.setValueAt(lopName, rowIdx, 9);
                    break;
                }
            }
            bangDuLieu.repaint();
            
            // Push undo
            pushUndo(gvId, oldData, newData);
            btnLuu.setEnabled(true);
            capNhatTrangThaiSua();
            break;
        }
    }

    // ==================== EXISTING METHODS ====================
    
    private void xuLyNutXoa() {
        if (!cheDoXoa) {
            cheDoXoa = true;
            dongChonXoa.clear();
            dongChonSua = -1;
            btnThem.setEnabled(false);
            btnSuaChinh.setEnabled(false);
            btnThoat.setVisible(true);
            btnBoChonTatCa.setVisible(true);
            lblSelectionCount.setVisible(true);
            capNhatTrangThaiXoa();
            bangDuLieu.repaint();
        } else if (!dongChonXoa.isEmpty()) {
            int xacNhan = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa " + dongChonXoa.size() + " giáo viên?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (xacNhan == JOptionPane.YES_OPTION) {
                TreeSet<Integer> sapXep = new TreeSet<>((a, b) -> b - a);
                sapXep.addAll(dongChonXoa);
                for (int dong : sapXep) {
                    int gvId = Integer.parseInt(moHinhBang.getValueAt(dong, 0).toString());
                    if (dichVu.deleteGV(gvId)) {
                        dsGoc.removeIf(g -> g.getGvId() == gvId);
                    }
                }
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                apDungLocBang();
                thoatCheDoXoa();
            }
        }
    }

    private void apDungLocBang() {
        if (cheDoXoa) thoatCheDoXoa();
        if (cheDoSua) thoatCheDoSua();
        dongChonSua = -1;
        moHinhBang.setRowCount(0);
        String tim = txtSearch.getText().trim();
        
        String locMon = (String) cbLocMon.getSelectedItem();
        String locLop = (String) cbLocLop.getSelectedItem();
        String locNamHoc = (String) cbLocNamHoc.getSelectedItem();

        List<giaovien> dsLoc = new ArrayList<>();
        boolean batLocTuKhoa = !tim.isEmpty();
        boolean duKyTu = timKiem.boDau(tim).length() >= 2;
        for (giaovien gv : dsGoc) {
            if (batLocTuKhoa) {
                if (!duKyTu) continue;
                if (!timKiem.khopSearch(gv.getHoTen(), tim) && !timKiem.khopSearch(gv.getMaGV() != null ? gv.getMaGV() : "", tim)
                        && !timKiem.khopSearch(gv.getEmail() != null ? gv.getEmail() : "", tim)) continue;
            }
            if (locMon != null && !"Tất cả".equals(locMon)) {
                String tenMonGV = monNames.getOrDefault(gv.getMaMon(), "");
                if (!tenMonGV.equals(locMon)) continue;
            }
            if (locLop != null && !"Tất cả".equals(locLop)) {
                String tenLopGV = gv.getMaLop() == null ? "" : lopNames.getOrDefault(String.valueOf(gv.getMaLop()), "");
                if (!tenLopGV.equals(locLop)) continue;
            }
            if (locNamHoc != null && !"Tất cả".equals(locNamHoc)) {
                if (gv.getMaNamHoc() == null || !gv.getMaNamHoc().equals(locNamHoc)) continue;
            }
            dsLoc.add(gv);
        }
        
        int stt = 1;
        for (giaovien gv : dsLoc) {
            String monName = monNames.getOrDefault(gv.getMaMon(), String.valueOf(gv.getMaMon()));
            String lopName = gv.getMaLop() == null ? "" : lopNames.getOrDefault(String.valueOf(gv.getMaLop()), String.valueOf(gv.getMaLop()));
            moHinhBang.addRow(new Object[]{
                gv.getGvId(), stt++, gv.getMaGV(), gv.getHoTen(), gv.getNgaySinh(), gv.getGioiTinh(),
                gv.getEmail(), gv.getSoDienThoai(), monName, lopName
            });
        }
        if (batLocTuKhoa && !duKyTu) {
            lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm");
            khungCuonBang.setViewportView(bangOverlay);
        } else if (moHinhBang.getRowCount() == 0) {
            lblOverlay.setText("Không tìm thấy dữ liệu");
            khungCuonBang.setViewportView(bangOverlay);
        } else {
            khungCuonBang.setViewportView(bangDuLieu);
        }
        bangDuLieu.repaint();
    }

    private void anCotGvId(JTable bang) {
        bang.getColumnModel().getColumn(0).setMinWidth(0);
        bang.getColumnModel().getColumn(0).setMaxWidth(0);
        bang.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private void thoatCheDoXoa() {
        cheDoXoa = false;
        dongChonXoa.clear();
        dongChonSua = -1;
        btnThem.setEnabled(true);
        btnSuaChinh.setEnabled(true);
        btnXoa.setText("Xóa");
        btnXoa.setEnabled(true);
        btnThoat.setVisible(false);
        btnBoChonTatCa.setVisible(false);
        lblSelectionCount.setVisible(false);
        bangDuLieu.repaint();
    }

    private void capNhatTrangThaiXoa() {
        if (dongChonXoa.isEmpty()) {
            lblSelectionCount.setText("Bấm vào các dòng trong bảng để chọn cần xóa");
            btnXoa.setText("Xác nhận xóa");
            btnXoa.setEnabled(false);
        } else {
            lblSelectionCount.setText("Đã chọn " + dongChonXoa.size() + " dòng — bấm \"Xác nhận xóa\"");
            btnXoa.setText("Xác nhận xóa");
            btnXoa.setEnabled(true);
        }
    }

    private int getMonMa(String tenMon) {
        for (String[] mon : monListTop) {
            if (mon[1].equals(tenMon)) return Integer.parseInt(mon[0]);
        }
        return 1;
    }

    private Integer getLopMa(String tenLop) {
        if (tenLop == null || tenLop.isEmpty()) return null;
        for (String[] lop : lopListTop) {
            if (lop[1].equals(tenLop)) return Integer.parseInt(lop[0]);
        }
        return null;
    }

    private void taiDuLieuGoc() {
        dsGoc.clear();
        dsGoc.addAll(dichVu.getAllGV());
    }

    // ==================== FORM ADD/EDIT (kept original) ====================
    
    private void moFormThemGV(DefaultTableModel moHinhBang) {
        JTextField txtHoTen = new JTextField();
        txtHoTen.setColumns(18);
        ((AbstractDocument) txtHoTen.getDocument()).setDocumentFilter(new locDoDai(50));
        JLabel lblErrorHoTen = new JLabel("Họ tên chỉ chứa chữ và tối đa 50 ký tự");
        lblErrorHoTen.setForeground(Color.RED);
        lblErrorHoTen.setVisible(false);
        txtHoTen.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validate() {
                String loi = dichVu.getHoTenError(txtHoTen.getText().trim());
                lblErrorHoTen.setVisible(loi != null);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validate(); }
        });
        JPanel hoTenWrapper = new JPanel(new BorderLayout());
        hoTenWrapper.add(txtHoTen, BorderLayout.NORTH);
        hoTenWrapper.add(lblErrorHoTen, BorderLayout.SOUTH);

        JComboBox<Integer> cbDay = new JComboBox<>();
        JComboBox<Integer> cbMonth = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1,12).boxed().toArray(Integer[]::new));
        JComboBox<Integer> cbYear = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1950,2010).boxed().toArray(Integer[]::new));
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("Ngày:"));
        datePanel.add(cbDay);
        datePanel.add(new JLabel("Tháng:"));
        datePanel.add(cbMonth);
        datePanel.add(new JLabel("Năm:"));
        datePanel.add(cbYear);
        ActionListener updateDays = e -> {
            Integer month = (Integer) cbMonth.getSelectedItem();
            Integer year = (Integer) cbYear.getSelectedItem();
            if (month == null || year == null) return;
            Integer selectedDay = (Integer) cbDay.getSelectedItem();
            int daysInMonth;
            switch (month) {
                case 2: daysInMonth = (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) ? 29 : 28; break;
                case 4: case 6: case 9: case 11: daysInMonth = 30; break;
                default: daysInMonth = 31;
            }
            cbDay.removeAllItems();
            for (int i = 1; i <= daysInMonth; i++) cbDay.addItem(i);
            if (selectedDay != null && selectedDay <= daysInMonth) cbDay.setSelectedItem(selectedDay);
            else cbDay.setSelectedItem(daysInMonth);
        };
        cbMonth.addActionListener(updateDays);
        cbYear.addActionListener(updateDays);
        cbMonth.setSelectedIndex(0); cbYear.setSelectedIndex(0); updateDays.actionPerformed(null);

        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        cbGioiTinh.setPreferredSize(new Dimension(220, 28));

        JLabel lblEmailAuto = new JLabel("<html>Email và mã GV được hệ thống<br>tự sinh sau khi thêm</html>");
        lblEmailAuto.setForeground(new Color(100, 100, 100));

        JTextField txtSoDienThoai = new JTextField(10);
        txtSoDienThoai.setColumns(18);
        ((AbstractDocument) txtSoDienThoai.getDocument()).setDocumentFilter(new locSoDienThoai(10));
        JLabel lblErrorSDT = new JLabel("SĐT phải đúng 10 chữ số");
        lblErrorSDT.setForeground(Color.RED);
        lblErrorSDT.setVisible(false);
        JLabel lblErrorSDTDuplicate = new JLabel("SĐT này đã tồn tại");
        lblErrorSDTDuplicate.setForeground(Color.RED);
        lblErrorSDTDuplicate.setVisible(false);
        txtSoDienThoai.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validate() {
                String soDT = txtSoDienThoai.getText().trim();
                String loi = dichVu.getSDTError(soDT);
                lblErrorSDT.setVisible(loi != null);
                if (loi == null && !soDT.isEmpty()) {
                    lblErrorSDTDuplicate.setVisible(dichVu.checkSDTExists(soDT, -1));
                } else lblErrorSDTDuplicate.setVisible(false);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validate(); }
        });
        JPanel sdtWrapper = new JPanel();
        sdtWrapper.setLayout(new BoxLayout(sdtWrapper, BoxLayout.Y_AXIS));
        sdtWrapper.add(txtSoDienThoai);
        sdtWrapper.add(lblErrorSDT);
        sdtWrapper.add(lblErrorSDTDuplicate);

        ArrayList<String[]> monList = dichVu.getMonList();
        ArrayList<String[]> monListFiltered = new ArrayList<>();
        for (String[] mon : monList) {
            if (!mon[0].equals("2")) monListFiltered.add(mon);
        }
        JComboBox<String> cbMon = new JComboBox<>(monListFiltered.stream().map(m -> m[1]).toArray(String[]::new));
        cbMon.setPreferredSize(new Dimension(220, 28));

        ArrayList<String[]> lopList = dichVu.getLopList();
        JComboBox<String> cbLop = new JComboBox<>(lopList.stream().map(l -> l[1]).toArray(String[]::new));
        cbLop.addItem("Không chủ nhiệm");
        cbLop.setPreferredSize(new Dimension(220, 28));

        ArrayList<String> namHocList = dichVu.getNamHocList();
        JComboBox<String> cbNamHoc = new JComboBox<>(namHocList.toArray(new String[0]));
        cbNamHoc.setPreferredSize(new Dimension(220, 28));

        JLabel lblErrorChuNhiem = new JLabel("Lớp này đã có GVCN trong năm học này");
        lblErrorChuNhiem.setForeground(Color.RED);
        lblErrorChuNhiem.setVisible(false);
        JPanel lopWrapper = new JPanel(new BorderLayout());
        lopWrapper.add(cbLop, BorderLayout.NORTH);
        lopWrapper.add(lblErrorChuNhiem, BorderLayout.SOUTH);
        Runnable checkChuNhiem = () -> {
            String maLopName = cbLop.getSelectedItem().toString();
            if (maLopName.equals("Không chủ nhiệm")) lblErrorChuNhiem.setVisible(false);
            else {
                int selectedIndex = cbLop.getSelectedIndex();
                if (selectedIndex >= 0 && selectedIndex < lopList.size()) {
                    lblErrorChuNhiem.setVisible(dichVu.checkChuNhiem(lopList.get(selectedIndex)[0], cbNamHoc.getSelectedItem().toString()));
                } else lblErrorChuNhiem.setVisible(false);
            }
        };
        cbLop.addActionListener(e -> checkChuNhiem.run());
        cbNamHoc.addActionListener(e -> checkChuNhiem.run());
        checkChuNhiem.run();

        Object[] noiDung = {
            "Họ tên:", hoTenWrapper, datePanel, "Giới tính:", cbGioiTinh,
            "Email / Mã GV:", lblEmailAuto, "Số điện thoại:", sdtWrapper,
            "Môn học phụ trách:", cbMon, "Lớp phụ trách:", lopWrapper, "Năm học:", cbNamHoc
        };

        while (true) {
            JOptionPane khungThongBao = new JOptionPane(noiDung, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
            JDialog hopThoai = khungThongBao.createDialog(this, "Thêm giáo viên");
            hopThoai.setResizable(false);
            hopThoai.setSize(470, 520);
            hopThoai.setLocationRelativeTo(this);
            hopThoai.getRootPane().setDefaultButton(null);
            hopThoai.setVisible(true);
            
            Object khungThongBaoValue = khungThongBao.getValue();
            int luaChon = (khungThongBaoValue instanceof Integer) ? (Integer) khungThongBaoValue : JOptionPane.CLOSED_OPTION;
            if (luaChon != JOptionPane.OK_OPTION) break;

            String hoTen = txtHoTen.getText().trim();
            Integer day = (Integer) cbDay.getSelectedItem();
            Integer month = (Integer) cbMonth.getSelectedItem();
            Integer year = (Integer) cbYear.getSelectedItem();
            String ngaySinh = String.format("%04d-%02d-%02d", year, month, day);
            String gioiTinh = cbGioiTinh.getSelectedItem().toString();
            String soDT = txtSoDienThoai.getText().trim();
            String maMon = monListFiltered.get(cbMon.getSelectedIndex())[0];
            String maLopName = cbLop.getSelectedItem().toString();
            String maLop = maLopName.equals("Không chủ nhiệm") ? null : lopList.get(cbLop.getSelectedIndex())[0];
            String maNamHoc = cbNamHoc.getSelectedItem().toString();

            gvsv.GVResult ketQuaXuLy = dichVu.addGV(hoTen,
                LocalDate.of(year, month, day), gioiTinh, soDT,
                Integer.parseInt(maMon), maLop, maNamHoc);
            if (ketQuaXuLy.success && ketQuaXuLy.gv != null) {
                JOptionPane.showMessageDialog(this, ketQuaXuLy.message);
                lblErrorChuNhiem.setVisible(false);
                giaovien gvMoi = ketQuaXuLy.gv;
                String monName = monList.get(cbMon.getSelectedIndex())[1];
                String lopName = maLopName.equals("Không chủ nhiệm") ? "" : maLopName;
                dsGoc.add(gvMoi);
                apDungLocBang();
                break;
            } else {
                JOptionPane.showMessageDialog(this, "Kiểm tra lại thông tin", "Lỗi", JOptionPane.ERROR_MESSAGE);
                continue;
            }
        }
    }
}