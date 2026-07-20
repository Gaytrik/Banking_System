package com.los.servlet;

import com.los.common.util.PasswordUtil;
import com.los.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(RegisterServlet.class.getName());
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));

        // --- server-side validation (never trust client-side jQuery validation alone) ---
        String validationError = validate(username, password, name, email, phone);
        if (validationError != null) {
            request.setAttribute("error", validationError);
            forwardBack(request, response);
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                request.setAttribute("error", "Username already taken");
                forwardBack(request, response);
                return;
            }

            String hash = PasswordUtil.hash(password);
            int customerId = userDAO.registerCustomer(username, hash, name, email, phone);

            LOGGER.info("New customer registered: " + username + " (customerId=" + customerId + ")");
            response.sendRedirect(request.getContextPath() + "/login.jsp?registered=true");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during registration", e);
            request.setAttribute("error", "A system error occurred. Please try again later.");
            forwardBack(request, response);
        }
    }

    private String validate(String username, String password, String name, String email, String phone) {
        if (isEmpty(username) || isEmpty(password) || isEmpty(name) || isEmpty(email) || isEmpty(phone)) {
            return "All fields are required";
        }
        if (password.length() < 8) {
            return "Password must be at least 8 characters";
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
            return "Invalid email format";
        }
        if (!phone.matches("^\\d{10}$")) {
            return "Phone number must be 10 digits";
        }
        return null;
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }

    private void forwardBack(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}
