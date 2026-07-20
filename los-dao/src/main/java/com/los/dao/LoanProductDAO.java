package com.los.dao;

import com.los.common.dto.LoanProductDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanProductDAO {

    public List<LoanProductDTO> findAll() throws SQLException {
        String sql = "SELECT * FROM loan_products ORDER BY product_id";
        List<LoanProductDTO> list = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public LoanProductDTO findById(int productId) throws SQLException {
        String sql = "SELECT * FROM loan_products WHERE product_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public int create(LoanProductDTO product) throws SQLException {
        String sql = "INSERT INTO loan_products (name, interest_rate, max_amount, max_tenure_months, description) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getInterestRate());
            ps.setDouble(3, product.getMaxAmount());
            ps.setInt(4, product.getMaxTenureMonths());
            ps.setString(5, product.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(LoanProductDTO product) throws SQLException {
        String sql = "UPDATE loan_products SET name=?, interest_rate=?, max_amount=?, " +
                     "max_tenure_months=?, description=? WHERE product_id=?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getInterestRate());
            ps.setDouble(3, product.getMaxAmount());
            ps.setInt(4, product.getMaxTenureMonths());
            ps.setString(5, product.getDescription());
            ps.setInt(6, product.getProductId());
            ps.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM loan_products WHERE product_id=?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.executeUpdate();
        }
    }

    private LoanProductDTO mapRow(ResultSet rs) throws SQLException {
        return new LoanProductDTO(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getDouble("interest_rate"),
                rs.getDouble("max_amount"),
                rs.getInt("max_tenure_months"),
                rs.getString("description")
        );
    }
}
