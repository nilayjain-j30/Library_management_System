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

@WebServlet("/test-books")
public class BookTestServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try {
        	
            List<Book> books = bookDAO.getAllBooks();

            if (books.isEmpty()) {
                Book book = new Book();
                book.setTitle("Java Programming");
                book.setAuthor("James Gosling");
                book.setEdition("Second Edition");
                book.setQuantity(10);

                bookDAO.addBook(book);

                books = bookDAO.getAllBooks();
            }

            response.getWriter().println("<html><body>");
            response.getWriter().println("<h2>Books in Library</h2>");
            response.getWriter().println(
                    "<table border='1' cellpadding='8'>");
            response.getWriter().println(
                    "<tr><th>ID</th><th>Title</th><th>Author</th>"
                    + "<th>Edition</th><th>Quantity</th>"
                    + "<th>Available</th></tr>");

            for (Book book : books) {
                response.getWriter().println("<tr>");
                response.getWriter().println(
                        "<td>" + book.getId() + "</td>");
                response.getWriter().println(
                        "<td>" + book.getTitle() + "</td>");
                response.getWriter().println(
                        "<td>" + book.getAuthor() + "</td>");
                response.getWriter().println(
                        "<td>" + book.getEdition() + "</td>");
                response.getWriter().println(
                        "<td>" + book.getQuantity() + "</td>");
                response.getWriter().println(
                        "<td>" + book.getAvailableQuantity() + "</td>");
                response.getWriter().println("</tr>");
            }

            response.getWriter().println("</table>");
            response.getWriter().println("</body></html>");

        } catch (SQLException e) {
            getServletContext().log("Book DAO test failed", e);
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                    "Book test failed. Check the Eclipse Console.");
        }
    }
}