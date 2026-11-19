package com.library.controller;

import com.library.dao.RenewBookDAO;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/student/renew-book")
public class RenewBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private RenewBookDAO renewBookDAO;

    @Override
    public void init() throws ServletException {
        renewBookDAO = new RenewBookDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("userId") == null
                || !"STUDENT".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        long studentId =
                ((Number) session.getAttribute("userId")).longValue();

        long issueId;

        try {
            issueId = Long.parseLong(request.getParameter("issueId"));

            if (issueId <= 0) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/student/my-books?result=invalid");
                return;
            }

        } catch (NumberFormatException | NullPointerException e) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/student/my-books?result=invalid");
            return;
        }

        try {
            boolean renewed =
                    renewBookDAO.renewBook(issueId, studentId);

            if (renewed) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/student/my-books?result=renewed");
            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/student/my-books?result=notRenewed");
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to renew the book.", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendError(
                HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Please renew books using the Renew Book button.");
    }
}