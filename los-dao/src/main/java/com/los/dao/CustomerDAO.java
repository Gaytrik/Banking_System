package com.los.dao;

import com.los.common.dto.CustomerDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public CustomerDTO findById(int customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Paginated + searchable customer listing for the admin console. */
    public List<CustomerDTO> search(String keyword, int page, int pageSize) throws SQLException {
        String sql = "SELECT * FROM customers " +
                     "WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? " +
                     "ORDER BY customer_id DESC LIMIT ? OFFSET ?";

        List<CustomerDTO> results = new ArrayList<>();
        String likeKeyword = "%" + (keyword == null ? "" : keyword) + "%";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            ps.setString(3, likeKeyword);
            ps.setInt(4, pageSize);
            ps.setInt(5, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers WHERE name LIKE ? OR email LIKE ? OR phone LIKE ?";
        String likeKeyword = "%" + (keyword == null ? "" : keyword) + "%";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, likeKeyword);
            ps.setString(2, likeKeyword);
            ps.setString(3, likeKeyword);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void update(CustomerDTO customer) throws SQLException {
        String sql = "UPDATE customers SET name=?, address=?, phone=?, email=?, " +
                     "annual_income=?, credit_score=? WHERE customer_id=?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getAddress());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getEmail());
            ps.setDouble(5, customer.getAnnualIncome());
            ps.setInt(6, customer.getCreditScore());
            ps.setInt(7, customer.getCustomerId());
            ps.executeUpdate();
        }
    }

    public void delete(int customerId) throws SQLException {
        String sql = "DELETE FROM customers WHERE customer_id=?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }

    private CustomerDTO mapRow(ResultSet rs) throws SQLException {
        CustomerDTO c = new CustomerDTO();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setName(rs.getString("name"));
        c.setDob(rs.getDate("dob"));
        c.setAddress(rs.getString("address"));
        c.setPhone(rs.getString("phone"));
        c.setEmail(rs.getString("email"));
        c.setKycDocPath(rs.getString("kyc_doc_path"));
        c.setAnnualIncome(rs.getDouble("annual_income"));
        c.setCreditScore(rs.getInt("credit_score"));
        return c;
    }
}
