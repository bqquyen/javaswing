package ui.admin;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.prefs.Preferences;
import database.db;
import java.sql.Connection;
import java.sql.Statement;
import service.diemsv;
import ui.util.CauHinhGiaoDien;

public class BangDieuKhienCaiDat extends JPanel {
    private static final Preferences PREFS = Preferences.userRoot().node("btl_ui");
    private static final String KEY_BACKUP_PATH = "backup_path";
    private static final String KEY_AUTO_BACKUP = "auto_backup";
    private static final String KEY_BACKUP_INTERVAL = "backup_interval_sec";

    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private JSlider sldFont;
    private JLabel lblFont;
    private JCheckBox chkFullScreen;
    private JTextArea txtTroGiup;

    // Du lieu panel fields
    private JTextField txtBackupPath;
    private JCheckBox chkAutoBackup;
    private JComboBox<String> cbInterval;
    private Timer autoBackupTimer;

    // Cong thuc panel fields
    private JSpinner spHeSoTX, spHeSoGK, spHeSoCK, spMauSo, spHeSoHK1, spHeSoHK2;
    private JLabel lblPreview;
    
    public BangDieuKhienCaiDat() {
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(245);
        splitPane.setDividerSize(2);
        splitPane.setEnabled(false);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        leftPanel.setBackground(new Color(245, 247, 250));

        JButton btnGiaoDien = createNavButton("Giao di\u1ec7n", "giao_dien");
        JButton btnCongThuc = createNavButton("C\u00f4ng th\u1ee9c", "cong_thuc");
        JButton btnDuLieu = createNavButton("D\u1eef li\u1ec7u", "du_lieu");
        JButton btnLienHe = createNavButton("Li\u00ean h\u1ec7", "lien_he");

        leftPanel.add(btnGiaoDien);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnCongThuc);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnDuLieu);
        leftPanel.add(Box.createVerticalStrut(10));
        leftPanel.add(btnLienHe);
        leftPanel.add(Box.createVerticalGlue());

        contentPanel.add(createGiaoDienPanel(), "giao_dien");
        contentPanel.add(createCongThucPanel(), "cong_thuc");
        contentPanel.add(createDuLieuPanel(), "du_lieu");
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
        JPanel panel = createContentWrapper("Giao di\u1ec7n");
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        int macDinh = CauHinhGiaoDien.getFontSize();
        lblFont = new JLabel("C\u1ee1 ch\u1eef giao di\u1ec7n: " + macDinh);
        sldFont = new JSlider(12, 28, macDinh);
        sldFont.setMajorTickSpacing(2);
        sldFont.setMinorTickSpacing(1);
        sldFont.setPaintTicks(true);
        sldFont.setPaintLabels(true);
        sldFont.addChangeListener(e -> {
            if (!sldFont.getValueIsAdjusting()) {
                int val = sldFont.getValue();
                lblFont.setText("C\u1ee1 ch\u1eef giao di\u1ec7n: " + val);
                apDungFontRealtime();
            }
        });

        chkFullScreen = new JCheckBox("M\u1edf c\u1eeda s\u1ed5 \u1edf ch\u1ebf \u0111\u1ed9 to\u00e0n m\u00e0n h\u00ecnh", CauHinhGiaoDien.isFullScreen());
        JButton btnLuu = new JButton("L\u01b0u c\u00e0i \u0111\u1eb7t giao di\u1ec7n");
        btnLuu.addActionListener(e -> {
            CauHinhGiaoDien.setFontSize(sldFont.getValue());
            CauHinhGiaoDien.setFullScreen(chkFullScreen.isSelected());
            JOptionPane.showMessageDialog(this,
                    "\u0110\u00e3 l\u01b0u. M\u1edf l\u1ea1i c\u00e1c c\u1eeda s\u1ed5 \u0111\u1ec3 \u00e1p d\u1ee5ng c\u1ee1 ch\u1eef/to\u00e0n m\u00e0n h\u00ecnh m\u1edbi.");
        });
        JButton btnKhoiPhuc = new JButton("Kh\u00f4i ph\u1ee5c m\u1eb7c \u0111\u1ecbnh");
        btnKhoiPhuc.addActionListener(e -> {
            CauHinhGiaoDien.resetToDefaults();
            sldFont.setValue(CauHinhGiaoDien.getDefaultFontSize());
            chkFullScreen.setSelected(CauHinhGiaoDien.isFullScreen());
            lblFont.setText("C\u1ee1 ch\u1eef giao di\u1ec7n: " + CauHinhGiaoDien.getDefaultFontSize());
            apDungFontRealtime();
            JOptionPane.showMessageDialog(this, "\u0110\u00e3 kh\u00f4i ph\u1ee5c c\u00e0i \u0111\u1eb7t giao di\u1ec7n m\u1eb7c \u0111\u1ecbnh.");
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

        body.add(new JCheckBox("B\u1eadt n\u1ec1n t\u1ed1i cho khu v\u1ef1c qu\u1ea3n tr\u1ecb"));
        body.add(Box.createVerticalStrut(12));
        body.add(new JCheckBox("T\u1ef1 \u0111\u1ed9ng ghi nh\u1edb k\u00edch th\u01b0\u1edbc c\u1eeda s\u1ed5"));
        body.add(Box.createVerticalStrut(12));
        body.add(new JCheckBox("Hi\u1ec3n th\u1ecb g\u1ee3i \u00fd thao t\u00e1c nhanh"));
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    // ==================== CÔNG THỨC ====================
    private JPanel createCongThucPanel() {
        JPanel panel = createContentWrapper("C\u00f4ng th\u1ee9c t\u00ednh \u0111i\u1ec3m");
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Giải thích
        JLabel lblHuongDan = new JLabel("<html><b>C\u00f4ng th\u1ee9c t\u00ednh \u0110i\u1ec3m TB m\u00f4n h\u1ecdc k\u1ef3:</b><br>" +
            "TB = (T\u1ed5ng_TX\u00d7HSTX + GK\u00d7HSGK + CK\u00d7HSCK) / (S\u1ed1_TX + H\u1eb1ng_s\u1ed1)</html>");
        lblHuongDan.setFont(new Font("Arial", Font.PLAIN, 13));
        body.add(lblHuongDan);
        body.add(Box.createVerticalStrut(12));

        // Hệ số TX
        body.add(taoRow("H\u1ec7 s\u1ed1 \u0111i\u1ec3m TX:", spHeSoTX = taoSpinner(diemsv.getHeSoTX(), 0.5, 5.0, 0.5)));
        body.add(Box.createVerticalStrut(6));
        // Hệ số GK
        body.add(taoRow("H\u1ec7 s\u1ed1 \u0111i\u1ec3m GK:", spHeSoGK = taoSpinner(diemsv.getHeSoGK(), 0.5, 5.0, 0.5)));
        body.add(Box.createVerticalStrut(6));
        // Hệ số CK
        body.add(taoRow("H\u1ec7 s\u1ed1 \u0111i\u1ec3m CK:", spHeSoCK = taoSpinner(diemsv.getHeSoCK(), 0.5, 5.0, 0.5)));
        body.add(Box.createVerticalStrut(6));
        // Hằng số mẫu
        body.add(taoRow("H\u1eb1ng s\u1ed1 m\u1eabu (S\u1ed1_TX + ?):", spMauSo = taoSpinner(diemsv.getMauSoTXConst(), 1.0, 10.0, 1.0)));
        body.add(Box.createVerticalStrut(6));

        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(10));
        body.add(new JLabel("<html><b>C\u00f4ng th\u1ee9c t\u00ednh \u0110i\u1ec3m TB c\u1ea3 n\u0103m:</b><br>" +
            "TB_c\u1ea3_n\u0103m = (TB_HK1\u00d7HSHK1 + TB_HK2\u00d7HSHK2) / (HSHK1 + HSHK2)</html>"));
        body.add(Box.createVerticalStrut(8));
        // Hệ số HK1
        body.add(taoRow("H\u1ec7 s\u1ed1 HK1:", spHeSoHK1 = taoSpinner(diemsv.getHeSoHK1(), 0.5, 3.0, 0.5)));
        body.add(Box.createVerticalStrut(6));
        // Hệ số HK2
        body.add(taoRow("H\u1ec7 s\u1ed1 HK2:", spHeSoHK2 = taoSpinner(diemsv.getHeSoHK2(), 0.5, 3.0, 0.5)));
        body.add(Box.createVerticalStrut(12));

        // Preview
        lblPreview = new JLabel("V\u00ed d\u1ee5: TX=(8,9), GK=7, CK=8 -> TB=???");
        lblPreview.setFont(new Font("Arial", Font.ITALIC, 13));
        lblPreview.setForeground(new Color(0, 100, 0));
        body.add(lblPreview);
        body.add(Box.createVerticalStrut(12));

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnLuu = new JButton("\u00c1p d\u1ee5ng c\u00f4ng th\u1ee9c");
        btnLuu.addActionListener(e -> apDungCongThuc());
        JButton btnKhoiPhuc = new JButton("Kh\u00f4i ph\u1ee5c m\u1eb7c \u0111\u1ecbnh");
        btnKhoiPhuc.addActionListener(e -> {
            spHeSoTX.setValue(1.0);
            spHeSoGK.setValue(2.0);
            spHeSoCK.setValue(3.0);
            spMauSo.setValue(5.0);
            spHeSoHK1.setValue(1.0);
            spHeSoHK2.setValue(2.0);
            apDungCongThuc();
            JOptionPane.showMessageDialog(this, "\u0110\u00e3 kh\u00f4i ph\u1ee5c c\u00f4ng th\u1ee9c m\u1eb7c \u0111\u1ecbnh.");
        });
        btnRow.add(btnLuu);
        btnRow.add(btnKhoiPhuc);
        body.add(btnRow);

        // Thêm listener cập nhật preview
        for (JSpinner sp : new JSpinner[]{spHeSoTX, spHeSoGK, spHeSoCK, spMauSo, spHeSoHK1, spHeSoHK2}) {
            sp.addChangeListener(e -> capNhatPreview());
        }

        panel.add(body, BorderLayout.NORTH);
        return panel;
    }

    private JPanel taoRow(String label, JComponent comp) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(200, 28));
        row.add(lbl);
        row.add(comp);
        return row;
    }

    private JSpinner taoSpinner(double value, double min, double max, double step) {
        SpinnerNumberModel model = new SpinnerNumberModel(value, min, max, step);
        JSpinner sp = new JSpinner(model);
        sp.setPreferredSize(new Dimension(80, 28));
        return sp;
    }

    private void capNhatPreview() {
        double hsTX = (Double) spHeSoTX.getValue();
        double hsGK = (Double) spHeSoGK.getValue();
        double hsCK = (Double) spHeSoCK.getValue();
        double mau = (Double) spMauSo.getValue();

        // Giả sử 3TX: 8, 9, 7, GK=7, CK=8
        double tongTX = 8 + 9 + 7;
        int soTX = 3;
        double gk = 7, ck = 8;
        double tuSo = tongTX * hsTX + gk * hsGK + ck * hsCK;
        double mauSo = soTX + mau;
        double tbHK = Math.round(tuSo / mauSo * 10.0) / 10.0;

        double hsHK1 = (Double) spHeSoHK1.getValue();
        double hsHK2 = (Double) spHeSoHK2.getValue();
        double tbCN = Math.round((tbHK * hsHK1 + (tbHK+0.5) * hsHK2) / (hsHK1 + hsHK2) * 10.0) / 10.0;

        lblPreview.setText(String.format(
            "V\u00ed d\u1ee5: TX=(8,9,7), GK=7, CK=8 -> TB_HK=%.1f, TB_c\u1ea3_n\u0103m (HK1=%.1f, HK2=%.1f)=%.1f",
            tbHK, tbHK, tbHK+0.5, tbCN));
    }

    private void apDungCongThuc() {
        diemsv.setHeSoTX((Double) spHeSoTX.getValue());
        diemsv.setHeSoGK((Double) spHeSoGK.getValue());
        diemsv.setHeSoCK((Double) spHeSoCK.getValue());
        diemsv.setMauSoTXConst((Double) spMauSo.getValue());
        diemsv.setHeSoHK1((Double) spHeSoHK1.getValue());
        diemsv.setHeSoHK2((Double) spHeSoHK2.getValue());
        capNhatPreview();
        JOptionPane.showMessageDialog(this,
            "\u0110\u00e3 \u00e1p d\u1ee5ng c\u00f4ng th\u1ee9c m\u1edbi. \u0110\u00f3ng v\u00e0 m\u1edf l\u1ea1i b\u1ea3ng \u0111i\u1ec3m \u0111\u1ec3 th\u1ea5y k\u1ebft qu\u1ea3.",
            "Th\u00e0nh c\u00f4ng", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== DỮ LIỆU ====================
    private JPanel createDuLieuPanel() {
        JPanel panel = createContentWrapper("D\u1eef li\u1ec7u");
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // ---- Đường dẫn sao lưu ----
        JPanel pathPanel = new JPanel(new BorderLayout(6, 0));
        pathPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        JLabel lblPath = new JLabel("\u0110\u01b0\u1eddng d\u1eabn sao l\u01b0u:");
        txtBackupPath = new JTextField(PREFS.get(KEY_BACKUP_PATH, ""), 25);
        JButton btnChonPath = new JButton("Ch\u1ecdn th\u01b0 m\u1ee5c...");
        btnChonPath.addActionListener(e -> chonDuongDanSaoLuu());
        pathPanel.add(lblPath, BorderLayout.WEST);
        pathPanel.add(txtBackupPath, BorderLayout.CENTER);
        pathPanel.add(btnChonPath, BorderLayout.EAST);
        body.add(pathPanel);
        body.add(Box.createVerticalStrut(12));

        // ---- Sao lưu thủ công ----
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JButton btnSaoLuu = new JButton("Sao l\u01b0u d\u1eef li\u1ec7u (BACKUP)");
        btnSaoLuu.addActionListener(e -> saoLuuDuLieu());
        JButton btnLuuLai = new JButton("L\u01b0u l\u1ea1i");
        btnLuuLai.addActionListener(e -> {
            String path = txtBackupPath.getText().trim();
            if (path.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đường dẫn sao lưu trước!");
                return;
            }
            PREFS.put(KEY_BACKUP_PATH, path);
            JOptionPane.showMessageDialog(this, "Đã lưu đường dẫn sao lưu: " + path);
        });
        JButton btnKhoiPhucDuLieu = new JButton("Kh\u00f4i ph\u1ee5c d\u1eef li\u1ec7u (RESTORE)");
        btnKhoiPhucDuLieu.addActionListener(e -> khoiPhucDuLieu());
        btnRow.add(btnSaoLuu);
        btnRow.add(btnLuuLai);
        btnRow.add(btnKhoiPhucDuLieu);
        body.add(btnRow);
        body.add(Box.createVerticalStrut(12));

        // ---- Tự động sao lưu ----
        chkAutoBackup = new JCheckBox("Tự động sao lưu", PREFS.getBoolean(KEY_AUTO_BACKUP, false));
        chkAutoBackup.addActionListener(e -> xuLyAutoBackup());
        body.add(chkAutoBackup);
        body.add(Box.createVerticalStrut(6));

        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        intervalPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel lblKhoang = new JLabel("Khoảng thời gian:");
        lblKhoang.setPreferredSize(new Dimension(120, 28));
        intervalPanel.add(lblKhoang);

        String[] presets = {"1 phút", "5 phút", "15 phút", "30 phút", "1 giờ", "2 giờ", "6 giờ", "12 giờ", "1 ngày", "2 ngày", "7 ngày", "Tùy chỉnh..."};
        cbInterval = new JComboBox<>(presets);
        int savedSec = PREFS.getInt(KEY_BACKUP_INTERVAL, 3600);
        selectPresetOrCustom(savedSec);
        cbInterval.addActionListener(e -> {
            if ("Tùy chỉnh...".equals(cbInterval.getSelectedItem())) {
                String input = JOptionPane.showInputDialog(this,
                    "Nhập số giây giữa các lần sao lưu tự động:",
                    "Tùy chỉnh khoảng thời gian", JOptionPane.QUESTION_MESSAGE);
                if (input != null && !input.trim().isEmpty()) {
                    try {
                        int sec = Integer.parseInt(input.trim());
                        if (sec < 10) {
                            JOptionPane.showMessageDialog(this, "Tối thiểu 10 giây.");
                            return;
                        }
                        PREFS.putInt(KEY_BACKUP_INTERVAL, sec);
                        restartAutoBackupTimer();
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Số không hợp lệ!");
                    }
                }
            } else {
                int sec = presetToSeconds((String) cbInterval.getSelectedItem());
                if (sec > 0) {
                    PREFS.putInt(KEY_BACKUP_INTERVAL, sec);
                    restartAutoBackupTimer();
                }
            }
        });
        intervalPanel.add(cbInterval);
        body.add(intervalPanel);
        body.add(Box.createVerticalStrut(12));

        // ---- Bộ nhớ đệm ----
        JPanel cacheRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cacheRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JButton btnLamMoi = new JButton("Làm mới bộ nhớ đệm");
        btnLamMoi.addActionListener(e -> JOptionPane.showMessageDialog(this, "Đã làm mới bộ nhớ đệm."));
        JButton btnKhoiPhuc = new JButton("Khôi phục mặc định");
        btnKhoiPhuc.addActionListener(e -> {
            PREFS.remove(KEY_BACKUP_PATH);
            PREFS.remove(KEY_AUTO_BACKUP);
            PREFS.remove(KEY_BACKUP_INTERVAL);
            txtBackupPath.setText("");
            chkAutoBackup.setSelected(false);
            if (autoBackupTimer != null) autoBackupTimer.stop();
            JOptionPane.showMessageDialog(this, "Đã khôi phục cài đặt dữ liệu mặc định.");
        });
        cacheRow.add(btnLamMoi);
        cacheRow.add(btnKhoiPhuc);
        body.add(cacheRow);

        panel.add(body, BorderLayout.NORTH);

        // Khởi động timer nếu đã bật
        if (chkAutoBackup.isSelected() && !txtBackupPath.getText().trim().isEmpty()) {
            int sec = PREFS.getInt(KEY_BACKUP_INTERVAL, 3600);
            startAutoBackupTimer(sec);
        }

        return panel;
    }

    private void chonDuongDanSaoLuu() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String current = txtBackupPath.getText().trim();
        if (!current.isEmpty()) {
            File curDir = new File(current);
            if (curDir.exists()) fc.setCurrentDirectory(curDir);
        }
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtBackupPath.setText(fc.getSelectedFile().getAbsolutePath());
            PREFS.put(KEY_BACKUP_PATH, fc.getSelectedFile().getAbsolutePath());
        }
    }

    private void xuLyAutoBackup() {
        boolean on = chkAutoBackup.isSelected();
        PREFS.putBoolean(KEY_AUTO_BACKUP, on);
        if (on) {
            String path = txtBackupPath.getText().trim();
            if (path.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Bạn cần chọn đường dẫn để tự động sao lưu.\nVui lòng chọn thư mục lưu file backup.");
                chonDuongDanSaoLuu();
                path = txtBackupPath.getText().trim();
                if (path.isEmpty()) {
                    chkAutoBackup.setSelected(false);
                    return;
                }
            }
            int sec = PREFS.getInt(KEY_BACKUP_INTERVAL, 3600);
            startAutoBackupTimer(sec);
        } else {
            if (autoBackupTimer != null) autoBackupTimer.stop();
        }
    }

    private void startAutoBackupTimer(int sec) {
        if (autoBackupTimer != null) autoBackupTimer.stop();
        autoBackupTimer = new Timer(sec * 1000, e -> {
            String path = txtBackupPath.getText().trim();
            if (!path.isEmpty()) {
                thucHienSaoLuu(path + File.separator + "auto_backup_" + System.currentTimeMillis() + ".bak");
            }
        });
        autoBackupTimer.setInitialDelay(sec * 1000);
        autoBackupTimer.start();
    }

    private void restartAutoBackupTimer() {
        if (chkAutoBackup.isSelected()) {
            int sec = PREFS.getInt(KEY_BACKUP_INTERVAL, 3600);
            startAutoBackupTimer(sec);
        }
    }

    private int presetToSeconds(String preset) {
        if (preset == null) return 0;
        if (preset.equals("1 phút")) return 60;
        if (preset.equals("5 phút")) return 300;
        if (preset.equals("15 phút")) return 900;
        if (preset.equals("30 phút")) return 1800;
        if (preset.equals("1 giờ")) return 3600;
        if (preset.equals("2 giờ")) return 7200;
        if (preset.equals("6 giờ")) return 21600;
        if (preset.equals("12 giờ")) return 43200;
        if (preset.equals("1 ngày")) return 86400;
        if (preset.equals("2 ngày")) return 172800;
        if (preset.equals("7 ngày")) return 604800;
        return 0;
    }

    private void selectPresetOrCustom(int sec) {
        String[] presets = {"1 phút", "5 phút", "15 phút", "30 phút", "1 giờ", "2 giờ", "6 giờ", "12 giờ", "1 ngày", "2 ngày", "7 ngày", "Tùy chỉnh..."};
        int[] vals = {60, 300, 900, 1800, 3600, 7200, 21600, 43200, 86400, 172800, 604800};
        for (int i = 0; i < vals.length; i++) {
            if (vals[i] == sec) {
                cbInterval.setSelectedIndex(i);
                return;
            }
        }
        cbInterval.setSelectedIndex(presets.length - 1); // Tùy chỉnh
    }

    private void saoLuuDuLieu() {
        String dir = txtBackupPath.getText().trim();
        if (dir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đường dẫn sao lưu trước!");
            return;
        }
        String fileName = "backup_" + System.currentTimeMillis() + ".bak";
        String fullPath = dir + File.separator + fileName;
        thucHienSaoLuu(fullPath);
    }

    private void thucHienSaoLuu(String fullPath) {
        String path = fullPath.replace("\\", "\\\\");
        String sql = "BACKUP DATABASE QLDiem TO DISK = '" + path + "' WITH FORMAT, NAME = 'Full Backup of QLDiem'";
        try (Connection conn = db.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            JOptionPane.showMessageDialog(this,
                "Sao l\u01b0u th\u00e0nh c\u00f4ng!\nFile: " + fullPath,
                "Th\u00e0nh c\u00f4ng", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "L\u1ed7i khi sao l\u01b0u: " + e.getMessage(),
                "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void khoiPhucDuLieu() {
        int xacNhan = JOptionPane.showConfirmDialog(this,
            "Kh\u00f4i ph\u1ee5c s\u1ebd x\u00f3a to\u00e0n b\u1ed9 d\u1eef li\u1ec7u hi\u1ec7n t\u1ea1i v\u00e0 thay th\u1ebf b\u1eb1ng d\u1eef li\u1ec7u t\u1eeb file backup!\n\nB\u1ea1n c\u00f3 ch\u1eafc mu\u1ed1n ti\u1ebfp t\u1ee5c?",
            "C\u1ea3nh b\u00e1o", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (xacNhan != JOptionPane.YES_OPTION) return;

        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("SQL Server Backup (*.bak)", "bak"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        String path = file.getAbsolutePath().replace("\\", "\\\\");

        String saUser = "sa";
        String saPass = JOptionPane.showInputDialog(this,
            "Nh\u1eadp m\u1eadt kh\u1ea9u t\u00e0i kho\u1ea3n SA \u0111\u1ec3 th\u1ef1c hi\u1ec7n RESTORE:",
            "X\u00e1c th\u1ef1c SA", JOptionPane.QUESTION_MESSAGE);
        if (saPass == null || saPass.trim().isEmpty()) return;

        String sql = "RESTORE DATABASE QLDiem FROM DISK = '" + path + "' WITH REPLACE";
        try (Connection conn = db.getConnection(saUser, saPass); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            JOptionPane.showMessageDialog(this,
                "Kh\u00f4i ph\u1ee5c d\u1eef li\u1ec7u th\u00e0nh c\u00f4ng!",
                "Th\u00e0nh c\u00f4ng", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "L\u1ed7i khi kh\u00f4i ph\u1ee5c: " + e.getMessage() +
                "\n\nG\u1ee3i \u00fd: Ch\u1ea1y RESTORE tr\u1ef1c ti\u1ebfp trong SSMS \u0111\u1ec3 tr\u00e1nh l\u1ed7i quy\u1ec1n.",
                "L\u1ed7i", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private JPanel createLienHePanel() {
        JPanel panel = createContentWrapper("Li\u00ean h\u1ec7");
        txtTroGiup = new JTextArea(
                "M\u1ecdi th\u1eafc m\u1eafc v\u1ec1 h\u1ec7 th\u1ed1ng xin vui l\u00f2ng li\u00ean h\u1ec7:\n\n" +
                "Email: gpgqqg@gmail.com\n\n" +
                "Ch\u00fang t\u00f4i s\u1ebd ph\u1ea3n h\u1ed3i trong th\u1eddi gian s\u1edbm nh\u1ea5t.");
        txtTroGiup.setEditable(false);
        txtTroGiup.setLineWrap(true);
        txtTroGiup.setWrapStyleWord(true);
        txtTroGiup.setFont(new Font("Arial", Font.PLAIN, 15));
        txtTroGiup.setBackground(panel.getBackground());
        panel.add(txtTroGiup, BorderLayout.CENTER);
        return panel;
    }
}