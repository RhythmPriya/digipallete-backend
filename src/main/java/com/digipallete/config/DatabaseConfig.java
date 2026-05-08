package com.digipallete.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
	private static final String URL =
	        "jdbc:mysql://localhost:3306/digipallete_db"
	      + "?useSSL=false"
	      + "&serverTimezone=UTC"
	      + "&allowPublicKeyRetrieval=true";

    private static final String USERNAME = "root";
    private static final String PASSWORD = "root"; // Change this to your MySQL password
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
    
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
             if (conn != null) {
                System.out.println("✅ Database connected successfully!");
             }
        } catch (SQLException e) {
             e.printStackTrace();
    }
 }
}
