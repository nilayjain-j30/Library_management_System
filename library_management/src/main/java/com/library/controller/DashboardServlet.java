package com.library.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = {
        "/admin/dashboard",
        "/student/dashboard"
})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("role");
        String path = request.getServletPath();

        if ("/admin/dashboard".equals(path)) {
            if (!"ADMIN".equals(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to access the admin dashboard.");
                return;
            }

            request.getRequestDispatcher("/admin/dashboard.jsp")
                   .forward(request, response);

        } else if ("/student/dashboard".equals(path)) {
            if (!"STUDENT".equals(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to access the student dashboard.");
                return;
            }

            request.getRequestDispatcher("/student/dashboard.jsp")
                   .forward(request, response);
        }
    }
}