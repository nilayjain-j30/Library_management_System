package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.BookIssueDAO;

@WebServlet("/student/borrow-book")
public class BorrowBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookIssueDAO bookIssueDAO;

    @Override
    public void init() {
        bookIssueDAO = new BookIssueDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("role");

        if (!"STUDENT".equals(role)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Only students can borrow books."
            );
            return;
        }

        String bookIdValue = request.getParameter("bookId");

        long bookId;

        try {
            if (bookIdValue == null || bookIdValue.trim().isEmpty()) {
                throw new NumberFormatException();
            }

            bookId = Long.parseLong(bookIdValue);

            if (bookId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/student/search-books?result=invalid"
            );
            return;
        }

        long studentId = ((Number) session.getAttribute("userId"))
                .longValue();

        try {
            boolean success = bookIssueDAO.borrowBook(bookId, studentId);

            if (success) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/student/search-books?result=borrowed"
                );
            } else {
                response.sendRedirect(
                    request.getContextPath()
                    + "/student/search-books?result=unavailable"
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to borrow the book. Please try again.", e
            );
        }
    }
}