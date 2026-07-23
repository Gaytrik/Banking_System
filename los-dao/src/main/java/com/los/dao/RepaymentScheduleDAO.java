package com.los.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class RepaymentScheduleDAO {

    public static class ScheduleRow {
        public int installmentNo;
        public double emiAmount;
        public Date dueDate;
        public String paidStatus;

        // JavaBean getters -- required for JSP EL (${row.installmentNo} etc.)
        // to resolve these values. Plain public fields are not enough because
        // jakarta.el.BeanELResolver only looks for getter methods.
        public int getInstallmentNo() {
            return installmentNo;
        }

        public double getEmiAmount() {
            return emiAmount;
        }

        public Date getDueDate() {
            return dueDate;
        }

        public String getPaidStatus() {
            return paidStatus;
        }
    }

    /**
     * Generates a full month-by-month repayment schedule for a newly approved
     * loan and persists it in one batch insert. Called by ApprovalWorkflowBean
     * right after a loan transitions to APPROVED.
     */
    public void generateSchedule(int applicationId, double emi, int tenureMonths) throws SQLException {
        String sql = "INSERT INTO repayment_schedule (application_id, installment_no, emi_amount, due_date, paid_status) " +
                     "VALUES (?, ?, ?, ?, 'DUE')";

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, 1); // first installment due one month after approval

            for (int i = 1; i <= tenureMonths; i++) {
                ps.setInt(1, applicationId);
                ps.setInt(2, i);
                ps.setDouble(3, emi);
                ps.setDate(4, new java.sql.Date(cal.getTimeInMillis()));
                ps.addBatch();
                cal.add(Calendar.MONTH, 1);
            }
            ps.executeBatch();
        }
    }

    public List<ScheduleRow> findByApplication(int applicationId) throws SQLException {
        String sql = "SELECT installment_no, emi_amount, due_date, paid_status " +
                     "FROM repayment_schedule WHERE application_id = ? ORDER BY installment_no";
        List<ScheduleRow> list = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScheduleRow row = new ScheduleRow();
                    row.installmentNo = rs.getInt("installment_no");
                    row.emiAmount = rs.getDouble("emi_amount");
                    row.dueDate = rs.getDate("due_date");
                    row.paidStatus = rs.getString("paid_status");
                    list.add(row);
                }
            }
        }
        return list;
    }

    /**
     * Paginated version, same convention as LoanApplicationDAO.search():
     * page is 1-based, pageSize is rows per page.
     */
    public List<ScheduleRow> findByApplication(int applicationId, int page, int pageSize) throws SQLException {
        String sql = "SELECT installment_no, emi_amount, due_date, paid_status " +
                     "FROM repayment_schedule WHERE application_id = ? " +
                     "ORDER BY installment_no LIMIT ? OFFSET ?";
        List<ScheduleRow> list = new ArrayList<>();

        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ScheduleRow row = new ScheduleRow();
                    row.installmentNo = rs.getInt("installment_no");
                    row.emiAmount = rs.getDouble("emi_amount");
                    row.dueDate = rs.getDate("due_date");
                    row.paidStatus = rs.getString("paid_status");
                    list.add(row);
                }
            }
        }
        return list;
    }

    /** Total installment count for an application, used to compute total pages. */
    public int countByApplication(int applicationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM repayment_schedule WHERE application_id = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void markInstallmentPaid(int applicationId, int installmentNo) throws SQLException {
        String sql = "UPDATE repayment_schedule SET paid_status = 'PAID' " +
                     "WHERE application_id = ? AND installment_no = ?";
        try (Connection conn = DBConnectionUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            ps.setInt(2, installmentNo);
            ps.executeUpdate();
        }
    }
}