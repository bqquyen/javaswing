package ui.admin;
import javax.swing.*;
import java.awt.*;
import ui.loginui;
import ui.util.CauHinhGiaoDien;

public class TrangChuAdmin extends JFrame {
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private JPanel sidebarPanel;
    private boolean sidebarVisible = false;
    private static final int SIDEBAR_WIDTH = 200;
    private JPanel root;

    public TrangChuAdmin() {
        setTitle("Hệ thống quản lý điểm trường trung học Vinschool");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        getContentPane().setBackground(new Color(0x262265));

        // Content panels
        contentPanel.add(new BangDieuKhien(this), "dashboard");
        contentPanel.add(new BangDieuKhienGiaoVien(), "gv");
        contentPanel.add(new BangDieuKhienHocSinh(), "hs");
        contentPanel.add(new BangDieuKhienLop(), "lop");
        contentPanel.add(new BangDieuKhienMonHoc(), "mh");
        contentPanel.add(new BangDieuKhienDiem(), "diem");
        contentPanel.add(new BangDieuKhienCaiDat(), "settings");

        // Sidebar
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(0x1a1a4e));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JLabel lblMenu = new JLabel("  MENU  ");
        lblMenu.setFont(new Font("Arial", Font.BOLD, 16));
        lblMenu.setForeground(Color.WHITE);
        lblMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarPanel.add(lblMenu);
        sidebarPanel.add(Box.createVerticalStrut(12));

        // Sửa menu: bỏ viết tắt GV/HS -> ghi đầy đủ, bỏ "Quản lý môn"
        String[][] menu = {
            {"Trang chủ", "dashboard"},
            {"Quản lý giáo viên", "gv"},
            {"Quản lý học sinh", "hs"},
            {"Quản lý điểm", "diem"},
            {"Cài đặt", "settings"},
        };

        for (String[] item : menu) {
            JButton btn = createSidebarButton(item[0], item[1]);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebarPanel.add(btn);
            sidebarPanel.add(Box.createVerticalStrut(6));
        }

        sidebarPanel.add(Box.createVerticalGlue());

        JButton btnLogout = createSidebarButton("Đăng xuất", null);
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setBackground(new Color(0xffb400));
        btnLogout.addActionListener(e -> {
            for (Frame f : Frame.getFrames()) {
                f.dispose();
            }
            new loginui().setVisible(true);
        });
        sidebarPanel.add(btnLogout);

        // Top bar with Menu button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(0x1a1a4e));
        JButton btnMenu = new JButton("Menu");
        btnMenu.setFont(new Font("Arial", Font.BOLD, 14));
        btnMenu.setForeground(Color.WHITE);
        btnMenu.setBackground(new Color(0x3451a8));
        btnMenu.setFocusPainted(false);
        btnMenu.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> toggleSidebar());
        topBar.add(btnMenu, BorderLayout.WEST);

        JLabel lblTitle = new JLabel("Hệ thống quản lý điểm trường trung học Vinschool", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        topBar.add(lblTitle, BorderLayout.CENTER);

        // Root panel
        root = new JPanel(new BorderLayout());
        root.add(topBar, BorderLayout.NORTH);
        root.add(sidebarPanel, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);

        // Start with sidebar visible
        sidebarPanel.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebarVisible = true;

        add(root, BorderLayout.CENTER);
        contentLayout.show(contentPanel, "dashboard");
        CauHinhGiaoDien.prepareFrame(this);
    }

    public void navigateTo(String card) {
        contentLayout.show(contentPanel, card);
        if (sidebarVisible) toggleSidebar();
    }

    private JButton createSidebarButton(String text, String card) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setMinimumSize(new Dimension(40, 42));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(0x3451a8));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (card != null) {
            btn.addActionListener(e -> contentLayout.show(contentPanel, card));
        }
        return btn;
    }

    private void toggleSidebar() {
        sidebarVisible = !sidebarVisible;
        int w = sidebarVisible ? SIDEBAR_WIDTH : 0;
        sidebarPanel.setPreferredSize(new Dimension(w, 0));
        sidebarPanel.setMinimumSize(new Dimension(0, 0));
        sidebarPanel.setMaximumSize(new Dimension(SIDEBAR_WIDTH, Integer.MAX_VALUE));
        sidebarPanel.revalidate();
        root.revalidate();
        root.repaint();
    }
}