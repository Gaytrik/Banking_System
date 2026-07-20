package com.los.servlet;

import com.los.common.dto.CustomerDTO;
import com.los.dao.CustomerDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Admin CRUD endpoint for customer records, with keyword search + pagination
 * backed by CustomerDAO.search()/countSearch().
 */
@WebServlet("/admin/customers")
public class AdminCustomerServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminCustomerServlet.class.getName());
    private static final int PAGE_SIZE = 10;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        int page = parseIntOrDefault(request.getParameter("page"), 1);

        try {
            List<CustomerDTO> customers = customerDAO.search(keyword, page, PAGE_SIZE);
            int totalCount = customerDAO.countSearch(keyword);
            int totalPages = (int) Math.ceil(totalCount / (double) PAGE_SIZE);

            request.setAttribute("customers", customers);
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", Math.max(totalPages, 1));

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading customers", e);
            request.setAttribute("error", "Could not load customer records");
        }

        request.getRequestDispatcher("/admin/customers.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "update": {
                    CustomerDTO customer = new CustomerDTO();
                    customer.setCustomerId(Integer.parseInt(request.getParameter("customerId")));
                    customer.setName(request.getParameter("name"));
                    customer.setAddress(request.getParameter("address"));
                    customer.setPhone(request.getParameter("phone"));
                    customer.setEmail(request.getParameter("email"));
                    customer.setAnnualIncome(Double.parseDouble(request.getParameter("annualIncome")));
                    customer.setCreditScore(Integer.parseInt(request.getParameter("creditScore")));
                    customerDAO.update(customer);
                    break;
                }
                case "delete": {
                    int customerId = Integer.parseInt(request.getParameter("customerId"));
                    customerDAO.delete(customerId);
                    break;
                }
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
                    return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/customers");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during customer CRUD", e);
            request.setAttribute("error", "A system error occurred. Please try again later.");
            doGet(request, response);
        }
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
