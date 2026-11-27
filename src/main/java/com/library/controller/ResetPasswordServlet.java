
package com.library.controller;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.PasswordResetDAO;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private PasswordResetDAO passwordResetDAO;

    @Override
    public void init() {
        passwordResetDAO = new PasswordResetDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("resetEmail") == null
                || !Boolean.TRUE.equals(
                    session.getAttribute("otpVerified"))) {

            response.sendRedirect(
                request.getContextPath() + "/forgot-password");
            return;
        }

        request.getRequestDispatcher("/reset-password.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("resetEmail") == null
                || !Boolean.TRUE.equals(
                    session.getAttribute("otpVerified"))) {

            response.sendRedirect(
                request.getContextPath() + "/forgot-password");
            return;
        }

        String email = (String) session.getAttribute("resetEmail");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (newPassword == null || confirmPassword == null
                || newPassword.length() < 8
                || !newPassword.matches(".*[^a-zA-Z0-9].*")) {

            request.setAttribute("error",
                "Password must be at least 8 characters and contain a special character.");

            request.getRequestDispatcher("/reset-password.jsp")
                   .forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error",
                "Passwords do not match.");

            request.getRequestDispatcher("/reset-password.jsp")
                   .forward(request, response);
            return;
        }

        String passwordHash =
            BCrypt.hashpw(newPassword, BCrypt.gensalt(12));
        
        
        boolean updated;

        try {
            updated = passwordResetDAO.resetPassword(email, passwordHash);

        } catch (SQLException e) {
            e.printStackTrace();

            request.setAttribute("error",
                    "Unable to reset password. Please try again.");

            request.getRequestDispatcher("/reset-password.jsp")
                   .forward(request, response);
            return;
        }

       // boolean updated =
         //   passwordResetDAO.resetPassword(email, passwordHash);

        if (updated) {
            session.removeAttribute("resetEmail");
            session.removeAttribute("otpVerified");

            response.sendRedirect(
                request.getContextPath() + "/login?passwordReset=1");
        } else {
            request.setAttribute("error",
                "Password reset failed. Please request a new OTP.");

            request.getRequestDispatcher("/reset-password.jsp")
                   .forward(request, response);
        }
    }
}
