package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.ReturnBookDAO;

@WebServlet("/student/return-book")
public class ReturnBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ReturnBookDAO returnBookDAO;

    @Override
    public void init() {
        returnBookDAO = new ReturnBookDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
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
                "Only students can return books."
            );
            return;
        }

        String issueIdValue = request.getParameter("issueId");

        long issueId;

        try {
            if (issueIdValue == null || issueIdValue.trim().isEmpty()) {
                throw new NumberFormatException();
            }

            issueId = Long.parseLong(issueIdValue);

            if (issueId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(
                request.getContextPath()
                + "/student/my-books?result=invalid"
            );
            return;
        }

        long studentId =
                ((Number) session.getAttribute("userId")).longValue();

        try {
            boolean success =
                    returnBookDAO.returnBook(issueId, studentId);

            if (success) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/student/my-books?result=returned"
                );
            } else {
                response.sendRedirect(
                    request.getContextPath()
                    + "/student/my-books?result=notReturned"
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to return the book. Please try again.", e
            );
        }
    }
}