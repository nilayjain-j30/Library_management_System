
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

@WebServlet("/verify-otp")
public class VerifyOTPServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private PasswordResetDAO passwordResetDAO;

    @Override
    public void init() throws ServletException {
        passwordResetDAO = new PasswordResetDAO();
    }

    // Display OTP verification page
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("resetEmail") == null) {

            response.sendRedirect(
                request.getContextPath() + "/forgot-password");

            return;
        }

        request.getRequestDispatcher("/verify-otp.jsp")
               .forward(request, response);
    }

    // Verify submitted OTP
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("resetEmail") == null) {

            response.sendRedirect(
                request.getContextPath() + "/forgot-password");

            return;
        }

        String email = (String) session.getAttribute("resetEmail");
        String otp = request.getParameter("otp");

        if (otp == null || !otp.matches("\\d{6}")) {

            request.setAttribute(
                "error", "Please enter a valid six-digit OTP.");

            request.getRequestDispatcher("/verify-otp.jsp")
                   .forward(request, response);

            return;
        }

        try {

            boolean verified =
                passwordResetDAO.verifyOTP(email, otp);

            if (verified) {

                // Remember that this session passed OTP verification.
                session.setAttribute("otpVerified", Boolean.TRUE);

                response.sendRedirect(
                    request.getContextPath() + "/reset-password");

            } else {

                request.setAttribute(
                    "error",
                    "Invalid or expired OTP. Please try again.");

                request.getRequestDispatcher("/verify-otp.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to verify OTP.", e);
        }
    }
}
