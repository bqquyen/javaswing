package ui;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import dao.tkdao;
import model.taikhoan;
import ui.admin.TrangChuAdmin;
import ui.gv.GiaoVienUI;
import ui.hs.HocSinhUI;

public class loginui extends JFrame {
    // Các thành phần nhập liệu và thao tác đăng nhập
    private JTextField txtEmail;
    private JPasswordField txtMatKhau;
    private JButton btnDangNhap;
    private JCheckBox chkHienMatKhau;
    private JLabel lblLogo;

    public loginui() {
        setTitle("Đăng nhập hệ thống");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set background color
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(0x3451a8));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Add logo
        try {
            ImageIcon logoIcon = new ImageIcon("icons/logo.png");
            Image logoImage = logoIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            lblLogo = new JLabel(new ImageIcon(logoImage));
            lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblLogo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            mainPanel.add(lblLogo);
        } catch (Exception e) {
            // If logo not found, show placeholder
            lblLogo = new JLabel("[LOGO]");
            lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblLogo.setForeground(Color.WHITE);
            lblLogo.setFont(new Font("Arial", Font.BOLD, 24));
            lblLogo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
            mainPanel.add(lblLogo);
        }

        // Title
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP", JLabel.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(lblTitle);

        // Email field with placeholder
        txtEmail = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(new Color(180, 180, 180));
                    g.setFont(getFont());
                    FontMetrics fm = g.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() + 2;
                    g.drawString("Email", 12, y);
                }
            }
        };
        txtEmail.setPreferredSize(new Dimension(300, 40));
        txtEmail.setMaximumSize(new Dimension(300, 40));
        txtEmail.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtEmail.setDocument(new LimitedDocument(50));
        txtEmail.setForeground(new Color(180, 180, 180));
        txtEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        txtEmail.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        txtEmail.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtEmail.getText().equals("Email")) {
                    txtEmail.setText("");
                }
                txtEmail.setForeground(Color.BLACK);
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtEmail.getText().isEmpty()) {
                    txtEmail.setText("Email");
                    txtEmail.setForeground(new Color(180, 180, 180));
                } else {
                    txtEmail.setForeground(Color.BLACK);
                }
            }
        });
        txtEmail.setForeground(new Color(180, 180, 180));
        mainPanel.add(txtEmail);
        mainPanel.add(Box.createVerticalStrut(10));

        // Password field with placeholder
        txtMatKhau = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) {
                    g.setColor(new Color(180, 180, 180));
                    g.setFont(getFont());
                    FontMetrics fm = g.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() + 2;
                    g.drawString("Mật khẩu", 12, y);
                }
            }
        };
        txtMatKhau.setPreferredSize(new Dimension(300, 40));
        txtMatKhau.setMaximumSize(new Dimension(300, 40));
        txtMatKhau.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtMatKhau.setDocument(new LimitedDocument(40));
        txtMatKhau.setForeground(new Color(180, 180, 180));
        txtMatKhau.setFont(new Font("Arial", Font.PLAIN, 14));
        txtMatKhau.setEchoChar((char)0);
        txtMatKhau.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(150, 150, 150), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        txtMatKhau.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(txtMatKhau.getPassword()).equals("Mật khẩu")) {
                    txtMatKhau.setText("");
                }
                txtMatKhau.setForeground(Color.BLACK);
                if (!chkHienMatKhau.isSelected()) {
                    txtMatKhau.setEchoChar('•');
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtMatKhau.getPassword().length == 0) {
                    txtMatKhau.setText("Mật khẩu");
                    txtMatKhau.setForeground(new Color(180, 180, 180));
                    txtMatKhau.setEchoChar((char)0);
                } else {
                    txtMatKhau.setForeground(Color.BLACK);
                    if (!chkHienMatKhau.isSelected()) {
                        txtMatKhau.setEchoChar('•');
                    }
                }
            }
        });
        mainPanel.add(txtMatKhau);
        mainPanel.add(Box.createVerticalStrut(10));

        // Show password checkbox
        chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
        chkHienMatKhau.setAlignmentX(Component.CENTER_ALIGNMENT);
        chkHienMatKhau.setForeground(Color.WHITE);
        chkHienMatKhau.setFont(new Font("Arial", Font.PLAIN, 13));
        chkHienMatKhau.setBackground(new Color(0x3451a8));
        chkHienMatKhau.setMaximumSize(new Dimension(300, 25));
        chkHienMatKhau.addActionListener(e -> {
            if (chkHienMatKhau.isSelected()) {
                if (!new String(txtMatKhau.getPassword()).equals("Mật khẩu")) {
                    txtMatKhau.setEchoChar((char)0);
                }
            } else {
                if (!new String(txtMatKhau.getPassword()).equals("Mật khẩu")) {
                    txtMatKhau.setEchoChar('•');
                }
            }
        });
        mainPanel.add(chkHienMatKhau);
        mainPanel.add(Box.createVerticalStrut(15));

        // Login button
        btnDangNhap = new JButton("Đăng nhập");
        btnDangNhap.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDangNhap.setPreferredSize(new Dimension(200, 42));
        btnDangNhap.setMaximumSize(new Dimension(200, 42));
        btnDangNhap.setBackground(new Color(0xffb400));
        btnDangNhap.setForeground(Color.WHITE);
        btnDangNhap.setFont(new Font("Arial", Font.BOLD, 15));
        btnDangNhap.setFocusPainted(false);
        btnDangNhap.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        btnDangNhap.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btnDangNhap.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnDangNhap.setBackground(new Color(0xffc333));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnDangNhap.setBackground(new Color(0xffb400));
            }
        });
        mainPanel.add(btnDangNhap);

        add(mainPanel);

        // Gợi ý tự động thêm đuôi email khi mất focus
        txtEmail.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String duLieuNhap = txtEmail.getText().trim();
                if (!duLieuNhap.isEmpty() && !duLieuNhap.contains("@") && !duLieuNhap.equals("Email")) {
                    if (duLieuNhap.equalsIgnoreCase("admin")) {
                        txtEmail.setText("admin");
                    } else if (duLieuNhap.startsWith("v.")) {
                        txtEmail.setText(duLieuNhap + "@vinschool.edu.vn");
                    } else {
                        txtEmail.setText(duLieuNhap + "@stu.vinschool.edu.vn");
                    }
                }
            }
        });

        // Sự kiện nút Đăng nhập
        ActionListener dangNhapAction = e -> {
            String email = txtEmail.getText().trim();
            String matKhau = new String(txtMatKhau.getPassword());

            if (email.isEmpty() || matKhau.isEmpty() || email.equals("Email") || matKhau.equals("Mật khẩu")) {
                JOptionPane.showMessageDialog(loginui.this,
                        "Không được để trống email hoặc mật khẩu!",
                        "Lỗi nhập liệu",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            tkdao tkDao = new tkdao();
            taikhoan tk = tkDao.checkLogin(email, matKhau);

            if (tk != null) {
                JOptionPane.showMessageDialog(loginui.this, "Đăng nhập thành công!");
                switch (tk.getRole()) {
                    case "HocSinh":
                        new HocSinhUI(tk.getMaHS()).setVisible(true);
                        break;
                    case "GiaoVien":
                        new GiaoVienUI(tk.getMaGV()).setVisible(true);
                        break;
                    case "ADMIN":
                        new TrangChuAdmin().setVisible(true);
                        break;
                    default:
                        JOptionPane.showMessageDialog(loginui.this,
                                "Role không hợp lệ: " + tk.getRole(),
                                "Lỗi hệ thống",
                                JOptionPane.ERROR_MESSAGE);
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(loginui.this,
                        "Sai email hoặc mật khẩu!",
                        "Đăng nhập thất bại",
                        JOptionPane.ERROR_MESSAGE);
                txtMatKhau.setText("");
                txtMatKhau.setEchoChar((char)0);
                txtMatKhau.setForeground(new Color(180, 180, 180));
                txtEmail.requestFocus();
            }
        };

        btnDangNhap.addActionListener(dangNhapAction);
        txtEmail.addActionListener(dangNhapAction);
        txtMatKhau.addActionListener(dangNhapAction);
    }

    // Lớp phụ để giới hạn ký tự nhập
    static class LimitedDocument extends PlainDocument {
        private int doDaiToiDa;
        public LimitedDocument(int doDaiToiDa) { this.doDaiToiDa = doDaiToiDa; }
        @Override
        public void insertString(int viTriChen, String chuoiNhap, AttributeSet thuocTinh) throws BadLocationException {
            if (chuoiNhap == null) return;
            if ((getLength() + chuoiNhap.length()) <= doDaiToiDa) {
                super.insertString(viTriChen, chuoiNhap, thuocTinh);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new loginui().setVisible(true);
        });
    }
}