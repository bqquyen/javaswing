package ui.gv;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;
import ui.util.CauHinhGiaoDien;

public class CaiDatGV extends JPanel {
    private static final Preferences PREFS = Preferences.userRoot().node("btl_ui");

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private JSlider sldFont;
    private JLabel lblFont;
    private JCheckBox chkFullScreen;
    private JTextArea txtTroGiup;

    public CaiDatGV() {
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(245);
        splitPane.setDividerSize(2);
        splitPane.setEnabled(false);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        leftPanel.setBackground(new Color(245, 247, 250));

        JButton btnGiaoDien = createNavButton("Giao diện", "giao_dien");
        JButton btnLienHe = createNavButton("Liên hệ", "lien_he");

        leftPanel.add(btnGiaoDien);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnLienHe);
        leftPanel.add(Box.createVerticalGlue());

        contentPanel.add(createGiaoDienPanel(), "giao_dien");
        contentPanel.add(createLienHePanel(), "lien_he");

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(contentPanel);

        add(splitPane, BorderLayout.CENTER);
        contentLayout.show(contentPanel, "giao_dien");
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

    // ==================== GIAO DIEN ====================
    private void apDungFontRealtime() {
        int size = sldFont.getValue();
        CauHinhGiaoDien.setFontSize(size);
        Window win = SwingUtilities.getWindowAncestor(this);
        if (win instanceof JFrame) {
            CauHinhGiaoDien.applyFontRecursively(((JFrame) win).getContentPane());
            ((JFrame) win).revalidate();
            ((JFrame) win).repaint();
        }
    }

    private JPanel createGiaoDienPanel() {
        JPanel panel = createContentWrapper("Giao diện");
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        int macDinh = CauHinhGiaoDien.getFontSize();
        lblFont = new JLabel("Cỡ chữ giao diện: " + macDinh);
        sldFont = new JSlider(12, 28, macDinh);
        sldFont.setMajorTickSpacing(2);
        sldFont.setMinorTickSpacing(1);
        sldFont.setPaintTicks(true);
        sldFont.setPaintLabels(true);
        sldFont.addChangeListener(e -> {
            if (!sldFont.getValueIsAdjusting()) {
                int val = sldFont.getValue();
                lblFont.setText("Cỡ chữ giao diện: " + val);
                apDungFontRealtime();
            }
        });

        chkFullScreen = new JCheckBox("Mở cửa sổ ở chế độ toàn màn hình", CauHinhGiaoDien.isFullScreen());
        JButton btnLuu = new JButton("Lưu cài đặt giao diện");
        btnLuu.addActionListener(e -> {
            CauHinhGiaoDien.setFontSize(sldFont.getValue());
            CauHinhGiaoDien.setFullScreen(chkFullScreen.isSelected());
            JOptionPane.showMessageDialog(this,
                    "Đã lưu. Mở lại các cửa sổ để áp dụng cỡ chữ/toàn màn hình mới.");
        });
        JButton btnKhoiPhuc = new JButton("Khôi phục mặc định");
        btnKhoiPhuc.addActionListener(e -> {
            CauHinhGiaoDien.resetToDefaults();
            sldFont.setValue(CauHinhGiaoDien.getDefaultFontSize());
            chkFullScreen.setSelected(CauHinhGiaoDien.isFullScreen());
            lblFont.setText("Cỡ chữ giao diện: " + CauHinhGiaoDien.getDefaultFontSize());
            apDungFontRealtime();
            JOptionPane.showMessageDialog(this, "Đã khôi phục cài đặt giao diện mặc định.");
        });

        body.add(lblFont);
        body.add(Box.createVerticalStrut(8));
        body.add(sldFont);
        body.add(Box.createVerticalStrut(12));
        body.add(chkFullScreen);
        body.add(Box.createVerticalStrut(12));
        body.add(btnLuu);
        body.add(Box.createVerticalStrut(6));
        body.add(btnKhoiPhuc);
        body.add(Box.createVerticalStrut(18));
        body.add(new JCheckBox("Hiển thị gợi ý thao tác nhanh"));

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createLienHePanel() {
        JPanel panel = createContentWrapper("Liên hệ");
        txtTroGiup = new JTextArea(
                "Mọi thắc mắc về hệ thống xin vui lòng liên hệ:\n\n" +
                "Email: gpgqqg@gmail.com\n\n" +
                "Chúng tôi sẽ phản hồi trong thời gian sớm nhất.");
        txtTroGiup.setEditable(false);
        txtTroGiup.setLineWrap(true);
        txtTroGiup.setWrapStyleWord(true);
        txtTroGiup.setFont(new Font("Arial", Font.PLAIN, 15));
        txtTroGiup.setBackground(panel.getBackground());
        panel.add(txtTroGiup, BorderLayout.CENTER);
        return panel;
    }
}