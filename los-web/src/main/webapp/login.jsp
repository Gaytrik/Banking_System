<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - Loan Origination System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container d-flex align-items-center justify-content-center" style="min-height:100vh;">
    <div class="card shadow-sm" style="width: 400px;">
        <div class="card-body p-4">
            <h3 class="text-center mb-4">Loan Origination System</h3>
            <h5 class="text-center text-muted mb-4">Login</h5>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
            <% } %>
            <% if ("session_expired".equals(request.getParameter("error"))) { %>
                <div class="alert alert-warning">Your session expired. Please log in again.</div>
            <% } %>
            <% if ("true".equals(request.getParameter("registered"))) { %>
                <div class="alert alert-success">Registration successful! Please log in.</div>
            <% } %>

            <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post">
                <div class="mb-3">
                    <label class="form-label">Username</label>
                    <input type="text" class="form-control" name="username" id="username" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" id="password" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">Login</button>
            </form>

            <p class="text-center mt-3 mb-0">
                New customer? <a href="${pageContext.request.contextPath}/register.jsp">Register here</a>
            </p>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js"></script>
<script>
    $('#loginForm').on('submit', function (e) {
        var username = $('#username').val().trim();
        var password = $('#password').val();
        if (!username || !password) {
            e.preventDefault();
            alert('Please enter both username and password');
        }
    });
</script>
</body>
</html>
