package ui.hs;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import database.db;

// Màn hình chính cho học sinh đăng nhập
public class HocSinhUI extends JFrame {
    private String maHS;

    public HocSinhUI(String maHS) {
        this.maHS = maHS;

        setTitle("Giao diện chính - Học sinh");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Thanh menu
        JMenuBar thanhMenu = new JMenuBar();
        JMenu menuDiem = new JMenu("Điểm");
        JMenuItem mucXemDiem = new JMenuItem("Xem điểm của tôi");
        mucXemDiem.addActionListener(e -> new DiemHSUI(maHS).setVisible(true));
        menuDiem.add(mucXemDiem);
        JMenuItem mucXemLop = new JMenuItem("Xem lớp theo năm học");
        mucXemLop.addActionListener(e -> new LopHSUI(maHS).setVisible(true));
        menuDiem.add(mucXemLop);

        JMenu menuThongTin = new JMenu("Thông tin");
        JMenuItem mucCaNhan = new JMenuItem("Thông tin cá nhân");
        mucCaNhan.addActionListener(e -> hienThongTinCaNhan());
        menuThongTin.add(mucCaNhan);

        thanhMenu.add(menuDiem);
        thanhMenu.add(menuThongTin);
        setJMenuBar(thanhMenu);

        // Nội dung chính
        JPanel noiDungChinh = new JPanel(new BorderLayout());
        JLabel lblChaoMung = new JLabel("Chào mừng học sinh " + maHS + "!", JLabel.CENTER);
        noiDungChinh.add(lblChaoMung, BorderLayout.CENTER);

        add(noiDungChinh);
    }

    // Hiển thị bảng điểm của học sinh
    private void hienBangDiem() {
        JFrame cuaSo = new JFrame("Bảng điểm của tôi");
        cuaSo.setSize(600, 400);
        cuaSo.setLocationRelativeTo(this);

        String[] tenCot = {"Môn học", "Điểm giữa kỳ", "Điểm cuối kỳ"};
        DefaultTableModel moHinhBang = new DefaultTableModel(tenCot, 0);

        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(
                     "SELECT m.TenMon, d.DiemGiuaKy, d.DiemCuoiKy " +
                     "FROM Diem d JOIN MonHoc m ON d.MaMon = m.MaMon " +
                     "WHERE d.MaHS = ?")) {
            lenhTruyVan.setString(1, maHS);
            ResultSet ketQua = lenhTruyVan.executeQuery();
            while (ketQua.next()) {
                moHinhBang.addRow(new Object[]{
                        ketQua.getString("TenMon"),
                        ketQua.getFloat("DiemGiuaKy"),
                        ketQua.getFloat("DiemCuoiKy")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JTable bangDuLieu = new JTable(moHinhBang);
        cuaSo.add(new JScrollPane(bangDuLieu), BorderLayout.CENTER);
        cuaSo.setVisible(true);
    }

    // Hiển thị thông tin cá nhân
    private void hienThongTinCaNhan() {
        JFrame cuaSo = new JFrame("Thông tin cá nhân");
        cuaSo.setSize(400, 300);
        cuaSo.setLocationRelativeTo(this);

        JTextArea txtThongTin = new JTextArea();
        txtThongTin.setEditable(false);

        try (Connection ketNoi = db.getConnection();
             PreparedStatement lenhTruyVan = ketNoi.prepareStatement(
                     "SELECT HoTen, NgaySinh, Email FROM HocSinh WHERE MaHS = ?")) {
            lenhTruyVan.setString(1, maHS);
            ResultSet ketQua = lenhTruyVan.executeQuery();
            if (ketQua.next()) {
                txtThongTin.setText("Họ tên: " + ketQua.getString("HoTen") + "\n" +
                                "Ngày sinh: " + ketQua.getDate("NgaySinh") + "\n" +
                                "Email: " + ketQua.getString("Email"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        cuaSo.add(new JScrollPane(txtThongTin), BorderLayout.CENTER);
        cuaSo.setVisible(true);
    }
}
