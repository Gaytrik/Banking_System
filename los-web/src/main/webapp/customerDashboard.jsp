<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Dashboard - LOS</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">LOS - Customer Portal</a>
        <div>
            <a href="${pageContext.request.contextPath}/loan/apply" class="btn btn-light btn-sm me-2">Apply for Loan</a>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
        </div>
    </div>
</nav>

<div class="container">

    <% if ("true".equals(request.getParameter("applied"))) { %>
        <div class="alert alert-success">Your loan application was submitted successfully!</div>
    <% } %>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <h4 class="mb-3">My Loan Applications</h4>

    <div class="table-responsive">
        <table class="table table-striped table-bordered bg-white">
            <thead class="table-dark">
                <tr>
                    <th>App ID</th>
                    <th>Product</th>
                    <th>Amount</th>
                    <th>Tenure (months)</th>
                    <th>Interest Rate</th>
                    <th>EMI</th>
                    <th>Status</th>
                    <th>Applied On</th>
                    <th>Schedule</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="app" items="${applications}">
                    <tr>
                        <td>${app.applicationId}</td>
                        <td>${app.productName}</td>
                        <td><fmt:formatNumber value="${app.amount}" type="currency"/></td>
                        <td>${app.tenureMonths}</td>
                        <td>${app.interestRate}%</td>
                        <td>${app.emi}</td>
                        <td>
                            <c:choose>
                                <c:when test="${app.status == 'APPROVED'}">
                                    <span class="badge bg-success">${app.status}</span>
                                </c:when>
                                <c:when test="${app.status == 'REJECTED'}">
                                    <span class="badge bg-danger">${app.status}</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-warning text-dark">${app.status}</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${app.appliedDate}</td>
                        <td>
                            <c:if test="${app.status == 'APPROVED'}">
                                <a href="${pageContext.request.contextPath}/loan/schedule?applicationId=${app.applicationId}"
                                   class="btn btn-sm btn-outline-primary">View Schedule</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty applications}">
                    <tr><td colspan="9" class="text-center text-muted">No loan applications yet.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

</body>
</html>
