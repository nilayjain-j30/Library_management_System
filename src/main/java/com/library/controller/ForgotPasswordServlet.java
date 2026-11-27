
package com.library.controller;

import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.library.dao.PasswordResetDAO;
import com.library.util.EmailUtil;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(ForgotPasswordServlet.class.getName());

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordResetDAO passwordResetDAO;

    @Override
    public void init() throws ServletException {
        passwordResetDAO = new PasswordResetDAO();
    }

    // Display Forgot Password page
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/forgot-password.jsp")
               .forward(request, response);
    }

    // Process email submission
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");

        if (email == null || email.trim().isEmpty()
                || !email.trim().matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            request.setAttribute(
                "error", "Please enter a valid email address.");

            request.getRequestDispatcher("/forgot-password.jsp")
                   .forward(request, response);

            return;
        }

        email = email.trim();

        HttpSession session = request.getSession();
        
        session.removeAttribute("otpVerified");

        // Keep the email for the next OTP verification step.
        session.setAttribute("resetEmail", email);

        try {

            Long userId = passwordResetDAO.getUserIdByEmail(email);

            if (userId != null) {

                // Generate a secure six-digit OTP.
                String otp = String.format(
                    "%06d", RANDOM.nextInt(1_000_000));

                // Save the hashed OTP in the database.
                boolean saved =
                    passwordResetDAO.saveOTP(userId, otp);

                if (saved) {
                    // Send OTP through Gmail SMTP.
                    EmailUtil.sendOTP(email, otp);
                }
            }

            // Same response whether the email exists or not.
            session.setAttribute(
                "resetMessage",
                "If an account exists with this email, "
                + "an OTP will be sent shortly.");

            response.sendRedirect(
                request.getContextPath() + "/verify-otp.jsp");

        } catch (SQLException e) {

            LOGGER.log(
                Level.SEVERE,
                "Database error during password reset request",
                e
            );

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to process your request. Please try again later.");

        } catch (Exception e) {

            LOGGER.log(
                Level.SEVERE,
                "Email sending failed during password reset",
                e
            );

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to process your request. Please try again later.");
        }
    }
}
