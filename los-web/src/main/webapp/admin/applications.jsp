<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Applications - LOS Admin</title>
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
    <h4 class="mb-3">Loan Applications</h4>

    <div class="row mb-3 g-2">
        <div class="col-md-4">
            <input type="text" id="keyword" class="form-control" placeholder="Search by customer name or email">
        </div>
        <div class="col-md-3">
            <select id="statusFilter" class="form-select">
                <option value="ALL">All Statuses</option>
                <option value="PENDING">Pending</option>
                <option value="UNDER_REVIEW">Under Review</option>
                <option value="APPROVED">Approved</option>
                <option value="REJECTED">Rejected</option>
            </select>
        </div>
        <div class="col-md-2">
            <button id="searchBtn" class="btn btn-primary w-100">Search</button>
        </div>
    </div>

    <div class="table-responsive">
        <table class="table table-striped table-bordered bg-white">
            <thead class="table-dark">
                <tr>
                    <th>App ID</th>
                    <th>Customer</th>
                    <th>Product</th>
                    <th>Amount</th>
                    <th>EMI</th>
                    <th>Status</th>
                    <th>Applied On</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody id="resultsBody">
                <tr><td colspan="8" class="text-center text-muted">Loading...</td></tr>
            </tbody>
        </table>
    </div>

    <nav>
        <ul class="pagination" id="pagination"></ul>
    </nav>
</div>

<!-- Hidden form used to POST approval workflow actions -->
<form id="actionForm" action="${pageContext.request.contextPath}/admin/application" method="post" style="display:none;">
    <input type="hidden" name="applicationId" id="actionAppId">
    <input type="hidden" name="action" id="actionType">
    <input type="hidden" name="remarks" id="actionRemarks">
</form>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js"></script>
<script>
    var currentPage = 1;
    var pageSize = 10;
    var contextPath = '${pageContext.request.contextPath}';

    function loadResults(page) {
        currentPage = page || 1;
        $.get(contextPath + '/admin/search', {
            status: $('#statusFilter').val(),
            keyword: $('#keyword').val(),
            page: currentPage,
            pageSize: pageSize
        }, function (data) {
            renderRows(data);
            renderPagination();
        }, 'json');
    }

    function renderRows(rows) {
        var body = $('#resultsBody');
        body.empty();
        if (!rows || rows.length === 0) {
            body.append('<tr><td colspan="8" class="text-center text-muted">No applications found.</td></tr>');
            return;
        }
        rows.forEach(function (app) {
            var badgeClass = app.status === 'APPROVED' ? 'bg-success'
                            : app.status === 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark';

            var actions = '';
            if (app.status === 'PENDING') {
                actions += '<button class="btn btn-sm btn-outline-primary" onclick="doAction(' + app.applicationId + ",'REVIEW')\">Move to Review</button> ";
            } else if (app.status === 'UNDER_REVIEW') {
                actions += '<button class="btn btn-sm btn-success" onclick="doAction(' + app.applicationId + ",'APPROVE')\">Approve</button> ";
                actions += '<button class="btn btn-sm btn-danger" onclick="doAction(' + app.applicationId + ",'REJECT')\">Reject</button>";
            } else {
                actions = '<span class="text-muted">No actions</span>';
            }

            body.append(
                '<tr>' +
                '<td>' + app.applicationId + '</td>' +
                '<td>' + app.customerName + '</td>' +
                '<td>' + app.productName + '</td>' +
                '<td>' + app.amount.toFixed(2) + '</td>' +
                '<td>' + app.emi.toFixed(2) + '</td>' +
                '<td><span class="badge ' + badgeClass + '">' + app.status + '</span></td>' +
                '<td>' + app.appliedDate + '</td>' +
                '<td>' + actions + '</td>' +
                '</tr>'
            );
        });
    }

    function renderPagination() {
        // Simple prev/next pager (swap for a full count-based pager once
        // you add a COUNT query result to the search JSON response)
        var pager = $('#pagination');
        pager.empty();
        pager.append('<li class="page-item"><button class="page-link" onclick="loadResults(' + Math.max(1, currentPage - 1) + ')">Previous</button></li>');
        pager.append('<li class="page-item"><span class="page-link">Page ' + currentPage + '</span></li>');
        pager.append('<li class="page-item"><button class="page-link" onclick="loadResults(' + (currentPage + 1) + ')">Next</button></li>');
    }

    function doAction(applicationId, action) {
        var remarks = '';
        if (action === 'REJECT') {
            remarks = prompt('Reason for rejection:') || '';
        } else if (action === 'APPROVE') {
            remarks = prompt('Approval remarks (optional):') || '';
        }
        $('#actionAppId').val(applicationId);
        $('#actionType').val(action);
        $('#actionRemarks').val(remarks);
        $('#actionForm').submit();
    }

    $('#searchBtn').on('click', function () { loadResults(1); });
    $(document).ready(function () { loadResults(1); });
</script>
</body>
</html>
