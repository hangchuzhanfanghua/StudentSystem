  package com.rent.system;

import javax.swing.*;
import java.awt.*;

public class TenantFrame extends JFrame {
    private String currentTenantName;

    // 无参构造
    public TenantFrame() {
        this("租客");
    }

    // 带参构造
    public TenantFrame(String name) {
        this.currentTenantName = name;
        initialize();
    }

    private void initialize() {
        setTitle("租客界面 - " + currentTenantName);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("我的租房信息", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.add(new JLabel("你当前租住的房源：待查询...", SwingConstants.CENTER));
        mainPanel.add(content, BorderLayout.CENTER);

        JButton btnLogout = new JButton("退出登录");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(btnLogout);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}