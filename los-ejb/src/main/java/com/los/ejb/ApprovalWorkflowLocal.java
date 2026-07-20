package com.los.ejb;

import java.sql.SQLException;

@javax.ejb.Local
public interface ApprovalWorkflowLocal {

    /**
     * Valid state transitions:
     *   PENDING -> UNDER_REVIEW -> APPROVED
     *   PENDING -> UNDER_REVIEW -> REJECTED
     * Any other transition is rejected with an IllegalStateException.
     */
    void moveToUnderReview(int applicationId) throws SQLException;

    void approve(int applicationId, String remarks) throws SQLException;

    void reject(int applicationId, String remarks) throws SQLException;
}
