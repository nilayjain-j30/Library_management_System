<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Library Management</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

    <div class="form-container">
        <h1>Library Login</h1>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error-message">
                <%= request.getAttribute("error") %>
            </p>
        <% } %>

        <% if ("1".equals(request.getParameter("logout"))) { %>
            <p class="success-message">You have logged out successfully.</p>
        <% } %>

        <form action="${pageContext.request.contextPath}/login"
              method="post">

            <div class="form-group">
                <label for="membershipNo">Membership Number</label>
                <input type="text"
                       id="membershipNo"
                       name="membershipNo"
                       required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password"
                       id="password"
                       name="password"
                       required>
            </div>

            <button type="submit">Login</button>
            
            <div class="forgot-password">
            <a href="${pageContext.request.contextPath}/forgot-password">
             Forgot Password?
            </a>
            </div>

        </form>

        <p>
            Student?
            <a href="${pageContext.request.contextPath}/student/register">
                Register here
            </a>
            
        </p>

   <%-- <p>
            Library Admin?
            <a href="${pageContext.request.contextPath}/admin/register">
                Register your library
            </a>
        </p>
   --%>
      
    </div>

</body>
</html>