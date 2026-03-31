package com.rent.system;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.DefaultTableModel;
import java.util.Vector;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LandlordFrame extends JFrame {
    private JDesktopPane desktopPane;
    private String currentLandlordName;
    private String currentLandlordUsername;

    // 无参构造
    public LandlordFrame() {
        this("房东", "landlord");
    }

    // 带参构造
    public LandlordFrame(String name, String username) {
        this.currentLandlordName = name;
        this.currentLandlordUsername = username;
        initialize();
    }

    private void initialize() {
        // 1. 窗口放大，更舒展（关键！解决空的问题）
        setTitle("房东界面 - " + currentLandlordName);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 2. 左右分割布局
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(220); // 左侧菜单宽度
        splitPane.setLeftComponent(createSideMenu());
        splitPane.setRightComponent(createDesktopPane());
        add(splitPane);
    }

    // 左侧菜单（美化版）
    private JPanel createSideMenu() {
        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(new Color(240, 240, 240));
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JButton btnHouse = new JButton("🏠 我的房源管理");
        JButton btnTenant = new JButton("👤 我的租客");
        JButton btnLogout = new JButton("🚪 退出登录");

        // 按钮样式：蓝色+白色字+圆角
        Font btnFont = new Font("微软雅黑", Font.PLAIN, 16);
        Color btnBg = new Color(0, 122, 204);
        Color btnFg = Color.WHITE;
        Border btnBorder = BorderFactory.createEmptyBorder(12, 25, 12, 25);

        for (JButton btn : new JButton[]{btnHouse, btnTenant, btnLogout}) {
            btn.setFont(btnFont);
            btn.setBackground(btnBg);
            btn.setForeground(btnFg);
            btn.setBorder(btnBorder);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setPreferredSize(new Dimension(200, 50));
            btn.setMaximumSize(new Dimension(200, 50));
        }

        // 按钮事件
        btnHouse.addActionListener(e -> openHouseManageFrame());
        btnTenant.addActionListener(e -> openTenantManageFrame());
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        // 菜单间距
        menuPanel.add(Box.createVerticalStrut(40));
        menuPanel.add(btnHouse);
        menuPanel.add(Box.createVerticalStrut(30));
        menuPanel.add(btnTenant);
        menuPanel.add(Box.createVerticalStrut(30));
        menuPanel.add(btnLogout);
        menuPanel.add(Box.createVerticalGlue()); // 把按钮推到上方

        return menuPanel;
    }

    // 右侧面板（欢迎面板+统计信息，彻底解决空）
    private JDesktopPane createDesktopPane() {
        desktopPane = new JDesktopPane();
        desktopPane.setBackground(Color.WHITE);

        // 欢迎面板（填满右侧空白）
        JInternalFrame welcomeFrame = new JInternalFrame("首页", false, false, false, false);
        welcomeFrame.setSize(850, 600);
        welcomeFrame.setLocation(30, 30);
        welcomeFrame.setLayout(new BorderLayout());
        welcomeFrame.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));

        // 顶部：欢迎标题
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        JLabel welcomeLabel = new JLabel(
            "<html><div style='text-align:center; padding:50px 0;'>"
            + "<h1 style='color:#007ACC; margin:0;'>👋 欢迎回来，" + currentLandlordName + "！</h1>"
            + "<p style='font-size:18px; color:#666; margin:15px 0 0;'>您可以管理自己的房源和租客信息</p>"
            + "</div></html>"
        );
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        // 中间：统计卡片（更有信息量）
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(0, 80, 40, 80));

        // 房源统计
        JLabel houseStat = new JLabel("<html><div style='text-align:center;'>"
            + "<h2 style='color:#007ACC; margin:0;'>" + getHouseCount() + "</h2>"
            + "<p style='color:#666; margin:5px 0 0;'>🏠 房源总数</p></div></html>");
        houseStat.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        // 空置统计
        JLabel vacantStat = new JLabel("<html><div style='text-align:center;'>"
            + "<h2 style='color:#28A745; margin:0;'>" + getVacantHouseCount() + "</h2>"
            + "<p style='color:#666; margin:5px 0 0;'>✅ 可租房源</p></div></html>");
        vacantStat.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        // 已租统计
        JLabel rentedStat = new JLabel("<html><div style='text-align:center;'>"
            + "<h2 style='color:#DC3545; margin:0;'>" + getRentedHouseCount() + "</h2>"
            + "<p style='color:#666; margin:5px 0 0;'>🔒 已租房源</p></div></html>");
        rentedStat.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        statsPanel.add(houseStat);
        statsPanel.add(vacantStat);
        statsPanel.add(rentedStat);

        // 底部：快速操作按钮
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
        JButton btnQuickAdd = new JButton("➕ 快速新增房源");
        btnQuickAdd.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        btnQuickAdd.setBackground(new Color(0, 122, 204));
        btnQuickAdd.setForeground(Color.WHITE);
        btnQuickAdd.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        btnQuickAdd.addActionListener(e -> openHouseManageFrame());
        btnPanel.add(btnQuickAdd);

        // 组装欢迎面板
        welcomeFrame.add(topPanel, BorderLayout.NORTH);
        welcomeFrame.add(statsPanel, BorderLayout.CENTER);
        welcomeFrame.add(btnPanel, BorderLayout.SOUTH);
        welcomeFrame.setVisible(true);

        desktopPane.add(welcomeFrame);
        return desktopPane;
    }

    // 打开房源管理
    private void openHouseManageFrame() {
        HouseManageFrame frame = new HouseManageFrame(currentLandlordName, currentLandlordUsername);
        frame.setSize(850, 600);
        frame.setLocation(30, 30);
        desktopPane.add(frame);
        frame.setVisible(true);
    }

    // 打开租客管理（占位）
    private void openTenantManageFrame() {
        JInternalFrame tenantFrame = new JInternalFrame("我的租客", true, true, true, true);
        tenantFrame.setSize(900, 650);
        tenantFrame.setLocation(30, 30);
        tenantFrame.setLayout(new BorderLayout());

        // 1. 表格列名
        Vector<String> columnNames = new Vector<>();
        columnNames.add("租客ID");
        columnNames.add("租客姓名");
        columnNames.add("电话号码");
        columnNames.add("租住房源");
        columnNames.add("入住日期");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        // 表格美化（和房源管理一致）
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(250);
        table.getColumnModel().getColumn(4).setPreferredWidth(150);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 122, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        tenantFrame.add(scrollPane, BorderLayout.CENTER);

        // 2. 加载租客数据
        loadTenantData(model);

        // 3. 底部刷新按钮
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.setBackground(new Color(0, 122, 204));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        bottomPanel.add(btnRefresh);
        tenantFrame.add(bottomPanel, BorderLayout.SOUTH);

        // 刷新事件
        btnRefresh.addActionListener(e -> loadTenantData(model));

        desktopPane.add(tenantFrame);
        tenantFrame.setVisible(true);
    }
 // 加载当前房东的租客数据
    private void loadTenantData(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            java.sql.Connection conn = DBUtil.getConnection();
            String sql = "SELECT t.id, t.name, t.phone, h.address, t.checkin_date " +
                         "FROM tenant t " +
                         "JOIN house h ON t.house_id = h.id " +
                         "WHERE h.landlord_name = (SELECT name FROM user WHERE username = ?)";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            java.sql.ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));          // 租客ID
                row.add(rs.getString("name"));        // 租客姓名
                row.add(rs.getString("phone"));       // 电话号码
                row.add(rs.getString("address"));     // 租住房源地址
                row.add(rs.getString("checkin_date"));// 入住日期
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 统计：房源总数
    private int getHouseCount() {
        int count = 0;
        try {
            java.sql.Connection conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM house WHERE landlord_name = (SELECT name FROM user WHERE username = ?)";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) count = rs.getInt(1);
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) { e.printStackTrace(); }
        return count;
    }

    // 统计：空置房源数
    private int getVacantHouseCount() {
        int count = 0;
        try {
            java.sql.Connection conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM house WHERE landlord_name = (SELECT name FROM user WHERE username = ?) AND status = '空置'";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) count = rs.getInt(1);
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) { e.printStackTrace(); }
        return count;
    }

    // 统计：已租房源数
    private int getRentedHouseCount() {
        int count = 0;
        try {
            java.sql.Connection conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM house WHERE landlord_name = (SELECT name FROM user WHERE username = ?) AND status = '已租'";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) count = rs.getInt(1);
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) { e.printStackTrace(); }
        return count;
    }
}