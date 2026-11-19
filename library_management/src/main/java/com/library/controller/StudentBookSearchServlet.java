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

import com.library.dao.BookDAO;
import com.library.model.Book;

@WebServlet("/student/search-books")
public class StudentBookSearchServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookDAO bookDAO;

    @Override
    public void init() {
        bookDAO = new BookDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Ensure the student is logged in.
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Only students can use this page.
        String role = (String) session.getAttribute("role");

        if (!"STUDENT".equals(role)) {
            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Only students can search books here."
            );
            return;
        }

        String keyword = request.getParameter("keyword");

        if (keyword == null) {
            keyword = "";
        }

        try {
            List<Book> books;

            if (keyword.trim().isEmpty()) {
                books = bookDAO.getAllBooks();
            } else {
                books = bookDAO.searchBooks(keyword);
            }

            request.setAttribute("books", books);
            request.setAttribute("keyword", keyword);
            request.getRequestDispatcher(
                "/student/search-books.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to search for books at this time.", e
            );
        }
    }
}