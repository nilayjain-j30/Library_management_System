package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.AdminIssuedBooksDAO;

@WebServlet("/admin/issued-books")
public class AdminIssuedBooksServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private AdminIssuedBooksDAO issuedBooksDAO;

    @Override
    public void init() {
        issuedBooksDAO = new AdminIssuedBooksDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only administrators can access this page.");
            return;
        }

        try {
            request.setAttribute(
                    "issuedBooks",
                    issuedBooksDAO.getAllIssuedBooks()
            );

            request.getRequestDispatcher(
                    "/admin/issued-books.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to retrieve issued books.", e);
        }
    }
}