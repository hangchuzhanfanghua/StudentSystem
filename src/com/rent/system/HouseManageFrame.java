package com.rent.system;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;

public class HouseManageFrame extends JInternalFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtAddress, txtArea, txtRent, txtStatus;
    private String currentLandlordName;
    private String currentLandlordUsername;

    public HouseManageFrame(String landlordName, String landlordUsername) {
        this.currentLandlordName = landlordName;
        this.currentLandlordUsername = landlordUsername;

        setTitle("房源管理");
        setSize(900, 650);
        setClosable(true);
        setResizable(true);
        setLayout(new BorderLayout());

        // ===================== 顶部搜索栏 =====================
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblSearch = new JLabel("地址搜索：");
        JTextField txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("搜索");
        JButton btnRefresh = new JButton("刷新");

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        add(searchPanel, BorderLayout.NORTH);

        // ===================== 中间表格 =====================
        Vector<String> columnNames = new Vector<>();
        columnNames.add("房源ID");
        columnNames.add("地址");
        columnNames.add("面积(㎡)");
        columnNames.add("租金(元/月)");
        columnNames.add("状态");

        model = new DefaultTableModel(columnNames, 0);
        table = new JTable(model);

        // 表格自适应，不截断，好看
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // 表格美化
        table.setRowHeight(28);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(0, 122, 204));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane, BorderLayout.CENTER);

        // ===================== 底部表单 =====================
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 15));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

        bottomPanel.add(new JLabel("地址："));
        txtAddress = new JTextField(15);
        bottomPanel.add(txtAddress);

        bottomPanel.add(new JLabel("面积："));
        txtArea = new JTextField(8);
        bottomPanel.add(txtArea);

        bottomPanel.add(new JLabel("租金："));
        txtRent = new JTextField(8);
        bottomPanel.add(txtRent);

        bottomPanel.add(new JLabel("状态："));
        txtStatus = new JTextField(8);
        txtStatus.setText("空置");
        bottomPanel.add(txtStatus);

        // 按钮统一风格（蓝色）
        JButton btnAdd = new JButton("添加");
        JButton btnEdit = new JButton("修改");
        JButton btnDel = new JButton("删除");

        for (JButton btn : new JButton[]{btnAdd, btnEdit, btnDel}) {
            btn.setBackground(new Color(0, 122, 204));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        }

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDel);
        add(bottomPanel, BorderLayout.SOUTH);

        // ===================== 加载数据 =====================
        loadHouseData();

        // ===================== 点击表格回填 =====================
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtAddress.setText(model.getValueAt(row, 1).toString());
                txtArea.setText(model.getValueAt(row, 2).toString());
                txtRent.setText(model.getValueAt(row, 3).toString());
                txtStatus.setText(model.getValueAt(row, 4).toString());
            }
        });

        // ===================== 刷新 =====================
        btnRefresh.addActionListener(e -> {
            loadHouseData();
            txtAddress.setText("");
            txtArea.setText("");
            txtRent.setText("");
            txtStatus.setText("空置");
        });
        // ===================== 搜索 =====================
        btnSearch.addActionListener(e -> {
            String key = txtSearch.getText().trim();
            searchHouse(key);
        });

        // ===================== 添加 =====================
        btnAdd.addActionListener(e -> {
            String address = txtAddress.getText().trim();
            String area = txtArea.getText().trim();
            String rent = txtRent.getText().trim();
            String status = txtStatus.getText().trim();

            if (address.isEmpty() || area.isEmpty() || rent.isEmpty() || status.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写完整信息");
                return;
            }

            try {
                Connection conn = DBUtil.getConnection();
                String sql = "INSERT INTO house(address,area,rent,status,landlord_name) VALUES(?,?,?,?,?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, address);
                ps.setString(2, area);
                ps.setString(3, rent);
                ps.setString(4, status);
                ps.setString(5, currentLandlordName);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "添加成功");
                loadHouseData();
                txtAddress.setText("");
                txtArea.setText("");
                txtRent.setText("");
                txtStatus.setText("空置");
                DBUtil.close(conn, ps,null);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ===================== 修改 =====================
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请选择一行");
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            String address = txtAddress.getText().trim();
            String area = txtArea.getText().trim();
            String rent = txtRent.getText().trim();
            String status = txtStatus.getText().trim();
            String oldStatus = model.getValueAt(row, 4).toString();

            if ("已租".equals(status) && !"已租".equals(oldStatus)) {
                // 修复 JDialog 构造方法
                JDialog dialog = new JDialog((JFrame) null, "录入租客信息", true);
                dialog.setSize(400, 280);
                dialog.setLocationRelativeTo(null);
                dialog.setLayout(new GridLayout(4, 2, 10, 10));

                JTextField txtName = new JTextField();
                JTextField txtPhone = new JTextField();
                JTextField txtCheckin = new JTextField();

                dialog.add(new JLabel("租客姓名:"));
                dialog.add(txtName);
                dialog.add(new JLabel("联系电话:"));
                dialog.add(txtPhone);
                dialog.add(new JLabel("入住日期(yyyy-MM-dd):"));
                dialog.add(txtCheckin);

                JButton btnConfirm = new JButton("确认租出");
                JButton btnCancel = new JButton("取消");
                dialog.add(btnConfirm);
                dialog.add(btnCancel);

                btnCancel.addActionListener(ev -> dialog.dispose());

                // 把 conn 定义在 btnConfirm 内部，避免作用域问题
                btnConfirm.addActionListener(ev -> {
                    Connection conn = null;
                    try {
                        conn = DBUtil.getConnection();
                        conn.setAutoCommit(false);

                        // 1. 更新房源
                        String sqlHouse = "UPDATE house SET address=?, area=?, rent=?, status=? WHERE id=?";
                        PreparedStatement psHouse = conn.prepareStatement(sqlHouse);
                        psHouse.setString(1, address);
                        psHouse.setString(2, area);
                        psHouse.setString(3, rent);
                        psHouse.setString(4, "已租");
                        psHouse.setString(5, id);
                        psHouse.executeUpdate();

                        // 2. 新增租客（适配 INT 类型 house_id）
                        String sqlTenant = "INSERT INTO tenant(name, phone, house_id, checkin_date) VALUES(?,?,?,?)";
                        PreparedStatement psTenant = conn.prepareStatement(sqlTenant);
                        psTenant.setString(1, txtName.getText());
                        psTenant.setString(2, txtPhone.getText());
                        psTenant.setInt(3, Integer.parseInt(id));
                        psTenant.setString(4, txtCheckin.getText());
                        psTenant.executeUpdate();

                        conn.commit();
                        JOptionPane.showMessageDialog(dialog, "租出成功！\n房源状态已更新为「已租」，租客信息已录入。");

                        dialog.dispose();
                        loadHouseData();
                        txtAddress.setText("");
                        txtArea.setText("");
                        txtRent.setText("");
                        txtStatus.setText("空置");

                        DBUtil.close(conn, psHouse, null);
                        DBUtil.close(conn, psTenant, null);

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        try {
                            if (conn != null) {
                                conn.rollback();
                            }
                            // 补全完整的 JOptionPane 调用
                            JOptionPane.showMessageDialog(dialog, "操作失败，已回滚！", "错误", JOptionPane.ERROR_MESSAGE);
                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }
                    }
                });

                dialog.setVisible(true);

            } else {
                try {
                    Connection conn = DBUtil.getConnection();
                    String sql = "UPDATE house SET address=?, area=?, rent=?, status=? WHERE id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, address);
                    ps.setString(2, area);
                    ps.setString(3, rent);
                    ps.setString(4, status);
                    ps.setString(5, id);
                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "修改成功");
                    loadHouseData();
                    txtAddress.setText("");
                    txtArea.setText("");
                    txtRent.setText("");
                    txtStatus.setText("空置");
                    DBUtil.close(conn, ps, null);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        // ===================== 删除 =====================
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "请选择一行");
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            String status = model.getValueAt(row, 4).toString();

            Connection conn = null;
            try {
                conn = DBUtil.getConnection();
                conn.setAutoCommit(false);

                // 不管状态如何，先删除所有关联的租客记录（包括手动插入的）
                String sqlTenant = "DELETE FROM tenant WHERE house_id=?";
                PreparedStatement psTenant = conn.prepareStatement(sqlTenant);
                psTenant.setInt(1, Integer.parseInt(id));
                psTenant.executeUpdate();

                // 再删除房源
                String sqlHouse = "DELETE FROM house WHERE id=?";
                PreparedStatement psHouse = conn.prepareStatement(sqlHouse);
                psHouse.setString(1, id);
                psHouse.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "删除成功！\n已同步删除所有关联租客记录");

                loadHouseData();
                txtAddress.setText("");
                txtArea.setText("");
                txtRent.setText("");
                txtStatus.setText("空置");

                DBUtil.close(conn, psTenant, null);
                DBUtil.close(conn, psHouse, null);

            } catch (Exception ex) {
                ex.printStackTrace();
                try {
                    if (conn != null) {
                        conn.rollback();
                    }
                    JOptionPane.showMessageDialog(this, "删除失败，已回滚！", "错误", JOptionPane.ERROR_MESSAGE);
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
        });
    }
    // ===================== 加载当前房东房源 =====================
    private void loadHouseData() {
        model.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM house WHERE landlord_name = (SELECT name FROM user WHERE username=?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("address"));
                row.add(rs.getString("area"));
                row.add(rs.getString("rent"));
                row.add(rs.getString("status"));
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===================== 搜索 =====================
    private void searchHouse(String key) {
        model.setRowCount(0);
        try {
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT * FROM house WHERE landlord_name=(SELECT name FROM user WHERE username=?) AND address LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, currentLandlordUsername);
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("address"));
                row.add(rs.getString("area"));
                row.add(rs.getString("rent"));
                row.add(rs.getString("status"));
                model.addRow(row);
            }
            DBUtil.close(conn, ps, rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}