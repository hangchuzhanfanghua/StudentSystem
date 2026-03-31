package com.rent.system;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
public class LoginFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField tfUsername;
	private JTextField tfPassword;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					LoginFrame frame = new LoginFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public LoginFrame() {
		setTitle("租房信息管理系统");
		setFont(new Font("黑体", Font.BOLD, 12));
		setBackground(new Color(255, 255, 255));
		setIconImage(Toolkit.getDefaultToolkit().getImage(LoginFrame.class.getResource("/images/data-icon2.png")));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(600,400);
		setLocationRelativeTo(null);
		contentPane = new JPanel();
		contentPane.setBackground(new Color(240, 248, 255));
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("租房信息管理系统");
		lblNewLabel.setForeground(new Color(51, 51, 51));
		lblNewLabel.setFont(new Font("宋体", Font.BOLD, 20));
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setBounds(180, 30, 240, 69);
		contentPane.add(lblNewLabel);
		
		JLabel lblNewLabel_1 = new JLabel("用户名：");
		lblNewLabel_1.setBackground(new Color(85, 85, 85));
		lblNewLabel_1.setFont(new Font("微软雅黑", Font.BOLD, 14));
		lblNewLabel_1.setBounds(180, 130, 60, 28);
		contentPane.add(lblNewLabel_1);
		
		JLabel lblNewLabel_2 = new JLabel("密码：");
		lblNewLabel_2.setBackground(new Color(85, 85, 85));
		lblNewLabel_2.setFont(new Font("微软雅黑", Font.BOLD, 14));
		lblNewLabel_2.setBounds(180, 180, 60, 28);
		contentPane.add(lblNewLabel_2);
		
		tfUsername = new JTextField();
		tfUsername.setBackground(new Color(250, 250, 250));
		tfUsername.setBounds(250, 130, 180, 28);
		contentPane.add(tfUsername);
		tfUsername.setColumns(10);
		
		JPasswordField tfPassword = new JPasswordField();
		tfPassword.setBackground(new Color(250, 250, 250));
		tfPassword.setBounds(250, 180, 180, 28);
		contentPane.add(tfPassword);
		JCheckBox chkShowPwd = new JCheckBox("显示密码");
		chkShowPwd.setBounds(440, 180, 100, 28);
		chkShowPwd.setBorderPainted(false); 
		chkShowPwd.setContentAreaFilled(false);  
		chkShowPwd.setBackground(new Color(240, 248, 255)); 
		chkShowPwd.setFont(new Font("微软雅黑", Font.PLAIN, 12)); 
		contentPane.add(chkShowPwd);
		chkShowPwd.addActionListener(e -> {
		    if (chkShowPwd.isSelected()) {
		        tfPassword.setEchoChar((char) 0);
		    } else {
		        tfPassword.setEchoChar('●'); 
		    }
		});
		tfPassword.setColumns(10);
		JLabel lblForgetPwd = new JLabel("忘记密码？");
		lblForgetPwd.setForeground(Color.BLUE); 
		lblForgetPwd.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		lblForgetPwd.setBounds(270, 280, 100, 20); 
		lblForgetPwd.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		contentPane.add(lblForgetPwd);

		lblForgetPwd.addMouseListener(new java.awt.event.MouseAdapter() {
		    public void mouseClicked(java.awt.event.MouseEvent e) {
		        JDialog forgetDialog = new JDialog(LoginFrame.this, "重置密码", true);
		        forgetDialog.setSize(350, 250);
		        forgetDialog.setLocationRelativeTo(LoginFrame.this);

		        JPanel panel = new JPanel();
		        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
		        panel.setLayout(new GridLayout(3, 2, 10, 15));
		        panel.setBackground(new Color(240, 248, 255)); 

		        JLabel lblUser = new JLabel("用户名：");
		        JTextField tfUser = new JTextField(15);
		        JLabel lblNewPwd = new JLabel("新密码：");
		        JPasswordField tfNewPwd = new JPasswordField(15);
		        JLabel lblConfirmPwd = new JLabel("确认密码：");
		        JPasswordField tfConfirmPwd = new JPasswordField(15);

		        panel.add(lblUser);
		        panel.add(tfUser);
		        panel.add(lblNewPwd);
		        panel.add(tfNewPwd);
		        panel.add(lblConfirmPwd);
		        panel.add(tfConfirmPwd);
		        JButton btnReset = new JButton("确认重置");
		        btnReset.setFont(new Font("微软雅黑", Font.BOLD, 14));
		        btnReset.setForeground(Color.WHITE);
		        btnReset.setBackground(new Color(215, 240, 245));
		        btnReset.addActionListener(ev -> {
		            String username = tfUser.getText().trim();
		            String newPwd = new String(tfNewPwd.getPassword()).trim();
		            String confirmPwd = new String(tfConfirmPwd.getPassword()).trim();

		            if (username.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
		                JOptionPane.showMessageDialog(forgetDialog, "所有字段不能为空！");
		                return;
		            }
		            if (!newPwd.equals(confirmPwd)) {
		                JOptionPane.showMessageDialog(forgetDialog, "两次输入的密码不一致！");
		                return;
		            }

		            Connection conn = DBUtil.getConnection();
		            String sql = "UPDATE user SET password=? WHERE username=?";
		            try (PreparedStatement ps = conn.prepareStatement(sql)) {
		                ps.setString(1, newPwd);
		                ps.setString(2, username);
		                int rows = ps.executeUpdate();
		                if (rows > 0) {
		                    JOptionPane.showMessageDialog(forgetDialog, "密码重置成功！");
		                    forgetDialog.dispose(); 
		                } else {
		                    JOptionPane.showMessageDialog(forgetDialog, "用户名不存在！");
		                }
		            } catch (Exception ex) {
		                ex.printStackTrace();
		                JOptionPane.showMessageDialog(forgetDialog, "重置失败，请检查网络或联系管理员！");
		            } finally {
		                DBUtil.close(conn, null, null);
		            }
		        });
		        forgetDialog.getContentPane().add(panel, java.awt.BorderLayout.CENTER);
		        forgetDialog.getContentPane().add(btnReset, java.awt.BorderLayout.SOUTH);
		        forgetDialog.setVisible(true);
		    }
		});
		
		JButton btnLogin = new JButton("登录");
		btnLogin.setFont(new Font("微软雅黑", Font.BOLD, 16));
		btnLogin.setForeground(new Color(67,67,67));
		btnLogin.setBackground(new Color(173, 216, 230));
		btnLogin.setBounds(240, 240, 120, 35);
		contentPane.add(btnLogin);
		btnLogin.addActionListener(new java.awt.event.ActionListener() {
		    public void actionPerformed(java.awt.event.ActionEvent e) {
		        String username = tfUsername.getText().trim();
		        String password = new String(tfPassword.getPassword()).trim();
		        if (username.isEmpty() || password.isEmpty()) {
		            javax.swing.JOptionPane.showMessageDialog(null, "用户名或密码不能为空！");
		            return;
		        }
		        java.sql.Connection conn = DBUtil.getConnection();
		        String sql = "SELECT * FROM user WHERE username = ? AND password = ?";

		        try {
		            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
		            ps.setString(1, username);
		            ps.setString(2, password);
		            java.sql.ResultSet rs = ps.executeQuery();

		            if (rs.next()) {
		                String role = rs.getString("role");
		                String name = rs.getString("name");
		                
		                javax.swing.JOptionPane.showMessageDialog(null, "欢迎：" + name);
		                
		                    if ("admin".equals(role)) {
		                        new AdminFrame(name).setVisible(true);
		                    } else if ("landlord".equals(role)) {
		                        new LandlordFrame(name,username).setVisible(true);
		                    } else if ("tenant".equals(role)) {
		                        new TenantFrame(name).setVisible(true);
		                    }
		                    
		                    dispose();
		            } else {
		                javax.swing.JOptionPane.showMessageDialog(null, "用户名或密码错误！");
		            }
		        } catch (Exception ex) {
		            ex.printStackTrace();
		            javax.swing.JOptionPane.showMessageDialog(null, "数据库连接异常！");
		        } finally {

		            DBUtil.close(conn, null, null);
		        }
		    }
		});

	}
}
