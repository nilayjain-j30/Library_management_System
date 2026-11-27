package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.util.DBConnection;

public class ReturnBookDAO {

    public boolean returnBook(long issueId, long studentId)
            throws SQLException {

        String findIssueSql =
                "SELECT book_id FROM book_issues "
              + "WHERE id = ? AND student_id = ? "
              + "AND status = 'ISSUED' FOR UPDATE";

        String updateIssueSql =
                "UPDATE book_issues "
              + "SET return_date = CURRENT_DATE, status = 'RETURNED' "
              + "WHERE id = ? AND student_id = ? "
              + "AND status = 'ISSUED'";

        String updateBookSql =
                "UPDATE books "
              + "SET available_quantity = available_quantity + 1 "
              + "WHERE id = ? AND available_quantity < quantity";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                long bookId;

                // Lock the issue record and verify ownership.
                try (PreparedStatement ps =
                        con.prepareStatement(findIssueSql)) {

                    ps.setLong(1, issueId);
                    ps.setLong(2, studentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookId = rs.getLong("book_id");
                    }
                }

                // Mark this issue as returned.
                try (PreparedStatement ps =
                        con.prepareStatement(updateIssueSql)) {

                    ps.setLong(1, issueId);
                    ps.setLong(2, studentId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(updateBookSql)) {

                    ps.setLong(1, bookId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Could not update book availability."
                        );
                    }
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