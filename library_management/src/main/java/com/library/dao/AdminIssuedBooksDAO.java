package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.model.AdminIssuedBook;
import com.library.util.DBConnection;

public class AdminIssuedBooksDAO {

    public List<AdminIssuedBook> getAllIssuedBooks()
            throws SQLException {

        List<AdminIssuedBook> issuedBooks = new ArrayList<>();

        String sql =
                "SELECT bi.id AS issue_id, "
              + "b.title AS book_title, "
              + "u.name AS student_name, "
              + "u.membership_no, "
              + "bi.issue_date, "
              + "bi.due_date, "
              + "bi.return_date, "
              + "CASE "
              + "WHEN bi.status = 'ISSUED' "
              + "AND bi.due_date < CURRENT_DATE "
              + "THEN 'OVERDUE' "
              + "ELSE bi.status "
              + "END AS display_status "
              + "FROM book_issues bi "
              + "JOIN books b ON bi.book_id = b.id "
              + "JOIN users u ON bi.student_id = u.id "
              + "WHERE u.role = 'STUDENT' "
              + "ORDER BY bi.issue_date DESC, bi.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                AdminIssuedBook book = new AdminIssuedBook();

                book.setIssueId(rs.getLong("issue_id"));
                book.setBookTitle(rs.getString("book_title"));
                book.setStudentName(rs.getString("student_name"));
                book.setMembershipNo(rs.getString("membership_no"));

                book.setIssueDate(rs.getDate("issue_date"));
                book.setDueDate(rs.getDate("due_date"));
                book.setReturnDate(rs.getDate("return_date"));

                book.setStatus(rs.getString("display_status"));

                issuedBooks.add(book);
            }
        }

        return issuedBooks;
    }
}