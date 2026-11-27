
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Forgot Password - Library Management</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .forgot-container {
            width: 380px;
            margin: 100px auto;
            padding: 30px;
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 12px rgba(0, 0, 0, 0.12);
        }

        .forgot-container h2 {
            text-align: center;
            margin-bottom: 15px;
        }

        .forgot-container p {
            text-align: center;
            color: #666;
            margin-bottom: 25px;
        }

        .forgot-container input {
            width: 100%;
            padding: 11px;
            margin: 10px 0 18px;
            box-sizing: border-box;
        }

        .forgot-container button {
            width: 100%;
            padding: 12px;
            background: #2878d0;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }

        .forgot-container button:hover {
            background: #1c5fa8;
        }

        .forgot-container a {
            display: block;
            text-align: center;
            margin-top: 20px;
            text-decoration: none;
        }

        .error-message {
            color: red;
            text-align: center;
            margin-bottom: 12px;
        }
    </style>
</head>

<body>

    <div class="forgot-container">

        <h2>Forgot Password?</h2>

        <p>
            Enter your registered email address.
            We will send you an OTP to reset your password.
        </p>

        <% if (request.getAttribute("error") != null) { %>

            <div class="error-message">
                <%= request.getAttribute("error") %>
            </div>

        <% } %>

        <form action="${pageContext.request.contextPath}/forgot-password"
              method="post">

            <label for="email">Email Address</label>

            <input
                type="email"
                id="email"
                name="email"
                placeholder="Enter your registered email"
                required>

            <button type="submit">Send OTP</button>

        </form>

        <a href="${pageContext.request.contextPath}/login.jsp">
            Back to Login
        </a>

    </div>

</body>
</html>
