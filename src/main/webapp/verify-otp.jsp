
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Verify OTP - Library Management</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .otp-container {
            width: 380px;
            margin: 100px auto;
            padding: 30px;
            background: white;
            border-radius: 10px;
            box-shadow: 0 2px 12px rgba(0, 0, 0, 0.12);
        }

        .otp-container h2 {
            text-align: center;
            margin-bottom: 15px;
        }

        .otp-container p {
            text-align: center;
            color: #666;
            margin-bottom: 25px;
        }

        .otp-container input {
            width: 100%;
            padding: 12px;
            margin: 10px 0 18px;
            box-sizing: border-box;
            text-align: center;
            letter-spacing: 5px;
            font-size: 20px;
        }

        .otp-container button {
            width: 100%;
            padding: 12px;
            background: #2878d0;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }

        .error-message {
            color: red;
            text-align: center;
            margin-bottom: 12px;
        }
    </style>
</head>

<body>

    <div class="otp-container">

        <h2>Verify OTP</h2>

        <p>
            Enter the six-digit OTP sent to your registered email.
        </p>

        <% if (request.getAttribute("error") != null) { %>

            <div class="error-message">
                <%= request.getAttribute("error") %>
            </div>

        <% } %>

        <form action="${pageContext.request.contextPath}/verify-otp"
              method="post">

            <label for="otp">Enter OTP</label>

            <input
                type="text"
                id="otp"
                name="otp"
                placeholder="000000"
                maxlength="6"
                pattern="[0-9]{6}"
                inputmode="numeric"
                autocomplete="one-time-code"
                required>

            <button type="submit">Verify OTP</button>

        </form>

    </div>

</body>
</html>
