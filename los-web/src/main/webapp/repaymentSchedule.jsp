<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Repayment Schedule - LOS</title>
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
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <c:if test="${not empty application}">
        <h4 class="mb-1">Repayment Schedule - Application #${application.applicationId}</h4>
        <p class="text-muted">${application.productName} &middot; Amount: ${application.amount} &middot; EMI: ${application.emi}/month</p>

        <div class="table-responsive">
            <table class="table table-striped table-bordered bg-white">
                <thead class="table-dark">
                    <tr>
                        <th>Installment #</th>
                        <th>EMI Amount</th>
                        <th>Due Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="row" items="${schedule}">
                        <tr>
                            <td>${row.installmentNo}</td>
                            <td>${row.emiAmount}</td>
                            <td>${row.dueDate}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${row.paidStatus == 'PAID'}">
                                        <span class="badge bg-success">PAID</span>
                                    </c:when>
                                    <c:when test="${row.paidStatus == 'OVERDUE'}">
                                        <span class="badge bg-danger">OVERDUE</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-warning text-dark">DUE</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty schedule}">
                        <tr><td colspan="4" class="text-center text-muted">
                            No schedule generated yet &mdash; this loan is not approved.
                        </td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>

        <c:if test="${not empty schedule && totalPages > 1}">
            <nav aria-label="Repayment schedule pages">
                <ul class="pagination justify-content-center">
                    <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                        <a class="page-link"
                           href="${pageContext.request.contextPath}/loan/schedule?applicationId=${application.applicationId}&page=${currentPage - 1}">Previous</a>
                    </li>
                    <c:forEach begin="1" end="${totalPages}" var="p">
                        <li class="page-item ${p == currentPage ? 'active' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/loan/schedule?applicationId=${application.applicationId}&page=${p}">${p}</a>
                        </li>
                    </c:forEach>
                    <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                        <a class="page-link"
                           href="${pageContext.request.contextPath}/loan/schedule?applicationId=${application.applicationId}&page=${currentPage + 1}">Next</a>
                    </li>
                </ul>
            </nav>
        </c:if>
    </c:if>
</div>

</body>
</html>