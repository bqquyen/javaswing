package ui.admin;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import ui.loginui;
import ui.util.UIConfig;

public class AdminUI extends JFrame {

    public AdminUI() {
        setTitle("Giao diện chính - Admin");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // Set background color
        getContentPane().setBackground(new Color(0x262265));

        JPanel bangDieuKhien = new JPanel(new GridLayout(3, 2, 20, 20));
        bangDieuKhien.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        bangDieuKhien.setOpaque(false);

        JButton btnQLGV = new JButton("Quản lý giáo viên");
        btnQLGV.setFont(new Font("Arial", Font.BOLD, 18));
        btnQLGV.setBackground(new Color(0x3451a8));
        btnQLGV.setForeground(Color.WHITE);
        btnQLGV.setFocusPainted(false);
        btnQLGV.addActionListener(e -> {
            GVAdminUI gvUI = new GVAdminUI();
            gvUI.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    setVisible(true);
                }
            });
            setVisible(false);
            gvUI.setVisible(true);
        });

        JButton btnQLHS = new JButton("Quản lý học sinh");
        btnQLHS.setFont(new Font("Arial", Font.BOLD, 18));
        btnQLHS.setBackground(new Color(0x3451a8));
        btnQLHS.setForeground(Color.WHITE);
        btnQLHS.setFocusPainted(false);
        btnQLHS.addActionListener(e -> {
            HSAdminUI hsUI = new HSAdminUI();
            hsUI.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    setVisible(true);
                }
            });
            setVisible(false);
            hsUI.setVisible(true);
        });

        JButton btnQLMon = new JButton("Quản lý môn học");
        btnQLMon.setFont(new Font("Arial", Font.BOLD, 18));
        btnQLMon.setBackground(new Color(0x3451a8));
        btnQLMon.setForeground(Color.WHITE);
        btnQLMon.setFocusPainted(false);
        btnQLMon.addActionListener(e -> {
            MHAdminUI mhUI = new MHAdminUI();
            mhUI.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    setVisible(true);
                }
            });
            setVisible(false);
            mhUI.setVisible(true);
        });

        JButton btnQLDiem = new JButton("Quản lý điểm");
        btnQLDiem.setFont(new Font("Arial", Font.BOLD, 18));
        btnQLDiem.setBackground(new Color(0x3451a8));
        btnQLDiem.setForeground(Color.WHITE);
        btnQLDiem.setFocusPainted(false);
        btnQLDiem.addActionListener(e -> {
            DiemAdminUI diemUI = new DiemAdminUI();
            diemUI.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    setVisible(true);
                }
            });
            setVisible(false);
            diemUI.setVisible(true);
        });

        JButton btnCaiDat = new JButton("Cài đặt");
        btnCaiDat.setFont(new Font("Arial", Font.BOLD, 18));
        btnCaiDat.setBackground(new Color(0x3451a8));
        btnCaiDat.setForeground(Color.WHITE);
        btnCaiDat.setFocusPainted(false);
        btnCaiDat.addActionListener(e -> {
            SettingsAdminUI settingsUI = new SettingsAdminUI();
            settingsUI.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e2) {
                    setVisible(true);
                }
            });
            setVisible(false);
            settingsUI.setVisible(true);
        });

        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setFont(new Font("Arial", Font.BOLD, 18));
        btnDangXuat.setBackground(new Color(0xffb400));
        btnDangXuat.setForeground(Color.WHITE);
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.addActionListener(e -> {
            for (Frame f : Frame.getFrames()) {
                f.dispose();
            }
            new loginui().setVisible(true);
        });

        bangDieuKhien.add(btnQLGV);
        bangDieuKhien.add(btnQLHS);
        bangDieuKhien.add(btnCaiDat);
        bangDieuKhien.add(btnQLMon);
        bangDieuKhien.add(btnQLDiem);
        bangDieuKhien.add(btnDangXuat);

        add(bangDieuKhien, BorderLayout.CENTER);
        UIConfig.prepareFrame(this);
    }
}
