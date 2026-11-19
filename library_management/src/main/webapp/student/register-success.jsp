<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Registration Successful</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <div class="form-container">

        <h1>Registration Successful!</h1>

        <p>Your student account has been created successfully.</p>

        <p>
            Your membership number is:
            <strong>
                <%= request.getAttribute("membershipNo") %>
            </strong>
        </p>

        <p>Please save your membership number for future reference.</p>

        <a href="${pageContext.request.contextPath}/login">
            Go to Login
        </a>

    </div>

</body>
</html>
