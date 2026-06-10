package ui.admin;

import javax.swing.*;
import java.awt.*;
import ui.util.CauHinhGiaoDien;

public class CaiDat extends JFrame {
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);

    public CaiDat() {
        setTitle("Cài đặt hệ thống");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(245); // ~1/4 width
        splitPane.setDividerSize(2);
        splitPane.setEnabled(false);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        leftPanel.setBackground(new Color(245, 247, 250));

        JButton btnGiaoDien = createNavButton("Giao diện", "giao_dien");
        JButton btnTraCuu = createNavButton("Tra cứu", "tra_cuu");
        JButton btnDuLieu = createNavButton("Dữ liệu", "du_lieu");
        JButton btnTroGiup = createNavButton("Trợ giúp", "tro_giup");

        leftPanel.add(btnGiaoDien);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnTraCuu);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnDuLieu);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnTroGiup);
        leftPanel.add(Box.createVerticalGlue());

        contentPanel.add(createGiaoDienPanel(), "giao_dien");
        contentPanel.add(createTraCuuPanel(), "tra_cuu");
        contentPanel.add(createDuLieuPanel(), "du_lieu");
        contentPanel.add(createTroGiupPanel(), "tro_giup");

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(contentPanel);

        add(splitPane, BorderLayout.CENTER);
        contentLayout.show(contentPanel, "giao_dien");
        CauHinhGiaoDien.prepareFrame(this);
    }

    private JButton createNavButton(String text, String card) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.addActionListener(e -> contentLayout.show(contentPanel, card));
        return button;
    }

    private JPanel createContentWrapper(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(lblTitle, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createGiaoDienPanel() {
        JPanel panel = createContentWrapper("Giao diện");
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        int macDinh = CauHinhGiaoDien.getFontSize();
        JLabel lblFont = new JLabel("Cỡ chữ giao diện: " + macDinh);
        JSlider sldFont = new JSlider(12, 30, macDinh);
        sldFont.setMajorTickSpacing(3);
        sldFont.setMinorTickSpacing(1);
        sldFont.setPaintTicks(true);
        sldFont.setPaintLabels(true);
        sldFont.addChangeListener(e -> lblFont.setText("Cỡ chữ giao diện: " + sldFont.getValue()));

        JCheckBox chkFullScreen = new JCheckBox("Mở cửa sổ ở chế độ toàn màn hình", CauHinhGiaoDien.isFullScreen());
        JButton btnLuu = new JButton("Lưu cài đặt giao diện");
        btnLuu.addActionListener(e -> {
            CauHinhGiaoDien.setFontSize(sldFont.getValue());
            CauHinhGiaoDien.setFullScreen(chkFullScreen.isSelected());
            JOptionPane.showMessageDialog(this,
                    "Đã lưu. Mở lại các cửa sổ để áp dụng cỡ chữ/toàn màn hình mới.");
        });

        body.add(lblFont);
        body.add(Box.createVerticalStrut(8));
        body.add(sldFont);
        body.add(Box.createVerticalStrut(12));
        body.add(chkFullScreen);
        body.add(Box.createVerticalStrut(12));
        body.add(btnLuu);
        body.add(Box.createVerticalStrut(18));

        body.add(new JCheckBox("Bật nền tối cho khu vực quản trị"));
        body.add(Box.createVerticalStrut(12));
        body.add(new JCheckBox("Tự động ghi nhớ kích thước cửa sổ"));
        body.add(Box.createVerticalStrut(12));
        body.add(new JCheckBox("Hiển thị gợi ý thao tác nhanh"));
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTraCuuPanel() {
        JPanel panel = createContentWrapper("Tra cứu");
        JTextArea txt = new JTextArea(
                "- Tối thiểu ký tự tìm kiếm: 2\n" +
                "- Giới hạn ô nhập tra cứu: 50 ký tự\n" +
                "- Hỗ trợ tìm tiếng Việt có dấu/không dấu\n" +
                "- Có thể lọc thêm theo năm sinh, giới tính, năm học.");
        txt.setEditable(false);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setFont(new Font("Arial", Font.PLAIN, 15));
        txt.setBackground(panel.getBackground());
        panel.add(txt, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDuLieuPanel() {
        JPanel panel = createContentWrapper("Dữ liệu");
        JPanel body = new JPanel(new GridLayout(0, 1, 0, 10));
        body.add(new JButton("Sao lưu dữ liệu (demo)"));
        body.add(new JButton("Khôi phục dữ liệu (demo)"));
        body.add(new JButton("Làm mới bộ nhớ đệm (demo)"));
        panel.add(body, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createTroGiupPanel() {
        JPanel panel = createContentWrapper("Trợ giúp");
        JTextArea txt = new JTextArea(
                "Hướng dẫn nhanh:\n" +
                "1) Vào Quản lý học sinh để chọn lớp hoặc tra cứu học sinh.\n" +
                "2) Ở các ô tìm kiếm, nhập từ 2 ký tự trở lên.\n" +
                "3) Nếu không có kết quả, thông báo sẽ hiển thị ở giữa bảng.");
        txt.setEditable(false);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setFont(new Font("Arial", Font.PLAIN, 15));
        txt.setBackground(panel.getBackground());
        panel.add(txt, BorderLayout.CENTER);
        return panel;
    }
}
