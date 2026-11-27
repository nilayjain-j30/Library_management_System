package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.MyBorrowedBooksDAO;
import com.library.model.BookIssue;

@WebServlet("/student/my-books")
public class MyBorrowedBooksServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MyBorrowedBooksDAO borrowedBooksDAO;

    @Override
    public void init() {
        borrowedBooksDAO = new MyBorrowedBooksDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String role = (String) session.getAttribute("role");

        if (!"STUDENT".equals(role)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Only students can view their borrowed books."
            );
            return;
        }

        long studentId =
                ((Number) session.getAttribute("userId")).longValue();

        try {
            List<BookIssue> issues =
                    borrowedBooksDAO.getBooksByStudentId(studentId);

            request.setAttribute("issues", issues);

            request.getRequestDispatcher(
                "/student/my-books.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to retrieve your borrowed books.", e
            );
        }
    }
}