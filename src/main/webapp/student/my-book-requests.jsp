
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Book Requests</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container">

    <h2>My Book Requests</h2>

    <c:if test="${not empty errorMessage}">
        <p class="error">${errorMessage}</p>
    </c:if>

    <c:choose>

        <c:when test="${empty requests}">
            <p>You have not requested any books yet.</p>
        </c:when>

        <c:otherwise>

            <table border="1" cellpadding="10" cellspacing="0">

                <thead>
                    <tr>
                        <th>Request ID</th>
                        <th>Book Title</th>
                        <th>Request Date</th>
                        <th>Status</th>
                    </tr>
                </thead>

                <tbody>

                    <c:forEach var="bookRequest" items="${requests}">

                        <tr>

                            <td>${bookRequest.id}</td>

                            <td>
                                <c:out value="${bookRequest.bookTitle}"/>
                            </td>

                            <td>
                                <fmt:formatDate
                                    value="${bookRequest.requestDate}"
                                    pattern="dd-MM-yyyy HH:mm"/>
                            </td>

                            <td>

                                <c:choose>

                                    <c:when test="${bookRequest.status == 'PENDING'}">
                                        <span class="status-pending">
                                            Pending
                                        </span>
                                    </c:when>

                                    <c:when test="${bookRequest.status == 'APPROVED'}">
                                        <span class="status-approved">
                                            Approved
                                        </span>
                                    </c:when>

                                    <c:when test="${bookRequest.status == 'REJECTED'}">
                                        <span class="status-rejected">
                                            Rejected
                                        </span>
                                    </c:when>

                                    <c:otherwise>
                                        ${bookRequest.status}
                                    </c:otherwise>

                                </c:choose>

                            </td>

                        </tr>

                    </c:forEach>

                </tbody>

            </table>

        </c:otherwise>

    </c:choose>

    <br>

    <a href="${pageContext.request.contextPath}/student/dashboard">
        Dashboard
    </a>

</div>

</body>
</html>
