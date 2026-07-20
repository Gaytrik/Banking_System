package com.los.servlet;

import com.los.common.dto.LoanApplicationDTO;
import com.los.common.dto.UserDTO;
import com.los.dao.LoanApplicationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());
    private final LoanApplicationDAO loanApplicationDAO = new LoanApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        UserDTO user = (session != null) ? (UserDTO) session.getAttribute("loggedInUser") : null;

        if (user == null || user.getCustomerId() == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            List<LoanApplicationDTO> applications = loanApplicationDAO.findByCustomer(user.getCustomerId());
            request.setAttribute("applications", applications);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading dashboard data", e);
            request.setAttribute("error", "Could not load your loan applications right now");
        }

        request.getRequestDispatcher("/customerDashboard.jsp").forward(request, response);
    }
}
