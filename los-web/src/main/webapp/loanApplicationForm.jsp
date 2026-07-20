<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Apply for Loan - LOS</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">LOS - Customer Portal</a>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-light btn-sm">Back to Dashboard</a>
    </div>
</nav>

<div class="container">
    <div class="card shadow-sm mx-auto" style="max-width: 600px;">
        <div class="card-body p-4">
            <h4 class="mb-4">Loan Application</h4>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <form id="loanForm" action="${pageContext.request.contextPath}/loan/apply" method="post" enctype="multipart/form-data">
                <div class="mb-3">
                    <label class="form-label">Loan Product</label>
                    <select class="form-select" name="productId" id="productId" required>
                        <option value="">-- Select a product --</option>
                        <c:forEach var="p" items="${products}">
                            <option value="${p.productId}" data-rate="${p.interestRate}" data-maxtenure="${p.maxTenureMonths}">
                                ${p.name} (${p.interestRate}% p.a.)
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label">Loan Amount</label>
                    <input type="number" step="0.01" min="1" class="form-control" name="amount" id="amount" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Tenure (months)</label>
                    <input type="number" min="1" class="form-control" name="tenureMonths" id="tenureMonths" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">KYC Document (PDF or image)</label>
                    <input type="file" class="form-control" name="kycDocument" accept=".pdf,image/*">
                </div>

                <div class="alert alert-info" id="emiPreview" style="display:none;"></div>

                <button type="submit" class="btn btn-primary w-100">Submit Application</button>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js"></script>
<script>
    // Client-side EMI preview (approximate) — server always recalculates
    // authoritatively via the EJB InterestCalculatorBean before saving.
    function previewEmi() {
        var rate = parseFloat($('#productId option:selected').data('rate'));
        var amount = parseFloat($('#amount').val());
        var tenure = parseInt($('#tenureMonths').val());

        if (!rate || !amount || !tenure) {
            $('#emiPreview').hide();
            return;
        }

        var monthlyRate = rate / 12 / 100;
        var factor = Math.pow(1 + monthlyRate, tenure);
        var emi = (amount * monthlyRate * factor) / (factor - 1);

        $('#emiPreview').text('Estimated EMI: ' + emi.toFixed(2) + ' per month').show();
    }

    $('#productId, #amount, #tenureMonths').on('input change', previewEmi);

    $('#loanForm').on('submit', function (e) {
        var maxTenure = parseInt($('#productId option:selected').data('maxtenure'));
        var tenure = parseInt($('#tenureMonths').val());
        if (maxTenure && tenure > maxTenure) {
            e.preventDefault();
            alert('Tenure cannot exceed ' + maxTenure + ' months for this product');
        }
    });
</script>
</body>
</html>
