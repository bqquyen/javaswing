package ui.admin;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.hocsinh;
import service.hssv;
import ui.util.locDoDai;
import ui.util.timKiem;
import ui.util.CauHinhGiaoDien;

public class HSTheoLopUI extends JFrame {
    private final hssv dichVu = new hssv();
    private final int maLop;
    private final String maNamHoc;
    private final String tenLop;
    private final boolean xoaHoanToan;

    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private int dongDangChonSua = -1;
    private boolean cheDoSua = false;
    private boolean cheDoXoa = false;
    private final Set<Integer> dongChonXoa = new HashSet<>();
    private JLabel lblHuongDan;
    private JButton btnSuaChinh, btnSua, btnXoa, btnThoat, btnBoChonTatCa, btnThem, btnThoatSua;
    private final List<hocsinh> dsGoc = new ArrayList<>();
    private JTextField txtTimTen;
    private JComboBox<String> cbGioiTinh, cbSapXep;
    private JComboBox<Integer> cbNgay, cbThang, cbNam;
    private JScrollPane khungCuonBang;
    private JPanel bangOverlay;
    private JLabel lblOverlay;
    private JPanel nutBanDauPanel, nutSuaPanel, nutCardPanel;
    private static final DateTimeFormatter FMT_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public HSTheoLopUI(int maLop, String tenLop, String maNamHoc) {
        this(maLop, tenLop, maNamHoc, true);
    }

    public HSTheoLopUI(int maLop, String tenLop, String maNamHoc, boolean xoaHoanToan) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.maNamHoc = maNamHoc;
        this.xoaHoanToan = xoaHoanToan;
        khoiTao();
    }

    private void khoiTao() {
        setTitle("Học sinh — " + tenLop + " (" + maNamHoc + ")");
        setSize(900, 550);
        setLocationRelativeTo(null);

        String[] tenCot = {"STT", "Mã HS", "Họ tên", "Ngày sinh", "Giới tính", "Email"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        taiDuLieuGoc();

        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangDuLieu.setDefaultEditor(Object.class, null);
        bangDuLieu.getColumnModel().getColumn(0).setPreferredWidth(45);
        bangDuLieu.getColumnModel().getColumn(1).setPreferredWidth(95);
        bangDuLieu.getColumnModel().getColumn(2).setPreferredWidth(200);
        bangDuLieu.getColumnModel().getColumn(5).setPreferredWidth(280);

        bangDuLieu.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (cheDoXoa && dongChonXoa.contains(row)) {
                    c.setBackground(new Color(255, 255, 0));
                    c.setForeground(Color.BLACK);
                } else if (cheDoSua && row == dongDangChonSua) {
                    c.setBackground(new Color(144, 238, 144));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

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
                        if (dongDangChonSua == dong) {
                            dongDangChonSua = -1;
                        } else {
                            dongDangChonSua = dong;
                        }
                        capNhatTrangThaiSua();
                        bangDuLieu.repaint();
                    }
                } else {
                    if (dong < 0) {
                        dongDangChonSua = -1;
                    }
                }
            }
        });

        JPanel bangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtTimTen = new JTextField(12);
        ((AbstractDocument) txtTimTen.getDocument()).setDocumentFilter(new locDoDai(50));
        cbGioiTinh = new JComboBox<>(new String[]{"Tất cả", "Nam", "Nữ"});
        cbNgay = new JComboBox<>();
        cbThang = new JComboBox<>();
        cbNam = new JComboBox<>();
        themTatCaCombo(cbNgay);
        themTatCaCombo(cbThang);
        themTatCaCombo(cbNam);
        for (int i = 1; i <= 31; i++) cbNgay.addItem(i);
        for (int i = 1; i <= 12; i++) cbThang.addItem(i);
        for (int y = 2005; y <= 2015; y++) cbNam.addItem(y);
        cbSapXep = new JComboBox<>(new String[]{"Tất cả", "Tên A → Z", "Tên Z → A"});
        bangLoc.add(new JLabel("Tìm tên/ mã:"));
        bangLoc.add(txtTimTen);
        bangLoc.add(new JLabel("Giới tính:"));
        bangLoc.add(cbGioiTinh);
        bangLoc.add(new JLabel("Ngày"));
        bangLoc.add(cbNgay);
        bangLoc.add(new JLabel("Tháng"));
        bangLoc.add(cbThang);
        bangLoc.add(new JLabel("Năm"));
        bangLoc.add(cbNam);
        bangLoc.add(new JLabel("Sắp xếp:"));
        bangLoc.add(cbSapXep);

        DocumentListener locL = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungLoc(); }
            public void removeUpdate(DocumentEvent e) { apDungLoc(); }
            public void changedUpdate(DocumentEvent e) { apDungLoc(); }
        };
        txtTimTen.getDocument().addDocumentListener(locL);
        cbGioiTinh.addActionListener(e -> apDungLoc());
        cbNgay.addActionListener(e -> apDungLoc());
        cbThang.addActionListener(e -> apDungLoc());
        cbNam.addActionListener(e -> apDungLoc());
        cbSapXep.addActionListener(e -> apDungLoc());

        JButton btnQuayLai = new JButton("← Chọn lớp khác");
        btnQuayLai.addActionListener(e -> dispose());

        btnThem = new JButton("Thêm");
        btnThem.addActionListener(e -> themHS());

        btnSuaChinh = new JButton("Sửa");
        btnSuaChinh.addActionListener(e -> batDauCheDoSua());

        btnSua = new JButton("Sửa");
        btnSua.setEnabled(false);
        btnSua.addActionListener(e -> {
            if (dongDangChonSua >= 0) suaHS(dongDangChonSua);
        });

        btnThoatSua = new JButton("Thoát");
        btnThoatSua.addActionListener(e -> thoatCheDoSua());

        btnXoa = new JButton("Xóa");
        btnXoa.addActionListener(e -> xuLyNutXoa());

        btnThoat = new JButton("Thoát chế độ xóa");
        btnThoat.setVisible(false);
        btnThoat.addActionListener(e -> thoatCheDoXoa());

        btnBoChonTatCa = new JButton("Bỏ chọn tất cả");
        btnBoChonTatCa.setVisible(false);
        btnBoChonTatCa.addActionListener(e -> {
            dongChonXoa.clear();
            capNhatTrangThaiXoa();
            bangDuLieu.repaint();
        });

        lblHuongDan = new JLabel(" ");
        lblHuongDan.setForeground(new Color(180, 80, 0));
        lblHuongDan.setVisible(false);

        // Button panels with CardLayout (like admin teacher edit)
        JPanel nutBanDau = new JPanel();
        nutBanDau.add(btnQuayLai);
        nutBanDau.add(btnThem);
        nutBanDau.add(btnSuaChinh);
        nutBanDau.add(btnXoa);
        nutBanDau.add(btnBoChonTatCa);
        nutBanDau.add(btnThoat);
        nutBanDau.add(lblHuongDan);
        this.nutBanDauPanel = nutBanDau;

        JPanel nutSua = new JPanel();
        nutSua.add(btnSua);
        nutSua.add(btnThoatSua);
        nutSua.setVisible(false);
        this.nutSuaPanel = nutSua;

        nutCardPanel = new JPanel(new CardLayout());
        nutCardPanel.add(nutBanDau, "banDau");
        nutCardPanel.add(nutSua, "sua");

        lblOverlay = new JLabel("Không tìm thấy dữ liệu", SwingConstants.CENTER);
        lblOverlay.setFont(new Font("Arial", Font.ITALIC, 18));
        lblOverlay.setForeground(new Color(150, 150, 150));
        bangOverlay = new JPanel(new BorderLayout());
        bangOverlay.add(lblOverlay, BorderLayout.CENTER);

        khungCuonBang = new JScrollPane(bangDuLieu);

        add(bangLoc, BorderLayout.NORTH);
        add(khungCuonBang, BorderLayout.CENTER);
        add(nutCardPanel, BorderLayout.SOUTH);
        apDungLoc();
        CauHinhGiaoDien.prepareFrame(this);
    }

    private void batDauCheDoSua() {
        cheDoSua = true;
        dongDangChonSua = -1;
        CardLayout cl = (CardLayout) nutCardPanel.getLayout();
        cl.show(nutCardPanel, "sua");
        capNhatTrangThaiSua();
        bangDuLieu.repaint();
    }

    private void thoatCheDoSua() {
        cheDoSua = false;
        dongDangChonSua = -1;
        CardLayout cl = (CardLayout) nutCardPanel.getLayout();
        cl.show(nutCardPanel, "banDau");
        bangDuLieu.repaint();
    }

    private void capNhatTrangThaiSua() {
        btnSua.setEnabled(dongDangChonSua >= 0 && !cheDoXoa);
    }

    private void capNhatOverlayTimKiem(String tim) {
        if (!tim.isEmpty() && timKiem.boDau(tim).length() < 2) {
            lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm");
            khungCuonBang.setViewportView(bangOverlay);
            return;
        }
        if (moHinhBang.getRowCount() == 0) {
            lblOverlay.setText("Không tìm thấy dữ liệu");
            khungCuonBang.setViewportView(bangOverlay);
        } else {
            khungCuonBang.setViewportView(bangDuLieu);
            SwingUtilities.invokeLater(() -> CauHinhGiaoDien.autoFitTableColumns(bangDuLieu));
        }
    }

    private void themTatCaCombo(JComboBox<Integer> cb) {
        cb.addItem(null);
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) setText("Tất cả");
                return c;
            }
        });
    }

    private void taiDuLieuGoc() {
        dsGoc.clear();
        dsGoc.addAll(dichVu.getHSByLop(maLop, maNamHoc));
    }

    private void apDungLoc() {
        if (cheDoXoa) thoatCheDoXoa();
        if (cheDoSua) thoatCheDoSua();
        dongDangChonSua = -1;
        moHinhBang.setRowCount(0);

        String tim = txtTimTen.getText().trim();
        String gt = (String) cbGioiTinh.getSelectedItem();
        Integer ngay = (Integer) cbNgay.getSelectedItem();
        Integer thang = (Integer) cbThang.getSelectedItem();
        Integer nam = (Integer) cbNam.getSelectedItem();
        int sapIdx = cbSapXep.getSelectedIndex();

        List<hocsinh> loc = new ArrayList<>();
        boolean batLocTuKhoa = !tim.isEmpty();
        boolean duKyTu = timKiem.boDau(tim).length() >= 2;
        for (hocsinh hs : dsGoc) {
            if (batLocTuKhoa) {
                if (!duKyTu) continue;
                if (!timKiem.khopSearch(hs.getHoTen(), tim) && !timKiem.khopSearch(hs.getMaHS(), tim)) continue;
            }
            if (!"Tất cả".equals(gt) && !gt.equals(hs.getGioiTinh())) continue;
            if (ngay != null && hs.getNgaySinh().getDayOfMonth() != ngay) continue;
            if (thang != null && hs.getNgaySinh().getMonthValue() != thang) continue;
            if (nam != null && hs.getNgaySinh().getYear() != nam) continue;
            loc.add(hs);
        }
        if (sapIdx == 2) {
            loc.sort(Comparator.comparing(hocsinh::getHoTen).reversed());
        } else if (sapIdx == 1) {
            loc.sort(Comparator.comparing(hocsinh::getHoTen));
        }

        int stt = 1;
        for (hocsinh hs : loc) {
            moHinhBang.addRow(new Object[]{
                stt++, hs.getMaHS(), hs.getHoTen(), hs.getNgaySinh().format(FMT_NGAY),
                hs.getGioiTinh(), hs.getEmail() != null ? hs.getEmail() : ""
            });
        }
        capNhatOverlayTimKiem(tim);
        bangDuLieu.repaint();
    }

    private void xuLyNutXoa() {
        if (!cheDoXoa) {
            if (cheDoSua) thoatCheDoSua();
            cheDoXoa = true;
            dongChonXoa.clear();
            dongDangChonSua = -1;
            btnThem.setEnabled(false);
            btnSuaChinh.setEnabled(false);
            btnThoat.setVisible(true);
            btnBoChonTatCa.setVisible(true);
            lblHuongDan.setVisible(true);
            capNhatTrangThaiXoa();
            bangDuLieu.repaint();
            return;
        }
        if (dongChonXoa.isEmpty()) return;
        int xacNhan = JOptionPane.showConfirmDialog(this,
            "Xóa " + dongChonXoa.size() + " học sinh đã chọn?",
            "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) return;
        TreeSet<Integer> sapXep = new TreeSet<>((a, b) -> b - a);
        sapXep.addAll(dongChonXoa);
        for (int dong : sapXep) {
            String maHS = moHinhBang.getValueAt(dong, 1).toString();
            boolean ok = xoaHoanToan ? dichVu.deleteHS(maHS) : dichVu.removeHSFromLop(maHS, maLop, maNamHoc);
            if (ok) moHinhBang.removeRow(dong);
        }
        JOptionPane.showMessageDialog(this, "Xóa thành công!");
        thoatCheDoXoa();
        taiDuLieuGoc();
        apDungLoc();
    }

    private void thoatCheDoXoa() {
        cheDoXoa = false;
        dongChonXoa.clear();
        dongDangChonSua = -1;
        btnThem.setEnabled(true);
        btnSuaChinh.setEnabled(true);
        btnXoa.setText("Xóa");
        btnXoa.setEnabled(true);
        btnThoat.setVisible(false);
        btnBoChonTatCa.setVisible(false);
        lblHuongDan.setVisible(false);
        bangDuLieu.repaint();
    }

    private void capNhatTrangThaiXoa() {
        if (dongChonXoa.isEmpty()) {
            lblHuongDan.setText("Bấm vào các dòng trong bảng để chọn cần xóa");
            btnXoa.setText("Xác nhận xóa");
            btnXoa.setEnabled(false);
        } else {
            lblHuongDan.setText("Đã chọn " + dongChonXoa.size() + " dòng — bấm \"Xác nhận xóa\"");
            btnXoa.setText("Xác nhận xóa");
            btnXoa.setEnabled(true);
        }
    }

    private JPanel taoPanelNgaySinh(LocalDate ngaySinhGoc) {
        JComboBox<Integer> cbDay = new JComboBox<>();
        JComboBox<Integer> cbMonth = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1, 12).boxed().toArray(Integer[]::new));
        JComboBox<Integer> cbYear = new JComboBox<>(java.util.stream.IntStream.rangeClosed(2005, 2015).boxed().toArray(Integer[]::new));
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("Ngày:")); datePanel.add(cbDay);
        datePanel.add(new JLabel("Tháng:")); datePanel.add(cbMonth);
        datePanel.add(new JLabel("Năm:")); datePanel.add(cbYear);
        java.awt.event.ActionListener updateDays = e -> {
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
        if (ngaySinhGoc != null) {
            cbMonth.setSelectedItem(ngaySinhGoc.getMonthValue());
            cbYear.setSelectedItem(ngaySinhGoc.getYear());
            updateDays.actionPerformed(null);
            cbDay.setSelectedItem(ngaySinhGoc.getDayOfMonth());
        } else {
            cbYear.setSelectedItem(2012);
            updateDays.actionPerformed(null);
        }
        datePanel.putClientProperty("cbDay", cbDay);
        datePanel.putClientProperty("cbMonth", cbMonth);
        datePanel.putClientProperty("cbYear", cbYear);
        return datePanel;
    }

    @SuppressWarnings("unchecked")
    private LocalDate layNgaySinhTuPanel(JPanel datePanel) {
        JComboBox<Integer> cbDay = (JComboBox<Integer>) datePanel.getClientProperty("cbDay");
        JComboBox<Integer> cbMonth = (JComboBox<Integer>) datePanel.getClientProperty("cbMonth");
        JComboBox<Integer> cbYear = (JComboBox<Integer>) datePanel.getClientProperty("cbYear");
        return LocalDate.of((Integer) cbYear.getSelectedItem(), (Integer) cbMonth.getSelectedItem(), (Integer) cbDay.getSelectedItem());
    }

    private void themHS() {
        JTextField txtMaHS = new JTextField();
        ((AbstractDocument) txtMaHS.getDocument()).setDocumentFilter(new locDoDai(20));
        JLabel lblLoiMaHS = new JLabel("Mã HS: VS + 6 chữ số (vd: VS052011)");
        lblLoiMaHS.setForeground(Color.RED);
        lblLoiMaHS.setVisible(false);
        txtMaHS.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void validate() {
                String loi = dichVu.getMaHSError(txtMaHS.getText().trim());
                boolean trung = loi == null && dichVu.checkMaHSExists(txtMaHS.getText().trim().toUpperCase());
                lblLoiMaHS.setText(trung ? "Mã học sinh đã tồn tại" : (loi != null ? loi : ""));
                lblLoiMaHS.setVisible(trung || loi != null);
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { validate(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { validate(); }
        });
        JPanel maHSWrapper = new JPanel(new BorderLayout());
        maHSWrapper.add(txtMaHS, BorderLayout.NORTH);
        maHSWrapper.add(lblLoiMaHS, BorderLayout.SOUTH);
        JTextField txtHoTen = new JTextField();
        ((AbstractDocument) txtHoTen.getDocument()).setDocumentFilter(new locDoDai(50));
        JPanel datePanel = taoPanelNgaySinh(null);
        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        JLabel lblEmailAuto = new JLabel("Email tự sinh; học sinh được gán vào lớp " + tenLop);
        lblEmailAuto.setForeground(new Color(100, 100, 100));
        Object[] noiDung = {"Mã HS:", maHSWrapper, "Họ tên:", txtHoTen, datePanel, "Giới tính:", cbGioiTinh, "Ghi chú:", lblEmailAuto};
        if (JOptionPane.showConfirmDialog(this, noiDung, "Thêm học sinh", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        hssv.HSResult ketQua = dichVu.addHS(
            txtMaHS.getText().trim().toUpperCase(), txtHoTen.getText().trim(),
            layNgaySinhTuPanel(datePanel), (String) cbGioiTinh.getSelectedItem(), maLop, maNamHoc);
        if (ketQua.success) {
            JOptionPane.showMessageDialog(this, ketQua.message);
            taiDuLieuGoc();
            apDungLoc();
        } else {
            JOptionPane.showMessageDialog(this, ketQua.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void suaHS(int dong) {
        String maHS = moHinhBang.getValueAt(dong, 1).toString();
        hocsinh hs = dichVu.getHSByMa(maHS);
        if (hs == null) return;

        // Họ tên
        JTextField txtHoTen = new JTextField(hs.getHoTen());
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

        // Ngày sinh
        LocalDate ns = hs.getNgaySinh();
        int d = ns.getDayOfMonth(), m = ns.getMonthValue(), y = ns.getYear();
        JComboBox<Integer> cbDay = new JComboBox<>();
        JComboBox<Integer> cbMonth = new JComboBox<>(java.util.stream.IntStream.rangeClosed(1,12).boxed().toArray(Integer[]::new));
        JComboBox<Integer> cbYear = new JComboBox<>(java.util.stream.IntStream.rangeClosed(2005,2015).boxed().toArray(Integer[]::new));
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.add(new JLabel("Ngày:")); datePanel.add(cbDay);
        datePanel.add(new JLabel("Tháng:")); datePanel.add(cbMonth);
        datePanel.add(new JLabel("Năm:")); datePanel.add(cbYear);
        java.awt.event.ActionListener updateDays = e -> {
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

        // Giới tính
        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
        cbGioiTinh.setSelectedItem(hs.getGioiTinh());
        cbGioiTinh.setPreferredSize(new Dimension(220, 28));

        // Mã HS và Email (read-only)
        JLabel lblMaHS = new JLabel(maHS);
        JLabel lblEmail = new JLabel(hs.getEmail() != null ? hs.getEmail() : "");

        Object[] noiDung = {
            "Họ tên:", hoTenWrapper, datePanel,
            "Giới tính:", cbGioiTinh,
            "Mã HS:", lblMaHS,
            "Email:", lblEmail
        };

        while (true) {
            JOptionPane pane = new JOptionPane(noiDung, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
            JDialog dialog = pane.createDialog(this, "Sửa học sinh");
            dialog.setResizable(false);
            dialog.setSize(450, 350);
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

            if (dichVu.getHoTenError(hoTen) != null) {
                JOptionPane.showMessageDialog(dialog, "Họ tên không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                continue;
            }
            if (day == null || month == null || year == null) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn đầy đủ ngày sinh!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                continue;
            }

            LocalDate ngaySinh = LocalDate.of(year, month, day);
            String gioiTinh = cbGioiTinh.getSelectedItem().toString();

            hssv.HSResult ketQua = dichVu.updateHS(maHS, hoTen, ngaySinh, gioiTinh);
            if (ketQua.success) {
                JOptionPane.showMessageDialog(this, "Sửa thành công!");
                taiDuLieuGoc();
                apDungLoc();
            } else {
                JOptionPane.showMessageDialog(this, ketQua.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
            break;
        }
    }
}