package ui.admin;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import dao.lopdao.LopNamHoc;
import service.lopsv;
import ui.util.CauHinhGiaoDien;

public class QuanLyLop extends JFrame {
    private final lopsv lSvc = new lopsv();
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;

    public QuanLyLop() {
        setTitle("Quản lý lớp");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        String[] tenCot = {"Mã lớp", "Tên lớp"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) { return false; }
        };
        taiDuLieu();
        bangDuLieu = new JTable(moHinhBang);
        JScrollPane khungCuon = new JScrollPane(bangDuLieu);

        JButton btnThem = new JButton("Thêm");
        JButton btnSua = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");

        btnThem.addActionListener(e -> themLop());
        btnSua.addActionListener(e -> suaLop());
        btnXoa.addActionListener(e -> xoaLop());

        JPanel bangNut = new JPanel();
        bangNut.add(btnThem); bangNut.add(btnSua); bangNut.add(btnXoa);

        add(khungCuon, BorderLayout.CENTER);
        add(bangNut, BorderLayout.SOUTH);
        CauHinhGiaoDien.prepareFrame(this);
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        for (LopNamHoc lop : lSvc.getAllLopNamHoc()) {
            moHinhBang.addRow(new Object[]{lop.maLop, lop.tenLop});
        }
    }

    private void themLop() {
        JTextField txtMaLop = new JTextField();
        JTextField txtTenLop = new JTextField();
        Object[] noiDung = {"Mã lớp:", txtMaLop, "Tên lớp:", txtTenLop};
        int luaChon = JOptionPane.showConfirmDialog(this, noiDung, "Thêm lớp", JOptionPane.OK_CANCEL_OPTION);
        if (luaChon != JOptionPane.OK_OPTION) return;
        try {
            String tenLop = txtTenLop.getText().trim();
            if (lSvc.addLop(tenLop, 1) != null) {
                taiDuLieu();
            } else {
                JOptionPane.showMessageDialog(this, "Không thêm được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thêm được lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaLop() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một lớp để sửa.");
            return;
        }
        int maLop = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        JTextField txtTenLop = new JTextField(String.valueOf(moHinhBang.getValueAt(dong, 1)));
        int luaChon = JOptionPane.showConfirmDialog(this, new Object[]{"Tên lớp:", txtTenLop}, "Sửa lớp", JOptionPane.OK_CANCEL_OPTION);
        if (luaChon != JOptionPane.OK_OPTION) return;
        if (lSvc.updateTenLop(maLop, txtTenLop.getText().trim())) {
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
        int maLop = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        int xacNhan = JOptionPane.showConfirmDialog(this, "Xóa lớp đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) return;
        if (lSvc.deleteLop(maLop)) {
            taiDuLieu();
        } else {
            JOptionPane.showMessageDialog(this, "Không xóa được lớp (có thể đang được tham chiếu).", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}