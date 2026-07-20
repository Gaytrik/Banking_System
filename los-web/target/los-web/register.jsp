<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register - Loan Origination System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<div class="container d-flex align-items-center justify-content-center" style="min-height:100vh;">
    <div class="card shadow-sm" style="width: 450px;">
        <div class="card-body p-4">
            <h3 class="text-center mb-4">Create Account</h3>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
            <% } %>

            <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post">
                <div class="mb-3">
                    <label class="form-label">Full Name</label>
                    <input type="text" class="form-control" name="name" id="name" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Username</label>
                    <input type="text" class="form-control" name="username" id="username" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <input type="password" class="form-control" name="password" id="password" minlength="8" required>
                    <div class="form-text">At least 8 characters</div>
                </div>
                <div class="mb-3">
                    <label class="form-label">Email</label>
                    <input type="email" class="form-control" name="email" id="email" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Phone (10 digits)</label>
                    <input type="text" class="form-control" name="phone" id="phone" pattern="\d{10}" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">Register</button>
            </form>

            <p class="text-center mt-3 mb-0">
                Already have an account? <a href="${pageContext.request.contextPath}/login.jsp">Login</a>
            </p>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/jquery@3.7.0/dist/jquery.min.js"></script>
<script>
    $('#registerForm').on('submit', function (e) {
        var phone = $('#phone').val().trim();
        var password = $('#password').val();
        if (!/^\d{10}$/.test(phone)) {
            e.preventDefault();
            alert('Phone number must be exactly 10 digits');
            return;
        }
        if (password.length < 8) {
            e.preventDefault();
            alert('Password must be at least 8 characters');
        }
    });
</script>
</body>
</html>
