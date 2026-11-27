
package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.BookBorrowRequestDAO;
import com.library.model.BookBorrowRequest;

@WebServlet("/admin/borrow-requests")
public class AdminBorrowRequestsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookBorrowRequestDAO requestDAO;

    @Override
    public void init() throws ServletException {
        requestDAO = new BookBorrowRequestDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Check whether the user is logged in
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Check Admin role
        String role = (String) session.getAttribute("role");

        if (!"ADMIN".equals(role)) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Fetch all borrow requests
        try {

            List<BookBorrowRequest> requests =
                    requestDAO.getAllRequests();

            request.setAttribute("requests", requests);

        } catch (SQLException e) {

            e.printStackTrace();

            request.setAttribute(
                "requests",
                new ArrayList<BookBorrowRequest>()
            );

            request.setAttribute(
                "errorMessage",
                "Unable to load book borrow requests."
            );
        }

        // Open Admin borrow requests JSP
        request.getRequestDispatcher(
            "/admin/borrow-requests.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.sendError(
            HttpServletResponse.SC_METHOD_NOT_ALLOWED
        );
    }
}
