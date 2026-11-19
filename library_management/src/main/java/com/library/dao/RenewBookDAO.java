package com.library.dao;

import com.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RenewBookDAO {

    public boolean renewBook(long issueId, long studentId)
            throws SQLException {

        String sql =
                "UPDATE book_issues "
              + "SET due_date = DATE_ADD(due_date, INTERVAL 14 DAY), "
              + "renewal_count = renewal_count + 1 "
              + "WHERE id = ? "
              + "AND student_id = ? "
              + "AND status = 'ISSUED' "
              + "AND due_date >= CURRENT_DATE "
              + "AND renewal_count < 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, issueId);
            ps.setLong(2, studentId);

            return ps.executeUpdate() == 1;
        }
    }
}