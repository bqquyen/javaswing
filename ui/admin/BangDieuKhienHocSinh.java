package ui.admin;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import dao.lopdao;
import dao.lopdao.KhoiItem;
import dao.lopdao.LopNamHoc;
import dao.hsdao;
import model.hocsinh;
import service.lopsv;
import ui.util.locDoDai;
import ui.util.timKiem;

public class BangDieuKhienHocSinh extends JPanel {
    private final lopsv lSvc = new lopsv();
    private JComboBox<String> cbNamHoc;
    private JComboBox<KhoiItem> cbKhoi;
    private JTextField txtTimLop;
    private JPanel bangLop;
    private List<LopNamHoc> dsLocHien = new ArrayList<>();

    public BangDieuKhienHocSinh() {
        setLayout(new BorderLayout());
        JPanel bangLoc = new JPanel(new BorderLayout(0, 6));
        JPanel hangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cbNamHoc = new JComboBox<>();
        cbNamHoc.addItem("Tất cả");
        for (String nh : lSvc.getAllNamHoc()) cbNamHoc.addItem(nh);

        cbKhoi = new JComboBox<>();
        themTatCaCombo(cbKhoi);
        for (KhoiItem k : lSvc.getAllKhoi()) cbKhoi.addItem(k);

        txtTimLop = new JTextField(14);
        hangLoc.add(new JLabel("Năm học:"));
        hangLoc.add(cbNamHoc);
        hangLoc.add(new JLabel("Khối:"));
        hangLoc.add(cbKhoi);
        hangLoc.add(new JLabel("Tên lớp:"));
        hangLoc.add(txtTimLop);

        JButton btnThemLop = new JButton("Thêm lớp");
        JButton btnSuaLop = new JButton("Sửa lớp");
        JButton btnXoaLop = new JButton("Xóa lớp");
        JButton btnTraCuu = new JButton("Tra cứu học sinh");
        btnThemLop.addActionListener(e -> themLop());
        btnSuaLop.addActionListener(e -> suaLop());
        btnXoaLop.addActionListener(e -> xoaLop());
        btnTraCuu.addActionListener(e -> moDialogTraCuuHS());
        btnTraCuu.setBackground(new Color(0x3451a8));
        btnTraCuu.setForeground(Color.WHITE);
        btnTraCuu.setFocusPainted(false);

        hangNut.add(btnThemLop);
        hangNut.add(btnSuaLop);
        hangNut.add(btnXoaLop);

        bangLoc.add(hangLoc, BorderLayout.NORTH);
        bangLoc.add(hangNut, BorderLayout.SOUTH);

        DocumentListener locListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { taiDanhSachLop(); }
            public void removeUpdate(DocumentEvent e) { taiDanhSachLop(); }
            public void changedUpdate(DocumentEvent e) { taiDanhSachLop(); }
        };
        txtTimLop.getDocument().addDocumentListener(locListener);
        cbNamHoc.addActionListener(e -> taiDanhSachLop());
        cbKhoi.addActionListener(e -> taiDanhSachLop());

        bangLop = new JPanel();
        bangLop.setLayout(new BoxLayout(bangLop, BoxLayout.Y_AXIS));
        bangLop.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 24));

        JLabel lblHuongDan = new JLabel("Bấm vào tên lớp để vào quản lý học sinh", JLabel.CENTER);
        lblHuongDan.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JPanel trungTam = new JPanel(new BorderLayout());
        trungTam.add(lblHuongDan, BorderLayout.NORTH);
        trungTam.add(new JScrollPane(bangLop), BorderLayout.CENTER);

        JPanel bangDuoi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bangDuoi.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(210, 210, 210)));
        bangDuoi.add(btnTraCuu);

        add(bangLoc, BorderLayout.NORTH);
        add(trungTam, BorderLayout.CENTER);
        add(bangDuoi, BorderLayout.SOUTH);
        taiDanhSachLop();
    }

    private void themTatCaCombo(JComboBox<KhoiItem> cb) {
        cb.addItem(null);
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "Tất cả" : value.toString());
                return c;
            }
        });
    }

    private String layNamHocLoc() {
        Object chon = cbNamHoc.getSelectedItem();
        if (chon == null || "Tất cả".equals(chon.toString())) return null;
        return chon.toString();
    }

    private Integer layMaKhoiLoc() {
        KhoiItem k = (KhoiItem) cbKhoi.getSelectedItem();
        return k == null ? null : k.maKhoi;
    }

    private void taiDanhSachLop() {
        bangLop.removeAll();
        dsLocHien.clear();
        String tim = txtTimLop.getText().trim();
        List<LopNamHoc> ds = lSvc.getLopNamHocFiltered(layNamHocLoc(), layMaKhoiLoc(), null);
        for (LopNamHoc ln : ds) {
            if (!tim.isEmpty() && !timKiem.khop(ln.tenLop, tim) && !timKiem.khop(ln.hienThi(), tim)) continue;
            dsLocHien.add(ln);
        }

        if (dsLocHien.isEmpty()) {
            bangLop.add(new JLabel("Không có lớp phù hợp bộ lọc.", JLabel.CENTER));
        } else {
            for (LopNamHoc ln : dsLocHien) {
                JButton btn = new JButton(ln.hienThi());
                btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                btn.setMaximumSize(new Dimension(620, 44));
                btn.setFont(new Font("Arial", Font.PLAIN, 15));
                btn.addActionListener(e -> new HSTheoLopUI(ln.maLop, ln.tenLop, ln.maNamHoc).setVisible(true));
                bangLop.add(btn);
                bangLop.add(Box.createVerticalStrut(8));
            }
        }
        bangLop.revalidate();
        bangLop.repaint();
    }

    /** Dialog chọn lớp + năm học từ dsLocHien */
    private LopNamHoc chonLopVaNamDialog(String tieuDe) {
        if (dsLocHien.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có lớp nào.", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        JComboBox<LopNamHoc> cboLop = new JComboBox<>(dsLocHien.toArray(new LopNamHoc[0]));
        cboLop.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LopNamHoc) setText(((LopNamHoc) value).hienThi());
                return c;
            }
        });

        int ok = JOptionPane.showConfirmDialog(this, new Object[]{tieuDe, cboLop}, tieuDe,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return null;

        return (LopNamHoc) cboLop.getSelectedItem();
    }

    private void themLop() {
        List<KhoiItem> dsKhoi = lSvc.getAllKhoi();
        JComboBox<KhoiItem> cboKhoi = new JComboBox<>();
        for (KhoiItem k : dsKhoi) cboKhoi.addItem(k);
        JComboBox<String> cboChu = new JComboBox<>(new String[]{"A", "B", "C"});
        JComboBox<String> cboSo = new JComboBox<>();
        for (int i = 1; i <= 9; i++) cboSo.addItem(String.valueOf(i));
        JComboBox<String> cboNH = new JComboBox<>();
        for (String nh : lSvc.getAllNamHoc()) cboNH.addItem(nh);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Khối:"));
        panel.add(cboKhoi);
        panel.add(new JLabel("Chữ:"));
        panel.add(cboChu);
        panel.add(new JLabel("Số:"));
        panel.add(cboSo);
        panel.add(new JLabel("Năm học:"));
        panel.add(cboNH);

        int luaChon = JOptionPane.showConfirmDialog(this, panel, "Thêm lớp",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (luaChon != JOptionPane.OK_OPTION) return;

        try {
            KhoiItem khoi = (KhoiItem) cboKhoi.getSelectedItem();
            String chu = (String) cboChu.getSelectedItem();
            String so = (String) cboSo.getSelectedItem();
            String namHoc = (String) cboNH.getSelectedItem();

            int maKhoi = khoi.maKhoi;
            String soKhoiStr = khoi.tenKhoi.replaceAll("\\D+", "");
            String tenLop = soKhoiStr + chu + so;

            if (lSvc.isLopExists(tenLop, maKhoi)) {
                JOptionPane.showMessageDialog(this,
                        "Lớp " + tenLop + " (" + khoi.tenKhoi + ") đã tồn tại!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Integer maLop = lSvc.addLop(tenLop, maKhoi);
            if (maLop != null) {
                lSvc.addLopNamHoc(maLop, namHoc);
                JOptionPane.showMessageDialog(this, "Thêm lớp " + tenLop + " (" + namHoc + ") thành công!");
                taiDanhSachLop();
            } else {
                JOptionPane.showMessageDialog(this, "Không thêm được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thêm được lớp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaLop() {
        LopNamHoc ln = chonLopVaNamDialog("Chọn lớp cần sửa:");
        if (ln == null) return;

        String tenCu = ln.tenLop;
        int maKhoiCu = ln.maKhoi;
        String namCu = ln.maNamHoc;

        String chuCu = "", soCu = "";
        if (tenCu.length() >= 2) {
            String phanSo = tenCu.replaceAll("^\\d+", "");
            if (phanSo.length() >= 1) {
                chuCu = phanSo.substring(0, 1);
                soCu = phanSo.length() > 1 ? phanSo.substring(1) : "";
            }
        }

        List<KhoiItem> dsKhoi = lSvc.getAllKhoi();
        JComboBox<KhoiItem> cboKhoi = new JComboBox<>();
        for (KhoiItem k : dsKhoi) cboKhoi.addItem(k);
        for (int i = 0; i < cboKhoi.getItemCount(); i++) {
            if (cboKhoi.getItemAt(i).maKhoi == maKhoiCu) {
                cboKhoi.setSelectedIndex(i);
                break;
            }
        }
        JComboBox<String> cboChu = new JComboBox<>(new String[]{"A", "B", "C"});
        if (!chuCu.isEmpty()) cboChu.setSelectedItem(chuCu);
        JComboBox<String> cboSo = new JComboBox<>();
        for (int i = 1; i <= 9; i++) cboSo.addItem(String.valueOf(i));
        if (!soCu.isEmpty()) cboSo.setSelectedItem(soCu);
        JComboBox<String> cboNH = new JComboBox<>();
        for (String nh : lSvc.getAllNamHoc()) cboNH.addItem(nh);
        cboNH.setSelectedItem(namCu);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Khối:"));
        panel.add(cboKhoi);
        panel.add(new JLabel("Chữ:"));
        panel.add(cboChu);
        panel.add(new JLabel("Số:"));
        panel.add(cboSo);
        panel.add(new JLabel("Năm học:"));
        panel.add(cboNH);

        int luaChon = JOptionPane.showConfirmDialog(this, panel, "Sửa lớp " + ln.hienThi(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (luaChon != JOptionPane.OK_OPTION) return;

        KhoiItem khoiMoi = (KhoiItem) cboKhoi.getSelectedItem();
        String chuMoi = (String) cboChu.getSelectedItem();
        String soMoi = (String) cboSo.getSelectedItem();
        String namMoi = (String) cboNH.getSelectedItem();
        int maKhoiMoi = khoiMoi.maKhoi;
        String soKhoiStr = khoiMoi.tenKhoi.replaceAll("\\D+", "");
        String tenMoi = soKhoiStr + chuMoi + soMoi;

        if (!tenMoi.equals(tenCu) || maKhoiMoi != maKhoiCu) {
            if (lSvc.isLopExists(tenMoi, maKhoiMoi)) {
                JOptionPane.showMessageDialog(this,
                        "Lớp " + tenMoi + " (" + khoiMoi.tenKhoi + ") đã tồn tại!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        boolean ok = lSvc.updateTenLop(ln.maLop, tenMoi);
        if (maKhoiMoi != maKhoiCu) {
            ok = ok && lSvc.updateKhoiLop(ln.maLop, maKhoiMoi);
        }
        // Xử lý thay đổi năm học
        if (!namMoi.equals(namCu)) {
            ok = ok && lSvc.updateNamHocChoLop(ln.maLop, namCu, namMoi);
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Sửa lớp " + tenMoi + " (" + namMoi + ") thành công!");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không sửa được lớp. Có thể năm học mới đã có học sinh/phân công trùng dữ liệu.",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaLop() {
        LopNamHoc ln = chonLopVaNamDialog("Chọn lớp cần xóa:");
        if (ln == null) return;

        int xn = JOptionPane.showConfirmDialog(this,
                "Xóa lớp \"" + ln.tenLop + "\" năm học " + ln.maNamHoc + "?\n"
                + "Dữ liệu học sinh, điểm, phân công của năm này sẽ bị xóa.\n"
                + "Các năm khác không bị ảnh hưởng.",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (xn != JOptionPane.YES_OPTION) return;

        if (lSvc.deleteLopByYear(ln.maLop, ln.maNamHoc)) {
            JOptionPane.showMessageDialog(this, "Xóa lớp \"" + ln.tenLop + "\" (" + ln.maNamHoc + ") thành công!");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this, "Không xóa được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== Tìm kiếm học sinh (trong cùng file) ====================
    private static final DateTimeFormatter FMT_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void moDialogTraCuuHS() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tra cứu học sinh toàn trường", true);
        dialog.setSize(1200, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        hsdao hsDao = new hsdao();
        lopdao lDao = new lopdao();

        String[] tenCot = {"STT", "Mã HS", "Họ tên", "Ngày sinh", "Giới tính", "Email", "Lớp", "Năm học"};
        DefaultTableModel moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.getColumnModel().getColumn(0).setPreferredWidth(40);
        bangDuLieu.getColumnModel().getColumn(1).setPreferredWidth(100);
        bangDuLieu.getColumnModel().getColumn(2).setPreferredWidth(200);
        bangDuLieu.getColumnModel().getColumn(5).setPreferredWidth(250);

        JPanel bangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

        JTextField txtTimKiem = new JTextField(15);
        ((AbstractDocument) txtTimKiem.getDocument()).setDocumentFilter(new locDoDai(50));
        bangLoc.add(new JLabel("Tìm:"));
        bangLoc.add(txtTimKiem);

        JComboBox<String> cbLop = new JComboBox<>();
        cbLop.addItem("Tất cả lớp");
        for (LopNamHoc ln : lDao.getAllLopNamHoc()) cbLop.addItem(ln.hienThi());
        bangLoc.add(new JLabel("Lớp:"));
        bangLoc.add(cbLop);
        
        JComboBox<Integer> cbNamSinh = new JComboBox<>();
        cbNamSinh.addItem(null);
        cbNamSinh.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "Tất cả năm sinh" : value.toString());
                return c;
            }
        });
        for (int y = 2015; y >= 2005; y--) cbNamSinh.addItem(y);
        bangLoc.add(new JLabel("Năm sinh:"));
        bangLoc.add(cbNamSinh);

        JComboBox<String> cbNamHocLoc = new JComboBox<>();
        cbNamHocLoc.addItem("Tất cả");
        for (String nh : lDao.getAllNamHoc()) cbNamHocLoc.addItem(nh);
        bangLoc.add(new JLabel("Năm học:"));
        bangLoc.add(cbNamHocLoc);

        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Tất cả", "Nam", "Nữ"});
        bangLoc.add(new JLabel("Giới tính:"));
        bangLoc.add(cbGioiTinh);

        JComboBox<Integer> cbNgay = new JComboBox<>();
        JComboBox<Integer> cbThang = new JComboBox<>();
        JComboBox<Integer> cbNam = new JComboBox<>();
        for (JComboBox<Integer> cb : new JComboBox[]{cbNgay, cbThang, cbNam}) {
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
        for (int i = 1; i <= 31; i++) cbNgay.addItem(i);
        for (int i = 1; i <= 12; i++) cbThang.addItem(i);
        for (int y = 2005; y <= 2015; y++) cbNam.addItem(y);
        bangLoc.add(new JLabel("Ngày:"));
        bangLoc.add(cbNgay);
        bangLoc.add(new JLabel("Tháng:"));
        bangLoc.add(cbThang);
        bangLoc.add(new JLabel("Năm:"));
        bangLoc.add(cbNam);

        JLabel lblOverlay = new JLabel("Nhập ít nhất 2 ký tự để tìm kiếm học sinh", SwingConstants.CENTER);
        lblOverlay.setFont(new Font("Arial", Font.ITALIC, 18));
        lblOverlay.setForeground(new Color(150, 150, 150));
        JPanel bangOverlay = new JPanel(new BorderLayout());
        bangOverlay.add(lblOverlay, BorderLayout.CENTER);
        JScrollPane scrollBang = new JScrollPane(bangDuLieu);
        scrollBang.setViewportView(bangOverlay);

        javax.swing.Timer searchTimer = new javax.swing.Timer(400, null);

        Runnable capNhatOverlay = () -> {
            String tim = txtTimKiem.getText().trim();
            int dong = moHinhBang.getRowCount();
            if (tim.isEmpty()) {
                lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm học sinh");
                scrollBang.setViewportView(bangOverlay);
            } else if (dong == 0) {
                lblOverlay.setText("Không tìm thấy học sinh phù hợp");
                scrollBang.setViewportView(bangOverlay);
            } else {
                scrollBang.setViewportView(bangDuLieu);
            }
        };

        Runnable apDungLoc = () -> {
            String tim = txtTimKiem.getText().trim();
            Integer nsChon = (Integer) cbNamSinh.getSelectedItem();
            if (tim.isEmpty()) {
                moHinhBang.setRowCount(0);
                capNhatOverlay.run();
                return;
            }
            if (timKiem.boDau(tim).length() < 2) {
                moHinhBang.setRowCount(0);
                lblOverlay.setText("Nhập ít nhất 2 ký tự để tìm kiếm học sinh");
                scrollBang.setViewportView(bangOverlay);
                return;
            }
            
            String lop = (String) cbLop.getSelectedItem();
            String namHocS = (String) cbNamHocLoc.getSelectedItem();
            String gt = (String) cbGioiTinh.getSelectedItem();
            Integer ngay = (Integer) cbNgay.getSelectedItem();
            Integer thang = (Integer) cbThang.getSelectedItem();
            Integer nam = (Integer) cbNam.getSelectedItem();

            List<hocsinh> dsGoc = hsDao.getAllHS();

            moHinhBang.setRowCount(0);
            List<hocsinh> loc = new ArrayList<>();
            for (hocsinh hs : dsGoc) {
                if (!timKiem.khopSearch(hs.getHoTen(), tim) && !timKiem.khopSearch(hs.getMaHS(), tim)
                    && !timKiem.khopSearch(hs.getEmail() != null ? hs.getEmail() : "", tim)) continue;
                if (!"Tất cả".equals(gt) && !gt.equals(hs.getGioiTinh())) continue;
                if (ngay != null && hs.getNgaySinh().getDayOfMonth() != ngay) continue;
                if (thang != null && hs.getNgaySinh().getMonthValue() != thang) continue;
                if (nam != null && hs.getNgaySinh().getYear() != nam) continue;
                if (nsChon != null && hs.getNgaySinh().getYear() != nsChon) continue;
                loc.add(hs);
            }

            int stt = 1;
            for (hocsinh hs : loc) {
                String lopInfo = "";
                String namHocInfo = "";
                List<LopNamHoc> allLN = lDao.getAllLopNamHoc();
                for (LopNamHoc ln : allLN) {
                    boolean inLop = hsDao.getHSByLop(ln.maLop, ln.maNamHoc).stream().anyMatch(h -> h.getMaHS().equals(hs.getMaHS()));
                    if (inLop) {
                        boolean lopOK = "Tất cả lớp".equals(lop) || ln.hienThi().equals(lop);
                        boolean namOK = "Tất cả".equals(namHocS) || ln.maNamHoc.equals(namHocS);
                        if (lopOK && namOK) {
                            lopInfo = ln.tenLop;
                            namHocInfo = ln.maNamHoc;
                            break;
                        }
                    }
                }
                if (!"Tất cả lớp".equals(lop) && lopInfo.isEmpty()) continue;
                if (!"Tất cả".equals(namHocS) && namHocInfo.isEmpty()) continue;
                moHinhBang.addRow(new Object[]{
                    stt++, hs.getMaHS(), hs.getHoTen(), hs.getNgaySinh().format(FMT_NGAY),
                    hs.getGioiTinh(), hs.getEmail() != null ? hs.getEmail() : "",
                    lopInfo, namHocInfo
                });
            }
            capNhatOverlay.run();
        };

        searchTimer.addActionListener(e -> {
            searchTimer.stop();
            apDungLoc.run();
        });

        DocumentListener locDoc = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { searchTimer.restart(); }
            public void removeUpdate(DocumentEvent e) { searchTimer.restart(); }
            public void changedUpdate(DocumentEvent e) { searchTimer.restart(); }
        };
        txtTimKiem.getDocument().addDocumentListener(locDoc);
        cbNamSinh.addActionListener(e -> apDungLoc.run());
        cbLop.addActionListener(e -> apDungLoc.run());
        cbNamHocLoc.addActionListener(e -> apDungLoc.run());
        cbGioiTinh.addActionListener(e -> apDungLoc.run());
        cbNgay.addActionListener(e -> apDungLoc.run());
        cbThang.addActionListener(e -> apDungLoc.run());
        cbNam.addActionListener(e -> apDungLoc.run());

        dialog.add(bangLoc, BorderLayout.NORTH);
        dialog.add(scrollBang, BorderLayout.CENTER);
        capNhatOverlay.run();
        dialog.setVisible(true);
    }
}