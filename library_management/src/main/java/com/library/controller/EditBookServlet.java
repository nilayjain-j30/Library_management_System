package com.library.controller;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.util.DBConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/edit-book")
public class EditBookServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idText = request.getParameter("id");

        try {
            long id = Long.parseLong(idText);

            Book book = findBookById(id);

            if (book == null) {
                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Book not found.");
                return;
            }

            request.setAttribute("book", book);

            request.getRequestDispatcher("/admin/edit-book.jsp")
                   .forward(request, response);

        } catch (NumberFormatException | SQLException e) {
            if (e instanceof SQLException) {
                getServletContext().log("Unable to load book", e);
                response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load the book.");
            } else {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid book ID.");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            long id = Long.parseLong(request.getParameter("id"));

            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String edition = request.getParameter("edition");
            String quantityText = request.getParameter("quantity");

            if (title == null || title.trim().isEmpty()
                    || author == null || author.trim().isEmpty()
                    || quantityText == null
                    || quantityText.trim().isEmpty()) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Title, author, and quantity are required.");
                return;
            }

            int quantity = Integer.parseInt(quantityText.trim());

            if (quantity < 0) {
                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Quantity cannot be negative.");
                return;
            }

            Book book = new Book();
            book.setId(id);
            book.setTitle(title.trim());
            book.setAuthor(author.trim());
            book.setEdition(edition == null ? "" : edition.trim());
            book.setQuantity(quantity);

            boolean updated = bookDAO.updateBook(book);

            if (updated) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/books?updated=1");
            } else {
                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Book not found or quantity cannot be reduced below issued copies.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid book ID or quantity.");
        } catch (SQLException e) {
            getServletContext().log("Unable to update book", e);
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to update the book.");
        }
    }

    private Book findBookById(long id) throws SQLException {

        String sql = "SELECT id, title, author, edition, "
                   + "quantity, available_quantity "
                   + "FROM books WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Book book = new Book();

                    book.setId(rs.getLong("id"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setEdition(rs.getString("edition"));
                    book.setQuantity(rs.getInt("quantity"));
                    book.setAvailableQuantity(
                        rs.getInt("available_quantity"));

                    return book;
                }
            }
        }

        return null;
    }
}