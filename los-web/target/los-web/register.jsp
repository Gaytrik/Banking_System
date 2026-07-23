<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register - Loan Origination System</title>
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

        .register-card {
            width: 620px;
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
            width: 52px;
            height: 52px;
            border-radius: 50%;
            background: #0d6efd;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 12px;
        }

        .brand-icon i {
            color: #fff;
            font-size: 24px;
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

        .form-text {
            font-size: 12px;
        }

        .btn-register {
            border-radius: 8px;
            padding: 11px;
            font-weight: 600;
            font-size: 15px;
            background: #0d6efd;
            border: none;
            transition: background-color 0.2s ease-in-out;
        }

        .btn-register:hover {
            background: #0b5ed7;
        }

        .login-link a {
            color: #0d6efd;
            font-weight: 600;
            text-decoration: none;
        }

        .login-link a:hover {
            text-decoration: underline;
        }

        .alert {
            font-size: 13.5px;
            border-radius: 8px;
            padding: 10px 14px;
        }

        .form-row {
            display: flex;
            gap: 16px;
        }
        .form-row .mb-3 {
            flex: 1;
            min-width: 0;
        }

        @media (max-width: 576px) {
            .form-row {
                flex-direction: column;
                gap: 0;
            }
        }
    </style>
</head>
<body>

<div class="overlay">
    <div class="card register-card">
        <div class="card-body p-4 p-md-5">

            <div class="text-center mb-3">
                <div class="brand-icon">
                    <i class="bi bi-person-plus-fill"></i>
                </div>
                <h3 class="brand-title mb-1">Create Account</h3>
                <h6 class="brand-subtitle">Loan Origination System</h6>
            </div>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger d-flex align-items-center gap-2">
                    <i class="bi bi-exclamation-circle-fill"></i>
                    <span><%= request.getAttribute("error") %></span>
                </div>
            <% } %>

            <form id="registerForm" action="${pageContext.request.contextPath}/register" method="post" autocomplete="off">
                <div class="form-row">
                    <div class="mb-3">
                        <label class="form-label">Full Name</label>
                        <input type="text" class="form-control" name="name" id="name" placeholder="Enter your full name" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Username</label>
                        <input type="text" class="form-control" name="username" id="username" placeholder="Choose a username" required>
                    </div>
                </div>

                <div class="form-row">
                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <input type="email" class="form-control" name="email" id="email" placeholder="you@example.com" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Phone (10 digits)</label>
                        <input type="text" class="form-control" name="phone" id="phone" pattern="\d{10}" placeholder="9876543210" required>
                    </div>
                </div>

                <div class="mb-3">
                    <label class="form-label">Password</label>
                    <div class="input-group">
                        <input type="password" class="form-control" name="password" id="password" minlength="8" placeholder="Create a password" required>
                        <button class="btn btn-toggle-pass" type="button" id="togglePassword" tabindex="-1">
                            <i class="bi bi-eye-slash" id="toggleIcon"></i>
                        </button>
                    </div>
                    <div class="form-text">At least 8 characters</div>
                </div>

                <button type="submit" class="btn btn-primary btn-register w-100 mt-2">
                    <i class="bi bi-person-check-fill me-1"></i> Register
                </button>
            </form>

            <p class="text-center login-link mt-4 mb-0">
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