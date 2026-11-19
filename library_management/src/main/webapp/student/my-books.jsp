<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Borrowed Books</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .borrowed-container {
            max-width: 1200px;
            margin: 35px auto;
            padding: 20px;
        }

        .borrowed-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        .borrowed-table th,
        .borrowed-table td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        .borrowed-table th {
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

        .back-button {
            margin-top: 20px;
            padding: 10px 16px;
            cursor: pointer;
        }

        .empty-message {
            margin-top: 25px;
            padding: 15px;
            background-color: #f2f2f2;
            border-radius: 5px;
        }
    </style>
</head>

<body>

<div class="borrowed-container">

    <h1>My Borrowed Books</h1>

    <p>
        Welcome,
        <c:out value="${sessionScope.name}" />!
    </p>
    
    
    
    <c:if test="${param.result == 'returned'}">
    <p class="success-message">
        Book returned successfully!
    </p>
</c:if>

<c:if test="${param.result == 'notReturned'}">
    <p class="error-message">
        The book could not be returned. It may already have been returned
        or the borrowing record does not belong to your account.
    </p>
</c:if>

<c:if test="${param.result == 'invalid'}">
    <p class="error-message">
        Invalid return request.
    </p>
</c:if>



<c:if test="${param.result == 'renewed'}">
    <p class="success-message">
        Book renewed successfully! Your due date has been extended by 14 days.
    </p>
</c:if>

<c:if test="${param.result == 'notRenewed'}">
    <p class="error-message">
        Book renewal failed. The book may already have been renewed,
        may be overdue or returned, or the borrowing record may not
        belong to your account.
    </p>
</c:if>





    <c:choose>

        <c:when test="${empty issues}">
            <p class="empty-message">
                You have no borrowing records yet.
            </p>
        </c:when>

        <c:otherwise>

            <div style="overflow-x: auto;">

                <table class="borrowed-table">

                <thead>
    <tr>
        <th>Book Title</th>
        <th>Author</th>
        <th>Edition</th>
        <th>Issue Date</th>
        <th>Due Date</th>
        <th>Return Date</th>
        <th>Status</th>
        <th>Due Information</th>
        <th>Action</th>
    </tr>
</thead>

                    <tbody>

                        <c:forEach var="issue" items="${issues}">

                            <tr>
    <td><c:out value="${issue.bookTitle}" /></td>
    <td><c:out value="${issue.author}" /></td>
    <td><c:out value="${issue.edition}" /></td>
    <td><c:out value="${issue.issueDate}" /></td>
    <td><c:out value="${issue.dueDate}" /></td>

    <!-- Return Date of the books by the user  -->
    <td>
        <c:choose>
            <c:when test="${not empty issue.returnDate}">
                <c:out value="${issue.returnDate}" />
            </c:when>
            <c:otherwise>
                Not returned
            </c:otherwise>
        </c:choose>
    </td>

    <!-- Status of the returned or not returned-->
        <td>
                     <c:choose>
            <c:when test="${issue.status == 'ISSUED'}">
                <span class="status-issued">Issued</span>
            </c:when>
            <c:otherwise>
                <span class="status-returned">Returned</span>
            </c:otherwise>
                       </c:choose>
                 </td>

    <!-- Due Information management technique -->
    <td>
        <c:choose>
            <c:when test="${issue.status == 'RETURNED'}">
                Completed
            </c:when>
            <c:when test="${issue.daysRemaining < 0}">
                <span class="status-overdue">
                    Overdue by
                    <c:out value="${0 - issue.daysRemaining}" />
                    day(s)
                </span>
            </c:when>
            <c:when test="${issue.daysRemaining == 0}">
                <span class="status-overdue">Due today</span>
            </c:when>
            <c:otherwise>
                <c:out value="${issue.daysRemaining}" />
                day(s) remaining
            </c:otherwise>
        </c:choose>
    </td>

    <!-- Action for book return -->
<td>
    <c:choose>

        <c:when test="${issue.status == 'ISSUED'}">

            <!-- Renew Book -->
            <c:if test="${issue.daysRemaining >= 0
                         and issue.renewalCount < 1}">

                <form action="${pageContext.request.contextPath}/student/renew-book"
                      method="post">

                    <input type="hidden"
                           name="issueId"
                           value="${issue.id}">

                    <button type="submit">
                        Renew Book
                    </button>

                </form>

            </c:if>

            <!-- Return Book -->
            
            
            <form action="${pageContext.request.contextPath}/student/return-book"
                  method="post">

                <input type="hidden"
                       name="issueId"
                       value="${issue.id}">

                <button type="submit">
                    Return Book
                </button>

            </form>

            <c:if test="${issue.renewalCount >= 1}">
                <p>Renewal limit reached</p>
            </c:if>

            <c:if test="${issue.daysRemaining < 0}">
                <p>Renewal unavailable: book is overdue.</p>
            </c:if>

        </c:when>

        <c:otherwise>
            <button type="button" disabled>
                Already Returned
            </button>
        </c:otherwise>

    </c:choose>
</td>

                        </c:forEach>

                    </tbody>

                </table>

            </div>

        </c:otherwise>

    </c:choose>

    <a href="${pageContext.request.contextPath}/student/dashboard">
        <button type="button" class="back-button">
            Back to Dashboard
        </button>
    </a>

</div>

</body>
</html>