package com.los.servlet;

import com.los.ejb.ApprovalWorkflowBean;
import com.los.ejb.ApprovalWorkflowLocal;

import javax.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Admin-only endpoint driving the approval workflow. Delegates every
 * state transition to the ApprovalWorkflowBean (EJB layer) so the rules
 * around valid transitions live in exactly one place.
 */
@WebServlet("/admin/application")
public class AdminApplicationServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminApplicationServlet.class.getName());

    @EJB
    private ApprovalWorkflowLocal approvalWorkflow;

    @Override
    public void init() {
        if (approvalWorkflow == null) {
            approvalWorkflow = new ApprovalWorkflowBean(); // Tomcat fallback (no EJB container)
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int applicationId = Integer.parseInt(request.getParameter("applicationId"));
        String action = request.getParameter("action"); // REVIEW | APPROVE | REJECT
        String remarks = request.getParameter("remarks");

        try {
            switch (action) {
                case "REVIEW":
                    approvalWorkflow.moveToUnderReview(applicationId);
                    break;
                case "APPROVE":
                    approvalWorkflow.approve(applicationId, remarks);
                    break;
                case "REJECT":
                    approvalWorkflow.reject(applicationId, remarks);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action: " + action);
                    return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/applications.jsp?updated=true");

        } catch (IllegalStateException e) {
            LOGGER.warning("Invalid workflow transition attempted: " + e.getMessage());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/admin/applications.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during approval workflow action", e);
            request.setAttribute("error", "A system error occurred. Please try again later.");
            request.getRequestDispatcher("/admin/applications.jsp").forward(request, response);
        }
    }
}
