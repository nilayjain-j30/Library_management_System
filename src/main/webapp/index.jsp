<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Library Management System</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <div class="container">

        <h1>Library Management System</h1>

        <p>Welcome to the Library Management System.</p>

        <a href="${pageContext.request.contextPath}/login.jsp">
            Login
        </a>
        <p>
            Student?
        <br>    
            <a href="${pageContext.request.contextPath}/student/register">
                Register here
            </a>
            
        </p>
    </div>

</body>
</html>