<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.library.model.Book" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>All Books | Library Management</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

    <main class="books-container">

        <h1>All Books</h1>

        <% if ("1".equals(request.getParameter("updated"))) { %>
            <p class="success-message">Book updated successfully!</p>
        <% } %>

        <% if ("deleted".equals(request.getParameter("result"))) { %>
            <p class="success-message">Book deleted successfully!</p>
        <% } %>

        <% if ("notDeleted".equals(request.getParameter("result"))) { %>
            <p class="error-message">
                Book was not deleted. It may not exist or may have an active issue.
            </p>
        <% } %>

        <div class="books-actions">
            <a href="${pageContext.request.contextPath}/admin/add-book"
               class="action-button">
                + Add New Book
            </a>
        </div>

        <%
            List<Book> books =
                (List<Book>) request.getAttribute("books");
        %>

        <% if (books == null || books.isEmpty()) { %>

            <p class="empty-message">
                No books found. Add your first book!
            </p>

        <% } else { %>

            <div class="table-wrapper">

                <table class="books-table">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Title</th>
                            <th>Author</th>
                            <th>Edition</th>
                            <th>Total Quantity</th>
                            <th>Available</th>
                            <th>Actions</th>
                        </tr>
                    </thead>

                    <tbody>

                        <% for (Book book : books) { %>

                            <tr>
                                <td><%= book.getId() %></td>
                                <td><%= book.getTitle() %></td>
                                <td><%= book.getAuthor() %></td>
                                <td><%= book.getEdition() == null
                                        ? "" : book.getEdition() %></td>
                                <td><%= book.getQuantity() %></td>
                                <td><%= book.getAvailableQuantity() %></td>

                                <td>
                                    <a href="${pageContext.request.contextPath}/admin/edit-book?id=<%= book.getId() %>">
                                        Edit
                                    </a>

                                    <form action="${pageContext.request.contextPath}/admin/delete-book"
                                          method="post"
                                          style="display:inline;"
                                          onsubmit="return confirm('Are you sure you want to delete this book?');">

                                        <input type="hidden"
                                               name="id"
                                               value="<%= book.getId() %>">

                                        <button type="submit">Delete</button>
                                    </form>
                                </td>
                            </tr>

                        <% } %>

                    </tbody>

                </table>

            </div>

        <% } %>

    </main>

</body>
</html>