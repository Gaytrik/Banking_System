package com.los.dao;

import com.los.common.dto.LoanApplicationDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanApplicationDAO {

    public int create(LoanApplicationDTO app) throws SQLException {
        String sql = "INSERT INTO loan_applications " +
                "(customer_id, product_id, amount, tenure_months, interest_rate, emi, status, applied_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, app.getCustomerId());
            ps.setInt(2, app.getProductId());
            ps.setDouble(3, app.getAmount());
            ps.setInt(4, app.getTenureMonths());
            ps.setDouble(5, app.getInterestRate());
            ps.setDouble(6, app.getEmi());
            ps.setString(7, app.getStatus());
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /** Applications for a single customer's dashboard. */
    public List<LoanApplicationDTO> findByCustomer(int customerId) throws SQLException {
        String sql = "SELECT la.*, lp.name AS product_name " +
                     "FROM loan_applications la " +
                     "JOIN loan_products lp ON la.product_id = lp.product_id " +
                     "WHERE la.customer_id = ? ORDER BY la.applied_date DESC";
        List<LoanApplicationDTO> list = new ArrayList<>();
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Paginated + status-filtered listing for the admin approval queue. */
    public List<LoanApplicationDTO> search(String statusFilter, String keyword,
                                            int page, int pageSize) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT la.*, lp.name AS product_name, c.name AS customer_name " +
                "FROM loan_applications la " +
                "JOIN loan_products lp ON la.product_id = lp.product_id " +
                "JOIN customers c ON la.customer_id = c.customer_id " +
                "WHERE (c.name LIKE ? OR c.email LIKE ?) ");

        boolean filterStatus = statusFilter != null && !statusFilter.isEmpty() && !"ALL".equalsIgnoreCase(statusFilter);
        if (filterStatus) {
            sql.append("AND la.status = ? ");
        }
        sql.append("ORDER BY la.applied_date DESC LIMIT ? OFFSET ?");

        List<LoanApplicationDTO> list = new ArrayList<>();
        String likeKeyword = "%" + (keyword == null ? "" : keyword) + "%";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, likeKeyword);
            ps.setString(idx++, likeKeyword);
            if (filterStatus) {
                ps.setString(idx++, statusFilter);
            }
            ps.setInt(idx++, pageSize);
            ps.setInt(idx, (page - 1) * pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public LoanApplicationDTO findById(int applicationId) throws SQLException {
        String sql = "SELECT la.*, lp.name AS product_name, c.name AS customer_name " +
                     "FROM loan_applications la " +
                     "JOIN loan_products lp ON la.product_id = lp.product_id " +
                     "JOIN customers c ON la.customer_id = c.customer_id " +
                     "WHERE la.application_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Used by the EJB approval workflow bean — updates status + remarks atomically. */
    public void updateStatus(int applicationId, String newStatus, String remarks) throws SQLException {
        String sql = "UPDATE loan_applications SET status = ?, remarks = ? WHERE application_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, remarks);
            ps.setInt(3, applicationId);
            ps.executeUpdate();
        }
    }

    private LoanApplicationDTO mapRow(ResultSet rs) throws SQLException {
        LoanApplicationDTO app = new LoanApplicationDTO();
        app.setApplicationId(rs.getInt("application_id"));
        app.setCustomerId(rs.getInt("customer_id"));
        app.setCustomerName(safeGet(rs, "customer_name"));
        app.setProductId(rs.getInt("product_id"));
        app.setProductName(rs.getString("product_name"));
        app.setAmount(rs.getDouble("amount"));
        app.setTenureMonths(rs.getInt("tenure_months"));
        app.setInterestRate(rs.getDouble("interest_rate"));
        app.setEmi(rs.getDouble("emi"));
        app.setStatus(rs.getString("status"));
        app.setAppliedDate(rs.getTimestamp("applied_date"));
        app.setRemarks(rs.getString("remarks"));
        return app;
    }

    private String safeGet(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException e) {
            return null;
        }
    }
}
