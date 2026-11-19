package com.library.controller;

import com.library.dao.BookDAO;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/admin/delete-book")
public class DeleteBookServlet extends HttpServlet {

    private final BookDAO bookDAO = new BookDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String idText = request.getParameter("id");

        try {
            long id = Long.parseLong(idText);

            boolean deleted = bookDAO.deleteBook(id);

            String result = deleted ? "deleted" : "notDeleted";

            response.sendRedirect(
                request.getContextPath()
                + "/admin/books?result=" + result);

        } catch (NumberFormatException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid book ID.");
        } catch (SQLException e) {
            getServletContext().log("Unable to delete book", e);
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to delete the book.");
        }
    }
}