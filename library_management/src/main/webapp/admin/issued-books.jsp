<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>All Issued Books</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .issued-container {
            max-width: 1200px;
            margin: 35px auto;
            padding: 20px;
        }

        .issued-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        .issued-table th,
        .issued-table td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        .issued-table th {
            background-color: #f2f2f2;
        }

        .status-issued {
            color: #155724;
            font-weight: bold;
        }

        .status-returned {
            color: #555;
            font-weight: bold;
        }

        .status-overdue {
            color: #b00020;
            font-weight: bold;
        }

        .empty-message {
            margin-top: 25px;
            padding: 15px;
            background-color: #f2f2f2;
            border-radius: 5px;
        }

        .back-button {
            display: inline-block;
            margin-top: 20px;
            padding: 10px 16px;
        }
    </style>
</head>

<body>

<div class="issued-container">

    <h1>All Issued Books</h1>

    <p>
        Welcome, <c:out value="${sessionScope.name}" />!
    </p>

    <c:choose>

        <c:when test="${empty issuedBooks}">
            <p class="empty-message">
                No borrowing records found.
            </p>
        </c:when>

        <c:otherwise>

            <div style="overflow-x: auto;">

                <table class="issued-table">

                    <thead>
                        <tr>
                            <th>Book Title</th>
                            <th>Student Name</th>
                            <th>Membership No.</th>
                            <th>Issue Date</th>
                            <th>Due Date</th>
                            <th>Return Date</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="book" items="${issuedBooks}">

                            <tr>
                                <td>
                                    <c:out value="${book.bookTitle}" />
                                </td>

                                <td>
                                    <c:out value="${book.studentName}" />
                                </td>

                                <td>
                                    <c:out value="${book.membershipNo}" />
                                </td>

                                <td>
                                    <c:out value="${book.issueDate}" />
                                </td>

                                <td>
                                    <c:out value="${book.dueDate}" />
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${not empty book.returnDate}">
                                            <c:out value="${book.returnDate}" />
                                        </c:when>

                                        <c:otherwise>
                                            Not returned
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>

                                        <c:when test="${book.status == 'OVERDUE'}">
                                            <span class="status-overdue">
                                                OVERDUE
                                            </span>
                                        </c:when>

                                        <c:when test="${book.status == 'ISSUED'}">
                                            <span class="status-issued">
                                                ISSUED
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="status-returned">
                                                RETURNED
                                            </span>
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

    <a class="back-button"
       href="${pageContext.request.contextPath}/admin/dashboard">
        Back to Dashboard
    </a>

</div>

</body>
</html>