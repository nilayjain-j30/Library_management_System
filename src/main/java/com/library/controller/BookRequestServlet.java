package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.BookBorrowRequestDAO;

@WebServlet("/student/request-book")
public class BookRequestServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookBorrowRequestDAO requestDAO;

    @Override
    public void init() throws ServletException {
        requestDAO = new BookBorrowRequestDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check login
        if (session == null
                || session.getAttribute("userId") == null
                || !"STUDENT".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        // Get Student ID from session
        long studentId = (Long) session.getAttribute("userId");

        // Get Book ID from form
        String bookIdParam = request.getParameter("bookId");

        if (bookIdParam == null || bookIdParam.trim().isEmpty()) {

            response.sendRedirect(
                request.getContextPath()
                + "/student/search-books?request=invalid");

            return;
        }

        long bookId;

        try {
            bookId = Long.parseLong(bookIdParam);
        } catch (NumberFormatException e) {

            response.sendRedirect(
                request.getContextPath()
                + "/student/search-books?request=invalid");

            return;
        }

        try {

            // Check for an existing pending request
            if (requestDAO.hasPendingRequest(bookId, studentId)) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/student/search-books?request=duplicate");

                return;
            }

            // Submit borrowing request
            boolean submitted =
                requestDAO.submitRequest(bookId, studentId);

            if (submitted) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/student/search-books?request=success");

            } else {

                response.sendRedirect(
                    request.getContextPath()
                    + "/student/search-books?request=unavailable");
            }

        } catch (SQLException e) {

            e.printStackTrace();

            response.sendRedirect(
                request.getContextPath()
                + "/student/search-books?request=error");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                        HttpServletResponse response)
            throws ServletException, IOException {

        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}