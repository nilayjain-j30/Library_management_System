
package com.library.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.library.util.DBConnection;

@WebServlet("/test-db")
public class DatabaseTestServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

            response.getWriter().println(
                    "SUCCESS: Connected to MySQL!"
            );

            response.getWriter().println(
                    "Database: " + con.getCatalog()
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Database connection failed", e
            );

            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().println(
                    "Database connection failed. "
                    + "Check the Eclipse console for details."
            );
        }
    }
}