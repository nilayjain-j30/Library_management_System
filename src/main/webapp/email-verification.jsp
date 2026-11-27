
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Verify Email</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<% if (request.getAttribute("message") != null) { %>
    <p class="success">
        <%= request.getAttribute("message") %>
    </p>
<% } %>

<% if (request.getAttribute("error") != null) { %>
    <p class="error">
        <%= request.getAttribute("error") %>
    </p>
<% } %>

<body>

    <div class="container">

        <h2>Verify Your Email</h2>

        <p>
            We have sent a six-digit OTP to your registered email address.
        </p>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error">
                <%= request.getAttribute("error") %>
            </p>
        <% } %>

        <form method="post"
              action="${pageContext.request.contextPath}/verify-email">

            <input type="text"
                   name="otp"
                   placeholder="Enter 6-digit OTP"
                   maxlength="6"
                   pattern="[0-9]{6}"
                   inputmode="numeric"
                   required>

            <button type="submit">
                Verify OTP
            </button>

        </form>
        
        <form method="post"
      action="${pageContext.request.contextPath}/resend-email-otp">

    <button type="submit">
        Resend OTP
    </button>

</form>

    </div>

</body>
</html>
