
package com.library.controller;

import com.library.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.regex.Pattern;

@WebServlet("/student/register")
public class StudentRegistrationServlet extends HttpServlet {
	

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern SPECIAL_CHAR_PATTERN =
            Pattern.compile(".*[^A-Za-z0-9].*");

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/student/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (name == null || email == null || password == null) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher(
                    "/student/register.jsp"
            ).forward(request, response);
            return;
        }

        name = name.trim();
        email = email.trim().toLowerCase();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "All fields are required.");
            request.getRequestDispatcher(
                    "/student/register.jsp"
            ).forward(request, response);
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            request.setAttribute("error", "Please enter a valid email address.");
            request.getRequestDispatcher(
                    "/student/register.jsp"
            ).forward(request, response);
            return;
        }

        if (password.length() < 8
                || !SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            request.setAttribute(
                    "error",
                    "Password must contain at least 8 characters "
                    + "and one special character."
            );
            request.getRequestDispatcher(
                    "/student/register.jsp"
            ).forward(request, response);
            return;
        }

        String membershipNo = generateMembershipNumber();
        String passwordHash = BCrypt.hashpw(
                password, BCrypt.gensalt(12)
        );

        String sql = "INSERT INTO users "
                + "(membership_no, name, email, role, password_hash) "
                + "VALUES (?, ?, ?, 'STUDENT', ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, membershipNo);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, passwordHash);

            ps.executeUpdate();

            request.setAttribute("membershipNo", membershipNo);
            request.getRequestDispatcher(
                    "/student/register-success.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                request.setAttribute(
                        "error",
                        "This email address is already registered."
                );
                request.getRequestDispatcher(
                        "/student/register.jsp"
                ).forward(request, response);
            } else {
                getServletContext().log(
                        "Student registration failed.", e
                );
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Registration failed. Please try again later."
                );
            }
        }
    }

    private String generateMembershipNumber() {
        return "STU-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }
}
