package com.los.ejb;

import com.los.common.dto.LoanApplicationDTO;
import com.los.dao.LoanApplicationDAO;
import com.los.dao.RepaymentScheduleDAO;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import java.sql.SQLException;

/**
 * Business layer for the loan approval workflow.
 *
 * @TransactionAttribute(REQUIRED) means each method runs inside a container
 * managed transaction: if the status update DAO call fails partway through,
 * the container rolls everything back automatically. On Tomcat (no JTA/EJB
 * container) this annotation is simply ignored — wrap calls in your own
 * try/commit/rollback via DBConnectionUtil if you deploy there without an
 * EJB container add-on.
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ApprovalWorkflowBean implements ApprovalWorkflowLocal {

    private final LoanApplicationDAO loanApplicationDAO = new LoanApplicationDAO();
    private final RepaymentScheduleDAO repaymentScheduleDAO = new RepaymentScheduleDAO();

    @Override
    public void moveToUnderReview(int applicationId) throws SQLException {
        LoanApplicationDTO app = requireApplication(applicationId);
        assertTransition(app.getStatus(), LoanApplicationDTO.STATUS_PENDING, LoanApplicationDTO.STATUS_UNDER_REVIEW);
        loanApplicationDAO.updateStatus(applicationId, LoanApplicationDTO.STATUS_UNDER_REVIEW, app.getRemarks());
    }

    @Override
    public void approve(int applicationId, String remarks) throws SQLException {
        LoanApplicationDTO app = requireApplication(applicationId);
        assertTransition(app.getStatus(), LoanApplicationDTO.STATUS_UNDER_REVIEW, LoanApplicationDTO.STATUS_APPROVED);
        loanApplicationDAO.updateStatus(applicationId, LoanApplicationDTO.STATUS_APPROVED, remarks);
        // Generate the full EMI repayment schedule now that the loan is approved
        repaymentScheduleDAO.generateSchedule(applicationId, app.getEmi(), app.getTenureMonths());
    }

    @Override
    public void reject(int applicationId, String remarks) throws SQLException {
        LoanApplicationDTO app = requireApplication(applicationId);
        assertTransition(app.getStatus(), LoanApplicationDTO.STATUS_UNDER_REVIEW, LoanApplicationDTO.STATUS_REJECTED);
        loanApplicationDAO.updateStatus(applicationId, LoanApplicationDTO.STATUS_REJECTED, remarks);
    }

    private LoanApplicationDTO requireApplication(int applicationId) throws SQLException {
        LoanApplicationDTO app = loanApplicationDAO.findById(applicationId);
        if (app == null) {
            throw new IllegalArgumentException("Loan application not found: " + applicationId);
        }
        return app;
    }

    private void assertTransition(String currentStatus, String expectedFrom, String to) {
        if (!expectedFrom.equals(currentStatus)) {
            throw new IllegalStateException(
                    "Cannot move application from " + currentStatus + " to " + to +
                    " (expected current status: " + expectedFrom + ")");
        }
    }
}
