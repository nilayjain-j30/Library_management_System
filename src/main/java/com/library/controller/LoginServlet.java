
package com.library.controller;

import com.library.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("userId") != null) {
            redirectByRole(request, response,
                    (String) session.getAttribute("role"));
            return;
        }

        request.getRequestDispatcher("/login.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String membershipNo = request.getParameter("membershipNo");
        String password = request.getParameter("password");

        if (membershipNo == null || password == null
                || membershipNo.trim().isEmpty()
                || password.isEmpty()) {

            request.setAttribute("error",
                    "Enter your membership number and password.");

            request.getRequestDispatcher("/login.jsp")
                   .forward(request, response);
            return;
        }

        String sql =
                "SELECT id, membership_no, name, role, password_hash, "
              + "email_verified "
              + "FROM users WHERE membership_no = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, membershipNo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()
                        || !BCrypt.checkpw(
                                password, rs.getString("password_hash"))) {

                    request.setAttribute("error",
                            "Invalid membership number or password.");

                    request.getRequestDispatcher("/login.jsp")
                           .forward(request, response);
                    return;
                }

                String role = rs.getString("role");

                if (!"ADMIN".equals(role) && !"STUDENT".equals(role)) {
                    response.sendError(
                            HttpServletResponse.SC_FORBIDDEN);
                    return;
                }

                // Check email verification only for students.
                boolean emailVerified =
                        rs.getBoolean("email_verified");

                if ("STUDENT".equals(role) && !emailVerified) {

                    request.setAttribute(
                            "error",
                            "Please verify your email before logging in."
                    );

                    request.getRequestDispatcher("/login.jsp")
                           .forward(request, response);
                    return;
                }

                // Create session after successful authentication.
                HttpSession session = request.getSession(true);
                request.changeSessionId();

                session.setAttribute("userId", rs.getLong("id"));
                session.setAttribute(
                        "membershipNo", rs.getString("membership_no"));
                session.setAttribute("name", rs.getString("name"));
                session.setAttribute("role", role);

                redirectByRole(request, response, role);
            }

        } catch (SQLException e) {

            getServletContext().log(
                    "Login failed due to a database error.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to log in right now. Please try again later.");
        }
    }

    private void redirectByRole(HttpServletRequest request,
                                HttpServletResponse response,
                                String role)
            throws IOException {

        String contextPath = request.getContextPath();

        if ("ADMIN".equals(role)) {
            response.sendRedirect(contextPath + "/admin/dashboard");

        } else if ("STUDENT".equals(role)) {
            response.sendRedirect(contextPath + "/student/dashboard");

        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}
