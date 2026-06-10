package ui.admin;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import service.mhsv;
import ui.util.CauHinhGiaoDien;

public class QuanLyMonHoc extends JFrame {
    private final mhsv mSvc = new mhsv();
    private JTable bangDuLieu;
    private DefaultTableModel moHinhBang;
    private JButton btnSua, btnUndo, btnRedo, btnLuu, btnThoatSua;
    private JPanel nutCardPanel;
    private JLabel lblHuongDan;
    private boolean cheDoSua = false;
    private int dongChonSua = -1;
    private String monTenBanDau = "";
    private int maMonDangSua = -1;
    
    // Undo/Redo
    private static class EditState {
        final int maMon;
        final String oldTen;
        final String newTen;
        EditState(int maMon, String oldTen, String newTen) {
            this.maMon = maMon; this.oldTen = oldTen; this.newTen = newTen;
        }
    }
    private final Deque<EditState> undoStack = new ArrayDeque<>();
    private final Deque<EditState> redoStack = new ArrayDeque<>();
    private static final int MAX_UNDO = 10;

    public QuanLyMonHoc() {
        setTitle("Quản lý môn học");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        String[] tenCot = {"Mã môn", "Tên môn"};
        moHinhBang = new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int dong, int cot) { return false; }
        };
        taiDuLieu();
        bangDuLieu = new JTable(moHinhBang);
        bangDuLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Highlight for edit mode
        bangDuLieu.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (cheDoSua && row == dongChonSua) {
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
                if (cheDoSua) {
                    int dong = bangDuLieu.rowAtPoint(e.getPoint());
                    if (dong >= 0) {
                        if (dongChonSua == dong) dongChonSua = -1;
                        else dongChonSua = dong;
                        capNhatTrangThaiSua();
                        bangDuLieu.repaint();
                    }
                }
            }
        });
        
        JScrollPane khungCuon = new JScrollPane(bangDuLieu);

        JButton btnThem = new JButton("Thêm");
        JButton btnSuaChinh = new JButton("Sửa");
        JButton btnXoa = new JButton("Xóa");

        btnThem.addActionListener(e -> themMonHoc());
        btnSuaChinh.addActionListener(e -> batDauCheDoSua());
        btnXoa.addActionListener(e -> xoaMonHoc());

        // Edit mode buttons
        lblHuongDan = new JLabel("Chọn 1 dòng để sửa");
        lblHuongDan.setForeground(new Color(180, 80, 0));
        
        btnSua = new JButton("Sửa");
        btnSua.setEnabled(false);
        btnSua.addActionListener(e -> suaMonHocTrongCheDo());
        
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

        JPanel nutBanDau = new JPanel();
        nutBanDau.add(btnThem); nutBanDau.add(btnSuaChinh); nutBanDau.add(btnXoa);
        
        JPanel nutSua = new JPanel();
        nutSua.add(lblHuongDan); nutSua.add(btnSua);
        nutSua.add(btnUndo); nutSua.add(btnRedo);
        nutSua.add(btnLuu); nutSua.add(btnThoatSua);
        nutSua.setVisible(false);
        
        nutCardPanel = new JPanel(new CardLayout());
        nutCardPanel.add(nutBanDau, "banDau");
        nutCardPanel.add(nutSua, "sua");

        add(khungCuon, BorderLayout.CENTER);
        add(nutCardPanel, BorderLayout.SOUTH);
        CauHinhGiaoDien.prepareFrame(this);
    }

    private void batDauCheDoSua() {
        cheDoSua = true;
        dongChonSua = -1;
        maMonDangSua = -1;
        monTenBanDau = "";
        undoStack.clear(); redoStack.clear();
        ((CardLayout) nutCardPanel.getLayout()).show(nutCardPanel, "sua");
        capNhatTrangThaiSua(); capNhatTrangThaiUndoRedo();
        bangDuLieu.repaint();
    }

    private void thoatCheDoSua() {
        if (!undoStack.isEmpty()) {
            int c = JOptionPane.showConfirmDialog(this, "Bạn có thay đổi chưa lưu. Thoát sẽ mất các thay đổi. Bạn có chắc muốn thoát?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) return;
        }
        cheDoSua = false; dongChonSua = -1; undoStack.clear(); redoStack.clear();
        taiDuLieu();
        ((CardLayout) nutCardPanel.getLayout()).show(nutCardPanel, "banDau");
        bangDuLieu.repaint();
    }

    private void capNhatTrangThaiSua() {
        btnSua.setEnabled(dongChonSua >= 0);
        btnLuu.setEnabled(maMonDangSua > 0);
        lblHuongDan.setText(dongChonSua >= 0 ? "" : "Chọn 1 dòng để sửa");
    }

    private void capNhatTrangThaiUndoRedo() {
        btnUndo.setEnabled(!undoStack.isEmpty());
        btnRedo.setEnabled(!redoStack.isEmpty());
    }

    private void pushUndo(int maMon, String oldTen, String newTen) {
        if (undoStack.size() >= MAX_UNDO) undoStack.pollFirst();
        undoStack.addLast(new EditState(maMon, oldTen, newTen));
        redoStack.clear();
        capNhatTrangThaiUndoRedo();
    }

    private void performUndo() {
        if (undoStack.isEmpty()) return;
        EditState st = undoStack.pollLast();
        redoStack.addLast(st);
        apDungEdit(st.maMon, st.oldTen);
        capNhatTrangThaiUndoRedo(); btnLuu.setEnabled(true);
    }

    private void performRedo() {
        if (redoStack.isEmpty()) return;
        EditState st = redoStack.pollLast();
        undoStack.addLast(st);
        apDungEdit(st.maMon, st.newTen);
        capNhatTrangThaiUndoRedo(); btnLuu.setEnabled(true);
    }

    private void apDungEdit(int maMon, String tenMoi) {
        for (int d = 0; d < moHinhBang.getRowCount(); d++) {
            if (Integer.parseInt(moHinhBang.getValueAt(d, 0).toString()) == maMon) {
                moHinhBang.setValueAt(tenMoi, d, 1);
                break;
            }
        }
        maMonDangSua = maMon;
        monTenBanDau = tenMoi;
        capNhatTrangThaiSua();
        bangDuLieu.repaint();
    }

    private void luuThayDoi() {
        if (maMonDangSua <= 0) { JOptionPane.showMessageDialog(this, "Không có thay đổi nào để lưu."); return; }
        String tenMoi = "";
        for (int d = 0; d < moHinhBang.getRowCount(); d++) {
            if (Integer.parseInt(moHinhBang.getValueAt(d, 0).toString()) == maMonDangSua) {
                tenMoi = moHinhBang.getValueAt(d, 1).toString(); break;
            }
        }
        if (mSvc.updateMonHoc(maMonDangSua, tenMoi)) {
            maMonDangSua = -1; btnLuu.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Đã lưu thay đổi thành công!");
            taiDuLieu();
        } else {
            JOptionPane.showMessageDialog(this, "Không lưu được thay đổi.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaMonHocTrongCheDo() {
        if (dongChonSua < 0) return;
        int maMon = Integer.parseInt(moHinhBang.getValueAt(dongChonSua, 0).toString());
        String tenCu = moHinhBang.getValueAt(dongChonSua, 1).toString();
        
        JTextField txtTenMon = new JTextField(tenCu);
        int chon = JOptionPane.showConfirmDialog(this, new Object[]{"Tên môn:", txtTenMon}, "Sửa môn học", JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) return;
        
        String tenMoi = txtTenMon.getText().trim();
        if (tenMoi.isEmpty()) return;
        
        pushUndo(maMon, monTenBanDau.isEmpty() ? tenCu : monTenBanDau, tenMoi);
        
        if (maMonDangSua <= 0) {
            monTenBanDau = tenCu;
        }
        maMonDangSua = maMon;
        
        for (int d = 0; d < moHinhBang.getRowCount(); d++) {
            if (Integer.parseInt(moHinhBang.getValueAt(d, 0).toString()) == maMon) {
                moHinhBang.setValueAt(tenMoi, d, 1); break;
            }
        }
        btnLuu.setEnabled(true);
        capNhatTrangThaiSua();
        bangDuLieu.repaint();
    }

    private void taiDuLieu() {
        moHinhBang.setRowCount(0);
        for (Object[] mh : mSvc.getAllMonHoc()) {
            moHinhBang.addRow(mh);
        }
    }

    private void themMonHoc() {
        JTextField txtMaMon = new JTextField();
        JTextField txtTenMon = new JTextField();
        Object[] noiDung = {"Mã môn:", txtMaMon, "Tên môn:", txtTenMon};
        int luaChon = JOptionPane.showConfirmDialog(this, noiDung, "Thêm môn học", JOptionPane.OK_CANCEL_OPTION);
        if (luaChon != JOptionPane.OK_OPTION) return;
        try {
            int maMon = Integer.parseInt(txtMaMon.getText().trim());
            String tenMon = txtTenMon.getText().trim();
            if (mSvc.addMonHoc(maMon, tenMon)) {
                taiDuLieu();
            } else {
                JOptionPane.showMessageDialog(this, "Không thêm được môn học.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Mã môn không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaMonHoc() {
        int dong = bangDuLieu.getSelectedRow();
        if (dong < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một môn học để xóa.");
            return;
        }
        int maMon = Integer.parseInt(String.valueOf(moHinhBang.getValueAt(dong, 0)));
        int xacNhan = JOptionPane.showConfirmDialog(this, "Xóa môn học đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (xacNhan != JOptionPane.YES_OPTION) return;
        if (mSvc.deleteMonHoc(maMon)) {
            taiDuLieu();
        } else {
            JOptionPane.showMessageDialog(this, "Không xóa được môn học (có thể đang được tham chiếu).", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}