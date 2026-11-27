package com.library.controller;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/books")
public class ViewBooksServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Book> books = bookDAO.getAllBooks();

            request.setAttribute("books", books);

            request.getRequestDispatcher("/admin/books.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            getServletContext().log("Unable to fetch books", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to retrieve books. Please try again later.");
        }
    }
}