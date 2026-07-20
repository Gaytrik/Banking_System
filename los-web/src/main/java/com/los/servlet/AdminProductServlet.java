package com.los.servlet;

import com.los.common.dto.LoanProductDTO;
import com.los.dao.LoanProductDAO;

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
 * CRUD endpoint for loan products. action=create|update|delete via POST,
 * plain GET lists all products for the admin product management page.
 */
@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminProductServlet.class.getName());
    private final LoanProductDAO loanProductDAO = new LoanProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<LoanProductDTO> products = loanProductDAO.findAll();
            request.setAttribute("products", products);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading products", e);
            request.setAttribute("error", "Could not load loan products");
        }
        request.getRequestDispatcher("/admin/products.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "create": {
                    LoanProductDTO product = readProductFromRequest(request);
                    loanProductDAO.create(product);
                    break;
                }
                case "update": {
                    LoanProductDTO product = readProductFromRequest(request);
                    product.setProductId(Integer.parseInt(request.getParameter("productId")));
                    loanProductDAO.update(product);
                    break;
                }
                case "delete": {
                    int productId = Integer.parseInt(request.getParameter("productId"));
                    loanProductDAO.delete(productId);
                    break;
                }
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
                    return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/products");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error during product CRUD", e);
            request.setAttribute("error", "A system error occurred. Please try again later.");
            doGet(request, response);
        }
    }

    private LoanProductDTO readProductFromRequest(HttpServletRequest request) {
        LoanProductDTO product = new LoanProductDTO();
        product.setName(request.getParameter("name"));
        product.setInterestRate(Double.parseDouble(request.getParameter("interestRate")));
        product.setMaxAmount(Double.parseDouble(request.getParameter("maxAmount")));
        product.setMaxTenureMonths(Integer.parseInt(request.getParameter("maxTenureMonths")));
        product.setDescription(request.getParameter("description"));
        return product;
    }
}
