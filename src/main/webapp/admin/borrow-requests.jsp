
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Book Borrow Requests</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .container {
            max-width: 1200px;
            margin: 40px auto;
            padding: 25px;
        }

        .request-table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 25px;
        }

        .request-table th,
        .request-table td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        .request-table th {
            background-color: #f2f2f2;
        }

        .pending {
            color: #d68910;
            font-weight: bold;
        }

        .approved {
            color: green;
            font-weight: bold;
        }

        .rejected {
            color: red;
            font-weight: bold;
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

        .action-form {
            display: inline-block;
            margin: 2px;
        }

        .approve-button {
            background-color: #28a745;
            color: white;
            border: none;
            padding: 8px 12px;
            cursor: pointer;
            border-radius: 4px;
        }

        .reject-button {
            background-color: #dc3545;
            color: white;
            border: none;
            padding: 8px 12px;
            cursor: pointer;
            border-radius: 4px;
        }

        .back-button {
            margin-top: 20px;
            padding: 10px 16px;
            cursor: pointer;
        }

        @media (max-width: 700px) {
            .container {
                padding: 12px;
                margin: 15px auto;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Book Borrow Requests</h1>

    <p>
        Welcome, <c:out value="${sessionScope.name}" />!
    </p>

    <!-- Success Messages -->

    <c:if test="${param.result == 'approved'}">
        <p class="success-message">
            Book request approved successfully.
        </p>
    </c:if>

    <c:if test="${param.result == 'rejected'}">
        <p class="success-message">
            Book request rejected successfully.
        </p>
    </c:if>

    <!-- Error Message -->

    <c:if test="${not empty errorMessage}">
        <p class="error-message">
            <c:out value="${errorMessage}" />
        </p>
    </c:if>


<c:if test="${param.result == 'unavailable'}">
    <p class="error-message">
        This book is no longer available.
        The request was not approved.
    </p>
</c:if>

<c:if test="${param.result == 'already_processed'}">
    <p class="error-message">
        This request has already been processed.
    </p>
</c:if>

<c:if test="${param.result == 'not_found'}">
    <p class="error-message">
        Borrow request not found.
    </p>
</c:if>

<c:if test="${param.result == 'invalid'}">
    <p class="error-message">
        Invalid borrow request ID.
    </p>
</c:if>

<c:if test="${param.result == 'error'}">
    <p class="error-message">
        Something went wrong while approving the request.
    </p>
</c:if>



<c:if test="${param.result == 'rejected'}">
    <p class="success-message">
        Book request rejected successfully.
    </p>
</c:if>

<c:if test="${param.result == 'already_processed'}">
    <p class="error-message">
        This request has already been processed.
    </p>
</c:if>

<c:if test="${param.result == 'not_found'}">
    <p class="error-message">
        Borrow request not found.
    </p>
</c:if>

<c:if test="${param.result == 'invalid'}">
    <p class="error-message">
        Invalid borrow request ID.
    </p>
</c:if>
    <!-- Requests Table -->

    <c:choose>

        <c:when test="${empty requests}">
            <p>No book borrow requests found.</p>
        </c:when>

        <c:otherwise>
        
        <a href="${pageContext.request.contextPath}/admin/dashboard">
    Back to Dashboard
</a>

            <div style="overflow-x: auto;">

                <table class="request-table">

                    <thead>
                        <tr>
                            <th>Request ID</th>
                            <th>Student Name</th>
                            <th>Membership Number</th>
                            <th>Book Title</th>
                            <th>Request Date</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="borrowRequest"
                                   items="${requests}">

                            <tr>

                                <td>
                                    <c:out value="${borrowRequest.id}" />
                                </td>

                                <td>
                                    <c:out value="${borrowRequest.studentName}" />
                                </td>

                                <td>
                                    <c:out value="${borrowRequest.membershipNo}" />
                                </td>

                                <td>
                                    <c:out value="${borrowRequest.bookTitle}" />
                                </td>

                                <td>
                                    <fmt:formatDate
                                        value="${borrowRequest.requestDate}"
                                        pattern="dd-MM-yyyy HH:mm" />
                                </td>

                                <td>
                                    <c:choose>

                                        <c:when test="${borrowRequest.status == 'PENDING'}">
                                            <span class="pending">
                                                PENDING
                                            </span>
                                        </c:when>

                                        <c:when test="${borrowRequest.status == 'APPROVED'}">
                                            <span class="approved">
                                                APPROVED
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="rejected">
                                                REJECTED
                                            </span>
                                        </c:otherwise>

                                    </c:choose>
                                </td>

                                <!-- Admin Actions -->

                                <td>

                                    <c:if test="${borrowRequest.status == 'PENDING'}">

                                        <form class="action-form"
                                              method="post"
                                              action="${pageContext.request.contextPath}/admin/approve-borrow-request">

                                            <input type="hidden"
                                                   name="requestId"
                                                   value="${borrowRequest.id}">

                                            <button type="submit"
                                                    class="approve-button">
                                                Approve
                                            </button>

                                        </form>

                                        <form class="action-form"
                                              method="post"
                                              action="${pageContext.request.contextPath}/admin/reject-borrow-request">

                                            <input type="hidden"
                                                   name="requestId"
                                                   value="${borrowRequest.id}">

                                            <button type="submit"
                                                    class="reject-button">
                                                Reject
                                            </button>

                                        </form>

                                    </c:if>

                                    <c:if test="${borrowRequest.status != 'PENDING'}">
                                        No action available
                                    </c:if>

                                </td>

                            </tr>

                        </c:forEach>

                    </tbody>

                </table>

            </div>

        </c:otherwise>

    </c:choose>

    <br>


</div>

</body>
</html>
