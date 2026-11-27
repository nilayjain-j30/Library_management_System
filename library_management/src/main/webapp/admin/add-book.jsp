<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Book | Library Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

    <main class="form-container">
        <h1>Add a New Book</h1>

        <% if (request.getAttribute("error") != null) { %>
            <p class="error-message">
                <%= request.getAttribute("error") %>
            </p>
        <% } %>

        <% if ("1".equals(request.getParameter("success"))) { %>
            <p class="success-message">Book added successfully!</p>
        <% } %>

        <form action="${pageContext.request.contextPath}/admin/add-book"
              method="post">

            <label for="title">Book Title *</label>
            <input type="text" id="title" name="title"
                   maxlength="200" required>

            <label for="author">Author *</label>
            <input type="text" id="author" name="author"
                   maxlength="150" required>

            <label for="edition">Edition</label>
            <input type="text" id="edition" name="edition"
                   maxlength="50">

            <label for="quantity">Quantity *</label>
            <input type="number" id="quantity" name="quantity"
                   min="0" step="1" required>

            <button type="submit">Add Book</button>
        </form>
    </main>

</body>
</html>