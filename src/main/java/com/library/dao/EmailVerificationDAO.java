
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

public class EmailVerificationDAO {

    // Save a new OTP and invalidate previous unused OTPs.
    public boolean saveOTP(long userId, String otp) {

        String invalidateSQL =
            "UPDATE email_verification_tokens "
          + "SET used_at = CURRENT_TIMESTAMP "
          + "WHERE user_id = ? AND used_at IS NULL";

        String insertSQL =
            "INSERT INTO email_verification_tokens "
          + "(user_id, otp_hash, expires_at, attempts) "
          + "VALUES (?, ?, DATE_ADD(CURRENT_TIMESTAMP, "
          + "INTERVAL 5 MINUTE), 0)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Invalidate previous OTPs.
                try (PreparedStatement ps =
                        con.prepareStatement(invalidateSQL)) {

                    ps.setLong(1, userId);
                    ps.executeUpdate();
                }

                // Store the hashed OTP.
                String otpHash = BCrypt.hashpw(
                    otp, BCrypt.gensalt(12));

                try (PreparedStatement ps =
                        con.prepareStatement(insertSQL)) {

                    ps.setLong(1, userId);
                    ps.setString(2, otpHash);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Verify the latest OTP for a student.
    public boolean verifyOTP(long userId, String otp) {

        String selectSQL =
            "SELECT id, otp_hash "
          + "FROM email_verification_tokens "
          + "WHERE user_id = ? "
          + "AND used_at IS NULL "
          + "AND verified_at IS NULL "
          + "AND expires_at > CURRENT_TIMESTAMP "
          + "AND attempts < 5 "
          + "ORDER BY id DESC LIMIT 1 FOR UPDATE";

        String updateSQL =
            "UPDATE email_verification_tokens "
          + "SET verified_at = CURRENT_TIMESTAMP "
          + "WHERE id = ?";

        String attemptSQL =
            "UPDATE email_verification_tokens "
          + "SET attempts = attempts + 1 "
          + "WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                long tokenId;
                String storedHash;

                try (PreparedStatement ps =
                        con.prepareStatement(selectSQL)) {

                    ps.setLong(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        tokenId = rs.getLong("id");
                        storedHash = rs.getString("otp_hash");
                    }
                }

                boolean matches = BCrypt.checkpw(otp, storedHash);

                String sql = matches ? updateSQL : attemptSQL;

                try (PreparedStatement ps =
                        con.prepareStatement(sql)) {

                    ps.setLong(1, tokenId);
                    ps.executeUpdate();
                }

                con.commit();
                return matches;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

//    // Mark the student's email as verified.
//    public boolean markEmailVerified(long userId) {
//
//        String sql =
//            "UPDATE users u "
//          + "JOIN email_verification_tokens t "
//          + "ON t.user_id = u.id "
//          + "SET u.email_verified = TRUE, "
//          + "t.used_at = CURRENT_TIMESTAMP "
//          + "WHERE u.id = ? "
//          + "AND t.verified_at IS NOT NULL "
//          + "AND t.used_at IS NULL "
//          + "AND t.expires_at > CURRENT_TIMESTAMP "
//          + "AND t.attempts < 5 "
//          + "AND u.role = 'STUDENT'";
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps = con.prepareStatement(sql)) {
//
//            ps.setLong(1, userId);
//
//            return ps.executeUpdate() == 1;
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//            return false;
//        }
//    }
//    
    
 // Mark the student's email as verified.
    public boolean markEmailVerified(long userId) {

        String sql =
            "UPDATE users u "
          + "JOIN email_verification_tokens t "
          + "ON t.user_id = u.id "
          + "SET u.email_verified = TRUE, "
          + "t.used_at = CURRENT_TIMESTAMP "
          + "WHERE u.id = ? "
          + "AND t.verified_at IS NOT NULL "
          + "AND t.used_at IS NULL "
          + "AND t.expires_at > CURRENT_TIMESTAMP "
          + "AND t.attempts < 5 "
          + "AND u.role = 'STUDENT'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            int rowsUpdated = ps.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    
    public boolean canResendOTP(long userId) {

        String sql =
            "SELECT u.id "
          + "FROM users u "
          + "WHERE u.id = ? "
          + "AND u.role = 'STUDENT' "
          + "AND u.email_verified = FALSE "
          + "AND NOT EXISTS ("
          + "    SELECT 1 FROM email_verification_tokens t "
          + "    WHERE t.user_id = u.id "
          + "    AND t.created_at > "
          + "        DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 SECOND)"
          + ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
