<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error - Loan Origination System</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container d-flex align-items-center justify-content-center" style="min-height:100vh;">
    <div class="text-center">
        <h1 class="display-4 text-danger">Something went wrong</h1>
        <p class="text-muted">
            An unexpected error occurred while processing your request.
            Our team has been notified via the application logs.
        </p>
        <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-primary mt-3">Back to Login</a>
    </div>
</div>
</body>
</html>
