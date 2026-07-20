<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Customers - LOS Admin</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard.jsp">LOS - Admin Console</a>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
    </div>
</nav>

<div class="container">
    <h4 class="mb-3">Customers</h4>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form class="row mb-3 g-2" action="${pageContext.request.contextPath}/admin/customers" method="get">
        <div class="col-md-6">
            <input type="text" name="keyword" class="form-control" placeholder="Search by name, email, or phone" value="${keyword}">
        </div>
        <div class="col-md-2">
            <button type="submit" class="btn btn-primary w-100">Search</button>
        </div>
    </form>

    <div class="table-responsive">
        <table class="table table-striped table-bordered bg-white">
            <thead class="table-dark">
                <tr>
                    <th>ID</th><th>Name</th><th>Email</th><th>Phone</th>
                    <th>Annual Income</th><th>Credit Score</th><th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="cust" items="${customers}">
                    <tr>
                        <td>${cust.customerId}</td>
                        <td>${cust.name}</td>
                        <td>${cust.email}</td>
                        <td>${cust.phone}</td>
                        <td>${cust.annualIncome}</td>
                        <td>${cust.creditScore}</td>
                        <td>
                            <button class="btn btn-sm btn-outline-primary"
                                onclick='openEdit(${cust.customerId}, "${cust.name}", "${cust.address}", "${cust.phone}", "${cust.email}", ${cust.annualIncome}, ${cust.creditScore})'>
                                Edit
                            </button>
                            <form action="${pageContext.request.contextPath}/admin/customers" method="post" style="display:inline;"
                                  onsubmit="return confirm('Delete this customer? This also removes their login and loan history.');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="customerId" value="${cust.customerId}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty customers}">
                    <tr><td colspan="7" class="text-center text-muted">No customers found.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <nav>
        <ul class="pagination">
            <c:forEach begin="1" end="${totalPages}" var="p">
                <li class="page-item ${p == currentPage ? 'active' : ''}">
                    <a class="page-link" href="${pageContext.request.contextPath}/admin/customers?keyword=${keyword}&page=${p}">${p}</a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</div>

<!-- Edit Modal -->
<div class="modal fade" id="customerModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form action="${pageContext.request.contextPath}/admin/customers" method="post">
                <div class="modal-header">
                    <h5 class="modal-title">Edit Customer</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="customerId" id="customerId">
                    <div class="mb-3">
                        <label class="form-label">Name</label>
                        <input type="text" class="form-control" name="name" id="name" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Address</label>
                        <input type="text" class="form-control" name="address" id="address">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Phone</label>
                        <input type="text" class="form-control" name="phone" id="phone">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <input type="email" class="form-control" name="email" id="email">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Annual Income</label>
                        <input type="number" step="0.01" class="form-control" name="annualIncome" id="annualIncome" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Credit Score</label>
                        <input type="number" class="form-control" name="creditScore" id="creditScore" required>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="submit" class="btn btn-primary">Save</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function openEdit(id, name, address, phone, email, income, score) {
        document.getElementById('customerId').value = id;
        document.getElementById('name').value = name;
        document.getElementById('address').value = address;
        document.getElementById('phone').value = phone;
        document.getElementById('email').value = email;
        document.getElementById('annualIncome').value = income;
        document.getElementById('creditScore').value = score;
        new bootstrap.Modal(document.getElementById('customerModal')).show();
    }
</script>
</body>
</html>
