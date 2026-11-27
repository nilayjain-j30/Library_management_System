
package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.BookBorrowRequestDAO;

@WebServlet("/admin/approve-borrow-request")
public class ApproveBorrowRequestServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookBorrowRequestDAO requestDAO;

    @Override
    public void init() throws ServletException {
        requestDAO = new BookBorrowRequestDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Check Admin session
        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Check Admin role
        String role = (String) session.getAttribute("role");

        if (!"ADMIN".equals(role)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN
            );
            return;
        }

        // Read request ID
        String requestIdParam = request.getParameter("requestId");

        long requestId;

        try {

            if (requestIdParam == null ||
                requestIdParam.trim().isEmpty()) {

                throw new NumberFormatException();
            }

            requestId = Long.parseLong(requestIdParam);

            if (requestId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            response.sendRedirect(
                request.getContextPath() +
                "/admin/borrow-requests?result=invalid"
            );
            return;
        }

        // Approve the request
        try {

            String result = requestDAO.approveRequest(requestId);

            response.sendRedirect(
                request.getContextPath() +
                "/admin/borrow-requests?result=" +
                result.toLowerCase()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            response.sendRedirect(
                request.getContextPath() +
                "/admin/borrow-requests?result=error"
            );
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendError(
            HttpServletResponse.SC_METHOD_NOT_ALLOWED
        );
    }
}
