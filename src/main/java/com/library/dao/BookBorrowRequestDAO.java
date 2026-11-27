package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.model.BookBorrowRequest;
import com.library.util.DBConnection;

public class BookBorrowRequestDAO {

    // 1. Submit a borrowing request
    public boolean submitRequest(long bookId, long studentId)
            throws SQLException {

        String sql =
            "INSERT INTO book_borrow_requests (book_id, student_id) "
          + "SELECT b.id, ? "
          + "FROM books b "
          + "WHERE b.id = ? "
          + "AND b.available_quantity > 0 "
          + "AND NOT EXISTS ( "
          + "    SELECT 1 FROM book_borrow_requests r "
          + "    WHERE r.book_id = b.id "
          + "    AND r.student_id = ? "
          + "    AND r.status = 'PENDING' "
          + ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, studentId);
            ps.setLong(2, bookId);
            ps.setLong(3, studentId);

            return ps.executeUpdate() == 1;
        }
    }

    // 2. Fetch all borrowing requests (Admin)
    public List<BookBorrowRequest> getAllRequests()
            throws SQLException {

        List<BookBorrowRequest> requests = new ArrayList<>();

        String sql =
            "SELECT r.id, r.book_id, r.student_id, "
          + "r.request_date, r.status, "
          + "b.title AS book_title, "
          + "u.name AS student_name, "
          + "u.membership_no "
          + "FROM book_borrow_requests r "
          + "JOIN books b ON r.book_id = b.id "
          + "JOIN users u ON r.student_id = u.id "
          + "ORDER BY r.request_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BookBorrowRequest request =
                    new BookBorrowRequest();

                request.setId(rs.getLong("id"));
                request.setBookId(rs.getLong("book_id"));
                request.setStudentId(rs.getLong("student_id"));
                request.setRequestDate(
                    rs.getTimestamp("request_date"));
                request.setStatus(rs.getString("status"));

                request.setBookTitle(
                    rs.getString("book_title"));

                request.setStudentName(
                    rs.getString("student_name"));

                request.setMembershipNo(
                    rs.getString("membership_no"));

                requests.add(request);
            }
        }

        return requests;
    }

    // 3. Fetch requests belonging to a specific Student
    public List<BookBorrowRequest> getRequestsByStudentId(
            long studentId) throws SQLException {

        List<BookBorrowRequest> requests = new ArrayList<>();

        String sql =
            "SELECT r.id, r.book_id, r.student_id, "
          + "r.request_date, r.status, "
          + "b.title AS book_title "
          + "FROM book_borrow_requests r "
          + "JOIN books b ON r.book_id = b.id "
          + "WHERE r.student_id = ? "
          + "ORDER BY r.request_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    BookBorrowRequest request =
                        new BookBorrowRequest();

                    request.setId(rs.getLong("id"));
                    request.setBookId(rs.getLong("book_id"));
                    request.setStudentId(
                        rs.getLong("student_id"));

                    request.setRequestDate(
                        rs.getTimestamp("request_date"));

                    request.setStatus(
                        rs.getString("status"));

                    request.setBookTitle(
                        rs.getString("book_title"));

                    requests.add(request);
                }
            }
        }

        return requests;
    }

    // 4. Check whether a Student already has a pending request
    public boolean hasPendingRequest(long bookId, long studentId)
            throws SQLException {

        String sql =
            "SELECT id "
          + "FROM book_borrow_requests "
          + "WHERE book_id = ? "
          + "AND student_id = ? "
          + "AND status = 'PENDING' "
          + "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, bookId);
            ps.setLong(2, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    
    
    
    
    

public String approveRequest(long requestId) throws SQLException {

    String result = "ERROR";

    String selectSql =
        "SELECT book_id, student_id, status " +
        "FROM book_borrow_requests " +
        "WHERE id = ? FOR UPDATE";

    String updateBookSql =
        "UPDATE books " +
        "SET available_quantity = available_quantity - 1 " +
        "WHERE id = ? AND available_quantity > 0";

    String issueSql =
        "INSERT INTO book_issues " +
        "(book_id, student_id, issue_date, due_date, status) " +
        "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'ISSUED')";

    String updateRequestSql =
        "UPDATE book_borrow_requests " +
        "SET status = 'APPROVED' " +
        "WHERE id = ? AND status = 'PENDING'";

    try (Connection con = DBConnection.getConnection()) {

        con.setAutoCommit(false);

        try {

            long bookId;
            long studentId;
            String status;

            // 1. Lock and retrieve the request
            try (PreparedStatement ps =
                     con.prepareStatement(selectSql)) {

                ps.setLong(1, requestId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        return "NOT_FOUND";
                    }

                    bookId = rs.getLong("book_id");
                    studentId = rs.getLong("student_id");
                    status = rs.getString("status");
                }
            }

            // 2. Check whether request is still pending
            if (!"PENDING".equals(status)) {
                con.rollback();
                return "ALREADY_PROCESSED";
            }

            // 3. Decrease available book quantity
            try (PreparedStatement ps =
                     con.prepareStatement(updateBookSql)) {

                ps.setLong(1, bookId);

                int rows = ps.executeUpdate();

                if (rows != 1) {
                    con.rollback();
                    return "UNAVAILABLE";
                }
            }

            // 4. Create actual book issue record
            try (PreparedStatement ps =
                     con.prepareStatement(issueSql)) {

                ps.setLong(1, bookId);
                ps.setLong(2, studentId);

                int rows = ps.executeUpdate();

                if (rows != 1) {
                    throw new SQLException(
                        "Could not create book issue record."
                    );
                }
            }

            // 5. Update request status
            try (PreparedStatement ps =
                     con.prepareStatement(updateRequestSql)) {

                ps.setLong(1, requestId);

                int rows = ps.executeUpdate();

                if (rows != 1) {
                    throw new SQLException(
                        "Could not update borrow request status."
                    );
                }
            }

            // 6. Commit transaction
            con.commit();

            result = "APPROVED";

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {

            con.setAutoCommit(true);
        }
    }

    return result;
}



public String rejectRequest(long requestId) throws SQLException {

    String sql =
        "UPDATE book_borrow_requests " +
        "SET status = 'REJECTED' " +
        "WHERE id = ? AND status = 'PENDING'";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setLong(1, requestId);

        int rows = ps.executeUpdate();

        if (rows == 1) {
            return "REJECTED";
        }

        // Check whether the request exists
        String checkSql =
            "SELECT status FROM book_borrow_requests WHERE id = ?";

        try (PreparedStatement check =
                 con.prepareStatement(checkSql)) {

            check.setLong(1, requestId);

            try (ResultSet rs = check.executeQuery()) {

                if (!rs.next()) {
                    return "NOT_FOUND";
                }

                return "ALREADY_PROCESSED";
            }
        }
    }
}

}