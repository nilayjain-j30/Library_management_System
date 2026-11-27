<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

    <main class="books-container">
        <h1>Admin Dashboard</h1>

        <p>
            Welcome,
            <strong><%= request.getSession(false).getAttribute("name") %></strong>
        </p>

        <p>
            Membership Number:
            <%= request.getSession(false).getAttribute("membershipNo") %>
        </p>

        <div class="books-actions">
            <a class="action-button"
               href="${pageContext.request.contextPath}/admin/add-book">
                Add Book
            </a>

            <a class="action-button"
               href="${pageContext.request.contextPath}/admin/books">
                View All Books
            </a>
            
            <a href="${pageContext.request.contextPath}/admin/issued-books">
                 View All Issued Books
            </a>
            
        </div>
        
        
        

        <form action="${pageContext.request.contextPath}/logout" method="post">
    <button type="submit">Logout</button>
</form>
    </main>

</body>
</html>