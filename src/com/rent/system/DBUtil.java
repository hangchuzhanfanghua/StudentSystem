package com.rent.system;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
public class DBUtil {
private static final String URL="jdbc:mysql://localhost:3306/rent_system?useSSL=false&serverTimezone=UTC";
private static final String USER="root";
private static final String PASSWORD="123456";
public static Connection getConnection() {
	try {
		Class.forName("com.mysql.cj.jdbc.Driver");
			return	DriverManager.getConnection(URL,USER,PASSWORD);
	}catch(Exception e){
		e.printStackTrace();
		return null;
	}
}
public static void close(Connection conn,PreparedStatement ps, ResultSet rs) {
	try {
		if(rs!=null)rs.close();
		if(ps!=null)ps.close();
		if(conn!=null)conn.close();
	}catch(Exception e) {
		
	}
}
}
