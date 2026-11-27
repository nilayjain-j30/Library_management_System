
package com.library.controller;

import com.library.dao.EmailVerificationDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/verify-email")
public class EmailVerificationServlet extends HttpServlet {

    private EmailVerificationDAO emailVerificationDAO;

    @Override
    public void init() {
        emailVerificationDAO = new EmailVerificationDAO();
    }

    // Display OTP verification page.
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("emailVerificationUserId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/student/register");
            return;
        }

        request.getRequestDispatcher(
                "/email-verification.jsp"
        ).forward(request, response);
    }

    // Verify the OTP submitted by the student.
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("emailVerificationUserId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/student/register");
            return;
        }

        Long userId = (Long) session.getAttribute(
                "emailVerificationUserId");

        String otp = request.getParameter("otp");

        if (otp == null || !otp.matches("\\d{6}")) {

            request.setAttribute(
                    "error",
                    "Please enter a valid six-digit OTP."
            );

            request.getRequestDispatcher(
                    "/email-verification.jsp"
            ).forward(request, response);
            return;
        }

        // Step 1: Verify the OTP.
        boolean verified =
                emailVerificationDAO.verifyOTP(userId, otp);

        if (!verified) {

            request.setAttribute(
                    "error",
                    "Invalid or expired OTP. Please try again."
            );

            request.getRequestDispatcher(
                    "/email-verification.jsp"
            ).forward(request, response);
            return;
        }

        // Step 2: Mark the student's email as verified.
        boolean emailUpdated =
                emailVerificationDAO.markEmailVerified(userId);

        if (!emailUpdated) {

            request.setAttribute(
                    "error",
                    "Email verification could not be completed. "
                    + "Please contact the administrator."
            );

            request.getRequestDispatcher(
                    "/email-verification.jsp"
            ).forward(request, response);
            return;
        }

        // Step 3: Get membership number before clearing session data.
        String membershipNo = (String) session.getAttribute(
                "membershipNo");

        session.removeAttribute("emailVerificationUserId");
        session.removeAttribute("emailVerificationEmail");
        session.removeAttribute("membershipNo");

        // Step 4: Display registration success.
        request.setAttribute("membershipNo", membershipNo);

        request.getRequestDispatcher(
                "/student/register-success.jsp"
        ).forward(request, response);
    }
}
