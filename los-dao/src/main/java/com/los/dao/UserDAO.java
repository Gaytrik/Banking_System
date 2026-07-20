package com.los.dao;

import com.los.common.dto.UserDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public UserDTO findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role, customer_id " +
                     "FROM users WHERE username = ?";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserDTO user = new UserDTO();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setRole(rs.getString("role"));
                    int custId = rs.getInt("customer_id");
                    user.setCustomerId(rs.wasNull() ? null : custId);
                    return user;
                }
                return null;
            }
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Registers a new customer user. Inserts into users + customers in one
     * transaction so we never end up with an orphaned row in either table.
     */
    public int registerCustomer(String username, String passwordHash, String name,
                                 String email, String phone) throws SQLException {

        String insertCustomerSql =
                "INSERT INTO customers (name, email, phone) VALUES (?, ?, ?)";
        String insertUserSql =
                "INSERT INTO users (username, password_hash, role, customer_id) VALUES (?, ?, 'CUSTOMER', ?)";

        Connection conn = null;
        try {
            conn = DBConnectionUtil.getConnection();
            conn.setAutoCommit(false);

            int customerId;
            try (PreparedStatement ps1 = conn.prepareStatement(insertCustomerSql,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, name);
                ps1.setString(2, email);
                ps1.setString(3, phone);
                ps1.executeUpdate();
                try (ResultSet keys = ps1.getGeneratedKeys()) {
                    keys.next();
                    customerId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(insertUserSql)) {
                ps2.setString(1, username);
                ps2.setString(2, passwordHash);
                ps2.setInt(3, customerId);
                ps2.executeUpdate();
            }

            conn.commit();
            return customerId;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                DBConnectionUtil.closeQuietly(conn);
            }
        }
    }
}
