
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

public class PasswordResetDAO {

    // 1. Find user using email
    public Long getUserIdByEmail(String email) throws SQLException {

        String sql = "SELECT id FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }

        return null;
    }

    // 2. Save hashed OTP and expire it after 5 minutes
    public boolean saveOTP(long userId, String otp) throws SQLException {

        String sql =
            "UPDATE password_reset_tokens "
          + "SET used_at = CURRENT_TIMESTAMP "
          + "WHERE user_id = ? AND used_at IS NULL";

        String insertSql =
            "INSERT INTO password_reset_tokens "
          + "(user_id, otp_hash, expires_at, attempts, verified_at, used_at) "
          + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 5 MINUTE), 0, NULL, NULL)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement expirePs = con.prepareStatement(sql);
                 PreparedStatement insertPs = con.prepareStatement(insertSql)) {

                expirePs.setLong(1, userId);
                expirePs.executeUpdate();

                String otpHash = BCrypt.hashpw(otp, BCrypt.gensalt(12));

                insertPs.setLong(1, userId);
                insertPs.setString(2, otpHash);

                insertPs.executeUpdate();

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 3. Verify OTP
    public boolean verifyOTP(String email, String otp) throws SQLException {

        String sql =
            "SELECT pr.id, pr.otp_hash, pr.expires_at, pr.attempts "
          + "FROM password_reset_tokens pr "
          + "JOIN users u ON pr.user_id = u.id "
          + "WHERE u.email = ? "
          + "AND pr.used_at IS NULL "
          + "AND pr.verified_at IS NULL "
          + "AND pr.expires_at > NOW() "
          + "ORDER BY pr.created_at DESC, pr.id DESC "
          + "LIMIT 1";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.commit();
                        return false;
                    }

                    long tokenId = rs.getLong("id");
                    String otpHash = rs.getString("otp_hash");
                    int attempts = rs.getInt("attempts");

                    if (attempts >= 5) {
                        con.commit();
                        return false;
                    }

                    boolean matches = BCrypt.checkpw(otp, otpHash);

                    String updateSql;

                    if (matches) {

                        updateSql =
                            "UPDATE password_reset_tokens "
                          + "SET verified_at = NOW() "
                          + "WHERE id = ? AND used_at IS NULL "
                          + "AND verified_at IS NULL "
                          + "AND expires_at > NOW() "
                          + "AND attempts < 5";

                    } else {

                        updateSql =
                            "UPDATE password_reset_tokens "
                          + "SET attempts = attempts + 1 "
                          + "WHERE id = ? AND used_at IS NULL "
                          + "AND verified_at IS NULL "
                          + "AND expires_at > NOW() "
                          + "AND attempts < 5";
                    }

                    try (PreparedStatement updatePs =
                            con.prepareStatement(updateSql)) {

                        updatePs.setLong(1, tokenId);

                        int updated = updatePs.executeUpdate();

                        con.commit();

                        return matches && updated == 1;
                    }
                }

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 4. Reset password only after OTP verification
    public boolean resetPassword(String email, String passwordHash)
    
            throws SQLException {

        String sql =
            "UPDATE users u "
          + "JOIN password_reset_tokens pr ON pr.user_id = u.id "
          + "SET u.password_hash = ?, "
          + "pr.used_at = NOW() "
          + "WHERE u.email = ? "
          + "AND pr.verified_at IS NOT NULL "
          + "AND pr.used_at IS NULL "
          + "AND pr.expires_at > NOW() "
          + "AND pr.attempts < 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, passwordHash);
            ps.setString(2, email);

            return ps.executeUpdate() == 1;
        }
    }
}
