package ui.admin;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import dao.lopdao.LopNamHoc;
import service.lopsv;
import java.util.List;

public class BangDieuKhienLop extends JPanel {
    private final lopsv lSvc = new lopsv();
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private JComboBox<String> cboNamHoc;

    public BangDieuKhienLop() {
        setLayout(new BorderLayout());

        String[] tenCot = {"Mã lớp", "Tên lớp", "Khối"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) { return false; }
        };

        // Panel lọc theo năm học
        JPanel panelLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelLoc.add(new JLabel("Năm học:"));
        cboNamHoc = new JComboBox<>();
        cboNamHoc.addItem("Tất cả");
        for (String nh : lSvc.getAllNamHoc()) {
            cboNamHoc.addItem(nh);
        }
        cboNamHoc.addActionListener(e -> taiDuLieu());
        panelLoc.add(cboNamHoc);

        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane khungCuon = new JScrollPane(bangDuLieu);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");

        btnThem.addActionListener(e -> themLop());
        btnSua.addActionListener(e -> suaLop());
        btnXoa.addActionListener(e -> xoaLop());

        JPanel bangNut = new JPanel();
        bangNut.add(btnThem); bangNut.add(btnSua); bangNut.add(btnXoa);

        add(panelLoc, BorderLayout.NORTH);
        add(khungCuon, BorderLayout.CENTER);
        add(bangNut, BorderLayout.SOUTH);

        taiDuLieu();
    }

    private String getSelectedNamHoc() {
        String s = (String) cboNamHoc.getSelectedItem();
        return (s == null || s.equals("Tất cả")) ? null : s;
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        String maNamHoc = getSelectedNamHoc();
        List<LopNamHoc> ds = lSvc.getLopNamHocFiltered(maNamHoc, null, null);
        for (LopNamHoc lop : ds) {
            moHinhBang.addRow(new Object[]{lop.maLop, lop.tenLop, lop.tenKhoi});
        }
    }

    private void themLop() {
        // Combo chọn khối
        JComboBox<String> cboKhoi = new JComboBox<>(new String[]{"Khối 6", "Khối 7", "Khối 8", "Khối 9"});
        // Combo chọn chữ cái
        JComboBox<String> cboChu = new JComboBox<>(new String[]{"A", "B", "C"});
        // Combo chọn số
        JComboBox<String> cboSo = new JComboBox<>();
        for (int i = 1; i <= 9; i++) cboSo.addItem(String.valueOf(i));
        // Combo chọn năm học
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
            String khoi = (String) cboKhoi.getSelectedItem(); // "Khối 6"
            String chu = (String) cboChu.getSelectedItem();   // "A"
            String so = (String) cboSo.getSelectedItem();     // "1"
            String namHoc = (String) cboNH.getSelectedItem();

            // Tách số khối từ "Khối 6" -> "6"
            int maKhoi = Integer.parseInt(khoi.replaceAll("\\D+", ""));
            // Tạo tên lớp: "6A1", "7B2", ...
            String tenLop = maKhoi + chu + so;

            // Kiểm tra trùng tên trong khối
            if (lSvc.isLopExists(tenLop, maKhoi)) {
                JOptionPane.showMessageDialog(this,
                        "Lớp " + tenLop + " (" + khoi + ") đã tồn tại!",
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Integer maLop = lSvc.addLop(tenLop, maKhoi);
            if (maLop != null) {
                taiDuLieu();
            } else {
                JOptionPane.showMessageDialog(this, "Không thêm được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thêm được lớp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaLop() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một lớp để sửa.");
            return;
        }
        int maLop = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        String tenCu = String.valueOf(moHinhBang.getValueAt(dong, 1));

        // Lấy tên khối từ cột 2 để phân tích
        String tenKhoi = String.valueOf(moHinhBang.getValueAt(dong, 2));
        int maKhoiOld = Integer.parseInt(tenKhoi.replaceAll("\\D+", ""));

        // Phân tích tên lớp cũ: "6A1" -> chữ="A", số="1"
        String chuCu = "", soCu = "";
        if (tenCu.length() >= 2) {
            String phanSo = tenCu.replaceAll("^\\d+", ""); // bỏ số đầu
            if (phanSo.length() >= 1) {
                chuCu = phanSo.substring(0, 1); // chữ cái đầu
                soCu = phanSo.length() > 1 ? phanSo.substring(1) : "";
            }
        }

        // Combo chọn chữ cái
        JComboBox<String> cboChu = new JComboBox<>(new String[]{"A", "B", "C"});
        if (!chuCu.isEmpty()) cboChu.setSelectedItem(chuCu);
        // Combo chọn số
        JComboBox<String> cboSo = new JComboBox<>();
        for (int i = 1; i <= 9; i++) cboSo.addItem(String.valueOf(i));
        if (!soCu.isEmpty()) cboSo.setSelectedItem(soCu);

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        panel.add(new JLabel("Chữ:"));
        panel.add(cboChu);
        panel.add(new JLabel("Số:"));
        panel.add(cboSo);

        int luaChon = JOptionPane.showConfirmDialog(this, panel, "Sửa lớp " + tenCu,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (luaChon != JOptionPane.OK_OPTION) return;

        String chuMoi = (String) cboChu.getSelectedItem();
        String soMoi = (String) cboSo.getSelectedItem();
        String tenMoi = maKhoiOld + chuMoi + soMoi;

        // Kiểm tra trùng nếu đổi tên
        if (!tenMoi.equals(tenCu) && lSvc.isLopExists(tenMoi, maKhoiOld)) {
            JOptionPane.showMessageDialog(this,
                    "Lớp " + tenMoi + " đã tồn tại!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (lSvc.updateTenLop(maLop, tenMoi)) {
            taiDuLieu();
        } else {
            JOptionPane.showMessageDialog(this, "Không sửa được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaLop() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một lớp để xóa.");
            return;
        }

        String maNamHoc = getSelectedNamHoc();
        if (maNamHoc == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một năm học cụ thể trước khi xóa.",
                    "Chọn năm học", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int maLop = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        String tenLop = String.valueOf(moHinhBang.getValueAt(dong, 1));

        int xacNhan = JOptionPane.showConfirmDialog(this,
                "Xóa lớp " + tenLop + " năm học " + maNamHoc + "?\n(dữ liệu điểm, học sinh, phân công liên quan sẽ bị xóa)",
                "Xác nhận xóa lớp", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) return;

        if (lSvc.deleteLopByYear(maLop, maNamHoc)) {
            taiDuLieu();
        } else {
            JOptionPane.showMessageDialog(this, "Không xóa được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}