<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login - Loan Origination System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        * {
            box-sizing: border-box;
            font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
        }

        html, body {
            margin: 0;
        }

        body {
            min-height: 100vh;
            position: relative;
        }

        body::before {
            content: "";
            position: fixed;
            inset: 0;
            background: url('${pageContext.request.contextPath}/images/bg.png') no-repeat center center;
            background-size: cover;
            filter: blur(4px) brightness(0.75);
            transform: scale(1.05);
            z-index: -2;
        }

        .overlay {
            min-height: 100vh;
            width: 100%;
            background: rgba(10, 15, 25, 0.25);
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 40px 20px;
        }

        .login-card {
            width: 420px;
            max-width: 100%;
            border: 1px solid rgba(255, 255, 255, 0.15);
            border-radius: 14px;
            background: rgba(255, 255, 255, 0.96);
            box-shadow: 0 15px 40px rgba(0, 0, 0, 0.35);
            animation: fadeIn 0.4s ease-in-out;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(15px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .brand-icon {
            width: 56px;
            height: 56px;
            border-radius: 50%;
            background: #0d6efd;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 14px;
        }

        .brand-icon i {
            color: #fff;
            font-size: 26px;
        }

        h3.brand-title {
            font-weight: 700;
            color: #1a1a2e;
            letter-spacing: -0.3px;
        }

        h6.brand-subtitle {
            color: #6c757d;
            font-weight: 500;
            letter-spacing: 0.5px;
            text-transform: uppercase;
            font-size: 12px;
        }

        .form-label {
            font-weight: 600;
            font-size: 13.5px;
            color: #333;
        }

        .form-control {
            border-radius: 8px;
            padding: 10px 14px;
            border: 1px solid #dee2e6;
            font-size: 14.5px;
        }

        .form-control:focus {
            border-color: #0d6efd;
            box-shadow: 0 0 0 0.2rem rgba(13, 110, 253, 0.15);
        }

        .input-group .form-control {
            border-right: none;
        }

        .input-group .btn-toggle-pass {
            border: 1px solid #dee2e6;
            border-left: none;
            background: #fff;
            border-radius: 0 8px 8px 0;
            color: #6c757d;
        }

        .input-group .btn-toggle-pass:hover {
            color: #0d6efd;
        }

        .btn-login {
            border-radius: 8px;
            padding: 11px;
            font-weight: 600;
            font-size: 15px;
            background: #0d6efd;
            border: none;
            transition: background-color 0.2s ease-in-out;
        }

        .btn-login:hover {
            background: #0b5ed7;
        }

        .register-link a {
            color: #0d6efd;
            font-weight: 600;
            text-decoration: none;
        }

        .register-link a:hover {
            text-decoration: underline;
        }

        .alert {
            font-size: 13.5px;
            border-radius: 8px;
            padding: 10px 14px;
        }
    </style>
</head>
<body>

<div class="overlay">
    <div class="card login-card">
        <div class="card-body p-4 p-md-5">

            <div class="text-center mb-4">
                <div class="brand-icon">
                    <i class="bi bi-bank2"></i>
                </div>
                <h3 class="brand-title mb-1">Loan Origination System</h3>
                <h6 class="brand-subtitle">Secure Login</h6>
            </div>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger d-flex align-items-center gap-2">
                    <i class="bi bi-exclamation-circle-fill"></i>
                    <span><%= request.getAttribute("error") %></span>
                </div>
            <% } %>
            <% if ("session_expired".equals(request.getParameter("error"))) { %>
                <div class="alert alert-warning d-flex align-items-center gap-2">
                    <i class="bi bi-clock-history"></i>
                    <span>Your session expired. Please log in again.</span>
                </div>
            <% } %>
            <% if ("true".equals(request.getParameter("registered"))) { %>
                <div class="alert alert-success d-flex align-items-center gap-2">
                    <i class="bi bi-check-circle-fill"></i>
                    <span>Registration successful! Please log in.</span>
                </div>
            <% } %>

            <form id="loginForm" action="${pageContext.request.contextPath}/login" method="post" autocomplete="off">
                <div class="mb-3">
                    <label class="form-label">Username</label>
                    <input type="text" class="form-control" name="username" id="username" placeholder="Enter your username" required>
                </div>

                <div class="mb-4">
                    <label class="form-label">Password</label>
                    <div class="input-group">
                        <input type="password" class="form-control" name="password" id="password" placeholder="Enter your password" required>
                        <button class="btn btn-toggle-pass" type="button" id="togglePassword" tabindex="-1">
                            <i class="bi bi-eye-slash" id="toggleIcon"></i>
                        </button>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-login w-100">
                    <i class="bi bi-box-arrow-in-right me-1"></i> Login
                </button>
            </form>

            <p class="text-center register-link mt-4 mb-0">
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

    $('#togglePassword').on('click', function () {
        var passField = $('#password');
        var icon = $('#toggleIcon');

        if (passField.attr('type') === 'password') {
            passField.attr('type', 'text');
            icon.removeClass('bi-eye-slash').addClass('bi-eye');
        } else {
            passField.attr('type', 'password');
            icon.removeClass('bi-eye').addClass('bi-eye-slash');
        }
    });
</script>
</body>
</html>