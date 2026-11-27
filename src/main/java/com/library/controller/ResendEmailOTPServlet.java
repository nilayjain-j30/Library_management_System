
package com.library.controller;

import com.library.dao.EmailVerificationDAO;
import com.library.util.DBConnection;
import com.library.util.EmailUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/resend-email-otp")
public class ResendEmailOTPServlet extends HttpServlet {

    private static final SecureRandom RANDOM = new SecureRandom();

    private EmailVerificationDAO emailVerificationDAO;

    @Override
    public void init() {
        emailVerificationDAO = new EmailVerificationDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("emailVerificationUserId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/student/register");
            return;
        }

        Long userId = (Long) session.getAttribute(
                "emailVerificationUserId");

        String email = null;

        // Confirm the account still exists and is unverified.
        String sql =
                "SELECT email FROM users "
              + "WHERE id = ? "
              + "AND role = 'STUDENT' "
              + "AND email_verified = FALSE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    email = rs.getString("email");
                }
            }

        } catch (Exception e) {

            getServletContext().log(
                    "Unable to retrieve student email.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        if (email == null) {
            response.sendRedirect(
                    request.getContextPath() + "/student/register");
            return;
        }

        // Check the 60-second cooldown.
        if (!emailVerificationDAO.canResendOTP(userId)) {

            request.setAttribute(
                    "error",
                    "Please wait 60 seconds before requesting another OTP."
            );

            request.getRequestDispatcher(
                    "/email-verification.jsp"
            ).forward(request, response);
            return;
        }

        // Generate a new six-digit OTP.
        String otp = String.format(
                "%06d", RANDOM.nextInt(1_000_000));

        // Save the new OTP hash.
        boolean saved = emailVerificationDAO.saveOTP(userId, otp);

        if (!saved) {

            request.setAttribute(
                    "error",
                    "Unable to generate a new OTP. Please try again later."
            );

            request.getRequestDispatcher(
                    "/email-verification.jsp"
            ).forward(request, response);
            return;
        }

        // Send the new OTP.
        try {

            EmailUtil.sendOTP(email, otp);

            request.setAttribute(
                    "message",
                    "A new OTP has been sent to your registered email."
            );

        } catch (Exception e) {

            getServletContext().log(
                    "Unable to resend verification OTP.", e);

            request.setAttribute(
                    "error",
                    "Unable to send OTP. Please wait 60 seconds and try again."
            );
        }

        request.getRequestDispatcher(
                "/email-verification.jsp"
        ).forward(request, response);
    }
}
