<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<h3>Library Services</h3>

<a class="action-button"
   href="${pageContext.request.contextPath}/student/search-books">
    Search Books
</a>

<a class="action-button"
   href="${pageContext.request.contextPath}/student/my-books">
    My Borrowed Books
</a>

<a href="${pageContext.request.contextPath}/student/my-book-requests">
    My Book Requests
</a>

    <main class="books-container">
        <h1>Student Dashboard</h1>

        <p>
            Welcome,
            <strong><%= request.getSession(false).getAttribute("name") %></strong>
        </p>

        <p>
            Membership Number:
            <%= request.getSession(false).getAttribute("membershipNo") %>
        </p>

        <p>Welcome to your library account.</p>

        <!-- Book search and borrowing features will be added later. -->

        <form action="${pageContext.request.contextPath}/logout" method="post">
            <button type="submit">Logout</button>
        </form>
        
    </main>

</body>
</html>