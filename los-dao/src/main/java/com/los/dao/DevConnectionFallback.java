package com.los.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DEV/TEST ONLY. Real deployments must use the pooled JNDI DataSource
 * configured on Tomcat / JBoss / WebLogic (see DBConnectionUtil).
 * Update the URL/credentials below to match your local MySQL instance.
 */
class DevConnectionFallback {

    private static final String URL =
            "jdbc:mysql://localhost:3306/los_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "los_user";
    private static final String PASSWORD = "los_password";

    static Connection getRawConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found on classpath", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
