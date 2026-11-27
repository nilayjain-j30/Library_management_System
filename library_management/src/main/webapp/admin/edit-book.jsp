<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ page import="com.library.model.Book" %>

<%
    Book book = (Book) request.getAttribute("book");

    if (book == null) {
        response.sendError(404, "Book not found.");
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Book | Library Management</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

    <main class="form-container">
        <h1>Edit Book</h1>

        <form action="${pageContext.request.contextPath}/admin/edit-book"
              method="post">

            <input type="hidden" name="id"
                   value="<%= book.getId() %>">

            <label for="title">Book Title *</label>
            <input type="text" id="title" name="title"
                   maxlength="200" required
                   value="<%= book.getTitle() %>">

            <label for="author">Author *</label>
            <input type="text" id="author" name="author"
                   maxlength="150" required
                   value="<%= book.getAuthor() %>">

            <label for="edition">Edition</label>
            <input type="text" id="edition" name="edition"
                   maxlength="50"
                   value="<%= book.getEdition() == null ? "" : book.getEdition() %>">

            <label for="quantity">Total Quantity *</label>
            <input type="number" id="quantity" name="quantity"
                   min="0" step="1" required
                   value="<%= book.getQuantity() %>">

            <p>Currently available: <%= book.getAvailableQuantity() %></p>

            <button type="submit">Update Book</button>
        </form>

        <p>
            <a href="${pageContext.request.contextPath}/admin/books">
                Back to All Books
            </a>
        </p>
    </main>

</body>
</html>