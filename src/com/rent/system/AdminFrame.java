package com.rent.system;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;

public class AdminFrame extends JFrame {
    private JDesktopPane desktopPane;

    public AdminFrame() {
        this("管理员");
    }

    public AdminFrame(String name) {
        setTitle("租房系统 - 管理员后台 - " + name);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(220);
        splitPane.setLeftComponent(createSideMenu());
        splitPane.setRightComponent(createDesktopPane());
        add(splitPane);
    }

    private JPanel createSideMenu() {
        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(new Color(240, 240, 240));
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        Font btnFont = new Font("微软雅黑", Font.PLAIN, 16);
        Color btnBg = new Color(0, 122, 204);
        Color btnFg = Color.WHITE;
        Border btnBorder = BorderFactory.createEmptyBorder(12, 25, 12, 25);

        JButton btnUser = new JButton("👤 用户管理");
        JButton btnHouse = new JButton("🏠 房源管理");
        JButton btnTenant = new JButton("👥 所有租客");
        JButton btnLogout = new JButton("🚪 退出登录");

        for (JButton btn : new JButton[]{btnUser, btnHouse, btnTenant, btnLogout}) {
            btn.setFont(btnFont);
            btn.setBackground(btnBg);
            btn.setForeground(btnFg);
            btn.setBorder(btnBorder);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        btnUser.addActionListener(e -> openUserManageFrame());
        btnHouse.addActionListener(e -> openAllHouseFrame());
        btnTenant.addActionListener(e -> openAllTenantFrame());
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        menuPanel.add(Box.createVerticalStrut(40));
        menuPanel.add(btnUser);
        menuPanel.add(Box.createVerticalStrut(30));
        menuPanel.add(btnHouse);
        menuPanel.add(Box.createVerticalStrut(30));
        menuPanel.add(btnTenant);
        menuPanel.add(Box.createVerticalStrut(30));
        menuPanel.add(btnLogout);
        menuPanel.add(Box.createVerticalGlue());

        return menuPanel;
    }

    private JDesktopPane createDesktopPane() {
        desktopPane = new JDesktopPane();
        desktopPane.setBackground(Color.WHITE);
        return desktopPane;
    }

    // ========== 用户管理（完整修复版） ==========
    private void openUserManageFrame() {
        JInternalFrame userFrame = new JInternalFrame("用户管理", true, true, true, true);
        userFrame.setSize(900, 650);
        userFrame.setLocation(30, 30);
        userFrame.setLayout(new BorderLayout());

        Vector<String> columnNames = new Vector<>();
        columnNames.add("序号");
        columnNames.add("真实ID");
        columnNames.add("用户名");
        columnNames.add("姓名");
        columnNames.add("角色");
        columnNames.add("密码");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 122, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        userFrame.add(scrollPane, BorderLayout.CENTER);
        loadUserData(model);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));

     // 定义所有输入框（包括真实ID）
        JTextField txtId = new JTextField(6);
        JTextField txtUsername = new JTextField(10);
        JTextField txtName = new JTextField(10);
        JTextField txtRole = new JTextField(6);
        JTextField txtPwd = new JTextField(8);

        // 把标签和输入框加到面板里
        bottomPanel.add(new JLabel("真实ID:"));
        bottomPanel.add(txtId);
        bottomPanel.add(new JLabel("用户名:"));
        bottomPanel.add(txtUsername);
        bottomPanel.add(new JLabel("姓名:"));
        bottomPanel.add(txtName);
        bottomPanel.add(new JLabel("角色:"));
        bottomPanel.add(txtRole);
        bottomPanel.add(new JLabel("密码:"));
        bottomPanel.add(txtPwd);

        // 定义按钮
        JButton btnAdd = new JButton("添加");
        JButton btnEdit = new JButton("修改");
        JButton btnDel = new JButton("删除");
        JButton btnRefresh = new JButton("刷新");

        // 按钮样式
        Font btnFont = new Font("微软雅黑", Font.PLAIN, 14);
        Color btnBg = new Color(0, 122, 204);
        Color btnFg = Color.WHITE;
        for (JButton btn : new JButton[]{btnAdd, btnEdit, btnDel, btnRefresh}) {
            btn.setFont(btnFont);
            btn.setBackground(btnBg);
            btn.setForeground(btnFg);
            bottomPanel.add(btn);
        }

        // 把面板加到窗口下方
        userFrame.add(bottomPanel, BorderLayout.SOUTH);

        // 点击表格行自动填充（包含真实ID）
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    txtId.setText(model.getValueAt(row, 1).toString());
                    txtUsername.setText(model.getValueAt(row, 2).toString());
                    txtName.setText(model.getValueAt(row, 3).toString());
                    txtRole.setText(model.getValueAt(row, 4).toString());
                    txtPwd.setText(model.getValueAt(row, 5).toString());
                }
            }
        });

        // 刷新按钮：清空输入框
        btnRefresh.addActionListener(e -> {
            loadUserData(model);
            txtId.setText("");
            txtUsername.setText("");
            txtName.setText("");
            txtRole.setText("");
            txtPwd.setText("");
        });

        // 添加按钮（支持手动指定真实ID）
        btnAdd.addActionListener(e -> {
            try {
                Connection conn = DBUtil.getConnection();
                String sql = "INSERT INTO user(id, username, name, role, password) VALUES(?,?,?,?,?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtId.getText());
                ps.setString(2, txtUsername.getText());
                ps.setString(3, txtName.getText());
                ps.setString(4, txtRole.getText());
                ps.setString(5, txtPwd.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "添加成功");
                loadUserData(model);
                txtId.setText("");
                txtUsername.setText("");
                txtName.setText("");
                txtRole.setText("");
                txtPwd.setText("");
                DBUtil.close(conn, ps, null);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // 修改按钮（用输入框里的真实ID）
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一行数据");
                return;
            }
            String role = model.getValueAt(row, 4).toString();
            if ("admin".equals(role)) {
                JOptionPane.showMessageDialog(this, "管理员账号不可修改！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                String id = txtId.getText();
                Connection conn = DBUtil.getConnection();
                String sql = "UPDATE user SET username=?,name=?,role=?,password=? WHERE id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtUsername.getText());
                ps.setString(2, txtName.getText());
                ps.setString(3, txtRole.getText());
                ps.setString(4, txtPwd.getText());
                ps.setString(5, id);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "修改成功");
                loadUserData(model);
                txtId.setText("");
                txtUsername.setText("");
                txtName.setText("");
                txtRole.setText("");
                txtPwd.setText("");
                DBUtil.close(conn, ps, null);
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // 删除按钮（用输入框里的真实ID）
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一行数据");
                return;
            }
            String role = model.getValueAt(row, 4).toString();
            if ("admin".equals(role)) {
                JOptionPane.showMessageDialog(this, "管理员账号不可删除！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除该用户？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String id = txtId.getText();
                    Connection conn = DBUtil.getConnection();
                    String sql = "DELETE FROM user WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "删除成功");
                    loadUserData(model);
                    txtId.setText("");
                    txtUsername.setText("");
                    txtName.setText("");
                    txtRole.setText("");
                    txtPwd.setText("");
                    DBUtil.close(conn, ps, null);
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        // 5. 删除按钮：禁止删除管理员 + 删除后清空输入框
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一行数据");
                return;
            }
            // 禁止删除管理员
            String role = model.getValueAt(row, 3).toString();
            if ("admin".equals(role)) {
                JOptionPane.showMessageDialog(this, "管理员账号不可删除！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "确定删除该用户？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String id = model.getValueAt(row, 1).toString();
                    Connection conn = DBUtil.getConnection();
                    String sql = "DELETE FROM user WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "删除成功");
                    loadUserData(model);
                    txtUsername.setText("");
                    txtName.setText("");
                    txtRole.setText("");
                    txtPwd.setText("");
                    DBUtil.close(conn, ps, null);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        desktopPane.add(userFrame);
        userFrame.setVisible(true);
    }

    private void loadUserData(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            int seq = 1; // 序号从1开始
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(seq++)); // 序号列
                row.add(rs.getString("id"));    // 真实ID（用于增删改）
                row.add(rs.getString("username"));
                row.add(rs.getString("name"));
                row.add(rs.getString("role"));
                row.add(rs.getString("password"));
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ========== 房源管理 ==========
    private void openAllHouseFrame() {
        JInternalFrame houseFrame = new JInternalFrame("所有房源管理", true, true, true, true);
        houseFrame.setSize(900, 650);
        houseFrame.setLocation(30, 30);
        houseFrame.setLayout(new BorderLayout());

        Vector<String> columnNames = new Vector<>();
        columnNames.add("房源ID");
        columnNames.add("地址");
        columnNames.add("面积(㎡)");
        columnNames.add("租金(元/月)");
        columnNames.add("状态");
        columnNames.add("房东姓名");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 122, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        houseFrame.add(scrollPane, BorderLayout.CENTER);
        loadAllHouseData(model);

        JPanel bottomPanel = new JPanel();
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.setBackground(new Color(0, 122, 204));
        btnRefresh.setForeground(Color.WHITE);
        bottomPanel.add(btnRefresh);
        houseFrame.add(bottomPanel, BorderLayout.SOUTH);
        btnRefresh.addActionListener(e -> loadAllHouseData(model));

        desktopPane.add(houseFrame);
        houseFrame.setVisible(true);
    }

    private void loadAllHouseData(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT h.id, h.address, h.area, h.rent, h.status, h.landlord_name FROM house h";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("address"));
                row.add(rs.getString("area"));
                row.add(rs.getString("rent"));
                row.add(rs.getString("status"));
                row.add(rs.getString("landlord_name"));
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ========== 租客管理 ==========
    private void openAllTenantFrame() {
        JInternalFrame tenantFrame = new JInternalFrame("所有租客管理", true, true, true, true);
        tenantFrame.setSize(900, 650);
        tenantFrame.setLocation(30, 30);
        tenantFrame.setLayout(new BorderLayout());

        Vector<String> columnNames = new Vector<>();
        columnNames.add("租客ID");
        columnNames.add("租客姓名");
        columnNames.add("电话号码");
        columnNames.add("租住房源");
        columnNames.add("房东姓名");
        columnNames.add("入住日期");

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);

        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 122, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        tenantFrame.add(scrollPane, BorderLayout.CENTER);
        loadAllTenantData(model);

        JPanel bottomPanel = new JPanel();
        JButton btnRefresh = new JButton("刷新");
        btnRefresh.setBackground(new Color(0, 122, 204));
        btnRefresh.setForeground(Color.WHITE);
        bottomPanel.add(btnRefresh);
        tenantFrame.add(bottomPanel, BorderLayout.SOUTH);
        btnRefresh.addActionListener(e -> loadAllTenantData(model));

        desktopPane.add(tenantFrame);
        tenantFrame.setVisible(true);
    }

    private void loadAllTenantData(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT t.id, t.name, t.phone, h.address, u.name AS landlord_name, t.checkin_date " +
                         "FROM tenant t JOIN house h ON t.house_id = h.id JOIN user u ON h.landlord_name = u.name";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("name"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("address"));
                row.add(rs.getString("landlord_name"));
                row.add(rs.getString("checkin_date"));
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}