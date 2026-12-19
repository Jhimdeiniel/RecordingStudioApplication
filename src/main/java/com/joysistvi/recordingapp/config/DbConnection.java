package com.joysistvi.recordingapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Database connection logic
public class DbConnection {

    private final static String URL = "jdbc:mysql://localhost:3306/studio_db";
    private final static String USERNAME = "root";
    private final static String PASSWORD = "";

    // return the connection object
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}