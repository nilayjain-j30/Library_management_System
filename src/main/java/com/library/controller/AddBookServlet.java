package com.library.controller;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/add-book")
public class AddBookServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/admin/add-book.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String edition = request.getParameter("edition");
        String quantityText = request.getParameter("quantity");


        if (title == null || title.trim().isEmpty()
                || author == null || author.trim().isEmpty()
                || quantityText == null || quantityText.trim().isEmpty()) {

            request.setAttribute("error", "Title, author, and quantity are required.");
            request.getRequestDispatcher("/admin/add-book.jsp")
                   .forward(request, response);
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityText.trim());

            if (quantity < 0) {
                request.setAttribute("error", "Quantity cannot be negative.");
                request.getRequestDispatcher("/admin/add-book.jsp")
                       .forward(request, response);
                return;
            }

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Enter a valid whole number for quantity.");
            request.getRequestDispatcher("/admin/add-book.jsp")
                   .forward(request, response);
            return;
        }

        Book book = new Book();
        book.setTitle(title.trim());
        book.setAuthor(author.trim());
        book.setEdition(edition == null ? "" : edition.trim());
        book.setQuantity(quantity);

        try {
        	
        	// this is the added method we are calling from the bookDAO  to add the book by the admin
            boolean added = bookDAO.addBook(book);

            if (added) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/add-book?success=1");
            } else {
                request.setAttribute("error", "The book could not be added.");
                request.getRequestDispatcher("/admin/add-book.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {
            getServletContext().log("Failed to add book", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error", "A database error occurred. Please try again.");
            request.getRequestDispatcher("/admin/add-book.jsp")
                   .forward(request, response);
        }
    }
}