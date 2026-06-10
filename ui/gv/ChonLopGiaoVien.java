package ui.gv;
import javax.swing.*;
import java.awt.*;
import dao.lopdao;
import dao.lopdao.LopNamHoc;
import ui.admin.HSTheoLopUI;

public class ChonLopGiaoVien extends JFrame {
    private final Integer gvId;
    private JPanel bangLop;

    public ChonLopGiaoVien(Integer gvId) {
        this.gvId = gvId;
        setTitle("Quản lý học sinh — Chọn lớp");
        setSize(720, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblHuongDan = new JLabel("Chọn lớp để quản lý học sinh (bấm \"Sửa tên lớp\" nếu cần):", JLabel.CENTER);
        lblHuongDan.setFont(new Font("Arial", Font.PLAIN, 14));
        lblHuongDan.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));

        bangLop = new JPanel();
        bangLop.setLayout(new BoxLayout(bangLop, BoxLayout.Y_AXIS));
        bangLop.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        taiDanhSachLop();

        add(lblHuongDan, BorderLayout.NORTH);
        add(new JScrollPane(bangLop), BorderLayout.CENTER);
    }

    private void taiDanhSachLop() {
        bangLop.removeAll();
        java.util.List<LopNamHoc> dsLop = new lopdao().getLopNamHocByGV(gvId);
        if (dsLop.isEmpty()) {
            bangLop.add(new JLabel("Bạn chưa được phân công lớp nào.", JLabel.CENTER));
        } else {
            for (LopNamHoc ln : dsLop) {
                JPanel hang = new JPanel(new BorderLayout(8, 0));
                hang.setAlignmentX(Component.CENTER_ALIGNMENT);
                hang.setMaximumSize(new Dimension(560, 52));

                JButton btnVaoLop = new JButton(ln.hienThi());
                btnVaoLop.setFont(new Font("Arial", Font.BOLD, 15));
                btnVaoLop.addActionListener(e ->
                    new HSTheoLopUI(ln.maLop, ln.tenLop, ln.maNamHoc, true).setVisible(true));

                JButton btnSuaLop = new JButton("Sửa tên lớp");
                btnSuaLop.addActionListener(e -> suaTenLop(ln));

                hang.add(btnVaoLop, BorderLayout.CENTER);
                hang.add(btnSuaLop, BorderLayout.EAST);
                bangLop.add(hang);
                bangLop.add(Box.createVerticalStrut(10));
            }
        }
        bangLop.revalidate();
        bangLop.repaint();
    }

    private void suaTenLop(LopNamHoc ln) {
        JTextField txtTen = new JTextField(ln.tenLop, 20);
        int chon = JOptionPane.showConfirmDialog(this,
            new Object[]{"Tên lớp mới:", txtTen}, "Sửa lớp " + ln.maNamHoc, JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) return;
        String tenMoi = txtTen.getText().trim();
        if (tenMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên lớp không được để trống.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (new lopdao().updateTenLop(ln.maLop, tenMoi)) {
            JOptionPane.showMessageDialog(this, "Đã cập nhật tên lớp.");
            taiDanhSachLop();
        } else {
            JOptionPane.showMessageDialog(this, "Không sửa được tên lớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
