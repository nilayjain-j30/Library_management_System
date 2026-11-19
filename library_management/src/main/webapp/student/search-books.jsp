<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Search Books</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .search-container {
            max-width: 1000px;
            margin: 40px auto;
            padding: 25px;
        }

        .search-form {
            display: flex;
            gap: 10px;
            margin: 20px 0;
        }

        .search-form input {
            flex: 1;
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        .search-form button,
        .back-button {
            padding: 10px 16px;
            cursor: pointer;
        }

        .search-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        .search-table th,
        .search-table td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        .search-table th {
            background-color: #f2f2f2;
        }

        .available {
            font-weight: bold;
            color: green;
        }

        .unavailable {
            font-weight: bold;
            color: red;
        }

        .success-message {
            padding: 12px;
            margin: 15px 0;
            background-color: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
            border-radius: 5px;
        }

        .error-message {
            padding: 12px;
            margin: 15px 0;
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
            border-radius: 5px;
        }

        .message {
            margin-top: 20px;
        }

        .action-form {
            margin: 0;
        }

        @media (max-width: 600px) {
            .search-form {
                flex-direction: column;
            }

            .search-container {
                margin: 15px auto;
                padding: 12px;
            }
        }
    </style>
</head>

<body>

<div class="search-container">

    <h1>Search Library Books</h1>

    <p>
        Welcome, <c:out value="${sessionScope.name}" />!
    </p>

    <!-- Search form -->
    <form class="search-form"
          action="${pageContext.request.contextPath}/student/search-books"
          method="get">

        <input type="text"
               name="keyword"
               placeholder="Search by book title or author"
               value="${fn:escapeXml(keyword)}">

        <button type="submit">Search</button>
    </form>

    
    <c:if test="${param.result == 'borrowed'}">
        <p class="success-message">
            Book borrowed successfully! Your due date is 14 days after the issue date.
        </p>
    </c:if>

    <c:if test="${param.result == 'unavailable'}">
        <p class="error-message">
            This book is currently unavailable. Please try another book.
        </p>
    </c:if>

    <c:if test="${param.result == 'invalid'}">
        <p class="error-message">
            Invalid book request.
        </p>
    </c:if>


    <c:choose>

        <c:when test="${empty books}">
            <p class="message">No books found.</p>
        </c:when>

        <c:otherwise>

            <div style="overflow-x: auto;">

                <table class="search-table">

                    <thead>
                        <tr>
                            <th>Book ID</th>
                            <th>Title</th>
                            <th>Author</th>
                            <th>Edition</th>
                            <th>Total Quantity</th>
                            <th>Available Quantity</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="book" items="${books}">

                            <tr>
                                <td>
                                    <c:out value="${book.id}" />
                                </td>

                                <td>
                                    <c:out value="${book.title}" />
                                </td>

                                <td>
                                    <c:out value="${book.author}" />
                                </td>

                                <td>
                                    <c:out value="${book.edition}" />
                                </td>

                                <td>
                                    <c:out value="${book.quantity}" />
                                </td>

                                <td>
                                    <c:out value="${book.availableQuantity}" />
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${book.availableQuantity > 0}">
                                            <span class="available">
                                                Available
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="unavailable">
                                                Not Available
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>

                                        <c:when test="${book.availableQuantity > 0}">
                                            <form class="action-form"
                                                  action="${pageContext.request.contextPath}/student/borrow-book"
                                                  method="post">

                                                <input type="hidden"
                                                       name="bookId"
                                                       value="${book.id}">

                                                <button type="submit">
                                                    Borrow Book
                                                </button>
                                            </form>
                                        </c:when>

                                        <c:otherwise>
                                            <button type="button" disabled>
                                                Unavailable
                                            </button>
                                        </c:otherwise>

                                    </c:choose>
                                </td>

                            </tr>

                        </c:forEach>

                    </tbody>

                </table>

            </div>

        </c:otherwise>

    </c:choose>

    <br>

    <a href="${pageContext.request.contextPath}/student/dashboard">
        <button type="button" class="back-button">
            Back to Dashboard
        </button>
    </a>

</div>

</body>
</html>