package ui.admin;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import dao.lopdao.KhoiItem;
import dao.lopdao.LopNamHoc;
import service.lopsv;
import ui.util.timKiem;
import ui.util.CauHinhGiaoDien;

public class QuanLyDiem extends JFrame {
    private final lopsv lSvc = new lopsv();
    private JComboBox<String> cbNamHoc;
    private JComboBox<KhoiItem> cbKhoi;
    private JTextField txtTimLop;
    private JPanel bangLop;

    public QuanLyDiem() {
        setTitle("Quản lý điểm — Chọn lớp");
        setSize(780, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel bangLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        cbNamHoc = new JComboBox<>();
        cbNamHoc.addItem("Tất cả");
        for (String nh : lSvc.getAllNamHoc()) cbNamHoc.addItem(nh);

        cbKhoi = new JComboBox<>();
        themTatCaKhoi(cbKhoi);
        for (KhoiItem k : lSvc.getAllKhoi()) cbKhoi.addItem(k);

        txtTimLop = new JTextField(14);
        bangLoc.add(new JLabel("Năm học:"));
        bangLoc.add(cbNamHoc);
        bangLoc.add(new JLabel("Khối:"));
        bangLoc.add(cbKhoi);
        bangLoc.add(new JLabel("Tên lớp:"));
        bangLoc.add(txtTimLop);

        DocumentListener loc = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { taiDanhSachLop(); }
            public void removeUpdate(DocumentEvent e) { taiDanhSachLop(); }
            public void changedUpdate(DocumentEvent e) { taiDanhSachLop(); }
        };
        txtTimLop.getDocument().addDocumentListener(loc);
        cbNamHoc.addActionListener(e -> taiDanhSachLop());
        cbKhoi.addActionListener(e -> taiDanhSachLop());

        bangLop = new JPanel();
        bangLop.setLayout(new BoxLayout(bangLop, BoxLayout.Y_AXIS));
        bangLop.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 24));

        JLabel lblHuongDan = new JLabel("Bấm vào tên lớp để vào quản lý điểm", JLabel.CENTER);
        lblHuongDan.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JPanel trungTam = new JPanel(new BorderLayout());
        trungTam.add(lblHuongDan, BorderLayout.NORTH);
        trungTam.add(new JScrollPane(bangLop), BorderLayout.CENTER);

        add(bangLoc, BorderLayout.NORTH);
        add(trungTam, BorderLayout.CENTER);
        taiDanhSachLop();
        CauHinhGiaoDien.prepareFrame(this);
    }

    private void themTatCaKhoi(JComboBox<KhoiItem> cb) {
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
        String tim = txtTimLop.getText().trim();
        List<LopNamHoc> ds = lSvc.getLopNamHocFiltered(layNamHocLoc(), layMaKhoiLoc(), null);

        List<LopNamHoc> hien = new ArrayList<>();
        for (LopNamHoc ln : ds) {
            if (!tim.isEmpty() && !timKiem.khop(ln.tenLop, tim) && !timKiem.khop(ln.hienThi(), tim)) continue;
            hien.add(ln);
        }

        if (hien.isEmpty()) {
            bangLop.add(new JLabel("Không có lớp phù hợp bộ lọc.", JLabel.CENTER));
        } else {
            for (LopNamHoc ln : hien) {
                JButton btn = new JButton(ln.hienThi());
                btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                btn.setMaximumSize(new Dimension(620, 44));
                btn.setFont(new Font("Arial", Font.PLAIN, 15));
                btn.addActionListener(e -> new DiemTheoLopUI(ln.maLop, ln.tenLop, ln.maNamHoc).setVisible(true));
                bangLop.add(btn);
                bangLop.add(Box.createVerticalStrut(8));
            }
        }
        bangLop.revalidate();
        bangLop.repaint();
    }
}