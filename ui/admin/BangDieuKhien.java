package ui.admin;

import javax.swing.*;
import java.awt.*;
import dao.hsdao;
import dao.gvdao;
import dao.lopdao;
import service.mhsv;

public class BangDieuKhien extends JPanel {
    private final hsdao hsDao = new hsdao();
    private final gvdao gvDao = new gvdao();
    private final lopdao lDao = new lopdao();
    private final mhsv mSvc = new mhsv();
    private final TrangChuAdmin admin;

    public BangDieuKhien(TrangChuAdmin admin) {
        this.admin = admin;
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 40));
        setBackground(new Color(0x262265));

        JLabel chao = new JLabel("Chào mừng đến với Hệ thống Quản Lý Điểm Trường Trung Học Vinschool", JLabel.CENTER);
        chao.setFont(new Font("Arial", Font.BOLD, 24));
        chao.setForeground(Color.WHITE);
        add(chao, BorderLayout.NORTH);

        // Thống kê nhỏ, vuông
        int soHS = hsDao.getAllHS().size();
        int soGV = gvDao.getAllGV().size();
        int soLop = lDao.getAllLopNamHoc().size();
        int soMon = mSvc.getAllMonHoc().size();

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));

        String[][] statData = {
            {"Học sinh", String.valueOf(soHS), "hs"},
            {"Giáo viên", String.valueOf(soGV), "gv"},
            {"Lớp học", String.valueOf(soLop), "lop"},
            {"Môn học", String.valueOf(soMon), "mh"},
        };

        for (String[] s : statData) {
            JPanel card = new JPanel(new BorderLayout(0, 4));
            card.setBackground(new Color(0x3451a8));
            card.setPreferredSize(new Dimension(120, 100));
            card.setMinimumSize(new Dimension(120, 100));
            card.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));

            JLabel so = new JLabel(s[1], JLabel.CENTER);
            so.setFont(new Font("Arial", Font.BOLD, 30));
            so.setForeground(Color.WHITE);
            card.add(so, BorderLayout.CENTER);

            JLabel ten = new JLabel(s[0], JLabel.CENTER);
            ten.setFont(new Font("Arial", Font.PLAIN, 14));
            ten.setForeground(new Color(190, 200, 230));
            card.add(ten, BorderLayout.SOUTH);

            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final String cardName = s[2];
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (admin != null) admin.navigateTo(cardName);
                }
            });

            stats.add(card);
        }

        add(stats, BorderLayout.CENTER);
        // Bỏ 2 nút dưới đáy (Quản lý điểm, Cài đặt)
    }
}