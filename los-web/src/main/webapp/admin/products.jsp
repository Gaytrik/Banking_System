<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Loan Products - LOS Admin</title>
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
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4>Loan Products</h4>
        <button class="btn btn-primary btn-sm" data-bs-toggle="modal" data-bs-target="#productModal" onclick="openCreate()">+ New Product</button>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="table-responsive">
        <table class="table table-striped table-bordered bg-white">
            <thead class="table-dark">
                <tr>
                    <th>ID</th><th>Name</th><th>Interest Rate</th><th>Max Amount</th><th>Max Tenure</th><th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${products}">
                    <tr>
                        <td>${p.productId}</td>
                        <td>${p.name}</td>
                        <td>${p.interestRate}%</td>
                        <td>${p.maxAmount}</td>
                        <td>${p.maxTenureMonths} mo</td>
                        <td>
                            <button class="btn btn-sm btn-outline-primary"
                                onclick='openEdit(${p.productId}, "${p.name}", ${p.interestRate}, ${p.maxAmount}, ${p.maxTenureMonths}, "${p.description}")'>
                                Edit
                            </button>
                            <form action="${pageContext.request.contextPath}/admin/products" method="post" style="display:inline;"
                                  onsubmit="return confirm('Delete this product?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="productId" value="${p.productId}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- Create/Edit Modal -->
<div class="modal fade" id="productModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <form id="productForm" action="${pageContext.request.contextPath}/admin/products" method="post">
                <div class="modal-header">
                    <h5 class="modal-title" id="modalTitle">New Loan Product</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <input type="hidden" name="action" id="formAction" value="create">
                    <input type="hidden" name="productId" id="productId">

                    <div class="mb-3">
                        <label class="form-label">Name</label>
                        <input type="text" class="form-control" name="name" id="name" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Interest Rate (% p.a.)</label>
                        <input type="number" step="0.01" class="form-control" name="interestRate" id="interestRate" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Max Amount</label>
                        <input type="number" step="0.01" class="form-control" name="maxAmount" id="maxAmount" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Max Tenure (months)</label>
                        <input type="number" class="form-control" name="maxTenureMonths" id="maxTenureMonths" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Description</label>
                        <textarea class="form-control" name="description" id="description"></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="submit" class="btn btn-primary">Save</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
    function openCreate() {
        $('#modalTitle').text('New Loan Product');
        $('#formAction').val('create');
        $('#productForm')[0].reset();
        $('#productId').val('');
    }

    function openEdit(id, name, rate, maxAmount, maxTenure, description) {
        $('#modalTitle').text('Edit Loan Product');
        $('#formAction').val('update');
        $('#productId').val(id);
        $('#name').val(name);
        $('#interestRate').val(rate);
        $('#maxAmount').val(maxAmount);
        $('#maxTenureMonths').val(maxTenure);
        $('#description').val(description);
        new bootstrap.Modal(document.getElementById('productModal')).show();
    }
</script>
</body>
</html>
