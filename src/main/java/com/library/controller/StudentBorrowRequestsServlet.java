
package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

import com.library.dao.BookBorrowRequestDAO;
import com.library.model.BookBorrowRequest;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/student/my-book-requests")
public class StudentBorrowRequestsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookBorrowRequestDAO requestDAO;

    @Override
    public void init() {
        requestDAO = new BookBorrowRequestDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"STUDENT".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        long studentId = ((Number) session.getAttribute("userId"))
                            .longValue();

        try {
            List<BookBorrowRequest> requests =
                    requestDAO.getRequestsByStudentId(studentId);

            request.setAttribute("requests", requests);

        } catch (SQLException e) {
            e.printStackTrace();

            request.setAttribute(
                "errorMessage",
                "Unable to load your book requests."
            );

            request.setAttribute(
                "requests",
                Collections.emptyList()
            );
        }

        request.getRequestDispatcher(
            "/student/my-book-requests.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.sendError(
            HttpServletResponse.SC_METHOD_NOT_ALLOWED
        );
    }
}
