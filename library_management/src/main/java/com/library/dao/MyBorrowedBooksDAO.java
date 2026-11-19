package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.library.model.BookIssue;
import com.library.util.DBConnection;

public class MyBorrowedBooksDAO {

    public List<BookIssue> getBooksByStudentId(long studentId)
            throws SQLException {

        List<BookIssue> issues = new ArrayList<>();

//        String sql =
//                "SELECT bi.id, b.title, b.author, b.edition, "
//              + "bi.issue_date, bi.due_date, bi.return_date, bi.status "
//              + "FROM book_issues bi "
//              + "JOIN books b ON bi.book_id = b.id "
//              + "WHERE bi.student_id = ? "
//              + "ORDER BY bi.issue_date DESC, bi.id DESC";
        
        
        String sql =
                "SELECT bi.id, b.title, b.author, b.edition, "
              + "bi.issue_date, bi.due_date, bi.return_date, "
              + "bi.status, bi.renewal_count "
              + "FROM book_issues bi "
              + "JOIN books b ON bi.book_id = b.id "
              + "WHERE bi.student_id = ? "
              + "ORDER BY bi.issue_date DESC, bi.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    BookIssue issue = new BookIssue();

                    issue.setId(rs.getLong("id"));
                    issue.setBookTitle(rs.getString("title"));
                    issue.setAuthor(rs.getString("author"));
                    issue.setEdition(rs.getString("edition"));
                    issue.setIssueDate(rs.getDate("issue_date"));
                    issue.setDueDate(rs.getDate("due_date"));
                    issue.setReturnDate(rs.getDate("return_date"));
                    issue.setStatus(rs.getString("status"));
                    issue.setRenewalCount(rs.getInt("renewal_count"));

                    // i am calculateing remaining days for books still issued by the user.
                    if ("ISSUED".equals(issue.getStatus())
                            && issue.getDueDate() != null) {

                        LocalDate today = LocalDate.now();
                        LocalDate dueDate =
                                issue.getDueDate().toLocalDate();

                        long days = ChronoUnit.DAYS.between(
                                today, dueDate);

                        issue.setDaysRemaining(days);

                    } else {
                        issue.setDaysRemaining(0);
                    }

                    issues.add(issue);
                }
            }
        }

        return issues;
    }
}