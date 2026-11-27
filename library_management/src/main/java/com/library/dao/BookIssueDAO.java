package com.library.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import com.library.util.DBConnection;

public class BookIssueDAO {

    public boolean borrowBook(long bookId, long studentId)
            throws SQLException {

        String reduceQuantitySql =
                "UPDATE books "
              + "SET available_quantity = available_quantity - 1 "
              + "WHERE id = ? AND available_quantity > 0";

        String insertIssueSql =
                "INSERT INTO book_issues "
              + "(book_id, student_id, issue_date, due_date, status) "
              + "VALUES (?, ?, ?, ?, 'ISSUED')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
               
                try (PreparedStatement ps =
                        con.prepareStatement(reduceQuantitySql)) {

                    ps.setLong(1, bookId);

                    int updatedRows = ps.executeUpdate();

                    if (updatedRows != 1) {
                        con.rollback();
                        return false;
                    }
                }

              
                LocalDate issueDate = LocalDate.now();
                LocalDate dueDate = issueDate.plusDays(14);

                try (PreparedStatement ps =
                        con.prepareStatement(insertIssueSql)) {

                    ps.setLong(1, bookId);
                    ps.setLong(2, studentId);
                    ps.setDate(3, Date.valueOf(issueDate));
                    ps.setDate(4, Date.valueOf(dueDate));

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;

            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignored) {
                    
                }
            }
        }
    }
}