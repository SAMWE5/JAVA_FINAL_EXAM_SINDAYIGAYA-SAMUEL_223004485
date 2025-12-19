package com.hams.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/hospitality_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Change this if your MySQL has a password

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Database connection successful!");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ JDBC Driver not found. Add mysql-connector-j.jar to classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ SQL error: " + e.getMessage());
            e.printStackTrace();
        }
        return con;
    }

    public static void main(String[] args) {
        getConnection();
    }
}
