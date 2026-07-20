package com.los.servlet;

import com.los.common.dto.LoanApplicationDTO;
import com.los.dao.LoanApplicationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AJAX endpoint consumed by admin/applications.jsp (jQuery $.get / DataTables-style
 * pagination). Returns a small hand-rolled JSON payload — this project intentionally
 * keeps the JSON layer dependency-free; swap in Jackson/Gson if the response shape grows.
 */
@WebServlet("/admin/search")
public class SearchServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(SearchServlet.class.getName());
    private final LoanApplicationDAO loanApplicationDAO = new LoanApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String status = request.getParameter("status");
        String keyword = request.getParameter("keyword");
        int page = parseIntOrDefault(request.getParameter("page"), 1);
        int pageSize = parseIntOrDefault(request.getParameter("pageSize"), 10);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            List<LoanApplicationDTO> results = loanApplicationDAO.search(status, keyword, page, pageSize);
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < results.size(); i++) {
                if (i > 0) json.append(",");
                json.append(toJson(results.get(i)));
            }
            json.append("]");

            try (PrintWriter out = response.getWriter()) {
                out.print(json);
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error during application search", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            try (PrintWriter out = response.getWriter()) {
                out.print("{\"error\":\"Search failed\"}");
            }
        }
    }

    private String toJson(LoanApplicationDTO app) {
        return String.format(
                "{\"applicationId\":%d,\"customerName\":\"%s\",\"productName\":\"%s\"," +
                "\"amount\":%.2f,\"emi\":%.2f,\"status\":\"%s\",\"appliedDate\":\"%s\"}",
                app.getApplicationId(),
                escape(app.getCustomerName()),
                escape(app.getProductName()),
                app.getAmount(),
                app.getEmi(),
                app.getStatus(),
                app.getAppliedDate()
        );
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\"", "'");
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
