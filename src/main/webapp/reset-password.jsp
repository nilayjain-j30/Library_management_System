
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Reset Password</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <div class="container">

        <h2>Reset Password</h2>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error">
                <%= request.getAttribute("error") %>
            </p>
        <% } %>

        <form method="post"
              action="${pageContext.request.contextPath}/reset-password">

            <input type="password"
                   name="newPassword"
                   placeholder="Enter New Password"
                   required>

            <input type="password"
                   name="confirmPassword"
                   placeholder="Confirm New Password"
                   required>

            <button type="submit">Reset Password</button>

        </form>

    </div>

</body>
</html>
