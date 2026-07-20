package com.los.servlet;

import com.los.common.dto.LoanApplicationDTO;
import com.los.common.dto.UserDTO;
import com.los.dao.LoanApplicationDAO;
import com.los.dao.RepaymentScheduleDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Shows the EMI repayment schedule for a single loan application.
 * Only the owning customer (or an admin) can view it.
 */
@WebServlet("/loan/schedule")
public class RepaymentScheduleServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(RepaymentScheduleServlet.class.getName());

    private final LoanApplicationDAO loanApplicationDAO = new LoanApplicationDAO();
    private final RepaymentScheduleDAO repaymentScheduleDAO = new RepaymentScheduleDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        UserDTO user = (session != null) ? (UserDTO) session.getAttribute("loggedInUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            int applicationId = Integer.parseInt(request.getParameter("applicationId"));
            LoanApplicationDTO app = loanApplicationDAO.findById(applicationId);

            boolean isOwner = user.getCustomerId() != null && user.getCustomerId().equals(app == null ? null : app.getCustomerId());
            boolean isAdmin = UserDTO.ROLE_ADMIN.equals(user.getRole());

            if (app == null || (!isOwner && !isAdmin)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            request.setAttribute("application", app);
            request.setAttribute("schedule", repaymentScheduleDAO.findByApplication(applicationId));

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid application id");
            return;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading repayment schedule", e);
            request.setAttribute("error", "Could not load repayment schedule right now");
        }

        request.getRequestDispatcher("/repaymentSchedule.jsp").forward(request, response);
    }
}
