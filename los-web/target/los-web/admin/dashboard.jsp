<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - LOS</title>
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
    <h4 class="mb-4">Admin Dashboard</h4>
    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h5>Loan Applications</h5>
                    <p class="text-muted">Review, approve, or reject pending applications.</p>
                    <a href="${pageContext.request.contextPath}/admin/applications.jsp" class="btn btn-primary btn-sm">Manage Applications</a>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h5>Loan Products</h5>
                    <p class="text-muted">Create, edit, or remove loan products.</p>
                    <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-primary btn-sm">Manage Products</a>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm h-100">
                <div class="card-body">
                    <h5>Customers</h5>
                    <p class="text-muted">Search and manage customer records.</p>
                    <a href="${pageContext.request.contextPath}/admin/customers" class="btn btn-primary btn-sm">Manage Customers</a>
                </div>
            </div>
        </div>
    </div>
</div>

</body>
</html>
