package com.los.servlet;

import com.los.common.dto.CustomerDTO;
import com.los.common.dto.LoanApplicationDTO;
import com.los.common.dto.LoanProductDTO;
import com.los.common.dto.UserDTO;
import com.los.dao.CustomerDAO;
import com.los.dao.LoanApplicationDAO;
import com.los.dao.LoanProductDAO;
import com.los.ejb.InterestCalculatorBean;
import com.los.ejb.InterestCalculatorLocal;
import com.los.ejb.LoanEligibilityBean;
import com.los.ejb.LoanEligibilityLocal;

import javax.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles the loan application form: validation, KYC document upload,
 * eligibility check + EMI calculation (delegated to EJB layer), and
 * persistence of the resulting application.
 *
 * Deployment note on @EJB injection: this works out of the box on JBoss and
 * WebLogic (real EJB containers). Tomcat does NOT process @EJB — if you
 * deploy this WAR standalone on Tomcat, replace the two @EJB fields with
 * `new LoanEligibilityBean()` / `new InterestCalculatorBean()` (they are
 * plain POJOs underneath, so this is a one-line change).
 */
@WebServlet("/loan/apply")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 1024 * 1024 * 10,       // 10 MB
        maxRequestSize = 1024 * 1024 * 15     // 15 MB
)
public class LoanApplicationServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LoanApplicationServlet.class.getName());
    private static final String UPLOAD_DIR = "kyc-uploads"; // relative to server temp/webapp data dir

    @EJB
    private LoanEligibilityLocal eligibilityBean;

    @EJB
    private InterestCalculatorLocal interestCalculatorBean;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final LoanProductDAO loanProductDAO = new LoanProductDAO();
    private final LoanApplicationDAO loanApplicationDAO = new LoanApplicationDAO();

    @Override
    public void init() {
        // Fallback for Tomcat / any container that doesn't support @EJB injection
        if (eligibilityBean == null) {
            eligibilityBean = new LoanEligibilityBean();
        }
        if (interestCalculatorBean == null) {
            interestCalculatorBean = new InterestCalculatorBean();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<LoanProductDTO> products = loanProductDAO.findAll();
            request.setAttribute("products", products);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading loan products", e);
        }
        request.getRequestDispatcher("/loanApplicationForm.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        UserDTO user = (session != null) ? (UserDTO) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getCustomerId() == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            double amount = Double.parseDouble(request.getParameter("amount"));
            int tenure = Integer.parseInt(request.getParameter("tenureMonths"));

            CustomerDTO customer = customerDAO.findById(user.getCustomerId());
            LoanProductDTO product = loanProductDAO.findById(productId);

            if (customer == null || product == null) {
                request.setAttribute("error", "Invalid customer or product");
                doGet(request, response);
                return;
            }

            if (tenure > product.getMaxTenureMonths()) {
                request.setAttribute("error", "Tenure exceeds product maximum of " + product.getMaxTenureMonths() + " months");
                doGet(request, response);
                return;
            }

            // --- Business logic delegated to EJB layer ---
            LoanEligibilityLocal.EligibilityResult eligibility =
                    eligibilityBean.checkEligibility(customer, product, amount);

            if (!eligibility.eligible) {
                request.setAttribute("error", "Not eligible: " + eligibility.reason);
                doGet(request, response);
                return;
            }

            double emi = interestCalculatorBean.calculateEMI(amount, product.getInterestRate(), tenure);

            // --- KYC document upload ---
            String savedFilePath = handleFileUpload(request, user.getCustomerId());

            LoanApplicationDTO app = new LoanApplicationDTO();
            app.setCustomerId(customer.getCustomerId());
            app.setProductId(product.getProductId());
            app.setAmount(amount);
            app.setTenureMonths(tenure);
            app.setInterestRate(product.getInterestRate());
            app.setEmi(emi);
            app.setStatus(LoanApplicationDTO.STATUS_PENDING);

            int applicationId = loanApplicationDAO.create(app);

            if (savedFilePath != null) {
                customer.setKycDocPath(savedFilePath);
                customerDAO.update(customer);
            }

            LOGGER.info("Loan application #" + applicationId + " created for customer " + customer.getCustomerId());
            response.sendRedirect(request.getContextPath() + "/dashboard?applied=true");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Please enter valid numeric values");
            doGet(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database error creating loan application", e);
            request.setAttribute("error", "A system error occurred. Please try again later.");
            doGet(request, response);
        }
    }

    private String handleFileUpload(HttpServletRequest request, int customerId) throws IOException, ServletException {
        Part filePart = request.getPart("kycDocument");
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        String contentType = filePart.getContentType();
        if (!"application/pdf".equals(contentType) && !contentType.startsWith("image/")) {
            throw new IOException("Only PDF or image files are allowed for KYC documents");
        }

        String uploadBasePath = System.getProperty("java.io.tmpdir") + File.separator + UPLOAD_DIR;
        Path uploadDir = Paths.get(uploadBasePath);
        Files.createDirectories(uploadDir);

        String originalName = filePart.getSubmittedFileName();
        String extension = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.')) : "";
        String storedFileName = "customer_" + customerId + "_" + UUID.randomUUID() + extension;
        Path targetPath = uploadDir.resolve(storedFileName);

        try (InputStream input = filePart.getInputStream()) {
            Files.copy(input, targetPath);
        }

        return targetPath.toString();
    }
}
