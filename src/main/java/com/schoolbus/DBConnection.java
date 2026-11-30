package com.schoolbus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Change these values according to your MySQL installation.
    private static final String URL = "jdbc:mysql://localhost:3306/school_bus_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Gaba@54321";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
