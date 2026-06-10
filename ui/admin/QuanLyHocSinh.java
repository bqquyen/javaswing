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
import ui.util.CauHinhGiaoDien;

public class QuanLyHocSinh extends JFrame {
    private final lopsv lSvc = new lopsv();
    private JComboBox<String> cbNamHoc;
    private JComboBox<KhoiItem> cbKhoi;
    private JTextField txtTimLop;
    private JPanel bangLop;
    private List<LopNamHoc> dsLocHien = new ArrayList<>();

    public QuanLyHocSinh() {
        setTitle("Quản lý học sinh & lớp");
        setSize(780, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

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
        CauHinhGiaoDien.prepareFrame(this);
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

    private LopNamHoc chonLopTuDanhSach(String tieuDe) {
        if (dsLocHien.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có lớp trong danh sách đã lọc.");
            return null;
        }
        JComboBox<LopNamHoc> cb = new JComboBox<>(dsLocHien.toArray(new LopNamHoc[0]));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof LopNamHoc) setText(((LopNamHoc) value).hienThi());
                return c;
            }
        });
        int chon = JOptionPane.showConfirmDialog(this, new Object[]{tieuDe, cb}, tieuDe, JOptionPane.OK_CANCEL_OPTION);
        return chon == JOptionPane.OK_OPTION ? (LopNamHoc) cb.getSelectedItem() : null;
    }

    private void themLop() {
        JTextField txtTen = new JTextField();
        JComboBox<KhoiItem> cbKhoiThem = new JComboBox<>();
        for (KhoiItem k : lSvc.getAllKhoi()) cbKhoiThem.addItem(k);
        Object[] noiDung = {"Tên lớp:", txtTen, "Khối:", cbKhoiThem};
        if (JOptionPane.showConfirmDialog(this, noiDung, "Thêm lớp", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String ten = txtTen.getText().trim();
        KhoiItem k = (KhoiItem) cbKhoiThem.getSelectedItem();
        if (ten.isEmpty() || k == null) {
            JOptionPane.showMessageDialog(this, "Nhập đủ tên lớp và chọn khối.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (lSvc.addLop(ten, k.maKhoi) != null) {
            JOptionPane.showMessageDialog(this, "Thêm lớp thành công!");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this, "Không thêm được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaLop() {
        LopNamHoc ln = chonLopTuDanhSach("Chọn lớp cần sửa:");
        if (ln == null) return;
        JTextField txtTen = new JTextField(ln.tenLop);
        JComboBox<KhoiItem> cbKhoiSua = new JComboBox<>();
        for (KhoiItem k : lSvc.getAllKhoi()) cbKhoiSua.addItem(k);
        for (int i = 0; i < cbKhoiSua.getItemCount(); i++) {
            if (cbKhoiSua.getItemAt(i).maKhoi == ln.maKhoi) { cbKhoiSua.setSelectedIndex(i); break; }
        }
        Object[] noiDung = {"Tên lớp:", txtTen, "Khối:", cbKhoiSua};
        if (JOptionPane.showConfirmDialog(this, noiDung, "Sửa lớp", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String ten = txtTen.getText().trim();
        KhoiItem k = (KhoiItem) cbKhoiSua.getSelectedItem();
        if (ten.isEmpty() || k == null) return;
        if (lSvc.updateTenLop(ln.maLop, ten) && lSvc.updateKhoiLop(ln.maLop, k.maKhoi)) {
            JOptionPane.showMessageDialog(this, "Sửa lớp thành công!");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this, "Không sửa được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaLop() {
        LopNamHoc ln = chonLopTuDanhSach("Chọn lớp cần xóa:");
        if (ln == null) return;
        int xn = JOptionPane.showConfirmDialog(this, "Xóa lớp \"" + ln.tenLop + "\"?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xn != JOptionPane.YES_OPTION) return;
        if (lSvc.deleteLop(ln.maLop)) {
            JOptionPane.showMessageDialog(this, "Xóa lớp thành công!");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this, "Không xóa được (lớp đang có dữ liệu liên quan).", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== Tìm kiếm học sinh (trong cùng file) ====================
    private static final DateTimeFormatter FMT_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void moDialogTraCuuHS() {
        JDialog dialog = new JDialog(this, "Tra cứu học sinh toàn trường", true);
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

        // Lớp filter
        JComboBox<String> cbLop = new JComboBox<>();
        cbLop.addItem("Tất cả lớp");
        for (LopNamHoc ln : lDao.getAllLopNamHoc()) cbLop.addItem(ln.hienThi());
        bangLoc.add(new JLabel("Lớp:"));
        bangLoc.add(cbLop);
        
        // Năm sinh filter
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

        // Năm học filter
        JComboBox<String> cbNamHocLoc = new JComboBox<>();
        cbNamHocLoc.addItem("Tất cả");
        for (String nh : lDao.getAllNamHoc()) cbNamHocLoc.addItem(nh);
        bangLoc.add(new JLabel("Năm học:"));
        bangLoc.add(cbNamHocLoc);

        // Giới tính
        JComboBox<String> cbGioiTinh = new JComboBox<>(new String[]{"Tất cả", "Nam", "Nữ"});
        bangLoc.add(new JLabel("Giới tính:"));
        bangLoc.add(cbGioiTinh);

        // Ngày sinh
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

        // Overlay label ở giữa bảng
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